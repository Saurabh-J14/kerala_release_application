package com.techlabs.apdcl.view.sxst.device;

import android.annotation.SuppressLint;
import android.os.Build;
import android.os.Bundle;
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
import androidx.lifecycle.Observer;

import com.google.android.material.snackbar.Snackbar;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.Args;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.Utils.ResponseDataUtils;
import com.techlabs.apdcl.databinding.FragmentTransformerDialogBinding;
import com.techlabs.apdcl.models.EquipmentModel;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class TransformerDialogFragment extends Fragment {

    private final String[] locations = {"At FromNode", "At ToNode", "At Middle"};
    private final String[] status = {"Connected", "DisConnected"};
    private final String networkId;
    private final String uploadId;
    private final String applicationId;
    private final String fileName;
    private FragmentTransformerDialogBinding binding;
    private PrefManager prefManager;
    private int location;
    private String voltage;
    private boolean isExistingLine = false;

    public void setExistingLine(boolean existingLine) {
        this.isExistingLine = existingLine;
    }

    public TransformerDialogFragment(String networkId, int location, String voltage, String uploadId) {
        this(networkId, location, voltage, uploadId, null, null);
    }

    public TransformerDialogFragment(String networkId, int location, String voltage, String uploadId, String applicationId, String fileName) {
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
        binding = FragmentTransformerDialogBinding.inflate(inflater, container, false);
        prefManager = new PrefManager(getActivity());
        return binding.getRoot();
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.shimmerLayout.startShimmer();
        binding.shimmerLayout.setVisibility(View.VISIBLE);
        binding.dtInfoLayout.setVisibility(View.GONE);
        binding.deviceNumberEdt.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(android.text.Editable s) {
                Args.deviceNumberChanged.setValue(s.toString());
            }
        });
        Args.deviceNumberChanged.setValue(binding.deviceNumberEdt.getText().toString());

        ArrayAdapter<String> statusAdapters = new ArrayAdapter<>(requireActivity(), R.layout.custom_spinner, status);
        binding.statusSpinnerBar.setAdapter(statusAdapters);
        binding.statusSpinnerBar.setText("Connected", false);
        binding.statusSpinnerBar.setThreshold(0);
        binding.statusSpinnerBar.setOnTouchListener((v, event) -> {
            if (binding.statusSpinnerBar.getAdapter() != null) {
                binding.statusSpinnerBar.showDropDown();
            }
            return false;
        });

        ArrayAdapter<String> locationAdapters = new ArrayAdapter<>(requireActivity(), R.layout.custom_spinner, locations);
        binding.locationSpinnerBar.setAdapter(locationAdapters);
        binding.locationSpinnerBar.setThreshold(0);
        binding.locationSpinnerBar.setOnTouchListener((v, event) -> {
            if (binding.locationSpinnerBar.getAdapter() != null) {
                binding.locationSpinnerBar.showDropDown();
            }
            return false;
        });

        if (location == -1) {
            binding.locationSpinnerBar.setText("At Middle", false);
            binding.locationSpinnerBar.setEnabled(false);
        } else if (location != 0) {
            if (location == 1) {
                binding.locationSpinnerBar.setText("At FromNode", false);
            } else {
                binding.locationSpinnerBar.setText("At ToNode", false);
            }
        } else {
            binding.locationSpinnerBar.setText("At FromNode", false);
        }

        if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(requireActivity())) {
            getTransformerEquipment("Transformer", voltage);
        } else {
            Snackbar.make(binding.getRoot(), "No Internet Connection", Snackbar.LENGTH_LONG).show();
        }

        Args.getIsTransformerValidate().observe(getViewLifecycleOwner(), new Observer<Boolean>() {
            @RequiresApi(api = Build.VERSION_CODES.VANILLA_ICE_CREAM)
            @Override
            public void onChanged(Boolean aBoolean) {
                if (aBoolean) {
                    checkDetails();
                }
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

    private void getTransformerEquipment(String transformer, String voltage) {
        Bundle bundle = this.getArguments();
        if (bundle == null) bundle = new Bundle();
        JsonObject jsonObject = new JsonObject();
        if (isExistingLine) {
            jsonObject.addProperty("Type", "Equipment");
            jsonObject.addProperty("Subtype", transformer);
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
            jsonObject.addProperty("Subtype", transformer);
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
                    binding.dtInfoLayout.setVisibility(View.VISIBLE);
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
                    binding.dtInfoLayout.setVisibility(View.VISIBLE);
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
                        getTransformerEquipment(transformer, voltage);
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
                binding.dtInfoLayout.setVisibility(View.VISIBLE);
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
                    getTransformerEquipment(transformer, voltage);
                });
                Toast toast = new Toast(requireContext());
                toast.setGravity(Gravity.FILL_HORIZONTAL | Gravity.BOTTOM, 0, 0);
                toast.setDuration(Toast.LENGTH_LONG);
                toast.setView(layout);
                toast.show();
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        requireView().requestLayout();
    }

    @RequiresApi(api = Build.VERSION_CODES.VANILLA_ICE_CREAM)
    private void checkDetails() {
        if (binding != null && binding.equipIdSpinnerBar.getText() != null /*&& !binding.equipIdSpinnerBar.getText().isEmpty()*/ && binding.deviceNumberEdt.getText() != null && binding.locationSpinnerBar.getText() != null && !TextUtils.isEmpty(binding.locationSpinnerBar.getText()) && binding.statusSpinnerBar.getText() != null && !TextUtils.isEmpty(binding.statusSpinnerBar.getText())) {
            Bundle bundle = new Bundle();
            bundle.putString("DeviceNumber", binding.deviceNumberEdt.getText().toString());
            bundle.putString("DeviceType", "Transformer");
            String selectedLoc = binding.locationSpinnerBar.getText().toString().trim();
            if (selectedLoc.equals("At ToNode")) {
                bundle.putString("Location", "2");
            } else if (selectedLoc.equals("At Middle")) {
                bundle.putString("Location", "0");
            } else {
                bundle.putString("Location", "1");
            }

            String selectedStatus = binding.statusSpinnerBar.getText().toString().trim();
            bundle.putString("Status", selectedStatus.equalsIgnoreCase("Connected") ? "0" : "1");

            if (!binding.dtNameEdt.getText().toString().trim().isEmpty()) {
                bundle.putString("dtName", binding.dtNameEdt.getText().toString().trim());
            } else {
                bundle.putString("dtName", "");
            }
            bundle.putString("EquipmentID", binding.equipIdSpinnerBar.getText().toString());

            Args.setTransformerParameter(bundle);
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