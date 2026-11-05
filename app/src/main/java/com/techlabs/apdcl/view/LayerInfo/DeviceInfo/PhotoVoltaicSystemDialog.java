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
import com.techlabs.apdcl.databinding.PhotovoltaicsystemdialogBinding;
import com.techlabs.apdcl.models.EquipmentModel;
import com.techlabs.apdcl.models.del.UpdateDeviceModel;
import com.techlabs.apdcl.models.Line.Cable;
import com.techlabs.apdcl.models.Line.Overhead;
import com.techlabs.apdcl.models.Line.Unbalanced;
import com.techlabs.apdcl.models.device.PhotoVoltaic;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;
import com.techlabs.apdcl.view.newConnection.TaskDialogHelper;

import java.util.ArrayList;
import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PhotoVoltaicSystemDialog extends Dialog {

    private final Context mainContext;
    private String networkId;
    private String deviceNumber;
    private String deviceType;
    private final JsonObject requestObject = new JsonObject();
    private PhotovoltaicsystemdialogBinding binding;
    private PrefManager prefManager;
    private String currentLineId;
    private String[] photoVoltaicIdList = new String[0];
    private String[] statusList = {"Connected", "Disconnected"};
    private String[] locationList = {"At From Node", "At To Node", "At Middle Node"};
    private final boolean readOnly;

    public PhotoVoltaicSystemDialog(@NonNull Context context, String networkId, String deviceNumber, String deviceType, boolean readOnly) {
        super(context);
        this.mainContext = context;
        this.networkId = networkId;
        this.deviceNumber = deviceNumber;
        this.deviceType = deviceType;
        this.readOnly = readOnly;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = PhotovoltaicsystemdialogBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        View root = Objects.requireNonNull(getWindow()).getDecorView().getRootView();
        root.setBackground(getContext().getDrawable(R.drawable.pop_layout_background));
        prefManager = new PrefManager(mainContext);
        Args.clearNSCTaskSelections();
        if (!readOnly && prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
            binding.taskLayout.setVisibility(View.VISIBLE);
            binding.workTaskTv.setText(prefManager.getApplicationID());
            binding.addTaskBtn.setOnClickListener(v -> TaskDialogHelper.showTaskDialog(mainContext, prefManager, "Photovoltaic", deviceNumber));
        }

        binding.btnLayout.setBackground(getContext().getDrawable(R.drawable.background_layout));
        binding.reactorBtn.setText("Photovoltaic");
        binding.reactorBtn.setBackground(getContext().getDrawable(R.drawable.pop_btn_background));
        binding.reactorBtn.setTextColor(getContext().getColor(R.color.black));
        binding.cableBtn.setVisibility(View.GONE);
        binding.cableBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
        binding.cableBtn.setTextColor(getContext().getColor(R.color.white));
        binding.nodeBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
        binding.nodeBtn.setTextColor(getContext().getColor(R.color.white));
        binding.headerTitle.setText("Photovoltaic");
        binding.photoVoltaicInfoLayout.setVisibility(View.VISIBLE);
        binding.cableInfoLayout.setVisibility(View.GONE);
        binding.overheadInfoLayout.setVisibility(View.GONE);
        binding.unbalanceInfoLayout.setVisibility(View.GONE);
        binding.nodeInfoLayout.setVisibility(View.GONE);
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
            binding.photoVoltaicInfoLayout.setVisibility(View.VISIBLE);
            if (!readOnly && (prefManager.getEditMode().equalsIgnoreCase("SXST") || prefManager.getEditMode().equalsIgnoreCase("NSC_SXST"))) {
                binding.editReactorLayout.setVisibility(View.VISIBLE);
            } else {
                binding.editReactorLayout.setVisibility(View.GONE);
            }
            binding.cableInfoLayout.setVisibility(View.GONE);
            binding.overheadInfoLayout.setVisibility(View.GONE);
            binding.unbalanceInfoLayout.setVisibility(View.GONE);
            binding.nodeInfoLayout.setVisibility(View.GONE);
            binding.headerTitle.setText("Photovoltaic");
        });

        binding.nodeBtn.setOnClickListener(v -> {
            binding.nodeBtn.setBackground(getContext().getDrawable(R.drawable.pop_btn_background));
            binding.nodeBtn.setTextColor(getContext().getColor(R.color.black));
            binding.cableBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
            binding.cableBtn.setTextColor(getContext().getColor(R.color.white));
            binding.reactorBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
            binding.reactorBtn.setTextColor(getContext().getColor(R.color.white));
            binding.nodeInfoLayout.setVisibility(View.VISIBLE);
            binding.photoVoltaicInfoLayout.setVisibility(View.GONE);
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
            binding.photoVoltaicInfoLayout.setVisibility(View.GONE);
            binding.editReactorLayout.setVisibility(View.GONE);
            binding.nodeInfoLayout.setVisibility(View.GONE);

            if (binding.cableBtn.getText().toString().equals("Cable")) {
                binding.cableInfoLayout.setVisibility(View.VISIBLE);
                binding.overheadInfoLayout.setVisibility(View.GONE);
                binding.unbalanceInfoLayout.setVisibility(View.GONE);
                binding.headerTitle.setText("Cable");

                if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(getContext())) {
                    if (!requestObject.toString().contains("{}")) {
                        getCableInfo();
                    }
                } else {
                    showNoInternetDialog();
                }

            } else if (binding.cableBtn.getText().toString().equals("Balance")) {
                binding.overheadInfoLayout.setVisibility(View.VISIBLE);
                binding.cableInfoLayout.setVisibility(View.GONE);
                binding.unbalanceInfoLayout.setVisibility(View.GONE);
                binding.headerTitle.setText("Overhead Line Balanced");

                if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(getContext())) {
                    if (!requestObject.toString().contains("{}")) {
                        getOverheadInfo();
                    }
                } else {
                    showNoInternetDialog();
                }

            } else if (binding.cableBtn.getText().toString().equals("UnBalance")) {
                binding.overheadInfoLayout.setVisibility(View.GONE);
                binding.cableInfoLayout.setVisibility(View.GONE);
                binding.unbalanceInfoLayout.setVisibility(View.VISIBLE);
                binding.headerTitle.setText("Overhead Line UnBalanced");

                if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(getContext())) {
                    if (!requestObject.toString().contains("{}")) {
                        getUnBalanceInfo();
                    }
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
            getPhotoVoltaicInfo();
        } else {
            showNoInternetDialog();
        }
    }

    private void getPhotoVoltaicInfo() {
        binding.photoVoltaicInfoLayout.setVisibility(View.GONE);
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
        Call<PhotoVoltaic> call;
        if (prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")){
            call = apiInterface.getSXSTPhotoVoltaicData(jsonObject);
        } else {
            call = apiInterface.getPhotoVoltaicData(jsonObject);
        }
        call.enqueue(new Callback<PhotoVoltaic>() {
            @Override
            public void onResponse(@NonNull Call<PhotoVoltaic> call, @NonNull Response<PhotoVoltaic> response) {
                binding.photoVoltaicInfoLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);

                if (response.code() == 200 && response.body() != null && response.body().getOutput() != null) {
                    PhotoVoltaic.Output output = response.body().getOutput();

                    if (output.getDevicetypeLine() != null) {
                        binding.cableBtn.setVisibility(View.VISIBLE);
                        binding.btnLayout.setWeightSum(3);

                        if (output.getDevicetypeLine() == 1) {
                            binding.cableBtn.setText("Cable");
                        } else if (output.getDevicetypeLine() == 2) {
                            binding.cableBtn.setText("Balance");
                        } else if (output.getDevicetypeLine() == 17) {
                            binding.cableBtn.setText("UnBalance");
                        } else {
                            binding.cableBtn.setVisibility(View.GONE);
                            binding.btnLayout.setWeightSum(2);
                        }
                    } else {
                        binding.cableBtn.setVisibility(View.GONE);
                        binding.btnLayout.setWeightSum(2);
                    }

                    if (output.getDevicenumberLine() != null && output.getDevicetypeLine() != null) {
                        requestObject.addProperty("DeviceNumber", output.getDevicenumberLine());
                        requestObject.addProperty("DeviceType", String.valueOf(output.getDevicetypeLine()));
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

                    if (output.getEquipmentId() != null && !output.getEquipmentId().isEmpty() && !output.getEquipmentId().equals("null")) {
                        currentLineId = output.getEquipmentId();
                        binding.shuntId.setText(output.getEquipmentId(), false);
                    } else if (output.getAcdcconverterid() != null && !output.getAcdcconverterid().isEmpty() && !output.getAcdcconverterid().equals("null")) {
                        currentLineId = output.getAcdcconverterid();
                        binding.shuntId.setText(output.getAcdcconverterid(), false);
                    } else if (output.getConvDevicetype() != null) {
                        binding.shuntId.setText(String.valueOf(output.getConvDevicetype()), false);
                    } else {
                        binding.shuntId.setText("", false);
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
                            binding.shuntStatus.setText(String.valueOf(output.getStatus()), false);
                        }
                    } else if (output.getConnectionStatus() != null && !output.getConnectionStatus().isEmpty()) {
                        binding.shuntStatus.setText(output.getConnectionStatus(), false);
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

                    if (output.getCapacity() != null) {
                        binding.pvCapacity.setText(String.valueOf(output.getCapacity()));
                    }

                    if (output.getActivePower() != null) {
                        binding.pvActivePower.setText(String.valueOf(output.getActivePower()));
                    }

                    if (output.getReactivePower() != null) {
                        binding.pvReactivePower.setText(String.valueOf(output.getReactivePower()));
                    }

                    if (output.getConnectionConfiguration() != null) {
                        binding.pvConnectionConfiguration.setText(output.getConnectionConfiguration());
                    }

                    binding.aChksBox.setChecked(true);
                    binding.bChksBox.setChecked(output.getUsedccapacitor() != null && output.getUsedccapacitor() == 1);
                    binding.cChksBox.setChecked(output.getConvDevicetype() != null);

                    ArrayList<String> spinnerItems = new ArrayList<>();
                    if (output.getAcdcconverterid() != null && !output.getAcdcconverterid().isEmpty() && !output.getAcdcconverterid().equals("null")) {
                        spinnerItems.add(output.getAcdcconverterid());
                    } else if (output.getInternalcouplingelement() != null && output.getInternalcouplingelement() == 1) {
                        spinnerItems.add("Internal Coupling Element");
                    } else if (output.getModelcontrol() != null) {
                        spinnerItems.add(String.valueOf(output.getModelcontrol()));
                    } else {
                        spinnerItems.add("Not Available");
                    }

                    if (output.getFromnodeid() != null && !output.getFromnodeid().isEmpty() && !output.getFromnodeid().equals("null")) {
                        binding.idFromNodesTv.setText(output.getFromnodeid());
                    }
                    if (output.getFromnodeX() != null) {
                        binding.xFromNodesTv.setText(String.valueOf(output.getFromnodeX()));
                    }
                    if (output.getFromnodeY() != null) {
                        binding.yFromNodesTv.setText(String.valueOf(output.getFromnodeY()));
                    }
                    if (output.getTonodeid() != null && !output.getTonodeid().isEmpty() && !output.getTonodeid().equals("null")) {
                        binding.idToNodeTv.setText(output.getTonodeid());
                    }
                    if (output.getTonodeX() != null) {
                        binding.xToNodeTv.setText(String.valueOf(output.getTonodeX()));
                    }
                    if (output.getTonodeY() != null) {
                        binding.yToNodesTv.setText(String.valueOf(output.getTonodeY()));
                    }

                    binding.corTypeChk.setChecked((output.getFromnodeid() != null && !output.getFromnodeid().equals("null"))
                            || (output.getTonodeid() != null && !output.getTonodeid().equals("null")));

                    if (!readOnly && (prefManager.getEditMode().equalsIgnoreCase("SXST") || prefManager.getEditMode().equalsIgnoreCase("NSC_SXST"))) {
                        getEquipment();
                    }
                } else {
                    ResponseDataUtils.showSnackbar(binding != null ? binding.getRoot() : null, mainContext, "Unable to load photovoltaic data");
                }
            }

            @Override
            public void onFailure(@NonNull Call<PhotoVoltaic> call, @NonNull Throwable t) {
                binding.photoVoltaicInfoLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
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
            @Override
            public void onResponse(@NonNull Call<Cable> call, @NonNull Response<Cable> response) {
                binding.cableInfoLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                if (response.code() == 200 && response.body() != null && response.body().getOutput() != null) {
                    Cable.Output output = response.body().getOutput();

                    if (output.getSectionId() != null && !output.getSectionId().isEmpty()) {
                        binding.sectionIdEdt.setText(output.getSectionId());
                    }

                    if (output.getDeviceType() != null) {
                        if (output.getDeviceType() == 1) {
                            binding.typeTv.setText("Cable");
                        } else if (output.getDeviceType() == 2) {
                            binding.typeTv.setText("OverHead");
                        } else if (output.getDeviceType() == 23) {
                            binding.typeTv.setText("Unbalance");
                        }
                    }

                    if (output.getDeviceNumber() != null) {
                        binding.cnumberTv.setText(output.getDeviceNumber());
                    }

                    if (output.getStatus() != null) {
                        if (output.getStatus() == "0") {
                            binding.cstatusTv.setText("Connected");
                        } else if (output.getStatus() == "1") {
                            binding.cstatusTv.setText("DisConnected");
                        } else {
                            binding.cstatusTv.setText("By Passed");
                        }
                    }

                    if (output.getLength() != null) {
                        binding.clengthTv.setText(output.getLength() + " M");
                    }

                    if (output.getCableId() != null) {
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

                    binding.corTypeChk.setChecked((output.getToNodeId() != null && !output.getToNodeId().equals("null"))
                            || (output.getFromNodeId() != null && !output.getFromNodeId().equals("null")));
                } else {
                    ResponseDataUtils.showSnackbar(binding != null ? binding.getRoot() : null, mainContext, "Unable to load cable data");
                }
            }

            @Override
            public void onFailure(@NonNull Call<Cable> call, @NonNull Throwable t) {
                binding.cableInfoLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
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
            @Override
            public void onResponse(@NonNull Call<Overhead> call, @NonNull Response<Overhead> response) {
                binding.overheadInfoLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                if (response.code() == 200 && response.body() != null && response.body().getOutput() != null) {
                    Overhead.Output output = response.body().getOutput();

                    if (output.getDeviceType() != null) {
                        if (output.getDeviceType() == 1) {
                            binding.overheadTyeTv.setText("Cable");
                        } else if (output.getDeviceType() == 2) {
                            binding.overheadTyeTv.setText("OverHead");
                        } else if (output.getDeviceType() == 23) {
                            binding.overheadTyeTv.setText("Unbalance");
                        }
                    }

                    if (output.getDeviceNumber() != null) {
                        binding.overheadNumberTv.setText(output.getDeviceNumber());
                    }

                    if (output.getStatus() != null) {
                        if (output.getStatus() == "0") {
                            binding.overheadStatusTv.setText("Connected");
                        } else if (output.getStatus() == "1") {
                            binding.overheadStatusTv.setText("DisConnected");
                        } else {
                            binding.overheadStatusTv.setText("By Passed");
                        }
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
                        binding.positiveSequenceFirstTv.setText(output.getPositiveSequenceResistance() + " R + jXΩ/km");
                    }

                    if (output.getPositiveSequenceReactance() != null) {
                        binding.positiveSequenceSecondTv.setText(output.getPositiveSequenceReactance() + " G + jBµS/km");
                    }

                    if (output.getZeroSequenceResistance() != null) {
                        binding.zeroSequenceFirstTv.setText(output.getZeroSequenceResistance() + " R + jXΩ/km");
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

                    binding.corTypeChk.setChecked((output.getFromNodeId() != null && !output.getFromNodeId().equals("null"))
                            || (output.getToNodeId() != null && !output.getToNodeId().equals("null")));
                } else {
                    ResponseDataUtils.showSnackbar(binding != null ? binding.getRoot() : null, mainContext, "Unable to load balance data");
                }
            }

            @Override
            public void onFailure(@NonNull Call<Overhead> call, @NonNull Throwable t) {
                binding.overheadInfoLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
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
                binding.unbalanceInfoLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                if (response.code() == 200 && response.body() != null && response.body().getOutput() != null) {
                    Unbalanced.Output output = response.body().getOutput();

                    if (output.getDeviceType() != null) {
                        if (String.valueOf(output.getDeviceType()).equals("1")) {
                            binding.untyeTv.setText("Cable");
                        } else if (String.valueOf(output.getDeviceType()).equals("2")) {
                            binding.untyeTv.setText("OverHead");
                        } else if (String.valueOf(output.getDeviceType()).equals("23")) {
                            binding.untyeTv.setText("Unbalance");
                        }
                    }

                    if (output.getDeviceNumber() != null) {
                        binding.unnumberTv.setText(output.getDeviceNumber());
                    }

                    if (output.getStatus() != null) {
                        if (output.getStatus() == "0") {
                            binding.unstatusTv.setText("Connected");
                        } else if (output.getStatus() == "1") {
                            binding.unstatusTv.setText("DisConnected");
                        } else {
                            binding.unstatusTv.setText("By Passed");
                        }
                    }

                    if (output.getLength() != null) {
                        binding.unlengthTv.setText(output.getLength() + " m");
                    }

                    if (output.getLineId() != null) {
                        binding.unbalanceLineIdTv.setText(output.getLineId());
                    }

                    if (output.getFromNodeId() != null) {
                        binding.idFromNodesTv.setText(output.getFromNodeId());
                    }
                    if (output.getFromNodeX() != null) {
                        binding.xFromNodesTv.setText(String.valueOf(output.getFromNodeX()));
                    }
                    if (output.getFromNodeY() != null) {
                        binding.yFromNodesTv.setText(String.valueOf(output.getFromNodeY()));
                    }
                    if (output.getToNodeId() != null) {
                        binding.idToNodeTv.setText(output.getToNodeId());
                    }
                    if (output.getToNodeX() != null) {
                        binding.xToNodeTv.setText(String.valueOf(output.getToNodeX()));
                    }
                    if (output.getToNodeY() != null) {
                        binding.yToNodesTv.setText(String.valueOf(output.getToNodeY()));
                    }

                    binding.corTypeChk.setChecked((output.getToNodeId() != null && !output.getToNodeId().equals("null"))
                            || (output.getFromNodeId() != null && !output.getFromNodeId().equals("null")));
                } else {
                    ResponseDataUtils.showSnackbar(binding != null ? binding.getRoot() : null, mainContext, "Unable to load unbalance data");
                }
            }

            @Override
            public void onFailure(@NonNull Call<Unbalanced> call, @NonNull Throwable t) {
                binding.unbalanceInfoLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                ResponseDataUtils.showSnackbar(binding != null ? binding.getRoot() : null, mainContext, t.getMessage() != null ? t.getMessage() : mainContext.getString(R.string.error_msg));
            }
        });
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
                getPhotoVoltaicInfo();
            }
        });
        dialog.setCanceledOnTouchOutside(false);
        dialog.setCancelable(false);
        dialog.show();
    }

    private void getEquipment() {
        JsonObject jsonObject = new JsonObject();
        if (prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
            jsonObject.addProperty("Type", "Equipment");
            jsonObject.addProperty("Subtype", "Photovoltaic");
            jsonObject.addProperty("UserType", prefManager.getUserType());
            jsonObject.addProperty("application_id", prefManager.getApplicationID());
            jsonObject.addProperty("filename", prefManager.getFileName());
        } else {
            jsonObject.addProperty("Type", "Equipment");
            jsonObject.addProperty("Subtype", "Photovoltaic");
            jsonObject.addProperty("UserType", prefManager.getUserType());
            jsonObject.addProperty("UploadId", prefManager.getApplicationID());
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
                            photoVoltaicIdList = equipmentId.toArray(new String[0]);
                            if (currentLineId != null && !currentLineId.equals("Undefined") && !java.util.Arrays.asList(photoVoltaicIdList).contains(currentLineId)) {
                                String[] tempList = new String[photoVoltaicIdList.length + 1];
                                System.arraycopy(photoVoltaicIdList, 0, tempList, 0, photoVoltaicIdList.length);
                                tempList[photoVoltaicIdList.length] = currentLineId;
                                photoVoltaicIdList = tempList;
                            }
                        } else {
                            photoVoltaicIdList = currentLineId != null ? new String[]{currentLineId} : new String[0];
                        }
                        ArrayAdapter<String> idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, photoVoltaicIdList);
                        idAdapter.setDropDownViewResource(R.layout.custom_spinner);
                        binding.shuntId.setAdapter(idAdapter);
                        if (photoVoltaicIdList.length > 0) {
                            binding.shuntId.setText(currentLineId != null ? currentLineId : "Undefined", false);
                        } else {
                            binding.shuntId.setText("", false);
                        }
                        idAdapter.notifyDataSetChanged();
                    } catch (Exception e) {
                        photoVoltaicIdList = new String[0];
                        ArrayAdapter<String> idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, photoVoltaicIdList);
                        idAdapter.setDropDownViewResource(R.layout.custom_spinner);
                        binding.shuntId.setAdapter(idAdapter);
                        binding.shuntId.setText("", false);
                        idAdapter.notifyDataSetChanged();
                    }
                } else {
                    photoVoltaicIdList = currentLineId != null ? new String[]{currentLineId} : new String[0];
                    ArrayAdapter<String> idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, photoVoltaicIdList);
                    idAdapter.setDropDownViewResource(R.layout.custom_spinner);
                    binding.shuntId.setAdapter(idAdapter);
                }
            }

            @Override
            public void onFailure(@NonNull Call<EquipmentModel> call, @NonNull Throwable t) {
                photoVoltaicIdList = currentLineId != null ? new String[]{currentLineId} : new String[0];
                ArrayAdapter<String> idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, photoVoltaicIdList);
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
        binding.photoVoltaicInfoLayout.setVisibility(View.GONE);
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
                    binding.photoVoltaicInfoLayout.setVisibility(View.VISIBLE);
                    binding.editReactorLayout.setVisibility(View.VISIBLE);
                    Snackbar.make(findViewById(android.R.id.content), response.message() + " - " + response.code(), Snackbar.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<UpdateDeviceModel> call, @NonNull Throwable t) {
                binding.shimmerView.stopShimmer();
                binding.updateProgressBar.setVisibility(View.GONE);
                binding.shimmerView.setVisibility(View.GONE);
                binding.photoVoltaicInfoLayout.setVisibility(View.VISIBLE);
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
                binding.photoVoltaicInfoLayout.setVisibility(View.VISIBLE);
                Snackbar snack = Snackbar.make(findViewById(android.R.id.content), "Location updated successfully", Snackbar.LENGTH_LONG);
                snack.show();
                dismiss();
            }

            @Override
            public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.photoVoltaicInfoLayout.setVisibility(View.VISIBLE);
                Snackbar.make(findViewById(android.R.id.content), "Location update failed: " + (t.getMessage() != null ? t.getMessage() : "Request failed"), Snackbar.LENGTH_SHORT).show();
                dismiss();
            }
        });
    }
}
