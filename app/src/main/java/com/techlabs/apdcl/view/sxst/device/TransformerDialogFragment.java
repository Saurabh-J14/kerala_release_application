package com.techlabs.apdcl.view.sxst.device;

import android.annotation.SuppressLint;
import android.os.Build;
import android.os.Bundle;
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

    private final String[] locations = {"At FromNode", "At ToNode"};
    private final String[] status = {"Connected", "DisConnected"};
    private final String networkId;
    private FragmentTransformerDialogBinding binding;
    private PrefManager prefManager;
    private int location;
    private String voltage;

    public TransformerDialogFragment(String networkId, int location, String voltage) {
        this.networkId = networkId;
        this.location = location;
        this.voltage = voltage;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentTransformerDialogBinding.inflate(inflater, container, false);
        prefManager = new PrefManager(getActivity());
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.shimmerLayout.startShimmer();
        binding.shimmerLayout.setVisibility(View.VISIBLE);
        binding.dtInfoLayout.setVisibility(View.GONE);

        ArrayAdapter<String> statusAdapters = new ArrayAdapter<>(requireActivity(), R.layout.custom_spinner, status);
        binding.statusSpinnerBar.setAdapter(statusAdapters);

        ArrayAdapter<String> locationAdapters = new ArrayAdapter<>(requireActivity(), R.layout.custom_spinner, locations);
        binding.locationSpinnerBar.setAdapter(locationAdapters);

        if (location != 0) {
            if (location == 1) {
                binding.locationSpinnerBar.setSelection(0);
            } else {
                binding.locationSpinnerBar.setSelection(1);
            }
        }

        if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(requireActivity())) {
            getTransformerEquipment(networkId, "Transformer", voltage);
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

    private void getTransformerEquipment(String networkId, String transformer, String voltage) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("NetworkId", networkId);
        jsonObject.addProperty("Type", "Voltage");
        jsonObject.addProperty("Voltage", voltage);
        jsonObject.addProperty("Subtype", transformer);
        jsonObject.addProperty("UserType", "Survey");
        jsonObject.addProperty("CYMDBNET", prefManager.getDBName());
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
                    if (!equipmentModel.getEquipmentId().isEmpty()) {
                        ArrayAdapter<String> adapters = new ArrayAdapter<>(requireContext(), R.layout.custom_spinner, equipmentModel.getEquipmentId());
                        binding.equipIdSpinnerBar.setAdapter(adapters);
                        binding.equipIdSpinnerBar.setText(equipmentModel.getEquipmentId().get(0), false);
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
                        getTransformerEquipment(networkId, transformer, voltage);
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
                    getTransformerEquipment(networkId, transformer, voltage);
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
        if (binding != null && binding.equipIdSpinnerBar.getText() != null /*&& !binding.equipIdSpinnerBar.getText().isEmpty()*/ && binding.deviceNumberEdt.getText() != null && binding.statusSpinnerBar.getSelectedItem() != null && binding.locationSpinnerBar.getSelectedItem() != null) {
            Bundle bundle = new Bundle();
            bundle.putString("DeviceNumber", binding.deviceNumberEdt.getText().toString());
            bundle.putString("DeviceType", "5");
            if (binding.locationSpinnerBar.getSelectedItem().equals("At ToNode")) {
                bundle.putString("Location", "2");
            } else {
                bundle.putString("Location", "1");
            }

            String selectedStatus = String.valueOf(binding.statusSpinnerBar.getSelectedItem()).trim();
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