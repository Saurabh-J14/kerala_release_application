package com.techlabs.apdcl.view.activity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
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
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.snackbar.Snackbar;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.FileUtil;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.Utils.ResponseDataUtils;
import com.techlabs.apdcl.adapters.SXSTAdapter;
import com.techlabs.apdcl.adapters.ScenarioListAdapter;
import com.techlabs.apdcl.databinding.ActivitySxstListBinding;
import com.techlabs.apdcl.models.sxst.SXSTListModel;
import com.techlabs.apdcl.models.sxst.ScenarioListModel;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;

import java.io.File;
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
    private SXSTAdapter adapter;
    private Call<SXSTListModel> sxstCall;
    private ScenarioListAdapter scenarioListAdapter;
    private Call<ScenarioListModel> scenarioListCall;
    private boolean showScenarioList;
    private Snackbar activeSnackbar;
    private Uri selectedFileUri;
    private AlertDialog uploadDialog;
    private Button btnSelect;
    private Button btnUpload;
    private ImageView btnCancel;
    private TextView txtFileName;
    private LinearLayout layoutUploading;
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

        prefManager = new PrefManager(getApplicationContext());
        showScenarioList = getIntent().getBooleanExtra("ShowScenarioList", false);

        setSupportActionBar(binding.toolbar);
        binding.toolbar.setNavigationIcon(null);
        binding.toolbar.setTitle(showScenarioList ? "New Connection List " : "SXST Load");
        if (showScenarioList) {
            binding.emptyView.setText("No saved scenarios found");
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
                if (showScenarioList) {
                    if (scenarioListAdapter != null) {
                        scenarioListAdapter.filter(newText);
                        updateEmptyState(scenarioListAdapter.getItemCount() == 0);
                    }
                } else if (adapter != null) {
                    adapter.filter(newText);
                    updateEmptyState(adapter.getItemCount() == 0);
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

    private void fetchList() {
        if (showScenarioList) {
            getScenarioList();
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
                        updateEmptyState(false);
                    } else {
                        updateEmptyState(true);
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

    private void getScenarioList() {
        if (scenarioListCall != null && !scenarioListCall.isCanceled()) {
            scenarioListCall.cancel();
        }

        binding.recyclerView.setVisibility(View.GONE);
        binding.emptyView.setVisibility(View.GONE);
        binding.shimmerViewContainer.setVisibility(View.VISIBLE);
        binding.shimmerViewContainer.startShimmer();

        ApiInterface apiInterface = RetrofitClient.getClient(this).create(ApiInterface.class);
        scenarioListCall = apiInterface.getScenarioList();
        scenarioListCall.enqueue(new Callback<ScenarioListModel>() {
            @Override
            public void onResponse(@NonNull Call<ScenarioListModel> call, @NonNull Response<ScenarioListModel> response) {
                if (isFinishing() || binding == null) {
                    return;
                }

                binding.shimmerViewContainer.stopShimmer();
                binding.shimmerViewContainer.setVisibility(View.GONE);
                binding.refreshLayout.setRefreshing(false);
                if (response.code() == 200) {
                    ScenarioListModel model = response.body();
                    List<ScenarioListModel.Output> data = model != null ? model.getOutput() : null;
                    if (data != null && !data.isEmpty()) {
                        scenarioListAdapter = new ScenarioListAdapter(SXSTListActivity.this, data, new ScenarioListAdapter.OnItemActionListener() {
                            @Override
                            public void onView(ScenarioListModel.Output item) {
                                loadScenario(item);
                            }

                            @Override
                            public void onDelete(ScenarioListModel.Output item) {
                                Snackbar.make(binding.getRoot(), "Delete is not available yet", Snackbar.LENGTH_SHORT).show();
                            }

                            @Override
                            public void onFinalise(ScenarioListModel.Output item) {
                                Snackbar.make(binding.getRoot(), "Finalise is not available yet", Snackbar.LENGTH_SHORT).show();
                            }
                        });
                        binding.recyclerView.setLayoutManager(new LinearLayoutManager(SXSTListActivity.this));
                        binding.recyclerView.setHasFixedSize(true);
                        binding.recyclerView.setAdapter(scenarioListAdapter);
                        binding.recyclerView.setVisibility(View.VISIBLE);
                        updateEmptyState(false);
                    } else {
                        updateEmptyState(true);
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
            public void onFailure(@NonNull Call<ScenarioListModel> call, @NonNull Throwable t) {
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

    private void loadScenario(ScenarioListModel.Output item) {
        if (item.getId() == null) {
            return;
        }
        Intent intent = new Intent(SXSTListActivity.this, MapActivity.class);
        intent.putExtra("Type", "SXST");
        intent.putExtra("ID", String.valueOf(item.getId()));
        prefManager.setEditMode("SXST");
        startActivity(intent);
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
        activeSnackbar.setAction("Retry", v -> fetchList());
        activeSnackbar.show();
    }

    @Override
    public void onRefresh() {
        fetchList();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

        getMenuInflater().inflate(R.menu.file_upload_menu, menu);

        MenuItem uploadItem = menu.findItem(R.id.menu_upload);

        if (showScenarioList) {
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

        if (scenarioListCall != null && !scenarioListCall.isCanceled()) {
            scenarioListCall.cancel();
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
        scenarioListAdapter = null;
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