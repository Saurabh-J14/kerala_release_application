package com.techlabs.apdcl.view.LayerInfo.fragments;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.gson.JsonObject;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.Utils.ResponseDataUtils;
import com.techlabs.apdcl.databinding.BreakerMoreinfoLayoutBinding;
import com.techlabs.apdcl.models.device.ShuntCapacitor;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CapacitorFragment extends Fragment {

    private Context mainContext;
    private BreakerMoreinfoLayoutBinding binding;
    private PrefManager prefManager;
    private String networkId;
    private String voltage;
    private String deviceNumber;
    private String deviceType;
    private Dialog dialog;

    public CapacitorFragment(Context context, Dialog dialog, String networkId, String voltage, String deviceNumber, String deviceType) {
        this.mainContext = context;
        this.dialog = dialog;
        this.networkId = networkId;
        this.voltage = voltage;
        this.deviceNumber = deviceNumber;
        this.deviceType = deviceType;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = BreakerMoreinfoLayoutBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @SuppressLint({"UseCompatLoadingForDrawables", "SetTextI18n"})
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        prefManager = new PrefManager(mainContext);

        binding.btnLayout.setVisibility(View.GONE);
        binding.sectionLayout.setVisibility(View.GONE);
        binding.phaseLayout.setVisibility(View.GONE);
        binding.imgClose.setVisibility(View.GONE);
        binding.headerLayout.setVisibility(View.GONE);
        binding.shuntCapacitorInfoLayout.setVisibility(View.VISIBLE);
        binding.editBreakerLayout.setVisibility(View.GONE);
        binding.okbtns.setVisibility(View.GONE);
        binding.canclebtns.setVisibility(View.GONE);

        binding.shimmerView.startShimmer();

        if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(mainContext)) {
            getCapacitorInfo();
        }
    }

    private void getCapacitorInfo() {
        binding.shuntCapacitorInfoLayout.setVisibility(View.GONE);
        binding.shimmerView.setVisibility(View.VISIBLE);
        binding.shimmerView.startShimmer();
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("DeviceNumber", deviceNumber);
        jsonObject.addProperty("DeviceType", deviceType);
        jsonObject.addProperty("UserType", prefManager.getUserType());
        jsonObject.addProperty("CYMDBNET", prefManager.getDBName());
        ApiInterface apiInterface = RetrofitClient.getClient(mainContext).create(ApiInterface.class);
        Call<ShuntCapacitor> call = apiInterface.getShuntCapacitorData(jsonObject);
        call.enqueue(new Callback<ShuntCapacitor>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onResponse(@NonNull Call<ShuntCapacitor> call, @NonNull Response<ShuntCapacitor> response) {
                binding.shuntCapacitorInfoLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                if (response.code() == 200) {
                    try {
                        ShuntCapacitor shuntCapacitor = response.body();
                        assert shuntCapacitor != null;
                        if (shuntCapacitor.getOutput() != null) {
                            if (!shuntCapacitor.getOutput().getSectionId().isEmpty() && !shuntCapacitor.getOutput().getSectionId().equals("null") && shuntCapacitor.getOutput().getSectionId() != null) {
                                binding.sectionTv.setText(shuntCapacitor.getOutput().getSectionId());
                            }

                            if (shuntCapacitor.getOutput().getPhase() != null) {
                                if (shuntCapacitor.getOutput().getPhase() == 7) {
                                    binding.aChkBox.setChecked(true);
                                    binding.bChkBox.setChecked(true);
                                    binding.cChkBox.setChecked(true);
                                    binding.fxAPhase.setChecked(true);
                                    binding.fxBPhase.setChecked(true);
                                    binding.fxCPhase.setChecked(true);
                                    binding.switchedAPhase.setChecked(true);
                                    binding.switchedBPhase.setChecked(true);
                                    binding.switchedCPhase.setChecked(true);
                                } else if (shuntCapacitor.getOutput().getPhase() == 1) {
                                    binding.aChkBox.setChecked(true);
                                    binding.bChkBox.setChecked(false);
                                    binding.cChkBox.setChecked(false);
                                    binding.fxAPhase.setChecked(true);
                                    binding.fxBPhase.setChecked(false);
                                    binding.fxCPhase.setChecked(false);
                                    binding.switchedAPhase.setChecked(true);
                                    binding.switchedBPhase.setChecked(false);
                                    binding.switchedCPhase.setChecked(false);
                                } else if (shuntCapacitor.getOutput().getPhase() == 2) {
                                    binding.bChkBox.setChecked(true);
                                    binding.cChkBox.setChecked(false);
                                    binding.aChkBox.setChecked(false);
                                    binding.fxAPhase.setChecked(false);
                                    binding.fxBPhase.setChecked(true);
                                    binding.fxCPhase.setChecked(false);
                                    binding.switchedAPhase.setChecked(false);
                                    binding.switchedBPhase.setChecked(true);
                                    binding.switchedCPhase.setChecked(false);
                                } else if (shuntCapacitor.getOutput().getPhase() == 3) {
                                    binding.cChkBox.setChecked(true);
                                    binding.aChkBox.setChecked(false);
                                    binding.bChkBox.setChecked(false);
                                    binding.fxAPhase.setChecked(false);
                                    binding.fxBPhase.setChecked(false);
                                    binding.fxCPhase.setChecked(true);
                                    binding.switchedAPhase.setChecked(false);
                                    binding.switchedBPhase.setChecked(false);
                                    binding.switchedCPhase.setChecked(true);
                                }
                            }

                            if (shuntCapacitor.getOutput().getZoneId() != null) {
                                binding.zoneTv.setText(shuntCapacitor.getOutput().getZoneId());
                            }

                            if (!shuntCapacitor.getOutput().getEquipmentId().isEmpty() && !shuntCapacitor.getOutput().getEquipmentId().equals("null") && shuntCapacitor.getOutput().getEquipmentId() != null) {
                                binding.shuntTyeTv.setText(shuntCapacitor.getOutput().getEquipmentId());
                            }

                            if (!shuntCapacitor.getOutput().getDeviceNumber().isEmpty() && !shuntCapacitor.getOutput().getDeviceNumber().equals("null") && shuntCapacitor.getOutput().getDeviceNumber() != null) {
                                binding.shuntNumberTv.setText(shuntCapacitor.getOutput().getDeviceNumber());
                            }

                            if (shuntCapacitor.getOutput().getStatus() != null) {
                                if (shuntCapacitor.getOutput().getStatus() == 0) {
                                    binding.shuntStatusTv.setText("Connected");
                                } else if (shuntCapacitor.getOutput().getStatus() == 1) {
                                    binding.shuntStatusTv.setText("DisConnected");
                                } else {
                                    binding.shuntStatusTv.setText("By Passed");
                                }
                            }

                            if (shuntCapacitor.getOutput().getLocation() != null) {
                                if (shuntCapacitor.getOutput().getLocation() == 1) {
                                    binding.shuntLengthTv.setText("At From Node");
                                } else if (shuntCapacitor.getOutput().getLocation() == 2) {
                                    binding.shuntLengthTv.setText("At To Node");
                                } else {
                                    binding.shuntLengthTv.setText("At Middle Node");
                                }
                            }

                            if (shuntCapacitor.getOutput().getKvln() != null) {
                                binding.shuntRatedVoltageTv.setText(shuntCapacitor.getOutput().getKvln() + " " + "KVLN");
                            }

                            if (shuntCapacitor.getOutput().getInterruptingRating() != null) {
                                binding.shuntInterruptingRatingTv.setText(shuntCapacitor.getOutput().getInterruptingRating() + " " + "A");
                            }

                            if (shuntCapacitor.getOutput().getRatedKVAR() != null) {
                                binding.shuntRatedPowerTv.setText(shuntCapacitor.getOutput().getRatedKVAR() + " " + "Kvar");
                                binding.switchRatedPowerTv.setText(shuntCapacitor.getOutput().getRatedKVAR() + " " + "Kvar");
                            }

                            if (shuntCapacitor.getOutput().getLossesKW() != null) {
                                binding.shuntLossesTv.setText(shuntCapacitor.getOutput().getLossesKW() + " " + "Kw");
                                binding.switchLossesTv.setText(shuntCapacitor.getOutput().getLossesKW() + " " + "Kw");
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<ShuntCapacitor> call, @NonNull Throwable t) {
                binding.shuntCapacitorInfoLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
            }
        });
    }

    public void dismiss() {
        if (dialog != null) {
            dialog.dismiss();
        }
    }
}
