package com.techlabs.apdcl.view.LayerInfo.DeviceInfo;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.airbnb.lottie.LottieAnimationView;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.Utils.ResponseDataUtils;
import com.techlabs.apdcl.databinding.ShuntreactordialogBinding;
import com.techlabs.apdcl.models.Line.Cable;
import com.techlabs.apdcl.models.Line.Overhead;
import com.techlabs.apdcl.models.Line.Unbalanced;
import com.techlabs.apdcl.models.ShuntReactorModel;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;

import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReactorDialog extends Dialog {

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
    private ShuntreactordialogBinding binding;
    private JsonObject requestObject = new JsonObject();
    private PrefManager prefManager;

    public ReactorDialog(@NonNull Context context, String networkId, String voltage, String deviceNumber, String deviceType) {
        this(context, networkId, voltage, deviceNumber, deviceType, false, null, null, null);
    }

    public ReactorDialog(@NonNull Context context, String networkId, String voltage, String deviceNumber, String deviceType, boolean isSxstDevice, String sxstId, String applicationId, String fileName) {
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

    @SuppressLint({"UseCompatLoadingForDrawables", "SetTextI18n"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ShuntreactordialogBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        View root = Objects.requireNonNull(getWindow()).getDecorView().getRootView();
        root.setBackground(getContext().getDrawable(R.drawable.pop_layout_background));
        prefManager = new PrefManager(mainContext);


        binding.btnLayout.setBackground(getContext().getDrawable(R.drawable.background_layout));
        binding.reactorBtn.setText("Reactor");
        binding.reactorBtn.setBackground(getContext().getDrawable(R.drawable.pop_btn_background));
        binding.reactorBtn.setTextColor(getContext().getColor(R.color.black));

        binding.cableBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
        binding.cableBtn.setTextColor(getContext().getColor(R.color.white));
        binding.nodeBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
        binding.nodeBtn.setTextColor(getContext().getColor(R.color.white));
        binding.headerTitle.setText("Shunt Reactor");
        binding.infoTitleTv.setText("Shunt Reactor");
        binding.shuntReactorDialog.setVisibility(View.VISIBLE);
        binding.editReactorLayout.setVisibility(View.GONE);
        binding.cableInfoLayout.setVisibility(View.GONE);
        binding.overheadInfoLayout.setVisibility(View.GONE);
        binding.unbalanceInfoLayout.setVisibility(View.GONE);
        binding.nodeInfoLayout.setVisibility(View.GONE);
        binding.imgClose.setOnClickListener(v -> dismiss());

        binding.reactorBtn.setOnClickListener(v -> {
            binding.reactorBtn.setBackground(getContext().getDrawable(R.drawable.pop_btn_background));
            binding.reactorBtn.setTextColor(getContext().getColor(R.color.black));
            binding.cableBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
            binding.cableBtn.setTextColor(getContext().getColor(R.color.white));
            binding.nodeBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
            binding.nodeBtn.setTextColor(getContext().getColor(R.color.white));

            binding.shuntReactorDialog.setVisibility(View.VISIBLE);
            binding.cableInfoLayout.setVisibility(View.GONE);
            binding.overheadInfoLayout.setVisibility(View.GONE);
            binding.unbalanceInfoLayout.setVisibility(View.GONE);
            binding.nodeInfoLayout.setVisibility(View.GONE);
            binding.headerTitle.setText("Shunt Reactor");
        });

        binding.nodeBtn.setOnClickListener(v -> {
            binding.nodeBtn.setBackground(getContext().getDrawable(R.drawable.pop_btn_background));
            binding.nodeBtn.setTextColor(getContext().getColor(R.color.black));
            binding.cableBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
            binding.cableBtn.setTextColor(getContext().getColor(R.color.white));
            binding.reactorBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
            binding.reactorBtn.setTextColor(getContext().getColor(R.color.white));

            binding.nodeInfoLayout.setVisibility(View.VISIBLE);
            binding.shuntReactorDialog.setVisibility(View.GONE);
            binding.cableInfoLayout.setVisibility(View.GONE);
            binding.overheadInfoLayout.setVisibility(View.GONE);
            binding.unbalanceInfoLayout.setVisibility(View.GONE);
            binding.headerTitle.setText("Node");
        });
        binding.cableBtn.setOnClickListener(v -> {
            binding.cableBtn.setBackground(getContext().getDrawable(R.drawable.pop_btn_background));
            binding.cableBtn.setTextColor(getContext().getColor(R.color.black));
            binding.nodeBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
            binding.nodeBtn.setTextColor(getContext().getColor(R.color.white));
            binding.reactorBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
            binding.reactorBtn.setTextColor(getContext().getColor(R.color.white));

            binding.shuntReactorDialog.setVisibility(View.GONE);
            binding.nodeInfoLayout.setVisibility(View.GONE);

            String label = binding.cableBtn.getText().toString();

            if (label.equals("Cable")) {
                binding.cableInfoLayout.setVisibility(View.VISIBLE);
                binding.overheadInfoLayout.setVisibility(View.GONE);
                binding.unbalanceInfoLayout.setVisibility(View.GONE);
                binding.headerTitle.setText("Cable");
                if (!requestObject.toString().contains("{}")) getCableInfo();

            } else if (label.equals("Balance")) {
                binding.overheadInfoLayout.setVisibility(View.VISIBLE);
                binding.cableInfoLayout.setVisibility(View.GONE);
                binding.unbalanceInfoLayout.setVisibility(View.GONE);
                binding.headerTitle.setText("Overhead Line Balanced");
                if (!requestObject.toString().contains("{}")) getOverheadInfo();

            } else if (label.equals("UnBalance")) {
                binding.overheadInfoLayout.setVisibility(View.GONE);
                binding.cableInfoLayout.setVisibility(View.GONE);
                binding.unbalanceInfoLayout.setVisibility(View.VISIBLE);
                binding.headerTitle.setText("Overhead Line UnBalanced");
                if (!requestObject.toString().contains("{}")) getUnBalanceInfo();
            }
        });

        if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(getContext())) {
            getShuntReactorInfo();
        } else {
            showNoInternetDialog();
        }
    }

    private void setActiveBtn(android.widget.TextView btn) {
        btn.setBackground(getContext().getDrawable(R.drawable.pop_btn_background));
        btn.setTextColor(getContext().getColor(R.color.black));
    }

    private void setInactiveBtn(android.widget.TextView btn) {
        btn.setBackground(getContext().getDrawable(R.drawable.background_layout));
        btn.setTextColor(getContext().getColor(R.color.white));
    }

    private void showNoInternetDialog() {
        final Dialog dialog = new Dialog(getContext());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.no_internet_dialog);
        Objects.requireNonNull(dialog.getWindow()).setBackgroundDrawable(getContext().getDrawable(R.drawable.pop_background));
        LottieAnimationView lottieAnimationView = dialog.findViewById(R.id.animation_view);
        Button retryBtn = dialog.findViewById(R.id.btnDialog);
        lottieAnimationView.playAnimation();
        retryBtn.setOnClickListener(view -> {
            if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(getContext())) {
                dialog.dismiss();
                getShuntReactorInfo();
            }
        });
        dialog.setCanceledOnTouchOutside(false);
        dialog.setCancelable(false);
        dialog.show();
    }

    private void getShuntReactorInfo() {
        binding.shuntReactorDialog.setVisibility(View.GONE);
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
        Call<ShuntReactorModel> call = isORM ? apiInterface.getSXSTReactorData(jsonObject) : apiInterface.getReactorData(jsonObject);
        call.enqueue(new Callback<ShuntReactorModel>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onResponse(@NonNull Call<ShuntReactorModel> call, @NonNull Response<ShuntReactorModel> response) {
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.shuntReactorDialog.setVisibility(View.VISIBLE);

                if (response.code() == 200 && response.body() != null && response.body().getOutput() != null) {

                    ShuntReactorModel.Output output = response.body().getOutput();

                    if (output.getDeviceTypeLine() != null) {
                        if (output.getDeviceTypeLine() == 1) {
                            binding.cableBtn.setText("Cable");
                            binding.cableBtn.setVisibility(View.VISIBLE);
                            binding.btnLayout.setWeightSum(3);
                        } else if (output.getDeviceTypeLine() == 2) {
                            binding.cableBtn.setText("Balance");
                            binding.cableBtn.setVisibility(View.VISIBLE);
                            binding.btnLayout.setWeightSum(3);
                        } else if (output.getDeviceTypeLine() == 17) {
                            binding.cableBtn.setText("UnBalance");
                            binding.cableBtn.setVisibility(View.VISIBLE);
                            binding.btnLayout.setWeightSum(3);
                        } else {

                            binding.cableBtn.setVisibility(View.GONE);
                            binding.btnLayout.setWeightSum(2);
                        }
                    } else {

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
                            binding.shuntStatus.setText("DisConnected");
                        } else {
                            binding.shuntStatus.setText("By Passed");
                        }
                    }
                    if (output.getLocation() != null) {
                        if (output.getLocation() == 1) {
                            binding.shuntLocation.setText("At From Node");
                        } else if (output.getLocation() == 2) {
                            binding.shuntLocation.setText("At To Node");
                        } else if (output.getLocation() == 0) {
                            binding.shuntLocation.setText("At To Middle");
                        } else {
                            binding.shuntLocation.setText(" ");
                        }
                    }


                    if (output.getKvln() != null) {
                        binding.dtPrimaryTapATv.setText(output.getKvln().toString());
                    }
                    if (output.getInterruptingRating() != null) {
                        binding.ShuntInterrupting.setText(output.getInterruptingRating() + " A");
                    } else {
                        binding.ShuntInterrupting.setText("N/A");
                    }

                    if (output.getRatedKVAR() != null) {
                        binding.shuntRated.setText(output.getRatedKVAR().toString());
                    }

                    if (output.getLossesKW() != null) {
                        binding.shuntLosses.setText(output.getLossesKW().toString());
                    }

                    if (output.getDeviceStage() != null) {
                        binding.stageShunt.setText(output.getDeviceStage().toString());
                    }

                    binding.aChkBoxs.setChecked(false);
                    binding.bChkBoxs.setChecked(false);
                    binding.cChkBoxs.setChecked(false);
                    if (output.getByPhase() != null) {
                        if (output.getByPhase() == 7) {
                            binding.aChkBoxs.setChecked(true);
                            binding.bChkBoxs.setChecked(true);
                            binding.cChkBoxs.setChecked(true);
                        } else if (output.getByPhase() == 1) {
                            binding.aChkBoxs.setChecked(true);
                        } else if (output.getByPhase() == 2) {
                            binding.bChkBoxs.setChecked(true);
                        } else if (output.getByPhase() == 3) {
                            binding.cChkBoxs.setChecked(true);
                        }
                    }

                    boolean hasFromNode = output.getFromNodeId() != null && !output.getFromNodeId().isEmpty() && !output.getFromNodeId().equals("null");
                    boolean hasToNode = output.getToNodeId() != null
                            && !output.getToNodeId().isEmpty()
                            && !output.getToNodeId().equals("null");

                    if (hasFromNode) binding.idFromNodesTv.setText(output.getFromNodeId());
                    if (hasToNode) binding.idToNodeTv.setText(output.getToNodeId());
                    binding.corTypeChk.setChecked(hasFromNode || hasToNode);

                } else {
                    Toast.makeText(mainContext, "Unable to load Shunt Reactor data", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ShuntReactorModel> call, @NonNull Throwable t) {
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.shuntReactorDialog.setVisibility(View.VISIBLE);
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
        }
        call.enqueue(new Callback<Cable>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onResponse(@NonNull Call<Cable> call, @NonNull Response<Cable> response) {
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.cableInfoLayout.setVisibility(View.VISIBLE);

                if (response.code() == 200 && response.body() != null
                        && response.body().getOutput() != null) {
                    Cable.Output output = response.body().getOutput();

                    if (output.getSectionId() != null && !output.getSectionId().isEmpty()) {
                        binding.sectionIdEdt.setText(output.getSectionId());
                    } else {
                        binding.sectionIdEdt.setText("UNDEFINED");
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

                    if (output.getDeviceType() != null) {
                        if (output.getDeviceType() == 1) binding.cableTypeTv.setText("Cable");
                        else if (output.getDeviceType() == 2)
                            binding.cableTypeTv.setText("OverHead");
                        else if (output.getDeviceType() == 23)
                            binding.cableTypeTv.setText("Unbalance");
                    }

                    if (output.getDeviceNumber() != null && !output.getDeviceNumber().isEmpty()
                            && !output.getDeviceNumber().equals("null")) {
                        binding.cnumberTv.setText(output.getDeviceNumber());
                    } else {
                        binding.cnumberTv.setText("UNDEFINED");
                    }

                    if (output.getStatus() != null) {
                        if (output.getStatus() == "0") binding.cstatusTv.setText("Connected");
                        else if (output.getStatus() == "1") binding.cstatusTv.setText("DisConnected");
                        else binding.cstatusTv.setText("By Passed");
                    }

                    if (output.getLength() != null) {
                        binding.clengthTv.setText(output.getLength() + " M");
                    }

                    if (output.getCableId() != null && !output.getCableId().isEmpty()) {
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
                        binding.conductorMaterialTv.setText(output.getMaterialID().toString());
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
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.cableInfoLayout.setVisibility(View.VISIBLE);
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
        }        call.enqueue(new Callback<Overhead>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onResponse(@NonNull Call<Overhead> call, @NonNull Response<Overhead> response) {
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.overheadInfoLayout.setVisibility(View.VISIBLE);

                if (response.code() == 200 && response.body() != null && response.body().getOutput() != null) {
                    Overhead.Output output = response.body().getOutput();

                    if (output.getSectionId() != null && !output.getSectionId().isEmpty() && !output.getSectionId().equals("null")) {
                        binding.sectionIdEdt.setText(output.getSectionId());
                    } else {
                        binding.sectionIdEdt.setText("UNDEFINED");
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

                    if (output.getDeviceType() != null) {
                        if (output.getDeviceType() == 1) binding.overheadTyeTv.setText("Cable");
                        else if (output.getDeviceType() == 2)
                            binding.overheadTyeTv.setText("OverHead");
                        else if (output.getDeviceType() == 23)
                            binding.overheadTyeTv.setText("Unbalance");
                    } else {
                        binding.overheadTyeTv.setText("UNDEFINED");
                    }

                    if (output.getDeviceNumber() != null && !output.getDeviceNumber().isEmpty() && !output.getDeviceNumber().equals("null")) {
                        binding.overheadNumberTv.setText(output.getDeviceNumber());
                    } else {
                        binding.overheadNumberTv.setText("UNDEFINED");
                    }

                    if (output.getStatus() != null) {
                        if (output.getStatus() == "0") binding.overheadStatusTv.setText("Connected");
                        else if (output.getStatus() == "1")
                            binding.overheadStatusTv.setText("DisConnected");
                        else binding.overheadStatusTv.setText("By Passed");
                    } else {
                        binding.overheadStatusTv.setText("UNDEFINED");
                    }

                    if (output.getLength() != null) {
                        binding.overheadLengthTv.setText(output.getLength() + " m");
                    } else {
                        binding.overheadLengthTv.setText("UNDEFINED");
                    }

                    if (output.getLineId() != null && !output.getLineId().isEmpty() && !output.getLineId().equals("null")) {
                        binding.overheadLengthIdTv.setText(output.getLineId());
                    } else {
                        binding.overheadLengthIdTv.setText("UNDEFINED");
                    }

                    if (output.getNominalRating() != null) {
                        binding.ohNominalRating.setText(output.getNominalRating() + " A");
                    }
                    if (output.getPositiveSequenceResistance() != null) {
                        binding.positiveSequenceFirstTv.setText(output.getPositiveSequenceResistance() + " R + jXΩ/km");
                    } else {
                        binding.positiveSequenceFirstTv.setText("");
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

                    if (output.getFromNodeId() != null && !output.getFromNodeId().isEmpty() && !output.getFromNodeId().equals("null")) {
                        binding.idFromNodesTv.setText(output.getFromNodeId());
                    }

                    if (output.getToNodeId() != null && !output.getToNodeId().isEmpty() && !output.getToNodeId().equals("null")) {
                        binding.idToNodeTv.setText(output.getToNodeId());
                    }

                    binding.corTypeChk.setChecked((output.getFromNodeId() != null && !output.getFromNodeId().equals("null")) || (output.getToNodeId() != null && !output.getToNodeId().equals("null")));
                } else {
                    Toast.makeText(mainContext, "Unable to load balance data", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Overhead> call, @NonNull Throwable t) {
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.overheadInfoLayout.setVisibility(View.VISIBLE);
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
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.unbalanceInfoLayout.setVisibility(View.VISIBLE);

                if (response.code() == 200 && response.body() != null && response.body().getOutput() != null) {
                    Unbalanced.Output output = response.body().getOutput();

                    if (output.getSectionId() != null && !output.getSectionId().isEmpty() && !output.getSectionId().equals("null")) {
                        binding.sectionIdEdt.setText(output.getSectionId());
                    }

                    binding.aChkBox.setChecked(false);
                    binding.bChkBox.setChecked(false);
                    binding.cChkBox.setChecked(false);
                    if (output.getPhase() != null) {
                        if (output.getPhase() == 1) {
                            binding.aChkBox.setChecked(true);
                        } else if (output.getPhase() == 2) {
                            binding.bChkBox.setChecked(true);
                        } else if (output.getPhase() == 3) {
                            binding.cChkBox.setChecked(true);
                        } else if (output.getPhase() == 4) {
                            binding.aChkBox.setChecked(true);
                            binding.bChkBox.setChecked(true);
                        } else if (output.getPhase() == 5) {
                            binding.aChkBox.setChecked(true);
                            binding.cChkBox.setChecked(true);
                        } else if (output.getPhase() == 6) {
                            binding.bChkBox.setChecked(true);
                            binding.cChkBox.setChecked(true);
                        } else {
                            binding.aChkBox.setChecked(true);
                            binding.bChkBox.setChecked(true);
                            binding.cChkBox.setChecked(true);
                        }
                    }

                    if (output.getDeviceType() != null) {
                        if (String.valueOf(output.getDeviceType()).equals("1"))
                            binding.untyeTv.setText("Cable");
                        else if (String.valueOf(output.getDeviceType()).equals("2"))
                            binding.untyeTv.setText("OverHead");
                        else if (String.valueOf(output.getDeviceType()).equals("23"))
                            binding.untyeTv.setText("Unbalance");
                    }

                    if (output.getDeviceNumber() != null && !output.getDeviceNumber().isEmpty() && !output.getDeviceNumber().equals("null")) {
                        binding.unnumberTv.setText(output.getDeviceNumber());
                    }

                    if (output.getLength() != null) {
                        binding.unlengthTv.setText(output.getLength() + " m");
                    }

                    if (output.getLineId() != null && !output.getLineId().isEmpty() && !output.getLineId().equals("null")) {
                        binding.unbalanceLineIdTv.setText(output.getLineId());
                    }

                    if (output.getFromNodeId() != null && !output.getFromNodeId().isEmpty() && !output.getFromNodeId().equals("null")) {
                        binding.idFromNodesTv.setText(output.getFromNodeId());
                    }

                    if (output.getFromNodeX() != null) {
                        binding.xFromNodesTv.setText(String.valueOf(output.getFromNodeX()));
                    }

                    if (output.getFromNodeY() != null) {
                        binding.yFromNodesTv.setText(String.valueOf(output.getFromNodeY()));
                    }

                    if (output.getToNodeId() != null && !output.getToNodeId().isEmpty() && !output.getToNodeId().equals("null")) {
                        binding.idToNodeTv.setText(output.getToNodeId());
                    }

                    if (output.getToNodeX() != null) {
                        binding.xToNodeTv.setText(String.valueOf(output.getToNodeX()));
                    }

                    if (output.getToNodeY() != null) {
                        binding.yToNodesTv.setText(String.valueOf(output.getToNodeY()));
                    }

                    binding.corTypeChk.setChecked((output.getToNodeId() != null && !output.getToNodeId().equals("null")) || (output.getFromNodeId() != null && !output.getFromNodeId().equals("null")));

                } else {
                    Toast.makeText(mainContext, "Unable to load unbalance data", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Unbalanced> call, @NonNull Throwable t) {
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.unbalanceInfoLayout.setVisibility(View.VISIBLE);
                Toast.makeText(mainContext, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}