package com.techlabs.apdcl.view.LayerInfo.fragments;

import com.techlabs.apdcl.Utils.ProgressBarLayout;
import com.techlabs.apdcl.view.LayerInfo.LineInfo.UnbalanceMoreInfoDialog;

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
import com.techlabs.apdcl.Utils.ResponseDataUtils;
import com.techlabs.apdcl.Utils.SectionCallBack;
import com.techlabs.apdcl.databinding.UnbalanceinfoLayoutBinding;
import com.techlabs.apdcl.models.EquipmentModel;
import com.techlabs.apdcl.models.Line.Unbalanced;
import com.techlabs.apdcl.models.del.UpdateDeviceModel;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;
import com.techlabs.apdcl.view.activity.MapActivity;
import com.techlabs.apdcl.view.newConnection.TaskDialogHelper;

import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class UnbalanceFragment extends Fragment {

    private Context mainContext;
    private UnbalanceMoreInfoDialog dialog;
    private UnbalanceinfoLayoutBinding binding;
    private PrefManager prefManager;
    private SectionCallBack sectionCallBack;
    private String[] statusList = {"Connected", "Disconnected"};
    private String[] typeList = {"Cable", "Overhead", "OverheadLineUnbalanced"};
    private String phase;
    private String networkId;
    private String voltage;
    private String deviceNumber;
    private String deviceType;
    private String[] unBalanceIdList;
    private String currentLineId;
    private String currentDeviceType;

    private ProgressBarLayout progressBarLayout;
    private boolean readOnly;

    public UnbalanceFragment(Context context, UnbalanceMoreInfoDialog dialog, String networkId, String voltage, String deviceNumber, String deviceType, boolean readOnly) {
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
        binding = UnbalanceinfoLayoutBinding.inflate(inflater, container, false);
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
            binding.addTaskBtn.setOnClickListener(v -> TaskDialogHelper.showTaskDialog(mainContext, prefManager, "UnbalanceOverhead", deviceNumber));
        }
        progressBarLayout = binding.progressBarLayout;
        progressBarLayout.startAnimation(200);
        progressBarLayout.setVisibility(View.GONE);

        binding.btnLayout.setBackground(mainContext.getDrawable(R.drawable.background_layout));
        binding.nodesTvBtn.setBackground(mainContext.getDrawable(R.drawable.background_layout));
        binding.nodesTvBtn.setTextColor(mainContext.getColor(R.color.white));
        binding.unbalanceInfoLayout.setVisibility(View.VISIBLE);
        binding.nodeInfoLayout.setVisibility(View.GONE);

        if (!readOnly && (prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST"))) {
            binding.headerLayout.setVisibility(View.GONE);
            binding.sectionTv.setVisibility(View.GONE);
            binding.phase.setVisibility(View.GONE);
            binding.v1.setVisibility(View.GONE);
            View parentSection = (View) binding.sectionTv.getParent();
            if (parentSection != null) {
                parentSection.setVisibility(View.GONE);
            }
            binding.aPhase.setVisibility(View.GONE);
            binding.bPhase.setVisibility(View.GONE);
            binding.cPhase.setVisibility(View.GONE);
            View parentPhase = (View) binding.aPhase.getParent();
            if (parentPhase != null) {
                parentPhase.setVisibility(View.GONE);
            }
            binding.editUnbalnceLayout.setVisibility(View.GONE);
        } else {
            binding.headerLayout.setVisibility(View.VISIBLE);
            binding.sectionTv.setVisibility(View.VISIBLE);
            View parentSection = (View) binding.sectionTv.getParent();
            if (parentSection != null) {
                parentSection.setVisibility(View.VISIBLE);
            }
            binding.aPhase.setVisibility(View.VISIBLE);
            binding.bPhase.setVisibility(View.VISIBLE);
            binding.cPhase.setVisibility(View.VISIBLE);
            View parentPhase = (View) binding.aPhase.getParent();
            if (parentPhase != null) {
                parentPhase.setVisibility(View.VISIBLE);
            }
            binding.aPhase.setClickable(true);
            binding.bPhase.setClickable(true);
            binding.cPhase.setClickable(true);

            if ("NSC".equalsIgnoreCase(prefManager.getEditMode())) {
                binding.editUnbalnceLayout.setVisibility(View.VISIBLE);
            } else {
                binding.editUnbalnceLayout.setVisibility(View.GONE);
            }

            binding.imgClose.setOnClickListener(v -> {
                if (dialog != null) {
                    dialog.dismiss();
                }
            });
        }

        if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(mainContext)) {
            getUnbalancedInfo();
            if (("NSC".equalsIgnoreCase(prefManager.getEditMode())) || prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
                getEquipment("UnbalanceOverhead", voltage);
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
                    if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(mainContext)) {
                        getUnbalancedInfo();
                        errorDialog.dismiss();
                    }
                }
            });
            errorDialog.setCanceledOnTouchOutside(false);
            errorDialog.setCancelable(false);
            errorDialog.show();
        }

        binding.unbalanceTvBtn.setOnClickListener(v -> {
            binding.nodeInfoLayout.setVisibility(View.GONE);
            binding.unbalanceInfoLayout.setVisibility(View.VISIBLE);
            binding.unbalanceTvBtn.setBackground(mainContext.getDrawable(R.drawable.pop_btn_background));
            binding.unbalanceTvBtn.setTextColor(mainContext.getColor(R.color.black));
            binding.nodesTvBtn.setBackground(mainContext.getDrawable(R.drawable.background_layout));
            binding.nodesTvBtn.setTextColor(mainContext.getColor(R.color.white));
        });

        binding.nodesTvBtn.setOnClickListener(v -> {
            binding.unbalanceInfoLayout.setVisibility(View.GONE);
            binding.nodeInfoLayout.setVisibility(View.VISIBLE);
            binding.unbalanceTvBtn.setBackground(mainContext.getDrawable(R.drawable.background_layout));
            binding.unbalanceTvBtn.setTextColor(mainContext.getColor(R.color.white));
            binding.nodesTvBtn.setBackground(mainContext.getDrawable(R.drawable.pop_btn_background));
            binding.nodesTvBtn.setTextColor(mainContext.getColor(R.color.black));
        });

        if (("NSC".equalsIgnoreCase(prefManager.getEditMode())) || prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
            binding.typeSpinnertv.setEnabled(true);
            binding.statusTv.setEnabled(true);
            binding.unbalanceLineIdTv.setEnabled(true);
        } else {
            binding.typeSpinnertv.setEnabled(false);
            binding.statusTv.setEnabled(false);
            binding.unbalanceLineIdTv.setEnabled(false);
        }

        binding.statusTv.setThreshold(0);
        binding.statusTv.setOnClickListener(v -> binding.statusTv.showDropDown());
        binding.unbalanceLineIdTv.setThreshold(0);
        binding.unbalanceLineIdTv.setOnClickListener(v -> binding.unbalanceLineIdTv.showDropDown());
        binding.unbalanceLineIdTv.setOnItemClickListener((parent, view1, position, id1) -> {
            currentLineId = parent.getItemAtPosition(position).toString();
        });

        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, typeList);
        typeAdapter.setDropDownViewResource(R.layout.custom_spinner);
        binding.typeSpinnertv.setAdapter(typeAdapter);
        binding.typeSpinnertv.setThreshold(0);

        String initialType = "UnbalanceOverhead";
        if ("1".equals(deviceType)) {
            initialType = "Cable";
        } else if ("2".equals(deviceType)) {
            initialType = "Overhead";
        }
        binding.typeSpinnertv.setText(initialType, false);
        binding.typeSpinnertv.setOnClickListener(v -> binding.typeSpinnertv.showDropDown());

        binding.typeSpinnertv.setOnItemClickListener((parent, view1, position, id) -> {
            String selectedType = parent.getItemAtPosition(position).toString();
            if (selectedType.equals("Cable")) {
                deviceType = "1";
                binding.unbalanceIdTv.setText("Cable ID");
            } else {
                binding.unbalanceIdTv.setText("Line ID");
                deviceType = selectedType.equals("Overhead") ? "2" : "23";
            }
            currentLineId = null;
            if (("NSC".equalsIgnoreCase(prefManager.getEditMode())) || prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
                getEquipment(selectedType, voltage);
            }
        });

        binding.okbtns.setOnClickListener(v -> {
            checkDetails();
        });

        binding.canclebtns.setOnClickListener(v -> {
            if (dialog != null) {
                dialog.dismiss();
            }
        });
    }

    private void getUnbalancedInfo() {
        binding.unbalanceInfoLayout.setVisibility(View.GONE);
        binding.shimmerView.startShimmer();
        binding.shimmerView.setVisibility(View.VISIBLE);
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
        Call<Unbalanced> call;
        if (prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")){
            call = apiInterface.getSXSTUnbalancedData(jsonObject);
        } else {
            call = apiInterface.getUnbalancedData(jsonObject);
        }
        call.enqueue(new Callback<Unbalanced>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onResponse(@NonNull Call<Unbalanced> call, @NonNull Response<Unbalanced> response) {
                binding.unbalanceInfoLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                if (response.code() == 200) {
                    try {
                        Unbalanced unbalanced = response.body();
                        assert unbalanced != null;
                        if (unbalanced.getOutput() != null) {
                            if (unbalanced.getOutput().getSectionId() != null && !unbalanced.getOutput().getSectionId().isEmpty()) {
                                binding.sectionTv.setText(unbalanced.getOutput().getSectionId());
                            }

                            if (unbalanced.getOutput().getPhase() != null) {
                                if (unbalanced.getOutput().getPhase() == 1) {
                                    binding.aPhase.setChecked(true);
                                    binding.bPhase.setChecked(false);
                                    binding.cPhase.setChecked(false);
                                } else if (unbalanced.getOutput().getPhase() == 2) {
                                    binding.aPhase.setChecked(false);
                                    binding.bPhase.setChecked(true);
                                    binding.cPhase.setChecked(false);
                                } else if (unbalanced.getOutput().getPhase() == 3) {
                                    binding.aPhase.setChecked(false);
                                    binding.bPhase.setChecked(false);
                                    binding.cPhase.setChecked(true);
                                } else if (unbalanced.getOutput().getPhase() == 4) {
                                    binding.aPhase.setChecked(true);
                                    binding.bPhase.setChecked(true);
                                    binding.cPhase.setChecked(false);
                                } else if (unbalanced.getOutput().getPhase() == 5) {
                                    binding.aPhase.setChecked(true);
                                    binding.bPhase.setChecked(false);
                                    binding.cPhase.setChecked(true);
                                } else if (unbalanced.getOutput().getPhase() == 6) {
                                    binding.aPhase.setChecked(false);
                                    binding.bPhase.setChecked(true);
                                    binding.cPhase.setChecked(true);
                                } else {
                                    binding.aPhase.setChecked(true);
                                    binding.bPhase.setChecked(true);
                                    binding.cPhase.setChecked(true);
                                }
                            }

                            if (unbalanced.getOutput().getZoneId() != null) {
                                binding.zoneTv.setText(unbalanced.getOutput().getZoneId().toString());
                            }

                            if (unbalanced.getOutput().getDeviceNumber() != null && !unbalanced.getOutput().getDeviceNumber().isEmpty() && !unbalanced.getOutput().getDeviceNumber().equals("null")) {
                                binding.deviceNumberTv.setText(unbalanced.getOutput().getDeviceNumber());
                            }

                            if (unbalanced.getOutput().getDeviceType() != null) {
                                if (unbalanced.getOutput().getDeviceType() == 1) {
                                    binding.typeSpinnertv.setText("Cable", false);
                                } else if (unbalanced.getOutput().getDeviceType() == 2) {
                                    binding.typeSpinnertv.setText("Overhead", false);
                                } else if (unbalanced.getOutput().getDeviceType() == 23) {
                                    binding.typeSpinnertv.setText("UnbalanceOverhead", false);
                                }
                            } else {
                                binding.typeSpinnertv.setText("UNDEFINED");
                            }

                            ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, statusList);
                            statusAdapter.setDropDownViewResource(R.layout.custom_spinner);
                            binding.statusTv.setAdapter(statusAdapter);
                            if (unbalanced.getOutput().getStatus() != null) {
                                String status = "0".equals(String.valueOf(unbalanced.getOutput().getStatus()).trim()) ? "Connected" : "Disconnected";
                                binding.statusTv.setText(status, false);
                            } else {
                                binding.statusTv.setText("Connected", false);
                            }

                            if (unbalanced.getOutput().getLength() != null) {
                                binding.lengthTv.setText(unbalanced.getOutput().getLength().toString() + " " + "m");
                            }

                            /*String retrievedLineId = null;
                            if (unbalanced.getOutput().getLineId() != null && !unbalanced.getOutput().getLineId().isEmpty() && !unbalanced.getOutput().getLineId().equals("null")) {
                                retrievedLineId = unbalanced.getOutput().getLineId();
                            } else if (unbalanced.getOutput().getEquipmentId() != null && !unbalanced.getOutput().getEquipmentId().isEmpty() && !unbalanced.getOutput().getEquipmentId().equals("null")) {
                                retrievedLineId = unbalanced.getOutput().getEquipmentId();
                            }

                            if (retrievedLineId != null) {
                                currentLineId = retrievedLineId;
                                binding.unbalanceLineIdTv.setText(retrievedLineId, false);
                            } else {
                                currentLineId = "DEFAULT";
                            }*/
                            if (unbalanced.getOutput().getLineId() != null && !unbalanced.getOutput().getLineId().isEmpty() && !unbalanced.getOutput().getLineId().equals("null")) {
                                currentLineId = unbalanced.getOutput().getLineId();
                                binding.unbalanceLineIdTv.setText(currentLineId, false);
                            } else {
                                currentLineId = "Undefined";
                            }

                            if (unbalanced.getOutput().getFromNodeId() != null && !unbalanced.getOutput().getFromNodeId().equals("null")) {
                                binding.idFromNodesTv.setText(unbalanced.getOutput().getFromNodeId());
                            }

                            if (unbalanced.getOutput().getFromNodeX() != null) {
                                binding.xFromNodesTv.setText(unbalanced.getOutput().getFromNodeX().toString());
                            }

                            if (unbalanced.getOutput().getFromNodeY() != null) {
                                binding.yFromNodesTv.setText(unbalanced.getOutput().getFromNodeY().toString());
                            }

                            if (unbalanced.getOutput().getToNodeId() != null && !unbalanced.getOutput().getToNodeId().equals("null")) {
                                binding.idToNodeTv.setText(unbalanced.getOutput().getToNodeId());
                            }

                            if (unbalanced.getOutput().getToNodeX() != null) {
                                binding.xToNodeTv.setText(unbalanced.getOutput().getToNodeX().toString());
                            }

                            if (unbalanced.getOutput().getToNodeY() != null) {
                                binding.yToNodesTv.setText(unbalanced.getOutput().getToNodeY().toString());
                            }

                            if (unbalanced.getOutput() != null && unbalanced.getOutput().getToNodeId() != null && unbalanced.getOutput().getFromNodeId() != null &&
                                    (!unbalanced.getOutput().getToNodeId().equals("null") || !unbalanced.getOutput().getFromNodeId().equals("null"))) {
                                binding.corTypeChk.setChecked(true);
                            } else {
                                binding.corTypeChk.setChecked(false);
                            }

                            // Notify parent
                            if (sectionCallBack != null) {
                                sectionCallBack.OnCableDataReceived(
                                        unbalanced.getOutput().getSectionId() != null ? unbalanced.getOutput().getSectionId() : "None",
                                        unbalanced.getOutput().getPhase() != null ? String.valueOf(unbalanced.getOutput().getPhase()) : "None",
                                        unbalanced.getOutput().getFromNodeId() != null ? unbalanced.getOutput().getFromNodeId() : "None",
                                        unbalanced.getOutput().getFromNodeX() != null ? String.valueOf(unbalanced.getOutput().getFromNodeX()) : "None",
                                        unbalanced.getOutput().getFromNodeY() != null ? String.valueOf(unbalanced.getOutput().getFromNodeY()) : "None",
                                        unbalanced.getOutput().getToNodeId() != null ? unbalanced.getOutput().getToNodeId() : "None",
                                        unbalanced.getOutput().getToNodeX() != null ? String.valueOf(unbalanced.getOutput().getToNodeX()) : "None",
                                        unbalanced.getOutput().getToNodeY() != null ? String.valueOf(unbalanced.getOutput().getToNodeY()) : "None",
                                        "1",
                                        unbalanced.getOutput().getLength() != null ? String.valueOf(unbalanced.getOutput().getLength()) : "0",
                                        unbalanced.getOutput().getDeviceType() != null ? String.valueOf(unbalanced.getOutput().getDeviceType()) : "None",
                                        unbalanced.getOutput().getDeviceNumber() != null ? unbalanced.getOutput().getDeviceNumber() : "None"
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
            public void onFailure(@NonNull Call<Unbalanced> call, @NonNull Throwable t) {
                binding.unbalanceInfoLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                showErrorToast(mainContext.getString(R.string.error), mainContext.getString(R.string.error_msg));
            }
        });
    }

    private void getEquipment(String eqType, String voltage) {
        String subtype = (eqType == null || eqType.trim().isEmpty()) ? "UnbalanceOverhead" : eqType.trim();
        if ("OverheadLineUnbalanced".equals(subtype)) {
            subtype = "UnbalanceOverhead";
        }
        String apiSubtype = "Overhead".equals(subtype) ? "OverheadLine" : subtype;
        binding.unbalanceIdTv.setText("Cable".equals(subtype) ? "Cable Id" : "Line Id");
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
                            binding.unbalanceLineIdTv.setAdapter(idAdapter);
                            binding.unbalanceLineIdTv.setThreshold(0);
                            if (currentLineId != null && !currentLineId.isEmpty() && !currentLineId.equalsIgnoreCase("null") && !currentLineId.equalsIgnoreCase("DEFAULT") && !currentLineId.equalsIgnoreCase("Undefined")) {
                                binding.unbalanceLineIdTv.setText(currentLineId, false);
                            }
                        } else {
                            unBalanceIdList = currentLineId != null ? new String[]{currentLineId} : new String[]{"DEFAULT"};
                            ArrayAdapter<String> idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, unBalanceIdList);
                            idAdapter.setDropDownViewResource(R.layout.custom_spinner);
                            binding.unbalanceLineIdTv.setAdapter(idAdapter);
                            binding.unbalanceLineIdTv.setText(currentLineId != null ? currentLineId : "DEFAULT", false);
                            idAdapter.notifyDataSetChanged();
                        }
                    } catch (Exception e) {
                        unBalanceIdList = currentLineId != null ? new String[]{currentLineId} : new String[]{"DEFAULT"};
                        ArrayAdapter<String> idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, unBalanceIdList);
                        idAdapter.setDropDownViewResource(R.layout.custom_spinner);
                        binding.unbalanceLineIdTv.setAdapter(idAdapter);
                        binding.unbalanceLineIdTv.setText(currentLineId != null ? currentLineId : "DEFAULT", false);
                        idAdapter.notifyDataSetChanged();
                    }
                } else {
                    unBalanceIdList = currentLineId != null ? new String[]{currentLineId} : new String[]{"DEFAULT"};
                    ArrayAdapter<String> idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, unBalanceIdList);
                    idAdapter.setDropDownViewResource(R.layout.custom_spinner);
                    binding.unbalanceLineIdTv.setAdapter(idAdapter);
                    binding.unbalanceLineIdTv.setText(currentLineId != null ? currentLineId : "DEFAULT", false);
                    idAdapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onFailure(@NonNull Call<EquipmentModel> call, @NonNull Throwable t) {
                unBalanceIdList = currentLineId != null ? new String[]{currentLineId} : new String[]{"DEFAULT"};
                ArrayAdapter<String> idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, unBalanceIdList);
                idAdapter.setDropDownViewResource(R.layout.custom_spinner);
                binding.unbalanceLineIdTv.setAdapter(idAdapter);
                binding.unbalanceLineIdTv.setText(currentLineId != null ? currentLineId : "DEFAULT", false);
                idAdapter.notifyDataSetChanged();
            }
        });
    }

    public void checkDetails() {
        binding.deviceNumberTv.setError(null);
        binding.sectionTv.setError(null);
        binding.statusTv.setError(null);
        binding.unbalanceLineIdTv.setError(null);
        boolean isCancel = false;
        View focusView = null;

        if (binding.deviceNumberTv.getText().toString().trim().isEmpty()) {
            binding.deviceNumberTv.setError("Device Number cannot be empty!");
            focusView = binding.deviceNumberTv;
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
        }

        String id = "";
        if (binding.unbalanceLineIdTv.getText().toString().trim().isEmpty()) {
            binding.unbalanceLineIdTv.setError("Please select an ID!");
            focusView = binding.unbalanceLineIdTv;
            isCancel = true;
        } else {
            id = binding.unbalanceLineIdTv.getText().toString().trim();
        }

        if (isCancel) {
            focusView.requestFocus();
        } else {
            if (dialog != null) {
                phase = dialog.getPhaseString();
            }

            if (phase == null || phase.isEmpty()) {
                if (binding.aPhase.isChecked()) phase = "1";
                if (binding.bPhase.isChecked()) phase = "2";
                if (binding.cPhase.isChecked()) phase = "3";
                if (binding.aPhase.isChecked() && binding.bPhase.isChecked()) phase = "4";
                if (binding.aPhase.isChecked() && binding.cPhase.isChecked()) phase = "5";
                if (binding.bPhase.isChecked() && binding.cPhase.isChecked()) phase = "6";
                if (binding.aPhase.isChecked() && binding.bPhase.isChecked() && binding.cPhase.isChecked()) phase = "7";
            }

            String deviceNumber = binding.deviceNumberTv.getText().toString().trim();
            String statusCode = status.equals("Connected") ? "0" : "1";
            String selectedType = binding.typeSpinnertv.getText().toString().trim();
            String newDeviceType = currentDeviceType;
            if (selectedType.equals("Cable")) newDeviceType = "1";
            else if (selectedType.equals("Overhead")) newDeviceType = "2";
            else if (selectedType.equals("OverheadLineUnbalanced")) newDeviceType = "23";
            boolean isTypeChanged = !newDeviceType.equals(currentDeviceType);
            String lengthValue = "0";
            if (binding.lengthTv.getText() != null) {
                lengthValue = binding.lengthTv.getText().toString().replace(" m", "").trim();
            }
            String cymdbnet = prefManager.getDBName() != null ? prefManager.getDBName() : "";

            final String finalNewDeviceType = newDeviceType;
            final String finalLengthValue = lengthValue;
            final String finalId = id;
            if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(mainContext)) {
                if ("NSC".equalsIgnoreCase(prefManager.getEditMode()) || prefManager.getEditMode().equalsIgnoreCase("SXST")||prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
                    if (isTypeChanged) {
                        updateLineType(finalId, finalNewDeviceType, deviceNumber, cymdbnet, statusCode, binding.sectionTv.getText().toString(), "1", "1", finalLengthValue);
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
                            if (isTypeChanged) {
                                updateLineType(finalId, finalNewDeviceType, deviceNumber, cymdbnet, statusCode, binding.sectionTv.getText().toString(), "1", "1", finalLengthValue);
                            } else {
                                updateDevice(networkId, currentDeviceType, deviceNumber, finalId, statusCode, cymdbnet);
                            }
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
        progressBarLayout.setProcessText("Updating Device...");
        progressBarLayout.setVisibility(View.VISIBLE);
        binding.unbalanceInfoLayout.setVisibility(View.GONE);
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
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.unbalanceInfoLayout.setVisibility(View.VISIBLE);

                if (response.code() == 200) {
                    try {
                        sendTaskUpdate(apiInterface);
                        UpdateDeviceModel updateDeviceModel = response.body();
                        assert updateDeviceModel != null;
                        String message = updateDeviceModel.getResults() != null && !updateDeviceModel.getResults().isEmpty()
                                ? updateDeviceModel.getResults().get(0).getMessage()
                                : "Device updated successfully";
                        View anchor = binding != null ? binding.getRoot() : (dialog != null ? dialog.findViewById(android.R.id.content) : null);
                        if (anchor != null) {
                            Snackbar.make(anchor, message, Snackbar.LENGTH_LONG).show();
                        }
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
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.unbalanceInfoLayout.setVisibility(View.VISIBLE);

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
        taskDevice.addProperty("DeviceType", "UnbalanceOverhead");
        if (!Args.addNSCTaskSelection(taskDevice, deviceNumber)) {
            return;
        }
        JsonObject sectionObj = new JsonObject();
        sectionObj.addProperty("SectionId", binding.sectionTv.getText().toString().trim());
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
                    Toast.makeText(mainContext, "Task update failed: " + response.message() + " - " + response.code(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
                Toast.makeText(mainContext, "Task update failed: " + (t.getMessage() != null ? t.getMessage() : mainContext.getString(R.string.error_msg)), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void updateLineType(String eqp, String deviceType, String deviceNumber, String dbName, String status, String sectionId, String phase, String location, String length) {
        progressBarLayout.setProcessText("Updating Line Type...");
        progressBarLayout.setVisibility(View.VISIBLE);
        binding.unbalanceInfoLayout.setVisibility(View.GONE);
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
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.unbalanceInfoLayout.setVisibility(View.VISIBLE);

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
                        View anchor = binding != null ? binding.getRoot() : (dialog != null ? dialog.findViewById(android.R.id.content) : null);
                        if (anchor != null) {
                            Snackbar.make(anchor, message, Snackbar.LENGTH_LONG).show();
                        }
                        if (dialog != null) {
                            dialog.dismiss();
                        }
                    } catch (Exception e) {
                        Log.d("Exception", e.getMessage());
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
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.unbalanceInfoLayout.setVisibility(View.VISIBLE);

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
