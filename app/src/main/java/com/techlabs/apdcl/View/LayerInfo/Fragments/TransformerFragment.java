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
import com.techlabs.apdcl.databinding.DtinfoLayoutBinding;
import com.techlabs.apdcl.Models.EquipmentModel;
import com.techlabs.apdcl.Models.Delete_Update.UpdateDeviceModel;
import com.techlabs.apdcl.Models.Device.Transformer;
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

public class TransformerFragment extends Fragment {

    private ProgressBarLayout progressBarLayout;
    private Context mainContext;
    private DtinfoLayoutBinding binding;
    private JsonObject requestObject = new JsonObject();
    private PrefManager prefManager;
    private String networkId;
    private String voltage;
    private String deviceNumber;
    private String deviceType;
    private Dialog dialog;
    private String[] dtIdList = new String[0];
    private String[] statusList = {"Connected", "Disconnected"};
    private String[] locationList = {"At From Node", "At To Node", "At Middle Node"};
    private String currentLineId;

    public TransformerFragment(Context context, Dialog dialog, String networkId, String voltage, String deviceNumber, String deviceType) {
        this.mainContext = context;
        this.dialog = dialog;
        this.networkId = networkId;
        this.voltage = voltage;
        this.deviceNumber = deviceNumber;
        this.deviceType = "Transformer".equalsIgnoreCase(deviceType) ? "5" : deviceType;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DtinfoLayoutBinding.inflate(inflater, container, false);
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
            binding.addTaskBtn.setOnClickListener(v -> TaskDialogHelper.showTaskDialog(mainContext, prefManager, "Transformer", deviceNumber));
        }
        progressBarLayout = binding.progressBarLayout;
        progressBarLayout.startAnimation(200);
        progressBarLayout.setVisibility(View.GONE);

        binding.btnLayout.setVisibility(View.GONE);
        binding.sectionLayout.setVisibility(View.GONE);
        binding.phaseLayout.setVisibility(View.GONE);
        binding.imgClose.setVisibility(View.GONE);
        binding.headerLayout.setVisibility(View.GONE);
        binding.dtInfoLayout.setVisibility(View.VISIBLE);
        binding.meterLayout.setVisibility(View.GONE);

        binding.editTransformerLayout.setVisibility(View.GONE);
        if (("NSC".equalsIgnoreCase(prefManager.getEditMode())) || prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
            binding.aChkBox.setClickable(true);
            binding.bChkBox.setClickable(true);
            binding.cChkBox.setClickable(true);
            binding.statusSpinnersBar.setEnabled(true);
            binding.dtIDSpinner.setEnabled(true);
            binding.spLengthTv.setEnabled(true);
        } else {
            binding.aChkBox.setClickable(false);
            binding.bChkBox.setClickable(false);
            binding.cChkBox.setClickable(false);
            binding.statusSpinnersBar.setEnabled(false);
            binding.dtIDSpinner.setEnabled(false);
            binding.spLengthTv.setEnabled(false);
        }
        binding.headerTitle.setText("Transformer");
        binding.shimmerView.startShimmer();

        binding.dtIDSpinner.setThreshold(0);
        binding.dtIDSpinner.setOnClickListener(v -> binding.dtIDSpinner.showDropDown());

        binding.statusSpinnersBar.setThreshold(0);
        binding.statusSpinnersBar.setOnClickListener(v -> binding.statusSpinnersBar.showDropDown());

