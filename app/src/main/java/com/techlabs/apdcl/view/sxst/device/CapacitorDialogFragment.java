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
import com.techlabs.apdcl.databinding.FragmentCapacitorDialogBinding;
import com.techlabs.apdcl.models.EquipmentModel;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;
import com.techlabs.apdcl.view.newConnection.TaskDialogHelper;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class CapacitorDialogFragment extends Fragment {

    private final String[] locations = {"At FromNode", "At ToNode", "At Middle"};
    private final String[] status = {"Connected", "Disconnected"};
    private final String networkId;
    private final int location;
    private String voltage;
    private boolean isExistingLine = false;
    private FragmentCapacitorDialogBinding binding;
    private PrefManager prefManager;

    public void setExistingLine(boolean existingLine) {this.isExistingLine = existingLine;}

    public CapacitorDialogFragment(String networkId, int location, String voltage) {
        this.networkId = networkId;
        this.location = location;
        this.voltage = voltage;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentCapacitorDialogBinding.inflate(inflater, container, false);
        prefManager = new PrefManager(requireActivity());
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
            binding.taskLayout.setVisibility(View.VISIBLE);
            binding.workTaskTv.setText(prefManager.getApplicationID());
            binding.addTaskBtn.setOnClickListener(v -> TaskDialogHelper.showTaskDialog(requireContext(), prefManager, "Capacitor"));
        }
        binding.shimmerLayout.startShimmer();
        binding.shimmerLayout.setVisibility(View.VISIBLE);
        binding.cableInfoLayout.setVisibility(View.GONE);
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
        Args.deviceNumberChanged.setValue(binding.deviceNumbersEdt.getText().toString());

        ArrayAdapter<String> statusAdapters = new ArrayAdapter<>(requireActivity(), R.layout.custom_spinner, status);
        binding.statusSpinnersBar.setAdapter(statusAdapters);

        ArrayAdapter<String> locationAdapters = new ArrayAdapter<>(requireActivity(), R.layout.custom_spinner, locations);
        binding.locationSpinnersBar.setAdapter(locationAdapters);

        if (location == -1) {
            binding.locationSpinnersBar.setSelection(2);
            binding.locationSpinnersBar.setEnabled(false);
        } else if (location != 0) {
            if (location == 1) {
                binding.locationSpinnersBar.setSelection(0);
            } else {
                binding.locationSpinnersBar.setSelection(1);
            }
        }

        if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(requireContext())) {
            getCapacitorEquipment("Shuntcapacitor", voltage);
        } else {
            Snackbar.make(binding.getRoot(), "No Internet Connection", Snackbar.LENGTH_LONG).setAction("Retry", new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(requireContext())) {
                        getCapacitorEquipment("Shuntcapacitor", voltage);
                    }
                }
            }).show();
        }

        Args.getIsCapacitorValidate().observe(getViewLifecycleOwner(), new Observer<Boolean>() {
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

    private void getCapacitorEquipment(String shunt, String voltage) {
        JsonObject jsonObject = new JsonObject();
        if (prefManager.getEditMode().equalsIgnoreCase("SXST") || prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
            jsonObject.addProperty("Type", "Equipment");
            jsonObject.addProperty("Subtype", shunt);
            jsonObject.addProperty("UserType", prefManager.getUserType());
            jsonObject.addProperty("application_id", prefManager.getApplicationID());
            jsonObject.addProperty("filename", prefManager.getFileName());
        } else {
            jsonObject.addProperty("Type", "Voltage");
            String getVoltage = voltage != null ? voltage.replaceAll("[^0-9.]", "") : "";
            jsonObject.addProperty("Voltage", getVoltage);
            jsonObject.addProperty("Subtype", shunt);
            jsonObject.addProperty("UserType", prefManager.getUserType());
            jsonObject.addProperty("UploadId", prefManager.getApplicationID());
        }
        Retrofit retrofit = RetrofitClient.getClient(requireContext());
        ApiInterface apiInterface = retrofit.create(ApiInterface.class);
        Call<EquipmentModel> call = apiInterface.getSXSTEquipment(jsonObject);
        call.enqueue(new Callback<EquipmentModel>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onResponse(@NonNull Call<EquipmentModel> call, @NonNull Response<EquipmentModel> response) {
                if (!isAdded() || binding == null) return;
                if (response.code() == 200) {
                    binding.shimmerLayout.stopShimmer();
                    binding.shimmerLayout.setVisibility(View.GONE);
                    binding.cableInfoLayout.setVisibility(View.VISIBLE);
                    EquipmentModel equipmentModel = response.body();
                    assert equipmentModel != null;
                    java.util.List<String> equipmentId = null;
                    if (equipmentModel != null) {
                        if (equipmentModel.getEquipmentId() != null && !equipmentModel.getEquipmentId().isEmpty()) {
                            equipmentId = equipmentModel.getEquipmentId();
                        } else if (equipmentModel.getAllEquipmentId() != null && equipmentModel.getAllEquipmentId().getEquipmentId() != null && !equipmentModel.getAllEquipmentId().getEquipmentId().isEmpty()) {
                            equipmentId = equipmentModel.getAllEquipmentId().getEquipmentId();
                        }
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
                        getCapacitorEquipment(shunt, voltage);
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
                if (!isAdded() || binding == null) return;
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
                    getCapacitorEquipment(shunt, voltage);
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
        if (binding != null && binding.deviceNumbersEdt.getText() != null && binding.locationSpinnersBar.getSelectedItem() != null && binding.statusSpinnersBar.getSelectedItem() != null && binding.equipIdSpinnerBar.getText() != null && !TextUtils.isEmpty(binding.equipIdSpinnerBar.getText())) {
            Bundle bundle = new Bundle();
            bundle.putString("DeviceNumber", binding.deviceNumbersEdt.getText().toString().trim());
            bundle.putString("DeviceType", "ShuntCapacitor");
            bundle.putString("Length", "0");
            String selectedLoc = binding.locationSpinnersBar.getSelectedItem().toString();
            if (selectedLoc.equals("At ToNode")) {
                bundle.putString("Location", "2");
            } else if (selectedLoc.equals("At Middle")) {
                bundle.putString("Location", "0");
            } else {
                bundle.putString("Location", "1");
            }

            String selectedStatus = binding.statusSpinnersBar.getSelectedItem().toString();
            bundle.putString("ConnectionStatus", selectedStatus);
            bundle.putString("Status", selectedStatus);

            String equipId = binding.equipIdSpinnerBar.getText().toString().trim();
            bundle.putString("EquipmentId", equipId);
            Args.setCapacitorParameter(bundle);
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