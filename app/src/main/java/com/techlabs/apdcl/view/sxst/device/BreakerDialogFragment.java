package com.techlabs.apdcl.view.sxst.device;

import android.annotation.SuppressLint;
import android.os.Build;
import android.os.Bundle;
import android.text.Html;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.fragment.app.Fragment;

import com.google.android.material.snackbar.Snackbar;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.Args;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.Utils.ResponseDataUtils;
import com.techlabs.apdcl.databinding.FragmentBreakerDialogBinding;
import com.techlabs.apdcl.models.EquipmentModel;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

import java.util.Locale;

public class BreakerDialogFragment extends Fragment {
    private final String[] locations = {"At FromNode", "At ToNode", "At Middle"};
    private final String[] status = {"Connected", "DisConnected"};
    private final String[] states = {"Closed", "Open"};
    private final String networkId;
    private final int location;
    private final String voltage;
    private final String uploadId;
    private final String applicationId;
    private final String fileName;
    private FragmentBreakerDialogBinding binding;
    private PrefManager prefManager;
    private boolean isExistingLine = false;

    public void setExistingLine(boolean existingLine) {
        this.isExistingLine = existingLine;
    }

    public BreakerDialogFragment(String networkId, int location, String voltage, String uploadId) {
        this(networkId, location, voltage, uploadId, null, null);
    }

    public BreakerDialogFragment(String networkId, int location, String voltage, String uploadId, String applicationId, String fileName) {
        this.networkId = networkId;
        this.location = location;
        this.voltage = voltage;
        this.uploadId = uploadId;
        this.applicationId = applicationId;
        this.fileName = fileName;
        Bundle args = new Bundle();
        args.putString("UploadId", uploadId);
        setArguments(args);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentBreakerDialogBinding.inflate(inflater, container, false);
        prefManager = new PrefManager(getActivity());
        return binding.getRoot();
    }

    @SuppressLint("ClickableViewAccessibility")
    @RequiresApi(api = Build.VERSION_CODES.VANILLA_ICE_CREAM)
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.shimmerLayout.startShimmer();
        binding.shimmerLayout.setVisibility(View.VISIBLE);
        binding.cableInfoLayout.setVisibility(View.GONE);

        ArrayAdapter<String> statusAdapters = new ArrayAdapter<>(requireActivity(), R.layout.custom_spinner, status);
        binding.statusSpinnersBar.setAdapter(statusAdapters);
        binding.statusSpinnersBar.setText("Connected", false);
        binding.statusSpinnersBar.setThreshold(0);
        binding.statusSpinnersBar.setOnTouchListener((v, event) -> {
            if (binding.statusSpinnersBar.getAdapter() != null) {
                binding.statusSpinnersBar.showDropDown();
            }
            return false;
        });

        ArrayAdapter<String> stateAdapter = new ArrayAdapter<>(requireActivity(), R.layout.custom_spinner, states);
        binding.stateSpinnerBar.setAdapter(stateAdapter);
        binding.stateSpinnerBar.setText("Closed", false);
        binding.stateSpinnerBar.setThreshold(0);
        binding.stateSpinnerBar.setOnTouchListener((v, event) -> {
            if (binding.stateSpinnerBar.getAdapter() != null) {
                binding.stateSpinnerBar.showDropDown();
            }
            return false;
        });

        ArrayAdapter<String> locationAdapters = new ArrayAdapter<>(requireActivity(), R.layout.custom_spinner, locations);
        binding.locationSpinnersBar.setAdapter(locationAdapters);
        binding.locationSpinnersBar.setThreshold(0);
        binding.locationSpinnersBar.setOnTouchListener((v, event) -> {
            if (binding.locationSpinnersBar.getAdapter() != null) {
                binding.locationSpinnersBar.showDropDown();
            }
            return false;
        });

        if (location == -1) {
            binding.locationSpinnersBar.setText("At Middle", false);
            binding.locationSpinnersBar.setEnabled(false);
        } else if (location != 0) {
            if (location == 1) {
                binding.locationSpinnersBar.setText("At FromNode", false);
            } else {
                binding.locationSpinnersBar.setText("At ToNode", false);
            }
        } else {
            binding.locationSpinnersBar.setText("At FromNode", false);
        }

