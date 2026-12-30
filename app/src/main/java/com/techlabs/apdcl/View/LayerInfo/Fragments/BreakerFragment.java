package com.techlabs.apdcl.View.LayerInfo.Fragments;


import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.util.Log;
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
import com.techlabs.apdcl.databinding.BreakerMoreinfoLayoutBinding;
import com.techlabs.apdcl.View.LayerInfo.LineInfo.CableMoreInfoDialog;
import com.techlabs.apdcl.View.LayerInfo.LineInfo.OverHeadMoreInfoDialog;
import com.techlabs.apdcl.View.LayerInfo.LineInfo.UnbalanceMoreInfoDialog;
import com.techlabs.apdcl.Models.EquipmentModel;
import com.techlabs.apdcl.Models.Delete_Update.UpdateDeviceModel;
import com.techlabs.apdcl.Models.Device.Breaker;
import com.techlabs.apdcl.Retrofit.ApiInterface;
import com.techlabs.apdcl.Retrofit.RetrofitClient;
import com.google.android.material.snackbar.Snackbar;
import com.techlabs.apdcl.Utils.ProgressBarLayout;
import com.techlabs.apdcl.View.NewConnection.TaskDialogHelper;


import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BreakerFragment extends Fragment {

    private ProgressBarLayout progressBarLayout;
    private Context mainContext;
    private BreakerMoreinfoLayoutBinding binding;
    private JsonObject requestObject = new JsonObject();
    private PrefManager prefManager;
    private String networkId;
    private String voltage;
    private String deviceNumber;
    private String deviceType;
    private Dialog dialog;
    private String[] breakerIdList = new String[0];
    private String[] statusList = {"Connected", "Disconnected"};
    private String[] locationList = {"At From Node", "At To Node", "At Middle Node"};
    private String currentLineId;

    public BreakerFragment(Context context, Dialog dialog, String networkId, String voltage, String deviceNumber, String deviceType) {
        this.mainContext = context;
        this.dialog = dialog;
        this.networkId = networkId;
        this.voltage = voltage;
        this.deviceNumber = deviceNumber;
        this.deviceType = "Breaker".equalsIgnoreCase(deviceType) ? "8" : deviceType;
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
        if (prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
            binding.taskLayout.setVisibility(View.VISIBLE);
            binding.workTaskTv.setText(prefManager.getApplicationID());
            binding.addTaskBtn.setOnClickListener(v -> TaskDialogHelper.showTaskDialog(mainContext, prefManager, "Breaker", deviceNumber));
        }
        progressBarLayout = binding.progressBarLayout;
        progressBarLayout.startAnimation(200);
        progressBarLayout.setVisibility(View.GONE);

        binding.btnLayout.setVisibility(View.GONE);
        binding.sectionLayout.setVisibility(View.GONE);
        binding.phaseLayout.setVisibility(View.GONE);
        binding.imgClose.setVisibility(View.GONE);
        binding.headerLayout.setVisibility(View.GONE);
        binding.breakerInfoLayout.setVisibility(View.VISIBLE);

        binding.editBreakerLayout.setVisibility(View.GONE);
        if (("NSC".equalsIgnoreCase(prefManager.getEditMode())) || prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
            binding.aChkBox.setClickable(true);
            binding.bChkBox.setClickable(true);
            binding.cChkBox.setClickable(true);
            binding.statusTv.setEnabled(true);
            binding.tyeTv.setEnabled(true);
            binding.locationBrTv.setEnabled(true);
        } else {
            binding.aChkBox.setClickable(false);
            binding.bChkBox.setClickable(false);
            binding.cChkBox.setClickable(false);
            binding.statusTv.setEnabled(false);
            binding.tyeTv.setEnabled(false);
            binding.locationBrTv.setEnabled(false);
        }
        binding.headerTitle.setText("Breaker");
        binding.shimmerView.startShimmer();

        binding.tyeTv.setThreshold(0);
        binding.tyeTv.setOnClickListener(v -> binding.tyeTv.showDropDown());

        binding.statusTv.setThreshold(0);
        binding.statusTv.setOnClickListener(v -> binding.statusTv.showDropDown());

        binding.locationBrTv.setThreshold(0);
        binding.locationBrTv.setOnClickListener(v -> binding.locationBrTv.showDropDown());

        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, statusList);
        statusAdapter.setDropDownViewResource(R.layout.custom_spinner);
        binding.statusTv.setAdapter(statusAdapter);

        ArrayAdapter<String> locationAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, locationList);
        locationAdapter.setDropDownViewResource(R.layout.custom_spinner);
        binding.locationBrTv.setAdapter(locationAdapter);

        binding.okbtns.setOnClickListener(v -> checkDetails());
        binding.canclebtns.setOnClickListener(v -> dismiss());

         Args.setISBreakerValidate(false);
         Args.getIsBreakerValidate().observe(getViewLifecycleOwner(), aBoolean -> {
             if (aBoolean) {
                 checkDetails();
             }
         });

        if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(mainContext)) {
            getBreakerInfo();
            if ("NSC".equalsIgnoreCase(prefManager.getEditMode()) || prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
                getEquipment(voltage);
            }
        }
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
        Call<Breaker> call;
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
                                if (breaker.getOutput().getStatus().equals("0")) {
                                    binding.statusTv.setText("Connected", false);
                                } else if (breaker.getOutput().getStatus().equals("1")) {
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
                                     binding.locationBrTv.setText("At From Node", false);
                                 } else if (breaker.getOutput().getLocation().equals("2")) {
                                     binding.locationBrTv.setText("At To Node", false);
                                 } else {
                                     binding.locationBrTv.setText("At Middle Node", false);
                                 }
                             } else {
                                 binding.locationBrTv.setText("At Middle Node", false);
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

                        }
                    } catch (Exception e) {
                        Log.d("exception", e.toString());
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<Breaker> call, @NonNull Throwable t) {
                binding.breakerInfoLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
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
                }
            }

            @Override
            public void onFailure(@NonNull Call<EquipmentModel> call, @NonNull Throwable t) {
                breakerIdList = new String[0];
                ArrayAdapter<String> idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, breakerIdList);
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
                if (response.code() == 200) {
                    if (prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST") && (dialog instanceof CableMoreInfoDialog || dialog instanceof OverHeadMoreInfoDialog || dialog instanceof UnbalanceMoreInfoDialog)) {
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
                    binding.breakerInfoLayout.setVisibility(View.VISIBLE);

                    Snackbar.make(binding.getRoot(), response.message() + " - " + response.code(), Snackbar.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<UpdateDeviceModel> call, @NonNull Throwable t) {
                progressBarLayout.setVisibility(View.GONE);
                binding.updateProgressBar.setVisibility(View.GONE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.breakerInfoLayout.setVisibility(View.VISIBLE);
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
                progressBarLayout.setVisibility(View.GONE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.breakerInfoLayout.setVisibility(View.VISIBLE);
                Snackbar.make(binding.getRoot(), "Location updated successfully", Snackbar.LENGTH_LONG).show();
                dismiss();
            }
            @Override
            public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
                progressBarLayout.setVisibility(View.GONE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.breakerInfoLayout.setVisibility(View.VISIBLE);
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
