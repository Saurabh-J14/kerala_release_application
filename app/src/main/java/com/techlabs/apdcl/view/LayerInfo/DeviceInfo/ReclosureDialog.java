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
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.airbnb.lottie.LottieAnimationView;
import com.google.android.material.snackbar.Snackbar;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.Args;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.Utils.ResponseDataUtils;
import com.techlabs.apdcl.databinding.ReclosureDialogBinding;
import com.techlabs.apdcl.models.EquipmentModel;
import com.techlabs.apdcl.models.Line.Cable;
import com.techlabs.apdcl.models.Line.Overhead;
import com.techlabs.apdcl.models.Line.Unbalanced;
import com.techlabs.apdcl.models.del.UpdateDeviceModel;
import com.techlabs.apdcl.models.device.Switch;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;

import com.google.android.material.snackbar.Snackbar;
import com.techlabs.apdcl.Utils.ProgressBarLayout;
import com.techlabs.apdcl.view.newConnection.TaskDialogHelper;

import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReclosureDialog extends Dialog {

    private ProgressBarLayout progressBarLayout;
    private final Context mainContext;
    private ReclosureDialogBinding binding;
    private JsonObject requestObject = new JsonObject();
    private PrefManager prefManager;
    private String voltage;
    private String networkId;
    private String deviceNumber;
    private String deviceType;
    private String deviceName;
    private String currentLineId;

    private String[] switchIdList = new String[0];
    private String[] statusList = {"Connected", "Disconnected"};
    private String[] locationList = {"At From Node", "At To Node", "At Middle Node"};

    private final boolean readOnly;

    public ReclosureDialog(@NonNull Context context, String networkId, String deviceNumber, String deviceType,boolean readOnly) {
        super(context);
        this.mainContext = context;
        this.networkId = networkId;
        this.deviceNumber = deviceNumber;
        this.deviceType = deviceType;
        this.deviceName = "12".equals(deviceType) ? "Sectionalizer" : "Recloser";
        this.readOnly = readOnly;
    }

    @SuppressLint({"MissingInflatedId", "UseCompatLoadingForDrawables", "SetTextI18n"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ReclosureDialogBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        progressBarLayout = binding.progressBarLayout;
        progressBarLayout.startAnimation(200);
        progressBarLayout.setVisibility(View.GONE);
        View MainLayoutBackGround = Objects.requireNonNull(getWindow()).getDecorView().getRootView();
        MainLayoutBackGround.setBackground(getContext().getDrawable(R.drawable.pop_layout_background));
        prefManager = new PrefManager(mainContext);
        Args.clearNSCTaskSelections();
        if (!readOnly && prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
            binding.taskLayout.setVisibility(View.VISIBLE);
            binding.workTaskTv.setText(prefManager.getApplicationID());
            binding.addTaskBtn.setOnClickListener(v -> TaskDialogHelper.showTaskDialog(mainContext, prefManager, "Reclosure", deviceNumber));
        }

        binding.btnLayout.setBackground(getContext().getDrawable(R.drawable.background_layout));
        binding.breakerBtn.setText(deviceName);
        binding.cableBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
        binding.cableBtn.setTextColor(getContext().getColor(R.color.white));
        binding.nodeBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
        binding.nodeBtn.setTextColor(getContext().getColor(R.color.white));
        binding.switchInfoLayout.setVisibility(View.VISIBLE);
        binding.editSwitchLayout.setVisibility(View.GONE);
        binding.headerTitle.setText(deviceName);

        if (!readOnly && (("NSC".equalsIgnoreCase(prefManager.getEditMode())) || prefManager.getEditMode().equalsIgnoreCase("SXST")|| prefManager.getEditMode().equalsIgnoreCase("NSC_SXST"))) {
            binding.editSwitchLayout.setVisibility(View.VISIBLE);
            binding.aChkBox.setClickable(true);
            binding.bChkBox.setClickable(true);
            binding.cChkBox.setClickable(true);
            binding.statusTv.setEnabled(true);
            binding.tyeTv.setEnabled(true);
            binding.location.setEnabled(true);
        } else {
            binding.editSwitchLayout.setVisibility(View.GONE);
            binding.aChkBox.setClickable(false);
            binding.bChkBox.setClickable(false);
            binding.cChkBox.setClickable(false);
            binding.statusTv.setEnabled(false);
            binding.tyeTv.setEnabled(false);
            binding.location.setEnabled(false);
        }

        binding.tyeTv.setThreshold(0);
        binding.tyeTv.setOnClickListener(v -> binding.tyeTv.showDropDown());

        binding.statusTv.setThreshold(0);
        binding.statusTv.setOnClickListener(v -> binding.statusTv.showDropDown());

        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, statusList);
        statusAdapter.setDropDownViewResource(R.layout.custom_spinner);
        binding.statusTv.setAdapter(statusAdapter);

        binding.location.setThreshold(0);
        binding.location.setOnClickListener(v -> binding.location.showDropDown());

        ArrayAdapter<String> locationAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, locationList);
        locationAdapter.setDropDownViewResource(R.layout.custom_spinner);
        binding.location.setAdapter(locationAdapter);

        binding.okbtns.setOnClickListener(v -> checkDetails());
        binding.canclebtns.setOnClickListener(v -> dismiss());

        binding.imgClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });

        if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(getContext())) {
            getSwitchInfo();
        } else {
            final Dialog dialog = new Dialog(getContext());
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.no_internet_dialog);
            Objects.requireNonNull(dialog.getWindow()).setBackgroundDrawable(getContext().getDrawable(R.drawable.pop_background));
            LottieAnimationView lottieAnimationView = dialog.findViewById(R.id.animation_view);
            Button RetryBtn = dialog.findViewById(R.id.btnDialog);
            lottieAnimationView.playAnimation();
            RetryBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(getContext())) {
                        dialog.dismiss();
                        getSwitchInfo();
                    }
                }
            });
            dialog.setCanceledOnTouchOutside(false);
            dialog.setCancelable(false);
            dialog.show();
        }

        binding.breakerBtn.setOnClickListener(view -> {
            binding.breakerBtn.setBackground(getContext().getDrawable(R.drawable.pop_btn_background));
            binding.breakerBtn.setTextColor(getContext().getColor(R.color.black));
            binding.cableBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
            binding.cableBtn.setTextColor(getContext().getColor(R.color.white));
            binding.nodeBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
            binding.nodeBtn.setTextColor(getContext().getColor(R.color.white));
            binding.switchInfoLayout.setVisibility(View.VISIBLE);
            if (!readOnly && (("NSC".equalsIgnoreCase(prefManager.getEditMode())) || prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST"))) {
                binding.editSwitchLayout.setVisibility(View.VISIBLE);
            } else {
                binding.editSwitchLayout.setVisibility(View.GONE);
            }
            binding.cableInfoLayout.setVisibility(View.GONE);
            binding.overheadInfoLayout.setVisibility(View.GONE);
            binding.unbalanceInfoLayout.setVisibility(View.GONE);
            binding.nodeInfoLayout.setVisibility(View.GONE);
            binding.headerTitle.setText(deviceName);
        });

        binding.cableBtn.setOnClickListener(view -> {
            binding.cableBtn.setBackground(getContext().getDrawable(R.drawable.pop_btn_background));
            binding.cableBtn.setTextColor(getContext().getColor(R.color.black));
            binding.nodeBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
            binding.nodeBtn.setTextColor(getContext().getColor(R.color.white));
            binding.breakerBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
            binding.breakerBtn.setTextColor(getContext().getColor(R.color.white));
            binding.switchInfoLayout.setVisibility(View.GONE);
            binding.editSwitchLayout.setVisibility(View.GONE);
            binding.nodeInfoLayout.setVisibility(View.GONE);
            if (binding.cableBtn.getText().toString().equals("Cable")) {
                binding.cableInfoLayout.setVisibility(View.VISIBLE);
                binding.overheadInfoLayout.setVisibility(View.GONE);
                binding.unbalanceInfoLayout.setVisibility(View.GONE);
                binding.switchInfoLayout.setVisibility(View.GONE);
                binding.headerTitle.setText("Cable");
                if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(getContext())) {
                    if (!requestObject.toString().contains("{}")) {
                        getCableInfo();
                    }

                } else {
                    final Dialog dialog = new Dialog(getContext());
                    dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                    dialog.setContentView(R.layout.no_internet_dialog);
                    Objects.requireNonNull(dialog.getWindow()).setBackgroundDrawable(getContext().getDrawable(R.drawable.pop_background));
                    LottieAnimationView lottieAnimationView = dialog.findViewById(R.id.animation_view);
                    Button RetryBtn = dialog.findViewById(R.id.btnDialog);
                    lottieAnimationView.playAnimation();
                    RetryBtn.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(getContext())) {
                                dialog.dismiss();
                                if (!requestObject.toString().contains("{}")) {
                                    getCableInfo();
                                }
                            }
                        }
                    });
                    dialog.setCanceledOnTouchOutside(false);
                    dialog.setCancelable(false);
                    dialog.show();
                }
            } else if (binding.cableBtn.getText().toString().equals("Balance")) {
                binding.overheadInfoLayout.setVisibility(View.VISIBLE);
                binding.cableInfoLayout.setVisibility(View.GONE);
                binding.unbalanceInfoLayout.setVisibility(View.GONE);
                binding.switchInfoLayout.setVisibility(View.GONE);
                binding.headerTitle.setText("Overhead Line Balanced");
                if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(getContext())) {
                    getOverheadInfo();
                } else {
                    final Dialog dialog = new Dialog(getContext());
                    dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                    dialog.setContentView(R.layout.no_internet_dialog);
                    Objects.requireNonNull(dialog.getWindow()).setBackgroundDrawable(getContext().getDrawable(R.drawable.pop_background));
                    LottieAnimationView lottieAnimationView = dialog.findViewById(R.id.animation_view);
                    Button RetryBtn = dialog.findViewById(R.id.btnDialog);
                    lottieAnimationView.playAnimation();
                    RetryBtn.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(getContext())) {
                                dialog.dismiss();
                                getOverheadInfo();
                            }
                        }
                    });
                    dialog.setCanceledOnTouchOutside(false);
                    dialog.setCancelable(false);
                    dialog.show();
                }
            } else {
                binding.unbalanceInfoLayout.setVisibility(View.VISIBLE);
                binding.overheadInfoLayout.setVisibility(View.GONE);
                binding.cableInfoLayout.setVisibility(View.GONE);
                binding.unbalanceInfoLayout.setVisibility(View.GONE);
                binding.switchInfoLayout.setVisibility(View.GONE);
                binding.headerTitle.setText("Overhead Line UnBalanced");
                if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(getContext())) {
                    getUnBalanceInfo();
                } else {
                    final Dialog dialog = new Dialog(getContext());
                    dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                    dialog.setContentView(R.layout.no_internet_dialog);
                    Objects.requireNonNull(dialog.getWindow()).setBackgroundDrawable(getContext().getDrawable(R.drawable.pop_background));
                    LottieAnimationView lottieAnimationView = dialog.findViewById(R.id.animation_view);
                    Button RetryBtn = dialog.findViewById(R.id.btnDialog);
                    lottieAnimationView.playAnimation();
                    RetryBtn.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(getContext())) {
                                dialog.dismiss();
                                getUnBalanceInfo();
                            }
                        }
                    });
                    dialog.setCanceledOnTouchOutside(false);
                    dialog.setCancelable(false);
                    dialog.show();
                }
            }
        });

        binding.nodeBtn.setOnClickListener(view -> {
            binding.nodeBtn.setBackground(getContext().getDrawable(R.drawable.pop_btn_background));
            binding.nodeBtn.setTextColor(getContext().getColor(R.color.black));
            binding.cableBtn.setTextColor(getContext().getColor(R.color.white));
            binding.breakerBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
            binding.breakerBtn.setTextColor(getContext().getColor(R.color.white));
            binding.cableBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
            binding.nodeInfoLayout.setVisibility(View.VISIBLE);
            binding.editSwitchLayout.setVisibility(View.GONE);
            binding.switchInfoLayout.setVisibility(View.GONE);
            binding.cableInfoLayout.setVisibility(View.GONE);
            binding.overheadInfoLayout.setVisibility(View.GONE);
            binding.unbalanceInfoLayout.setVisibility(View.GONE);
            binding.headerTitle.setText("Node");
        });

    }

    private void getSwitchInfo() {
        binding.switchInfoLayout.setVisibility(View.GONE);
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
        Call<Switch> call;
        if (prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")){
            call = apiInterface.getSXSTSwitchData(jsonObject);
        } else {
            call = apiInterface.getSwitchData(jsonObject);
        }
        call.enqueue(new Callback<Switch>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onResponse(@NonNull Call<Switch> call, @NonNull Response<Switch> response) {
                binding.switchInfoLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                if (response.code() == 200) {
                    try {
                        Switch sw = response.body();
                        assert sw != null;
                        if (sw.getOutput() != null) {
                            if (sw.getOutput().getDeviceTypeLine() != null) {
                                binding.btnLayout.setWeightSum(3);
                                binding.cableBtn.setVisibility(View.VISIBLE);
                                if (sw.getOutput().getDeviceTypeLine() == 1) {
                                    binding.cableBtn.setText("Cable");
                                } else if (sw.getOutput().getDeviceTypeLine() == 2) {
                                    binding.cableBtn.setText("Balance");
                                } else if (sw.getOutput().getDeviceTypeLine() == 17) {
                                    binding.cableBtn.setText("UnBalance");
                                }
                            } else {
                                binding.btnLayout.setWeightSum(2);
                                binding.cableBtn.setVisibility(View.GONE);
                            }

                            if (sw.getOutput().getSectionId() != null && sw.getOutput().getDeviceTypeLine() != null && prefManager.getUserType() != null) {
                                requestObject.addProperty("DeviceNumber", sw.getOutput().getLineDeviceNumber());
                                requestObject.addProperty("DeviceType", sw.getOutput().getDeviceTypeLine().toString());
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

                            if (sw.getOutput().getSectionId() != null && !sw.getOutput().getSectionId().isEmpty() && !sw.getOutput().getSectionId().equals("null")) {
                                binding.sectionTv.setText(sw.getOutput().getSectionId());
                            }

                            binding.aChkBox.setChecked(false);
                            binding.bChkBox.setChecked(false);
                            binding.cChkBox.setChecked(false);
                            if (sw.getOutput().getPhase() != null) {
                                if (sw.getOutput().getPhase() == 7) {
                                    binding.aChkBox.setChecked(true);
                                    binding.bChkBox.setChecked(true);
                                    binding.cChkBox.setChecked(true);
                                } else if (sw.getOutput().getPhase() == 1) {
                                    binding.aChkBox.setChecked(true);
                                } else if (sw.getOutput().getPhase() == 2) {
                                    binding.bChkBox.setChecked(true);
                                } else if (sw.getOutput().getPhase() == 3) {
                                    binding.cChkBox.setChecked(true);
                                } else if (sw.getOutput().getPhase() == 4) {
                                    binding.aChkBox.setChecked(true);
                                    binding.bChkBox.setChecked(true);
                                } else if (sw.getOutput().getPhase() == 5) {
                                    binding.aChkBox.setChecked(true);
                                    binding.cChkBox.setChecked(true);
                                } else if (sw.getOutput().getPhase() == 6) {
                                    binding.bChkBox.setChecked(true);
                                    binding.cChkBox.setChecked(true);
                                }
                            }

                            if (sw.getOutput().getZoneId() != null) {
                                binding.zoneTv.setText(sw.getOutput().getZoneId().toString());
                            } else {
                                binding.zoneTv.setText("UNDEFINED");
                            }

                            if (sw.getOutput().getEquipmentId() != null && !sw.getOutput().getEquipmentId().isEmpty() && !sw.getOutput().getEquipmentId().equals("null")) {
                                binding.tyeTv.setText(sw.getOutput().getEquipmentId(), false);
                                currentLineId = sw.getOutput().getEquipmentId();
                            } else {
                                binding.tyeTv.setText("UNDEFINED", false);
                                currentLineId = "Undefined";
                            }

                            if (sw.getOutput().getDeviceNumber() != null && !sw.getOutput().getDeviceNumber().isEmpty() && !sw.getOutput().getDeviceNumber().equals("null")) {
                                binding.numberTv.setText(sw.getOutput().getDeviceNumber());
                            }

                            if (sw.getOutput().getStatus() != null) {
                                if (sw.getOutput().getStatus().equals("0")) {
                                    binding.statusTv.setText("Connected", false);
                                } else if (sw.getOutput().getStatus().equals("1")) {
                                    binding.statusTv.setText("Disconnected", false);
                                } else {
                                    binding.statusTv.setText("By Passed", false);
                                }
                            } else if (sw.getOutput().getNormalStatus() != null && !sw.getOutput().getNormalStatus().isEmpty()) {
                                binding.statusTv.setText(sw.getOutput().getNormalStatus(), false);
                            }

                            if (sw.getOutput().getLocation() != null) {
                                if (sw.getOutput().getLocation() == 1) {
                                    binding.location.setText("At From Node", false);
                                } else if (sw.getOutput().getLocation() == 2) {
                                    binding.location.setText("At To Node", false);
                                } else if (sw.getOutput().getLocation() == 0) {
                                    binding.location.setText("At Middle Node", false);
                                }
                            }

                            if (sw.getOutput().getRatedCurrentValue() != null) {
                                binding.reclosureRatedCurrent.setText(String.valueOf(sw.getOutput().getRatedCurrentValue()));
                            }

                            if (sw.getOutput().getRatedVoltageValue() != null) {
                                binding.reclosureRatedVoltage.setText(String.valueOf(sw.getOutput().getRatedVoltageValue()));
                            }

                            if (sw.getOutput().getNormalStatus() != null && !sw.getOutput().getNormalStatus().isEmpty()) {
                                binding.reclosureNormalStatus.setText(sw.getOutput().getNormalStatus());
                            }

                            if (sw.getOutput().getClosedPhase() != null) {
                                if (sw.getOutput().getClosedPhase() == 7) {
                                    binding.stateTv.setText("Close");
                                } else if (sw.getOutput().getClosedPhase() == 0) {
                                    binding.stateTv.setText("Open");
                                }
                            }

                            if (sw.getOutput().getReversible() != null) {
                                binding.reclosureReversible.setText("1".equals(String.valueOf(sw.getOutput().getReversible())) ? "Yes" : "No");
                            }

                            if (sw.getOutput().getRemoteControlled() != null) {
                                binding.reclosureRemoteControlled.setText(sw.getOutput().getRemoteControlled() == 1 ? "Yes" : "No");
                            }

                            if (sw.getOutput().getAutomated() != null) {
                                binding.reclosureAutomated.setText(sw.getOutput().getAutomated() == 1 ? "Yes" : "No");
                            }

                            if (sw.getOutput().getSinglePhaseLocking() != null) {
                                binding.reclosureSinglePhaseLocking.setText("1".equals(String.valueOf(sw.getOutput().getSinglePhaseLocking())) ? "Yes" : "No");
                            }

                            if (sw.getOutput().getDisconnectedPhase() != null) {
                                if (sw.getOutput().getDisconnectedPhase().equals("0") || sw.getOutput().getDisconnectedPhase().equals("1")) {
                                    binding.connectedChk.setChecked(true);
                                }
                            } else {
                                binding.connectedChk.setChecked(false);
                            }

                            if (sw.getOutput().getDemandType() != null && sw.getOutput().getIsTotalDemand() != null) {

                                    /*if (sw.getOutput().getMeterIndex() != null && !fuse.getOutput().getMeterIndex().isEmpty()) {
                                        binding.meterIndex.setText(fuse.getOutput().getMeterIndex());
                                    }

                                    if (fuse.getOutput().getRefrenceTime() != null && !fuse.getOutput().getRefrenceTime().isEmpty()) {
                                        binding.referenceTime.setText(fuse.getOutput().getRefrenceTime());
                                    }*/

                                if (sw.getOutput().getDemandType().equals("0") && sw.getOutput().getIsTotalDemand().equals("0")) {
                                    binding.kwKvarTv.setText("KVA-PF");
                                    if (sw.getOutput().getVal1A() != null) {
                                        binding.aKwTv.setText(sw.getOutput().getVal1A().toString() + "KVA");
                                    }

                                    if (sw.getOutput().getVal2A() != null) {
                                        binding.aKvarTv.setText(sw.getOutput().getVal2A().toString() + "PF%");
                                    }

                                    if (sw.getOutput().getVal1B() != null) {
                                        binding.bKwTv.setText(sw.getOutput().getVal1B().toString() + "KVA");
                                    }

                                    if (sw.getOutput().getVal2B() != null) {
                                        binding.bKvarTv.setText(sw.getOutput().getVal2B().toString() + "PF%");
                                    }


                                    if (sw.getOutput().getVal1C() != null) {
                                        binding.cKwTv.setText(sw.getOutput().getVal1C().toString() + "KVA");
                                    }

                                    if (sw.getOutput().getVal2C() != null) {
                                        binding.cKvarTv.setText(sw.getOutput().getVal2C().toString() + "PF%");
                                    }

                                } else if (sw.getOutput().getDemandType().equals("2") && sw.getOutput().getIsTotalDemand().equals("0")) {
                                    binding.kwKvarTv.setText("KW-PF");
                                    if (sw.getOutput().getVal1A() != null) {
                                        binding.aKwTv.setText(sw.getOutput().getVal1A().toString() + "KW");
                                    }

                                    if (sw.getOutput().getVal2A() != null) {
                                        binding.aKvarTv.setText(sw.getOutput().getVal2A().toString() + "PF%");
                                    }

                                    if (sw.getOutput().getVal1B() != null) {
                                        binding.bKwTv.setText(sw.getOutput().getVal1B().toString() + "KW");
                                    }

                                    if (sw.getOutput().getVal2B() != null) {
                                        binding.bKvarTv.setText(sw.getOutput().getVal2B().toString() + "PF%");
                                    }

                                    if (sw.getOutput().getVal1C() != null) {
                                        binding.cKwTv.setText(sw.getOutput().getVal1C().toString() + "KW");
                                    }

                                    if (sw.getOutput().getVal2C() != null) {
                                        binding.cKvarTv.setText(sw.getOutput().getVal2C().toString() + "PF%");
                                    }
                                } else if (sw.getOutput().getDemandType().equals("3") && sw.getOutput().getIsTotalDemand().equals("0")) {
                                    binding.kwKvarTv.setText("KW-Kvar");
                                    if (sw.getOutput().getVal1A() != null) {
                                        binding.aKwTv.setText(sw.getOutput().getVal1A().toString() + "KW");
                                    }

                                    if (sw.getOutput().getVal2A() != null) {
                                        binding.aKvarTv.setText(sw.getOutput().getVal2A().toString() + "Kvar");
                                    }

                                    if (sw.getOutput().getVal1B() != null) {
                                        binding.bKwTv.setText(sw.getOutput().getVal1B().toString() + "KW");
                                    }

                                    if (sw.getOutput().getVal2B() != null) {
                                        binding.bKvarTv.setText(sw.getOutput().getVal2B().toString() + "Kvar");
                                    }

                                    if (sw.getOutput().getVal1C() != null) {
                                        binding.cKwTv.setText(sw.getOutput().getVal1C().toString() + "KW");
                                    }

                                    if (sw.getOutput().getVal2C() != null) {
                                        binding.cKvarTv.setText(sw.getOutput().getVal2C().toString() + "Kvar");
                                    }
                                }
                            } else {
                                binding.meterLayout.setVisibility(View.GONE);
                                binding.kwKvarTv.setText("KW-Kvar");
                                if (sw.getOutput().getVal1A() != null) {
                                    binding.aKwTv.setText(sw.getOutput().getVal1A().toString() + "KW");
                                }

                                if (sw.getOutput().getVal2A() != null) {
                                    binding.aKvarTv.setText(sw.getOutput().getVal2A().toString() + "Kvar");
                                }

                                if (sw.getOutput().getVal1B() != null) {
                                    binding.bKwTv.setText(sw.getOutput().getVal1B().toString() + "KW");
                                }

                                if (sw.getOutput().getVal2B() != null) {
                                    binding.bKvarTv.setText(sw.getOutput().getVal2B().toString() + "Kvar");
                                }

                                if (sw.getOutput().getVal1C() != null) {
                                    binding.cKwTv.setText(sw.getOutput().getVal1C().toString() + "KW");
                                }

                                if (sw.getOutput().getVal2C() != null) {
                                    binding.cKvarTv.setText(sw.getOutput().getVal2C().toString() + "Kvar");
                                }
                            }

                            if (!sw.getOutput().getFromNodeId().isEmpty() && !sw.getOutput().getFromNodeId().equals("null") && sw.getOutput().getFromNodeId() != null) {
                                binding.idFromNodesTv.setText(sw.getOutput().getFromNodeId());
                            }

                            if (!sw.getOutput().getToNodeId().isEmpty() && !sw.getOutput().getToNodeId().equals("null") && sw.getOutput().getToNodeId() != null) {
                                binding.idToNodeTv.setText(sw.getOutput().getToNodeId());
                            }

                            binding.corTypeChk.setChecked(!sw.getOutput().getToNodeId().equals("null") || !sw.getOutput().getFromNodeId().equals("null"));

                            if (voltage != null) {
                                binding.voltageTv.setText(voltage);
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    if (!readOnly && ("NSC".equalsIgnoreCase(prefManager.getEditMode()) || prefManager.getEditMode().equalsIgnoreCase("SXST") || prefManager.getEditMode().equalsIgnoreCase("NSC_SXST"))) {
                        getEquipment(voltage);
                    }
                } else {
                    @SuppressLint("InflateParams")
                    View layout = LayoutInflater.from(mainContext).inflate(R.layout.toast_layout, null);
                    TextView Ok = layout.findViewById(R.id.okBtn);
                    @SuppressLint({"MissingInflatedId", "LocalSuppress"})
                    TextView header = layout.findViewById(R.id.headerTv);
                    @SuppressLint({"MissingInflatedId", "LocalSuppress"})
                    TextView description = layout.findViewById(R.id.descripTv);
                    header.setText(response.message() + " - " + response.code());
                    description.setText(mainContext.getString(R.string.error_msg));
                    Toast toast = new Toast(mainContext);
                    toast.setGravity(Gravity.FILL_HORIZONTAL | Gravity.BOTTOM, 0, 0);
                    toast.setDuration(Toast.LENGTH_LONG);
                    toast.setView(layout);
                    toast.show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Switch> call, @NonNull Throwable t) {
                binding.switchInfoLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                @SuppressLint("InflateParams")
                View layout = LayoutInflater.from(mainContext).inflate(R.layout.toast_layout, null);
                TextView Ok = layout.findViewById(R.id.okBtn);
                @SuppressLint({"MissingInflatedId", "LocalSuppress"})
                TextView header = layout.findViewById(R.id.headerTv);
                @SuppressLint({"MissingInflatedId", "LocalSuppress"})
                TextView description = layout.findViewById(R.id.descripTv);
                header.setText(mainContext.getString(R.string.error));
                description.setText(mainContext.getString(R.string.error_msg));
                Toast toast = new Toast(mainContext);
                toast.setGravity(Gravity.FILL_HORIZONTAL | Gravity.BOTTOM, 0, 0);
                toast.setDuration(Toast.LENGTH_LONG);
                toast.setView(layout);
                toast.show();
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
        } else {
            call = apiInterface.getCableData(requestObject);
        }
        call.enqueue(new Callback<Cable>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onResponse(@NonNull Call<Cable> call, @NonNull Response<Cable> response) {
                binding.cableInfoLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                if (response.code() == 200) {
                    try {
                        Cable cable = response.body();
                        assert cable != null;
                        if (cable.getOutput() != null) {
                            if (cable.getOutput() != null) {
                                if (cable.getOutput().getSectionId() != null && !cable.getOutput().getSectionId().isEmpty()) {
                                    binding.sectionTv.setText(cable.getOutput().getSectionId());
                                } else {
                                    binding.sectionTv.setText("UNDEFINED");
                                }

                                if (cable.getOutput().getPhase() != null) {
                                    if (cable.getOutput().getPhase() == 7) {
                                        binding.aChkBox.setChecked(true);
                                        binding.bChkBox.setChecked(true);
                                        binding.cChkBox.setChecked(true);
                                    } else if (cable.getOutput().getPhase() == 1) {
                                        binding.aChkBox.setChecked(true);
                                        binding.bChkBox.setChecked(false);
                                        binding.cChkBox.setChecked(false);
                                    } else if (cable.getOutput().getPhase() == 3) {
                                        binding.cChkBox.setChecked(true);
                                        binding.aChkBox.setChecked(false);
                                        binding.bChkBox.setChecked(false);
                                    }
                                }

                                if (cable.getOutput().getZoneId() != null) {
                                    binding.zoneTv.setText(cable.getOutput().getZoneId().toString());
                                } else {
                                    binding.zoneTv.setText("UNDEFINED");
                                }

                                if (cable.getOutput().getDeviceType() != null) {
                                    if (cable.getOutput().getDeviceType() == 1) {
                                        binding.cableTypeTv.setText("Cable");
                                    } else if (cable.getOutput().getDeviceType() == 2) {
                                        binding.cableTypeTv.setText("OverHead");
                                    } else if (cable.getOutput().getDeviceType() == 23) {
                                        binding.cableTypeTv.setText("Unbalance");
                                    }
                                }

                                if (cable.getOutput().getDeviceNumber() != null && !cable.getOutput().getDeviceNumber().isEmpty() && !cable.getOutput().getDeviceNumber().equals("null")) {
                                    binding.cnumberTv.setText(cable.getOutput().getDeviceNumber());
                                } else {
                                     binding.cnumberTv.setText("UNDEFINED");
                                 }

                                 if (cable.getOutput().getStatus() != null) {
                                     String stVal = String.valueOf(cable.getOutput().getStatus()).trim();
                                     if ("0".equals(stVal)) {
                                         binding.cstatusTv.setText("Connected");
                                     } else if ("1".equals(stVal)) {
                                         binding.cstatusTv.setText("DisConnected");
                                     } else {
                                         binding.cstatusTv.setText("By Passed");
                                     }
                                 }

                                if (cable.getOutput().getLength() != null) {
                                    binding.clengthTv.setText(cable.getOutput().getLength().toString() + " " + "m");
                                }

                                if (!cable.getOutput().getCableId().isEmpty() && cable.getOutput().getCableId() != null) {
                                    binding.ccableIdTv.setText(cable.getOutput().getCableId());
                                }

                                if (cable.getOutput().getNumberOfCableInParallel() != null) {
                                    binding.cnbCablePhaseTv.setText(cable.getOutput().getNumberOfCableInParallel().toString());
                                }

                                if (cable.getOutput().getOperatingTemperature() != null) {
                                    binding.condTempTv.setText(cable.getOutput().getOperatingTemperature().toString() + " " + "Â°F");
                                }

                                if (cable.getOutput().getNominalRating() != null && !cable.getOutput().getNominalRating().toString().isEmpty()) {
                                    binding.caNominalRating.setText(cable.getOutput().getNominalRating().toString() + " " + "A");
                                }

                                if (cable.getOutput().getCableType() != null) {
                                    if (cable.getOutput().getCableType() == 0) {
                                        binding.cableTypeTv.setText("1C");
                                    } else if (cable.getOutput().getCableType() == 1) {
                                        binding.cableTypeTv.setText("3C");
                                    } else if (cable.getOutput().getCableType() == 2) {
                                        binding.cableTypeTv.setText("3PLEX");
                                    } else if (cable.getOutput().getCableType() == 3) {
                                        binding.cableTypeTv.setText("4PLEX");
                                    } else if (cable.getOutput().getCableType() == 4) {
                                        binding.cableTypeTv.setText("Undefined");
                                    } else if (cable.getOutput().getCableType() == 5) {
                                        binding.cableTypeTv.setText("3C/G");
                                    } else if (cable.getOutput().getCableType() == 6) {
                                        binding.cableTypeTv.setText("2PLEX");
                                    }
                                }

                                if (cable.getOutput().getMaterialID() != null) {
                                    binding.conductorMaterialTv.setText(cable.getOutput().getMaterialID().toString());
                                } else {
                                    binding.conductorMaterialTv.setText("Default");
                                }

                                if (cable.getOutput().getCableSize() != null) {
                                    binding.conductorSizeTv.setText(cable.getOutput().getCableSize().toString() + " " + "mmÂ²");
                                }

                                if (cable.getOutput().getInsulationType() != null && !cable.getOutput().getInsulationType().equals("null")) {
                                    binding.insulationTypeTv.setText(cable.getOutput().getInsulationType());
                                } else {binding.insulationTypeTv.setText("None");}

                                if (cable.getOutput().getFROMNodeId() != null && !cable.getOutput().getFROMNodeId().equals("null")) {
                                    binding.idFromNodesTv.setText(cable.getOutput().getFROMNodeId());
                                }

                                if (cable.getOutput().getTONodeId() != null && !cable.getOutput().getTONodeId().equals("null")) {
                                    binding.idToNodeTv.setText(cable.getOutput().getTONodeId());
                                }

                                binding.corTypeChk.setChecked(!cable.getOutput().getToNodeId().equals("null") || !cable.getOutput().getFromNodeId().equals("null"));

                                if (voltage != null) {
                                    binding.cableVoltage.setText(voltage);
                                }

                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    @SuppressLint("InflateParams")
                    View layout = LayoutInflater.from(mainContext).inflate(R.layout.toast_layout, null);
                    TextView Ok = layout.findViewById(R.id.okBtn);
                    @SuppressLint({"MissingInflatedId", "LocalSuppress"}) TextView header = layout.findViewById(R.id.headerTv);
                    @SuppressLint({"MissingInflatedId", "LocalSuppress"}) TextView description = layout.findViewById(R.id.descripTv);
                    header.setText(response.message() + " - " + response.code());
                    description.setText(mainContext.getString(R.string.error_msg));
                    Toast toast = new Toast(mainContext);
                    toast.setGravity(Gravity.FILL_HORIZONTAL | Gravity.BOTTOM, 0, 0);
                    toast.setDuration(Toast.LENGTH_LONG);
                    toast.setView(layout);
                    toast.show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Cable> call, @NonNull Throwable t) {
                binding.cableInfoLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                @SuppressLint("InflateParams")
                View layout = LayoutInflater.from(mainContext).inflate(R.layout.toast_layout, null);
                TextView Ok = layout.findViewById(R.id.okBtn);
                @SuppressLint({"MissingInflatedId", "LocalSuppress"}) TextView header = layout.findViewById(R.id.headerTv);
                @SuppressLint({"MissingInflatedId", "LocalSuppress"}) TextView description = layout.findViewById(R.id.descripTv);
                header.setText(mainContext.getString(R.string.error));
                description.setText(mainContext.getString(R.string.error_msg));
                Toast toast = new Toast(mainContext);
                toast.setGravity(Gravity.FILL_HORIZONTAL | Gravity.BOTTOM, 0, 0);
                toast.setDuration(Toast.LENGTH_LONG);
                toast.setView(layout);
                toast.show();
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
        } else {
            call = apiInterface.getOverheadData(requestObject);
        }
        call.enqueue(new Callback<Overhead>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onResponse(@NonNull Call<Overhead> call, @NonNull Response<Overhead> response) {
                binding.overheadInfoLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                if (response.code() == 200) {
                    try {
                        Overhead overhead = response.body();
                        assert overhead != null;
                        if (overhead.getOutput() != null) {
                            if (!overhead.getOutput().getSectionId().isEmpty() && !overhead.getOutput().getSectionId().equals("null") && overhead.getOutput().getSectionId() != null) {
                                binding.sectionTv.setText(overhead.getOutput().getSectionId());
                            } else {
                                binding.sectionTv.setText("UNDEFINED");
                            }

                            if (overhead.getOutput().getPhase() != null) {
                                if (overhead.getOutput().getPhase() == 7) {
                                    binding.aChkBox.setChecked(true);
                                    binding.bChkBox.setChecked(true);
                                    binding.cChkBox.setChecked(true);
                                } else if (overhead.getOutput().getPhase() == 1) {
                                    binding.aChkBox.setChecked(true);
                                    binding.bChkBox.setChecked(false);
                                    binding.cChkBox.setChecked(false);
                                } else if (overhead.getOutput().getPhase() == 2) {
                                    binding.bChkBox.setChecked(true);
                                    binding.cChkBox.setChecked(false);
                                    binding.aChkBox.setChecked(false);
                                } else if (overhead.getOutput().getPhase() == 3) {
                                    binding.cChkBox.setChecked(true);
                                    binding.aChkBox.setChecked(false);
                                    binding.bChkBox.setChecked(false);
                                }
                            }

                            if (overhead.getOutput().getZoneId() != null) {
                                binding.zoneTv.setText(overhead.getOutput().getZoneId().toString());
                            } else {
                                binding.zoneTv.setText("UNDEFINED");
                            }

                            if (overhead.getOutput().getDeviceType() != null) {
                                if (overhead.getOutput().getDeviceType() == 1) {
                                    binding.overheadTyeTv.setText("Cable");
                                } else if (overhead.getOutput().getDeviceType() == 2) {
                                    binding.overheadTyeTv.setText("OverHead");
                                } else if (overhead.getOutput().getDeviceType() == 23) {
                                    binding.overheadTyeTv.setText("Unbalance");
                                }
                            } else {
                                binding.overheadTyeTv.setText("UNDEFINED");
                            }

                            if (!overhead.getOutput().getDeviceNumber().isEmpty() && !overhead.getOutput().getDeviceNumber().equals("null") && overhead.getOutput().getDeviceNumber() != null) {
                                binding.overheadNumberTv.setText(overhead.getOutput().getDeviceNumber());
                            } else {
                                binding.overheadNumberTv.setText("UNDEFINED");
                            }

                            if (overhead.getOutput().getStatus() != null) {
                                String stVal = String.valueOf(overhead.getOutput().getStatus()).trim();
                                if ("0".equals(stVal)) {
                                    binding.overheadStatusTv.setText("Connected");
                                } else if ("1".equals(stVal)) {
                                    binding.overheadStatusTv.setText("DisConnected");
                                } else {
                                    binding.overheadStatusTv.setText("By Passed");
                                }
                            } else {
                                binding.overheadStatusTv.setText("UNDEFINED");
                            }

                            if (overhead.getOutput().getLength() != null) {
                                binding.overheadLengthTv.setText(overhead.getOutput().getLength().toString() + " " + "m");
                            } else {
                                binding.overheadLengthTv.setText("UNDEFINED");
                            }

                            if (!overhead.getOutput().getLineId().isEmpty() && !overhead.getOutput().getLineId().equals("null") && overhead.getOutput().getLineId() != null) {
                                binding.overheadLengthIdTv.setText(overhead.getOutput().getLineId());
                            } else {
                                binding.overheadLengthIdTv.setText("UNDEFINED");
                            }

                            if (overhead.getOutput().getNominalRating() != null && !overhead.getOutput().getNominalRating().toString().isEmpty()) {
                                binding.ohNominalRating.setText(overhead.getOutput().getNominalRating().toString() + " " + "A");
                            }

                            if (overhead.getOutput().getPositiveSequenceResistance() != null) {
                                binding.positiveSequenceFirstTv.setText(overhead.getOutput().getPositiveSequenceResistance().toString() + " " + "R + jXâ„¦/km");
                            } else {
                                binding.positiveSequenceFirstTv.setText("");
                            }

                            if (overhead.getOutput().getPositiveSequenceReactance() != null) {
                                binding.positiveSequenceSecondTv.setText(overhead.getOutput().getPositiveSequenceReactance().toString() + " " + "G + jBÂµS/km");
                            }

                            if (overhead.getOutput().getZeroSequenceResistance() != null) {
                                binding.zeroSequenceFirstTv.setText(overhead.getOutput().getZeroSequenceResistance().toString() + " " + "R + jXâ„¦/km");
                            }

                            if (overhead.getOutput().getZeroSequenceReactance() != null) {
                                binding.zeroSequenceSecondTv.setText(overhead.getOutput().getZeroSequenceReactance().toString() + " " + "G + jBÂµS/km");
                            }

                            if (!overhead.getOutput().getFromNodeId().isEmpty() && !overhead.getOutput().getFromNodeId().equals("null") && overhead.getOutput().getFromNodeId() != null) {
                                binding.idFromNodesTv.setText(overhead.getOutput().getFromNodeId());
                            }

                            if (!overhead.getOutput().getToNodeId().isEmpty() && !overhead.getOutput().getToNodeId().equals("null") && overhead.getOutput().getToNodeId() != null) {
                                binding.idToNodeTv.setText(overhead.getOutput().getToNodeId());
                            }

                            binding.corTypeChk.setChecked(overhead.getOutput().getFromNodeId() != null || !overhead.getOutput().getFromNodeId().equals("null"));

                            if (voltage != null) {
                                binding.overheadVoltage.setText(voltage);
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    @SuppressLint("InflateParams")
                    View layout = LayoutInflater.from(mainContext).inflate(R.layout.toast_layout, null);
                    TextView Ok = layout.findViewById(R.id.okBtn);
                    @SuppressLint({"MissingInflatedId", "LocalSuppress"}) TextView header = layout.findViewById(R.id.headerTv);
                    @SuppressLint({"MissingInflatedId", "LocalSuppress"}) TextView description = layout.findViewById(R.id.descripTv);
                    header.setText(response.message() + " - " + response.code());
                    description.setText(mainContext.getString(R.string.error_msg));
                    Toast toast = new Toast(mainContext);
                    toast.setGravity(Gravity.FILL_HORIZONTAL | Gravity.BOTTOM, 0, 0);
                    toast.setDuration(Toast.LENGTH_LONG);
                    toast.setView(layout);
                    toast.show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Overhead> call, @NonNull Throwable t) {
                binding.overheadInfoLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                @SuppressLint("InflateParams")
                View layout = LayoutInflater.from(mainContext).inflate(R.layout.toast_layout, null);
                TextView Ok = layout.findViewById(R.id.okBtn);
                @SuppressLint({"MissingInflatedId", "LocalSuppress"}) TextView header = layout.findViewById(R.id.headerTv);
                @SuppressLint({"MissingInflatedId", "LocalSuppress"}) TextView description = layout.findViewById(R.id.descripTv);
                header.setText(mainContext.getString(R.string.error));
                description.setText(mainContext.getString(R.string.error_msg));
                Toast toast = new Toast(mainContext);
                toast.setGravity(Gravity.FILL_HORIZONTAL | Gravity.BOTTOM, 0, 0);
                toast.setDuration(Toast.LENGTH_LONG);
                toast.setView(layout);
                toast.show();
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
            public void onResponse(Call<Unbalanced> call, Response<Unbalanced> response) {
                binding.unbalanceInfoLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                if (response.code() == 200) {
                    try {
                        Unbalanced unbalanced = response.body();
                        assert unbalanced != null;
                        if (unbalanced.getOutput() != null) {
                        }
                    } catch (Exception e) {
                    }
                } else {
                }

            }

            @Override
            public void onFailure(Call<Unbalanced> call, Throwable t) {
                binding.unbalanceInfoLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);

            }
        });
    }

    private void getEquipment(String voltage) {
        JsonObject jsonObject = new JsonObject();
        if (prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
            jsonObject.addProperty("Type", "Equipment");
            jsonObject.addProperty("Subtype", "12".equals(deviceType) ? "Sectionalizer" : "Reclosure");
            jsonObject.addProperty("UserType", prefManager.getUserType());
            jsonObject.addProperty("application_id", prefManager.getApplicationID());
            jsonObject.addProperty("filename", prefManager.getFileName());
        } else if (prefManager.getEditMode().equalsIgnoreCase("SXST")) {
            jsonObject.addProperty("Type", "Equipment");
            jsonObject.addProperty("Subtype", "12".equals(deviceType) ? "Sectionalizer" : "Reclosure");
            jsonObject.addProperty("UserType", prefManager.getUserType());
            jsonObject.addProperty("UploadId", prefManager.getApplicationID());
        } else {
            jsonObject.addProperty("NetworkId", networkId);
            jsonObject.addProperty("Type", "Voltage");
            jsonObject.addProperty("Voltage", voltage);
            jsonObject.addProperty("Subtype", "Fuse");
            jsonObject.addProperty("UserType", prefManager.getUserType());
            jsonObject.addProperty("CYMDBNET", prefManager.getDBName());
        }
        ApiInterface apiInterface = RetrofitClient.getClient(mainContext).create(ApiInterface.class);
        Call<EquipmentModel> call;
        if (prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")){
            call = apiInterface.getEquipmentDataSXST(jsonObject);
        }else {
            call = apiInterface.getEquipmentData(jsonObject);
        }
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
                            switchIdList = equipmentId.toArray(new String[0]);
                            if (currentLineId != null && !currentLineId.equals("Undefined") && !java.util.Arrays.asList(switchIdList).contains(currentLineId)) {
                                String[] tempList = new String[switchIdList.length + 1];
                                System.arraycopy(switchIdList, 0, tempList, 0, switchIdList.length);
                                tempList[switchIdList.length] = currentLineId;
                                switchIdList = tempList;
                            }
                        } else {
                            switchIdList = currentLineId != null ? new String[]{currentLineId} : new String[0];
                        }
                        ArrayAdapter<String> idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, switchIdList);
                        idAdapter.setDropDownViewResource(R.layout.custom_spinner);
                        binding.tyeTv.setAdapter(idAdapter);
                        if (switchIdList.length > 0) {
                            binding.tyeTv.setText(currentLineId != null ? currentLineId : "Undefined", false);
                        } else {
                            binding.tyeTv.setText("", false);
                        }
                        idAdapter.notifyDataSetChanged();
                    } catch (Exception e) {
                        switchIdList = new String[0];
                        ArrayAdapter<String> idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, switchIdList);
                        idAdapter.setDropDownViewResource(R.layout.custom_spinner);
                        binding.tyeTv.setAdapter(idAdapter);
                        binding.tyeTv.setText("", false);
                        idAdapter.notifyDataSetChanged();
                    }
                } else {
                    switchIdList = currentLineId != null ? new String[]{currentLineId} : new String[0];
                    ArrayAdapter<String> idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, switchIdList);
                    idAdapter.setDropDownViewResource(R.layout.custom_spinner);
                    binding.tyeTv.setAdapter(idAdapter);
                }
            }

            @Override
            public void onFailure(@NonNull Call<EquipmentModel> call, @NonNull Throwable t) {
                switchIdList = currentLineId != null ? new String[]{currentLineId} : new String[0];
                ArrayAdapter<String> idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, switchIdList);
                idAdapter.setDropDownViewResource(R.layout.custom_spinner);
                binding.tyeTv.setAdapter(idAdapter);
                idAdapter.notifyDataSetChanged();
            }
        });
    }

    private void checkDetails() {
        boolean isCancel = false;
        View focusView = null;

        if (binding.numberTv.getText().toString().trim().isEmpty()) {
            binding.numberTv.setError("Device Number cannot be empty!");
            focusView = binding.numberTv;
            isCancel = true;
        }

        if (binding.sectionTv.getText().toString().trim().isEmpty()) {
            binding.sectionTv.setError("Section ID cannot be empty!");
            focusView = binding.sectionTv;
            isCancel = true;
        }

        String status = "";
        if (binding.statusTv.getText().toString().trim().isEmpty()) {
            binding.statusTv.setError("Please select a status!");
            focusView = binding.statusTv;
            isCancel = true;
        } else {
            status = binding.statusTv.getText().toString().trim();
            ArrayAdapter<?> statusAdapter = (ArrayAdapter<?>) binding.statusTv.getAdapter();
            boolean isValidStatus = false;
            for (int i = 0; i < statusAdapter.getCount(); i++) {
                if (status.equals(statusAdapter.getItem(i).toString())) {
                    isValidStatus = true;
                    break;
                }
            }
            if (!isValidStatus) {
                binding.statusTv.setError("Invalid status selected!");
                focusView = binding.statusTv;
                isCancel = true;
            }
        }

        String id = "";
        if (binding.tyeTv.getText().toString().trim().isEmpty()) {
            binding.tyeTv.setError("Please select an ID!");
            focusView = binding.tyeTv;
            isCancel = true;
        } else {
            id = binding.tyeTv.getText().toString().trim();
            ArrayAdapter<?> idAdapter = (ArrayAdapter<?>) binding.tyeTv.getAdapter();
            // No list when the equipment call failed, the current equipment ID is kept
            boolean isValidId = idAdapter == null;
            for (int i = 0; idAdapter != null && i < idAdapter.getCount(); i++) {
                if (id.equals(idAdapter.getItem(i).toString())) {
                    isValidId = true;
                    break;
                }
            }
            if (!isValidId) {
                binding.tyeTv.setError("Invalid ID selected!");
                focusView = binding.tyeTv;
                isCancel = true;
            }
        }

        if (isCancel) {
            focusView.requestFocus();
        } else {
            String deviceNumber = binding.numberTv.getText().toString().trim();
            String statusCode = status.equals("Connected") ? "0" : "1";
            String deviceType = this.deviceType;
            String cymdbnet = prefManager.getDBName() != null ? prefManager.getDBName() : "";

            if (networkId == null) {
                Snackbar.make(findViewById(android.R.id.content), "Network ID is missing.", Snackbar.LENGTH_SHORT).show();
                return;
            }

            final String finalId = id;
            if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(mainContext)) {
                if (!readOnly && ("NSC".equalsIgnoreCase(prefManager.getEditMode()) || prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST"))) {
                    updateDevice(networkId, deviceType, deviceNumber, finalId, statusCode, cymdbnet);
                }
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
                        if (!readOnly && ("NSC".equalsIgnoreCase(prefManager.getEditMode()) || prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST"))) {
                            updateDevice(networkId, deviceType, deviceNumber, finalId, statusCode, cymdbnet);
                        }
                        dialog.dismiss();
                    }
                });
                dialog.setCanceledOnTouchOutside(false);
                dialog.setCancelable(false);
                dialog.show();
            }
        }
    }

    private void updateDevice(String networkId, String deviceType, String deviceNumber, String id, String status, String cymdbnet) {
        // progressBarLayout.setProcessText("Updating Device...");
        // progressBarLayout.setVisibility(View.VISIBLE);
        binding.updateProgressBar.setVisibility(View.VISIBLE);
        JsonObject deviceObject = new JsonObject();
        deviceObject.addProperty("NetworkId", networkId);
        deviceObject.addProperty("DeviceType", deviceType);
        deviceObject.addProperty("DeviceNumber", deviceNumber);
        deviceObject.addProperty("ID", id);
        try {
            deviceObject.addProperty("Status", Integer.parseInt(status));
        } catch (Exception e) {
            deviceObject.addProperty("Status", status);
        }
        JsonArray dataArray = new JsonArray();
        dataArray.add(deviceObject);
        JsonObject obj = new JsonObject();
        obj.add("Data", dataArray);

        if (prefManager.getEditMode().equalsIgnoreCase("SXST")) {
            obj.addProperty("id", prefManager.getApplicationID());
        } else if (prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
            obj.addProperty("application_id", prefManager.getApplicationID());
            obj.addProperty("filename", prefManager.getFileName());
        } else {
            deviceObject.addProperty("CYMDBNET", cymdbnet);
        }

        ApiInterface apiInterface = RetrofitClient.getClient(mainContext).create(ApiInterface.class);
        Call<UpdateDeviceModel> call;
        if (prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")||prefManager.getEditMode().equalsIgnoreCase("SXST")){
            call = apiInterface.getSXSTDeviceUpdate(obj);
        } else {
            call = apiInterface.deviceUpdate(obj);
        }
        call.enqueue(new Callback<UpdateDeviceModel>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onResponse(@NonNull Call<UpdateDeviceModel> call, @NonNull Response<UpdateDeviceModel> response) {
                if (response.code() == 200) {
                    if (prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")||prefManager.getEditMode().equalsIgnoreCase("SXST")) {
                        sendLocationUpdate(apiInterface);
                    } else {
                        progressBarLayout.setVisibility(View.GONE);
                        binding.updateProgressBar.setVisibility(View.GONE);
                        try {
                            UpdateDeviceModel updateDeviceModel = response.body();
                            assert updateDeviceModel != null;
                            String message = updateDeviceModel.getResults() != null && !updateDeviceModel.getResults().isEmpty()
                                    ? updateDeviceModel.getResults().get(0).getMessage()
                                    : "Device updated successfully";
                            Snackbar snack = Snackbar.make(findViewById(android.R.id.content), message, Snackbar.LENGTH_LONG);
                            snack.show();
                            dismiss();
                        } catch (Exception e) {
                            e.printStackTrace();
                            Snackbar.make(findViewById(android.R.id.content), response.message() != null ? response.message() : "Error occurred", Snackbar.LENGTH_LONG).show();
                        }
                    }
                } else {
                    progressBarLayout.setVisibility(View.GONE);
                    binding.updateProgressBar.setVisibility(View.GONE);
                    Snackbar.make(findViewById(android.R.id.content), response.message() + " - " + response.code(), Snackbar.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<UpdateDeviceModel> call, @NonNull Throwable t) {
                progressBarLayout.setVisibility(View.GONE);
                binding.updateProgressBar.setVisibility(View.GONE);
                Snackbar.make(findViewById(android.R.id.content), t.getMessage() != null ? t.getMessage() : "Request failed", Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void sendLocationUpdate(ApiInterface apiInterface) {
        progressBarLayout.setProcessText("Updating Device Location...");
        progressBarLayout.setVisibility(View.VISIBLE);
        JsonObject locationObj = new JsonObject();
        if (prefManager.getEditMode().equalsIgnoreCase("SXST")) {
            locationObj.addProperty("id", prefManager.getApplicationID());
        } else if (prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
            locationObj.addProperty("application_id", prefManager.getApplicationID());
            locationObj.addProperty("filename", prefManager.getFileName());
        }

        JsonObject sectionObj = new JsonObject();
        sectionObj.addProperty("SectionId", binding.sectionTv.getText().toString().trim());
        sectionObj.addProperty("NetworkId", networkId);

        String selectedLocation = binding.location.getText().toString().trim();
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
                progressBarLayout.setVisibility(View.GONE);
                Snackbar snack = Snackbar.make(findViewById(android.R.id.content), "Device and location updated successfully", Snackbar.LENGTH_LONG);
                snack.show();
                dismiss();
            }
            @Override
            public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
                progressBarLayout.setVisibility(View.GONE);
                Snackbar.make(findViewById(android.R.id.content), "Location update failed: " + (t.getMessage() != null ? t.getMessage() : "Request failed"), Snackbar.LENGTH_LONG).show();
                dismiss();
            }
        });
    }
}
