package com.techlabs.apdcl.view.activity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Menu;
import android.view.MenuInflater;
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
import com.techlabs.apdcl.Utils.custom.ErrorPdfLogger;
import com.techlabs.apdcl.adapters.NewConnectionAdapter;
import com.techlabs.apdcl.databinding.ActivityNewConnectionBinding;
import com.techlabs.apdcl.models.nsc.NewConnectionModel;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NewConnection extends AppCompatActivity implements SwipeRefreshLayout.OnRefreshListener {
    private ActivityNewConnectionBinding binding;
    private NewConnectionAdapter newConnectionAdapter;
    private PrefManager prefManager;
    private Call<NewConnectionModel> newConnectionCall;
    private Snackbar activeSnackbar;
    private Handler refreshHandler;
    private Runnable refreshRunnable;

    @SuppressLint("UseCompatLoadingForDrawables")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityNewConnectionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        prefManager = new PrefManager(getApplicationContext());
        setSupportActionBar(binding.toolbar);
        binding.refreshLayout.setOnRefreshListener(this);
        binding.refreshLayout.setColorSchemeColors(ContextCompat.getColor(this, R.color.blue));

        if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(NewConnection.this)) {
            getNewConnection();
        } else {
            Snackbar snackbar = Snackbar.make(binding.getRoot(), getString(R.string.no_internet_connection), Snackbar.LENGTH_INDEFINITE);
            snackbar.setAction("Retry", v -> {
                if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(NewConnection.this)) {
                    snackbar.dismiss();
                    getNewConnection();
                }
            });
            snackbar.show();
        }

        binding.connectionFilter.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (newConnectionAdapter != null && newText != null) {
                    newConnectionAdapter.filter(newText);
                }
                return true;
            }
        });
    }

    private void getNewConnection() {
        binding.shimmerViewContainer.startShimmer();
        if (newConnectionCall != null && !newConnectionCall.isCanceled()) {
            newConnectionCall.cancel();
        }
        ApiInterface apiInterface = RetrofitClient.getClient(this).create(ApiInterface.class);
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("UserType", prefManager.getUserType());
        jsonObject.addProperty("CYMDBNET", prefManager.getDatabaseSurvey());
        jsonObject.addProperty("DatabaseType", "NewConnection");
        newConnectionCall = apiInterface.getNewConnectionData(jsonObject);
        newConnectionCall.enqueue(new Callback<NewConnectionModel>() {
            @Override
            public void onResponse(@NonNull Call<NewConnectionModel> call, @NonNull Response<NewConnectionModel> response) {
                if (isFinishing() || binding == null) return;
                if (response.code() == 200) {
                    ErrorPdfLogger.logNewConnection(NewConnection.this, "POST", "MSEDCL_NC/networklist/", "New Connection data");
                    binding.shimmerViewContainer.stopShimmer();
                    binding.shimmerViewContainer.setVisibility(View.GONE);
                    binding.recyclerView.setVisibility(View.VISIBLE);
                    binding.refreshLayout.setRefreshing(false);
                    NewConnectionModel newConnectionModel = response.body();
                    assert newConnectionModel != null;
                    if (newConnectionModel.getOutput() != null && !newConnectionModel.getOutput().isEmpty()) {
                        List<NewConnectionModel.Output> filteredList = new ArrayList<>();
                        for (NewConnectionModel.Output item : newConnectionModel.getOutput()) {
                            if (item.getSanctionedLoad() != null) {
                                try {
                                    int sanc = Integer.parseInt(item.getSanctionedLoad().trim());
                                    if (sanc > 5 && sanc < 10) {
                                        filteredList.add(item);
                                    }
                                } catch (NumberFormatException e) {
                                    e.printStackTrace();
                                }
                            }
                        }
                        if (!filteredList.isEmpty()) {
                            newConnectionAdapter = new NewConnectionAdapter(NewConnection.this, filteredList);
                            binding.recyclerView.setLayoutManager(new LinearLayoutManager(NewConnection.this));
                            binding.recyclerView.setHasFixedSize(true);
                            binding.recyclerView.setAdapter(newConnectionAdapter);
                            binding.recyclerView.setVisibility(View.VISIBLE);
                        } else {
                            binding.recyclerView.setVisibility(View.GONE);
                        }
                    }
                } else if (response.code() == 401) {
                    prefManager.setIsUserLogin(false);
                    startActivity(new Intent(NewConnection.this, LoginActivity.class));
                    finish();
                } else {
                    ErrorPdfLogger.logNewConnection(NewConnection.this, "POST", "MSEDCL_NC/networklist/", "HTTP " + response.code() + " : " + response.message());
                    binding.shimmerViewContainer.stopShimmer();
                    binding.shimmerViewContainer.setVisibility(View.GONE);
                    binding.recyclerView.setVisibility(View.VISIBLE);

                    if (!isFinishing()) {
                        activeSnackbar = Snackbar.make(findViewById(android.R.id.content), response.message() + " - " + response.code(), Snackbar.LENGTH_LONG);
                        activeSnackbar.show();
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<NewConnectionModel> call, @NonNull Throwable t) {
                if (isFinishing() || call.isCanceled() || binding == null) return;
                binding.shimmerViewContainer.stopShimmer();
                binding.shimmerViewContainer.setVisibility(View.GONE);
                binding.recyclerView.setVisibility(View.VISIBLE);
                if (!isFinishing()) {
                    activeSnackbar = Snackbar.make(findViewById(android.R.id.content), getString(R.string.error_msg), Snackbar.LENGTH_LONG);
                    activeSnackbar.show();
                }
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.nav_toll_menu, menu);
        menu.getItem(0).setVisible(false);
        menu.getItem(2).setVisible(false);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.nav_logout) {
            prefManager.setIsUserLogin(false);
            startActivity(new Intent(NewConnection.this, LoginActivity.class));
            finish();
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onRefresh() {
        if (refreshHandler != null && refreshRunnable != null) {
            refreshHandler.removeCallbacks(refreshRunnable);
        }

        refreshHandler = new Handler(Looper.getMainLooper());
        refreshRunnable = new Runnable() {
            @Override
            public void run() {
                if (!isFinishing() && binding != null) {
                    getNewConnection();
                    Snackbar.make(binding.getRoot(), "List Update", Snackbar.LENGTH_LONG).show();
                }
            }
        };
        refreshHandler.postDelayed(refreshRunnable, 3000);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (newConnectionCall != null && !newConnectionCall.isCanceled()) {
            newConnectionCall.cancel();
        }

        if (refreshHandler != null && refreshRunnable != null) {
            refreshHandler.removeCallbacks(refreshRunnable);
        }

        if (activeSnackbar != null && activeSnackbar.isShown()) {
            activeSnackbar.dismiss();
        }

        if (binding != null) {
            binding.shimmerViewContainer.stopShimmer();
            binding = null;
        }

        newConnectionAdapter = null;
    }
}