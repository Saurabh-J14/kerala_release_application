package com.techlabs.apdcl.view.activity;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.pdf.PdfRenderer;
import android.net.Uri;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.google.android.material.snackbar.Snackbar;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.Utils.ResponseDataUtils;
import com.techlabs.apdcl.adapters.WorkMeasurementAdapter;
import com.techlabs.apdcl.databinding.ActivitySxstListBinding;
import com.techlabs.apdcl.databinding.DialogDocumentViewerBinding;
import com.techlabs.apdcl.databinding.DialogUploadedDocumentsBinding;
import com.techlabs.apdcl.databinding.ItemUploadedDocumentBinding;
import com.techlabs.apdcl.models.measurement.WorkMeasurementListModel;
import com.techlabs.apdcl.models.sxst.UploadedDocumentsModel;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class WorkMeasurementActivity extends AppCompatActivity implements SwipeRefreshLayout.OnRefreshListener {
    // Backup: fixed work id before the Work ID dropdown
    // private static final String WORK_ID = "28";
    private String workId;
    private ActivitySxstListBinding binding;
    private PrefManager prefManager;
    private WorkMeasurementAdapter adapter;
    private Call<WorkMeasurementListModel> workListCall;
    private Snackbar activeSnackbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySxstListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefManager = new PrefManager(getApplicationContext());

        binding.toolbar.setNavigationIcon(null);
        binding.toolbar.setTitle("Work Measurement");
        // binding.toolbar.setSubtitle("Work ID W-" + WORK_ID);
        binding.toolbar.inflateMenu(R.menu.dashboard_menu);
        android.view.MenuItem profileItem = binding.toolbar.getMenu().findItem(R.id.menu_profile);
        profileItem.setActionView(R.layout.profile);
        View profileView = profileItem.getActionView();
        if (profileView != null) {
            TextView userLetter = profileView.findViewById(R.id.userProfile);
            String name = prefManager.getName();
            userLetter.setText(name != null && !name.isEmpty() ? name.substring(0, 1).toUpperCase() : "U");
            profileView.setOnClickListener(v -> startActivity(new Intent(this, Profile.class)));
        }
        binding.scenarioTabLayout.setVisibility(View.GONE);
        binding.uploadedDocsBtn.setVisibility(View.VISIBLE);
        binding.uploadedDocsBtn.setOnClickListener(v -> {
            if (workId != null) showUploadedDocuments();
        });
        binding.emptyView.setText("No scenarios found for this work");
        binding.refreshLayout.setOnRefreshListener(this);
        binding.refreshLayout.setColorSchemeColors(ContextCompat.getColor(this, R.color.blue));
        binding.shimmerViewContainer.startShimmer();

        binding.searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (adapter != null) {
                    adapter.filter(newText);
                    updateEmptyState(adapter.getItemCount() == 0);
                }
                return true;
            }
        });

        if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(this)) {
            getWorkIds();
        } else {
            showError(getString(R.string.no_internet_connection));
        }
    }

    private void getWorkIds() {
        binding.recyclerView.setVisibility(View.GONE);
        binding.emptyView.setVisibility(View.GONE);
        binding.shimmerViewContainer.setVisibility(View.VISIBLE);
        binding.shimmerViewContainer.startShimmer();
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("samagra", true);
        ApiInterface apiInterface = RetrofitClient.getClient(this).create(ApiInterface.class);
        apiInterface.getMeasurementWorkList(jsonObject).enqueue(new Callback<WorkMeasurementListModel>() {
            @Override
            public void onResponse(@NonNull Call<WorkMeasurementListModel> call, @NonNull Response<WorkMeasurementListModel> response) {
                if (isFinishing() || binding == null) return;
                if (response.code() == 401) {
                    prefManager.setIsUserLogin(false);
                    startActivity(new Intent(WorkMeasurementActivity.this, LoginActivity.class));
                    finish();
                    return;
                }
                List<WorkMeasurementListModel.Samagra> works = new ArrayList<>();
                List<String> workIds = new ArrayList<>();
                if (response.code() == 200 && response.body() != null && response.body().getOutput() != null && response.body().getOutput().getSamagra() != null) {
                    for (WorkMeasurementListModel.Samagra work : response.body().getOutput().getSamagra()) {
                        if (work.getWorkId() == null || work.getWorkId().trim().isEmpty()) continue;
                        works.add(work);
                        workIds.add(work.getWorkId());
                    }
                }
                if (works.isEmpty()) {
                    binding.shimmerViewContainer.stopShimmer();
                    binding.shimmerViewContainer.setVisibility(View.GONE);
                    binding.refreshLayout.setRefreshing(false);
                    binding.emptyView.setText("No work found");
                    updateEmptyState(true);
                    return;
                }
                // binding.workIdSpinner.setAdapter(new ArrayAdapter<>(WorkMeasurementActivity.this, R.layout.custom_spinner, workIds));
                // binding.workIdSpinner.setOnItemClickListener((parent, view, position, id) -> selectWork(works.get(position)));
                ArrayAdapter<String> workAdapter = new ArrayAdapter<>(WorkMeasurementActivity.this, R.layout.item_work_id_dropdown, workIds);
                binding.workIdSpinner.setAdapter(workAdapter);
                binding.workIdSpinner.setVisibility(View.VISIBLE);
                // Pick by work id, not list position (the list can be filtered)
                binding.workIdSpinner.setOnItemClickListener((parent, view, position, id) -> {
                    String pickedId = String.valueOf(parent.getItemAtPosition(position));
                    for (WorkMeasurementListModel.Samagra work : works) {
                        if (pickedId.equals(work.getWorkId())) {
                            selectWork(work);
                            break;
                        }
                    }
                });
                // Tap always shows every work id, not only the ones matching the selected text
                // binding.workIdSpinner.setOnClickListener(v -> workAdapter.getFilter().filter(null, count -> binding.workIdSpinner.showDropDown()));
                // Toggle: close if open, otherwise reset the filter and open (avoids close-then-reopen flicker)
                // The list closes on the touch-down of the same tap; remember when, so that tap doesn't reopen it
                final long[] lastDismiss = {0L};
                binding.workIdSpinner.setOnDismissListener(() -> lastDismiss[0] = android.os.SystemClock.uptimeMillis());
                binding.workIdSpinner.setOnClickListener(v -> {
                    if (android.os.SystemClock.uptimeMillis() - lastDismiss[0] < 300) return;
                    if (binding.workIdSpinner.isPopupShowing()) {
                        binding.workIdSpinner.dismissDropDown();
                    } else {
                        workAdapter.getFilter().filter(null, count -> {
                            if (!isFinishing() && !binding.workIdSpinner.isPopupShowing()) {
                                binding.workIdSpinner.showDropDown();
                            }
                        });
                    }
                });
                selectWork(works.get(0));
            }

            @Override
            public void onFailure(@NonNull Call<WorkMeasurementListModel> call, @NonNull Throwable t) {
                if (isFinishing() || binding == null) return;
                binding.shimmerViewContainer.stopShimmer();
                binding.shimmerViewContainer.setVisibility(View.GONE);
                binding.refreshLayout.setRefreshing(false);
                showError(getString(R.string.error_msg));
            }
        });
    }

    private void selectWork(WorkMeasurementListModel.Samagra work) {
        workId = work.getWorkId();
        binding.workIdSpinner.setText(workId, false);
        binding.toolbar.setSubtitle("Work ID W-" + workId);
        binding.emptyView.setText("No scenarios found for this work");
        if (work.getDmsRequestNumber() != null && !work.getDmsRequestNumber().trim().isEmpty()) {
            prefManager.setRequestNumber(workId, work.getDmsRequestNumber());
        }
        getWorkList();
    }

    private void getWorkList() {
        if (workListCall != null && !workListCall.isCanceled()) {
            workListCall.cancel();
        }

        binding.recyclerView.setVisibility(View.GONE);
        binding.emptyView.setVisibility(View.GONE);
        binding.shimmerViewContainer.setVisibility(View.VISIBLE);
        binding.shimmerViewContainer.startShimmer();
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("samagra", true);
        jsonObject.addProperty("workid", workId);
        ApiInterface apiInterface = RetrofitClient.getClient(this).create(ApiInterface.class);
        workListCall = apiInterface.getMeasurementWorkList(jsonObject);
        workListCall.enqueue(new Callback<WorkMeasurementListModel>() {
            @Override
            public void onResponse(@NonNull Call<WorkMeasurementListModel> call, @NonNull Response<WorkMeasurementListModel> response) {
                if (isFinishing() || binding == null) {
                    return;
                }

                binding.shimmerViewContainer.stopShimmer();
                binding.shimmerViewContainer.setVisibility(View.GONE);
                binding.refreshLayout.setRefreshing(false);
                if (response.code() == 200) {
                    WorkMeasurementListModel model = response.body();
                    WorkMeasurementListModel.Output output = model != null ? model.getOutput() : null;
                    if (output != null && output.getScenario() != null && !output.getScenario().isEmpty()) {
                        adapter = new WorkMeasurementAdapter(WorkMeasurementActivity.this, output, workId);
                        binding.recyclerView.setLayoutManager(new LinearLayoutManager(WorkMeasurementActivity.this));
                        binding.recyclerView.setHasFixedSize(true);
                        binding.recyclerView.setAdapter(adapter);
                        updateEmptyState(false);
                    } else {
                        updateEmptyState(true);
                    }
                } else if (response.code() == 401) {
                    prefManager.setIsUserLogin(false);
                    startActivity(new Intent(WorkMeasurementActivity.this, LoginActivity.class));
                    finish();
                } else {
                    showError(response.message() + " - " + response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<WorkMeasurementListModel> call, @NonNull Throwable t) {
                if (isFinishing() || binding == null || call.isCanceled()) {
                    return;
                }
                binding.shimmerViewContainer.stopShimmer();
                binding.shimmerViewContainer.setVisibility(View.GONE);
                binding.refreshLayout.setRefreshing(false);
                showError(getString(R.string.error_msg));
            }
        });
    }

    private void updateEmptyState(boolean showEmpty) {
        if (binding == null) {
            return;
        }
        binding.recyclerView.setVisibility(showEmpty ? View.GONE : View.VISIBLE);
        binding.emptyView.setVisibility(showEmpty ? View.VISIBLE : View.GONE);
    }

    private void showError(String message) {
        if (binding == null) {
            return;
        }
        if (activeSnackbar != null && activeSnackbar.isShown()) {
            activeSnackbar.dismiss();
        }
        activeSnackbar = Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_INDEFINITE);
        activeSnackbar.setAction("Retry", v -> getWorkList());
        activeSnackbar.show();
    }

    @Override
    public void onRefresh() {
        if (workId == null) getWorkIds(); else getWorkList();
    }

    @SuppressLint("SetTextI18n")
    private void showUploadedDocuments() {
        DialogUploadedDocumentsBinding docsBinding = DialogUploadedDocumentsBinding.inflate(getLayoutInflater());
        docsBinding.docsAppIdTv.setText("Application ID: " + workId);

        AlertDialog docsDialog = new AlertDialog.Builder(this)
                .setView(docsBinding.getRoot())
                .create();
        docsDialog.show();
        if (docsDialog.getWindow() != null) {
            docsDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int maxWidth = (int) (420 * getResources().getDisplayMetrics().density);
            docsDialog.getWindow().setLayout(Math.min(maxWidth, getResources().getDisplayMetrics().widthPixels), ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        docsBinding.closeDocsIcon.setOnClickListener(v -> docsDialog.dismiss());
        docsBinding.closeDocsBtn.setOnClickListener(v -> docsDialog.dismiss());

        ApiInterface apiInterface = RetrofitClient.getClient(this).create(ApiInterface.class);
        apiInterface.getUploadedDocuments(workId).enqueue(new Callback<UploadedDocumentsModel>() {
            @Override
            public void onResponse(@NonNull Call<UploadedDocumentsModel> call, @NonNull Response<UploadedDocumentsModel> response) {
                if (!docsDialog.isShowing()) return;
                UploadedDocumentsModel body = response.body();
                if (!response.isSuccessful() || body == null) {
                    docsBinding.docsStatusTv.setText("Could not load documents");
                    return;
                }
                addDocumentRows(docsBinding, body.getSld(), "SLD", R.drawable.pdf);
                docsBinding.docsStatusTv.setText("No SLD uploaded yet");
                docsBinding.docsStatusTv.setVisibility(docsBinding.docsContainer.getChildCount() == 0 ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onFailure(@NonNull Call<UploadedDocumentsModel> call, @NonNull Throwable t) {
                Log.d("getUploadedDocuments", String.valueOf(t.getMessage()));
                if (docsDialog.isShowing()) {
                    docsBinding.docsStatusTv.setText(getString(R.string.error_msg));
                }
            }
        });
    }

    private void addDocumentRows(DialogUploadedDocumentsBinding docsBinding, List<UploadedDocumentsModel.Document> docs, String type, int iconRes) {
        if (docs == null) return;
        for (UploadedDocumentsModel.Document doc : docs) {
            ItemUploadedDocumentBinding row = ItemUploadedDocumentBinding.inflate(getLayoutInflater(), docsBinding.docsContainer, false);
            row.docIconIv.setImageResource(iconRes);
            row.docNameTv.setText(doc.getFilename());
            row.docTypeTv.setText(type);
            row.viewDocBtn.setOnClickListener(v -> {
                String url = doc.getUrl() != null ? doc.getUrl().toLowerCase(Locale.ROOT) : "";
                if (url.contains(".pdf") || url.contains(".png") || url.contains(".jpg") || url.contains(".jpeg")) {
                    showDocumentViewer(doc, type);
                    return;
                }
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(doc.getUrl())));
                } catch (Exception e) {
                    ResponseDataUtils.showSnackbar(null, this, "Unable to open this document");
                }
            });
            docsBinding.docsContainer.addView(row.getRoot());
        }
    }

    private void showDocumentViewer(UploadedDocumentsModel.Document doc, String type) {
        DialogDocumentViewerBinding viewerBinding = DialogDocumentViewerBinding.inflate(getLayoutInflater());
        viewerBinding.viewerTitleTv.setText(doc.getFilename());
        viewerBinding.viewerTypeTv.setText(type);
        viewerBinding.viewerWebView.getSettings().setBuiltInZoomControls(true);
        viewerBinding.viewerWebView.getSettings().setDisplayZoomControls(false);

        Dialog viewerDialog = new Dialog(this);
        viewerDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        viewerDialog.setContentView(viewerBinding.getRoot());
        viewerBinding.closeViewerIcon.setOnClickListener(v -> viewerDialog.dismiss());
        viewerDialog.setOnDismissListener(d -> viewerBinding.viewerWebView.destroy());
        viewerDialog.show();
        if (viewerDialog.getWindow() != null) {
            viewerDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            viewerDialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }

        ApiInterface apiInterface = RetrofitClient.getClient(this).create(ApiInterface.class);
        apiInterface.downloadDocument(doc.getUrl()).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                if (!viewerDialog.isShowing()) return;
                viewerBinding.viewerProgressBar.setVisibility(View.GONE);
                StringBuilder html = new StringBuilder("<html><body style='margin:0;background:#EEF1F6'>");
                float contentRatio = 0;
                int pageCount;
                try {
                    if (!response.isSuccessful() || response.body() == null) {
                        throw new IllegalStateException("Download failed " + response.code());
                    }
                    byte[] bytes = response.body().bytes();
                    Bitmap imageBitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                    if (imageBitmap != null) {
                        pageCount = 1;
                        contentRatio = (float) imageBitmap.getHeight() / imageBitmap.getWidth();
                        ByteArrayOutputStream png = new ByteArrayOutputStream();
                        imageBitmap.compress(Bitmap.CompressFormat.PNG, 100, png);
                        imageBitmap.recycle();
                        html.append("<img style='width:100%;display:block;' src='data:image/png;base64,")
                                .append(Base64.encodeToString(png.toByteArray(), Base64.NO_WRAP)).append("'/>");
                    } else {
                        File pdfFile = new File(getCacheDir(), "uploaded_document.pdf");
                        try (FileOutputStream out = new FileOutputStream(pdfFile)) {
                            out.write(bytes);
                        }
                        try (PdfRenderer renderer = new PdfRenderer(ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY))) {
                            pageCount = renderer.getPageCount();
                            for (int i = 0; i < pageCount; i++) {
                                try (PdfRenderer.Page page = renderer.openPage(i)) {
                                    contentRatio += (float) page.getHeight() / page.getWidth();
                                    float scale = Math.min(2f, 2000f / page.getWidth());
                                    Bitmap bitmap = Bitmap.createBitmap((int) (page.getWidth() * scale), (int) (page.getHeight() * scale), Bitmap.Config.ARGB_8888);
                                    bitmap.eraseColor(Color.WHITE);
                                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
                                    ByteArrayOutputStream png = new ByteArrayOutputStream();
                                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, png);
                                    bitmap.recycle();
                                    html.append("<img style='width:100%;display:block;margin-bottom:").append(i < pageCount - 1 ? 8 : 0).append("px' src='data:image/png;base64,")
                                            .append(Base64.encodeToString(png.toByteArray(), Base64.NO_WRAP)).append("'/>");
                                }
                            }
                        }
                    }
                } catch (Exception | OutOfMemoryError e) {
                    Log.d("showDocumentViewer", String.valueOf(e.getMessage()));
                    viewerBinding.viewerStatusTv.setText("Unable to open this document");
                    viewerBinding.viewerStatusTv.setVisibility(View.VISIBLE);
                    return;
                }
                viewerBinding.viewerWebView.loadDataWithBaseURL(null, html.append("</body></html>").toString(), "text/html", "utf-8", null);
                int maxHeight = viewerBinding.getRoot().getHeight() - viewerBinding.getRoot().getPaddingTop() - viewerBinding.getRoot().getPaddingBottom() - viewerBinding.viewerHeaderLayout.getHeight();
                int contentHeight = Math.round(viewerBinding.viewerBodyLayout.getWidth() * contentRatio + (pageCount - 1) * 8 * getResources().getDisplayMetrics().density);
                viewerBinding.viewerBodyLayout.getLayoutParams().height = Math.min(maxHeight, contentHeight);
                viewerBinding.viewerBodyLayout.requestLayout();
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                Log.d("showDocumentViewer", String.valueOf(t.getMessage()));
                if (!viewerDialog.isShowing()) return;
                viewerBinding.viewerProgressBar.setVisibility(View.GONE);
                viewerBinding.viewerStatusTv.setText(getString(R.string.error_msg));
                viewerBinding.viewerStatusTv.setVisibility(View.VISIBLE);
            }
        });
    }
}
