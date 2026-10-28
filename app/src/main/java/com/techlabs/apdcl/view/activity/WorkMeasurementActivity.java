package com.techlabs.apdcl.view.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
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
import com.techlabs.apdcl.models.measurement.WorkMeasurementListModel;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class WorkMeasurementActivity extends AppCompatActivity implements SwipeRefreshLayout.OnRefreshListener {
    //Pending - static Work ID until it is passed from Samagra
    private static final String WORK_ID = "12";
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
        binding.toolbar.setSubtitle("Work ID W-" + WORK_ID);
        binding.scenarioTabLayout.setVisibility(View.GONE);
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
            getWorkList();
        } else {
            showError(getString(R.string.no_internet_connection));
        }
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
        jsonObject.addProperty("workid", WORK_ID);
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
                        adapter = new WorkMeasurementAdapter(WorkMeasurementActivity.this, output, WORK_ID);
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
        getWorkList();
    }
}
