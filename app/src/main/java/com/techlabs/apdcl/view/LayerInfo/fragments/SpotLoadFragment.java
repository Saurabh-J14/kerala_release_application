package com.techlabs.apdcl.view.LayerInfo.fragments;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.gson.JsonObject;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.Utils.ResponseDataUtils;
import com.techlabs.apdcl.databinding.SpotloadinfoLayoutBinding;
import com.techlabs.apdcl.models.device.SpotLoad;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;
import com.techlabs.apdcl.view.LayerInfo.DeviceInfo.CustomerDetailsDialog;
import com.techlabs.apdcl.view.LayerInfo.LineInfo.CableMoreInfoDialog;
import com.techlabs.apdcl.view.LayerInfo.LineInfo.OverHeadMoreInfoDialog;
import com.techlabs.apdcl.view.LayerInfo.LineInfo.UnbalanceMoreInfoDialog;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SpotLoadFragment extends Fragment {

    private Context mainContext;
    private SpotloadinfoLayoutBinding binding;
    private PrefManager prefManager;
    private String networkId;
    private String voltage;
    private String deviceNumber;
    private String deviceType;
    private Dialog dialog;
    private List<SpotLoad.Output.CustomerData> customerData = new ArrayList<>();
    private String location;
    private String loadType;
    private String sectionId;
    private String fromNodeId;

    public SpotLoadFragment(Context context, Dialog dialog, String networkId, String voltage, String deviceNumber, String deviceType) {
        this.mainContext = context;
        this.dialog = dialog;
        this.networkId = networkId;
        this.voltage = voltage;
        this.deviceNumber = deviceNumber;
        this.deviceType = "SpotLoad".equalsIgnoreCase(deviceType) ? "20" :deviceType;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = SpotloadinfoLayoutBinding.inflate(inflater, container, false);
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
        binding.spotLoadInfoLayout.setVisibility(View.VISIBLE);
        binding.editSpotloadLayout.setVisibility(View.GONE);
        binding.okbtns.setVisibility(View.GONE);
        binding.canclebtns.setVisibility(View.GONE);

        binding.customDetails.setOnClickListener(v -> {
            if (!binding.spNumberTv.getText().toString().trim().isEmpty()) {
                if (customerData != null && !customerData.isEmpty()) {
                    String phase = null;
                    if (dialog instanceof CableMoreInfoDialog) {
                        phase = ((CableMoreInfoDialog) dialog).getPhaseString();
                    } else if (dialog instanceof OverHeadMoreInfoDialog) {
                        phase = ((OverHeadMoreInfoDialog) dialog).getPhaseString();
                    } else if (dialog instanceof UnbalanceMoreInfoDialog) {
                        phase = ((UnbalanceMoreInfoDialog) dialog).getPhaseString();
                    }

                    CustomerDetailsDialog customerDetailsDialog = new CustomerDetailsDialog(mainContext, customerData, deviceNumber, location, loadType, sectionId, fromNodeId, networkId, phase,false);
                    customerDetailsDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
                        @Override
                        public void onDismiss(DialogInterface dialog) {
                            if (binding != null && ResponseDataUtils.checkInternetConnectionAndInternetAccess(mainContext)) {
                                getSpotLoadInfo();
                            }
                        }
                    });
                    customerDetailsDialog.show();
                }
            }
        });

        binding.shimmerView.startShimmer();


        if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(mainContext)) {
            getSpotLoadInfo();
        }
    }

    private void getSpotLoadInfo() {
        binding.spotLoadInfoLayout.setVisibility(View.GONE);
        binding.shimmerView.setVisibility(View.VISIBLE);
        binding.shimmerView.startShimmer();
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("DeviceNumber", deviceNumber);
        jsonObject.addProperty("DeviceType", deviceType);
        jsonObject.addProperty("UserType", prefManager.getUserType());
        if (prefManager.getEditMode().equalsIgnoreCase("SXST")) {
            jsonObject.addProperty("type", "ssxt");
            jsonObject.addProperty("id", prefManager.getApplicationID());
        } else if (prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
            jsonObject.addProperty("type", "ssxt");
            jsonObject.addProperty("application_id", prefManager.getApplicationID());
            jsonObject.addProperty("filename", prefManager.getFileName());
        } else {
            jsonObject.addProperty("CYMDBNET", prefManager.getDBName());
        }
        ApiInterface apiInterface = RetrofitClient.getClient(mainContext).create(ApiInterface.class);
        Call<SpotLoad> call;
        if (prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")){
            call = apiInterface.getSXSTSpotLoadData(jsonObject);
        }else {
            call = apiInterface.getSpotLoadData(jsonObject);
        }
        call.enqueue(new Callback<SpotLoad>() {
            @SuppressLint({"SetTextI18n", "DefaultLocale"})
            @Override
            public void onResponse(@NonNull Call<SpotLoad> call, @NonNull Response<SpotLoad> response) {
                binding.spotLoadInfoLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                if (response.code() == 200) {
                    try {
                        SpotLoad spotLoad = response.body();
                        assert spotLoad != null;
                         if (spotLoad.getOutput() != null && !spotLoad.getOutput().isEmpty()) {
                            customerData = spotLoad.getOutput().get(0).getCustomerData();
                            location = spotLoad.getOutput().get(0).getLocation() != null ? spotLoad.getOutput().get(0).getLocation().toString() : "0";
                            loadType = spotLoad.getOutput().get(0).getLoadValueType();
                            sectionId = spotLoad.getOutput().get(0).getSectionId();
                             fromNodeId = spotLoad.getOutput().get(0).getFromNodeId();

                             if (spotLoad.getOutput().get(0).getDeviceNumber() != null) {
                                 binding.spNumberTv.setText(spotLoad.getOutput().get(0).getDeviceNumber());
                             }

                             if (spotLoad.getOutput().get(0).getCustomerData() != null) {
                                 binding.customerNum.setText(spotLoad.getOutput().get(0).getNumberOfCustomer().toString());
                             }

                             if (spotLoad.getOutput().get(0).getLocation() != null) {
                                 if (spotLoad.getOutput().get(0).getLocation() == 1) {
                                     binding.locationTv.setText("At From Node");
                                 } else if (spotLoad.getOutput().get(0).getLocation() == 2) {
                                     binding.locationTv.setText("At To Node");
                                 } else {
                                     binding.locationTv.setText("At Middle Node");
                                 }
                             }

                             if (spotLoad.getOutput().get(0).getCustomerData().get(0).getConsumerClassId() != null) {
                                 binding.spCustomerTypeTv.setText(spotLoad.getOutput().get(0).getCustomerData().get(0).getConsumerClassId());
                             }
                             if (spotLoad.getOutput().get(0).getCustomerData().get(0).getLoadYear() != null) {
                                 binding.spYearTv.setText(spotLoad.getOutput().get(0).getCustomerData().get(0).getLoadYear());
                             }
                             //Node Data
                             if (spotLoad.getOutput().get(0).getFromNodeId() != null && !spotLoad.getOutput().get(0).getFromNodeId().isEmpty() && !spotLoad.getOutput().get(0).getFromNodeId().equals("null")) {
                                 binding.idFromNodesTv.setText(spotLoad.getOutput().get(0).getFromNodeId());
                                 fromNodeId = spotLoad.getOutput().get(0).getFromNodeId();
                             }

                             if (spotLoad.getOutput().get(0).getFromNodeX() != null) {
                                 binding.xFromNodesTv.setText(spotLoad.getOutput().get(0).getFromNodeX().toString());
                             }

                             if (spotLoad.getOutput().get(0).getFromNodeY() != null) {
                                 binding.yFromNodesTv.setText(spotLoad.getOutput().get(0).getFromNodeY().toString());
                             }

                             if (spotLoad.getOutput().get(0).getToNodeId() != null && !spotLoad.getOutput().get(0).getToNodeId().isEmpty() && !spotLoad.getOutput().get(0).getToNodeId().equals("null")) {
                                 binding.idToNodeTv.setText(spotLoad.getOutput().get(0).getToNodeId());
                             }

                             if (spotLoad.getOutput().get(0).getToNodeX() != null) {
                                 binding.xToNodeTv.setText(spotLoad.getOutput().get(0).getToNodeX().toString());
                             }

                             if (spotLoad.getOutput().get(0).getToNodeY() != null) {
                                 binding.yToNodesTv.setText(spotLoad.getOutput().get(0).getToNodeY().toString());
                             }

                             if (!spotLoad.getOutput().get(0).getSectionId().isEmpty() && !spotLoad.getOutput().get(0).getSectionId().equals("null") && spotLoad.getOutput().get(0).getSectionId() != null) {
                                 binding.sectionIdTv.setText(spotLoad.getOutput().get(0).getSectionId());
                             }

                            if (spotLoad.getOutput().get(0).getCustomerData().get(0).getPhase().get7() != null) {
                                if (spotLoad.getOutput().get(0).getCustomerData().get(0).getPhase().get7() == 0) {
                                    binding.singlePhaseCheckedLayout.setVisibility(View.VISIBLE);
                                    binding.threePhaseCheckedLayout.setVisibility(View.GONE);

                                    if (spotLoad.getOutput().get(0).getCustomerData().get(0).getPhase().get1() == 1) {
                                        binding.aChkBox.setChecked(true);
                                    } else {
                                        binding.aChkBox.setChecked(false);
                                    }

                                    if (spotLoad.getOutput().get(0).getCustomerData().get(0).getPhase().get2() == 1) {
                                        binding.bChkBox.setChecked(true);
                                    } else {
                                        binding.bChkBox.setChecked(false);
                                    }

                                    if (spotLoad.getOutput().get(0).getCustomerData().get(0).getPhase().get3() == 1) {
                                        binding.cChkBox.setChecked(true);
                                    } else {
                                        binding.cChkBox.setChecked(false);
                                    }

                                    float apA = 0.0f, apB = 0.0f, apC = 0.0f;
                                    if (spotLoad.getOutput().get(0).getCustomerData().get(0).getActualKW().get1() != null) {
                                        binding.apATv.setText(String.format("%.2f", apA = Float.parseFloat(spotLoad.getOutput().get(0).getCustomerData().get(0).getActualKW().get1().toString())));
                                    }

                                    if (spotLoad.getOutput().get(0).getCustomerData().get(0).getActualKW().get2() != null) {
                                        binding.apBTv.setText(String.format("%.2f", apB = Float.parseFloat(spotLoad.getOutput().get(0).getCustomerData().get(0).getActualKW().get2().toString())));
                                    }

                                    if (spotLoad.getOutput().get(0).getCustomerData().get(0).getActualKW().get3() != null) {
                                        binding.apCTv.setText(String.format("%.2f", apC = Float.parseFloat(spotLoad.getOutput().get(0).getCustomerData().get(0).getActualKW().get3().toString())));
                                    }
                                    float totalAP = apA + apB + apC;
                                    binding.apTotalTv.setText(String.format("%.2f", totalAP));

                                    float pfA = 0.0f, pfB = 0.0f, pfC = 0.0f;
                                    if (spotLoad.getOutput().get(0).getCustomerData().get(0).getPowerFactor().get1() != null) {
                                        binding.pfATv.setText(String.format("%.2f", pfA = Float.parseFloat(spotLoad.getOutput().get(0).getCustomerData().get(0).getPowerFactor().get1().toString())));
                                    }

                                    if (spotLoad.getOutput().get(0).getCustomerData().get(0).getPowerFactor().get2() != null) {
                                        binding.pfBTv.setText(String.format("%.2f", pfB = Float.parseFloat(spotLoad.getOutput().get(0).getCustomerData().get(0).getPowerFactor().get2().toString())));
                                    }

                                    if (spotLoad.getOutput().get(0).getCustomerData().get(0).getPowerFactor().get3() != null) {
                                        binding.pfCTv.setText(String.format("%.2f", pfC = Float.parseFloat(spotLoad.getOutput().get(0).getCustomerData().get(0).getPowerFactor().get3().toString())));
                                    }
                                    float totalPF = pfA + pfB + pfC;
                                    binding.pfTotalTv.setText(String.format("%.2f", totalPF));

                                    float kwhA = 0.0f, kwhB = 0.0f, kwhC = 0.0f;
                                    if (spotLoad.getOutput().get(0).getCustomerData().get(0).getKWH().get1() != null) {
                                        binding.ConsATv.setText(String.format("%.2f", kwhA = Float.parseFloat(spotLoad.getOutput().get(0).getCustomerData().get(0).getKWH().get1().toString())));
                                    }
                                    if (spotLoad.getOutput().get(0).getCustomerData().get(0).getKWH().get2() != null) {
                                        binding.ConsBTv.setText(String.format("%.2f", kwhB = Float.parseFloat(spotLoad.getOutput().get(0).getCustomerData().get(0).getKWH().get2().toString())));
                                    }
                                    if (spotLoad.getOutput().get(0).getCustomerData().get(0).getKWH().get3() != null) {
                                        binding.ConsCTv.setText(String.format("%.2f", kwhC = Float.parseFloat(spotLoad.getOutput().get(0).getCustomerData().get(0).getKWH().get1().toString())));
                                    }
                                    float totalKWH = kwhA + kwhB + kwhC;
                                    binding.ConsTotalTv.setText(String.format("%.2f kWh", totalKWH));

                                    float kvaA = 0.0f, kvaB = 0.0f, kvaC = 0.0f;
                                    if (spotLoad.getOutput().get(0).getCustomerData().get(0).getConnectedKVA().get1() != null) {
                                        binding.ccATv.setText(String.format("%.2f", kvaA = Float.parseFloat(spotLoad.getOutput().get(0).getCustomerData().get(0).getConnectedKVA().get1().toString())));
                                    }

                                    if (spotLoad.getOutput().get(0).getCustomerData().get(0).getConnectedKVA().get2() != null) {
                                        binding.ccBTv.setText(String.format("%.2f", kvaB = Float.parseFloat(spotLoad.getOutput().get(0).getCustomerData().get(0).getConnectedKVA().get2().toString())));
                                    }

                                    if (spotLoad.getOutput().get(0).getCustomerData().get(0).getConnectedKVA().get3() != null) {
                                        binding.ccCTv.setText(String.format("%.2f", kvaC = Float.parseFloat(spotLoad.getOutput().get(0).getCustomerData().get(0).getConnectedKVA().get3().toString())));
                                    }
                                    float totalKVA = kvaA + kvaB + kvaC;
                                    binding.ccTotalTv.setText(String.format("%.2f kVA", totalKVA));
                                } else {
                                    binding.singlePhaseCheckedLayout.setVisibility(View.GONE);
                                    binding.threePhaseCheckedLayout.setVisibility(View.VISIBLE);

                                    binding.aChkBox.setChecked(true);
                                    binding.bChkBox.setChecked(true);
                                    binding.cChkBox.setChecked(true);

                                    if (spotLoad.getOutput().get(0).getCustomerData().get(0).getActualKW().get7() != null) {
                                        binding.spApparentPowerTv.setText(String.format("%.2f", Float.parseFloat(spotLoad.getOutput().get(0).getCustomerData().get(0).getActualKW().get7().toString())) + " " + "kVA");
                                    }

                                    if (spotLoad.getOutput().get(0).getCustomerData().get(0).getPowerFactor().get7() != null) {
                                        binding.spPowerFactorTv.setText(String.format("%.2f", Float.parseFloat(spotLoad.getOutput().get(0).getCustomerData().get(0).getPowerFactor().get7().toString())) + " " + "%");
                                    }

                                    if (spotLoad.getOutput().get(0).getCustomerData().get(0).getKWH().get7() != null) {
                                        binding.spConsumptionTv.setText(spotLoad.getOutput().get(0).getCustomerData().get(0).getKWH().get7().toString() + " " + "kWh");
                                    }

                                    if (spotLoad.getOutput().get(0).getCustomerData().get(0).getConnectedKVA().get7() != null) {
                                        binding.spConnectedCapacityTv.setText(String.format("%.2f", Float.parseFloat(spotLoad.getOutput().get(0).getCustomerData().get(0).getConnectedKVA().get7().toString())) + " " + "kVA");
                                    }
                                }
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<SpotLoad> call, @NonNull Throwable t) {
                binding.spotLoadInfoLayout.setVisibility(View.VISIBLE);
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
