package com.techlabs.apdcl.View.LayerInfo.Fragments;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.airbnb.lottie.LottieAnimationView;
import com.google.android.material.snackbar.Snackbar;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.Args;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.Utils.ProgressBarLayout;
import com.techlabs.apdcl.Utils.ResponseDataUtils;
import com.techlabs.apdcl.Utils.SectionCallBack;
import com.techlabs.apdcl.databinding.CableInfoDialogLayoutBinding;
import com.techlabs.apdcl.Models.EquipmentModel;
import com.techlabs.apdcl.Models.Line.Cable;
import com.techlabs.apdcl.Models.Delete_Update.UpdateDeviceModel;
import com.techlabs.apdcl.Retrofit.ApiInterface;
import com.techlabs.apdcl.Retrofit.RetrofitClient;
import com.techlabs.apdcl.View.LayerInfo.LineInfo.CableMoreInfoDialog;
import com.techlabs.apdcl.View.Activity.MapActivity;
import com.techlabs.apdcl.View.NewConnection.TaskDialogHelper;

import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class CableFragment extends Fragment {

    private Context mainContext;
    private CableMoreInfoDialog dialog;
    private CableInfoDialogLayoutBinding binding;
    private PrefManager prefManager;
    private SectionCallBack sectionCallBack;
    private String[] statusList = {"Connected", "Disconnected"};
    private String[] typeList = {"Cable", "Overhead", "UnbalanceOverhead"};
    private String phase;
    private String networkId;
    private String voltage;
    private String deviceNumber;
    private String deviceType;
    private String[] cableIdList;
    private String currentLineId;
    private String currentDeviceType;
    private ProgressBarLayout progressBarLayout;
    private boolean readOnly;
    public CableFragment(Context context, CableMoreInfoDialog dialog, String networkId, String voltage, String deviceNumber, String deviceType,boolean readOnly) {
        this.mainContext = context;
        this.dialog = dialog;
        this.sectionCallBack = dialog;
        this.networkId = networkId;
        this.voltage = voltage;
        this.deviceNumber = deviceNumber;
        this.deviceType = deviceType;
        this.currentDeviceType = deviceType;
        this.readOnly = readOnly;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = CableInfoDialogLayoutBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @SuppressLint({"UseCompatLoadingForDrawables", "SetTextI18n", "ClickableViewAccessibility"})
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        prefManager = new PrefManager(mainContext);
        if (!readOnly && prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
            binding.taskLayout.setVisibility(View.VISIBLE);
            binding.workTaskTv.setText(prefManager.getApplicationID());
            binding.addTaskBtn.setOnClickListener(v -> TaskDialogHelper.showTaskDialog(mainContext, prefManager, "Cable", deviceNumber));
        }

        binding.headerTitle.setText("Cable");
        binding.btnLayout.setBackground(mainContext.getDrawable(R.drawable.background_layout));
        binding.nodeBtn.setBackground(mainContext.getDrawable(R.drawable.background_layout));
        binding.nodeBtn.setTextColor(mainContext.getColor(R.color.white));
        binding.cableInfoLayout.setVisibility(View.VISIBLE);
        binding.nodeInfoLayout.setVisibility(View.GONE);
        progressBarLayout = binding.progressBarLayout;
        progressBarLayout.startAnimation(200);
        progressBarLayout.setVisibility(View.GONE);

        if (!readOnly && (prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) ){
            binding.headerLayout.setVisibility(View.GONE);
            binding.sectionIdEdt.setVisibility(View.GONE);
            View parentSectionId = (View) binding.sectionIdEdt.getParent();
            if (parentSectionId != null) {
                parentSectionId.setVisibility(View.GONE);
            }
            binding.aChkBox.setVisibility(View.GONE);
            binding.bChkBox.setVisibility(View.GONE);
            binding.cChkBox.setVisibility(View.GONE);
            View parentPhase = (View) binding.aChkBox.getParent();
            if (parentPhase != null) {
                parentPhase.setVisibility(View.GONE);
            }
            binding.editBtnLayout.setVisibility(View.GONE);
        } else {
            binding.headerLayout.setVisibility(View.VISIBLE);
            binding.sectionIdEdt.setVisibility(View.VISIBLE);
            View parentSectionId = (View) binding.sectionIdEdt.getParent();
            if (parentSectionId != null) {
                parentSectionId.setVisibility(View.VISIBLE);
            }
            binding.aChkBox.setVisibility(View.VISIBLE);
            binding.bChkBox.setVisibility(View.VISIBLE);
            binding.cChkBox.setVisibility(View.VISIBLE);
            View parentPhase = (View) binding.aChkBox.getParent();
            if (parentPhase != null) {
                parentPhase.setVisibility(View.VISIBLE);
            }
            binding.aChkBox.setClickable(true);
            binding.bChkBox.setClickable(true);
            binding.cChkBox.setClickable(true);

            if ("NSC".equalsIgnoreCase(prefManager.getEditMode())) {
                binding.editBtnLayout.setVisibility(View.VISIBLE);
            } else {
                binding.editBtnLayout.setVisibility(View.GONE);
            }

            binding.imgClose.setOnClickListener(v -> {
                if (dialog != null) {
                    dialog.dismiss();
                }
            });
        }

        if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(mainContext)) {
            getCableInfo();
            if (("NSC".equalsIgnoreCase(prefManager.getEditMode())) || prefManager.getEditMode().equalsIgnoreCase("NSC_SXST") || prefManager.getEditMode().equalsIgnoreCase("SXST")) {
                getEquipment("Cable", voltage);
            }
        } else {
            final Dialog errorDialog = new Dialog(mainContext);
            errorDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            errorDialog.setContentView(R.layout.no_internet_dialog);
            Objects.requireNonNull(errorDialog.getWindow()).setBackgroundDrawable(mainContext.getDrawable(R.drawable.pop_background));
            LottieAnimationView lottieAnimationView = errorDialog.findViewById(R.id.animation_view);
            Button RetryBtn = errorDialog.findViewById(R.id.btnDialog);
            lottieAnimationView.playAnimation();
            RetryBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    getCableInfo();
                    if (("NSC".equalsIgnoreCase(prefManager.getEditMode())) || prefManager.getEditMode().equalsIgnoreCase("NSC_SXST") || prefManager.getEditMode().equalsIgnoreCase("SXST")) {
                        getEquipment("Cable", voltage);
                    }
                    errorDialog.dismiss();
                }
            });
            errorDialog.setCanceledOnTouchOutside(false);
            errorDialog.setCancelable(false);
            errorDialog.show();
        }

        binding.cableBtn.setOnClickListener(v -> {
            binding.nodeInfoLayout.setVisibility(View.GONE);
            binding.cableInfoLayout.setVisibility(View.VISIBLE);
            binding.cableBtn.setBackground(mainContext.getDrawable(R.drawable.pop_btn_background));
            binding.cableBtn.setTextColor(mainContext.getColor(R.color.black));
            binding.nodeBtn.setBackground(mainContext.getDrawable(R.drawable.background_layout));
            binding.nodeBtn.setTextColor(mainContext.getColor(R.color.white));
        });

        binding.nodeBtn.setOnClickListener(v -> {
            binding.cableInfoLayout.setVisibility(View.GONE);
            binding.nodeInfoLayout.setVisibility(View.VISIBLE);
            binding.cableBtn.setBackground(mainContext.getDrawable(R.drawable.background_layout));
            binding.cableBtn.setTextColor(mainContext.getColor(R.color.white));
            binding.nodeBtn.setBackground(mainContext.getDrawable(R.drawable.pop_btn_background));
            binding.nodeBtn.setTextColor(mainContext.getColor(R.color.black));
        });

        if (("NSC".equalsIgnoreCase(prefManager.getEditMode())) || prefManager.getEditMode().equalsIgnoreCase("SXST")|| prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
            binding.SpinnerTvType.setEnabled(true);
            binding.statusSpinnersBar.setEnabled(true);
            binding.cableIdSpinnerBar.setEnabled(true);
        } else {
            binding.SpinnerTvType.setEnabled(false);
            binding.statusSpinnersBar.setEnabled(false);
            binding.cableIdSpinnerBar.setEnabled(false);
        }

        binding.okbtns.setOnClickListener(v -> {
            checkDetails();
        });

        binding.canclebtns.setOnClickListener(v -> {
            if (dialog != null) {
                dialog.dismiss();
            }
        });

        binding.statusSpinnersBar.setThreshold(0);
        binding.statusSpinnersBar.setOnClickListener(v -> binding.statusSpinnersBar.showDropDown());
        binding.cableIdSpinnerBar.setThreshold(0);
        binding.cableIdSpinnerBar.setOnClickListener(v -> binding.cableIdSpinnerBar.showDropDown());
        binding.cableIdSpinnerBar.setOnItemClickListener((parent, view1, position, id1) -> {
            currentLineId = parent.getItemAtPosition(position).toString();
        });

        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, typeList);
        typeAdapter.setDropDownViewResource(R.layout.custom_spinner);
        binding.SpinnerTvType.setAdapter(typeAdapter);
        binding.SpinnerTvType.setThreshold(0);

        String initialType = "Cable";
        if ("2".equals(deviceType)) {
            initialType = "Overhead";
        } else if ("23".equals(deviceType)) {
            initialType = "UnbalanceOverhead";
        }
        binding.SpinnerTvType.setText(initialType, false);
        binding.SpinnerTvType.setOnClickListener(v -> binding.SpinnerTvType.showDropDown());

        binding.SpinnerTvType.setOnItemClickListener((parent, view1, position, id) -> {
            String selectedType = parent.getItemAtPosition(position).toString();
            if (selectedType.equals("Cable")) {
                deviceType = "1";
                binding.eupID.setText("Cable ID");
            } else {
                binding.eupID.setText("Line ID");
                deviceType = selectedType.equals("Overhead") ? "2" : "23";
            }
            currentLineId = null;
            if (("NSC".equalsIgnoreCase(prefManager.getEditMode())) || prefManager.getEditMode().equalsIgnoreCase("NSC_SXST") || prefManager.getEditMode().equalsIgnoreCase("SXST")) {
                getEquipment(selectedType, voltage);
            }
        });
    }

    private void getCableInfo() {
        binding.cableInfoLayout.setVisibility(View.GONE);
        binding.shimmerView.setVisibility(View.VISIBLE);
        binding.shimmerView.startShimmer();
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("DeviceNumber", deviceNumber);
        jsonObject.addProperty("DeviceType", deviceType);
        jsonObject.addProperty("UserType", prefManager.getUserType());
        if (prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
            jsonObject.addProperty("type", "ssxt");
            jsonObject.addProperty("application_id", prefManager.getApplicationID());
            jsonObject.addProperty("filename", prefManager.getFileName());
        } else if (prefManager.getEditMode().equalsIgnoreCase("SXST")) {
            jsonObject.addProperty("type", "ssxt");
            jsonObject.addProperty("id", prefManager.getApplicationID());
        } else {
            jsonObject.addProperty("CYMDBNET", prefManager.getDBName());
        }
        ApiInterface apiInterface = RetrofitClient.getClient(mainContext).create(ApiInterface.class);
        Call<Cable> call;
        if (prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")||prefManager.getEditMode().equalsIgnoreCase("SXST")){
            call = apiInterface.getSXSTCableData(jsonObject);
        } else {
            call = apiInterface.getCableData(jsonObject);
        }        call.enqueue(new Callback<Cable>() {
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
                            if (cable.getOutput().getSectionId() != null && !cable.getOutput().getSectionId().isEmpty()) {
                                binding.sectionIdEdt.setText(cable.getOutput().getSectionId());
                            } else {
                                binding.sectionIdEdt.setText("UNDEFINED");
                            }

                            if (cable.getOutput().getPhase() != null) {
                                if (cable.getOutput().getPhase() == 1) {
                                    binding.aChkBox.setChecked(true);
                                    binding.bChkBox.setChecked(false);
                                    binding.cChkBox.setChecked(false);
                                } else if (cable.getOutput().getPhase() == 2) {
                                    binding.aChkBox.setChecked(false);
                                    binding.bChkBox.setChecked(true);
                                    binding.cChkBox.setChecked(false);
                                } else if (cable.getOutput().getPhase() == 3) {
                                    binding.aChkBox.setChecked(false);
                                    binding.bChkBox.setChecked(false);
                                    binding.cChkBox.setChecked(true);
                                } else if (cable.getOutput().getPhase() == 4) {
                                    binding.aChkBox.setChecked(true);
                                    binding.bChkBox.setChecked(true);
                                    binding.cChkBox.setChecked(false);
                                } else if (cable.getOutput().getPhase() == 5) {
                                    binding.aChkBox.setChecked(true);
                                    binding.bChkBox.setChecked(false);
                                    binding.cChkBox.setChecked(true);
                                } else if (cable.getOutput().getPhase() == 6) {
                                    binding.aChkBox.setChecked(false);
                                    binding.bChkBox.setChecked(true);
                                    binding.cChkBox.setChecked(true);
                                } else {
                                    binding.aChkBox.setChecked(true);
                                    binding.bChkBox.setChecked(true);
                                    binding.cChkBox.setChecked(true);
                                }
                            }

                            if (cable.getOutput().getZoneId() != null) {
                                binding.zoneTv.setText(cable.getOutput().getZoneId().toString());
                            } else {
                                binding.zoneTv.setText("UNDEFINED");
                            }

                            if (cable.getOutput().getDeviceType() != null) {
                                if (cable.getOutput().getDeviceType() == 1) {
                                    binding.SpinnerTvType.setText("Cable", false);
                                } else if (cable.getOutput().getDeviceType() == 2) {
                                    binding.SpinnerTvType.setText("Overhead", false);
                                } else if (cable.getOutput().getDeviceType() == 23) {
                                    binding.SpinnerTvType.setText("UnbalanceOverhead", false);
                                }
                            } else {
                                binding.SpinnerTvType.setText("UNDEFINED");
                            }

                            if (cable.getOutput().getDeviceNumber() != null && !cable.getOutput().getDeviceNumber().isEmpty() && !cable.getOutput().getDeviceNumber().equals("null")) {
                                binding.deviceNumbersEdt.setText(cable.getOutput().getDeviceNumber());
                            } else {
                                binding.deviceNumbersEdt.setText("UNDEFINED");
                            }

                            ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, statusList);
                            statusAdapter.setDropDownViewResource(R.layout.custom_spinner);
                            binding.statusSpinnersBar.setAdapter(statusAdapter);
                            if (cable.getOutput().getStatus() != null) {
                                String status = "0".equals(String.valueOf(cable.getOutput().getStatus()).trim()) ? "Connected" : "Disconnected";
                                binding.statusSpinnersBar.setText(status, false);
                            } else {
                                binding.statusSpinnersBar.setText("Connected", false);
                            }

                            if (cable.getOutput().getLength() != null) {
                                binding.lengthTv.setText(cable.getOutput().getLength().toString() + " " + "M");
                            }
                            if (voltage != null) {
                                binding.voltageTv.setText(voltage);
                            }

                            if (cable.getOutput().getCableId() != null && !cable.getOutput().getCableId().isEmpty() && !cable.getOutput().getCableId().equals("null")) {
                                currentLineId = cable.getOutput().getCableId();
                                binding.cableIdSpinnerBar.setText(currentLineId, false);
                            } else {
                                currentLineId = "Undefined";
                            }

                            if (cable.getOutput().getNumberOfCableInParallel() != null) {
                                binding.nbCablePhaseTv.setText(cable.getOutput().getNumberOfCableInParallel().toString());
                            }

                            if (cable.getOutput().getOperatingTemperature() != null) {
                                binding.condTempTv.setText(cable.getOutput().getOperatingTemperature().toString() + " " + "°C");
                            }

                            if (cable.getOutput().getNominalRating() != null && !cable.getOutput().getNominalRating().toString().isEmpty()) {
                                binding.nominalRating.setText(cable.getOutput().getNominalRating().toString() + " " + "A");
                            }

                            Integer cableType = cable.getOutput().getCableType();
                            if (cableType != null) {
                                if (cableType == 0) {
                                    binding.cableTypeTv.setText("1C");
                                } else if (cableType == 1) {
                                    binding.cableTypeTv.setText("3C");
                                } else if (cableType == 2) {
                                    binding.cableTypeTv.setText("3PLEX");
                                } else if (cableType == 3) {
                                    binding.cableTypeTv.setText("4PLEX");
                                } else if (cableType == 4) {
                                    binding.cableTypeTv.setText("Undefined");
                                } else if (cableType == 5) {
                                    binding.cableTypeTv.setText("3C/G");
                                } else if (cableType == 6) {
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

                            if (cable.getOutput().getFROMNodeIdX() != null) {
                                binding.xFromNodesTv.setText(cable.getOutput().getFROMNodeIdX().toString());
                            }

                            if (cable.getOutput().getFROMNodeIdY() != null) {
                                binding.yFromNodesTv.setText(cable.getOutput().getFROMNodeIdY().toString());
                            }

                            if (cable.getOutput().getTONodeId() != null && !cable.getOutput().getTONodeId().equals("null")) {
                                binding.idToNodeTv.setText(cable.getOutput().getTONodeId());
                            }

                            if (cable.getOutput().getTONodeIdX() != null) {
                                binding.xToNodeTv.setText(cable.getOutput().getTONodeIdX().toString());
                            }

                            if (cable.getOutput().getTONodeIdY() != null) {
                                binding.yToNodesTv.setText(cable.getOutput().getTONodeIdY().toString());
                            }

                            if (cable.getOutput() != null && cable.getOutput().getToNodeId() != null && cable.getOutput().getFromNodeId() != null &&
                                    (!cable.getOutput().getToNodeId().equals("null") || !cable.getOutput().getFromNodeId().equals("null"))) {
                                binding.corTypeChk.setChecked(true);
                            } else {
                                binding.corTypeChk.setChecked(false);
                            }

                            // Notify parent of values
                            if (sectionCallBack != null) {
                                sectionCallBack.OnCableDataReceived(
                                        cable.getOutput().getSectionId() != null ? cable.getOutput().getSectionId() : "None",
                                        cable.getOutput().getPhase() != null ? String.valueOf(cable.getOutput().getPhase()) : "None",
                                        cable.getOutput().getFROMNodeId() != null ? cable.getOutput().getFROMNodeId() : "None",
                                        cable.getOutput().getFROMNodeIdX() != null ? String.valueOf(cable.getOutput().getFROMNodeIdX()) : "None",
                                        cable.getOutput().getFROMNodeIdY() != null ? String.valueOf(cable.getOutput().getFROMNodeIdY()) : "None",
                                        cable.getOutput().getTONodeId() != null ? cable.getOutput().getTONodeId() : "None",
                                        cable.getOutput().getTONodeIdX() != null ? String.valueOf(cable.getOutput().getTONodeIdX()) : "None",
                                        cable.getOutput().getTONodeIdY() != null ? String.valueOf(cable.getOutput().getTONodeIdY()) : "None",
                                        "1",
                                        cable.getOutput().getLength() != null ? String.valueOf(cable.getOutput().getLength()) : "0",
                                        cable.getOutput().getDeviceType() != null ? String.valueOf(cable.getOutput().getDeviceType()) : "None",
                                        cable.getOutput().getDeviceNumber() != null ? cable.getOutput().getDeviceNumber() : "None"
                                );
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    showErrorToast(response.message() + " - " + response.code(), mainContext.getString(R.string.error_msg));
                }
            }

            @Override
            public void onFailure(@NonNull Call<Cable> call, @NonNull Throwable t) {
                t.printStackTrace();
                binding.cableInfoLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                showErrorToast(mainContext.getString(R.string.error), mainContext.getString(R.string.error_msg));
            }
        });
    }

    private void getEquipment(String eqType, String voltage) {
        String subtype = (eqType == null || eqType.trim().isEmpty()) ? "Cable" : eqType.trim();
        String apiSubtype = "Overhead".equals(subtype) ? "OverheadLine" : subtype;
        binding.eupID.setText(subtype.equals("Cable") ? "Cable ID" : "Line ID");
        JsonObject jsonObject = new JsonObject();
        if (prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
            jsonObject.addProperty("Type", "Equipment");
            jsonObject.addProperty("Subtype", apiSubtype);
            jsonObject.addProperty("UserType", prefManager.getUserType());
            jsonObject.addProperty("application_id", prefManager.getApplicationID());
            jsonObject.addProperty("filename", prefManager.getFileName());
        } else if (prefManager.getEditMode().equalsIgnoreCase("SXST")) {
            jsonObject.addProperty("NetworkId", networkId);
            jsonObject.addProperty("Type", "Voltage");
            jsonObject.addProperty("Subtype", apiSubtype);
            jsonObject.addProperty("Voltage", voltage);
            jsonObject.addProperty("UserType", prefManager.getUserType());
            jsonObject.addProperty("UploadId", prefManager.getApplicationID());
        } else {
            jsonObject.addProperty("NetworkId", networkId);
            jsonObject.addProperty("Type", "Voltage");
            jsonObject.addProperty("Voltage", voltage);
            jsonObject.addProperty("Subtype", apiSubtype);
            jsonObject.addProperty("UserType", prefManager.getUserType());
            jsonObject.addProperty("CYMDBNET", prefManager.getDBName());
        }
        ApiInterface apiInterface = RetrofitClient.getClient(mainContext).create(ApiInterface.class);
        Call<EquipmentModel> call;
        if (prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")||prefManager.getEditMode().equalsIgnoreCase("SXST")){
            call = apiInterface.getEquipmentDataSXST(jsonObject);
        } else {
            call = apiInterface.getEquipmentData(jsonObject);
        }
        call.enqueue(new Callback<EquipmentModel>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onResponse(@NonNull Call<EquipmentModel> call, @NonNull Response<EquipmentModel> response) {
                if (response.code() == 200) {
                    try {
                        EquipmentModel equipmentModel = response.body();
                        if (equipmentModel == null) return;

                        java.util.List<String> equipmentId = null;
                        if (equipmentModel.getEquipmentId() != null && !equipmentModel.getEquipmentId().isEmpty()) {
                            equipmentId = equipmentModel.getEquipmentId();
                        } else if (equipmentModel.getAllEquipmentId() != null && equipmentModel.getAllEquipmentId().getEquipmentId() != null && !equipmentModel.getAllEquipmentId().getEquipmentId().isEmpty()) {
                            equipmentId = equipmentModel.getAllEquipmentId().getEquipmentId();
                        }

                        if (equipmentId != null && !equipmentId.isEmpty()) {
                            ArrayAdapter<String> idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, equipmentId);
                            idAdapter.setDropDownViewResource(R.layout.custom_spinner);
                            binding.cableIdSpinnerBar.setAdapter(idAdapter);
                            binding.cableIdSpinnerBar.setThreshold(0);
                            if (currentLineId != null && !currentLineId.isEmpty() && !currentLineId.equalsIgnoreCase("null") && !currentLineId.equalsIgnoreCase("Undefined")) {
                                binding.cableIdSpinnerBar.setText(currentLineId, false);
                            }
                        } else {
                            cableIdList = currentLineId != null ? new String[]{currentLineId} : new String[]{"Undefined"};
                            ArrayAdapter<String> idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, cableIdList);
                            idAdapter.setDropDownViewResource(R.layout.custom_spinner);
                            binding.cableIdSpinnerBar.setAdapter(idAdapter);
                            binding.cableIdSpinnerBar.setThreshold(0);
                            binding.cableIdSpinnerBar.setText(currentLineId != null ? currentLineId : "Undefined", false);
                            idAdapter.notifyDataSetChanged();
                        }
                    } catch (Exception e) {
                        cableIdList = currentLineId != null ? new String[]{currentLineId} : new String[]{"Undefined"};
                        ArrayAdapter<String> idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, cableIdList);
                        idAdapter.setDropDownViewResource(R.layout.custom_spinner);
                        binding.cableIdSpinnerBar.setAdapter(idAdapter);
                        binding.cableIdSpinnerBar.setThreshold(0);
                        binding.cableIdSpinnerBar.setText(currentLineId != null ? currentLineId : "Undefined", false);
                        idAdapter.notifyDataSetChanged();
                    }
                } else {
                    cableIdList = currentLineId != null ? new String[]{currentLineId} : new String[]{"Undefined"};
                    ArrayAdapter<String> idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, cableIdList);
                    idAdapter.setDropDownViewResource(R.layout.custom_spinner);
                    binding.cableIdSpinnerBar.setAdapter(idAdapter);
                    binding.cableIdSpinnerBar.setThreshold(0);
                    binding.cableIdSpinnerBar.setText(currentLineId != null ? currentLineId : "Undefined", false);
                    idAdapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onFailure(@NonNull Call<EquipmentModel> call, @NonNull Throwable t) {
                cableIdList = currentLineId != null ? new String[]{currentLineId} : new String[]{"Undefined"};
                ArrayAdapter<String> idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, cableIdList);
                idAdapter.setDropDownViewResource(R.layout.custom_spinner);
                binding.cableIdSpinnerBar.setAdapter(idAdapter);
                binding.cableIdSpinnerBar.setThreshold(0);
                binding.cableIdSpinnerBar.setText(currentLineId != null ? currentLineId : "Undefined", false);
                idAdapter.notifyDataSetChanged();
            }
        });
    }

    public void checkDetails() {
        binding.deviceNumbersEdt.setError(null);
        binding.sectionIdEdt.setError(null);
        binding.cableIdSpinnerBar.setError(null);
        binding.statusSpinnersBar.setError(null);
        boolean isCancel = false;
        View focusView = null;

        if (binding.deviceNumbersEdt.getText().toString().trim().isEmpty()) {
            binding.deviceNumbersEdt.setError("Not Required Field Empty!");
            focusView = binding.deviceNumbersEdt;
            isCancel = true;
        }

        String status = "";
        if (binding.statusSpinnersBar.getText().toString().trim().isEmpty()) {
            binding.statusSpinnersBar.setError("Please select a status!");
            focusView = binding.statusSpinnersBar;
            isCancel = true;
        } else {
            status = binding.statusSpinnersBar.getText().toString().trim();
        }

        String id = "";
        if (binding.cableIdSpinnerBar.getText().toString().trim().isEmpty()) {
            binding.cableIdSpinnerBar.setError("Please select an ID!");
            focusView = binding.cableIdSpinnerBar;
            isCancel = true;
        } else {
            id = binding.cableIdSpinnerBar.getText().toString().trim();
        }

        if (isCancel) {
            focusView.requestFocus();
        } else {
            if (dialog != null) {
                phase = dialog.getPhaseString();
            }

            if (phase == null || phase.isEmpty()) {
                if (binding.aChkBox.isChecked()) phase = "1";
                if (binding.bChkBox.isChecked()) phase = "2";
                if (binding.cChkBox.isChecked()) phase = "3";
                if (binding.aChkBox.isChecked() && binding.bChkBox.isChecked()) phase = "4";
                if (binding.aChkBox.isChecked() && binding.cChkBox.isChecked()) phase = "5";
                if (binding.bChkBox.isChecked() && binding.cChkBox.isChecked()) phase = "6";
                if (binding.aChkBox.isChecked() && binding.bChkBox.isChecked() && binding.cChkBox.isChecked()) phase = "7";
            }

            String deviceNumber = binding.deviceNumbersEdt.getText().toString().trim();
            String statusCode = status.equals("Connected") ? "0" : "1";
            String selectedType = binding.SpinnerTvType.getText().toString().trim();
            String newDeviceType = currentDeviceType;
            if (selectedType.equals("Cable")) newDeviceType = "1";
            else if (selectedType.equals("Overhead")) newDeviceType = "2";
            else if (selectedType.equals("UnbalanceOverhead")) newDeviceType = "23";
            boolean isTypeChanged = !newDeviceType.equals(currentDeviceType);
            String lengthValue = "0";
            if (binding.lengthTv.getText() != null) {
                lengthValue = binding.lengthTv.getText().toString().replace(" M", "").trim();
            }
            String cymdbnet = prefManager.getDBName() != null ? prefManager.getDBName() : "";

            final String finalId = id;
            if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(mainContext)) {
                if ("NSC".equalsIgnoreCase(prefManager.getEditMode()) || prefManager.getEditMode().equalsIgnoreCase("SXST")|| prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
                    if (isTypeChanged) {
                        updateLineType(finalId, newDeviceType, deviceNumber, cymdbnet, statusCode, binding.sectionIdEdt.getText().toString(), phase, "1", lengthValue);
                    } else {
                        updateDevice(networkId, currentDeviceType, deviceNumber, finalId, statusCode, cymdbnet);
                    }
                }
            } else {
                final Dialog netErrorDialog = new Dialog(mainContext);
                netErrorDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                netErrorDialog.setContentView(R.layout.no_internet_dialog);
                Objects.requireNonNull(netErrorDialog.getWindow()).setBackgroundDrawable(mainContext.getDrawable(R.drawable.pop_background));
                LottieAnimationView lottieAnimationView = netErrorDialog.findViewById(R.id.animation_view);
                Button retryBtn = netErrorDialog.findViewById(R.id.btnDialog);
                lottieAnimationView.playAnimation();
                retryBtn.setOnClickListener(view1 -> {
                    if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(mainContext)) {
                        if ("NSC".equalsIgnoreCase(prefManager.getEditMode()) || prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
                            updateDevice(networkId, deviceType, deviceNumber, finalId, statusCode, cymdbnet);
                        }
                        netErrorDialog.dismiss();
                    }
                });
                netErrorDialog.setCanceledOnTouchOutside(false);
                netErrorDialog.setCancelable(false);
                netErrorDialog.show();
            }
        }
    }

    private void updateDevice(String networkId, String deviceType, String deviceNumber, String id, String status, String cymdbnet) {
        // progressBarLayout.setProcessText("Updating Device...");
        // progressBarLayout.setVisibility(View.VISIBLE);
        binding.updateProgressBar.setVisibility(View.VISIBLE);
        binding.cableInfoLayout.setVisibility(View.GONE);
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
            @Override
            public void onResponse(@NonNull Call<UpdateDeviceModel> call, @NonNull Response<UpdateDeviceModel> response) {
                progressBarLayout.setVisibility(View.GONE);
                binding.updateProgressBar.setVisibility(View.GONE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.cableInfoLayout.setVisibility(View.VISIBLE);

                if (response.code() == 200) {
                    try {
                        sendTaskUpdate(apiInterface);
                        UpdateDeviceModel updateDeviceModel = response.body();
                        assert updateDeviceModel != null;
                        String message = updateDeviceModel.getResults() != null && !updateDeviceModel.getResults().isEmpty()
                                ? updateDeviceModel.getResults().get(0).getMessage()
                                : "Device updated successfully";
                        // View anchor = binding != null ? binding.getRoot() : (dialog != null ? dialog.findViewById(android.R.id.content) : null);
                        // if (anchor != null) {
                        //     Snackbar.make(anchor, message, Snackbar.LENGTH_LONG).show();
                        // }
                        // this popup is closed right below, so show the message on the map
                        ResponseDataUtils.showSnackbar(null, mainContext, message);
                        if (dialog != null) {
                            dialog.dismiss();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        View anchor = binding != null ? binding.getRoot() : (dialog != null ? dialog.findViewById(android.R.id.content) : null);
                        if (anchor != null) {
                            Snackbar.make(anchor, response.message() != null ? response.message() : mainContext.getString(R.string.error_msg), Snackbar.LENGTH_LONG).show();
                        }
                    }
                } else {
                    View anchor = binding != null ? binding.getRoot() : (dialog != null ? dialog.findViewById(android.R.id.content) : null);
                    if (anchor != null) {
                        Snackbar.make(anchor, response.message() + " - " + response.code(), Snackbar.LENGTH_LONG).show();
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<UpdateDeviceModel> call, @NonNull Throwable t) {
                progressBarLayout.setVisibility(View.GONE);
                binding.updateProgressBar.setVisibility(View.GONE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.cableInfoLayout.setVisibility(View.VISIBLE);
                View anchor = binding != null ? binding.getRoot() : (dialog != null ? dialog.findViewById(android.R.id.content) : null);
                if (anchor != null) {
                    Snackbar.make(anchor, t.getMessage() != null ? t.getMessage() : mainContext.getString(R.string.error_msg), Snackbar.LENGTH_LONG).show();
                }
            }
        });
    }

    // Sends the task, structure and labour picked in the task dialog for this line
    private void sendTaskUpdate(ApiInterface apiInterface) {
        JsonObject taskDevice = new JsonObject();
        taskDevice.addProperty("DeviceNumber", deviceNumber);
        taskDevice.addProperty("DeviceType", "Cable");
        if (!Args.addNSCTaskSelection(taskDevice, deviceNumber)) {
            return;
        }
        JsonObject sectionObj = new JsonObject();
        sectionObj.addProperty("SectionId", binding.sectionIdEdt.getText().toString().trim());
        sectionObj.addProperty("NetworkId", networkId);

        JsonArray deviceArray = new JsonArray();
        deviceArray.add(taskDevice);

        JsonObject dataItem = new JsonObject();
        dataItem.add("Section", sectionObj);
        dataItem.add("Device", deviceArray);

        JsonArray dataArray = new JsonArray();
        dataArray.add(dataItem);

        JsonObject taskObj = new JsonObject();
        taskObj.addProperty("application_id", prefManager.getApplicationID());
        taskObj.addProperty("filename", prefManager.getFileName());
        taskObj.add("Data", dataArray);

        apiInterface.getNetworkData("SXST/ssxt_NewConnectionData/", taskObj).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(@NonNull Call<JsonObject> call, @NonNull Response<JsonObject> response) {
                if (response.code() != 200) {
                    ResponseDataUtils.showSnackbar(binding != null ? binding.getRoot() : null, mainContext, "Task update failed: " + response.message() + " - " + response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
                ResponseDataUtils.showSnackbar(binding != null ? binding.getRoot() : null, mainContext, "Task update failed: " + (t.getMessage() != null ? t.getMessage() : mainContext.getString(R.string.error_msg)));
            }
        });
    }

    private void updateLineType(String eqp, String deviceType, String deviceNumber, String dbName, String status, String sectionId, String phase, String location, String length) {
        // progressBarLayout.setProcessText("Updating Line Type...");
        // progressBarLayout.setVisibility(View.VISIBLE);
        binding.updateProgressBar.setVisibility(View.VISIBLE);
        binding.cableInfoLayout.setVisibility(View.GONE);
        binding.shimmerView.setVisibility(View.VISIBLE);
        binding.shimmerView.startShimmer();

        JsonObject jsonObject1 = new JsonObject();
        jsonObject1.addProperty("is_switch", true);
        jsonObject1.addProperty("NetworkId", networkId);
        jsonObject1.addProperty("DeviceNumber", deviceNumber);
        jsonObject1.addProperty("DeviceType", deviceType);

        if (prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
            jsonObject1.addProperty("EquipmentID", eqp);
            jsonObject1.addProperty("Status", status);
            jsonObject1.addProperty("ClosedPhase", phase);
        } else {
            jsonObject1.addProperty("Username", prefManager.getUserName());
            jsonObject1.addProperty("SectionID", sectionId);
            jsonObject1.addProperty("Phase", phase);
            jsonObject1.addProperty("Location", location);
            try {
                jsonObject1.addProperty("Status", Integer.parseInt(status));
            } catch (Exception e) {
                jsonObject1.addProperty("Status", status);
            }
            try {
                jsonObject1.addProperty("Length", Double.parseDouble(length));
            } catch (Exception e) {
                jsonObject1.addProperty("Length", length);
            }
            jsonObject1.addProperty("CYMDBNET", dbName);
            jsonObject1.addProperty("ID", eqp);
        }

        JsonArray jsonArray1 = new JsonArray();
        jsonArray1.add(jsonObject1);
        JsonObject jsonObject2 = new JsonObject();
        jsonObject2.add("Data", jsonArray1);

        if (prefManager.getEditMode().equalsIgnoreCase("SXST")) {
            jsonObject2.addProperty("id", prefManager.getApplicationID());
        } else if (prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
            jsonObject2.addProperty("application_id", prefManager.getApplicationID());
            jsonObject2.addProperty("filename", prefManager.getFileName());
        }

        Retrofit retrofit = RetrofitClient.getClient(mainContext);
        ApiInterface apiInterface = retrofit.create(ApiInterface.class);
        Call<UpdateDeviceModel> call;
        if (prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")||prefManager.getEditMode().equalsIgnoreCase("SXST")){
            call = apiInterface.getSXSTDeviceUpdate(jsonObject2);
        } else {
            call = apiInterface.deviceUpdate(jsonObject2);
        }
        call.enqueue(new Callback<UpdateDeviceModel>() {
            @Override
            public void onResponse(@NonNull Call<UpdateDeviceModel> call, @NonNull Response<UpdateDeviceModel> response) {
                progressBarLayout.setVisibility(View.GONE);
                binding.updateProgressBar.setVisibility(View.GONE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.cableInfoLayout.setVisibility(View.VISIBLE);

                if (response.code() == 200) {
                    try {
                        UpdateDeviceModel updateModel = response.body();
                        String message = "Device switched successfully";
                        if (updateModel != null && updateModel.getResults() != null && !updateModel.getResults().isEmpty()) {
                            message = updateModel.getResults().get(0).getMessage();
                        }
                        String newDeviceNumberValue = deviceNumber;
                        if (updateModel != null && updateModel.getOutput() != null) {
                            for (java.util.Map.Entry<String, JsonElement> entry : updateModel.getOutput().entrySet()) {
                                JsonObject featureCollection = entry.getValue().getAsJsonObject();
                                if (featureCollection.has("features") && featureCollection.getAsJsonArray("features").size() > 0) {
                                    JsonObject properties = featureCollection.getAsJsonArray("features").get(0).getAsJsonObject().getAsJsonObject("properties");
                                    if (properties != null && properties.has("DeviceNumber")) {
                                        newDeviceNumberValue = properties.get("DeviceNumber").getAsString();
                                    }
                                    break;
                                }
                            }
                        }
                        final String newDeviceNumber = newDeviceNumberValue;
                        if (mainContext instanceof MapActivity) {
                            ((MapActivity) mainContext).getUpdateLineType(currentDeviceType, deviceType, deviceNumber, newDeviceNumber, networkId, sectionId, eqp, length, voltage);
                        }
                        Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_LONG).show();
                        if (dialog != null) {
                            dialog.dismiss();
                        }
                    } catch (Exception e) {
                        Log.d("Exception", String.valueOf(e.getMessage()));
                    }
                } else {
                    View anchor = binding != null ? binding.getRoot() : (dialog != null ? dialog.findViewById(android.R.id.content) : null);
                    if (anchor != null) {
                        Snackbar.make(anchor, response.message() + " - " + response.code(), Snackbar.LENGTH_LONG).show();
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<UpdateDeviceModel> call, @NonNull Throwable t) {
                progressBarLayout.setVisibility(View.GONE);
                binding.updateProgressBar.setVisibility(View.GONE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.cableInfoLayout.setVisibility(View.VISIBLE);
                View anchor = binding != null ? binding.getRoot() : (dialog != null ? dialog.findViewById(android.R.id.content) : null);
                if (anchor != null) {
                    Snackbar.make(anchor, t.getMessage() != null ? t.getMessage() : mainContext.getString(R.string.error_msg), Snackbar.LENGTH_LONG).show();
                }
            }
        });
    }

    @SuppressLint("SetTextI18n")
    private void showErrorToast(String headerText, String descriptionText) {
        @SuppressLint("InflateParams")
        View layout = LayoutInflater.from(mainContext).inflate(R.layout.toast_layout, null);
        TextView okBtn = layout.findViewById(R.id.okBtn);
        TextView header = layout.findViewById(R.id.headerTv);
        TextView description = layout.findViewById(R.id.descripTv);
        header.setText(headerText);
        description.setText(descriptionText);
        okBtn.setOnClickListener(v -> {});
        Toast toast = new Toast(mainContext);
        toast.setGravity(Gravity.FILL_HORIZONTAL | Gravity.BOTTOM, 0, 0);
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setView(layout);
        toast.show();
    }

}