        binding.spLengthTv.setThreshold(0);
        binding.spLengthTv.setOnClickListener(v -> binding.spLengthTv.showDropDown());

        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, statusList);
        statusAdapter.setDropDownViewResource(R.layout.custom_spinner);
        binding.statusSpinnersBar.setAdapter(statusAdapter);

        ArrayAdapter<String> locationAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, locationList);
        locationAdapter.setDropDownViewResource(R.layout.custom_spinner);
        binding.spLengthTv.setAdapter(locationAdapter);

        binding.okbtns.setOnClickListener(v -> checkDetails());
        binding.canclebtns.setOnClickListener(v -> dismiss());

         Args.setIsTransformerValidate(false);
         Args.getIsTransformerValidate().observe(getViewLifecycleOwner(), aBoolean -> {
             if (aBoolean) {
                 checkDetails();
             }
         });

        if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(mainContext)) {
            getTransformerDetails();
            if ("NSC".equalsIgnoreCase(prefManager.getEditMode()) || prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
                getAllEquipment(voltage);
            }
        }
    }

    private void getTransformerDetails() {
        binding.dtInfoLayout.setVisibility(View.GONE);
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
        Call<Transformer> call;
        if (prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")){
            call = apiInterface.getSXSTTransformerData(jsonObject);
        }else {
            call = apiInterface.getTransformerData(jsonObject);
        }
        call.enqueue(new Callback<Transformer>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onResponse(@NonNull Call<Transformer> call, @NonNull Response<Transformer> response) {
                binding.dtInfoLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                if (response.code() == 200) {
                    try {
                        Transformer transformer = response.body();
                        assert transformer != null;
                        if (transformer.getOutput() != null) {
                            if (transformer.getOutput().getSectionId() != null && !transformer.getOutput().getSectionId().isEmpty() && !transformer.getOutput().getSectionId().equals("null")) {
                                binding.sectionTv.setText(transformer.getOutput().getSectionId());
                            } else {
                                binding.sectionTv.setText("UNDEFINED");
                            }

                            if (transformer.getOutput().getPhase() != null && !transformer.getOutput().getPhase().toString().isEmpty() && !transformer.getOutput().getPhase().toString().equals("null")) {
                                if (transformer.getOutput().getPhase() == 7) {
                                    binding.aChkBox.setChecked(true);
                                    binding.bChkBox.setChecked(true);
                                    binding.cChkBox.setChecked(true);
                                } else if (transformer.getOutput().getPhase() == 1) {
                                    binding.aChkBox.setChecked(true);
                                    binding.bChkBox.setChecked(false);
                                    binding.cChkBox.setChecked(false);
                                } else if (transformer.getOutput().getPhase() == 2) {
                                    binding.bChkBox.setChecked(true);
                                    binding.cChkBox.setChecked(false);
                                    binding.aChkBox.setChecked(false);
                                } else if (transformer.getOutput().getPhase() == 3) {
                                    binding.cChkBox.setChecked(true);
                                    binding.aChkBox.setChecked(false);
                                    binding.bChkBox.setChecked(false);
                                }
                            }

                            if (transformer.getOutput().getZoneId() != null) {
                                binding.zoneTv.setText(transformer.getOutput().getZoneId().toString());
                            } else {
                                binding.zoneTv.setText("UNDEFINED");
                            }

                            if (transformer.getOutput().getEquipmentId() != null && !transformer.getOutput().getEquipmentId().toString().isEmpty() && !transformer.getOutput().getEquipmentId().equals("null")) {
                                currentLineId = transformer.getOutput().getEquipmentId().toString();
                            } else {
                                currentLineId = "Undefined";
                            }
                            ArrayAdapter<String> idAdapter = null;
                            if (dtIdList == null || dtIdList.length == 0) {
                                dtIdList = new String[]{currentLineId};
                                idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, dtIdList);
                                idAdapter.setDropDownViewResource(R.layout.custom_spinner);
                                binding.dtIDSpinner.setAdapter(idAdapter);
                            } else {
                                if (currentLineId != null && !currentLineId.equals("Undefined") && !java.util.Arrays.asList(dtIdList).contains(currentLineId)) {
                                    String[] tempList = new String[dtIdList.length + 1];
                                    System.arraycopy(dtIdList, 0, tempList, 0, dtIdList.length);
                                    tempList[dtIdList.length] = currentLineId;
                                    dtIdList = tempList;
                                    idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, dtIdList);
                                    idAdapter.setDropDownViewResource(R.layout.custom_spinner);
                                    binding.dtIDSpinner.setAdapter(idAdapter);
                                }
                            }
                            binding.dtIDSpinner.setText(currentLineId, false);
                            if (idAdapter != null) idAdapter.notifyDataSetChanged();

                            if (transformer.getOutput().getDeviceNumber() != null && !transformer.getOutput().getDeviceNumber().toString().isEmpty() && !transformer.getOutput().getDeviceNumber().equals("null")) {
                                binding.spNumberTv.setText(transformer.getOutput().getDeviceNumber().toString());
                            }

                            ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, statusList);
                            statusAdapter.setDropDownViewResource(R.layout.custom_spinner);
                            binding.statusSpinnersBar.setAdapter(statusAdapter);
                            Object transformerStatus = transformer.getOutput().getDtStatus() != null
                                    ? transformer.getOutput().getDtStatus()
                                    : transformer.getOutput().getStatus();
                            if (transformerStatus != null) {
                                String status = ("0".equals(String.valueOf(transformerStatus).trim())) ? "Connected" : "Disconnected";
                                binding.statusSpinnersBar.setText(status, false);
                            } else {
                                binding.statusSpinnersBar.setText("Connected", false);
                            }

                            if (transformer.getOutput().getReversible() != null && !transformer.getOutput().getReversible().toString().isEmpty() && !transformer.getOutput().getReversible().toString().equals("null")) {
                                if (transformer.getOutput().getReversible() == 1) {
                                    binding.reversibleChk.setChecked(true);
                                } else {
                                    binding.reversibleChk.setChecked(false);
                                }
                            } else {
                                binding.reversibleChk.setChecked(false);
                            }

                            if (transformer.getOutput().getLocation() != null && !transformer.getOutput().getLocation().toString().isEmpty() && !transformer.getOutput().getLocation().toString().equals("null")) {
                                if (transformer.getOutput().getLocation() == 1) {
                                    binding.spLengthTv.setText("At From Node", false);
                                } else if (transformer.getOutput().getLocation() == 2) {
                                    binding.spLengthTv.setText("At To Node", false);
                                } else {
                                    binding.spLengthTv.setText("At Middle Node", false);
                                }
                            } else {
                                binding.spLengthTv.setText("At Middle Node", false);
                            }

                            if (transformer.getOutput().getFaultIndicator() != null && !transformer.getOutput().getFaultIndicator().toString().isEmpty() && !transformer.getOutput().getFaultIndicator().toString().equals("null")) {
                                if (transformer.getOutput().getFaultIndicator() == 1) {
                                    binding.dtFaultIndicatorTv.setText("Visual Fault Indicator");
                                } else if (transformer.getOutput().getFaultIndicator() == 2) {
                                    binding.dtFaultIndicatorTv.setText("Remote Fault Indicator");
                                } else {
                                    binding.dtFaultIndicatorTv.setText("No Fault Indicator");
                                }
                            }

                            if (transformer.getOutput().getPrimaryTapSettingPercent() != null) {
                                binding.dtPrimaryTapATv.setText(transformer.getOutput().getPrimaryTapSettingPercent().toString() + " " + "%");
                            }

                            if (transformer.getOutput().getPrimaryVoltageKVLL() != null) {
                                binding.dtPrimaryTapBTv.setText(transformer.getOutput().getPrimaryVoltageKVLL().toString() + " " + "KVLL");
                            }

                            if (transformer.getOutput().getSecondaryTapSettingPercent() != null) {
                                binding.dtSecondaryTapATv.setText(transformer.getOutput().getSecondaryTapSettingPercent().toString() + " " + "%");
                            }

                            if (transformer.getOutput().getSecondaryVoltageKVLL() != null && !transformer.getOutput().getSecondaryVoltageKVLL().toString().isEmpty() && !transformer.getOutput().getSecondaryVoltageKVLL().toString().equals("null")) {
                                binding.dtSecondaryTapBTv.setText(transformer.getOutput().getSecondaryVoltageKVLL().toString() + " " + "KVLL");
                            }

                            if (transformer.getOutput().getDemandType() != null && transformer.getOutput().getIsTotalDemand() != null) {
                                if (transformer.getOutput().getMeterIndex() != null && !transformer.getOutput().getMeterIndex().isEmpty()) {
                                    binding.meterIndex.setText(transformer.getOutput().getMeterIndex());
                                }

                                if (transformer.getOutput().getRefrenceTime() != null && !transformer.getOutput().getRefrenceTime().isEmpty()) {
                                    binding.refrenceDate.setText(transformer.getOutput().getRefrenceTime());
                                }

                                if (transformer.getOutput().getVal1A() != null) {
                                    binding.fuseAtNodeval1ATv.setText(transformer.getOutput().getVal1A().toString());
                                }

                                if (transformer.getOutput().getVal1B() != null) {
                                    binding.fuseAtNodeval2ATv.setText(transformer.getOutput().getVal1B().toString());
                                }

                                if (transformer.getOutput().getVal1C() != null) {
                                    binding.fuseAtNodeval3ATv.setText(transformer.getOutput().getVal1C().toString());
                                }

                                if (transformer.getOutput().getVal2A() != null) {
                                    binding.fuseAtNodeval1BTv.setText(transformer.getOutput().getVal2A().toString());
                                }

                                if (transformer.getOutput().getVal2B() != null) {
                                    binding.fuseAtNodeval2BTv.setText(transformer.getOutput().getVal2B().toString());
                                }

                                if (transformer.getOutput().getVal2C() != null) {
                                    binding.fuseAtNodeval3BTv.setText(transformer.getOutput().getVal2C().toString());
                                }

                            } else {
                                binding.meterLayout.setVisibility(View.GONE);
                            }

                            if (transformer.getOutput().getFromNodeId() != null && !transformer.getOutput().getFromNodeId().isEmpty() && !transformer.getOutput().getFromNodeId().equals("null")) {
                                binding.idFromNodesTv.setText(transformer.getOutput().getFromNodeId());
                            }

                            if (transformer.getOutput().getToNodeId() != null && !transformer.getOutput().getToNodeId().isEmpty() && !transformer.getOutput().getToNodeId().equals("null")) {
                                binding.idToNodeTv.setText(transformer.getOutput().getToNodeId());
                            }

                            if (transformer.getOutput().getFromNodeId() != null && transformer.getOutput().getToNodeId() != null && !transformer.getOutput().getFromNodeId().equals("null") && !transformer.getOutput().getToNodeId().equals("null")) {
                                binding.corTypeChk.setChecked(true);
                            } else {
                                binding.corTypeChk.setChecked(false);
                            }

                            if (voltage != null) {
                                binding.voltageTransformerTv.setText(voltage);
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<Transformer> call, @NonNull Throwable t) {
                binding.dtInfoLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
            }
        });
    }

    private void getAllEquipment(String voltage) {
        getEquipment(voltage, null);
    }

    private void getEquipment(String voltage, final java.util.List<String> accumulatedList) {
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

                        java.util.List<String> mergedList = accumulatedList != null ? accumulatedList : new java.util.ArrayList<>();
                        if (equipmentId != null && !equipmentId.isEmpty()) {
                            for (String id : equipmentId) {
                                if (!mergedList.contains(id)) {
                                    mergedList.add(id);
                                }
                            }
                        }

                        if (!mergedList.isEmpty()) {
                            dtIdList = mergedList.toArray(new String[0]);
                            if (currentLineId != null && !currentLineId.equals("Undefined") && !java.util.Arrays.asList(dtIdList).contains(currentLineId)) {
                                String[] tempList = new String[dtIdList.length + 1];
                                System.arraycopy(dtIdList, 0, tempList, 0, dtIdList.length);
                                tempList[dtIdList.length] = currentLineId;
                                dtIdList = tempList;
                            }
                        } else {
                            dtIdList = new String[0];
                        }
                        ArrayAdapter<String> idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, dtIdList);
                        idAdapter.setDropDownViewResource(R.layout.custom_spinner);
                        binding.dtIDSpinner.setAdapter(idAdapter);
                        if (dtIdList.length > 0) {
                            binding.dtIDSpinner.setText(currentLineId != null ? currentLineId : "Undefined", false);
                        } else {
                            binding.dtIDSpinner.setText("", false);
                        }
                        idAdapter.notifyDataSetChanged();
                    } catch (Exception e) {
                        dtIdList = new String[0];
                        ArrayAdapter<String> idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, dtIdList);
                        idAdapter.setDropDownViewResource(R.layout.custom_spinner);
                        binding.dtIDSpinner.setAdapter(idAdapter);
                        binding.dtIDSpinner.setText("", false);
                        idAdapter.notifyDataSetChanged();
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<EquipmentModel> call, @NonNull Throwable t) {
                dtIdList = new String[0];
                ArrayAdapter<String> idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, dtIdList);
                idAdapter.setDropDownViewResource(R.layout.custom_spinner);
                binding.dtIDSpinner.setAdapter(idAdapter);
                binding.dtIDSpinner.setText("", false);
                idAdapter.notifyDataSetChanged();
            }
        });
    }

    public void checkDetails() {
        binding.spNumberTv.setError(null);
        binding.sectionTv.setError(null);
        binding.statusSpinnersBar.setError(null);
        binding.dtIDSpinner.setError(null);
        boolean isCancel = false;
        View focusView = null;

        if (binding.spNumberTv.getText().toString().trim().isEmpty()) {
            binding.spNumberTv.setError("Device Number cannot be empty!");
            focusView = binding.spNumberTv;
            isCancel = true;
        }

         if (binding.sectionLayout.getVisibility() != View.GONE && binding.sectionTv.getText().toString().trim().isEmpty()) {
             binding.sectionTv.setError("Section ID cannot be empty!");
             focusView = binding.sectionTv;
             isCancel = true;
         }

         String status = "";
         if (binding.statusSpinnersBar.getText().toString().trim().isEmpty()) {
             binding.statusSpinnersBar.setError("Please select a status!");
             focusView = binding.statusSpinnersBar;
             isCancel = true;
         } else {
             status = binding.statusSpinnersBar.getText().toString().trim();
             ArrayAdapter<?> statusAdapter = (ArrayAdapter<?>) binding.statusSpinnersBar.getAdapter();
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
                 binding.statusSpinnersBar.setError("Invalid status selected!");
                 focusView = binding.statusSpinnersBar;
                 isCancel = true;
             }
         }

         String id = "";
         if (binding.dtIDSpinner.getText().toString().trim().isEmpty()) {
             binding.dtIDSpinner.setError("Please select an ID!");
             focusView = binding.dtIDSpinner;
             isCancel = true;
         } else {
             id = binding.dtIDSpinner.getText().toString().trim();
             ArrayAdapter<?> idAdapter = (ArrayAdapter<?>) binding.dtIDSpinner.getAdapter();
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
                 binding.dtIDSpinner.setError("Invalid ID selected!");
                 focusView = binding.dtIDSpinner;
                 isCancel = true;
             }
         }

        if (isCancel) {
            focusView.requestFocus();
        } else {
            String deviceNumber = binding.spNumberTv.getText().toString().trim();
            String statusCode = status.equals("Connected") ? "0" : "1";
            String deviceType = "5";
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
        binding.dtInfoLayout.setVisibility(View.GONE);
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
                    if ((prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) && (dialog instanceof CableMoreInfoDialog || dialog instanceof OverHeadMoreInfoDialog || dialog instanceof UnbalanceMoreInfoDialog)) {
                        sendLocationUpdate(apiInterface);
                    } else {
                        progressBarLayout.setVisibility(View.GONE);
                        binding.updateProgressBar.setVisibility(View.GONE);
                        binding.shimmerView.stopShimmer();
                        binding.shimmerView.setVisibility(View.GONE);
                        binding.dtInfoLayout.setVisibility(View.VISIBLE);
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
                    binding.dtInfoLayout.setVisibility(View.VISIBLE);
                    Snackbar.make(binding.getRoot(), response.message() + " - " + response.code(), Snackbar.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<UpdateDeviceModel> call, @NonNull Throwable t) {
                progressBarLayout.setVisibility(View.GONE);
                binding.updateProgressBar.setVisibility(View.GONE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.dtInfoLayout.setVisibility(View.VISIBLE);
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

        String selectedLocation = binding.spLengthTv.getText().toString().trim();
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
        devObj.addProperty("DeviceType", "Transformer");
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
                binding.dtInfoLayout.setVisibility(View.VISIBLE);
                Snackbar.make(binding.getRoot(), "Location updated successfully", Snackbar.LENGTH_LONG).show();
                dismiss();
            }
            @Override
            public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
                progressBarLayout.setVisibility(View.GONE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.dtInfoLayout.setVisibility(View.VISIBLE);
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
