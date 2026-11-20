package com.techlabs.apdcl.view.LayerInfo.DeviceInfo;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.airbnb.lottie.LottieAnimationView;
import com.google.android.material.snackbar.Snackbar;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.Args;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.Utils.ResponseDataUtils;
import com.techlabs.apdcl.databinding.ShuntreactordialogBinding;
import com.techlabs.apdcl.models.EquipmentModel;
import com.techlabs.apdcl.models.del.UpdateDeviceModel;
import com.techlabs.apdcl.models.Line.Cable;
import com.techlabs.apdcl.models.Line.Overhead;
import com.techlabs.apdcl.models.Line.Unbalanced;
import com.techlabs.apdcl.models.ShuntReactorModel;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;
import com.techlabs.apdcl.view.newConnection.TaskDialogHelper;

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
    private ShuntreactordialogBinding binding;
    private JsonObject requestObject = new JsonObject();
    private PrefManager prefManager;
    private String currentLineId;
    private String[] reactorIdList = new String[0];
    private String[] statusList = {"Connected", "Disconnected"};
    private String[] locationList = {"At From Node", "At To Node", "At Middle Node"};
    private final boolean readOnly;

    public ReactorDialog(@NonNull Context context, String networkId, String voltage, String deviceNumber, String deviceType, boolean readOnly) {
        super(context);
        this.mainContext = context;
        this.networkId = networkId;
        this.voltage = voltage;
        this.deviceNumber = deviceNumber;
        this.deviceType = deviceType;
        this.readOnly = readOnly;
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
        Args.clearNSCTaskSelections();
        if (!readOnly && prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
            binding.taskLayout.setVisibility(View.VISIBLE);
            binding.workTaskTv.setText(prefManager.getApplicationID());
            binding.addTaskBtn.setOnClickListener(v -> TaskDialogHelper.showTaskDialog(mainContext, prefManager, "Reactor", deviceNumber));
        }


        binding.btnLayout.setBackground(getContext().getDrawable(R.drawable.background_layout));
        binding.reactorBtn.setText("Reactor");
        binding.reactorBtn.setBackground(getContext().getDrawable(R.drawable.pop_btn_background));
        binding.reactorBtn.setTextColor(getContext().getColor(R.color.black));

        binding.cableBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
        binding.cableBtn.setTextColor(getContext().getColor(R.color.white));
        binding.nodeBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
        binding.nodeBtn.setTextColor(getContext().getColor(R.color.white));
        binding.headerTitle.setText("Shunt Reactor");
        binding.shuntReactorDialog.setVisibility(View.VISIBLE);
        if (!readOnly && (prefManager.getEditMode().equalsIgnoreCase("SXST") || prefManager.getEditMode().equalsIgnoreCase("NSC_SXST"))) {
            binding.editReactorLayout.setVisibility(View.VISIBLE);
            binding.shuntId.setEnabled(true);
            binding.shuntStatus.setEnabled(true);
            binding.shuntLocation.setEnabled(true);
        } else {
            binding.editReactorLayout.setVisibility(View.GONE);
            binding.shuntId.setEnabled(false);
            binding.shuntStatus.setEnabled(false);
            binding.shuntLocation.setEnabled(false);
        }
        binding.cableInfoLayout.setVisibility(View.GONE);
        binding.overheadInfoLayout.setVisibility(View.GONE);
        binding.unbalanceInfoLayout.setVisibility(View.GONE);
        binding.nodeInfoLayout.setVisibility(View.GONE);
        binding.imgClose.setOnClickListener(v -> dismiss());

        binding.shuntId.setThreshold(0);
        binding.shuntId.setOnClickListener(v -> binding.shuntId.showDropDown());

        binding.shuntStatus.setThreshold(0);
        binding.shuntStatus.setOnClickListener(v -> binding.shuntStatus.showDropDown());

        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, statusList);
        statusAdapter.setDropDownViewResource(R.layout.custom_spinner);
        binding.shuntStatus.setAdapter(statusAdapter);

        binding.shuntLocation.setThreshold(0);
        binding.shuntLocation.setOnClickListener(v -> binding.shuntLocation.showDropDown());

        ArrayAdapter<String> locationAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, locationList);
        locationAdapter.setDropDownViewResource(R.layout.custom_spinner);
        binding.shuntLocation.setAdapter(locationAdapter);

        binding.okbtns.setOnClickListener(v -> checkDetails());
        binding.canclebtns.setOnClickListener(v -> dismiss());

        binding.reactorBtn.setOnClickListener(v -> {
            binding.reactorBtn.setBackground(getContext().getDrawable(R.drawable.pop_btn_background));
            binding.reactorBtn.setTextColor(getContext().getColor(R.color.black));
            binding.cableBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
            binding.cableBtn.setTextColor(getContext().getColor(R.color.white));
            binding.nodeBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
            binding.nodeBtn.setTextColor(getContext().getColor(R.color.white));

            binding.shuntReactorDialog.setVisibility(View.VISIBLE);
            if (!readOnly && (prefManager.getEditMode().equalsIgnoreCase("SXST") || prefManager.getEditMode().equalsIgnoreCase("NSC_SXST"))) {
                binding.editReactorLayout.setVisibility(View.VISIBLE);
            } else {
                binding.editReactorLayout.setVisibility(View.GONE);
            }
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
            binding.editReactorLayout.setVisibility(View.GONE);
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
            binding.editReactorLayout.setVisibility(View.GONE);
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
        Call<ShuntReactorModel> call;
        if (prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")){
            call = apiInterface.getSXSTReactorData(jsonObject);
        } else {
            call = apiInterface.getReactorData(jsonObject);
        }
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
                        if (prefManager.getEditMode().equalsIgnoreCase("SXST")) {
                            requestObject.addProperty("type", "ssxt");
                            requestObject.addProperty("id", prefManager.getApplicationID());
                        } else if (prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
                            requestObject.addProperty("type", "ssxt");
                            requestObject.addProperty("application_id", prefManager.getApplicationID());
                            requestObject.addProperty("filename", prefManager.getFileName());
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
                        } else if (output.getPhase() == 4) {
                            binding.aChkBox.setChecked(true);
                            binding.bChkBox.setChecked(true);
                        } else if (output.getPhase() == 5) {
                            binding.aChkBox.setChecked(true);
                            binding.cChkBox.setChecked(true);
                        } else if (output.getPhase() == 6) {
                            binding.bChkBox.setChecked(true);
                            binding.cChkBox.setChecked(true);
                        }
                    }


                    if (output.getEquipmentId() != null && !output.getEquipmentId().isEmpty() && !output.getEquipmentId().equals("null")) {
                        currentLineId = output.getEquipmentId();
                        binding.shuntId.setText(output.getEquipmentId(), false);
                    }

                    if (output.getDeviceNumber() != null && !output.getDeviceNumber().isEmpty() && !output.getDeviceNumber().equals("null")) {
                        binding.NumShunt.setText(output.getDeviceNumber());
                    }

                    if (output.getStatus() != null) {
                        if (output.getStatus() == 0) {
                            binding.shuntStatus.setText("Connected", false);
                        } else if (output.getStatus() == 1) {
                            binding.shuntStatus.setText("Disconnected", false);
                        } else {
                            binding.shuntStatus.setText("By Passed", false);
                        }
                    }
                    if (output.getLocation() != null) {
                        if (output.getLocation() == 1) {
                            binding.shuntLocation.setText("At From Node", false);
                        } else if (output.getLocation() == 2) {
                            binding.shuntLocation.setText("At To Node", false);
                        } else if (output.getLocation() == 0) {
                            binding.shuntLocation.setText("At Middle Node", false);
                        } else {
                            binding.shuntLocation.setText(" ", false);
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

                    if (output.getCapacity() != null) {
                        binding.reactorCapacity.setText(String.valueOf(output.getCapacity()));
                    }

                    if (output.getRatedVoltage() != null) {
                        binding.reactorRatedVoltage.setText(String.valueOf(output.getRatedVoltage()));
                    }

                    if (output.getConnectionConfiguration() != null) {
                        binding.reactorConnectionConfiguration.setText(output.getConnectionConfiguration());
                    }

                    if (output.getReversible() != null) {
                        if (output.getReversible().equals("1")) {
                            binding.reactorReversible.setText("Yes");
                        } else if (output.getReversible().equals("0")) {
                            binding.reactorReversible.setText("No");
                        } else {
                            binding.reactorReversible.setText(output.getReversible());
                        }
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

                    if (!readOnly && (prefManager.getEditMode().equalsIgnoreCase("SXST") || prefManager.getEditMode().equalsIgnoreCase("NSC_SXST"))) {
                        getEquipment();
                    }

                } else {
                    ResponseDataUtils.showSnackbar(binding != null ? binding.getRoot() : null, mainContext, "Unable to load Shunt Reactor data");
                }
            }

            @Override
            public void onFailure(@NonNull Call<ShuntReactorModel> call, @NonNull Throwable t) {
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.shuntReactorDialog.setVisibility(View.VISIBLE);
                ResponseDataUtils.showSnackbar(binding != null ? binding.getRoot() : null, mainContext, t.getMessage() != null ? t.getMessage() : mainContext.getString(R.string.error_msg));
            }
        });
    }

    private void getCableInfo() {
        binding.cableInfoLayout.setVisibility(View.GONE);
        binding.shimmerView.setVisibility(View.VISIBLE);
        binding.shimmerView.startShimmer();
        ApiInterface apiInterface = RetrofitClient.getClient(mainContext).create(ApiInterface.class);
        Call<Cable> call;
        if (prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")){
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
                        binding.cnbCablePhaseTv.setText(output.getNumberOfCableInParallel() != null ? String.valueOf(output.getNumberOfCableInParallel()) : "");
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
                    ResponseDataUtils.showSnackbar(binding != null ? binding.getRoot() : null, mainContext, "Unable to load cable data");
                }
            }

            @Override
            public void onFailure(@NonNull Call<Cable> call, @NonNull Throwable t) {
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.cableInfoLayout.setVisibility(View.VISIBLE);
                ResponseDataUtils.showSnackbar(binding != null ? binding.getRoot() : null, mainContext, t.getMessage() != null ? t.getMessage() : mainContext.getString(R.string.error_msg));
            }
        });
    }

    private void getOverheadInfo() {
        binding.overheadInfoLayout.setVisibility(View.GONE);
        binding.shimmerView.setVisibility(View.VISIBLE);
        binding.shimmerView.startShimmer();
        ApiInterface apiInterface = RetrofitClient.getClient(mainContext).create(ApiInterface.class);
        Call<Overhead> call;
        if (prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")){
            call = apiInterface.getSXSTOverheadData(requestObject);
        }else {
            call = apiInterface.getOverheadData(requestObject);
        }
        call.enqueue(new Callback<Overhead>() {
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
                    ResponseDataUtils.showSnackbar(binding != null ? binding.getRoot() : null, mainContext, "Unable to load balance data");
                }
            }

            @Override
            public void onFailure(@NonNull Call<Overhead> call, @NonNull Throwable t) {
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.overheadInfoLayout.setVisibility(View.VISIBLE);
                ResponseDataUtils.showSnackbar(binding != null ? binding.getRoot() : null, mainContext, t.getMessage() != null ? t.getMessage() : mainContext.getString(R.string.error_msg));
            }
        });
    }

    private void getUnBalanceInfo() {
        binding.unbalanceInfoLayout.setVisibility(View.GONE);
        binding.shimmerView.setVisibility(View.VISIBLE);
        binding.shimmerView.startShimmer();
        ApiInterface apiInterface = RetrofitClient.getClient(mainContext).create(ApiInterface.class);
        Call<Unbalanced> call;
        if (prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")){
            call = apiInterface.getSXSTUnbalancedData(requestObject);
        } else {
            call = apiInterface.getUnbalancedData(requestObject);
        }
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
                    ResponseDataUtils.showSnackbar(binding != null ? binding.getRoot() : null, mainContext, "Unable to load unbalance data");
                }
            }

            @Override
            public void onFailure(@NonNull Call<Unbalanced> call, @NonNull Throwable t) {
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.unbalanceInfoLayout.setVisibility(View.VISIBLE);
                ResponseDataUtils.showSnackbar(binding != null ? binding.getRoot() : null, mainContext, t.getMessage() != null ? t.getMessage() : mainContext.getString(R.string.error_msg));
            }
        });
    }

    private void getEquipment() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("NetworkId", networkId);
        jsonObject.addProperty("Type", "Voltage");
        jsonObject.addProperty("Subtype", "Reactor");
        jsonObject.addProperty("UserType", prefManager.getUserType());
        jsonObject.addProperty("Voltage", voltage != null ? voltage.trim() : "");
        if (prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
            jsonObject.addProperty("application_id", prefManager.getApplicationID());
            jsonObject.addProperty("filename", prefManager.getFileName());
        } else {
            jsonObject.addProperty("CYMDBNET", prefManager.getDBName());
        }
        ApiInterface apiInterface = RetrofitClient.getClient(mainContext).create(ApiInterface.class);
        Call<EquipmentModel> call = apiInterface.getSXSTEquipment(jsonObject);
        call.enqueue(new Callback<EquipmentModel>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onResponse(@NonNull Call<EquipmentModel> call, @NonNull Response<EquipmentModel> response) {
                if (response.code() == 200) {
                    try {
                        EquipmentModel equipmentModel = response.body();
                        if (equipmentModel == null) {
                            return;
                        }
                        java.util.List<String> equipmentId = null;
                        if (equipmentModel.getEquipmentId() != null && !equipmentModel.getEquipmentId().isEmpty()) {
                            equipmentId = equipmentModel.getEquipmentId();
                        } else if (equipmentModel.getAllEquipmentId() != null && equipmentModel.getAllEquipmentId().getEquipmentId() != null && !equipmentModel.getAllEquipmentId().getEquipmentId().isEmpty()) {
                            equipmentId = equipmentModel.getAllEquipmentId().getEquipmentId();
                        }

                        if (equipmentId != null && !equipmentId.isEmpty()) {
                            reactorIdList = equipmentId.toArray(new String[0]);
                            if (currentLineId != null && !currentLineId.equals("Undefined") && !java.util.Arrays.asList(reactorIdList).contains(currentLineId)) {
                                String[] tempList = new String[reactorIdList.length + 1];
                                System.arraycopy(reactorIdList, 0, tempList, 0, reactorIdList.length);
                                tempList[reactorIdList.length] = currentLineId;
                                reactorIdList = tempList;
                            }
                        } else {
                            reactorIdList = currentLineId != null ? new String[]{currentLineId} : new String[0];
                        }
                        ArrayAdapter<String> idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, reactorIdList);
                        idAdapter.setDropDownViewResource(R.layout.custom_spinner);
                        binding.shuntId.setAdapter(idAdapter);
                        if (reactorIdList.length > 0) {
                            binding.shuntId.setText(currentLineId != null ? currentLineId : "Undefined", false);
                        } else {
                            binding.shuntId.setText("", false);
                        }
                        idAdapter.notifyDataSetChanged();
                    } catch (Exception e) {
                        reactorIdList = new String[0];
                        ArrayAdapter<String> idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, reactorIdList);
                        idAdapter.setDropDownViewResource(R.layout.custom_spinner);
                        binding.shuntId.setAdapter(idAdapter);
                        binding.shuntId.setText("", false);
                        idAdapter.notifyDataSetChanged();
                    }
                } else {
                    reactorIdList = currentLineId != null ? new String[]{currentLineId} : new String[0];
                    ArrayAdapter<String> idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, reactorIdList);
                    idAdapter.setDropDownViewResource(R.layout.custom_spinner);
                    binding.shuntId.setAdapter(idAdapter);
                }
            }

            @Override
            public void onFailure(@NonNull Call<EquipmentModel> call, @NonNull Throwable t) {
                reactorIdList = currentLineId != null ? new String[]{currentLineId} : new String[0];
                ArrayAdapter<String> idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, reactorIdList);
                idAdapter.setDropDownViewResource(R.layout.custom_spinner);
                binding.shuntId.setAdapter(idAdapter);
                idAdapter.notifyDataSetChanged();
            }
        });
    }

    private void checkDetails() {
        boolean isCancel = false;
        View focusView = null;

        if (binding.NumShunt.getText().toString().trim().isEmpty()) {
            binding.NumShunt.setError("Device Number cannot be empty!");
            focusView = binding.NumShunt;
            isCancel = true;
        }

        if (binding.sectionIdEdt.getText().toString().trim().isEmpty()) {
            binding.sectionIdEdt.setError("Section ID cannot be empty!");
            focusView = binding.sectionIdEdt;
            isCancel = true;
        }

        String status = "";
        if (binding.shuntStatus.getText().toString().trim().isEmpty()) {
            binding.shuntStatus.setError("Please select a status!");
            focusView = binding.shuntStatus;
            isCancel = true;
        } else {
            status = binding.shuntStatus.getText().toString().trim();
            ArrayAdapter<?> statusAdapter = (ArrayAdapter<?>) binding.shuntStatus.getAdapter();
            boolean isValidStatus = false;
            for (int i = 0; i < statusAdapter.getCount(); i++) {
                if (status.equals(statusAdapter.getItem(i).toString())) {
                    isValidStatus = true;
                    break;
                }
            }
            if (!isValidStatus) {
                binding.shuntStatus.setError("Invalid status selected!");
                focusView = binding.shuntStatus;
                isCancel = true;
            }
        }

        String id = "";
        if (binding.shuntId.getText().toString().trim().isEmpty()) {
            binding.shuntId.setError("Please select an ID!");
            focusView = binding.shuntId;
            isCancel = true;
        } else {
            id = binding.shuntId.getText().toString().trim();
            ArrayAdapter<?> idAdapter = (ArrayAdapter<?>) binding.shuntId.getAdapter();
            boolean isValidId = false;
            if (idAdapter != null) {
                for (int i = 0; i < idAdapter.getCount(); i++) {
                    if (id.equals(idAdapter.getItem(i).toString())) {
                        isValidId = true;
                        break;
                    }
                }
            }
            if (!isValidId) {
                binding.shuntId.setError("Invalid ID selected!");
                focusView = binding.shuntId;
                isCancel = true;
            }
        }

        if (isCancel) {
            focusView.requestFocus();
        } else {
            String deviceNumber = binding.NumShunt.getText().toString().trim();
            String statusCode = status.equals("Connected") ? "0" : "1";
            String deviceType = this.deviceType;

            if (networkId == null) {
                ResponseDataUtils.showSnackbar(binding != null ? binding.getRoot() : null, mainContext, "Network ID is missing.");
                return;
            }

            final String finalId = id;
            if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(mainContext)) {
                updateDevice(networkId, deviceType, deviceNumber, finalId, statusCode);
            } else {
                final Dialog dialog = new Dialog(mainContext);
                dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                dialog.setContentView(R.layout.no_internet_dialog);
                Objects.requireNonNull(dialog.getWindow()).setBackgroundDrawable(mainContext.getDrawable(R.drawable.pop_background));
                LottieAnimationView lottieAnimationView = dialog.findViewById(R.id.animation_view);
                Button retryBtn = dialog.findViewById(R.id.btnDialog);
                lottieAnimationView.playAnimation();
                retryBtn.setOnClickListener(view -> {
                    if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(mainContext)) {
                        updateDevice(networkId, deviceType, deviceNumber, finalId, statusCode);
                        dialog.dismiss();
                    }
                });
                dialog.setCanceledOnTouchOutside(false);
                dialog.setCancelable(false);
                dialog.show();
            }
        }
    }

    private void updateDevice(String networkId, String deviceType, String deviceNumber, String id, String status) {
        binding.shuntReactorDialog.setVisibility(View.GONE);
        binding.editReactorLayout.setVisibility(View.GONE);
        binding.shimmerView.setVisibility(View.VISIBLE);
        binding.shimmerView.startShimmer();
        binding.updateProgressBar.setVisibility(View.VISIBLE);
        JsonObject deviceObject = new JsonObject();
        deviceObject.addProperty("NetworkId", networkId);
        deviceObject.addProperty("DeviceType", deviceType);
        deviceObject.addProperty("DeviceNumber", deviceNumber);
        deviceObject.addProperty("ID", id);
        deviceObject.addProperty("Status", status);
        JsonArray dataArray = new JsonArray();
        dataArray.add(deviceObject);
        JsonObject obj = new JsonObject();
        obj.add("Data", dataArray);

        if (prefManager.getEditMode().equalsIgnoreCase("SXST")) {
            obj.addProperty("id", prefManager.getApplicationID());
        } else if (prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
            obj.addProperty("application_id", prefManager.getApplicationID());
            obj.addProperty("filename", prefManager.getFileName());
        }

        ApiInterface apiInterface = RetrofitClient.getClient(mainContext).create(ApiInterface.class);
        Call<UpdateDeviceModel> call = apiInterface.getSXSTDeviceUpdate(obj);
        call.enqueue(new Callback<UpdateDeviceModel>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onResponse(@NonNull Call<UpdateDeviceModel> call, @NonNull Response<UpdateDeviceModel> response) {
                if (response.code() == 200) {
                    sendLocationUpdate(apiInterface);
                } else {
                    binding.shimmerView.stopShimmer();
                    binding.updateProgressBar.setVisibility(View.GONE);
                    binding.shimmerView.setVisibility(View.GONE);
                    binding.shuntReactorDialog.setVisibility(View.VISIBLE);
                    binding.editReactorLayout.setVisibility(View.VISIBLE);
                    Snackbar.make(findViewById(android.R.id.content), response.message() + " - " + response.code(), Snackbar.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<UpdateDeviceModel> call, @NonNull Throwable t) {
                binding.shimmerView.stopShimmer();
                binding.updateProgressBar.setVisibility(View.GONE);
                binding.shimmerView.setVisibility(View.GONE);
                binding.shuntReactorDialog.setVisibility(View.VISIBLE);
                binding.editReactorLayout.setVisibility(View.VISIBLE);
                Snackbar.make(findViewById(android.R.id.content), t.getMessage() != null ? t.getMessage() : "Request failed", Snackbar.LENGTH_SHORT).show();
            }
        });
    }

    private void sendLocationUpdate(ApiInterface apiInterface) {
        JsonObject locationObj = new JsonObject();
        if (prefManager.getEditMode().equalsIgnoreCase("SXST")) {
            locationObj.addProperty("id", prefManager.getApplicationID());
        } else if (prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
            locationObj.addProperty("application_id", prefManager.getApplicationID());
            locationObj.addProperty("filename", prefManager.getFileName());
        }

        JsonObject sectionObj = new JsonObject();
        sectionObj.addProperty("SectionId", binding.sectionIdEdt.getText().toString().trim());
        sectionObj.addProperty("NetworkId", networkId);

        String selectedLocation = binding.shuntLocation.getText().toString().trim();
        String locationVal;
        if (selectedLocation.contains("From")) {
            locationVal = "1";
        } else if (selectedLocation.contains("To")) {
            locationVal = "2";
        } else {
            locationVal = "0";
        }

        JsonObject devObj = new JsonObject();
        devObj.addProperty("DeviceNumber", deviceNumber);
        devObj.addProperty("DeviceType", deviceType);
        devObj.addProperty("Location", locationVal);
        Args.addNSCTaskSelection(devObj, deviceNumber);

        JsonArray deviceArray = new JsonArray();
        deviceArray.add(devObj);

        JsonObject dataItem = new JsonObject();
        dataItem.add("Section", sectionObj);
        dataItem.add("Device", deviceArray);

        JsonArray dataArray = new JsonArray();
        dataArray.add(dataItem);

        locationObj.add("Data", dataArray);

        Call<JsonObject> locCall = apiInterface.getNetworkData("SXST/ssxt_NewConnectionData/", locationObj);
        locCall.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(@NonNull Call<JsonObject> call, @NonNull Response<JsonObject> response) {
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.shuntReactorDialog.setVisibility(View.VISIBLE);
                Snackbar snack = Snackbar.make(findViewById(android.R.id.content), "Location updated successfully", Snackbar.LENGTH_LONG);
                snack.show();
                dismiss();
            }

            @Override
            public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.shuntReactorDialog.setVisibility(View.VISIBLE);
                Snackbar.make(findViewById(android.R.id.content), "Location update failed: " + (t.getMessage() != null ? t.getMessage() : "Request failed"), Snackbar.LENGTH_SHORT).show();
                dismiss();
            }
        });
    }
}