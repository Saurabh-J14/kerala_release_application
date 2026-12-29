package com.techlabs.apdcl.view.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.LoadFlowArgument;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.databinding.FragmentLoadingLimitsBinding;
import com.techlabs.apdcl.databinding.ItemLoadingLimitRowBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// Load Flow > Loading Limits tab
public class LoadingLimitsFragment extends Fragment {

    private FragmentLoadingLimitsBinding binding;
    private LoadFlowArgument mListener;
    private PrefManager prefManager;
    private final String[] LimitCategory = {"Nominal", "Planning", "Emergency", "Level 4", "Level 5"};
    private final String[] EquipmentRatings = {"Nominal", "Summer", "Winter", "Summer Emergency", "Winter Emergency"};
    private final String[] ProtectiveDeviceRatings = {"Rated Continuous Current"};
    private final String[] EquipmentTypes = {"Conductor", "Cable", "Source", "Regulator", "Transformer", "Auto Transformer",
            "Phase-Shifting Trasformer", "Grounding Transformer", "Synchronous Generator", "Induction Generator",
            "Electronically Coupled Generator", "Photovoltaic", "Mirco-turbine", "SOFC", "Induction Motor", "Synchronous Motor",
            "WECS", "BESS", "Series Capacitor/Reactor", "Shunt Capacitor/Reactor", "Fuse", "Recloser", "LVCB", "Breaker",
            "Switch", "Sectionalizer", "Network Protector", "Miscellaneous", "Busway", "Spot/Distributed Load", "Nodes/ Buses"};

    public LoadingLimitsFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        try {
            mListener = (LoadFlowArgument) getActivity();
        } catch (ClassCastException e) {
            throw new ClassCastException(getActivity() + " must implement BottomSheetListener");
        }
        binding = FragmentLoadingLimitsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        prefManager = new PrefManager(getActivity());
        binding.equipmentRatingsSpinner.setAdapter(new ArrayAdapter<>(requireActivity(), R.layout.custom_spinner, EquipmentRatings));
        binding.protectiveDeviceRatingsSpinner.setAdapter(new ArrayAdapter<>(requireActivity(), R.layout.custom_spinner, ProtectiveDeviceRatings));
        binding.loadingLimitCategorySpinner.setAdapter(new ArrayAdapter<>(requireActivity(), R.layout.custom_spinner, LimitCategory));
        // the limit category is one setting, shown on the Loading Limits and Voltage Limits tabs
        binding.loadingLimitCategorySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                binding.limitValueHeader.setText(LimitCategory[position] + " (%)");
                Spinner otherTab = view.getRootView().findViewById(R.id.limitCategorySpinner);
                if (otherTab != null) otherTab.setSelection(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        for (String type : EquipmentTypes) {
            ItemLoadingLimitRowBinding row = ItemLoadingLimitRowBinding.inflate(getLayoutInflater(), binding.loadingLimitsContainer, false);
            row.limitEnableCb.setText(type);
            binding.loadingLimitsContainer.addView(row.getRoot());
        }
    }

