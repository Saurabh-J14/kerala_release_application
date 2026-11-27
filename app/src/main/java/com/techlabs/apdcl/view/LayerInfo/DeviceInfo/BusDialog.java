package com.techlabs.apdcl.view.LayerInfo.DeviceInfo;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;

import com.google.gson.JsonObject;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.databinding.DialogBusInfoBinding;
import com.techlabs.apdcl.models.device.Bus;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;

import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BusDialog extends Dialog {

    private final Context mainContext;
    private final String deviceNumber;
    private DialogBusInfoBinding binding;
    private PrefManager prefManager;

    public BusDialog(@NonNull Context context, String deviceNumber) {
        super(context);
        this.mainContext = context;
        this.deviceNumber = deviceNumber;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DialogBusInfoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        View root = Objects.requireNonNull(getWindow()).getDecorView().getRootView();
        root.setBackground(getContext().getDrawable(R.drawable.pop_layout_background));
        prefManager = new PrefManager(mainContext);
        binding.headerTitle.setText("Bus");
        binding.imgClose.setOnClickListener(v -> dismiss());
        getBusInfo();
    }

    private void getBusInfo() {
        binding.shimmerView.setVisibility(View.VISIBLE);
        binding.shimmerView.startShimmer();
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("DeviceNumber", deviceNumber);
        jsonObject.addProperty("DeviceType", "Bus");
        jsonObject.addProperty("UserType", prefManager.getUserType());
        if (prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
            jsonObject.addProperty("type", "ssxt");
            jsonObject.addProperty("id", prefManager.getFileName());
            jsonObject.addProperty("application_id", prefManager.getApplicationID());
            jsonObject.addProperty("filename", prefManager.getFileName());
        } else if (prefManager.getEditMode().equalsIgnoreCase("SXST")) {
            jsonObject.addProperty("type", "ssxt");
            jsonObject.addProperty("id", prefManager.getApplicationID());
        } else {
            jsonObject.addProperty("CYMDBNET", prefManager.getDBName());
        }
        ApiInterface apiInterface = RetrofitClient.getClient(mainContext).create(ApiInterface.class);
        Call<Bus> call;
        if (prefManager.getEditMode().equalsIgnoreCase("SXST") || prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
            call = apiInterface.getSXSTBusData(jsonObject);
        } else {
            call = apiInterface.getBusData(jsonObject);
        }
        call.enqueue(new Callback<Bus>() {
            @Override
            public void onResponse(@NonNull Call<Bus> call, @NonNull Response<Bus> response) {
                if (!isShowing()) return;
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                if (response.code() == 200 && response.body() != null && response.body().getOutput() != null) {
                    Bus.Output output = response.body().getOutput();
                    binding.busInfoLayout.setVisibility(View.VISIBLE);
                    binding.busDeviceNumberTv.setText(deviceNumber);
                    binding.busNodeIdTv.setText(output.getNodeId() != null ? output.getNodeId() : "-");
                    binding.busNetworkIdTv.setText(output.getNetworkId() != null ? output.getNetworkId() : "-");
                    binding.busX1Tv.setText(output.getX1() != null ? String.valueOf(output.getX1()) : "-");
                    binding.busY1Tv.setText(output.getY1() != null ? String.valueOf(output.getY1()) : "-");
                    binding.busX2Tv.setText(output.getX2() != null ? String.valueOf(output.getX2()) : "-");
                    binding.busY2Tv.setText(output.getY2() != null ? String.valueOf(output.getY2()) : "-");
                    binding.busWidthTv.setText(output.getWidth() != null ? String.valueOf(output.getWidth()) : "-");
                } else {
                    binding.busEmptyTv.setText(response.message() + " - " + response.code());
                    binding.busEmptyTv.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(@NonNull Call<Bus> call, @NonNull Throwable t) {
                if (!isShowing()) return;
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.busEmptyTv.setText(mainContext.getString(R.string.error_msg));
                binding.busEmptyTv.setVisibility(View.VISIBLE);
            }
        });
    }
}
