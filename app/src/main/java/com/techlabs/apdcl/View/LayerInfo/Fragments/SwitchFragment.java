package com.techlabs.apdcl.View.LayerInfo.Fragments;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.Args;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.Utils.ResponseDataUtils;
import com.techlabs.apdcl.databinding.SwitchInfoLayoutBinding;
import com.techlabs.apdcl.Models.EquipmentModel;
import com.techlabs.apdcl.Models.Delete_Update.UpdateDeviceModel;
import com.techlabs.apdcl.Models.Device.Switch;
import com.techlabs.apdcl.Retrofit.ApiInterface;
import com.techlabs.apdcl.Retrofit.RetrofitClient;
import com.techlabs.apdcl.View.LayerInfo.LineInfo.CableMoreInfoDialog;
import com.techlabs.apdcl.View.LayerInfo.LineInfo.OverHeadMoreInfoDialog;
import com.techlabs.apdcl.View.LayerInfo.LineInfo.UnbalanceMoreInfoDialog;

import com.google.android.material.snackbar.Snackbar;
import com.techlabs.apdcl.Utils.ProgressBarLayout;
import com.techlabs.apdcl.View.NewConnection.TaskDialogHelper;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SwitchFragment extends Fragment {

    private ProgressBarLayout progressBarLayout;
    private Context mainContext;
    private SwitchInfoLayoutBinding binding;
    private JsonObject requestObject = new JsonObject();
    private PrefManager prefManager;
    private String networkId;
    private String voltage;
    private String deviceNumber;
    private String deviceType;
    private Dialog dialog;
    private String[] switchIdList = new String[0];
    private String[] statusList = {"Connected", "Disconnected"};
    private String[] locationList = {"At From Node", "At To Node", "At Middle Node"};
    private String currentLineId;

    public SwitchFragment(Context context, Dialog dialog, String networkId, String voltage, String deviceNumber, String deviceType) {
        this.mainContext = context;
        this.dialog = dialog;
        this.networkId = networkId;
        this.voltage = voltage;
        this.deviceNumber = deviceNumber;
        this.deviceType = "Switch".equalsIgnoreCase(deviceType) ? "13" : deviceType;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = SwitchInfoLayoutBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @SuppressLint({"UseCompatLoadingForDrawables", "SetTextI18n"})
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        prefManager = new PrefManager(mainContext);
        if (prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
            binding.taskLayout.setVisibility(View.VISIBLE);
            binding.workTaskTv.setText(prefManager.getApplicationID());
            binding.addTaskBtn.setOnClickListener(v -> TaskDialogHelper.showTaskDialog(mainContext, prefManager, "Switch", deviceNumber));
        }
        progressBarLayout = binding.progressBarLayout;
        progressBarLayout.startAnimation(200);
        progressBarLayout.setVisibility(View.GONE);

        binding.btnLayout.setVisibility(View.GONE);
        binding.sectionLayout.setVisibility(View.GONE);
        binding.phaseLayout.setVisibility(View.GONE);
        binding.imgClose.setVisibility(View.GONE);
        binding.headerLayout.setVisibility(View.GONE);
        binding.switchInfoLayout.setVisibility(View.VISIBLE);

        binding.editSwitchLayout.setVisibility(View.GONE);
        if (("NSC".equalsIgnoreCase(prefManager.getEditMode())) || prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
            binding.aChkBox.setClickable(true);
            binding.bChkBox.setClickable(true);
            binding.cChkBox.setClickable(true);
            binding.statusTv.setEnabled(true);
            binding.tyeTv.setEnabled(true);
            binding.location.setEnabled(true);
        } else {
            binding.aChkBox.setClickable(false);
            binding.bChkBox.setClickable(false);
            binding.cChkBox.setClickable(false);
            binding.statusTv.setEnabled(false);
            binding.tyeTv.setEnabled(false);
            binding.location.setEnabled(false);
        }
        binding.headerTitle.setText("Switch");
        binding.shimmerView.startShimmer();

        binding.tyeTv.setThreshold(0);
        binding.tyeTv.setOnClickListener(v -> binding.tyeTv.showDropDown());

        binding.statusTv.setThreshold(0);
        binding.statusTv.setOnClickListener(v -> binding.statusTv.showDropDown());

        binding.location.setThreshold(0);
        binding.location.setOnClickListener(v -> binding.location.showDropDown());

        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, statusList);
        statusAdapter.setDropDownViewResource(R.layout.custom_spinner);
        binding.statusTv.setAdapter(statusAdapter);

        ArrayAdapter<String> locationAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, locationList);
        locationAdapter.setDropDownViewResource(R.layout.custom_spinner);
        binding.location.setAdapter(locationAdapter);

        binding.okbtns.setOnClickListener(v -> checkDetails());
        binding.canclebtns.setOnClickListener(v -> dismiss());

         Args.setIsSwitchValidate(false);
         Args.getIsSwitchValidate().observe(getViewLifecycleOwner(), aBoolean -> {
             if (aBoolean) {
                 checkDetails();
             }
         });

        if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(mainContext)) {
            getSwitchInfo();
            if ("NSC".equalsIgnoreCase(prefManager.getEditMode()) || prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
                getEquipment(voltage);
            }
        }
    }

    private void getSwitchInfo() {
        binding.switchInfoLayout.setVisibility(View.GONE);
        binding.shimmerView.setVisibility(View.VISIBLE);
        binding.shimmerView.startShimmer();
        JsonObject jsonObject = new JsonObject();
        String resolvedDbName = prefManager.getDBName();
        if (resolvedDbName == null || resolvedDbName.trim().isEmpty()) {
            resolvedDbName = prefManager.getDatabaseSurvey();
        }
        if (resolvedDbName == null) {
            resolvedDbName = "";
        }
        final String dbName = resolvedDbName;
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
            jsonObject.addProperty("CYMDBNET", dbName);
        }
        ApiInterface apiInterface = RetrofitClient.getClient(mainContext).create(ApiInterface.class);
        Call<Switch> call;
        if (prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")){
            call = apiInterface.getSXSTSwitchData(jsonObject);
        }else {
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
                            if (!sw.getOutput().getSectionId().isEmpty() && !sw.getOutput().getSectionId().equals("null") && sw.getOutput().getSectionId() != null) {
                                binding.sectionTv.setText(sw.getOutput().getSectionId());
                            }

                            if (sw.getOutput().getPhase() != null) {
                                if (sw.getOutput().getPhase() == 7) {
                                    binding.aChkBox.setChecked(true);
                                    binding.bChkBox.setChecked(true);
                                    binding.cChkBox.setChecked(true);
                                } else if (sw.getOutput().getPhase() == 1) {
                                    binding.aChkBox.setChecked(true);
                                    binding.bChkBox.setChecked(false);
                                    binding.cChkBox.setChecked(false);
                                } else if (sw.getOutput().getPhase() == 2) {
                                    binding.bChkBox.setChecked(true);
                                    binding.cChkBox.setChecked(false);
                                    binding.aChkBox.setChecked(false);
                                } else if (sw.getOutput().getPhase() == 3) {
                                    binding.cChkBox.setChecked(true);
                                    binding.aChkBox.setChecked(false);
                                    binding.bChkBox.setChecked(false);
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

                            if (!sw.getOutput().getDeviceNumber().isEmpty() && !sw.getOutput().getDeviceNumber().equals("null") && sw.getOutput().getDeviceNumber() != null) {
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
                            }

                            if (sw.getOutput().getReversible() != null) {
                                if (sw.getOutput().getReversible().equals("1")) {
                                    binding.reversibleChk.setChecked(true);
                                } else {
                                    binding.reversibleChk.setChecked(false);
                                }
                            }

                             if (sw.getOutput().getLocation() != null) {
                                 if (sw.getOutput().getLocation() == 1) {
                                     binding.location.setText("At From Node", false);
                                 } else if (sw.getOutput().getLocation() == 2) {
                                     binding.location.setText("At To Node", false);
                                 } else {
                                     binding.location.setText("At Middle Node", false);
                                 }
                             } else {
                                 binding.location.setText("At Middle Node", false);
                             }

                            if (sw.getOutput().getClosedPhase() != null) {
                                if (sw.getOutput().getClosedPhase() == 7) {
                                    binding.stateTv.setText("Close");
                                } else if (sw.getOutput().getClosedPhase() == 0) {
                                    binding.stateTv.setText("Open");
                                }
                            }

                            if (sw.getOutput().getRemoteControlled() != null) {
                                if (sw.getOutput().getRemoteControlled() == 1) {
                                    binding.remotelyControlled.setChecked(true);
                                } else {
                                    binding.remotelyControlled.setChecked(false);
                                }
                            }

                            if (sw.getOutput().getAutomated() != null) {
                                if (sw.getOutput().getAutomated() == 1) {
                                    binding.automated.setChecked(true);
                                } else {
                                    binding.automated.setChecked(false);
                                }
                            }

                            if (sw.getOutput().getDisconnectedPhase() != null) {
                                if (sw.getOutput().getDisconnectedPhase().equals("0") || sw.getOutput().getDisconnectedPhase().equals("1")) {
                                    binding.connectedChk.setChecked(true);
                                }
                            } else {
                                binding.connectedChk.setChecked(false);
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<Switch> call, @NonNull Throwable t) {
                binding.switchInfoLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
            }
        });
    }

    private void getEquipment(String voltage) {
        JsonObject jsonObject = new JsonObject();
        if (prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
            jsonObject.addProperty("Type", "Equipment");
            jsonObject.addProperty("Subtype", "Switch");
            jsonObject.addProperty("UserType", prefManager.getUserType());
            jsonObject.addProperty("application_id", prefManager.getApplicationID());
            jsonObject.addProperty("filename", prefManager.getFileName());
        } else if (prefManager.getEditMode().equalsIgnoreCase("SXST")) {
            jsonObject.addProperty("Type", "Equipment");
            jsonObject.addProperty("Subtype", "Switch");
            jsonObject.addProperty("UserType", prefManager.getUserType());
            jsonObject.addProperty("UploadId", prefManager.getApplicationID());
        } else {
            jsonObject.addProperty("NetworkId", networkId);
            jsonObject.addProperty("Type", "Voltage");
            jsonObject.addProperty("Voltage", voltage);
            jsonObject.addProperty("Subtype", "Switch");
            jsonObject.addProperty("UserType", prefManager.getUserType());
            jsonObject.addProperty("CYMDBNET", prefManager.getDBName());
        }
        ApiInterface apiInterface = RetrofitClient.getClient(mainContext).create(ApiInterface.class);
        Call<EquipmentModel> call;
        if (prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")){
            call = apiInterface.getEquipmentDataSXST(jsonObject);
        } else {
            call =  apiInterface.getEquipmentData(jsonObject);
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
                            switchIdList = new String[0];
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
                }
            }

            @Override
            public void onFailure(@NonNull Call<EquipmentModel> call, @NonNull Throwable t) {
                switchIdList = new String[0];
                ArrayAdapter<String> idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, switchIdList);
                idAdapter.setDropDownViewResource(R.layout.custom_spinner);
                binding.tyeTv.setAdapter(idAdapter);
                binding.tyeTv.setText("", false);
                idAdapter.notifyDataSetChanged();
            }
        });
    }

    public void checkDetails() {
        boolean isCancel = false;
        View focusView = null;

        if (binding.numberTv.getText().toString().trim().isEmpty()) {
            binding.numberTv.setError("Device Number cannot be empty!");
            focusView = binding.numberTv;
            isCancel = true;
        }

         if (binding.sectionLayout.getVisibility() != View.GONE && binding.sectionTv.getText().toString().trim().isEmpty()) {
             binding.sectionTv.setError("Section ID cannot be empty!");
             isCancel = true;
         }

         String status = "";
         if (binding.statusTv.getText().toString().trim().isEmpty()) {
             binding.statusTv.setError("Please select a status!");
             isCancel = true;
         } else {
             status = binding.statusTv.getText().toString().trim();
             ArrayAdapter<?> statusAdapter = (ArrayAdapter<?>) binding.statusTv.getAdapter();
             boolean isValidStatus = false;
             if (statusAdapter != null) {
                 for (int i = 0; i < statusAdapter.getCount(); i++) {
                     if (status.equals(statusAdapter.getItem(i).toString())) {
                         isValidStatus = true;
                         break;
                     }
                 }
             }
             if (status.equalsIgnoreCase("Connected") || status.equalsIgnoreCase("Disconnected") || status.equalsIgnoreCase("By Passed")) {
                 isValidStatus = true;
             }
             if (!isValidStatus) {
                 binding.statusTv.setError("Invalid status selected!");
                 isCancel = true;
             }
         }

         String id = "";
         if (binding.tyeTv.getText().toString().trim().isEmpty()) {
             binding.tyeTv.setError("Please select an ID!");
             isCancel = true;
         } else {
             id = binding.tyeTv.getText().toString().trim();
             ArrayAdapter<?> idAdapter = (ArrayAdapter<?>) binding.tyeTv.getAdapter();
             boolean isValidId = false;
             if (idAdapter != null) {
                 for (int i = 0; i < idAdapter.getCount(); i++) {
                     if (id.equals(idAdapter.getItem(i).toString())) {
                         isValidId = true;
                         break;
                     }
                 }
             }
             if (id.equals(currentLineId)) {
                 isValidId = true;
             }
             if (!isValidId && idAdapter == null) {
                 isValidId = !id.isEmpty();
             }
             if (!isValidId) {
                 binding.tyeTv.setError("Invalid ID selected!");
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
                Snackbar.make(binding.getRoot(), "Network ID is missing.", Snackbar.LENGTH_SHORT).show();
                return;
            }

            final String finalId = id;
            if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(mainContext)) {
                if ("NSC".equalsIgnoreCase(prefManager.getEditMode()) || prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
                    updateDevice(networkId, deviceType, deviceNumber, finalId, statusCode, cymdbnet);
                }
            }
        }
    }

    private void updateDevice(String networkId, String deviceType, String deviceNumber, String id, String status, String cymdbnet) {
        // progressBarLayout.setProcessText("Updating Device...");
        // progressBarLayout.setVisibility(View.VISIBLE);
        binding.updateProgressBar.setVisibility(View.VISIBLE);
        binding.shimmerView.setVisibility(View.VISIBLE);
        binding.switchInfoLayout.setVisibility(View.GONE);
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
                    if (prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST") && (dialog instanceof CableMoreInfoDialog || dialog instanceof OverHeadMoreInfoDialog || dialog instanceof UnbalanceMoreInfoDialog)) {
                        sendLocationUpdate(apiInterface);
                    } else {
                        progressBarLayout.setVisibility(View.GONE);
                        binding.updateProgressBar.setVisibility(View.GONE);
                        binding.shimmerView.stopShimmer();
                        binding.shimmerView.setVisibility(View.GONE);
                        binding.switchInfoLayout.setVisibility(View.VISIBLE);

                        try {
                            UpdateDeviceModel updateDeviceModel = response.body();
                            assert updateDeviceModel != null;
                            String message = updateDeviceModel.getResults() != null && !updateDeviceModel.getResults().isEmpty()
                                    ? updateDeviceModel.getResults().get(0).getMessage()
                                    : "Device updated successfully";
                            Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_LONG).show();
                            dismiss();
                        } catch (Exception e) {
                            e.printStackTrace();
                            Snackbar.make(binding.getRoot(), response.message() != null ? response.message() : mainContext.getString(R.string.error_msg), Snackbar.LENGTH_SHORT).show();
                        }
                    }
                } else {
                    progressBarLayout.setVisibility(View.GONE);
                    binding.updateProgressBar.setVisibility(View.GONE);
                    binding.shimmerView.stopShimmer();
                    binding.shimmerView.setVisibility(View.GONE);
                    binding.switchInfoLayout.setVisibility(View.VISIBLE);
                    Snackbar.make(binding.getRoot(), response.message() + " - " + response.code(), Snackbar.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<UpdateDeviceModel> call, @NonNull Throwable t) {
                progressBarLayout.setVisibility(View.GONE);
                binding.updateProgressBar.setVisibility(View.GONE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.switchInfoLayout.setVisibility(View.VISIBLE);
                Snackbar.make(binding.getRoot(), t.getMessage() != null ? t.getMessage() : mainContext.getString(R.string.error_msg), Snackbar.LENGTH_SHORT).show();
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
        devObj.addProperty("DeviceType", "Switch");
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
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.switchInfoLayout.setVisibility(View.VISIBLE);
                Snackbar.make(binding.getRoot(), "Location updated successfully", Snackbar.LENGTH_LONG).show();
                dismiss();
            }
            @Override
            public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
                progressBarLayout.setVisibility(View.GONE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.switchInfoLayout.setVisibility(View.VISIBLE);
                Snackbar.make(binding.getRoot(), "Location update failed: " + (t.getMessage() != null ? t.getMessage() : "Request failed"), Snackbar.LENGTH_SHORT).show();
                dismiss();
            }
        });
    }

    public void dismiss() {
        if (dialog != null) {
            dialog.dismiss();
        }
    }
}
