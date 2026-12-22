package com.techlabs.apdcl.view.activity;

import android.annotation.SuppressLint;
import android.content.res.ColorStateList;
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
import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Environment;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.google.android.material.snackbar.Snackbar;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.adapters.SamagraListAdapter;

import org.json.JSONException;
import org.json.JSONObject;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.Utils.ResponseDataUtils;
import com.techlabs.apdcl.adapters.WorkMeasurementAdapter;
import com.techlabs.apdcl.databinding.ActivitySxstListBinding;
import com.techlabs.apdcl.databinding.DialogDocumentViewerBinding;
import com.techlabs.apdcl.databinding.DialogUploadedDocumentsBinding;
import com.techlabs.apdcl.databinding.DialogDeleteDocumentsBinding;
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

    private String workId;
    private ActivitySxstListBinding binding;
    private PrefManager prefManager;
    private WorkMeasurementAdapter adapter;
    private Call<WorkMeasurementListModel> workListCall;
    private Snackbar activeSnackbar;
    private String empCode = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySxstListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefManager = new PrefManager(getApplicationContext());
        try {
            empCode = new JSONObject(prefManager.getKsebAccessTokenClaims()).optString("preferred_username", "");
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

        if (!isTaskRoot()) {
            binding.toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
            binding.toolbar.setNavigationOnClickListener(v -> finish());
        } else {
            binding.toolbar.setNavigationIcon(null);
        }
        binding.toolbar.setTitle("Work Measurement");
        binding.toolbar.inflateMenu(R.menu.dashboard_menu);
        android.view.MenuItem profileItem = binding.toolbar.getMenu().findItem(R.id.menu_profile);
        profileItem.setActionView(R.layout.profile);
        View profileView = profileItem.getActionView();
        if (profileView != null) {
            TextView userLetter = profileView.findViewById(R.id.userProfile);
            // String name = prefManager.getName();
            // first letter of the employee name from the selected seat, as on Profile; the saved name only when there is no seat
            String name = "";
            try {
                name = new org.json.JSONObject(prefManager.getEmployeeSeat()).optString("employee_name", "").trim();
            } catch (Exception ignored) {
            }
            if (name.isEmpty()) name = prefManager.getName();
            userLetter.setText(name != null && !name.isEmpty() ? name.substring(0, 1).toUpperCase() : "U");
            profileView.setOnClickListener(v -> startActivity(new Intent(this, Profile.class)));
        }
        binding.scenarioTabLayout.setVisibility(View.GONE);
        binding.uploadedDocsBtn.setVisibility(View.VISIBLE);
        binding.uploadedDocsBtn.setOnClickListener(v -> {
            if (workId != null) viewUploadedDocuments();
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
                    binding.recyclerView.setVisibility(adapter.getItemCount() == 0 ? View.GONE : View.VISIBLE);
                    binding.emptyView.setVisibility(adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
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
                if (response.code() != 200) {
                    binding.shimmerViewContainer.stopShimmer();
                    binding.shimmerViewContainer.setVisibility(View.GONE);
                    binding.refreshLayout.setRefreshing(false);
                    showError(response.message() + " - " + response.code());
                    return;
                }
                if (works.isEmpty()) {
                    binding.shimmerViewContainer.stopShimmer();
                    binding.shimmerViewContainer.setVisibility(View.GONE);
                    binding.refreshLayout.setRefreshing(false);
                    binding.emptyView.setText("No work found");
                    binding.recyclerView.setVisibility(View.GONE);
                    binding.emptyView.setVisibility(View.VISIBLE);
                    return;
                }

                ArrayAdapter<String> workAdapter = new ArrayAdapter<>(WorkMeasurementActivity.this, R.layout.item_work_id_dropdown, workIds);
                binding.workIdSpinner.setAdapter(workAdapter);
                binding.workIdSpinner.setVisibility(View.VISIBLE);
                binding.workIdSpinner.setOnItemClickListener((parent, view, position, id) -> {
                    String pickedId = String.valueOf(parent.getItemAtPosition(position));
                    for (WorkMeasurementListModel.Samagra work : works) {
                        if (pickedId.equals(work.getWorkId())) {
                            selectWork(work);
                            break;
                        }
                    }
                });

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
                        binding.recyclerView.setVisibility(View.VISIBLE);
                        binding.emptyView.setVisibility(View.GONE);
                    } else {
                        binding.recyclerView.setVisibility(View.GONE);
                        binding.emptyView.setVisibility(View.VISIBLE);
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


    private void showError(String message) {
        if (binding == null) {
            return;
        }
        if (activeSnackbar != null && activeSnackbar.isShown()) {
            activeSnackbar.dismiss();
        }
        activeSnackbar = Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_INDEFINITE);
        // activeSnackbar.setAction("Retry", v -> getWorkList());
        activeSnackbar.setAction("Retry", v -> { if (workId == null) getWorkIds(); else getWorkList(); });
        activeSnackbar.show();
    }

    @Override
    public void onRefresh() {
        if (workId == null) getWorkIds(); else getWorkList();
    }

    @SuppressLint("SetTextI18n")
    private void viewUploadedDocuments() {
        DialogUploadedDocumentsBinding docsBinding = DialogUploadedDocumentsBinding.inflate(getLayoutInflater());
        docsBinding.docsAppIdTv.setText("Application ID: " + workId);

        AlertDialog docsDialog = new AlertDialog.Builder(this).setView(docsBinding.getRoot()).create();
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
                docsBinding.deleteDocsBtn.setVisibility(docsBinding.docsContainer.getChildCount() == 0 ? View.GONE : View.VISIBLE);
                if (docsBinding.docsContainer.getChildCount() > 0) loadDocsRequestNumber(docsDialog, docsBinding);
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
    private void loadDocsRequestNumber(AlertDialog docsDialog, DialogUploadedDocumentsBinding docsBinding) {
        JsonObject requestJson = new JsonObject();
        requestJson.addProperty("workid", workId);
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
                        ? "DMS request " + requestNumber + "  •  tick files to delete by document ID, or Select all to delete the whole request"
                        : "DMS request " + requestNumber + "  •  document IDs do not match the files, only Select all (whole request) is possible");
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
                    confirmBinding.deleteWorkIdTv.setText("Work ID  " + workId);
                    AlertDialog confirmDialog = new AlertDialog.Builder(WorkMeasurementActivity.this)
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
                if (requestNumber != null) prefManager.setRequestNumber(workId, "");
                docsDialog.dismiss();
                SamagraListAdapter.showSuccessPopup(WorkMeasurementActivity.this,
                        result.has("message") && !result.get("message").isJsonNull() ? result.get("message").getAsString() : "Documents deleted");
                binding.getRoot().postDelayed(() -> {
                    if (!isFinishing() && !isDestroyed()) viewUploadedDocuments();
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

        final byte[][] fileBytes = {null};
        viewerBinding.downloadViewerIcon.setOnClickListener(v -> {
            if (fileBytes[0] == null) return;
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q && ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, PackageManager.PERMISSION_GRANTED);
                Snackbar.make(viewerBinding.getRoot(), "Allow storage permission, then tap download again", Snackbar.LENGTH_LONG).show();
                return;
            }
            viewerBinding.viewerProgressBar.setVisibility(View.VISIBLE);
            viewerBinding.downloadViewerIcon.setEnabled(false);
            new Thread(() -> {
                String message;
                try {
                    File dmsDir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), "DMS File");
                    if (!dmsDir.exists()) dmsDir.mkdirs();
                    String fileName = doc.getFilename() != null && !doc.getFilename().trim().isEmpty() ? doc.getFilename().trim().replaceAll("[\\\\/:*?\"<>|]", "_") : "document";
                    String url = doc.getUrl() != null ? doc.getUrl().toLowerCase(Locale.ROOT) : "";
                    String extension = url.contains(".pdf") ? ".pdf" : url.contains(".png") ? ".png" : url.contains(".jpeg") ? ".jpeg" : url.contains(".jpg") ? ".jpg" : "";
                    if (!extension.isEmpty() && !fileName.toLowerCase(Locale.ROOT).endsWith(extension)) fileName = fileName + extension;
                    File outFile = new File(dmsDir, fileName);
                    if (outFile.exists()) outFile = new File(dmsDir, System.currentTimeMillis() + "_" + fileName); // keep the earlier download
                    try (FileOutputStream out = new FileOutputStream(outFile)) {
                        out.write(fileBytes[0]);
                    }
                    message = "Saved to Documents/DMS File/" + outFile.getName();
                } catch (Exception e) {
                    Log.d("showDocumentViewer", "download failed: " + e.getMessage());
                    message = "Unable to download this document";
                }
                String finalMessage = message;
                runOnUiThread(() -> {
                    if (!viewerDialog.isShowing()) return;
                    viewerBinding.viewerProgressBar.setVisibility(View.GONE);
                    viewerBinding.downloadViewerIcon.setEnabled(true);
                    Snackbar.make(viewerBinding.getRoot(), finalMessage, Snackbar.LENGTH_LONG).show();
                });
            }).start();
        });

        ApiInterface apiInterface = RetrofitClient.getClient(this).create(ApiInterface.class);
        apiInterface.downloadDocument(doc.getUrl().contains("/api/") ? doc.getUrl().substring(doc.getUrl().indexOf("/api/") + 5) : doc.getUrl()).enqueue(new Callback<ResponseBody>() {
            @SuppressLint("ThreadConstraint")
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
                    fileBytes[0] = bytes;
                    viewerBinding.downloadViewerIcon.setVisibility(View.VISIBLE);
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
