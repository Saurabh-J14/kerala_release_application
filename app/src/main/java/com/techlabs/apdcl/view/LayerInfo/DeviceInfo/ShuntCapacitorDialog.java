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
import com.techlabs.apdcl.databinding.BreakerMoreinfoLayoutBinding;
import com.techlabs.apdcl.models.EquipmentModel;
import com.techlabs.apdcl.models.del.UpdateDeviceModel;
import com.techlabs.apdcl.models.Line.Cable;
import com.techlabs.apdcl.models.Line.Overhead;
import com.techlabs.apdcl.models.Line.Unbalanced;
import com.techlabs.apdcl.models.device.ShuntCapacitor;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;
import com.techlabs.apdcl.view.newConnection.TaskDialogHelper;

import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ShuntCapacitorDialog extends Dialog {

    private Context mainContext;
    private BreakerMoreinfoLayoutBinding binding;
    private String networkId;
    private String voltage;
    private String deviceNumber;
    private String deviceType;
    private JsonObject requestObject = new JsonObject();
    private PrefManager prefManager;
    private String[] unBalanceIdList;
    private String currentLineId;
    private String[] capacitorIdList = new String[0];
    private String[] statusList = {"Connected", "Disconnected"};
    private String[] locationList = {"At From Node", "At To Node", "At Middle Node"};
    private final boolean readOnly;

    public ShuntCapacitorDialog(@NonNull Context context, String networkId, String voltage, String deviceNumber, String deviceType, boolean readOnly) {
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
        View MainLayoutBackGround = Objects.requireNonNull(getWindow()).getDecorView().getRootView();
        MainLayoutBackGround.setBackground(getContext().getDrawable(R.drawable.pop_layout_background));
        prefManager = new PrefManager(mainContext);
        Args.clearNSCTaskSelections();
        if (!readOnly && prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
            binding.taskLayout.setVisibility(View.VISIBLE);
            binding.workTaskTv.setText(prefManager.getApplicationID());
            binding.addTaskBtn.setOnClickListener(v -> TaskDialogHelper.showTaskDialog(mainContext, prefManager, "Capacitor", deviceNumber));
        }

        binding.btnLayout.setBackground(getContext().getDrawable(R.drawable.background_layout));
        binding.breakerBtn.setText("Capacitor");
        binding.cableBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
        binding.cableBtn.setTextColor(getContext().getColor(R.color.white));
        binding.nodeBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
        binding.nodeBtn.setTextColor(getContext().getColor(R.color.white));
        binding.breakerInfoLayout.setVisibility(View.GONE);
        binding.shuntCapacitorInfoLayout.setVisibility(View.VISIBLE);
        if (!readOnly && (prefManager.getEditMode().equalsIgnoreCase("SXST") || prefManager.getEditMode().equalsIgnoreCase("NSC_SXST"))) {
            binding.editBreakerLayout.setVisibility(View.VISIBLE);
            binding.shuntTyeTv.setEnabled(true);
            binding.shuntStatusTv.setEnabled(true);
            binding.shuntLengthTv.setEnabled(true);
        } else {
            binding.editBreakerLayout.setVisibility(View.GONE);
            binding.shuntTyeTv.setEnabled(false);
            binding.shuntStatusTv.setEnabled(false);
            binding.shuntLengthTv.setEnabled(false);
        }
        binding.headerTitle.setText("Shunt Capacitor");
        binding.infoTitleTv.setText("Switch");

        binding.imgClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });

        binding.shuntTyeTv.setThreshold(0);
        binding.shuntTyeTv.setOnClickListener(v -> binding.shuntTyeTv.showDropDown());

        binding.shuntStatusTv.setThreshold(0);
        binding.shuntStatusTv.setOnClickListener(v -> binding.shuntStatusTv.showDropDown());

        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, statusList);
        statusAdapter.setDropDownViewResource(R.layout.custom_spinner);
        binding.shuntStatusTv.setAdapter(statusAdapter);

        binding.shuntLengthTv.setThreshold(0);
        binding.shuntLengthTv.setOnClickListener(v -> binding.shuntLengthTv.showDropDown());

        ArrayAdapter<String> locationAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, locationList);
        locationAdapter.setDropDownViewResource(R.layout.custom_spinner);
        binding.shuntLengthTv.setAdapter(locationAdapter);

        binding.okbtns.setOnClickListener(v -> checkDetails());
        binding.canclebtns.setOnClickListener(v -> dismiss());

        if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(getContext())) {
            getCapacitorInfo();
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
                        getCapacitorInfo();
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
            binding.shuntCapacitorInfoLayout.setVisibility(View.VISIBLE);
            if (!readOnly && (prefManager.getEditMode().equalsIgnoreCase("SXST") || prefManager.getEditMode().equalsIgnoreCase("NSC_SXST"))) {
                binding.editBreakerLayout.setVisibility(View.VISIBLE);
            } else {
                binding.editBreakerLayout.setVisibility(View.GONE);
            }
            binding.cableInfoLayout.setVisibility(View.GONE);
            binding.overheadInfoLayout.setVisibility(View.GONE);
            binding.unbalanceInfoLayout.setVisibility(View.GONE);
            binding.nodeInfoLayout.setVisibility(View.GONE);
        });

        binding.cableBtn.setOnClickListener(view -> {
            binding.cableBtn.setBackground(getContext().getDrawable(R.drawable.pop_btn_background));
            binding.cableBtn.setTextColor(getContext().getColor(R.color.black));
            binding.nodeBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
            binding.nodeBtn.setTextColor(getContext().getColor(R.color.white));
            binding.breakerBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
            binding.breakerBtn.setTextColor(getContext().getColor(R.color.white));
            binding.shuntCapacitorInfoLayout.setVisibility(View.GONE);
            binding.editBreakerLayout.setVisibility(View.GONE);
            binding.nodeInfoLayout.setVisibility(View.GONE);
            if (binding.cableBtn.getText().toString().equals("Cable")) {
                binding.cableInfoLayout.setVisibility(View.VISIBLE);
                binding.overheadInfoLayout.setVisibility(View.GONE);
                binding.unbalanceInfoLayout.setVisibility(View.GONE);
                if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(mainContext)) {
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
                                getCableInfo();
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
                if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(mainContext)) {
                    if (!requestObject.toString().contains("{}")) {
                        getOverheadInfo();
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
                                getOverheadInfo();
                            }
                        }
                    });
                    dialog.setCanceledOnTouchOutside(false);
                    dialog.setCancelable(false);
                    dialog.show();
                }
            } else {
                binding.overheadInfoLayout.setVisibility(View.GONE);
                binding.cableInfoLayout.setVisibility(View.GONE);
                binding.shuntCapacitorInfoLayout.setVisibility(View.GONE);
                binding.unbalanceInfoLayout.setVisibility(View.VISIBLE);
                getUnBalanceInfo();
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
            binding.shuntCapacitorInfoLayout.setVisibility(View.GONE);
            binding.editBreakerLayout.setVisibility(View.GONE);
            binding.cableInfoLayout.setVisibility(View.GONE);
            binding.overheadInfoLayout.setVisibility(View.GONE);
            binding.unbalanceInfoLayout.setVisibility(View.GONE);
        });

    }

    private void getCapacitorInfo() {
        binding.shuntCapacitorInfoLayout.setVisibility(View.GONE);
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
        Call<ShuntCapacitor> call;
        if (prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")){
            call = apiInterface.getSXSTShuntCapacitorData(jsonObject);
        } else {
            call = apiInterface.getShuntCapacitorData(jsonObject);
        }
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
                            ShuntCapacitor.Output output = shuntCapacitor.getOutput();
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
                                // No line device - only Capacitor + Node
                                binding.cableBtn.setVisibility(View.GONE);
                                binding.btnLayout.setWeightSum(2);
                            }

                            if (output.getLineDeviceNumber() != null && output.getDeviceTypeLine() != null && prefManager.getUserType() != null) {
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
                                binding.sectionTv.setText(output.getSectionId());
                            }

                            // Phase: 1=A, 2=B, 3=C, 4=AB, 5=AC, 6=BC, 7=ABC
                            boolean phaseA = false;
                            boolean phaseB = false;
                            boolean phaseC = false;
                            if (output.getPhase() != null) {
                                int phase = output.getPhase();
                                phaseA = phase == 7 || phase == 1 || phase == 4 || phase == 5;
                                phaseB = phase == 7 || phase == 2 || phase == 4 || phase == 6;
                                phaseC = phase == 7 || phase == 3 || phase == 5 || phase == 6;
                            }
                            binding.aChkBox.setChecked(phaseA);
                            binding.bChkBox.setChecked(phaseB);
                            binding.cChkBox.setChecked(phaseC);
                            binding.fxAPhase.setChecked(phaseA);
                            binding.fxBPhase.setChecked(phaseB);
                            binding.fxCPhase.setChecked(phaseC);
                            binding.switchedAPhase.setChecked(phaseA);
                            binding.switchedBPhase.setChecked(phaseB);
                            binding.switchedCPhase.setChecked(phaseC);

                            if (output.getZoneId() != null) {
                                binding.zoneTv.setText(output.getZoneId());
                            }

                            if (output.getEquipmentId() != null && !output.getEquipmentId().isEmpty() && !output.getEquipmentId().equals("null")) {
                                currentLineId = output.getEquipmentId();
                                binding.shuntTyeTv.setText(output.getEquipmentId(), false);
                            }

                            if (output.getDeviceNumber() != null && !output.getDeviceNumber().isEmpty() && !output.getDeviceNumber().equals("null")) {
                                binding.shuntNumberTv.setText(output.getDeviceNumber());
                            }

                            if (output.getStatus() != null) {
                                if (output.getStatus() == 0) {
                                    binding.shuntStatusTv.setText("Connected", false);
                                } else if (output.getStatus() == 1) {
                                    binding.shuntStatusTv.setText("Disconnected", false);
                                } else {
                                    binding.shuntStatusTv.setText(String.valueOf(output.getStatus()), false);
                                }
                            } else if (output.getConnectionStatus() != null && !output.getConnectionStatus().isEmpty()) {
                                binding.shuntStatusTv.setText(output.getConnectionStatus(), false);
                            }

                            if (output.getLocation() != null) {
                                if (output.getLocation() == 1) {
                                    binding.shuntLengthTv.setText("At From Node", false);
                                } else if (output.getLocation() == 2) {
                                    binding.shuntLengthTv.setText("At To Node", false);
                                } else if (output.getLocation() == 0) {
                                    binding.shuntLengthTv.setText("At Middle Node", false);
                                } else {
                                    binding.shuntLengthTv.setText(" ", false);
                                }
                            }

                            if (output.getKvln() != null) {
                                binding.shuntRatedVoltageTv.setText(String.valueOf(output.getKvln()));
                            }

                            if (output.getInterruptingRating() != null) {
                                binding.shuntInterruptingRatingTv.setText(String.valueOf(output.getInterruptingRating()));
                            } else if (output.getInterruptingRatingY() != null) {
                                binding.shuntInterruptingRatingTv.setText(String.valueOf(output.getInterruptingRatingY()));
                            }

                            if (output.getPhaseType() != null && !output.getPhaseType().isEmpty()) {
                                binding.shuntPhaseType.setText(output.getPhaseType());
                            }

                            if (output.getByPhase() != null) {
                                binding.shuntByPhaseChk.setChecked(output.getByPhase().equals("1"));
                            }

                            if (output.getRatedKVAR() != null) {
                                binding.shuntRatedPowerTv.setText(String.valueOf(output.getRatedKVAR()));
                                binding.switchRatedPowerTv.setText(String.valueOf(output.getRatedKVAR()));
                            }

                            if (output.getKvara() != null) {
                                binding.shuntKvarA.setText(String.valueOf(output.getKvara()));
                            }

                            if (output.getKvarb() != null) {
                                binding.shuntKvarB.setText(String.valueOf(output.getKvarb()));
                            }

                            if (output.getKvarc() != null) {
                                binding.shuntKvarC.setText(String.valueOf(output.getKvarc()));
                            }

                            if (output.getLossesKW() != null) {
                                binding.shuntLossesTv.setText(String.valueOf(output.getLossesKW()));
                                binding.switchLossesTv.setText(String.valueOf(output.getLossesKW()));
                            }

                            if (output.getVoltageOverride() != null) {
                                binding.shuntVoltageOverrideChk.setChecked(output.getVoltageOverride().equals("1"));
                            }

                            if (output.getVoltageOverrideOn() != null) {
                                binding.shuntVoltageOverrideOn.setText(String.valueOf(output.getVoltageOverrideOn()));
                            }

                            if (output.getVoltageOverrideOff() != null) {
                                binding.shuntVoltageOverrideOff.setText(String.valueOf(output.getVoltageOverrideOff()));
                            }

                            if (output.getVoltageOverrideDeadband() != null) {
                                binding.shuntVoltageOverrideDeadband.setText(String.valueOf(output.getVoltageOverrideDeadband()));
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

                            if (output.getFromx() != null) {
                                binding.xFromNodesTv.setText(String.valueOf(output.getFromx()));
                            }
                            if (output.getFromy() != null) {
                                binding.yFromNodesTv.setText(String.valueOf(output.getFromy()));
                            }
                            if (output.getTox() != null) {
                                binding.xToNodeTv.setText(String.valueOf(output.getTox()));
                            }
                            if (output.getToy() != null) {
                                binding.yToNodesTv.setText(String.valueOf(output.getToy()));
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    if (!readOnly && (prefManager.getEditMode().equalsIgnoreCase("SXST") || prefManager.getEditMode().equalsIgnoreCase("NSC_SXST"))) {
                        getEquipment();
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
            public void onFailure(@NonNull Call<ShuntCapacitor> call, @NonNull Throwable t) {
                binding.shuntCapacitorInfoLayout.setVisibility(View.VISIBLE);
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
                                    if (cable.getOutput().getStatus() == "0") {
                                        binding.cstatusTv.setText("Connected");
                                    } else if (cable.getOutput().getStatus() == "1") {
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
                                    binding.cnbCablePhaseTv.setText(cable.getOutput().getNumberOfCableInParallel().toString());
                                }

                                if (cable.getOutput().getOperatingTemperature() != null) {
                                    binding.condTempTv.setText(cable.getOutput().getOperatingTemperature().toString() + " " + "°F");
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
                                    binding.conductorSizeTv.setText(cable.getOutput().getCableSize().toString() + " " + "mm²");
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

                                if (!cable.getOutput().getToNodeId().equals("null") || !cable.getOutput().getFromNodeId().equals("null")) {
                                    binding.corTypeChk.setChecked(true);
                                } else {
                                    binding.corTypeChk.setChecked(false);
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
            public void onFailure(@NonNull Call<Cable> call, @NonNull Throwable t) {
                binding.cableInfoLayout.setVisibility(View.VISIBLE);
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
                                if (overhead.getOutput().getStatus() == "0") {
                                    binding.overheadStatusTv.setText("Connected");
                                } else if (overhead.getOutput().getStatus() == "1") {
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

                            if (overhead.getOutput().getPositiveSequenceResistance() != null) {
                                binding.positiveSequenceFirstTv.setText(overhead.getOutput().getPositiveSequenceResistance().toString() + " " + "R + jXΩ/km");
                            } else {
                                binding.positiveSequenceFirstTv.setText("");
                            }

                            if (overhead.getOutput().getPositiveSequenceReactance() != null) {
                                binding.positiveSequenceSecondTv.setText(overhead.getOutput().getPositiveSequenceReactance().toString() + " " + "G + jBµS/km");
                            }

                            if (overhead.getOutput().getZeroSequenceResistance() != null) {
                                binding.zeroSequenceFirstTv.setText(overhead.getOutput().getZeroSequenceResistance().toString() + " " + "R + jXΩ/km");
                            }

                            if (overhead.getOutput().getZeroSequenceReactance() != null) {
                                binding.zeroSequenceSecondTv.setText(overhead.getOutput().getZeroSequenceReactance().toString() + " " + "G + jBµS/km");
                            }

                            if (!overhead.getOutput().getFromNodeId().isEmpty() && !overhead.getOutput().getFromNodeId().equals("null") && overhead.getOutput().getFromNodeId() != null) {
                                binding.idFromNodesTv.setText(overhead.getOutput().getFromNodeId());
                            }

                            if (!overhead.getOutput().getToNodeId().isEmpty() && !overhead.getOutput().getToNodeId().equals("null") && overhead.getOutput().getToNodeId() != null) {
                                binding.idToNodeTv.setText(overhead.getOutput().getToNodeId());
                            }

                            if (overhead.getOutput().getFromNodeId() != null || !overhead.getOutput().getFromNodeId().equals("null")) {
                                binding.corTypeChk.setChecked(true);
                            } else {
                                binding.corTypeChk.setChecked(false);
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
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
            public void onFailure(@NonNull Call<Overhead> call, @NonNull Throwable t) {
                binding.overheadInfoLayout.setVisibility(View.VISIBLE);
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

                            /*ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, statusList);
                            statusAdapter.setDropDownViewResource(R.layout.custom_spinner);
                            binding.unstatusTv.setAdapter(statusAdapter);
                            if (unbalanced.getOutput().getStatus() != null) {
                                String status = unbalanced.getOutput().getStatus() == 0 ? "Connected" : "Disconnected";
                                binding.unstatusTv.setText(status, false);
                            } else {
                                binding.unstatusTv.setText("Connected", false);
                            }*/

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


    private void getEquipment() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("NetworkId", networkId);
        jsonObject.addProperty("Type", "Voltage");
        jsonObject.addProperty("Subtype", "Shuntcapacitor");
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
                            capacitorIdList = currentLineId != null ? new String[]{currentLineId} : new String[0];
                            ArrayAdapter<String> idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, capacitorIdList);
                            idAdapter.setDropDownViewResource(R.layout.custom_spinner);
                            binding.shuntTyeTv.setAdapter(idAdapter);
                            return;
                        }
                        java.util.List<String> equipmentId = null;
                        if (equipmentModel.getEquipmentId() != null && !equipmentModel.getEquipmentId().isEmpty()) {
                            equipmentId = equipmentModel.getEquipmentId();
                        } else if (equipmentModel.getAllEquipmentId() != null && equipmentModel.getAllEquipmentId().getEquipmentId() != null && !equipmentModel.getAllEquipmentId().getEquipmentId().isEmpty()) {
                            equipmentId = equipmentModel.getAllEquipmentId().getEquipmentId();
                        }

                        if (equipmentId != null && !equipmentId.isEmpty()) {
                            capacitorIdList = equipmentId.toArray(new String[0]);
                            if (currentLineId != null && !currentLineId.equals("Undefined") && !java.util.Arrays.asList(capacitorIdList).contains(currentLineId)) {
                                String[] tempList = new String[capacitorIdList.length + 1];
                                System.arraycopy(capacitorIdList, 0, tempList, 0, capacitorIdList.length);
                                tempList[capacitorIdList.length] = currentLineId;
                                capacitorIdList = tempList;
                            }
                        } else {
                            capacitorIdList = currentLineId != null ? new String[]{currentLineId} : new String[0];
                        }
                        ArrayAdapter<String> idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, capacitorIdList);
                        idAdapter.setDropDownViewResource(R.layout.custom_spinner);
                        binding.shuntTyeTv.setAdapter(idAdapter);
                        if (capacitorIdList.length > 0) {
                            binding.shuntTyeTv.setText(currentLineId != null ? currentLineId : "Undefined", false);
                        } else {
                            binding.shuntTyeTv.setText("", false);
                        }
                        idAdapter.notifyDataSetChanged();
                    } catch (Exception e) {
                        capacitorIdList = currentLineId != null ? new String[]{currentLineId} : new String[0];
                        ArrayAdapter<String> idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, capacitorIdList);
                        idAdapter.setDropDownViewResource(R.layout.custom_spinner);
                        binding.shuntTyeTv.setAdapter(idAdapter);
                        idAdapter.notifyDataSetChanged();
                    }
                } else {
                    capacitorIdList = currentLineId != null ? new String[]{currentLineId} : new String[0];
                    ArrayAdapter<String> idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, capacitorIdList);
                    idAdapter.setDropDownViewResource(R.layout.custom_spinner);
                    binding.shuntTyeTv.setAdapter(idAdapter);
                }
            }

            @Override
            public void onFailure(@NonNull Call<EquipmentModel> call, @NonNull Throwable t) {
                capacitorIdList = currentLineId != null ? new String[]{currentLineId} : new String[0];
                ArrayAdapter<String> idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, capacitorIdList);
                idAdapter.setDropDownViewResource(R.layout.custom_spinner);
                binding.shuntTyeTv.setAdapter(idAdapter);
                idAdapter.notifyDataSetChanged();
            }
        });
    }

    private void checkDetails() {
        boolean isCancel = false;
        View focusView = null;

        if (binding.shuntNumberTv.getText().toString().trim().isEmpty()) {
            binding.shuntNumberTv.setError("Device Number cannot be empty!");
            focusView = binding.shuntNumberTv;
            isCancel = true;
        }

        if (binding.sectionTv.getText().toString().trim().isEmpty()) {
            binding.sectionTv.setError("Section ID cannot be empty!");
            focusView = binding.sectionTv;
            isCancel = true;
        }

        String status = "";
        if (binding.shuntStatusTv.getText().toString().trim().isEmpty()) {
            binding.shuntStatusTv.setError("Please select a status!");
            focusView = binding.shuntStatusTv;
            isCancel = true;
        } else {
            status = binding.shuntStatusTv.getText().toString().trim();
            ArrayAdapter<?> statusAdapter = (ArrayAdapter<?>) binding.shuntStatusTv.getAdapter();
            boolean isValidStatus = false;
            for (int i = 0; i < statusAdapter.getCount(); i++) {
                if (status.equals(statusAdapter.getItem(i).toString())) {
                    isValidStatus = true;
                    break;
                }
            }
            if (!isValidStatus) {
                binding.shuntStatusTv.setError("Invalid status selected!");
                focusView = binding.shuntStatusTv;
                isCancel = true;
            }
        }

        String id = "";
        if (binding.shuntTyeTv.getText().toString().trim().isEmpty()) {
            binding.shuntTyeTv.setError("Please select an ID!");
            focusView = binding.shuntTyeTv;
            isCancel = true;
        } else {
            id = binding.shuntTyeTv.getText().toString().trim();
            ArrayAdapter<?> idAdapter = (ArrayAdapter<?>) binding.shuntTyeTv.getAdapter();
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
                binding.shuntTyeTv.setError("Invalid ID selected!");
                focusView = binding.shuntTyeTv;
                isCancel = true;
            }
        }

        if (isCancel) {
            focusView.requestFocus();
        } else {
            String deviceNumber = binding.shuntNumberTv.getText().toString().trim();
            String statusCode = status.equals("Connected") ? "0" : "1";
            String deviceType = this.deviceType;

            if (networkId == null) {
                Toast.makeText(mainContext, "Network ID is missing.", Toast.LENGTH_SHORT).show();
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
        binding.shuntCapacitorInfoLayout.setVisibility(View.GONE);
        binding.editBreakerLayout.setVisibility(View.GONE);
        binding.shimmerView.setVisibility(View.VISIBLE);
        binding.shimmerView.startShimmer();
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
                    binding.shimmerView.setVisibility(View.GONE);
                    binding.shuntCapacitorInfoLayout.setVisibility(View.VISIBLE);
                    binding.editBreakerLayout.setVisibility(View.VISIBLE);
                    Snackbar.make(findViewById(android.R.id.content), response.message() + " - " + response.code(), Snackbar.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<UpdateDeviceModel> call, @NonNull Throwable t) {
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.shuntCapacitorInfoLayout.setVisibility(View.VISIBLE);
                binding.editBreakerLayout.setVisibility(View.VISIBLE);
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
        sectionObj.addProperty("SectionId", binding.sectionTv.getText().toString().trim());
        sectionObj.addProperty("NetworkId", networkId);

        String selectedLocation = binding.shuntLengthTv.getText().toString().trim();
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
                binding.shuntCapacitorInfoLayout.setVisibility(View.VISIBLE);
                Snackbar snack = Snackbar.make(findViewById(android.R.id.content), "Location updated successfully", Snackbar.LENGTH_LONG);
                snack.show();
                dismiss();
            }

            @Override
            public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.shuntCapacitorInfoLayout.setVisibility(View.VISIBLE);
                Snackbar.make(findViewById(android.R.id.content), "Location update failed: " + (t.getMessage() != null ? t.getMessage() : "Request failed"), Snackbar.LENGTH_SHORT).show();
                dismiss();
            }
        });
    }
}
