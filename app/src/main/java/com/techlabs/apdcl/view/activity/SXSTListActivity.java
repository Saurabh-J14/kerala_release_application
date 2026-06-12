package com.techlabs.apdcl.view.activity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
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
import com.techlabs.apdcl.adapters.SXSTAdapter;
import com.techlabs.apdcl.databinding.ActivitySxstListBinding;
import com.techlabs.apdcl.models.sxst.SXSTListModel;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SXSTListActivity extends AppCompatActivity implements SwipeRefreshLayout.OnRefreshListener, SXSTAdapter.OnItemActionListener {

    private ActivitySxstListBinding binding;
    private PrefManager prefManager;
    private SXSTAdapter adapter;
    private Call<SXSTListModel> sxstCall;
    private Snackbar activeSnackbar;

    @SuppressLint("UseCompatLoadingForDrawables")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySxstListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefManager = new PrefManager(getApplicationContext());
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        binding.toolbar.setTitle("SXST Load");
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
            getSxstList();
        } else {
            showError(getString(R.string.no_internet_connection));
        }
    }

    private void getSxstList() {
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
                        adapter = new SXSTAdapter(SXSTListActivity.this, data, SXSTListActivity.this);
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
        activeSnackbar.setAction("Retry", v -> getSxstList());
        activeSnackbar.show();
    }

    @Override
    public void onRefresh() {
        getSxstList();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onLoadClick(SXSTListModel.Output item) {
        Snackbar.make(binding.getRoot(), "Load: " + safe(item.getFileName()), Snackbar.LENGTH_SHORT).show();
    }

    @Override
    public void onDeleteClick(SXSTListModel.Output item) {
        Snackbar.make(binding.getRoot(), "Delete: " + safe(item.getFileName()), Snackbar.LENGTH_SHORT).show();
    }

    private String safe(String value) {
        return value == null || value.trim().isEmpty() ? "UNDEFINED" : value.trim();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (sxstCall != null && !sxstCall.isCanceled()) {
            sxstCall.cancel();
        }

        if (activeSnackbar != null && activeSnackbar.isShown()) {
            activeSnackbar.dismiss();
        }

        if (binding != null) {
            binding.shimmerViewContainer.stopShimmer();
            binding = null;
        }

        adapter = null;
    }
}
