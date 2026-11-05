package com.techlabs.apdcl.view.newConnection;

import android.annotation.SuppressLint;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.snackbar.Snackbar;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.Args;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.Utils.ResponseDataUtils;
import com.techlabs.apdcl.databinding.FragmentSectionalizerBinding;
import com.techlabs.apdcl.models.EquipmentModel;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SectionalizerFragment extends Fragment {

    private FragmentSectionalizerBinding binding;
    private final String[] location = {"At FromNode", "At ToNode", "At Middle"};
    private final String[] status = {"Connected", "DisConnected"};
    private final String[] normalStatus = {"Closed", "Open"};
    private final String networkId;
    private final String applicationId;
    private final String voltage;
    private PrefManager prefManager;
    private String[] equipArray;

    public SectionalizerFragment(String networkId, String applicationId, String voltage) {
        this.networkId = networkId;
        this.applicationId = applicationId;
        this.voltage = voltage;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentSectionalizerBinding.inflate(inflater, container, false);
        prefManager = new PrefManager(getActivity());
        return binding.getRoot();
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.deviceNumberEdt.setText("SECT_");
        binding.workTaskTv.setText(prefManager.getApplicationID());
        binding.addTaskBtn.setOnClickListener(v -> TaskDialogHelper.showTaskDialog(requireContext(), prefManager, "Sectionalizer"));

        ArrayAdapter<String> statusAdapters = new ArrayAdapter<>(requireActivity(), R.layout.custom_spinner, status);
        binding.statusSpinnerBar.setAdapter(statusAdapters);

        ArrayAdapter<String> normalStatusAdapters = new ArrayAdapter<>(requireActivity(), R.layout.custom_spinner, normalStatus);
        binding.normalStatusSpinnerBar.setAdapter(normalStatusAdapters);

        ArrayAdapter<String> locationAdapters = new ArrayAdapter<>(requireActivity(), R.layout.custom_spinner, location);
        binding.locationSpinnerBar.setAdapter(locationAdapters);

        if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(requireActivity())) {
            getSectionalizerEquipment(networkId, "Sectionalizer");
        } else {
            Snackbar.make(binding.getRoot(), "No Internet Connection", Snackbar.LENGTH_LONG).show();
        }

        Args.getNSCIsSectionalizerValidate().observe(getViewLifecycleOwner(), aBoolean -> {
            if (aBoolean) {
                checkDetails();
            }
        });
    }

    private void getSectionalizerEquipment(String networkId, String subtype) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("NetworkId", networkId);
        jsonObject.addProperty("Type", "Voltage");
        jsonObject.addProperty("Subtype", subtype);
        jsonObject.addProperty("UserType", prefManager.getUserType());
        jsonObject.addProperty("Voltage", /*voltage.trim()*/"11");
        if (prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")) {
            jsonObject.addProperty("application_id", prefManager.getApplicationID());
            jsonObject.addProperty("filename", prefManager.getFileName());
        } else {
            jsonObject.addProperty("CYMDBNET", prefManager.getDBName());
        }
        ApiInterface apiInterface = RetrofitClient.getClient(requireContext()).create(ApiInterface.class);
        Call<EquipmentModel> call;
        if (prefManager.getEditMode().equalsIgnoreCase("SXST") || (prefManager.getEditMode().equalsIgnoreCase("NSC_SXST"))) {
            call = apiInterface.getSXSTEquipment(jsonObject);
        } else {
            call = apiInterface.getEquipmentData(jsonObject);
        }
        call.enqueue(new Callback<EquipmentModel>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onResponse(@NonNull Call<EquipmentModel> call, @NonNull Response<EquipmentModel> response) {
                if (!isAdded() || binding == null) return;
                if (response.code() == 200) {
                    EquipmentModel equipmentModel = response.body();
                    if (equipmentModel != null && equipmentModel.getEquipmentId() != null && !equipmentModel.getEquipmentId().isEmpty()) {
                        equipArray = equipmentModel.getEquipmentId().toArray(new String[0]);
                        ArrayAdapter<String> adapters = new ArrayAdapter<>(requireContext(), R.layout.custom_spinner, equipArray);
                        binding.equipIdSpinnerBar.setAdapter(adapters);
                    } else {
                        equipArray = new String[]{"DEFAULT"};
                        ArrayAdapter<String> adapters = new ArrayAdapter<>(requireContext(), R.layout.custom_spinner, equipArray);
                        binding.equipIdSpinnerBar.setAdapter(adapters);
                    }
                } else {
                    @SuppressLint("InflateParams")
                    View layout = LayoutInflater.from(requireContext()).inflate(R.layout.toast_layout, null);
                    TextView Ok = layout.findViewById(R.id.okBtn);
                    @SuppressLint({"MissingInflatedId", "LocalSuppress"})
                    TextView header = layout.findViewById(R.id.headerTv);
                    @SuppressLint({"MissingInflatedId", "LocalSuppress"})
                    TextView description = layout.findViewById(R.id.descripTv);
                    header.setText(response.message() + " - " + response.code());
                    description.setText(requireContext().getString(R.string.error_msg));
                    Ok.setOnClickListener(v -> getSectionalizerEquipment(networkId, subtype));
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
                @SuppressLint("InflateParams")
                View layout = LayoutInflater.from(requireContext()).inflate(R.layout.toast_layout, null);
                TextView Ok = layout.findViewById(R.id.okBtn);
                @SuppressLint({"MissingInflatedId", "LocalSuppress"})
                TextView header = layout.findViewById(R.id.headerTv);
                @SuppressLint({"MissingInflatedId", "LocalSuppress"})
                TextView description = layout.findViewById(R.id.descripTv);
                header.setText(requireContext().getString(R.string.error));
                description.setText(requireContext().getString(R.string.error_msg));
                Ok.setOnClickListener(v -> getSectionalizerEquipment(networkId, subtype));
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

    private void checkDetails() {
        if (binding != null && binding.equipIdSpinnerBar.getSelectedItem() != null && binding.deviceNumberEdt.getText() != null && binding.statusSpinnerBar.getSelectedItem() != null && binding.normalStatusSpinnerBar.getSelectedItem() != null && binding.locationSpinnerBar.getSelectedItem() != null) {
            Bundle bundle = new Bundle();
            bundle.putString("DeviceNumber", binding.deviceNumberEdt.getText().toString());
            bundle.putString("DeviceType", "Sectionalizer");
            if (binding.locationSpinnerBar.getSelectedItem().equals("At ToNode")) {
                bundle.putString("Location", "2");
            } else if (binding.locationSpinnerBar.getSelectedItem().equals("At FromNode")) {
                bundle.putString("Location", "1");
            } else {
                bundle.putString("Location", "0");
            }

            bundle.putString("NormalStatus", binding.normalStatusSpinnerBar.getSelectedItem().toString());
            bundle.putString("ConnectionStatus", binding.statusSpinnerBar.getSelectedItem().toString());
            bundle.putString("EquipmentID", binding.equipIdSpinnerBar.getSelectedItem().toString());

            Args.setNSCSectionalizerParameter(bundle);
        }
    }
}
