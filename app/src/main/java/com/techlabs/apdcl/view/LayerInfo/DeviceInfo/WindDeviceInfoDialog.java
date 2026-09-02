package com.techlabs.apdcl.view.LayerInfo.DeviceInfo;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.airbnb.lottie.LottieAnimationView;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.Utils.ResponseDataUtils;
import com.techlabs.apdcl.databinding.WindDeviceDialogBinding;
import com.techlabs.apdcl.models.Line.Cable;
import com.techlabs.apdcl.models.Line.Overhead;
import com.techlabs.apdcl.models.Line.Unbalanced;
import com.techlabs.apdcl.models.device.Wind;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;

import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class WindDeviceInfoDialog extends Dialog {

    private final Context mainContext;
    private String networkId;
    private String voltage;
    private String deviceNumber;
    private String deviceType;
    private boolean isSxstDevice;
    private String sxstId;
    private String applicationId;
    private String fileName;
    private boolean lineIsORM;
    private WindDeviceDialogBinding binding;
    private PrefManager prefManager;
    private JsonObject requestObject = new JsonObject();

    public WindDeviceInfoDialog(@NonNull Context context, String networkId, String voltage, String deviceNumber, String deviceType, boolean isSxstDevice, String sxstId, String applicationId, String fileName) {
        super(context);
        this.mainContext = context;
        this.networkId = networkId;
        this.voltage = voltage;
        this.deviceNumber = deviceNumber;
        this.deviceType = deviceType;
        this.isSxstDevice = isSxstDevice;
        this.sxstId = sxstId;
        this.applicationId = applicationId;
        this.fileName = fileName;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = WindDeviceDialogBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        View root = Objects.requireNonNull(getWindow()).getDecorView().getRootView();
        root.setBackground(getContext().getDrawable(R.drawable.pop_layout_background));
        prefManager = new PrefManager(mainContext);

        binding.btnLayout.setBackground(getContext().getDrawable(R.drawable.background_layout));
        binding.bessBtn.setText("WESC");
        binding.bessBtn.setBackground(getContext().getDrawable(R.drawable.pop_btn_background));
        binding.bessBtn.setTextColor(getContext().getColor(R.color.black));
        binding.cableBtn.setVisibility(View.GONE);
        binding.cableBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
        binding.cableBtn.setTextColor(getContext().getColor(R.color.white));
        binding.nodeBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
        binding.nodeBtn.setTextColor(getContext().getColor(R.color.white));
        binding.headerTitle.setText("WESC");
        binding.winddeviceinfo.setVisibility(View.VISIBLE);
        binding.cableInfoLayout.setVisibility(View.GONE);
        binding.overheadInfoLayout.setVisibility(View.GONE);
        binding.unbalanceInfoLayout.setVisibility(View.GONE);
        binding.nodeInfoLayout.setVisibility(View.GONE);

        binding.imgClose.setOnClickListener(v -> dismiss());
        binding.bessBtn.setOnClickListener(v -> {
            setActiveBtn(binding.bessBtn);
            setInactiveBtn(binding.cableBtn);
            setInactiveBtn(binding.nodeBtn);

            binding.winddeviceinfo.setVisibility(View.VISIBLE);
            binding.cableInfoLayout.setVisibility(View.GONE);
            binding.overheadInfoLayout.setVisibility(View.GONE);
            binding.unbalanceInfoLayout.setVisibility(View.GONE);
            binding.nodeInfoLayout.setVisibility(View.GONE);
            binding.headerTitle.setText("WESC");
        });
        binding.nodeBtn.setOnClickListener(v -> {
            setActiveBtn(binding.nodeBtn);
            setInactiveBtn(binding.bessBtn);
            setInactiveBtn(binding.cableBtn);

            binding.nodeInfoLayout.setVisibility(View.VISIBLE);
            binding.winddeviceinfo.setVisibility(View.GONE);
            binding.cableInfoLayout.setVisibility(View.GONE);
            binding.overheadInfoLayout.setVisibility(View.GONE);
            binding.unbalanceInfoLayout.setVisibility(View.GONE);
            binding.headerTitle.setText("Node");
        });
        binding.cableBtn.setOnClickListener(v -> {
            setActiveBtn(binding.cableBtn);
            setInactiveBtn(binding.bessBtn);
            setInactiveBtn(binding.nodeBtn);

            binding.winddeviceinfo.setVisibility(View.GONE);
            binding.nodeInfoLayout.setVisibility(View.GONE);

            String label = binding.cableBtn.getText().toString();

            if (label.equals("Cable")) {
                binding.cableInfoLayout.setVisibility(View.VISIBLE);
                binding.overheadInfoLayout.setVisibility(View.GONE);
                binding.unbalanceInfoLayout.setVisibility(View.GONE);
                binding.headerTitle.setText("Cable");

                if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(getContext())) {
                    if (!requestObject.toString().equals("{}")) getCableInfo();
                } else {
                    showNoInternetDialog();
                }
            } else if (label.equals("Balance")) {
                binding.overheadInfoLayout.setVisibility(View.VISIBLE);
                binding.cableInfoLayout.setVisibility(View.GONE);
                binding.unbalanceInfoLayout.setVisibility(View.GONE);
                binding.headerTitle.setText("Overhead Line Balanced");

                if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(getContext())) {
                    if (!requestObject.toString().equals("{}")) getOverheadInfo();
                } else {
                    showNoInternetDialog();
                }
            } else if (label.equals("UnBalance")) {
                binding.unbalanceInfoLayout.setVisibility(View.VISIBLE);
                binding.cableInfoLayout.setVisibility(View.GONE);
                binding.overheadInfoLayout.setVisibility(View.GONE);
                binding.headerTitle.setText("Overhead Line UnBalanced");

                if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(getContext())) {
                    if (!requestObject.toString().equals("{}")) getUnBalanceInfo();
                } else {
                    showNoInternetDialog();
                }

            } else {
                binding.cableInfoLayout.setVisibility(View.GONE);
                binding.overheadInfoLayout.setVisibility(View.GONE);
                binding.unbalanceInfoLayout.setVisibility(View.GONE);
            }
        });
        if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(getContext())) {
            getWindInfo();
        } else {
            showNoInternetDialog();
        }
    }

    private void setActiveBtn(TextView btn) {
        btn.setBackground(getContext().getDrawable(R.drawable.pop_btn_background));
        btn.setTextColor(getContext().getColor(R.color.black));
    }

    private void setInactiveBtn(TextView btn) {
        btn.setBackground(getContext().getDrawable(R.drawable.background_layout));
        btn.setTextColor(getContext().getColor(R.color.white));
    }

    private void getWindInfo() {
        binding.winddeviceinfo.setVisibility(View.GONE);
        binding.shimmerView.setVisibility(View.VISIBLE);
        binding.shimmerView.startShimmer();
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("DeviceNumber", deviceNumber);
        jsonObject.addProperty("DeviceType", deviceType);
        jsonObject.addProperty("UserType", prefManager.getUserType());
        boolean isORM = isSxstDevice;
        if (isSxstDevice) {
            jsonObject.addProperty("type", "ssxt");
            if (sxstId != null && !sxstId.isEmpty()) {
                jsonObject.addProperty("id", sxstId);
            }
        } else if (applicationId != null && !applicationId.isEmpty()) {
            isORM = true;
            jsonObject.addProperty("type", "ssxt");
            jsonObject.addProperty("application_id", applicationId);
            jsonObject.addProperty("filename", fileName);
        } else {
            jsonObject.addProperty("CYMDBNET", prefManager.getDBName());
        }
        ApiInterface apiInterface = RetrofitClient.getClient(mainContext).create(ApiInterface.class);
        Call<Wind> call = isORM ? apiInterface.getSXSTWindData(jsonObject) : apiInterface.getWindData(jsonObject);
        call.enqueue(new Callback<Wind>() {
            @Override
            public void onResponse(@NonNull Call<Wind> call, @NonNull Response<Wind> response) {
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                if (response.code() == 200 && response.body() != null && response.body().getOutput() != null) {
                    binding.winddeviceinfo.setVisibility(View.VISIBLE);
                    Wind.Output output = response.body().getOutput();
                    if (output.getDeviceTypeLine() != null) {
                        binding.cableBtn.setVisibility(View.VISIBLE);
                        binding.btnLayout.setWeightSum(3);

                        if (output.getDeviceTypeLine() == 1) {
                            binding.cableBtn.setText("Cable");
                        } else if (output.getDeviceTypeLine() == 2) {
                            binding.cableBtn.setText("Balance");
                        } else if (output.getDeviceTypeLine() == 17) {
                            binding.cableBtn.setText("UnBalance");
                        } else {
                            binding.cableBtn.setVisibility(View.GONE);
                            binding.btnLayout.setWeightSum(2);
                        }
                    } else {
                        // No line device — only Wind + Node
                        binding.cableBtn.setVisibility(View.GONE);
                        binding.btnLayout.setWeightSum(2);
                    }

                    if (output.getLineDeviceNumber() != null && output.getDeviceTypeLine() != null) {
                        requestObject.addProperty("DeviceNumber", output.getLineDeviceNumber());
                        requestObject.addProperty("DeviceType", output.getDeviceTypeLine().toString());
                        requestObject.addProperty("UserType", prefManager.getUserType());
                        lineIsORM = isSxstDevice;
                        if (isSxstDevice) {
                            requestObject.addProperty("type", "ssxt");
                            if (sxstId != null && !sxstId.isEmpty()) {
                                requestObject.addProperty("id", sxstId);
                            }
                        } else if (applicationId != null && !applicationId.isEmpty()) {
                            lineIsORM = true;
                            requestObject.addProperty("type", "ssxt");
                            requestObject.addProperty("application_id", applicationId);
                            requestObject.addProperty("filename", fileName);
                        } else {
                            requestObject.addProperty("CYMDBNET", prefManager.getDBName());
                        }
                    }
                    if (output.getSectionId() != null && !output.getSectionId().isEmpty() && !output.getSectionId().equals("null")) {
                        binding.sectionIdEdt.setText(output.getSectionId());
                    }
                    if (output.getEquipmentId() != null && !output.getEquipmentId().isEmpty() && !output.getEquipmentId().equals("null")) {
                        binding.shuntId.setText(output.getEquipmentId());
                    }
                    if (output.getDeviceNumber() != null && !output.getDeviceNumber().isEmpty() && !output.getDeviceNumber().equals("null")) {
                        binding.NumShunt.setText(output.getDeviceNumber());
                    }
                    if (output.getStatus() != null) {
                        if (output.getStatus() == 0) {
                            binding.shuntStatus.setText("Connected");
                        } else if (output.getStatus() == 1) {
                            binding.shuntStatus.setText("Disconnected");
                        } else {
                            binding.shuntStatus.setText(String.valueOf(output.getStatus()));
                        }
                    }
                    if (output.getLocation() != null) {
                        if (output.getLocation() == 1) {
                            binding.shuntLocation.setText("At From Node");
                        } else if (output.getLocation() == 2) {
                            binding.shuntLocation.setText("At To Node");
                        } else {
                            binding.shuntLocation.setText(" ");
                        }
                    }
                    boolean hasFromNode = output.getFromNodeId() != null
                            && !output.getFromNodeId().isEmpty()
                            && !output.getFromNodeId().equals("null");
                    boolean hasToNode = output.getToNodeId() != null
                            && !output.getToNodeId().isEmpty()
                            && !output.getToNodeId().equals("null");

                    if (hasFromNode) {
                        binding.idFromNodesTv.setText(output.getFromNodeId());
                    }
                    if (hasToNode) {
                        binding.idToNodeTv.setText(output.getToNodeId());
                    }
                    binding.corTypeChk.setChecked(hasFromNode || hasToNode);
                    if (output.getDeviceStage() != null) {
                        binding.stageShunt.setText(String.valueOf(output.getDeviceStage()));
                    }

                    if (output.getConnectionConfiguration() != null) {
                        binding.LoadModel.setText(String.valueOf(output.getConnectionConfiguration()));
                    }

                    if (output.getUseActivePowerControls() != null) {
                        binding.ActiveGeneration.setText(String.valueOf(output.getUseActivePowerControls()));
                        binding.aChksBox.setChecked(output.getUseActivePowerControls() == 1);
                    }

                    if (output.getGeneratorPowerFactorPercent() != null) {
                        binding.PowerFactor.setText(String.valueOf(output.getGeneratorPowerFactorPercent()));
                    } else if (output.getUseReactivePowerControls() != null) {
                        binding.PowerFactor.setText(String.valueOf(output.getUseReactivePowerControls()));
                    }

                    if (output.getRatedPowerKw() != null) {
                        binding.shuntLosses.setText(String.valueOf(output.getRatedPowerKw()));
                    }

                    if (output.getUseReactivePowerControls() != null) {
                        binding.bChksBox.setChecked(output.getUseReactivePowerControls() == 1);
                    }

                    binding.aChkBox.setChecked(false);
                    binding.bChkBox.setChecked(false);
                    binding.cChkBox.setChecked(false);
                    if (output.getPhase() != null) {
                        if (output.getPhase() == 7) {
                            binding.aChkBox.setChecked(true);
                            binding.bChkBox.setChecked(true);
                            binding.cChkBox.setChecked(true);

                        } else if (output.getPhase() == 1) {
                            binding.aChkBox.setChecked(true);

                        } else if (output.getPhase() == 2) {
                            binding.bChkBox.setChecked(true);

                        } else if (output.getPhase() == 3) {
                            binding.cChkBox.setChecked(true);

                        }
                    }
                } else {
                    Toast.makeText(mainContext, "Unable to load wind data", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Wind> call, @NonNull Throwable t) {
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.winddeviceinfo.setVisibility(View.VISIBLE);
                Toast.makeText(mainContext, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void getCableInfo() {
        binding.cableInfoLayout.setVisibility(View.GONE);
        binding.shimmerView.setVisibility(View.VISIBLE);
        binding.shimmerView.startShimmer();

        ApiInterface apiInterface = RetrofitClient.getClient(mainContext).create(ApiInterface.class);
        Call<Cable> call;
        if (prefManager.getEditMode().equalsIgnoreCase("SXST")){
            call = apiInterface.getSXSTCableData(requestObject);
        }else {
            call = apiInterface.getCableData(requestObject);
        }        call.enqueue(new Callback<Cable>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onResponse(@NonNull Call<Cable> call, @NonNull Response<Cable> response) {
                binding.cableInfoLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);

                if (response.code() == 200 && response.body() != null
                        && response.body().getOutput() != null) {
                    Cable.Output output = response.body().getOutput();

                    if (output.getSectionId() != null && !output.getSectionId().isEmpty()) {
                        binding.sectionIdEdt.setText(output.getSectionId());
                    }

                    if (output.getDeviceType() != null) {
                        if (output.getDeviceType() == 1) binding.typeTv.setText("Cable");
                        else if (output.getDeviceType() == 2) binding.typeTv.setText("OverHead");
                        else if (output.getDeviceType() == 23) binding.typeTv.setText("Unbalance");
                    }

                    if (output.getDeviceNumber() != null) {
                        binding.cnumberTv.setText(output.getDeviceNumber());
                    }

                    if (output.getStatus() != null) {
                        if (output.getStatus() == "0") binding.cstatusTv.setText("Connected");
                        else if (output.getStatus() == "1") binding.cstatusTv.setText("DisConnected");
                        else binding.cstatusTv.setText("By Passed");
                    }

                    if (output.getLength() != null) {
                        binding.clengthTv.setText(output.getLength() + " M");
                    }

                    if (output.getCableId() != null) {
                        binding.ccableIdTv.setText(output.getCableId());
                    }

                    if (output.getNumberOfCableInParallel() != null) {
                        binding.cnbCablePhaseTv.setText(output.getNumberOfCableInParallel());
                    }

                    if (output.getOperatingTemperature() != null) {
                        binding.condTempTv.setText(output.getOperatingTemperature() + " °F");
                    }

                    if (output.getCableType() != null) {
                        if (output.getCableType() == 0) {
                            binding.cableTypeTv.setText("1C");
                        } else if (output.getCableType() == 1) {
                            binding.cableTypeTv.setText("3C");
                        } else if (output.getCableType() == 2) {
                            binding.cableTypeTv.setText("3PLEX");
                        } else if (output.getCableType() == 3) {
                            binding.cableTypeTv.setText("4PLEX");
                        } else if (output.getCableType() == 4) {
                            binding.cableTypeTv.setText("Undefined");
                        } else if (output.getCableType() == 5) {
                            binding.cableTypeTv.setText("3C/G");
                        } else if (output.getCableType() == 6) {
                            binding.cableTypeTv.setText("2PLEX");
                        }
                    }

                    if (output.getMaterialID() != null) {
                        binding.conductorMaterialTv.setText(String.valueOf(output.getMaterialID()));
                    } else {
                        binding.conductorMaterialTv.setText("Default");
                    }

                    if (output.getCableSize() != null) {
                        binding.conductorSizeTv.setText(output.getCableSize() + " mm²");
                    }

                    if (output.getInsulationType() != null && !output.getInsulationType().equals("null")) {
                        binding.insulationTypeTv.setText(output.getInsulationType());
                    } else {binding.insulationTypeTv.setText("None");}

                    if (output.getFROMNodeId() != null && !output.getFROMNodeId().equals("null")) {
                        binding.idFromNodesTv.setText(output.getFROMNodeId());
                    }

                    if (output.getTONodeId() != null && !output.getTONodeId().equals("null")) {
                        binding.idToNodeTv.setText(output.getTONodeId());
                    }

                    binding.corTypeChk.setChecked(
                            (output.getToNodeId() != null && !output.getToNodeId().equals("null"))
                                    || (output.getFromNodeId() != null && !output.getFromNodeId().equals("null")));

                } else {
                    Toast.makeText(mainContext, "Unable to load cable data", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Cable> call, @NonNull Throwable t) {
                binding.cableInfoLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                Toast.makeText(mainContext, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void getOverheadInfo() {
        binding.overheadInfoLayout.setVisibility(View.GONE);
        binding.shimmerView.setVisibility(View.VISIBLE);
        binding.shimmerView.startShimmer();

        ApiInterface apiInterface = RetrofitClient.getClient(mainContext).create(ApiInterface.class);
        Call<Overhead> call;
        if (prefManager.getEditMode().equalsIgnoreCase("SXST")){
            call = apiInterface.getSXSTOverheadData(requestObject);
        }else {
            call = apiInterface.getOverheadData(requestObject);
        }
        call.enqueue(new Callback<Overhead>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onResponse(@NonNull Call<Overhead> call, @NonNull Response<Overhead> response) {
                binding.overheadInfoLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);

                if (response.code() == 200 && response.body() != null
                        && response.body().getOutput() != null) {
                    Overhead.Output output = response.body().getOutput();

                    if (output.getDeviceType() != null) {
                        if (output.getDeviceType() == 1) binding.overheadTyeTv.setText("Cable");
                        else if (output.getDeviceType() == 2)
                            binding.overheadTyeTv.setText("OverHead");
                        else if (output.getDeviceType() == 23)
                            binding.overheadTyeTv.setText("Unbalance");
                    }

                    if (output.getDeviceNumber() != null) {
                        binding.overheadNumberTv.setText(output.getDeviceNumber());
                    }

                    if (output.getStatus() != null) {
                        if (output.getStatus() == "0") binding.overheadStatusTv.setText("Connected");
                        else if (output.getStatus() == "1")
                            binding.overheadStatusTv.setText("DisConnected");
                        else binding.overheadStatusTv.setText("By Passed");
                    }

                    if (output.getLength() != null) {
                        binding.overheadLengthTv.setText(output.getLength() + " m");
                    }

                    if (output.getLineId() != null) {
                        binding.overheadLengthIdTv.setText(output.getLineId());
                    }

                    if (output.getNominalRating() != null) {
                        binding.ohNominalRating.setText(output.getNominalRating() + " A");
                    }

                    if (output.getPositiveSequenceResistance() != null) {
                        binding.positiveSequenceFirstTv.setText(output.getPositiveSequenceResistance() + " R + jXΩ/km");
                    }

                    if (output.getPositiveSequenceReactance() != null) {
                        binding.positiveSequenceSecondTv.setText(output.getPositiveSequenceReactance() + " G + jBµS/km");
                    }

                    if (output.getZeroSequenceResistance() != null) {
                        binding.zeroSequenceFirstTv.setText(output.getZeroSequenceResistance() + " R + jXΩ/km");
                    }

                    if (output.getZeroSequenceReactance() != null) {
                        binding.zeroSequenceSecondTv.setText(output.getZeroSequenceReactance() + " G + jBµS/km");
                    }

                    if (output.getFromNodeId() != null) {
                        binding.idFromNodesTv.setText(output.getFromNodeId());
                    }

                    if (output.getToNodeId() != null) {
                        binding.idToNodeTv.setText(output.getToNodeId());
                    }

                    binding.corTypeChk.setChecked(
                            (output.getFromNodeId() != null && !output.getFromNodeId().equals("null"))
                                    || (output.getToNodeId() != null && !output.getToNodeId().equals("null")));

                } else {
                    Toast.makeText(mainContext, "Unable to load balance data", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Overhead> call, @NonNull Throwable t) {
                binding.overheadInfoLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                Toast.makeText(mainContext, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void getUnBalanceInfo() {
        binding.unbalanceInfoLayout.setVisibility(View.GONE);
        binding.shimmerView.setVisibility(View.VISIBLE);
        binding.shimmerView.startShimmer();
        ApiInterface apiInterface = RetrofitClient.getClient(mainContext).create(ApiInterface.class);
        Call<Unbalanced> call = apiInterface.getUnbalancedData(requestObject);
        call.enqueue(new Callback<Unbalanced>() {
            @Override
            public void onResponse(@NonNull Call<Unbalanced> call, @NonNull Response<Unbalanced> response) {
                binding.unbalanceInfoLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);

                if (response.code() == 200 && response.body() != null
                        && response.body().getOutput() != null) {
                    Unbalanced.Output output = response.body().getOutput();

                    if (output.getDeviceType() != null) {
                        if (String.valueOf(output.getDeviceType()).equals("1"))
                            binding.untyeTv.setText("Cable");
                        else if (String.valueOf(output.getDeviceType()).equals("2"))
                            binding.untyeTv.setText("OverHead");
                        else if (String.valueOf(output.getDeviceType()).equals("23"))
                            binding.untyeTv.setText("Unbalance");
                    }

                    if (output.getDeviceNumber() != null) {
                        binding.unnumberTv.setText(output.getDeviceNumber());
                    }

                    if (output.getStatus() != null) {
                        if (output.getStatus() == "0") binding.unstatusTv.setText("Connected");
                        else if (output.getStatus() == "1")
                            binding.unstatusTv.setText("DisConnected");
                        else binding.unstatusTv.setText("By Passed");
                    }

                    if (output.getLength() != null) {
                        binding.unlengthTv.setText(output.getLength() + " m");
                    }

                    if (output.getLineId() != null) {
                        binding.unbalanceLineIdTv.setText(output.getLineId());
                    }

                    if (output.getFromNodeId() != null)
                        binding.idFromNodesTv.setText(output.getFromNodeId());
                    if (output.getFromNodeX() != null)
                        binding.xFromNodesTv.setText(String.valueOf(output.getFromNodeX()));
                    if (output.getFromNodeY() != null)
                        binding.yFromNodesTv.setText(String.valueOf(output.getFromNodeY()));
                    if (output.getToNodeId() != null)
                        binding.idToNodeTv.setText(output.getToNodeId());
                    if (output.getToNodeX() != null)
                        binding.xToNodeTv.setText(String.valueOf(output.getToNodeX()));
                    if (output.getToNodeY() != null)
                        binding.yToNodesTv.setText(String.valueOf(output.getToNodeY()));

                    binding.corTypeChk.setChecked(
                            (output.getToNodeId() != null && !output.getToNodeId().equals("null"))
                                    || (output.getFromNodeId() != null && !output.getFromNodeId().equals("null")));

                } else {
                    Toast.makeText(mainContext, "Unable to load unbalance data", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Unbalanced> call, @NonNull Throwable t) {
                binding.unbalanceInfoLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                Toast.makeText(mainContext, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showNoInternetDialog() {
        final Dialog dialog = new Dialog(getContext());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.no_internet_dialog);
        Objects.requireNonNull(dialog.getWindow())
                .setBackgroundDrawable(getContext().getDrawable(R.drawable.pop_background));
        LottieAnimationView lottieAnimationView = dialog.findViewById(R.id.animation_view);
        Button retryBtn = dialog.findViewById(R.id.btnDialog);
        lottieAnimationView.playAnimation();
        retryBtn.setOnClickListener(view -> {
            if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(getContext())) {
                dialog.dismiss();
                getWindInfo();
            }
        });
        dialog.setCanceledOnTouchOutside(false);
        dialog.setCancelable(false);
        dialog.show();
    }
}