    public void sendJsonObjectToActivity(LoadFlowArgument mListener) {
        JsonObject jsonObject = new JsonObject();
        JsonObject dashBoardJsonObject = new JsonObject();
        Bundle bundle = this.getArguments();
        if (bundle != null && bundle.get("Network") != null) {
            List<String> list = new ArrayList<String>((ArrayList<String>) Objects.requireNonNull(bundle.get("Network")));
            JsonArray jsonArray = new Gson().toJsonTree(list).getAsJsonArray();
            jsonObject.add("NetworkId", jsonArray);
            dashBoardJsonObject.add("NetworkId", jsonArray);
            dashBoardJsonObject.addProperty("UserType", prefManager.getUserType());
            jsonObject.addProperty("Username", prefManager.getUserName());
            jsonObject.addProperty("CYMDBNET", prefManager.getDBName());
            android.content.Intent intent = getActivity().getIntent();
            if (intent != null && "SXST".equals(intent.getStringExtra("Type"))) {
                jsonObject.addProperty("Loadflowtype", "SXST");
                jsonObject.addProperty("id", intent.getStringExtra("id") != null ? intent.getStringExtra("id") : intent.getStringExtra("ID"));
            } else {
                jsonObject.addProperty("Loadflowtype", "Database");
            }
            jsonObject.addProperty("method", "NewtonRaphsonUnbalanced");
            jsonObject.addProperty("Tolerance", "0.1");
            jsonObject.addProperty("Iterations", "60");
            jsonObject.addProperty("AmbientTemperature", "25");
            jsonObject.addProperty("hour", "12");
            jsonObject.addProperty("minute", "0");
            jsonObject.addProperty("TransformerTapOperationMode", "Normal");
            // this tab: Equipment Ratings / Protective Device Ratings (dropdown position)
            jsonObject.addProperty("EquipmentRatings", String.valueOf(binding.equipmentRatingsSpinner.getSelectedItemPosition()));
            jsonObject.addProperty("ProtectiveDeviceRatings", String.valueOf(binding.protectiveDeviceRatingsSpinner.getSelectedItemPosition()));

            JsonObject loadflowParams = new JsonObject();
            JsonObject loadScaling = new JsonObject();
            loadScaling.addProperty("Mode", "Global");
            loadScaling.addProperty("P", 100.0);
            loadScaling.addProperty("Q", 100.0);
            loadflowParams.add("LoadFlowLoadScalingFactors", loadScaling);
            JsonObject motorScaling = new JsonObject();
            motorScaling.addProperty("Mode", "UserIndividualSettings");
            loadflowParams.add("LoadFlowMotorScalingFactors", motorScaling);
            JsonObject generationScaling = new JsonObject();
            generationScaling.addProperty("Mode", "UserIndividualSettings");
            loadflowParams.add("LoadFlowGenerationScalingFactors", generationScaling);
            loadflowParams.addProperty("FixedCapStatus", true);
            loadflowParams.addProperty("VoltageCapStatus", true);
            loadflowParams.addProperty("CurrentCapStatus", true);
            loadflowParams.addProperty("ReactiveCurrentCapStatus", true);
            loadflowParams.addProperty("KVARCapStatus", true);
            loadflowParams.addProperty("PowerFactorCapStatus", true);
            loadflowParams.addProperty("TemperatureCapStatus", true);
            loadflowParams.addProperty("TimeCapStatus", true);
            loadflowParams.addProperty("PythonScriptCapStatus", true);
            loadflowParams.addProperty("MultiStageSwitchableShuntStatus", true);
            loadflowParams.addProperty("SVCStatus", true);
            loadflowParams.addProperty("VARCompensatorStatus", true);
            loadflowParams.addProperty("InductionGeneratorStatus", true);
            loadflowParams.addProperty("SynchronousGeneratorStatus", true);
            loadflowParams.addProperty("ElectronicallyCoupledGeneratorStatus", true);
            loadflowParams.addProperty("WecsStatus", true);
            loadflowParams.addProperty("SofcStatus", true);
            loadflowParams.addProperty("PhotovoltaicStatus", true);
            loadflowParams.addProperty("MicroTurbineStatus", true);
            loadflowParams.addProperty("BESSStatus", true);
            loadflowParams.addProperty("InductionMotorStatus", true);
            loadflowParams.addProperty("SynchronousMotorStatus", true);
            loadflowParams.addProperty("RatingType", "Level1");
            // this tab: Apply Loading Limit Factors + one entry per equipment row
            loadflowParams.addProperty("ApplyLoadingLimitsFactors", binding.applyLoadingLimitFactorsCb.isChecked());
            JsonArray loadingLimits = new JsonArray();
            for (int i = 0; i < binding.loadingLimitsContainer.getChildCount(); i++) {
                ItemLoadingLimitRowBinding row = ItemLoadingLimitRowBinding.bind(binding.loadingLimitsContainer.getChildAt(i));
                String value = row.limitValueEdt.getText().toString().trim();
                JsonObject limit = new JsonObject();
                limit.addProperty("EquipmentType", row.limitEnableCb.getText().toString());
                limit.addProperty("Enable", row.limitEnableCb.isChecked());
                limit.addProperty("Value", value.matches("\\d+(\\.\\d+)?") ? Double.parseDouble(value) : 100.0);
                loadingLimits.add(limit);
            }
            loadflowParams.add("LoadingLimits", loadingLimits);
            loadflowParams.addProperty("UseGlobalVoltageLimits", false);
            JsonArray voltageRangeLimits = new JsonArray();
            double[][] voltageRanges = {{1.0, 105.0, 95.0}, {100.0, 105.0, 97.5}, {1000.0, 105.0, 97.5}};
            for (double[] range : voltageRanges) {
                JsonObject overLimit = new JsonObject();
                overLimit.addProperty("VoltageRangeUpperLimit", range[0]);
                overLimit.addProperty("Condition", "Over-Voltage");
                overLimit.addProperty("Enable", true);
                overLimit.addProperty("Value", range[1]);
                voltageRangeLimits.add(overLimit);
                JsonObject underLimit = new JsonObject();
                underLimit.addProperty("VoltageRangeUpperLimit", range[0]);
                underLimit.addProperty("Condition", "Under-Voltage");
                underLimit.addProperty("Enable", true);
                underLimit.addProperty("Value", range[2]);
                voltageRangeLimits.add(underLimit);
            }
            loadflowParams.add("VoltageRangeLimits", voltageRangeLimits);
            jsonObject.add("LoadflowParams", loadflowParams);
            if (mListener != null) {
                mListener.onJsonObjectReceived(jsonObject, dashBoardJsonObject, list);
            }
        }
    }
}
