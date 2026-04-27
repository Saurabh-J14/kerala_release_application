package com.techlabs.apdcl.Utils;

import android.content.Context;

import com.google.gson.JsonObject;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;

public class ExcelDownloadManager {

    private ApiInterface apiService;
    private PrefManager prefManager;
    private Context context;

    public ExcelDownloadManager(Context context, PrefManager prefManager) {
        this.context = context;
        this.prefManager = prefManager;
        apiService = RetrofitClient.getClient(context).create(ApiInterface.class);
    }

    public void downloadExcel(JsonObject jsonObject, Callback<ResponseBody> callback) {
        String token = prefManager.getAccessToken();
        Call<ResponseBody> call = apiService.downloadExcel(jsonObject);
        call.enqueue(callback);
    }
}
