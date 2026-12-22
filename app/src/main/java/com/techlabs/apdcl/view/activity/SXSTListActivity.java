package com.techlabs.apdcl.view.activity;

import android.annotation.SuppressLint;
import android.content.res.ColorStateList;
import android.app.Dialog;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.pdf.PdfRenderer;
import android.net.Uri;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import android.util.Base64;
import android.util.Log;
import android.view.GestureDetector;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayout;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import org.json.JSONObject;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.FileUtil;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.Utils.ResponseDataUtils;
import com.techlabs.apdcl.adapters.SXSTAdapter;
import com.techlabs.apdcl.adapters.SamagraListAdapter;
import com.techlabs.apdcl.adapters.OrumanetListAdapter;
import com.techlabs.apdcl.databinding.ActivitySxstListBinding;
import com.techlabs.apdcl.databinding.DialogDocumentViewerBinding;
import com.techlabs.apdcl.databinding.DialogUploadedDocumentsBinding;
import com.techlabs.apdcl.databinding.DialogDeleteDocumentsBinding;
import com.techlabs.apdcl.databinding.ItemUploadedDocumentBinding;
import com.techlabs.apdcl.models.sxst.SXSTListModel;
import com.techlabs.apdcl.models.sxst.UploadedDocumentsModel;
// import com.techlabs.apdcl.models.sxst.DmsRequestNumberModel;
import com.techlabs.apdcl.models.sxst.SamagraListModel;
import com.techlabs.apdcl.models.sxst.OrumanetNetworkListModel;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class SXSTListActivity extends AppCompatActivity implements SwipeRefreshLayout.OnRefreshListener {
    private ActivitySxstListBinding binding;
    private PrefManager prefManager;
    private String empCode = "";
    private SXSTAdapter adapter;
    private Call<SXSTListModel> sxstCall;
    private SamagraListAdapter samagraListAdapter;
    private Call<SamagraListModel> samagraListCall;
    private OrumanetListAdapter orumanetListAdapter;
    private Call<OrumanetNetworkListModel> orumanetListCall;
    private boolean showSamagraList;
    private boolean showOrumanetList;
    private Snackbar activeSnackbar;
    private Uri selectedFileUri;
    private AlertDialog uploadDialog;
    private Button btnSelect;
    private Button btnUpload;
    private ImageView btnCancel;
    private TextView txtFileName;
    private LinearLayout layoutUploading;
    private Intent intent;
    @SuppressLint("SetTextI18n")
    private final ActivityResultLauncher<String> filePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(),
                    uri -> {
                        if (uri == null || isFinishing() || binding == null || txtFileName == null) return;

                        String fileName = getFileName(uri);

                        if (fileName == null || !fileName.toLowerCase(Locale.US).endsWith(".sxst")) {
                            selectedFileUri = null;
                            txtFileName.setText("No file selected");
                            Snackbar.make(binding.getRoot(), "Please select only .sxst file", Snackbar.LENGTH_LONG).show();
                            return;
                        }

                        selectedFileUri = uri;
                        txtFileName.setText(fileName);
                    });

    @SuppressLint("UseCompatLoadingForDrawables")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySxstListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        intent = getIntent();

        prefManager = new PrefManager(getApplicationContext());
        try {
            empCode = new JSONObject(prefManager.getKsebAccessTokenClaims()).optString("preferred_username", "");
        } catch (Exception ignored) {
        }
        showSamagraList = getIntent().getBooleanExtra("ShowScenarioList", false);
        showOrumanetList = false;

        setSupportActionBar(binding.toolbar);
        binding.toolbar.setNavigationIcon(null);
        binding.toolbar.setTitle(showSamagraList ? (showOrumanetList ? "Orumanet List " : "Samagra List ") : "SXST Load");
        if (showSamagraList) {
            binding.emptyView.setText("No saved scenarios found");
        }
        // Work ID box (layout shared with Work Measurement) is never filled here: show the launched application id, read-only, without the dropdown arrow
        String launchedApplicationId = intent.getStringExtra("application_id");
        binding.workIdSpinner.setText(launchedApplicationId != null ? launchedApplicationId : "", false);
        binding.workIdSpinner.setBackgroundResource(R.drawable.bg_analysis_field);
        binding.workIdSpinner.setVisibility(launchedApplicationId != null && !launchedApplicationId.isEmpty() ? View.VISIBLE : View.GONE);
        if (showSamagraList) {
            binding.uploadedDocsBtn.setVisibility(View.VISIBLE);
            binding.uploadedDocsBtn.setOnClickListener(v -> showUploadedDocuments());
            binding.scenarioTabLayout.setVisibility(View.VISIBLE);
            binding.scenarioTabLayout.addTab(binding.scenarioTabLayout.newTab().setText("Samagra List"));
            binding.scenarioTabLayout.addTab(binding.scenarioTabLayout.newTab().setText("Orumanet List"));
            binding.scenarioTabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
                @Override
                public void onTabSelected(TabLayout.Tab tab) {
                    showOrumanetList = tab.getPosition() == 1;
                    binding.toolbar.setTitle(showOrumanetList ? "Orumanet List " : "Samagra List ");
                    fetchList();
                }

                @Override
                public void onTabUnselected(TabLayout.Tab tab) {
                }

                @Override
                public void onTabReselected(TabLayout.Tab tab) {
                }
            });
            setupTabSwipeGesture();
        } else {
            binding.scenarioTabLayout.setVisibility(View.GONE);
        }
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
                if (binding == null) return true;
                if (showSamagraList) {
                    if (showOrumanetList) {
                        if (orumanetListAdapter != null) {
                            orumanetListAdapter.filter(newText);
                            binding.recyclerView.setVisibility(orumanetListAdapter.getItemCount() == 0 ? View.GONE : View.VISIBLE);
                            binding.emptyView.setVisibility(orumanetListAdapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
                        }
                    } else if (samagraListAdapter != null) {
                        samagraListAdapter.filter(newText);
                        binding.recyclerView.setVisibility(samagraListAdapter.getItemCount() == 0 ? View.GONE : View.VISIBLE);
                        binding.emptyView.setVisibility(samagraListAdapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
                    }
                } else if (adapter != null) {
                    adapter.filter(newText);
                    binding.recyclerView.setVisibility(adapter.getItemCount() == 0 ? View.GONE : View.VISIBLE);
                    binding.emptyView.setVisibility(adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
                }
                return true;
            }
        });

        if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(this)) {
            fetchList();
        } else {
            showError(getString(R.string.no_internet_connection));
        }
    }

    private void setupTabSwipeGesture() {
        GestureDetector gestureDetector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
                if (e1 == null) return false;
                float diffX = e2.getX() - e1.getX();
                float diffY = e2.getY() - e1.getY();
                if (Math.abs(diffX) > Math.abs(diffY) && Math.abs(diffX) > 80 && Math.abs(velocityX) > 200) {
                    int currentTab = binding.scenarioTabLayout.getSelectedTabPosition();
                    int tabCount = binding.scenarioTabLayout.getTabCount();
                    int targetTab = diffX < 0 ? currentTab + 1 : currentTab - 1;
                    if (targetTab >= 0 && targetTab < tabCount) {
                        TabLayout.Tab tab = binding.scenarioTabLayout.getTabAt(targetTab);
                        if (tab != null) {
                            tab.select();
                            return true;
                        }
                    }
                }
                return false;
            }
        });

        binding.recyclerView.addOnItemTouchListener(new RecyclerView.SimpleOnItemTouchListener() {
            @Override
            public boolean onInterceptTouchEvent(@NonNull RecyclerView rv, @NonNull MotionEvent e) {
                gestureDetector.onTouchEvent(e);
                return false;
            }
        });
    }

    private void fetchList() {
        if (binding == null) return;
        if (samagraListCall != null) samagraListCall.cancel();
        if (orumanetListCall != null) orumanetListCall.cancel();
        if (showSamagraList) {
            if (showOrumanetList) {
                getOrumanetList();
            } else {
                getSamagraList();
            }
        } else {
            getSXSTList();
        }
    }

    private void getSXSTList() {
        if (sxstCall != null && !sxstCall.isCanceled()) {
            sxstCall.cancel();
        }
        binding.recyclerView.setVisibility(View.GONE);
        binding.emptyView.setVisibility(View.GONE);
        binding.shimmerViewContainer.setVisibility(View.VISIBLE);
        binding.shimmerViewContainer.startShimmer();
        ApiInterface apiInterface = RetrofitClient.getClient(this).create(ApiInterface.class);
        sxstCall = apiInterface.getSXSTList();
        sxstCall.enqueue(new Callback<SXSTListModel>() {
            @Override
            public void onResponse(@NonNull Call<SXSTListModel> call, @NonNull Response<SXSTListModel> response) {
                if (isFinishing() || binding == null) {
                    return;
                }

                binding.shimmerViewContainer.stopShimmer();
                binding.shimmerViewContainer.setVisibility(View.GONE);
                binding.refreshLayout.setRefreshing(false);
                if (response.code() == 200) {
                    SXSTListModel model = response.body();
                    List<SXSTListModel.Output> data = model != null ? model.getOutput() : null;
                    if (data != null && !data.isEmpty()) {
                        adapter = new SXSTAdapter(SXSTListActivity.this, data);
                        binding.recyclerView.setLayoutManager(new LinearLayoutManager(SXSTListActivity.this));
                        binding.recyclerView.setHasFixedSize(true);
                        binding.recyclerView.setAdapter(adapter);
                        binding.recyclerView.setVisibility(View.VISIBLE);
                        binding.recyclerView.setVisibility(View.VISIBLE);
                        binding.emptyView.setVisibility(View.GONE);
                    } else {
                        binding.recyclerView.setVisibility(View.GONE);
                        binding.emptyView.setVisibility(View.VISIBLE);
                    }
                } else if (response.code() == 401) {
                    prefManager.setIsUserLogin(false);
                    startActivity(new Intent(SXSTListActivity.this, LoginActivity.class));
                    finish();
                } else {
                    showError(response.message() + " - " + response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<SXSTListModel> call, @NonNull Throwable t) {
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

    private void getSamagraList() {
        if (samagraListCall != null && !samagraListCall.isCanceled()) {
            samagraListCall.cancel();
        }

        binding.recyclerView.setVisibility(View.GONE);
        binding.emptyView.setVisibility(View.GONE);
        binding.shimmerViewContainer.setVisibility(View.VISIBLE);
        binding.shimmerViewContainer.startShimmer();
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("application_id", intent.getStringExtra("application_id"));
        jsonObject.addProperty("orumanet", true);
        ApiInterface apiInterface = RetrofitClient.getClient(this).create(ApiInterface.class);
        samagraListCall = apiInterface.getSamagraList(jsonObject);
        samagraListCall.enqueue(new Callback<SamagraListModel>() {
            @Override
            public void onResponse(@NonNull Call<SamagraListModel> call, @NonNull Response<SamagraListModel> response) {
                if (isFinishing() || binding == null) {
                    return;
                }

                binding.shimmerViewContainer.stopShimmer();
                binding.shimmerViewContainer.setVisibility(View.GONE);
                binding.refreshLayout.setRefreshing(false);
                if (response.code() == 200) {
                    SamagraListModel model = response.body();
                    SamagraListModel.Output output = model != null ? model.getOutput() : null;
                    List<SamagraListModel.Scenario> data = output != null ? output.getScenario() : null;
                    if (output != null && data != null && !data.isEmpty()) {
                        String highlightFilename = intent.getStringExtra("HighlightFileName");
                        samagraListAdapter = new SamagraListAdapter(SXSTListActivity.this, output, intent.getStringExtra("Mode"),intent.getStringExtra("location_x"),intent.getStringExtra("location_y"), highlightFilename);
                        samagraListAdapter.setOnFinalizeSuccess(SXSTListActivity.this::fetchList);
                        binding.recyclerView.setLayoutManager(new LinearLayoutManager(SXSTListActivity.this));
                        binding.recyclerView.setHasFixedSize(true);
                        binding.recyclerView.setAdapter(samagraListAdapter);
                        binding.recyclerView.setVisibility(View.VISIBLE);
                        binding.recyclerView.setVisibility(View.VISIBLE);
                        binding.emptyView.setVisibility(View.GONE);
                        int highlightPosition = samagraListAdapter.getPositionForFilename(highlightFilename);
                        if (highlightPosition != -1) {
                            binding.recyclerView.scrollToPosition(highlightPosition);
                        }
                    } else {
                        binding.recyclerView.setVisibility(View.GONE);
                        binding.emptyView.setVisibility(View.VISIBLE);
                    }
                } else if (response.code() == 401) {
                    prefManager.setIsUserLogin(false);
                    startActivity(new Intent(SXSTListActivity.this, LoginActivity.class));
                    finish();
                } else {
                    showError(response.message() + " - " + response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<SamagraListModel> call, @NonNull Throwable t) {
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

    private void getOrumanetList() {
        if (orumanetListCall != null && !orumanetListCall.isCanceled()) {
            orumanetListCall.cancel();
        }

        binding.recyclerView.setVisibility(View.GONE);
        binding.emptyView.setVisibility(View.GONE);
        binding.shimmerViewContainer.setVisibility(View.VISIBLE);
        binding.shimmerViewContainer.startShimmer();

        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("application_id", intent.getStringExtra("application_id"));
        jsonObject.addProperty("orumanet", true);
        ApiInterface apiInterface = RetrofitClient.getClient(this).create(ApiInterface.class);
        orumanetListCall = apiInterface.getScenarioList(jsonObject);
        orumanetListCall.enqueue(new Callback<OrumanetNetworkListModel>() {
            @Override
            public void onResponse(@NonNull Call<OrumanetNetworkListModel> call, @NonNull Response<OrumanetNetworkListModel> response) {
                if (isFinishing() || binding == null) {
                    return;
                }

                binding.shimmerViewContainer.stopShimmer();
                binding.shimmerViewContainer.setVisibility(View.GONE);
                binding.refreshLayout.setRefreshing(false);
                if (response.code() == 200) {
                    OrumanetNetworkListModel model = response.body();
                    OrumanetNetworkListModel.Output data = model != null ? model.getOutput() : null;
                    boolean hasOrumanet = data != null && data.getOrumanet() != null && !data.getOrumanet().isEmpty();
                    boolean hasScenario = data != null && data.getScenario() != null && !data.getScenario().isEmpty();
                    if (hasOrumanet || hasScenario) {
                        orumanetListAdapter = new OrumanetListAdapter(SXSTListActivity.this, data, intent.getStringExtra("Mode"), intent.getStringExtra("location_x"), intent.getStringExtra("location_y"));
                        binding.recyclerView.setLayoutManager(new LinearLayoutManager(SXSTListActivity.this));
                        binding.recyclerView.setHasFixedSize(true);
                        binding.recyclerView.setAdapter(orumanetListAdapter);
                        // binding.recyclerView.setVisibility(View.VISIBLE);
                        // binding.recyclerView.setVisibility(View.VISIBLE);
                        // binding.emptyView.setVisibility(View.GONE);
                        // the adapter only draws scenarios: an Orumanet record with 0 scenarios must show the empty message, not a blank list
                        binding.recyclerView.setVisibility(orumanetListAdapter.getItemCount() == 0 ? View.GONE : View.VISIBLE);
                        binding.emptyView.setVisibility(orumanetListAdapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
                    } else {
                        binding.recyclerView.setVisibility(View.GONE);
                        binding.emptyView.setVisibility(View.VISIBLE);
                    }
                } else if (response.code() == 401) {
                    prefManager.setIsUserLogin(false);
                    startActivity(new Intent(SXSTListActivity.this, LoginActivity.class));
                    finish();
                } else {
                    showError(response.message() + " - " + response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<OrumanetNetworkListModel> call, @NonNull Throwable t) {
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

    private void showError(String message) {
        if (binding == null) {
            return;
        }
        if (activeSnackbar != null && activeSnackbar.isShown()) {
            activeSnackbar.dismiss();
        }
        activeSnackbar = Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_INDEFINITE);
        activeSnackbar.setAction("Retry", v -> fetchList());
        activeSnackbar.show();
    }

    @SuppressLint("SetTextI18n")
    private void showUploadedDocuments() {
        String applicationId = intent.getStringExtra("application_id");
        DialogUploadedDocumentsBinding docsBinding = DialogUploadedDocumentsBinding.inflate(getLayoutInflater());
        docsBinding.docsAppIdTv.setText("Application ID: " + applicationId);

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
        apiInterface.getUploadedDocuments(applicationId).enqueue(new Callback<UploadedDocumentsModel>() {
            @Override
            public void onResponse(@NonNull Call<UploadedDocumentsModel> call, @NonNull Response<UploadedDocumentsModel> response) {
                if (!docsDialog.isShowing()) return;
                UploadedDocumentsModel body = response.body();
                if (!response.isSuccessful() || body == null) {

                    String message = "Could not load documents";
                    try {
                        JsonObject error = com.google.gson.JsonParser.parseString(response.errorBody().string()).getAsJsonObject();
                        if (error.has("message") && !error.get("message").isJsonNull()) message = error.get("message").getAsString();
                    } catch (Exception ignored) {
                    }
                    docsBinding.docsStatusTv.setText(message);
                    return;
                }
                addDocumentRows(docsBinding, body.getSld(), "SLD", R.drawable.pdf);
                docsBinding.docsStatusTv.setText("No SLD uploaded yet");
                docsBinding.docsStatusTv.setVisibility(docsBinding.docsContainer.getChildCount() == 0 ? View.VISIBLE : View.GONE);
                // docsBinding.deleteDocsBtn.setVisibility(docsBinding.docsContainer.getChildCount() == 0 ? View.GONE : View.VISIBLE);
                // if (docsBinding.docsContainer.getChildCount() > 0) loadDocsRequestNumber(applicationId, docsDialog, docsBinding);
                // View mode is read-only: documents can be opened, but no delete button or delete checkboxes
                boolean isViewMode = "View".equalsIgnoreCase(intent.getStringExtra("Mode"));
                docsBinding.deleteDocsBtn.setVisibility(isViewMode || docsBinding.docsContainer.getChildCount() == 0 ? View.GONE : View.VISIBLE);
                if (!isViewMode && docsBinding.docsContainer.getChildCount() > 0) loadDocsRequestNumber(applicationId, docsDialog, docsBinding);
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

    @SuppressLint("SetTextI18n")
    private void loadDocsRequestNumber(String applicationId, AlertDialog docsDialog, DialogUploadedDocumentsBinding docsBinding) {
        JsonObject requestJson = new JsonObject();
        requestJson.addProperty("workid", applicationId);
        requestJson.addProperty("emp_code", empCode);

        ApiInterface apiInterface = RetrofitClient.getClient(this).create(ApiInterface.class);
        apiInterface.getDmsRequestNumber(requestJson).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(@NonNull Call<JsonObject> call, @NonNull Response<JsonObject> response) {
                if (!docsDialog.isShowing()) return;
                JsonObject body = response.body();
                String requestNumber = body != null && body.has("request_number") && !body.get("request_number").isJsonNull() ? body.get("request_number").getAsString() : "";
                JsonArray dmsDocuments = body != null && body.has("document_id") && body.get("document_id").isJsonObject()
                        && body.getAsJsonObject("document_id").has("documents") && body.getAsJsonObject("document_id").get("documents").isJsonArray()
                        ? body.getAsJsonObject("document_id").getAsJsonArray("documents") : new JsonArray();
                List<String> documentIds = new ArrayList<>();
                for (int j = 0; j < dmsDocuments.size(); j++) {
                    JsonObject dmsDocument = dmsDocuments.get(j).getAsJsonObject();
                    if (dmsDocument.has("document_id") && !dmsDocument.get("document_id").isJsonNull()) documentIds.add(dmsDocument.get("document_id").getAsString());
                }
                if (!response.isSuccessful() || requestNumber.isEmpty()) return;

                int total = docsBinding.docsContainer.getChildCount();

                List<String> sortedIds = new ArrayList<>(documentIds);
                sortedIds.sort((a, b) -> {
                    try {
                        return Long.compare(Long.parseLong(a.trim()), Long.parseLong(b.trim()));
                    } catch (NumberFormatException e) {
                        return a.compareTo(b);
                    }
                });
                for (int i = 0; i < total; i++) {
                    String rowName = ItemUploadedDocumentBinding.bind(docsBinding.docsContainer.getChildAt(i)).docNameTv.getText().toString();
                    for (int j = 0; j < dmsDocuments.size(); j++) {
                        JsonObject dmsDocument = dmsDocuments.get(j).getAsJsonObject();
                        String dmsFileName = dmsDocument.has("filename") && !dmsDocument.get("filename").isJsonNull() ? dmsDocument.get("filename").getAsString() : null;
                        if (dmsFileName != null && dmsDocument.has("document_id") && !dmsDocument.get("document_id").isJsonNull()
                                && (rowName.equals(dmsFileName) || rowName.equals(dmsFileName + "_sld") || rowName.startsWith(dmsFileName + "."))) {
                            docsBinding.docsContainer.getChildAt(i).setTag(dmsDocument.get("document_id").getAsString());
                        }
                    }
                }
                for (int i = 0; i < total; i++) {
                    Object rowId = docsBinding.docsContainer.getChildAt(i).getTag();
                    if (rowId != null && !documentIds.contains(rowId.toString())) docsBinding.docsContainer.getChildAt(i).setTag(null);
                }
                boolean anyRowHasId = false;
                boolean allRowsHaveId = true;
                for (int i = 0; i < total; i++) {
                    if (docsBinding.docsContainer.getChildAt(i).getTag() != null) anyRowHasId = true;
                    else allRowsHaveId = false;
                }
                boolean idPerFile = anyRowHasId;
                boolean finalAllRowsHaveId = allRowsHaveId;
                docsBinding.docsRequestTv.setText(idPerFile
                        ? "DMS request " + requestNumber + "  • files to delete by document ID, or Select all to delete the whole request"
                        : "DMS request " + requestNumber + "  •  document IDs do not match the files, only Select all  is possible");
                docsBinding.docsRequestTv.setVisibility(View.VISIBLE);
                docsBinding.selectAllDocsCb.setVisibility(View.VISIBLE);

                boolean[] syncing = {false};
                Runnable updateDeleteBtn = () -> {
                    int checked = 0;
                    if (docsBinding.selectAllDocsCb.isChecked()) {
                        checked = total;
                    } else {
                        for (int i = 0; i < total; i++) {
                            if (ItemUploadedDocumentBinding.bind(docsBinding.docsContainer.getChildAt(i)).docSelectCb.isChecked()) checked++;
                        }
                    }
                    boolean all = checked == total;
                    docsBinding.deleteDocsBtn.setEnabled(checked > 0);
                    docsBinding.deleteDocsBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(checked > 0 ? "#D32F2F" : "#BDBDBD")));
                    docsBinding.deleteDocsBtn.setText(checked == 0 ? "Delete" : all ? "Delete all (" + total + ")" : "Delete (" + checked + ")");
                };

                for (int i = 0; i < total; i++) {
                    ItemUploadedDocumentBinding row = ItemUploadedDocumentBinding.bind(docsBinding.docsContainer.getChildAt(i));
                    if (row.getRoot().getTag() == null) continue;
                    row.docTypeTv.setText(row.docTypeTv.getText() + "  •  Doc ID " + row.getRoot().getTag());
                    row.docSelectCb.setVisibility(View.VISIBLE);
                    row.docSelectCb.setOnCheckedChangeListener((buttonView, isChecked) -> {
                        if (syncing[0]) return;
                        syncing[0] = true;
                        int checked = 0;
                        for (int j = 0; j < total; j++) {
                            if (ItemUploadedDocumentBinding.bind(docsBinding.docsContainer.getChildAt(j)).docSelectCb.isChecked()) checked++;
                        }
                        docsBinding.selectAllDocsCb.setChecked(finalAllRowsHaveId && checked == total);
                        syncing[0] = false;
                        updateDeleteBtn.run();
                    });
                }
                docsBinding.selectAllDocsCb.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    if (syncing[0]) return;
                    syncing[0] = true;
                    if (idPerFile) {
                        for (int j = 0; j < total; j++) {
                            if (docsBinding.docsContainer.getChildAt(j).getTag() != null) {
                                ItemUploadedDocumentBinding.bind(docsBinding.docsContainer.getChildAt(j)).docSelectCb.setChecked(isChecked);
                            }
                        }
                    }
                    syncing[0] = false;
                    updateDeleteBtn.run();
                });

                docsBinding.deleteDocsBtn.setOnClickListener(v -> {
                    List<String> selectedIds = new ArrayList<>();
                    StringBuilder selectedFiles = new StringBuilder();
                    if (idPerFile) {
                        for (int j = 0; j < total; j++) {
                            ItemUploadedDocumentBinding row = ItemUploadedDocumentBinding.bind(docsBinding.docsContainer.getChildAt(j));

                            if (row.docSelectCb.isChecked() && row.getRoot().getTag() != null) {
                                selectedIds.add((String) row.getRoot().getTag());
                                selectedFiles.append("\n• ").append(row.docNameTv.getText()).append("  (Doc ID ").append(row.getRoot().getTag()).append(")");
                            }
                        }
                    }
                    boolean all = docsBinding.selectAllDocsCb.isChecked() || selectedIds.size() == total;

                    DialogDeleteDocumentsBinding confirmBinding = DialogDeleteDocumentsBinding.inflate(getLayoutInflater());
                    confirmBinding.deleteMessageTv.setText(all
                            ? "All " + total + " uploaded documents of DMS request " + requestNumber + " will be permanently deleted."
                            : "These documents will be permanently deleted:" + selectedFiles);
                    confirmBinding.deleteWorkIdTv.setText("Work ID  " + applicationId);
                    AlertDialog confirmDialog = new AlertDialog.Builder(SXSTListActivity.this)
                            .setView(confirmBinding.getRoot())
                            .setCancelable(true)
                            .create();
                    if (confirmDialog.getWindow() != null) {
                        confirmDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                    }
                    confirmBinding.deleteCancelBtn.setOnClickListener(x -> confirmDialog.dismiss());
                    confirmBinding.deleteConfirmBtn.setOnClickListener(x -> {
                        confirmDialog.dismiss();
                        if (all) {
                            deleteUploadedDocuments(requestNumber, new ArrayList<>(), docsDialog, docsBinding);
                        } else {
                            deleteUploadedDocuments(null, selectedIds, docsDialog, docsBinding);
                        }
                    });
                    confirmDialog.show();
                });
            }

            @Override
            public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
            }
        });
    }

    private void deleteUploadedDocuments(String requestNumber, List<String> documentIds, AlertDialog docsDialog, DialogUploadedDocumentsBinding docsBinding) {
        JsonObject deleteJson = new JsonObject();
        if (requestNumber != null) {
            JsonArray requestNumbers = new JsonArray();
            requestNumbers.add(requestNumber);
            deleteJson.add("request_numbers", requestNumbers);
        } else {
            JsonArray documentIdArray = new JsonArray();
            for (String id : documentIds) {
                documentIdArray.add(id.trim());
            }
            deleteJson.add("document_ids", documentIdArray);
        }
        deleteJson.addProperty("appId", "NA0001");
        deleteJson.addProperty("requested_by", empCode);
        deleteJson.addProperty("flag", requestNumber != null ? "request" : "file");

        docsBinding.deleteDocsBtn.setEnabled(false);
        ApiInterface apiInterface = RetrofitClient.getClient(this).create(ApiInterface.class);
        apiInterface.deleteDmsDocuments(deleteJson).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(@NonNull Call<JsonObject> call, @NonNull Response<JsonObject> response) {
                docsBinding.deleteDocsBtn.setEnabled(true);
                JsonObject result = response.body();
                if (!response.isSuccessful() || result == null) {
                    try {
                        Snackbar.make(docsBinding.getRoot(), response.errorBody().string().split("\"message\":\"")[1].split("\"")[0], Snackbar.LENGTH_LONG).show();
                    } catch (Exception e) {
                        Snackbar.make(docsBinding.getRoot(), getString(R.string.error_msg), Snackbar.LENGTH_LONG).show();
                    }
                    return;
                }
                docsDialog.dismiss();
                SamagraListAdapter.showSuccessPopup(SXSTListActivity.this,
                        result.has("message") && !result.get("message").isJsonNull() ? result.get("message").getAsString() : "Documents deleted");

                binding.getRoot().postDelayed(() -> {
                    if (!isFinishing() && !isDestroyed()) showUploadedDocuments();
                }, 1800);
            }

            @Override
            public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
                docsBinding.deleteDocsBtn.setEnabled(true);
                Snackbar.make(docsBinding.getRoot(), getString(R.string.error_msg), Snackbar.LENGTH_SHORT).show();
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
            String docId = doc.getUrl() != null ? Uri.parse(doc.getUrl()).getQueryParameter("document_id") : null;
            row.getRoot().setTag(docId != null && !docId.trim().isEmpty() && !docId.contains(",") ? docId.trim() : prefManager.getDmsDocumentId(doc.getFilename()));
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
        apiInterface.downloadDocument(doc.getUrl().contains("/api/") ? doc.getUrl().substring(doc.getUrl().indexOf("/api/") + 5) : doc.getUrl()).enqueue(new Callback<ResponseBody>() {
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
                    if (response.body().contentType() != null && "json".equalsIgnoreCase(response.body().contentType().subtype())) {
                        JsonObject fileJson = com.google.gson.JsonParser.parseString(new String(bytes)).getAsJsonObject();
                        String fileKey = fileJson.has("file_bytes") && !fileJson.get("file_bytes").isJsonNull() ? "file_bytes" : "file";
                        if (!fileJson.has(fileKey) || fileJson.get(fileKey).isJsonNull()) {
                            throw new IllegalStateException("No file in response");
                        }
                        bytes = Base64.decode(fileJson.get(fileKey).getAsString(), Base64.DEFAULT);
                    }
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

    @Override
    public void onRefresh() {
        fetchList();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

        getMenuInflater().inflate(R.menu.file_upload_menu, menu);

        MenuItem uploadItem = menu.findItem(R.id.menu_upload);

        if (showSamagraList) {
            uploadItem.setVisible(false);
            return true;
        }

        View actionView = uploadItem.getActionView();

        if (actionView != null) {
            actionView.setOnClickListener(v -> showUploadDialog());
        }

        return true;
    }

    @SuppressLint("NonConstantResourceId")
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {

        switch (item.getItemId()) {

            case R.id.menu_upload:
                showUploadDialog();
                break;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (sxstCall != null && !sxstCall.isCanceled()) {
            sxstCall.cancel();
        }

        if (samagraListCall != null && !samagraListCall.isCanceled()) {
            samagraListCall.cancel();
        }

        if (orumanetListCall != null && !orumanetListCall.isCanceled()) {
            orumanetListCall.cancel();
        }

        if (activeSnackbar != null && activeSnackbar.isShown()) {
            activeSnackbar.dismiss();
        }

        if (uploadDialog != null && uploadDialog.isShowing()) {
            uploadDialog.dismiss();
        }
        uploadDialog = null;
        layoutUploading = null;
        txtFileName = null;
        btnSelect = null;
        btnUpload = null;
        btnCancel = null;

        if (binding != null) {
            binding.shimmerViewContainer.stopShimmer();
            binding = null;
        }

        adapter = null;
        samagraListAdapter = null;
        orumanetListAdapter = null;
    }

    private void showUploadDialog() {
        View view = getLayoutInflater().inflate(R.layout.dialog_upload, null);

        layoutUploading = view.findViewById(R.id.layoutUploading);
        txtFileName = view.findViewById(R.id.txtFileName);
        btnSelect = view.findViewById(R.id.btnSelectFile);
        btnUpload = view.findViewById(R.id.btnUpload);
        btnCancel = view.findViewById(R.id.btnCancel);

        uploadDialog = new AlertDialog.Builder(this)
                .setView(view)
                .setCancelable(false)
                .create();

        uploadDialog.show();

        if (uploadDialog.getWindow() != null) {
            uploadDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        btnCancel.setOnClickListener(v -> uploadDialog.dismiss());

        btnSelect.setOnClickListener(v -> openFilePicker());

        btnUpload.setOnClickListener(v -> {
            if (selectedFileUri == null) {
                Snackbar.make(binding.getRoot(), "Please select a .sxst file", Snackbar.LENGTH_SHORT).show();
                return;
            }

            String fileName = getFileName(selectedFileUri);
            if (fileName == null || !fileName.toLowerCase(Locale.US).endsWith(".sxst")) {
                Snackbar.make(binding.getRoot(), "Invalid file. Please select a .sxst file.", Snackbar.LENGTH_LONG).show();
                return;
            }
            uploadFile(selectedFileUri);
        });
    }

    private boolean isUploadDialogReady() {
        return layoutUploading != null
                && txtFileName != null
                && btnSelect != null
                && btnUpload != null
                && btnCancel != null;
    }

    @SuppressLint("SetTextI18n")
    private void showUploading() {
        if (!isUploadDialogReady()) {
            return;
        }
        layoutUploading.setVisibility(View.VISIBLE);
        btnSelect.setEnabled(false);
        btnUpload.setEnabled(false);
        btnCancel.setEnabled(false);
        btnUpload.setText("Uploading...");
    }

    @SuppressLint("SetTextI18n")
    private void hideUploading() {
        if (isUploadDialogReady()) {
            layoutUploading.setVisibility(View.GONE);
            btnSelect.setEnabled(true);
            btnUpload.setEnabled(true);
            btnCancel.setEnabled(true);
            btnUpload.setText("Upload");
        }
        if (uploadDialog != null && uploadDialog.isShowing() && !isFinishing()) {
            uploadDialog.dismiss();
        }
    }

    private void openFilePicker() {
        filePickerLauncher.launch("*/*");
    }

    private String getFileName(Uri uri) {
        String result = null;

        try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (index >= 0 && !cursor.isNull(index)) {
                    result = cursor.getString(index);
                }
            }
        } catch (Exception e) {
            Log.d("Exception getFileName: ", String.valueOf(e.getLocalizedMessage()));
        }

        if (result == null || result.trim().isEmpty()) {
            result = uri.getLastPathSegment();
        }
        return result;
    }

    private void uploadFile(Uri uri) {
        try {
            showUploading();
            File file = FileUtil.getFile(this, uri);
            RequestBody requestBody = RequestBody.create(MediaType.parse("multipart/form-data"), file);
            MultipartBody.Part filePart = MultipartBody.Part.createFormData("file", file.getName(), requestBody);
            Retrofit retrofit = RetrofitClient.getClient(this);
            ApiInterface apiInterface = retrofit.create(ApiInterface.class);
            apiInterface.uploadSXSTFile(filePart)
                    .enqueue(new Callback<ResponseBody>() {
                        @Override
                        public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                            if (isFinishing() || binding == null) {
                                return;
                            }
                            hideUploading();
                            resetUploadDialog();
                            if (response.isSuccessful()) {
                                Snackbar.make(binding.getRoot(), "File Uploaded Successfully", Snackbar.LENGTH_LONG).show();
                                getSXSTList();
                            } else {
                                Snackbar.make(binding.getRoot(), "Upload Failed : " + response.code(), Snackbar.LENGTH_LONG).show();
                            }
                        }

                        @Override
                        public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                            if (isFinishing() || binding == null) {
                                return;
                            }
                            hideUploading();
                            resetUploadDialog();
                            Snackbar.make(binding.getRoot(), getString(R.string.error_msg), Snackbar.LENGTH_LONG).show();
                        }
                    });

        } catch (Exception e) {
            Log.d("Exception uploadFile: ", String.valueOf(e.getLocalizedMessage()));
            if (isFinishing() || binding == null) {
                return;
            }
            hideUploading();
            resetUploadDialog();
            Snackbar.make(binding.getRoot(), "Could not read the selected file. Please try again.", Snackbar.LENGTH_LONG).show();
        }
    }

    @SuppressLint("SetTextI18n")
    private void resetUploadDialog() {
        selectedFileUri = null;
        if (!isUploadDialogReady()) {
            return;
        }
        txtFileName.setText("No file selected");
        txtFileName.setTextColor(Color.parseColor("#6B7280"));
        layoutUploading.setVisibility(View.GONE);
        btnSelect.setEnabled(true);
        btnUpload.setEnabled(true);
        btnUpload.setText("Upload");
        btnCancel.setEnabled(true);
    }

}