        binding.deviceNumbersEdt.setText("SG_");
        Args.deviceNumberChanged.setValue("SG_");
        binding.deviceNumbersEdt.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(android.text.Editable s) {
                Args.deviceNumberChanged.setValue(s.toString());
            }
        });

        if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(requireContext())) {
            getBreakerEquipment("Breaker", voltage);
        } else {
            Snackbar.make(binding.getRoot(), "No Internet Connection", Snackbar.LENGTH_LONG).show();
        }

        Args.getIsBreakerValidate().observe(getViewLifecycleOwner(), aBoolean -> {
            if (aBoolean) {
                checkDetails();
            }
        });

        binding.equipIdSpinnerBar.setThreshold(0);
        binding.equipIdSpinnerBar.setOnTouchListener((v, event) -> {
            if (binding.equipIdSpinnerBar.getAdapter() != null) {
                binding.equipIdSpinnerBar.showDropDown();
            }
            return false;
        });

    }

    @Override
    public void onResume() {
        super.onResume();
        requireView().requestLayout();
    }

    private void getBreakerEquipment(String breaker, String voltage) {
        Bundle bundle = this.getArguments();
        if (bundle == null) bundle = new Bundle();
        JsonObject jsonObject = new JsonObject();
        if (isExistingLine) {
            jsonObject.addProperty("Type", "Equipment");
            jsonObject.addProperty("Subtype", breaker);
            jsonObject.addProperty("UserType", prefManager.getUserType());
            String bundleUploadId = bundle.getString("UploadId", uploadId);
            if (!TextUtils.isEmpty(bundleUploadId)) {
                jsonObject.addProperty("UploadId", bundleUploadId);
            } else if (!TextUtils.isEmpty(applicationId)) {
                jsonObject.addProperty("application_id", applicationId);
                jsonObject.addProperty("filename", fileName);
            }
        } else {
            jsonObject.addProperty("Type", "Voltage");
            String getVoltage = voltage != null ? voltage.replaceAll("[^0-9.]", "") : "";
            jsonObject.addProperty("Voltage", getVoltage);
            jsonObject.addProperty("Subtype", breaker);
            jsonObject.addProperty("UserType", prefManager.getUserType());
            String bundleUploadId = bundle.getString("UploadId", uploadId);
            if (!TextUtils.isEmpty(bundleUploadId)) {
                jsonObject.addProperty("UploadId", bundleUploadId);
            } else if (!TextUtils.isEmpty(applicationId)) {
                jsonObject.addProperty("application_id", applicationId);
                jsonObject.addProperty("filename", fileName);
            }
        }
        Retrofit retrofit = RetrofitClient.getClient(requireContext());
        ApiInterface apiInterface = retrofit.create(ApiInterface.class);
        Call<EquipmentModel> call = apiInterface.getSXSTEquipment(jsonObject);
        call.enqueue(new Callback<EquipmentModel>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onResponse(@NonNull Call<EquipmentModel> call, @NonNull Response<EquipmentModel> response) {
                if (response.code() == 200) {
                    binding.shimmerLayout.stopShimmer();
                    binding.shimmerLayout.setVisibility(View.GONE);
                    binding.cableInfoLayout.setVisibility(View.VISIBLE);
                    EquipmentModel equipmentModel = response.body();
                    assert equipmentModel != null;
                    java.util.List<String> equipmentId = null;
                    if (equipmentModel.getEquipmentId() != null && !equipmentModel.getEquipmentId().isEmpty()) {
                        equipmentId = equipmentModel.getEquipmentId();
                    } else if (equipmentModel.getAllEquipmentId() != null && equipmentModel.getAllEquipmentId().getEquipmentId() != null && !equipmentModel.getAllEquipmentId().getEquipmentId().isEmpty()) {
                        equipmentId = equipmentModel.getAllEquipmentId().getEquipmentId();
                    }

                    if (equipmentId != null && !equipmentId.isEmpty()) {
                        ArrayAdapter<String> adapters = new ArrayAdapter<>(requireContext(), R.layout.custom_spinner, equipmentId);
                        binding.equipIdSpinnerBar.setAdapter(adapters);
                        binding.equipIdSpinnerBar.setText(equipmentId.get(0), false);
                    }
                } else {
                    binding.shimmerLayout.stopShimmer();
                    binding.shimmerLayout.setVisibility(View.GONE);
                    binding.cableInfoLayout.setVisibility(View.VISIBLE);
                    @SuppressLint("InflateParams")
                    View layout = LayoutInflater.from(requireContext()).inflate(R.layout.toast_layout, null);
                    TextView Ok = layout.findViewById(R.id.okBtn);
                    @SuppressLint({"MissingInflatedId", "LocalSuppress"})
                    TextView header = layout.findViewById(R.id.headerTv);
                    @SuppressLint({"MissingInflatedId", "LocalSuppress"})
                    TextView description = layout.findViewById(R.id.descripTv);
                    header.setText(response.message() + " - " + response.code());
                    description.setText(requireContext().getString(R.string.error_msg));
                    Ok.setOnClickListener(v -> {
                        getBreakerEquipment(breaker, voltage);
                    });
                    Toast toast = new Toast(requireContext());
                    toast.setGravity(Gravity.FILL_HORIZONTAL | Gravity.BOTTOM, 0, 0);
                    toast.setDuration(Toast.LENGTH_LONG);
                    toast.setView(layout);
                    toast.show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<EquipmentModel> call, @NonNull Throwable t) {
                binding.shimmerLayout.stopShimmer();
                binding.shimmerLayout.setVisibility(View.GONE);
                binding.cableInfoLayout.setVisibility(View.VISIBLE);
                @SuppressLint("InflateParams")
                View layout = LayoutInflater.from(requireContext()).inflate(R.layout.toast_layout, null);
                TextView Ok = layout.findViewById(R.id.okBtn);
                @SuppressLint({"MissingInflatedId", "LocalSuppress"})
                TextView header = layout.findViewById(R.id.headerTv);
                @SuppressLint({"MissingInflatedId", "LocalSuppress"})
                TextView description = layout.findViewById(R.id.descripTv);
                header.setText(requireContext().getString(R.string.error));
                description.setText(requireContext().getString(R.string.error_msg));
                Ok.setOnClickListener(v -> {
                    getBreakerEquipment(breaker, voltage);
                });
                Toast toast = new Toast(requireContext());
                toast.setGravity(Gravity.FILL_HORIZONTAL | Gravity.BOTTOM, 0, 0);
                toast.setDuration(Toast.LENGTH_LONG);
                toast.setView(layout);
                toast.show();
            }
        });
    }

    @RequiresApi(api = Build.VERSION_CODES.VANILLA_ICE_CREAM)
    private void checkDetails() {
        binding.deviceNumbersEdt.setError(null);
        boolean isCancel = false;
        View focusView = null;

        if (binding.deviceNumbersEdt.getText().toString().isEmpty()) {
            binding.deviceNumbersEdt.setError(Html.fromHtml("<font color='red'>Please Enter Device Number</font>"));
            focusView = binding.deviceNumbersEdt;
            isCancel = true;
        }

        if (isCancel) {
            focusView.requestFocus();
        } else {
            if (binding != null && binding.deviceNumbersEdt.getText() != null && binding.locationSpinnersBar.getText() != null && !TextUtils.isEmpty(binding.locationSpinnersBar.getText()) && binding.statusSpinnersBar.getText() != null && !TextUtils.isEmpty(binding.statusSpinnersBar.getText()) && binding.stateSpinnerBar.getText() != null && !TextUtils.isEmpty(binding.stateSpinnerBar.getText()) && binding.equipIdSpinnerBar.getText() != null && !TextUtils.isEmpty(binding.equipIdSpinnerBar.getText())) {
                Bundle bundle = new Bundle();
                String deviceNumber = binding.deviceNumbersEdt.getText().toString().trim();
                if (!deviceNumber.toUpperCase(Locale.US).startsWith("SG_")) {
                    deviceNumber = "SG_" + deviceNumber;
                }
                bundle.putString("DeviceNumber", deviceNumber.toUpperCase(Locale.US));
                bundle.putString("DeviceType", "Breaker");
                bundle.putString("Length", "0");
                String selectedLoc = binding.locationSpinnersBar.getText().toString().trim();
                if (selectedLoc.equals("At ToNode")) {
                    bundle.putString("Location", "2");
                } else if (selectedLoc.equals("At Middle")) {
                    bundle.putString("Location", "0");
                } else {
                    bundle.putString("Location", "1");
                }

                String selectedStatus = binding.statusSpinnersBar.getText().toString().trim();
                bundle.putString("ConnectionStatus", selectedStatus.equalsIgnoreCase("Connected") ? "Connected" : "Disconnected");
                bundle.putString("Status", selectedStatus.equalsIgnoreCase("Connected") ? "0" : "1");
                bundle.putString("NormalStatus", "1");
                
                String selectedState = binding.stateSpinnerBar.getText().toString().trim();
                if (selectedState.equalsIgnoreCase("Open")) {
                    bundle.putString("ClosedPhase", "0");
                } else {
                    bundle.putString("ClosedPhase", "7");
                }
                
                bundle.putString("EquipmentId", binding.equipIdSpinnerBar.getText().toString());

                Args.setBreakerParameter(bundle);
            }

        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (binding != null) {
            binding.shimmerLayout.stopShimmer();
        }
    }

}
