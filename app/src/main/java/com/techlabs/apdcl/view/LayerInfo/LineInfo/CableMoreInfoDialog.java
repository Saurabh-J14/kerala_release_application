package com.techlabs.apdcl.view.LayerInfo.LineInfo;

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
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.Utils.ResponseDataUtils;
import com.techlabs.apdcl.Utils.custom.ErrorPdfLogger;
import com.techlabs.apdcl.databinding.CableInfoDialogLayoutBinding;
import com.techlabs.apdcl.models.EquipmentModel;
import com.techlabs.apdcl.models.Line.Cable;
import com.techlabs.apdcl.models.del.UpdateDeviceModel;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;
import com.techlabs.apdcl.view.activity.MapActivity;

import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class CableMoreInfoDialog extends Dialog {
    private Context mainContext;
    private CableInfoDialogLayoutBinding binding;
    private PrefManager prefManager;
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
    private boolean isSxstDevice;
    private String sxstId;

    public CableMoreInfoDialog(@NonNull Context context, String networkId, String voltage, String deviceNumber, String deviceType, boolean isSxstDevice, String sxstId) {
        super(context);
        this.mainContext = context;
        this.networkId = networkId;
        this.voltage = voltage;
        this.deviceNumber = deviceNumber;
        this.deviceType = deviceType;
        this.currentDeviceType = deviceType;
        this.isSxstDevice = isSxstDevice;
        this.sxstId = sxstId;
    }

    @SuppressLint({"UseCompatLoadingForDrawables", "SetTextI18n", "ClickableViewAccessibility"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = CableInfoDialogLayoutBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        View MainLayoutBackGround = Objects.requireNonNull(getWindow()).getDecorView().getRootView();
        MainLayoutBackGround.setBackground(getContext().getDrawable(R.drawable.pop_background));

        prefManager = new PrefManager(mainContext);

        binding.btnLayout.setBackground(getContext().getDrawable(R.drawable.background_layout));
        binding.nodeBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
        binding.nodeBtn.setTextColor(getContext().getColor(R.color.white));
        binding.cableInfoLayout.setVisibility(View.VISIBLE);
        binding.overheadInfoLayout.setVisibility(View.GONE);
        binding.headerTitle.setText("Cable");

        binding.imgClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });

        if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(getContext())) {
            getCableInfo();
            if ((prefManager.getUserType() != null && prefManager.getUserType().contains("Edit")) || isSxstDevice) {
                getEquipment("Cable", voltage);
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
                    getCableInfo();
                }
            });
            dialog.setCanceledOnTouchOutside(false);
            dialog.setCancelable(false);
            dialog.show();
        }

        binding.cableBtn.setOnClickListener(view -> {
            binding.nodeInfoLayout.setVisibility(View.GONE);
            binding.cableInfoLayout.setVisibility(View.VISIBLE);
            binding.cableBtn.setBackground(getContext().getDrawable(R.drawable.pop_btn_background));
            binding.cableBtn.setTextColor(getContext().getColor(R.color.black));
            binding.nodeBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
            binding.nodeBtn.setTextColor(getContext().getColor(R.color.white));
            binding.headerTitle.setText("Cable");
        });

        binding.nodeBtn.setOnClickListener(view -> {
            binding.cableInfoLayout.setVisibility(View.GONE);
            binding.nodeInfoLayout.setVisibility(View.VISIBLE);
            binding.cableBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
            binding.cableBtn.setTextColor(getContext().getColor(R.color.white));
            binding.nodeBtn.setBackground(getContext().getDrawable(R.drawable.pop_btn_background));
            binding.nodeBtn.setTextColor(getContext().getColor(R.color.black));
            binding.headerTitle.setText("Node");
        });

        if (prefManager.getUserType().contains("Edit") || isSxstDevice) {
            binding.editBtnLayout.setVisibility(View.VISIBLE);
            binding.aChkBox.setClickable(true);
            binding.bChkBox.setClickable(true);
            binding.cChkBox.setClickable(true);
            binding.SpinnerTvType.setEnabled(true);
            binding.statusSpinnersBar.setEnabled(true);
            binding.cableIdSpinnerBar.setEnabled(true);
        } else {
            binding.editBtnLayout.setVisibility(View.GONE);
            binding.aChkBox.setClickable(false);
            binding.bChkBox.setClickable(false);
            binding.cChkBox.setClickable(false);
            binding.SpinnerTvType.setEnabled(false);
            binding.statusSpinnersBar.setEnabled(false);
            binding.cableIdSpinnerBar.setEnabled(false);
        }

        binding.okbtns.setOnClickListener(v -> {
            checkDetails();
        });

        binding.canclebtns.setOnClickListener(v -> dismiss());

        binding.statusSpinnersBar.setThreshold(0);
        binding.statusSpinnersBar.setOnClickListener(v -> binding.statusSpinnersBar.showDropDown());
        binding.cableIdSpinnerBar.setOnClickListener(v -> binding.cableIdSpinnerBar.showDropDown());
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, typeList);
        typeAdapter.setDropDownViewResource(R.layout.custom_spinner);
        binding.SpinnerTvType.setAdapter(typeAdapter);
        binding.SpinnerTvType.setOnClickListener(v -> binding.SpinnerTvType.showDropDown());

        binding.SpinnerTvType.setOnItemClickListener((parent, view, position, id) -> {

            String selectedType = parent.getItemAtPosition(position).toString();

            if (selectedType.equals("Cable")) {
                deviceType = "1";
                binding.eupID.setText("Cable ID");
            } else {
                binding.eupID.setText("Line ID");
                deviceType = selectedType.equals("Overhead") ? "2" : "23";
            }
            binding.headerTitle.setText(selectedType);
            binding.cableBtn.setText(selectedType);

            if ((prefManager.getUserType() != null && prefManager.getUserType().contains("Edit")) || isSxstDevice) {
                getEquipment(selectedType, voltage);
            }
        });    }

    private void getCableInfo() {
        binding.cableInfoLayout.setVisibility(View.GONE);
        binding.shimmerView.setVisibility(View.VISIBLE);
        binding.shimmerView.startShimmer();
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("DeviceNumber", deviceNumber);
        jsonObject.addProperty("DeviceType", deviceType);
        jsonObject.addProperty("UserType", prefManager.getUserType());
        if (isSxstDevice) {
            jsonObject.addProperty("type", "ssxt");
            if (sxstId != null && !sxstId.isEmpty()) {
                jsonObject.addProperty("id", sxstId);
            }
        } else {jsonObject.addProperty("CYMDBNET", prefManager.getDBName());}
        ApiInterface apiInterface = RetrofitClient.getClient(mainContext).create(ApiInterface.class);
        Call<Cable> call = isSxstDevice ? apiInterface.getSXSTCableData(jsonObject) : apiInterface.getCableData(jsonObject);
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
                                    binding.SpinnerTvType.setText("Cable",false);
                                } else if (cable.getOutput().getDeviceType() == 2) {
                                    binding.SpinnerTvType.setText("Overhead",false);
                                } else if (cable.getOutput().getDeviceType() == 23) {
                                    binding.SpinnerTvType.setText("UnbalanceOverhead",false);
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
                                String status = cable.getOutput().getStatus() == 0 ? "Connected" : "Disconnected";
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
                                binding.cableIdSpinnerBar.setText(cable.getOutput().getCableId(), false);
                            } else {
                                currentLineId = "Undefined";
                            }

                            if (cable.getOutput().getNumberOfCableInParallel() != null) {
                                binding.nbCablePhaseTv.setText(cable.getOutput().getNumberOfCableInParallel().toString() + " " + "runs");
                            }

                            if (cable.getOutput().getOperatingTemperature() != null) {
                                binding.condTempTv.setText(cable.getOutput().getOperatingTemperature().toString() + " " + "°C");
                            }

                            if (cable.getOutput().getNominalRating() != null && !cable.getOutput().getNominalRating().toString().isEmpty()) {
                                binding.nominalRating.setText(cable.getOutput().getNominalRating().toString() + " " + "A");
                            }

                            if (cable.getOutput().getCableType() != null) {
                                if (cable.getOutput().getCableType() == 0) {
                                    binding.cableTypeTv.setText("1C");
                                } else if (cable.getOutput().getCableType() == 1) {
                                    binding.cableTypeTv.setText("3C");
                                } else {
                                    binding.cableTypeTv.setText("3.5C");
                                }
                            }

                            if (cable.getOutput().getMaterialID() != null) {
                                binding.conductorMaterialTv.setText(cable.getOutput().getMaterialID().toString());
                            } else {
                                binding.conductorMaterialTv.setText("Default");
                            }

                            if (cable.getOutput().getSizeMm2() != null) {
                                binding.conductorSizeTv.setText(cable.getOutput().getSizeMm2().toString() + " " + "mm²");
                            }

                            if (cable.getOutput().getInsulationType() != null && !cable.getOutput().getInsulationType().equals("null")) {
                                binding.insulationTypeTv.setText(cable.getOutput().getInsulationType());
                            }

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

                            if (!cable.getOutput().getToNodeId().equals("null") || !cable.getOutput().getFromNodeId().equals("null")) {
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
            public void onFailure(@NonNull Call<Cable> call, @NonNull Throwable t) {
                ErrorPdfLogger.logApiFailure(mainContext, "POST", "/LayermodelInfo/", t);
                t.printStackTrace();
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

    @SuppressLint("UseCompatLoadingForDrawables")
    private void checkDetails() {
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

        if (binding.sectionIdEdt.getText().toString().trim().isEmpty()) {
            binding.sectionIdEdt.setError("Not Required Field Empty!");
            focusView = binding.sectionIdEdt;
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
                    Object item = statusAdapter.getItem(i);
                    if (item != null && status.equals(item.toString())) {
                        isValidStatus = true;
                        break;
                    }
                }
            }
            if (!isValidStatus) {
                binding.statusSpinnersBar.setError("Invalid status selected!");
                focusView = binding.statusSpinnersBar;
                isCancel = true;
            }
        }

        String id;
        if (binding.cableIdSpinnerBar.getText().toString().trim().isEmpty()) {
            id = "";
            binding.cableIdSpinnerBar.setError("Please select an ID!");
            focusView = binding.cableIdSpinnerBar;
            isCancel = true;
        } else {
            id = binding.cableIdSpinnerBar.getText().toString().trim();
            ArrayAdapter<?> idAdapter = (ArrayAdapter<?>) binding.cableIdSpinnerBar.getAdapter();
            boolean isValidId = false;
            if (idAdapter != null) {
                for (int i = 0; i < idAdapter.getCount(); i++) {
                    Object item = idAdapter.getItem(i);
                    if (item != null && id.equals(item.toString())) {
                        isValidId = true;
                        break;
                    }
                }
            }
            if (!isValidId) {
                binding.cableIdSpinnerBar.setError("Invalid ID selected!");
                focusView = binding.cableIdSpinnerBar;
                isCancel = true;
            }
        }

        if (isCancel) {
            focusView.requestFocus();
        } else {
            if (binding.aChkBox.isChecked()) {
                phase = "1";
            }

            if (binding.bChkBox.isChecked()) {
                phase = "2";
            }

            if (binding.cChkBox.isChecked()) {
                phase = "3";
            }

            if (binding.aChkBox.isChecked() && binding.bChkBox.isChecked()) {
                phase = "4";
            }

            if (binding.aChkBox.isChecked() && binding.cChkBox.isChecked()) {
                phase = "5";
            }

            if (binding.bChkBox.isChecked() && binding.cChkBox.isChecked()) {
                phase = "6";
            }

            if (binding.aChkBox.isChecked() && binding.bChkBox.isChecked() && binding.cChkBox.isChecked()) {
                phase = "7";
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

            if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(mainContext)) {
                if (prefManager.getUserType() != null && prefManager.getUserType().contains("Edit") || isSxstDevice) {
                    if (isTypeChanged) {
                        updateLineType(id, newDeviceType, deviceNumber, cymdbnet, statusCode, binding.sectionIdEdt.getText().toString(), phase, "1", lengthValue);
                    } else {
                        updateDevice(networkId, currentDeviceType, deviceNumber, id, statusCode, cymdbnet);
                    }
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
                        if (prefManager.getUserType() != null && prefManager.getUserType().contains("Edit")) {
                            updateDevice(networkId, deviceType, deviceNumber, id, statusCode, cymdbnet);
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

    @SuppressLint("UseCompatLoadingForDrawables")
    private void updateDevice(String networkId, String deviceType, String deviceNumber, String id, String status, String cymdbnet) {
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
        if (isSxstDevice) {
            obj.addProperty("id", sxstId);
        } else {
            deviceObject.addProperty("CYMDBNET", cymdbnet);
        }
        ApiInterface apiInterface = RetrofitClient.getClient(mainContext).create(ApiInterface.class);
        Call<UpdateDeviceModel> call = isSxstDevice ? apiInterface.getSXSTDeviceUpdate(obj) : apiInterface.deviceUpdate(obj);
        call.enqueue(new Callback<UpdateDeviceModel>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onResponse(@NonNull Call<UpdateDeviceModel> call, @NonNull Response<UpdateDeviceModel> response) {
                if (response.code() == 200) {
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
                        showErrorToast(response.message(), mainContext.getString(R.string.error_msg));
                    }
                } else {
                    showErrorToast(response.message() + " - " + response.code(), mainContext.getString(R.string.error_msg));
                }
            }

            @Override
            public void onFailure(@NonNull Call<UpdateDeviceModel> call, @NonNull Throwable t) {
                showErrorToast(mainContext.getString(R.string.error), mainContext.getString(R.string.error_msg));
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
        okBtn.setOnClickListener(v -> {
        });
        Toast toast = new Toast(mainContext);
        toast.setGravity(Gravity.FILL_HORIZONTAL | Gravity.BOTTOM, 0, 0);
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setView(layout);
        toast.show();
    }

    private void getEquipment(String eqType , String voltage) {
        String subtype = (eqType == null || eqType.trim().isEmpty()) ? "Cable" : eqType.trim();
        binding.eupID.setText(subtype.equals("Cable") ? "Cable ID" : "Line ID");
        JsonObject jsonObject = new JsonObject();
        if (isSxstDevice) {
            jsonObject.addProperty("NetworkId", networkId);
            jsonObject.addProperty("Type", "Voltage");
            jsonObject.addProperty("Subtype", subtype);
            jsonObject.addProperty("Voltage", voltage);
            jsonObject.addProperty("UserType", prefManager.getUserType());
            jsonObject.addProperty("UploadId", sxstId);
        } else {
            jsonObject.addProperty("NetworkId", networkId);
            jsonObject.addProperty("Type", "Voltage");
            jsonObject.addProperty("Voltage", voltage);
            jsonObject.addProperty("Subtype", subtype);
            jsonObject.addProperty("UserType", prefManager.getUserType());
            jsonObject.addProperty("CYMDBNET", prefManager.getDBName());
        }
        ApiInterface apiInterface = RetrofitClient.getClient(mainContext).create(ApiInterface.class);
        Call<EquipmentModel> call = isSxstDevice ? apiInterface.getEquipmentDataSXST(jsonObject) : apiInterface.getEquipmentData(jsonObject);
        call.enqueue(new Callback<EquipmentModel>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onResponse(@NonNull Call<EquipmentModel> call, @NonNull Response<EquipmentModel> response) {
                if (response.code() == 200) {
                    try {
                        EquipmentModel equipmentModel = response.body();
                        if (equipmentModel == null) {
                            Log.e("EQUIPMENT_RESPONSE", "Body is null");
                            return;
                        }
                        if (equipmentModel.getEquipmentId() != null && !equipmentModel.getEquipmentId().isEmpty()) {
                            binding.cableIdSpinnerBar.setText("", false);
                        }
                        ArrayAdapter<String> idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, equipmentModel.getEquipmentId());
                        idAdapter.setDropDownViewResource(R.layout.custom_spinner);
                        binding.cableIdSpinnerBar.setAdapter(idAdapter);
                        binding.cableIdSpinnerBar.setThreshold(0);
                        if (!currentLineId.isEmpty() && idAdapter.getPosition(currentLineId) != -1) {
                            binding.cableIdSpinnerBar.setText(currentLineId, false);
                        } else {
                            binding.cableIdSpinnerBar.setText(equipmentModel.getEquipmentId().get(0), false);
                        }
                        idAdapter.notifyDataSetChanged();
                    } catch (Exception e) {
                        cableIdList = currentLineId != null ? new String[]{currentLineId} : new String[]{"Undefined"};
                        ArrayAdapter<String> idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, cableIdList);
                        idAdapter.setDropDownViewResource(R.layout.custom_spinner);
                        binding.cableIdSpinnerBar.setAdapter(idAdapter);
                        binding.cableIdSpinnerBar.setText(currentLineId != null ? currentLineId : "Undefined", false);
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
                    Ok.setOnClickListener(v -> getEquipment(subtype,voltage));
                    Toast toast = new Toast(mainContext);
                    toast.setGravity(Gravity.FILL_HORIZONTAL | Gravity.BOTTOM, 0, 0);
                    toast.setDuration(Toast.LENGTH_LONG);
                    toast.setView(layout);
                    toast.show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<EquipmentModel> call, @NonNull Throwable t) {
                cableIdList = currentLineId != null ? new String[]{currentLineId} : new String[]{"Undefined"};
                ArrayAdapter<String> idAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, cableIdList);
                idAdapter.setDropDownViewResource(R.layout.custom_spinner);
                binding.cableIdSpinnerBar.setAdapter(idAdapter);
                binding.cableIdSpinnerBar.setText(currentLineId != null ? currentLineId : "Undefined", false);
                idAdapter.notifyDataSetChanged();
            }
        });
    }

    private void updateLineType(String eqp, String deviceType, String deviceNumber, String dbName, String status, String sectionId, String phase, String location, String length) {
        JsonObject jsonObject1 = new JsonObject();
        jsonObject1.addProperty("NetworkId", networkId);
        jsonObject1.addProperty("Username", prefManager.getUserName());
        jsonObject1.addProperty("DeviceNumber", deviceNumber);
        jsonObject1.addProperty("SectionID", sectionId);
        jsonObject1.addProperty("DeviceType", deviceType);
        jsonObject1.addProperty("Phase", phase);
        jsonObject1.addProperty("Location", location);
        jsonObject1.addProperty("Status", Integer.parseInt(status));
        try {
            jsonObject1.addProperty("Length", Double.parseDouble(length));
        } catch (Exception e) {
            jsonObject1.addProperty("Length", length);
        }
        jsonObject1.addProperty("CYMDBNET", dbName);
        jsonObject1.addProperty("ID", eqp);
        jsonObject1.addProperty("is_switch", true);
        JsonArray jsonArray1 = new JsonArray();
        jsonArray1.add(jsonObject1);
        JsonObject jsonObject2 = new JsonObject();
        jsonObject2.add("Data", jsonArray1);
        Retrofit retrofit = RetrofitClient.getClient(mainContext);
        ApiInterface apiInterface = retrofit.create(ApiInterface.class);
        Call<UpdateDeviceModel> call = apiInterface.deviceUpdate(jsonObject2);
        call.enqueue(new Callback<UpdateDeviceModel>() {
            @Override
            public void onResponse(@NonNull Call<UpdateDeviceModel> call, @NonNull Response<UpdateDeviceModel> response) {
                if (response.code() == 200) {
                    try {
                        UpdateDeviceModel updateModel = response.body();
                        String message = "Device switched successfully";

                        if (updateModel != null && updateModel.getResults() != null && !updateModel.getResults().isEmpty()) {
                            message = updateModel.getResults().get(0).getMessage();
                        }

                        if (response.code() == 200) {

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
                            dismiss();

                        } else {
                            Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_LONG).show();
                        }

                    } catch (Exception e) {
                        Log.d("Exception", e.getMessage());
                    }
                } else {
                    Snackbar.make(binding.getRoot(), response.message() + " - " + response.code(), Snackbar.LENGTH_LONG).setAction("Retry", v -> updateLineType(eqp, deviceType, deviceNumber, dbName, status, sectionId, phase, location, length)).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<UpdateDeviceModel> call, @NonNull Throwable t) {
                Snackbar.make(binding.getRoot(), mainContext.getString(R.string.error_msg), Snackbar.LENGTH_LONG).setAction("Retry", v -> updateLineType(eqp, deviceType, deviceNumber, dbName, status, sectionId, phase, location, length)).show();
            }
        });
    }


}

