package com.techlabs.apdcl.view.LayerInfo.DeviceInfo;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.util.Log;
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
import com.google.gson.JsonObject;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.Args;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.Utils.ResponseDataUtils;
import com.techlabs.apdcl.databinding.BreakerMoreinfoLayoutBinding;
import com.techlabs.apdcl.models.Line.Cable;
import com.techlabs.apdcl.models.Line.Overhead;
import com.techlabs.apdcl.models.Line.Unbalanced;
import com.techlabs.apdcl.models.device.Breaker;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;
import com.techlabs.apdcl.models.del.UpdateDeviceModel;
import com.techlabs.apdcl.models.EquipmentModel;
import com.google.gson.JsonArray;

import java.util.Objects;

import com.google.android.material.snackbar.Snackbar;
import com.techlabs.apdcl.Utils.ProgressBarLayout;
import com.techlabs.apdcl.view.newConnection.TaskDialogHelper;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BreakerDialog extends Dialog {

    private ProgressBarLayout progressBarLayout;
    private Context mainContext;
    private BreakerMoreinfoLayoutBinding binding;
    private JsonObject requestObject = new JsonObject();
    private PrefManager prefManager;
    private String networkId;
    private String voltage;
    private String deviceNumber;
    private String deviceType;
    private String[] unBalanceIdList;
    private String currentLineId;
    private String[] breakerIdList = new String[0];
    private String[] statusList = {"Connected", "Disconnected"};
    private String[] locationList = {"At From Node", "At To Node", "At Middle Node"};
    private final boolean readOnly;

    public BreakerDialog(@NonNull Context context, String networkId, String voltage, String deviceNumber, String deviceType,boolean readOnly) {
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
        binding = BreakerMoreinfoLayoutBinding.inflate(getLayoutInflater());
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
            binding.addTaskBtn.setOnClickListener(v -> TaskDialogHelper.showTaskDialog(mainContext, prefManager, "Breaker", deviceNumber));
        }

        binding.btnLayout.setBackground(mainContext.getDrawable(R.drawable.background_layout));
        binding.cableBtn.setBackground(mainContext.getDrawable(R.drawable.background_layout));
        binding.cableBtn.setTextColor(getContext().getColor(R.color.white));
        binding.nodeBtn.setBackground(mainContext.getDrawable(R.drawable.background_layout));
        binding.nodeBtn.setTextColor(getContext().getColor(R.color.white));
        binding.breakerInfoLayout.setVisibility(View.VISIBLE);

        if (!readOnly && (("NSC".equalsIgnoreCase(prefManager.getEditMode())) || prefManager.getEditMode().equalsIgnoreCase("SXST")|| prefManager.getEditMode().equalsIgnoreCase("NSC_SXST"))) {
            binding.editBreakerLayout.setVisibility(View.VISIBLE);
            binding.aChkBox.setClickable(true);
            binding.bChkBox.setClickable(true);
            binding.cChkBox.setClickable(true);
            binding.statusTv.setEnabled(true);
            binding.tyeTv.setEnabled(true);
            binding.locationBrTv.setEnabled(true);
        } else {
            binding.editBreakerLayout.setVisibility(View.GONE);
            binding.aChkBox.setClickable(false);
            binding.bChkBox.setClickable(false);
            binding.cChkBox.setClickable(false);
            binding.statusTv.setEnabled(false);
            binding.tyeTv.setEnabled(false);
            binding.locationBrTv.setEnabled(false);
        }
        binding.headerTitle.setText("Breaker");
        binding.shimmerView.startShimmer();

        binding.imgClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });

        binding.tyeTv.setThreshold(0);
        binding.tyeTv.setOnClickListener(v -> binding.tyeTv.showDropDown());

        binding.statusTv.setThreshold(0);
        binding.statusTv.setOnClickListener(v -> binding.statusTv.showDropDown());

        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, statusList);
        statusAdapter.setDropDownViewResource(R.layout.custom_spinner);
        binding.statusTv.setAdapter(statusAdapter);

        binding.locationBrTv.setThreshold(0);
        binding.locationBrTv.setOnClickListener(v -> binding.locationBrTv.showDropDown());

        ArrayAdapter<String> locationAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, locationList);
        locationAdapter.setDropDownViewResource(R.layout.custom_spinner);
        binding.locationBrTv.setAdapter(locationAdapter);

        binding.okbtns.setOnClickListener(v -> checkDetails());
        binding.canclebtns.setOnClickListener(v -> dismiss());

        if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(getContext())) {
            getBreakerInfo();
            if ("NSC".equalsIgnoreCase(prefManager.getEditMode()) || prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
                getEquipment(voltage);
            }
        }

        binding.breakerBtn.setOnClickListener(view -> {
            binding.breakerBtn.setBackground(getContext().getDrawable(R.drawable.pop_btn_background));
            binding.breakerBtn.setTextColor(getContext().getColor(R.color.black));
            binding.cableBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
            binding.cableBtn.setTextColor(getContext().getColor(R.color.white));
            binding.nodeBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
            binding.nodeBtn.setTextColor(getContext().getColor(R.color.white));
            binding.breakerInfoLayout.setVisibility(View.VISIBLE);
            if (!readOnly && ("NSC".equalsIgnoreCase(prefManager.getEditMode()) || prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST"))) {
                binding.editBreakerLayout.setVisibility(View.VISIBLE);
            } else {
                binding.editBreakerLayout.setVisibility(View.GONE);
            }
            binding.cableInfoLayout.setVisibility(View.GONE);
            binding.overheadInfoLayout.setVisibility(View.GONE);
            binding.unbalanceInfoLayout.setVisibility(View.GONE);
            binding.nodeInfoLayout.setVisibility(View.GONE);
            binding.headerTitle.setText("Breaker");
        });

        binding.cableBtn.setOnClickListener(view -> {
            binding.cableBtn.setBackground(getContext().getDrawable(R.drawable.pop_btn_background));
            binding.cableBtn.setTextColor(getContext().getColor(R.color.black));
            binding.nodeBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
            binding.nodeBtn.setTextColor(getContext().getColor(R.color.white));
            binding.breakerBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
            binding.breakerBtn.setTextColor(getContext().getColor(R.color.white));
            binding.breakerInfoLayout.setVisibility(View.GONE);
            binding.editBreakerLayout.setVisibility(View.GONE);
            binding.nodeInfoLayout.setVisibility(View.GONE);
            if (binding.cableBtn.getText().toString().equals("Cable")) {
                binding.headerTitle.setText("Cable");
                binding.cableInfoLayout.setVisibility(View.VISIBLE);
                binding.overheadInfoLayout.setVisibility(View.GONE);
                binding.unbalanceInfoLayout.setVisibility(View.GONE);
                binding.unbalanceInfoLayout.setVisibility(View.GONE);
                if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(getContext())) {
                    if (!requestObject.toString().contains("{}")) {
                        getCableInfo();
                    } else {
                        Snackbar snack = Snackbar.make(findViewById(android.R.id.content), "Not Data", Snackbar.LENGTH_LONG);
                        snack.show();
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
                                getCableInfo();
                            }
                        }
                    });
                    dialog.setCanceledOnTouchOutside(false);
                    dialog.setCancelable(false);
                    dialog.show();
                }
            } else if (binding.cableBtn.getText().toString().equals("Balance")) {
                binding.headerTitle.setText("Overhead Line Balanced");
                binding.overheadInfoLayout.setVisibility(View.VISIBLE);
                binding.cableInfoLayout.setVisibility(View.GONE);
                binding.unbalanceInfoLayout.setVisibility(View.GONE);
                if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(getContext())) {
                    if (!requestObject.toString().contains("{}")) {
                        getOverheadInfo();
                    } else {
                        Snackbar snack = Snackbar.make(findViewById(android.R.id.content), "Not Data", Snackbar.LENGTH_LONG);
                        snack.show();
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
                                getOverheadInfo();
                            }
                        }
                    });
                    dialog.setCanceledOnTouchOutside(false);
                    dialog.setCancelable(false);
                    dialog.show();
                }
            } else {
                binding.headerTitle.setText("Overhead Line UnBalance");
                binding.unbalanceInfoLayout.setVisibility(View.VISIBLE);
                binding.overheadInfoLayout.setVisibility(View.GONE);
                binding.cableInfoLayout.setVisibility(View.GONE);
                binding.unbalanceInfoLayout.setVisibility(View.GONE);
                if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(getContext())) {
                    if (!requestObject.toString().contains("{}")) {
                        getUnBalanceInfo();
                    } else {
                        Snackbar snack = Snackbar.make(findViewById(android.R.id.content), "Not Data", Snackbar.LENGTH_LONG);
                        snack.show();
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
            binding.cableBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
            binding.cableBtn.setTextColor(getContext().getColor(R.color.white));
            binding.breakerBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
            binding.breakerBtn.setTextColor(getContext().getColor(R.color.white));
            binding.nodeInfoLayout.setVisibility(View.VISIBLE);
            binding.editBreakerLayout.setVisibility(View.GONE);
            binding.breakerInfoLayout.setVisibility(View.GONE);
            binding.cableInfoLayout.setVisibility(View.GONE);
            binding.overheadInfoLayout.setVisibility(View.GONE);
            binding.unbalanceInfoLayout.setVisibility(View.GONE);
            binding.headerTitle.setText("Node");
        });

    }

    private void getBreakerInfo() {
        binding.breakerInfoLayout.setVisibility(View.GONE);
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
        Call<Breaker>  call;
        if (prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")){
            call = apiInterface.getSXSTBreakerData(jsonObject);
        } else {
            call = apiInterface.getBreakerData(jsonObject);
        }
        call.enqueue(new Callback<Breaker>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onResponse(@NonNull Call<Breaker> call, @NonNull Response<Breaker> response) {
                BreakerMoreinfoLayoutBinding localBinding = binding;
                if (localBinding == null) {
                    return;
                }
                localBinding.breakerInfoLayout.setVisibility(View.VISIBLE);
                localBinding.shimmerView.stopShimmer();
                localBinding.shimmerView.setVisibility(View.GONE);
                if (response.code() == 200) {
                    try {
                        Breaker breaker = response.body();
                        assert breaker != null;
                        if (breaker.getOutput() != null) {
                            if (breaker.getOutput().getDeviceTypeLine() != null) {
                                binding.btnLayout.setWeightSum(3);
                                binding.cableBtn.setVisibility(View.VISIBLE);
                                if (breaker.getOutput().getDeviceTypeLine().equals("1")) {
                                    binding.cableBtn.setText("Cable");
                                } else if (breaker.getOutput().getDeviceTypeLine().equals("2")) {
                                    binding.cableBtn.setText("Balance");
                                } else if (breaker.getOutput().getDeviceTypeLine().equals("17")) {
                                    binding.cableBtn.setText("UnBalance");
                                } else {
                                    binding.cableBtn.setText("");
                                }
                            } else {
                                binding.btnLayout.setWeightSum(2);
                                binding.cableBtn.setVisibility(View.GONE);
                            }

                            if (prefManager.getUserType() != null && breaker.getOutput().getDeviceTypeLine() != null && !breaker.getOutput().getDeviceNumber().equals("null")) {
                                requestObject.addProperty("DeviceNumber", breaker.getOutput().getLineDeviceNumber());
                                requestObject.addProperty("DeviceType", breaker.getOutput().getDeviceTypeLine().toString());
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

                            if (breaker.getOutput().getSectionId() != null && !breaker.getOutput().getSectionId().isEmpty() && !breaker.getOutput().getSectionId().equals("null")) {
                                binding.sectionTv.setText(breaker.getOutput().getSectionId());
                            }

                            if (breaker.getOutput().getPhase() != null) {
                                if (breaker.getOutput().getPhase().equals("7")) {
                                    binding.aChkBox.setChecked(true);
                                    binding.bChkBox.setChecked(true);
                                    binding.cChkBox.setChecked(true);
                                } else if (breaker.getOutput().getPhase().equals("1")) {
                                    binding.aChkBox.setChecked(true);
                                    binding.bChkBox.setChecked(false);
                                    binding.cChkBox.setChecked(false);
                                } else if (breaker.getOutput().getPhase().equals("2")) {
                                    binding.bChkBox.setChecked(true);
                                    binding.cChkBox.setChecked(false);
                                    binding.aChkBox.setChecked(false);
                                } else if (breaker.getOutput().getPhase().equals("3")) {
                                    binding.cChkBox.setChecked(true);
                                    binding.aChkBox.setChecked(false);
                                    binding.bChkBox.setChecked(false);
                                }
                            }

                            if (breaker.getOutput().getZoneId() != null) {
                                binding.zoneTv.setText(breaker.getOutput().getZoneId().toString());
                            } else {
                                binding.zoneTv.setText("UNDEFINED");
                            }

                            if (breaker.getOutput().getEquipmentId() != null && !breaker.getOutput().getEquipmentId().isEmpty() && !breaker.getOutput().getEquipmentId().equals("null")) {
                                binding.tyeTv.setText(breaker.getOutput().getEquipmentId(), false);
                                currentLineId = breaker.getOutput().getEquipmentId();
                            } else {
                                binding.tyeTv.setText("UNDEFINED", false);
                                currentLineId = "Undefined";
                            }

                            if (breaker.getOutput().getDeviceNumber() != null && !breaker.getOutput().getDeviceNumber().isEmpty() && !breaker.getOutput().getDeviceNumber().equals("null")) {
                                binding.numberTv.setText(breaker.getOutput().getDeviceNumber());
                            } else {
                                binding.numberTv.setText("UNDEFINED");
                            }

                            if (breaker.getOutput().getModel() != null && !breaker.getOutput().getModel().isEmpty()) {
                                binding.breakerType.setText(breaker.getOutput().getModel());
                            } else {
                                binding.breakerType.setText("UNDEFINED");
                            }

                            if (breaker.getOutput().getRatedCurrent() != null && !breaker.getOutput().getRatedCurrent().toString().isEmpty()) {
                                binding.ratedCurrent.setText(breaker.getOutput().getRatedCurrent().toString() + "  " + "A");
                            }

                            if (breaker.getOutput().getInterruptingRating() != null && !breaker.getOutput().getInterruptingRating().toString().isEmpty()) {
                                binding.breakerIntK.setText(breaker.getOutput().getInterruptingRating().toString() + "  " + "KA");
                            }

                            if (breaker.getOutput().getStatus() != null) {
                                String stVal = String.valueOf(breaker.getOutput().getStatus()).trim();
                                if ("0".equals(stVal)) {
                                    binding.statusTv.setText("Connected", false);
                                } else if ("1".equals(stVal)) {
                                    binding.statusTv.setText("Disconnected", false);
                                } else {
                                    binding.statusTv.setText("By Passed", false);
                                }
                            } else {
                                binding.statusTv.setText("UNDEFINED", false);
                            }

                            if (breaker.getOutput().getReversible() != null) {
                                if (breaker.getOutput().getReversible().equals("1")) {
                                    binding.reversibleChk.setChecked(true);
                                }
                            } else {
                                binding.reversibleChk.setChecked(false);
                            }

                            if (breaker.getOutput().getLocation() != null) {
                                if (breaker.getOutput().getLocation().equals("1")) {
                                    binding.locationBrTv.setText("At From Node");
                                } else if (breaker.getOutput().getLocation().equals("2")) {
                                    binding.locationBrTv.setText("At To Node");
                                } else if (breaker.getOutput().getLocation().equals("0")) {
                                    binding.locationBrTv.setText("At To Middle");
                                }
                            } else {
                                binding.locationBrTv.setText("UNDEFINED");
                            }

                            if (breaker.getOutput().getClosedPhase() != null) {
                                if (breaker.getOutput().getClosedPhase().equals("7")) {
                                    binding.stateTv.setText("Close");
                                } else if (breaker.getOutput().getClosedPhase().equals("0")) {
                                    binding.stateTv.setText("Open");
                                }
                            } else {
                                binding.stateTv.setText("UNDEFINED");
                            }

                            if (breaker.getOutput().getDisconnectedPhase() != null) {
                                if (breaker.getOutput().getDisconnectedPhase().equals("0") || breaker.getOutput().getDisconnectedPhase().equals("1")) {
                                    binding.connectedChk.setChecked(true);
                                }
                            } else {
                                binding.connectedChk.setChecked(false);
                            }

                            if (breaker.getOutput().getRemoteControlled() != null) {
                                if (breaker.getOutput().getRemoteControlled().equals("1")) {
                                    binding.remotelyControlled.setChecked(true);
                                } else {
                                    binding.remotelyControlled.setChecked(false);
                                }
                            }

                            if (breaker.getOutput().getAutomated() != null) {
                                if (breaker.getOutput().getAutomated().equals("1")) {
                                    binding.automated.setChecked(true);
                                } else {
                                    binding.automated.setChecked(false);
                                }
                            }

                            if (breaker.getOutput().getDemandType() != null && breaker.getOutput().getIsTotalDemand() != null) {

                                if (breaker.getOutput().getMeterIndex() != null && !breaker.getOutput().getMeterIndex().toString().isEmpty()) {
                                    binding.meterIndex.setText(breaker.getOutput().getMeterIndex().toString());
                                }

                                if (breaker.getOutput().getReferenceTime() != null && !breaker.getOutput().getReferenceTime().toString().isEmpty()) {
                                    binding.referenceTime.setText(breaker.getOutput().getReferenceTime().toString());
                                }

                                if (breaker.getOutput().getDemandType().equals("0") && breaker.getOutput().getIsTotalDemand().equals("0")) {
                                    binding.kwKvarTv.setText("KVA-PF");
                                    if (breaker.getOutput().getVal1A() != null) {
                                        binding.aKwTv.setText(breaker.getOutput().getVal1A().toString() + "KVA");
                                    } else {
                                        binding.aKwTv.setText("0.0");
                                    }
                                    if (breaker.getOutput().getVal2A() != null) {
                                        binding.aKvarTv.setText(breaker.getOutput().getVal2A().toString() + "PF%");
                                    } else {
                                        binding.aKvarTv.setText("0.0");
                                    }

                                    if (breaker.getOutput().getVal1B() != null) {
                                        binding.bKwTv.setText(breaker.getOutput().getVal1B().toString() + "KVA");
                                    } else {
                                        binding.bKwTv.setText("0.0");
                                    }
                                    if (breaker.getOutput().getVal2B() != null) {
                                        binding.bKvarTv.setText(breaker.getOutput().getVal2B().toString() + "PF%");
                                    } else {
                                        binding.bKvarTv.setText("0.0");
                                    }

                                    if (breaker.getOutput().getVal1C() != null) {
                                        binding.cKwTv.setText(breaker.getOutput().getVal1C().toString() + "KVA");
                                    } else {
                                        binding.cKwTv.setText("0.0");
                                    }
                                    if (breaker.getOutput().getVal2C() != null) {
                                        binding.cKvarTv.setText(breaker.getOutput().getVal2C().toString() + "PF%");
                                    } else {
                                        binding.cKvarTv.setText("0.0");
                                    }

                                } else if (breaker.getOutput().getDemandType().equals("2") && breaker.getOutput().getIsTotalDemand().equals("0")) {
                                    binding.kwKvarTv.setText("KW-PF");
                                    if (breaker.getOutput().getVal1A() != null) {
                                        binding.aKwTv.setText(breaker.getOutput().getVal1A().toString() + "  " + "KW");
                                    } else {
                                        binding.aKwTv.setText("0.0");
                                    }
                                    if (breaker.getOutput().getVal2A() != null) {
                                        binding.aKvarTv.setText(breaker.getOutput().getVal2A().toString() + "  " + "PF%");
                                    } else {
                                        binding.aKvarTv.setText("0.0");
                                    }

                                    if (breaker.getOutput().getVal1B() != null) {
                                        binding.bKwTv.setText(breaker.getOutput().getVal1B() + "  " + "KW");
                                    } else {
                                        binding.bKwTv.setText("0.0");
                                    }
                                    if (breaker.getOutput().getVal2B() != null) {
                                        binding.bKvarTv.setText(breaker.getOutput().getVal2B().toString() + "  " + "PF%");
                                    } else {
                                        binding.bKvarTv.setText("0.0");
                                    }

                                    if (breaker.getOutput().getVal1C() != null) {
                                        binding.cKwTv.setText(breaker.getOutput().getVal1C() + "  " + "KW");
                                    } else {
                                        binding.cKwTv.setText("0.0");
                                    }
                                    if (breaker.getOutput().getVal2C() != null) {
                                        binding.cKvarTv.setText(breaker.getOutput().getVal2C().toString() + "  " + "PF%");
                                    } else {
                                        binding.cKvarTv.setText("0.0");
                                    }

                                } else if (breaker.getOutput().getDemandType().equals("3") && breaker.getOutput().getIsTotalDemand().equals("0")) {
                                    binding.kwKvarTv.setText("KW-Kvar");
                                    if (breaker.getOutput().getVal1A() != null) {
                                        binding.aKwTv.setText(breaker.getOutput().getVal1A().toString() + "  " + "KW");
                                    } else {
                                        binding.aKwTv.setText("0.0");
                                    }

                                    if (breaker.getOutput().getVal2A() != null) {
                                        binding.aKvarTv.setText(breaker.getOutput().getVal2A().toString() + "  " + "Kvar");
                                    } else {
                                        binding.aKvarTv.setText("0.0");
                                    }

                                    if (breaker.getOutput().getVal1B() != null) {
                                        binding.bKwTv.setText(breaker.getOutput().getVal1B() + "  " + "KW");
                                    } else {
                                        binding.bKwTv.setText("0.0");
                                    }
                                    if (breaker.getOutput().getVal2B() != null) {
                                        binding.bKvarTv.setText(breaker.getOutput().getVal2B().toString() + "  " + "Kvar");
                                    } else {
                                        binding.bKvarTv.setText("0.0");
                                    }

                                    if (breaker.getOutput().getVal1C() != null) {
                                        binding.cKwTv.setText(breaker.getOutput().getVal1C() + "  " + "KW");
                                    } else {
                                        binding.cKwTv.setText("0.0");
                                    }
                                    if (breaker.getOutput().getVal2C() != null) {
                                        binding.cKvarTv.setText(breaker.getOutput().getVal2C().toString() + "  " + "Kvar");
                                    } else {
                                        binding.cKvarTv.setText("0.0");
                                    }
                                }
                            } else {
                                binding.meterLayout.setVisibility(View.GONE);
                                binding.kwKvarTv.setText("KW-Kvar");
                                if (breaker.getOutput().getVal1A() != null) {
                                    binding.aKwTv.setText(breaker.getOutput().getVal1A().toString() + "  " + "KW");
                                } else {
                                    binding.aKwTv.setText("0.0");
                                }
                                if (breaker.getOutput().getVal2A() != null) {
                                    binding.aKvarTv.setText(breaker.getOutput().getVal2A() + "  " + "Kvar");
                                } else {
                                    binding.aKvarTv.setText("0.0");
                                }

                                if (breaker.getOutput().getVal1B() != null) {
                                    binding.bKwTv.setText(breaker.getOutput().getVal1B().toString() + "  " + "KW");
                                } else {
                                    binding.bKwTv.setText("0.0");
                                }
                                if (breaker.getOutput().getVal2B() != null) {
                                    binding.bKvarTv.setText(breaker.getOutput().getVal2B() + "  " + "Kvar");
                                } else {
                                    binding.bKvarTv.setText("0.0");
                                }

                                if (breaker.getOutput().getVal1C() != null) {
                                    binding.cKwTv.setText(breaker.getOutput().getVal1C() + "  " + "KW");
                                } else {
                                    binding.cKwTv.setText("0.0");
                                }

                                if (breaker.getOutput().getVal2C() != null) {
                                    binding.cKvarTv.setText(breaker.getOutput().getVal2C().toString() + "  " + "Kvar");
                                } else {
                                    binding.cKvarTv.setText("0.0");
                                }
                            }

                            if (breaker.getOutput().getFromNodeId() != null && !breaker.getOutput().getFromNodeId().isEmpty() && !breaker.getOutput().getFromNodeId().equals("null")) {
                                binding.idFromNodesTv.setText(breaker.getOutput().getFromNodeId());
                            } else {
                                binding.idFromNodesTv.setText("");
                            }

                            if (breaker.getOutput().getToNodeId() != null && !breaker.getOutput().getToNodeId().isEmpty() && !breaker.getOutput().getToNodeId().equals("null")) {
                                binding.idToNodeTv.setText(breaker.getOutput().getToNodeId());
                            } else {
                                binding.idToNodeTv.setText("");
                            }

                            if (breaker.getOutput().getToNodeId() != null || breaker.getOutput().getFromNodeId() != null) {
                                binding.corTypeChk.setChecked(true);
                            } else {
                                binding.corTypeChk.setChecked(false);
                            }

                            if (voltage != null) {
                                binding.voltageTv.setText(voltage);
                            }
                        }
                    } catch (Exception e) {
                        Log.d("exception", e.toString());
                    }
                } else {
                    @SuppressLint("InflateParams") View layout = LayoutInflater.from(mainContext).inflate(R.layout.toast_layout, null);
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
            public void onFailure(@NonNull Call<Breaker> call, @NonNull Throwable t) {
                if (binding == null) return;
                binding.breakerInfoLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                @SuppressLint("InflateParams") View layout = LayoutInflater.from(mainContext).inflate(R.layout.toast_layout, null);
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
                if (binding == null) return;
                binding.cableInfoLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                if (response.code() == 200) {
                    try {
                        Cable cable = response.body();
                        assert cable != null;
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
                                binding.clengthTv.setText(cable.getOutput().getLength().toString() + " " + "M");
                            }

                            if (!cable.getOutput().getCableId().isEmpty() && cable.getOutput().getCableId() != null) {
                                binding.ccableIdTv.setText(cable.getOutput().getCableId());
                            }

                            if (cable.getOutput().getNumberOfCableInParallel() != null) {
                                binding.cnbCablePhaseTv.setText(cable.getOutput().getNumberOfCableInParallel().toString() );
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
                    } catch (Exception e) {
                        Log.d("exception", e.toString());
                    }
                } else {
                    @SuppressLint("InflateParams") View layout = LayoutInflater.from(mainContext).inflate(R.layout.toast_layout, null);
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
                if (binding == null) return;
                binding.cableInfoLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                @SuppressLint("InflateParams") View layout = LayoutInflater.from(mainContext).inflate(R.layout.toast_layout, null);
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
        }else {
            call = apiInterface.getOverheadData(requestObject);
        }
        call.enqueue(new Callback<Overhead>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onResponse(@NonNull Call<Overhead> call, @NonNull Response<Overhead> response) {
                if (binding == null) return;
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
                                if (overhead.getOutput().getStatus().equals("0")) {
                                    binding.overheadStatusTv.setText("Connected");
                                } else if (overhead.getOutput().getStatus().equals("1")) {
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
                                binding.xToNodeTv.setText(overhead.getOutput().getToNodeId());
                            }

                            binding.corTypeChk.setChecked(!overhead.getOutput().getFromNodeId().equals("null") || !overhead.getOutput().getToNodeId().equals("null"));

                            if (voltage != null) {
                                binding.overheadVoltage.setText(voltage);
                            }

                        }
                    } catch (Exception e) {
                        Log.d("exception", e.toString());
                    }
                } else {
                    @SuppressLint("InflateParams") View layout = LayoutInflater.from(mainContext).inflate(R.layout.toast_layout, null);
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
                if (binding == null) return;
                binding.overheadInfoLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                @SuppressLint("InflateParams") View layout = LayoutInflater.from(mainContext).inflate(R.layout.toast_layout, null);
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
        }else {
            call = apiInterface.getUnbalancedData(requestObject);
        }
        call.enqueue(new Callback<Unbalanced>() {
            @Override
            public void onResponse(Call<Unbalanced> call, Response<Unbalanced> response) {
                if (binding == null) return;
                binding.unbalanceInfoLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                if (response.code() == 200) {
                    try {
                        Unbalanced unbalanced = response.body();
                        assert unbalanced != null;
                        if (unbalanced.getOutput() != null) {
                            if (!unbalanced.getOutput().getSectionId().isEmpty() && unbalanced.getOutput().getSectionId() != null) {
                                binding.sectionTv.setText(unbalanced.getOutput().getSectionId());
                            }
                            if (!unbalanced.getOutput().getPhase().toString().isEmpty() && !unbalanced.getOutput().getPhase().toString().equals("null") && unbalanced.getOutput().getPhase() != null) {
                                if (unbalanced.getOutput().getPhase() == 1) {
                                    binding.aChkBox.setChecked(true);
                                    binding.bChkBox.setChecked(false);
                                    binding.cChkBox.setChecked(false);
                                } else if (unbalanced.getOutput().getPhase() == 2) {
                                    binding.aChkBox.setChecked(false);
                                    binding.bChkBox.setChecked(true);
                                    binding.cChkBox.setChecked(false);
                                } else if (unbalanced.getOutput().getPhase() == 3) {
                                    binding.aChkBox.setChecked(false);
                                    binding.bChkBox.setChecked(false);
                                    binding.cChkBox.setChecked(true);
                                } else if (unbalanced.getOutput().getPhase() == 4) {
                                    binding.aChkBox.setChecked(true);
                                    binding.bChkBox.setChecked(true);
                                    binding.cChkBox.setChecked(false);
                                } else if (unbalanced.getOutput().getPhase() == 5) {
                                    binding.aChkBox.setChecked(true);
                                    binding.bChkBox.setChecked(false);
                                    binding.cChkBox.setChecked(true);
                                } else if (unbalanced.getOutput().getPhase() == 6) {
                                    binding.aChkBox.setChecked(false);
                                    binding.bChkBox.setChecked(true);
                                    binding.cChkBox.setChecked(true);
                                } else {
                                    binding.aChkBox.setChecked(true);
                                    binding.bChkBox.setChecked(true);
                                    binding.cChkBox.setChecked(true);
                                }
                            }

                            if (unbalanced.getOutput().getZoneId() != null && !unbalanced.getOutput().getZoneId().toString().isEmpty()) {
                                binding.zoneTv.setText(unbalanced.getOutput().getZoneId().toString());
                            }
                            if (!unbalanced.getOutput().getDeviceType().toString().isEmpty() && !unbalanced.getOutput().getDeviceType().toString().equals("null") && unbalanced.getOutput().getDeviceType() != null) {
                                if (unbalanced.getOutput().getDeviceType().toString().equals("1")) {
                                    binding.untyeTv.setText("Cable");
                                } else if (unbalanced.getOutput().getDeviceType().toString().equals("2")) {
                                    binding.untyeTv.setText("OverHead");
                                } else if (unbalanced.getOutput().getDeviceType().toString().equals("23")) {
                                    binding.untyeTv.setText("Unbalance");
                                }
                            }

                            if (!unbalanced.getOutput().getDeviceNumber().isEmpty() && !unbalanced.getOutput().getDeviceNumber().equals("null") && unbalanced.getOutput().getDeviceNumber() != null) {
                                binding.unnumberTv.setText(unbalanced.getOutput().getDeviceNumber());
                            }


                            if (!unbalanced.getOutput().getLength().toString().isEmpty() && !unbalanced.getOutput().getLength().toString().equals("null") && unbalanced.getOutput().getLength() != null) {
                                binding.unlengthTv.setText(unbalanced.getOutput().getLength().toString() + " " + "m");
                            }
                            if (!unbalanced.getOutput().getLineId().isEmpty() && !unbalanced.getOutput().getLineId().equals("null") && unbalanced.getOutput().getLineId() != null) {
                                binding.unbalanceLineIdTv.setText(unbalanced.getOutput().getLineId());
                            }

                            if (unbalanced.getOutput().getLineId() != null && !unbalanced.getOutput().getLineId().isEmpty() && !unbalanced.getOutput().getLineId().equals("null")) {
                                currentLineId = unbalanced.getOutput().getLineId();
                                unBalanceIdList = new String[]{currentLineId};
                            } else {
                                currentLineId = "Undefined";
                                unBalanceIdList = new String[]{"Undefined"};
                            }


                            if (!unbalanced.getOutput().getFromNodeId().isEmpty() && !unbalanced.getOutput().getFromNodeId().equals("null") && unbalanced.getOutput().getFromNodeId() != null) {
                                binding.idFromNodesTv.setText(unbalanced.getOutput().getFromNodeId());
                            }

                            if (!unbalanced.getOutput().getFromNodeX().toString().isEmpty() && !unbalanced.getOutput().getFromNodeX().toString().equals("null") && unbalanced.getOutput().getFromNodeX() != null) {
                                binding.xFromNodesTv.setText(unbalanced.getOutput().getFromNodeX().toString());
                            }

                            if (!unbalanced.getOutput().getFromNodeY().toString().isEmpty() && !unbalanced.getOutput().getFromNodeY().toString().equals("null") && unbalanced.getOutput().getFromNodeY() != null) {
                                binding.yFromNodesTv.setText(unbalanced.getOutput().getFromNodeY().toString());
                            }
                            if (!unbalanced.getOutput().getToNodeId().isEmpty() && !unbalanced.getOutput().getToNodeId().equals("null") && unbalanced.getOutput().getToNodeId() != null) {
                                binding.idToNodeTv.setText(unbalanced.getOutput().getToNodeId());
                            }

                            if (!unbalanced.getOutput().getToNodeX().toString().isEmpty() && !unbalanced.getOutput().getToNodeX().toString().equals("null") && unbalanced.getOutput().getToNodeX() != null) {
                                binding.xToNodeTv.setText(unbalanced.getOutput().getToNodeX().toString());
                            }

                            if (!unbalanced.getOutput().getToNodeY().toString().isEmpty() && !unbalanced.getOutput().getToNodeY().toString().equals("null") && unbalanced.getOutput().getToNodeY() != null) {
                                binding.yToNodesTv.setText(unbalanced.getOutput().getToNodeY().toString());
                            }

                            if (!unbalanced.getOutput().getToNodeId().equals("null") || !unbalanced.getOutput().getFromNodeId().equals("null")) {
                                binding.corTypeChk.setChecked(true);
                            } else {
                                binding.corTypeChk.setChecked(false);
                            }

                        }
                    } catch (Exception e) {
                        e.printStackTrace();

                    }
                } else {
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
            public void onFailure(Call<Unbalanced> call, Throwable t) {
                if (binding == null) return;
                binding.unbalanceInfoLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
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

    private void getEquipment(String voltage) {
        JsonObject jsonObject = new JsonObject();
        if (prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
            jsonObject.addProperty("Type", "Equipment");
            jsonObject.addProperty("Subtype", "Breaker");
            jsonObject.addProperty("UserType", prefManager.getUserType());
            jsonObject.addProperty("application_id", prefManager.getApplicationID());
            jsonObject.addProperty("filename", prefManager.getFileName());
        } else if (prefManager.getEditMode().equalsIgnoreCase("SXST")) {
            jsonObject.addProperty("Type", "Equipment");
            jsonObject.addProperty("Subtype", "Breaker");
            jsonObject.addProperty("UserType", prefManager.getUserType());
            jsonObject.addProperty("UploadId", prefManager.getApplicationID());
        } else {
            jsonObject.addProperty("NetworkId", networkId);
            jsonObject.addProperty("Type", "Voltage");
            jsonObject.addProperty("Voltage", voltage);
            jsonObject.addProperty("Subtype", "Breaker");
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
                if (binding == null) return;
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
                            breakerIdList = equipmentId.toArray(new String[0]);
                            if (currentLineId != null && !currentLineId.equals("Undefined") && !java.util.Arrays.asList(breakerIdList).contains(currentLineId)) {
                                String[] tempList = new String[breakerIdList.length + 1];
                                System.arraycopy(breakerIdList, 0, tempList, 0, breakerIdList.length);
                                tempList[breakerIdList.length] = currentLineId;
                                breakerIdList = tempList;
                            }
                        } else {
                            breakerIdList = new String[0];
                        }
                        ArrayAdapter<String> idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, breakerIdList);
                        idAdapter.setDropDownViewResource(R.layout.custom_spinner);
                        binding.tyeTv.setAdapter(idAdapter);
                        if (breakerIdList.length > 0) {
                            binding.tyeTv.setText(currentLineId != null ? currentLineId : "Undefined", false);
                        } else {
                            binding.tyeTv.setText("", false);
                        }
                        idAdapter.notifyDataSetChanged();
                    } catch (Exception e) {
                        breakerIdList = new String[0];
                        ArrayAdapter<String> idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, breakerIdList);
                        idAdapter.setDropDownViewResource(R.layout.custom_spinner);
                        binding.tyeTv.setAdapter(idAdapter);
                        binding.tyeTv.setText("", false);
                        idAdapter.notifyDataSetChanged();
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
                    Ok.setOnClickListener(v -> getEquipment(voltage));
                    Toast toast = new Toast(mainContext);
                    toast.setGravity(Gravity.FILL_HORIZONTAL | Gravity.BOTTOM, 0, 0);
                    toast.setDuration(Toast.LENGTH_LONG);
                    toast.setView(layout);
                    toast.show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<EquipmentModel> call, @NonNull Throwable t) {
                if (binding == null) return;
                breakerIdList = new String[0];
                ArrayAdapter<String> idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, breakerIdList);
                idAdapter.setDropDownViewResource(R.layout.custom_spinner);
                binding.tyeTv.setAdapter(idAdapter);
                binding.tyeTv.setText("", false);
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
                Toast.makeText(mainContext, "Network ID is missing.", Toast.LENGTH_SHORT).show();
                return;
            }

            final String finalId = id;
            if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(mainContext)) {
                if ("NSC".equalsIgnoreCase(prefManager.getEditMode()) || prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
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
                        if ("NSC".equalsIgnoreCase(prefManager.getEditMode()) || prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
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
        binding.breakerInfoLayout.setVisibility(View.GONE);
        binding.shimmerView.setVisibility(View.VISIBLE);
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
                if (binding == null) return;
                if (response.code() == 200) {
                    if (prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")||prefManager.getEditMode().equalsIgnoreCase("SXST")) {
                        sendLocationUpdate(apiInterface);
                    } else {
                        progressBarLayout.setVisibility(View.GONE);
                        binding.updateProgressBar.setVisibility(View.GONE);
                        binding.shimmerView.stopShimmer();
                        binding.shimmerView.setVisibility(View.GONE);
                        binding.breakerInfoLayout.setVisibility(View.VISIBLE);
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
                            Snackbar.make(findViewById(android.R.id.content), response.message() != null ? response.message() : "Error occurred", Snackbar.LENGTH_SHORT).show();
                        }
                    }
                } else {
                    progressBarLayout.setVisibility(View.GONE);
                    binding.updateProgressBar.setVisibility(View.GONE);
                    binding.shimmerView.stopShimmer();
                    binding.shimmerView.setVisibility(View.GONE);
                    binding.breakerInfoLayout.setVisibility(View.VISIBLE);                    Snackbar.make(findViewById(android.R.id.content), response.message() + " - " + response.code(), Snackbar.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<UpdateDeviceModel> call, @NonNull Throwable t) {
                if (binding == null) return;
                progressBarLayout.setVisibility(View.GONE);
                binding.updateProgressBar.setVisibility(View.GONE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.breakerInfoLayout.setVisibility(View.VISIBLE);
                Snackbar.make(findViewById(android.R.id.content), t.getMessage() != null ? t.getMessage() : "Request failed", Snackbar.LENGTH_SHORT).show();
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

        String selectedLocation = binding.locationBrTv.getText().toString().trim();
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
        devObj.addProperty("DeviceType", "Breaker");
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
                if (binding == null) return;
                progressBarLayout.setVisibility(View.GONE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.breakerInfoLayout.setVisibility(View.VISIBLE);
                Snackbar snack = Snackbar.make(findViewById(android.R.id.content), "Location updated successfully", Snackbar.LENGTH_LONG);
                snack.show();
                dismiss();
            }
            @Override
            public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
                if (binding == null) return;
                progressBarLayout.setVisibility(View.GONE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.breakerInfoLayout.setVisibility(View.VISIBLE);
                Snackbar.make(findViewById(android.R.id.content), "Location update failed: " + (t.getMessage() != null ? t.getMessage() : "Request failed"), Snackbar.LENGTH_SHORT).show();
                dismiss();
            }
        });
    }

    @Override
    public void dismiss() {
        super.dismiss();
        binding = null;
    }
}

