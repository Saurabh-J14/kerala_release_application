package com.techlabs.apdcl.view.LayerInfo.DeviceInfo;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.airbnb.lottie.LottieAnimationView;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.Utils.ResponseDataUtils;
import com.techlabs.apdcl.databinding.ShuntreactordialogBinding;
import com.techlabs.apdcl.models.Line.Cable;
import com.techlabs.apdcl.models.Line.Overhead;
import com.techlabs.apdcl.models.Line.Unbalanced;
import com.techlabs.apdcl.models.ShuntReactorModel;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;

import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ShuntReactorDialog extends Dialog {

    private Context mainContext;
    private ShuntreactordialogBinding binding;
    private JsonObject jsonObject;
    private JsonObject requestObject = new JsonObject();
    private PrefManager prefManager;
    private String[] unBalanceIdList;
    private String currentLineId;

    public ShuntReactorDialog(@NonNull Context context, JsonObject jsonObject) {
        super(context);
        this.mainContext = context;
        this.jsonObject = jsonObject;
    }

    @SuppressLint({"UseCompatLoadingForDrawables", "SetTextI18n"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ShuntreactordialogBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        View root = Objects.requireNonNull(getWindow()).getDecorView().getRootView();
        root.setBackground(getContext().getDrawable(R.drawable.pop_layout_background));
        prefManager = new PrefManager(mainContext);

        // --- Initial button & layout setup ---
        binding.btnLayout.setBackground(getContext().getDrawable(R.drawable.background_layout));
        binding.reactorBtn.setText("Reactor");
        binding.reactorBtn.setBackground(getContext().getDrawable(R.drawable.pop_btn_background));
        binding.reactorBtn.setTextColor(getContext().getColor(R.color.black));
        binding.cableBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
        binding.cableBtn.setTextColor(getContext().getColor(R.color.white));
        binding.nodeBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
        binding.nodeBtn.setTextColor(getContext().getColor(R.color.white));
        binding.headerTitle.setText("Shunt Reactor");
        binding.infoTitleTv.setText("Shunt Reactor");
        binding.shuntReactorDialog.setVisibility(View.VISIBLE);
        binding.editReactorLayout.setVisibility(View.GONE);
        binding.cableInfoLayout.setVisibility(View.GONE);
        binding.overheadInfoLayout.setVisibility(View.GONE);
        binding.unbalanceInfoLayout.setVisibility(View.GONE);
        binding.nodeInfoLayout.setVisibility(View.GONE);
        binding.cableBtn.setVisibility(View.INVISIBLE);

        // --- Close button ---
        binding.imgClose.setOnClickListener(v -> dismiss());

        // --- Reactor tab ---
        binding.reactorBtn.setOnClickListener(v -> {
            binding.reactorBtn.setBackground(getContext().getDrawable(R.drawable.pop_btn_background));
            binding.reactorBtn.setTextColor(getContext().getColor(R.color.black));
            binding.cableBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
            binding.cableBtn.setTextColor(getContext().getColor(R.color.white));
            binding.nodeBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
            binding.nodeBtn.setTextColor(getContext().getColor(R.color.white));
            binding.shuntReactorDialog.setVisibility(View.VISIBLE);
            binding.cableInfoLayout.setVisibility(View.GONE);
            binding.overheadInfoLayout.setVisibility(View.GONE);
            binding.unbalanceInfoLayout.setVisibility(View.GONE);
            binding.nodeInfoLayout.setVisibility(View.GONE);
        });

        // --- Cable/Balance/UnBalance tab ---
        binding.cableBtn.setOnClickListener(v -> {
            binding.cableBtn.setBackground(getContext().getDrawable(R.drawable.pop_btn_background));
            binding.cableBtn.setTextColor(getContext().getColor(R.color.black));
            binding.nodeBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
            binding.nodeBtn.setTextColor(getContext().getColor(R.color.white));
            binding.reactorBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
            binding.reactorBtn.setTextColor(getContext().getColor(R.color.white));
            binding.shuntReactorDialog.setVisibility(View.GONE);
            binding.nodeInfoLayout.setVisibility(View.GONE);

            if (binding.cableBtn.getText().toString().equals("Cable")) {
                binding.cableInfoLayout.setVisibility(View.GONE);
                binding.overheadInfoLayout.setVisibility(View.GONE);
                binding.unbalanceInfoLayout.setVisibility(View.GONE);
                if (!requestObject.toString().contains("{}")) {
                    getCableInfo();
                }
            } else if (binding.cableBtn.getText().toString().equals("Balance")) {
                binding.overheadInfoLayout.setVisibility(View.GONE);
                binding.cableInfoLayout.setVisibility(View.GONE);
                binding.unbalanceInfoLayout.setVisibility(View.GONE);
                if (!requestObject.toString().contains("{}")) {
                    getOverheadInfo();
                }
            } else if (binding.cableBtn.getText().toString().equals("UnBalance")) {
                binding.overheadInfoLayout.setVisibility(View.GONE);
                binding.cableInfoLayout.setVisibility(View.GONE);
                binding.unbalanceInfoLayout.setVisibility(View.GONE);
                if (!requestObject.toString().contains("{}")) {
                    getUnBalanceInfo();
                }
            }
        });

        // --- Node tab ---
        binding.nodeBtn.setOnClickListener(v -> {
            binding.nodeBtn.setBackground(getContext().getDrawable(R.drawable.pop_btn_background));
            binding.nodeBtn.setTextColor(getContext().getColor(R.color.black));
            binding.cableBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
            binding.cableBtn.setTextColor(getContext().getColor(R.color.white));
            binding.reactorBtn.setBackground(getContext().getDrawable(R.drawable.background_layout));
            binding.reactorBtn.setTextColor(getContext().getColor(R.color.white));
            binding.nodeInfoLayout.setVisibility(View.VISIBLE);
            binding.shuntReactorDialog.setVisibility(View.GONE);
            binding.cableInfoLayout.setVisibility(View.GONE);
            binding.overheadInfoLayout.setVisibility(View.GONE);
            binding.unbalanceInfoLayout.setVisibility(View.GONE);
        });

        // --- Load initial data ---
        if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(getContext())) {
            getShuntReactorInfo();
        } else {
            showNoInternetDialog();
        }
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
                getShuntReactorInfo();
            }
        });
        dialog.setCanceledOnTouchOutside(false);
        dialog.setCancelable(false);
        dialog.show();
    }

    private void getShuntReactorInfo() {
        if (prefManager.getUserType() == null) {
            Toast.makeText(mainContext, "UserType not found", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.shuntReactorDialog.setVisibility(View.GONE);
        binding.shimmerView.setVisibility(View.VISIBLE);
        binding.shimmerView.startShimmer();

        jsonObject.addProperty("UserType", prefManager.getUserType());
        jsonObject.addProperty("CYMDBNET", prefManager.getDBName());

        ApiInterface apiInterface = RetrofitClient.getClient().create(ApiInterface.class);
        Call<ShuntReactorModel> call = apiInterface.getReactorData("Bearer " + prefManager.getAccessToken(), jsonObject);
        call.enqueue(new Callback<ShuntReactorModel>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onResponse(@NonNull Call<ShuntReactorModel> call, @NonNull Response<ShuntReactorModel> response) {
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.shuntReactorDialog.setVisibility(View.VISIBLE);

                if (response.code() == 200 && response.body() != null && response.body().getOutput() != null) {
                    try {
                        ShuntReactorModel.Output output = response.body().getOutput();

                        // --- DeviceTypeLine → cableBtn label & visibility ---
                        if (output.getDeviceTypeLine() != null) {
                            binding.cableBtn.setVisibility(View.VISIBLE);
                            if (output.getDeviceTypeLine() == 1) {
                                binding.cableBtn.setText("Cable");
                            } else if (output.getDeviceTypeLine() == 2) {
                                binding.cableBtn.setText("Balance");
                            } else if (output.getDeviceTypeLine() == 17) {
                                binding.cableBtn.setText("UnBalance");
                            } else {
                                binding.cableBtn.setText("");
                                binding.cableBtn.setVisibility(View.INVISIBLE);
                            }
                        } else {
                            binding.cableBtn.setText("");
                            binding.cableBtn.setVisibility(View.INVISIBLE);
                        }

                        // --- Build requestObject for line sub-calls ---
                        if (output.getSectionId() != null && output.getDeviceTypeLine() != null) {
                            requestObject.addProperty("DeviceNumber", output.getLineDeviceNumber());
                            requestObject.addProperty("DeviceType", output.getDeviceTypeLine().toString());
                            requestObject.addProperty("UserType", prefManager.getUserType());
                            requestObject.addProperty("CYMDBNET", prefManager.getDBName());
                        }

                        if (output.getSectionId() != null && !output.getSectionId().isEmpty() && !output.getSectionId().equals("null")) {
                            binding.sectionIdEdt.setText(output.getSectionId());
                        }

                        if (output.getPhase() != null) {
                            if (output.getPhase() == 7) {
                                binding.aChkBox.setChecked(true);
                                binding.bChkBox.setChecked(true);
                                binding.cChkBox.setChecked(true);
                            } else if (output.getPhase() == 1) {
                                binding.aChkBox.setChecked(true);
                                binding.bChkBox.setChecked(false);
                                binding.cChkBox.setChecked(false);
                            } else if (output.getPhase() == 2) {
                                binding.bChkBox.setChecked(true);
                                binding.cChkBox.setChecked(false);
                                binding.aChkBox.setChecked(false);
                            } else if (output.getPhase() == 3) {
                                binding.cChkBox.setChecked(true);
                                binding.aChkBox.setChecked(false);
                                binding.bChkBox.setChecked(false);
                            }
                        }

                        if (output.getEquipmentId() != null && !output.getEquipmentId().isEmpty() && !output.getEquipmentId().equals("null")) {
                            binding.shuntId.setText(output.getEquipmentId());
                        }

                        if (output.getDeviceNumber() != null && !output.getDeviceNumber().isEmpty() && !output.getDeviceNumber().equals("null")) {
                            binding.NumShunt.setText(output.getDeviceNumber());
                        }

                        if (output.getStatus() != null) {
                            if (output.getStatus() == 0) {
                                binding.shuntStatus.setText("Connected");
                            } else if (output.getStatus() == 1) {
                                binding.shuntStatus.setText("DisConnected");
                            } else {
                                binding.shuntStatus.setText("By Passed");
                            }
                        }

                        if (output.getLocation() != null) {
                            if (output.getLocation() == 1) {
                                binding.shuntLocation.setText("At From Node");
                            } else if (output.getLocation() == 2) {
                                binding.shuntLocation.setText("At To Node");
                            } else {
                                binding.shuntLocation.setText("At Middle Node");
                            }
                        }

                        if (output.getKvln() != null) {
                            binding.dtPrimaryTapATv.setText(output.getKvln().toString());
                        }

                        if (output.getInterruptingRatingX() != null) {
                            binding.ShuntInterrupting.setText(output.getInterruptingRatingX().toString());
                        }

                        if (output.getRatedKVAR() != null) {
                            binding.shuntRated.setText(output.getRatedKVAR().toString());
                        }

                        if (output.getLossesKW() != null) {
                            binding.shuntLosses.setText(output.getLossesKW().toString());
                        }

                        if (output.getDeviceStage() != null) {
                            binding.stageShunt.setText(output.getDeviceStage().toString());
                        }

                        if (output.getByPhase() != null) {
                            if (output.getByPhase() == 7) {
                                binding.aChkBoxs.setChecked(true);
                                binding.bChkBoxs.setChecked(true);
                                binding.cChkBoxs.setChecked(true);
                            } else if (output.getByPhase() == 1) {
                                binding.aChkBoxs.setChecked(true);
                                binding.bChkBoxs.setChecked(false);
                                binding.cChkBoxs.setChecked(false);
                            } else if (output.getByPhase() == 2) {
                                binding.bChkBoxs.setChecked(true);
                                binding.cChkBoxs.setChecked(false);
                                binding.aChkBoxs.setChecked(false);
                            } else if (output.getByPhase() == 3) {
                                binding.cChkBoxs.setChecked(true);
                                binding.aChkBoxs.setChecked(false);
                                binding.bChkBoxs.setChecked(false);
                            }
                        }

                        if (output.getFromNodeId() != null && !output.getFromNodeId().isEmpty() && !output.getFromNodeId().equals("null")) {
                            binding.idFromNodesTv.setText(output.getFromNodeId());
                        }

                        if (output.getToNodeId() != null && !output.getToNodeId().isEmpty() && !output.getToNodeId().equals("null")) {
                            binding.idToNodeTv.setText(output.getToNodeId());
                        }

                        if ((output.getToNodeId() != null && !output.getToNodeId().equals("null"))
                                || (output.getFromNodeId() != null && !output.getFromNodeId().equals("null"))) {
                            binding.corTypeChk.setChecked(true);
                        } else {
                            binding.corTypeChk.setChecked(false);
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    Toast.makeText(mainContext, "Unable to load Shunt Reactor data", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ShuntReactorModel> call, @NonNull Throwable t) {
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.shuntReactorDialog.setVisibility(View.VISIBLE);
                Toast.makeText(mainContext, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void getCableInfo() {
        binding.cableInfoLayout.setVisibility(View.GONE);
        binding.shimmerView.setVisibility(View.VISIBLE);
        binding.shimmerView.startShimmer();
        ApiInterface apiInterface = RetrofitClient.getClient().create(ApiInterface.class);
        Call<Cable> call = apiInterface.getCableData("Bearer " + prefManager.getAccessToken(), requestObject);
        call.enqueue(new Callback<Cable>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onResponse(@NonNull Call<Cable> call, @NonNull Response<Cable> response) {
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.cableInfoLayout.setVisibility(View.VISIBLE);

                if (response.code() == 200 && response.body() != null && response.body().getOutput() != null) {
                    try {
                        Cable.Output output = response.body().getOutput();

                        if (output.getSectionId() != null && !output.getSectionId().isEmpty()) {
                            binding.sectionIdEdt.setText(output.getSectionId());
                        } else {
                            binding.sectionIdEdt.setText("UNDEFINED");
                        }

                        if (output.getPhase() != null) {
                            if (output.getPhase() == 7) {
                                binding.aChkBox.setChecked(true);
                                binding.bChkBox.setChecked(true);
                                binding.cChkBox.setChecked(true);
                            } else if (output.getPhase() == 1) {
                                binding.aChkBox.setChecked(true);
                                binding.bChkBox.setChecked(false);
                                binding.cChkBox.setChecked(false);
                            } else if (output.getPhase() == 3) {
                                binding.cChkBox.setChecked(true);
                                binding.aChkBox.setChecked(false);
                                binding.bChkBox.setChecked(false);
                            }
                        }

                        if (output.getDeviceType() != null) {
                            if (output.getDeviceType() == 1) {
                                binding.cableTypeTv.setText("Cable");
                            } else if (output.getDeviceType() == 2) {
                                binding.cableTypeTv.setText("OverHead");
                            } else if (output.getDeviceType() == 23) {
                                binding.cableTypeTv.setText("Unbalance");
                            }
                        }

                        if (output.getDeviceNumber() != null && !output.getDeviceNumber().isEmpty() && !output.getDeviceNumber().equals("null")) {
                            binding.cnumberTv.setText(output.getDeviceNumber());
                        } else {
                            binding.cnumberTv.setText("UNDEFINED");
                        }

                        if (output.getStatus() != null) {
                            if (output.getStatus() == 0) {
                                binding.cstatusTv.setText("Connected");
                            } else if (output.getStatus() == 1) {
                                binding.cstatusTv.setText("DisConnected");
                            } else {
                                binding.cstatusTv.setText("By Passed");
                            }
                        }

                        if (output.getLength() != null) {
                            binding.clengthTv.setText(output.getLength().toString() + " M");
                        }

                        if (output.getCableId() != null && !output.getCableId().isEmpty()) {
                            binding.ccableIdTv.setText(output.getCableId());
                        }

                        if (output.getNumberOfCableInParallel() != null) {
                            binding.cnbCablePhaseTv.setText(output.getNumberOfCableInParallel().toString() + " runs");
                        }

                        if (output.getOperatingTemperature() != null) {
                            binding.condTempTv.setText(output.getOperatingTemperature().toString() + " °F");
                        }

                        if (output.getCableType() != null) {
                            if (output.getCableType() == 0) {
                                binding.cableTypeTv.setText("1C");
                            } else if (output.getCableType() == 1) {
                                binding.cableTypeTv.setText("3C");
                            } else {
                                binding.cableTypeTv.setText("3.5C");
                            }
                        }

                        if (output.getMaterialID() != null) {
                            binding.conductorMaterialTv.setText(output.getMaterialID().toString());
                        } else {
                            binding.conductorMaterialTv.setText("Default");
                        }

                        if (output.getSizeMm2() != null) {
                            binding.conductorSizeTv.setText(output.getSizeMm2().toString() + " mm²");
                        }

                        if (output.getInsulationType() != null && !output.getInsulationType().equals("null")) {
                            binding.insulationTypeTv.setText(output.getInsulationType());
                        }

                        if (output.getFROMNodeId() != null && !output.getFROMNodeId().equals("null")) {
                            binding.idFromNodesTv.setText(output.getFROMNodeId());
                        }

                        if (output.getTONodeId() != null && !output.getTONodeId().equals("null")) {
                            binding.idToNodeTv.setText(output.getTONodeId());
                        }

                        if (!output.getToNodeId().equals("null") || !output.getFromNodeId().equals("null")) {
                            binding.corTypeChk.setChecked(true);
                        } else {
                            binding.corTypeChk.setChecked(false);
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    Toast.makeText(mainContext, response.message() + " - " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Cable> call, @NonNull Throwable t) {
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.cableInfoLayout.setVisibility(View.VISIBLE);
                Toast.makeText(mainContext, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void getOverheadInfo() {
        binding.overheadInfoLayout.setVisibility(View.GONE);
        binding.shimmerView.setVisibility(View.VISIBLE);
        binding.shimmerView.startShimmer();
        ApiInterface apiInterface = RetrofitClient.getClient().create(ApiInterface.class);
        Call<Overhead> call = apiInterface.getOverheadData("Bearer " + prefManager.getAccessToken(), requestObject);
        call.enqueue(new Callback<Overhead>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onResponse(@NonNull Call<Overhead> call, @NonNull Response<Overhead> response) {
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.overheadInfoLayout.setVisibility(View.VISIBLE);

                if (response.code() == 200 && response.body() != null && response.body().getOutput() != null) {
                    try {
                        Overhead.Output output = response.body().getOutput();

                        if (!output.getSectionId().isEmpty() && !output.getSectionId().equals("null")) {
                            binding.sectionIdEdt.setText(output.getSectionId());
                        } else {
                            binding.sectionIdEdt.setText("UNDEFINED");
                        }

                        if (output.getPhase() != null) {
                            if (output.getPhase() == 7) {
                                binding.aChkBox.setChecked(true);
                                binding.bChkBox.setChecked(true);
                                binding.cChkBox.setChecked(true);
                            } else if (output.getPhase() == 1) {
                                binding.aChkBox.setChecked(true);
                                binding.bChkBox.setChecked(false);
                                binding.cChkBox.setChecked(false);
                            } else if (output.getPhase() == 2) {
                                binding.bChkBox.setChecked(true);
                                binding.cChkBox.setChecked(false);
                                binding.aChkBox.setChecked(false);
                            } else if (output.getPhase() == 3) {
                                binding.cChkBox.setChecked(true);
                                binding.aChkBox.setChecked(false);
                                binding.bChkBox.setChecked(false);
                            }
                        }

                        if (output.getDeviceType() != null) {
                            if (output.getDeviceType() == 1) {
                                binding.overheadTyeTv.setText("Cable");
                            } else if (output.getDeviceType() == 2) {
                                binding.overheadTyeTv.setText("OverHead");
                            } else if (output.getDeviceType() == 23) {
                                binding.overheadTyeTv.setText("Unbalance");
                            }
                        } else {
                            binding.overheadTyeTv.setText("UNDEFINED");
                        }

                        if (!output.getDeviceNumber().isEmpty() && !output.getDeviceNumber().equals("null")) {
                            binding.overheadNumberTv.setText(output.getDeviceNumber());
                        } else {
                            binding.overheadNumberTv.setText("UNDEFINED");
                        }

                        if (output.getStatus() != null) {
                            if (output.getStatus() == 0) {
                                binding.overheadStatusTv.setText("Connected");
                            } else if (output.getStatus() == 1) {
                                binding.overheadStatusTv.setText("DisConnected");
                            } else {
                                binding.overheadStatusTv.setText("By Passed");
                            }
                        } else {
                            binding.overheadStatusTv.setText("UNDEFINED");
                        }

                        if (output.getLength() != null) {
                            binding.overheadLengthTv.setText(output.getLength().toString() + " m");
                        } else {
                            binding.overheadLengthTv.setText("UNDEFINED");
                        }

                        if (!output.getLineId().isEmpty() && !output.getLineId().equals("null")) {
                            binding.overheadLengthIdTv.setText(output.getLineId());
                        } else {
                            binding.overheadLengthIdTv.setText("UNDEFINED");
                        }

                        if (output.getPositiveSequenceResistance() != null) {
                            binding.positiveSequenceFirstTv.setText(output.getPositiveSequenceResistance().toString() + " R + jXΩ/km");
                        } else {
                            binding.positiveSequenceFirstTv.setText("");
                        }

                        if (output.getPositiveSequenceReactance() != null) {
                            binding.positiveSequenceSecondTv.setText(output.getPositiveSequenceReactance().toString() + " G + jBµS/km");
                        }

                        if (output.getZeroSequenceResistance() != null) {
                            binding.zeroSequenceFirstTv.setText(output.getZeroSequenceResistance().toString() + " R + jXΩ/km");
                        }

                        if (output.getZeroSequenceReactance() != null) {
                            binding.zeroSequenceSecondTv.setText(output.getZeroSequenceReactance().toString() + " G + jBµS/km");
                        }

                        if (!output.getFromNodeId().isEmpty() && !output.getFromNodeId().equals("null")) {
                            binding.idFromNodesTv.setText(output.getFromNodeId());
                        }

                        if (!output.getToNodeId().isEmpty() && !output.getToNodeId().equals("null")) {
                            binding.idToNodeTv.setText(output.getToNodeId());
                        }

                        if (output.getFromNodeId() != null && !output.getFromNodeId().equals("null")) {
                            binding.corTypeChk.setChecked(true);
                        } else {
                            binding.corTypeChk.setChecked(false);
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    Toast.makeText(mainContext, response.message() + " - " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Overhead> call, @NonNull Throwable t) {
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.overheadInfoLayout.setVisibility(View.VISIBLE);
                Toast.makeText(mainContext, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void getUnBalanceInfo() {
        binding.unbalanceInfoLayout.setVisibility(View.GONE);
        binding.shimmerView.setVisibility(View.VISIBLE);
        binding.shimmerView.startShimmer();
        ApiInterface apiInterface = RetrofitClient.getClient().create(ApiInterface.class);
        Call<Unbalanced> call = apiInterface.getUnbalancedData("Bearer " + prefManager.getAccessToken(), requestObject);
        call.enqueue(new Callback<Unbalanced>() {
            @Override
            public void onResponse(Call<Unbalanced> call, Response<Unbalanced> response) {
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.unbalanceInfoLayout.setVisibility(View.VISIBLE);

                if (response.code() == 200 && response.body() != null && response.body().getOutput() != null) {
                    try {
                        Unbalanced.Output output = response.body().getOutput();

                        if (!output.getSectionId().isEmpty() && output.getSectionId() != null) {
                            binding.sectionIdEdt.setText(output.getSectionId());
                        }

                        if (output.getPhase() != null && !output.getPhase().toString().equals("null")) {
                            if (output.getPhase() == 1) {
                                binding.aChkBox.setChecked(true);
                                binding.bChkBox.setChecked(false);
                                binding.cChkBox.setChecked(false);
                            } else if (output.getPhase() == 2) {
                                binding.aChkBox.setChecked(false);
                                binding.bChkBox.setChecked(true);
                                binding.cChkBox.setChecked(false);
                            } else if (output.getPhase() == 3) {
                                binding.aChkBox.setChecked(false);
                                binding.bChkBox.setChecked(false);
                                binding.cChkBox.setChecked(true);
                            } else if (output.getPhase() == 4) {
                                binding.aChkBox.setChecked(true);
                                binding.bChkBox.setChecked(true);
                                binding.cChkBox.setChecked(false);
                            } else if (output.getPhase() == 5) {
                                binding.aChkBox.setChecked(true);
                                binding.bChkBox.setChecked(false);
                                binding.cChkBox.setChecked(true);
                            } else if (output.getPhase() == 6) {
                                binding.aChkBox.setChecked(false);
                                binding.bChkBox.setChecked(true);
                                binding.cChkBox.setChecked(true);
                            } else {
                                binding.aChkBox.setChecked(true);
                                binding.bChkBox.setChecked(true);
                                binding.cChkBox.setChecked(true);
                            }
                        }

                        if (output.getDeviceType() != null && !output.getDeviceType().toString().equals("null")) {
                            if (output.getDeviceType().toString().equals("1")) {
                                binding.untyeTv.setText("Cable");
                            } else if (output.getDeviceType().toString().equals("2")) {
                                binding.untyeTv.setText("OverHead");
                            } else if (output.getDeviceType().toString().equals("23")) {
                                binding.untyeTv.setText("Unbalance");
                            }
                        }

                        if (!output.getDeviceNumber().isEmpty() && !output.getDeviceNumber().equals("null")) {
                            binding.unnumberTv.setText(output.getDeviceNumber());
                        }

                        if (output.getLength() != null && !output.getLength().toString().equals("null")) {
                            binding.unlengthTv.setText(output.getLength().toString() + " m");
                        }

                        if (!output.getLineId().isEmpty() && !output.getLineId().equals("null")) {
                            binding.unbalanceLineIdTv.setText(output.getLineId());
                        }

                        if (output.getLineId() != null && !output.getLineId().isEmpty() && !output.getLineId().equals("null")) {
                            currentLineId = output.getLineId();
                            unBalanceIdList = new String[]{currentLineId};
                        } else {
                            currentLineId = "Undefined";
                            unBalanceIdList = new String[]{"Undefined"};
                        }

                        if (!output.getFromNodeId().isEmpty() && !output.getFromNodeId().equals("null")) {
                            binding.idFromNodesTv.setText(output.getFromNodeId());
                        }

                        if (output.getFromNodeX() != null && !output.getFromNodeX().toString().equals("null")) {
                            binding.xFromNodesTv.setText(output.getFromNodeX().toString());
                        }

                        if (output.getFromNodeY() != null && !output.getFromNodeY().toString().equals("null")) {
                            binding.yFromNodesTv.setText(output.getFromNodeY().toString());
                        }

                        if (!output.getToNodeId().isEmpty() && !output.getToNodeId().equals("null")) {
                            binding.idToNodeTv.setText(output.getToNodeId());
                        }

                        if (output.getToNodeX() != null && !output.getToNodeX().toString().equals("null")) {
                            binding.xToNodeTv.setText(output.getToNodeX().toString());
                        }

                        if (output.getToNodeY() != null && !output.getToNodeY().toString().equals("null")) {
                            binding.yToNodesTv.setText(output.getToNodeY().toString());
                        }

                        if (!output.getToNodeId().equals("null") || !output.getFromNodeId().equals("null")) {
                            binding.corTypeChk.setChecked(true);
                        } else {
                            binding.corTypeChk.setChecked(false);
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    Toast.makeText(mainContext, response.message() + " - " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Unbalanced> call, Throwable t) {
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.unbalanceInfoLayout.setVisibility(View.VISIBLE);
                Toast.makeText(mainContext, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}