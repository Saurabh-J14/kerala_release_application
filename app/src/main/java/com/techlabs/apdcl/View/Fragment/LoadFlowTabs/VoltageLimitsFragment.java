package com.techlabs.apdcl.View.Fragment.LoadFlowTabs;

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
import com.techlabs.apdcl.databinding.FragmentVoltageLimitsBinding;
import com.techlabs.apdcl.databinding.ItemVoltageRangeRowBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class VoltageLimitsFragment extends Fragment {

    private FragmentVoltageLimitsBinding binding;
    private PrefManager prefManager;
    private final String[] LimitCategory = {"Nominal", "Planning", "Emergency", "Level 4", "Level 5"};
    private final String[] SystemVoltageLimits = {"Global limits", "By voltage range"};
    private final double[][] DefaultRanges = {{1.0, 105.0, 95.0, 105.8, 91.7}, {100.0, 105.0, 97.5, 105.8, 95.0}, {1000.0, 105.0, 97.5, 105.8, 95.0}};

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentVoltageLimitsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        prefManager = new PrefManager(getActivity());
        binding.limitCategorySpinner.setAdapter(new ArrayAdapter<>(requireActivity(), R.layout.custom_spinner, LimitCategory));
        binding.limitCategorySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                Spinner otherTab = view.getRootView().findViewById(R.id.loadingLimitCategorySpinner);
                if (otherTab != null) otherTab.setSelection(position);
                for (int i = 0; i < binding.voltageRangeContainer.getChildCount(); i++) {
                    ItemVoltageRangeRowBinding row = ItemVoltageRangeRowBinding.bind(binding.voltageRangeContainer.getChildAt(i));
                    row.overVoltageEdt.setText(String.valueOf(DefaultRanges[i]["Emergency".equals(LimitCategory[position]) ? 3 : 1]));
                    row.underVoltageEdt.setText(String.valueOf(DefaultRanges[i]["Emergency".equals(LimitCategory[position]) ? 4 : 2]));
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        binding.systemVoltageLimitsSpinner.setAdapter(new ArrayAdapter<>(requireActivity(), R.layout.custom_spinner, SystemVoltageLimits));
        binding.systemVoltageLimitsSpinner.setSelection(1);
        for (double[] range : DefaultRanges) {
            ItemVoltageRangeRowBinding row = ItemVoltageRangeRowBinding.inflate(getLayoutInflater(), binding.voltageRangeContainer, false);
            row.upperLimitEdt.setText(String.valueOf(range[0]));
            row.overVoltageEdt.setText(String.valueOf(range[1]));
            row.underVoltageEdt.setText(String.valueOf(range[2]));
            binding.voltageRangeContainer.addView(row.getRoot());
        }
        binding.systemVoltageLimitsSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                binding.globalLimitsLayout.setVisibility(position == 0 ? View.VISIBLE : View.GONE);
                binding.rangeLimitsLayout.setVisibility(position == 1 ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    public void sendJsonObjectToActivity(LoadFlowArgument mListener) {
        JsonObject jsonObject = new JsonObject();
        JsonObject dashBoardJsonObject = new JsonObject();
        Bundle bundle = this.getArguments();
        if (bundle != null && bundle.get("Network") != null) {
            List<String> list = new ArrayList<>((ArrayList<String>) Objects.requireNonNull(bundle.get("Network")));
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
            jsonObject.addProperty("EquipmentRatings", "0");
            jsonObject.addProperty("ProtectiveDeviceRatings", "0");

            JsonObject LoadFlowParams = new JsonObject();
            JsonObject loadScaling = new JsonObject();
            loadScaling.addProperty("Mode", "Global");
            loadScaling.addProperty("P", 100.0);
            loadScaling.addProperty("Q", 100.0);
            LoadFlowParams.add("LoadFlowLoadScalingFactors", loadScaling);
            JsonObject motorScaling = new JsonObject();
            motorScaling.addProperty("Mode", "UserIndividualSettings");
            LoadFlowParams.add("LoadFlowMotorScalingFactors", motorScaling);
            JsonObject generationScaling = new JsonObject();
            generationScaling.addProperty("Mode", "UserIndividualSettings");
            LoadFlowParams.add("LoadFlowGenerationScalingFactors", generationScaling);
            LoadFlowParams.addProperty("FixedCapStatus", true);
            LoadFlowParams.addProperty("VoltageCapStatus", true);
            LoadFlowParams.addProperty("CurrentCapStatus", true);
            LoadFlowParams.addProperty("ReactiveCurrentCapStatus", true);
            LoadFlowParams.addProperty("KVARCapStatus", true);
            LoadFlowParams.addProperty("PowerFactorCapStatus", true);
            LoadFlowParams.addProperty("TemperatureCapStatus", true);
            LoadFlowParams.addProperty("TimeCapStatus", true);
            LoadFlowParams.addProperty("PythonScriptCapStatus", true);
            LoadFlowParams.addProperty("MultiStageSwitchableShuntStatus", true);
            LoadFlowParams.addProperty("SVCStatus", true);
            LoadFlowParams.addProperty("VARCompensatorStatus", true);
            LoadFlowParams.addProperty("InductionGeneratorStatus", true);
            LoadFlowParams.addProperty("SynchronousGeneratorStatus", true);
            LoadFlowParams.addProperty("ElectronicallyCoupledGeneratorStatus", true);
            LoadFlowParams.addProperty("WecsStatus", true);
            LoadFlowParams.addProperty("SofcStatus", true);
            LoadFlowParams.addProperty("PhotovoltaicStatus", true);
            LoadFlowParams.addProperty("MicroTurbineStatus", true);
            LoadFlowParams.addProperty("BESSStatus", true);
            LoadFlowParams.addProperty("InductionMotorStatus", true);
            LoadFlowParams.addProperty("SynchronousMotorStatus", true);
            LoadFlowParams.addProperty("RatingType", "Level" + (binding.limitCategorySpinner.getSelectedItemPosition() + 1));
            LoadFlowParams.addProperty("ApplyLoadingLimitsFactors", false);
            String[] equipmentTypes = {"Conductor", "Cable", "Source", "Regulator", "Transformer", "Auto Transformer",
                    "Phase-Shifting Trasformer", "Grounding Transformer", "Synchronous Generator", "Induction Generator",
                    "Electronically Coupled Generator", "Photovoltaic", "Mirco-turbine", "SOFC", "Induction Motor", "Synchronous Motor",
                    "WECS", "BESS", "Series Capacitor/Reactor", "Shunt Capacitor/Reactor", "Fuse", "Recloser", "LVCB", "Breaker",
                    "Switch", "Sectionalizer", "Network Protector", "Miscellaneous", "Busway", "Spot/Distributed Load", "Nodes/ Buses"};
            JsonArray loadingLimits = new JsonArray();
            for (String equipmentType : equipmentTypes) {
                JsonObject limit = new JsonObject();
                limit.addProperty("EquipmentType", equipmentType);
                limit.addProperty("Enable", true);
                limit.addProperty("Value", 100.0);
                loadingLimits.add(limit);
            }
            LoadFlowParams.add("LoadingLimits", loadingLimits);
            boolean useGlobalVoltageLimits = binding.systemVoltageLimitsSpinner.getSelectedItemPosition() == 0;
            LoadFlowParams.addProperty("UseGlobalVoltageLimits", useGlobalVoltageLimits);
            JsonArray voltageRangeLimits = new JsonArray();
            if (useGlobalVoltageLimits) {
                String over = binding.globalOverVoltageEdt.getText().toString().trim();
                String under = binding.globalUnderVoltageEdt.getText().toString().trim();
                JsonObject overLimit = new JsonObject();
                overLimit.addProperty("Condition", "Over-Voltage");
                overLimit.addProperty("Enable", true);
                overLimit.addProperty("Value", over.matches("\\d+(\\.\\d+)?") ? Double.parseDouble(over) : 105.0);
                voltageRangeLimits.add(overLimit);
                JsonObject underLimit = new JsonObject();
                underLimit.addProperty("Condition", "Under-Voltage");
                underLimit.addProperty("Enable", true);
                underLimit.addProperty("Value", under.matches("\\d+(\\.\\d+)?") ? Double.parseDouble(under) : 95.0);
                voltageRangeLimits.add(underLimit);
            } else {
                for (int i = 0; i < binding.voltageRangeContainer.getChildCount(); i++) {
                    ItemVoltageRangeRowBinding row = ItemVoltageRangeRowBinding.bind(binding.voltageRangeContainer.getChildAt(i));
                    String upper = row.upperLimitEdt.getText().toString().trim();
                    String over = row.overVoltageEdt.getText().toString().trim();
                    String under = row.underVoltageEdt.getText().toString().trim();
                    double upperLimit = upper.matches("\\d+(\\.\\d+)?") ? Double.parseDouble(upper) : DefaultRanges[i][0];
                    JsonObject overLimit = new JsonObject();
                    overLimit.addProperty("VoltageRangeUpperLimit", upperLimit);
                    overLimit.addProperty("Condition", "Over-Voltage");
                    overLimit.addProperty("Enable", true);
                    overLimit.addProperty("Value", over.matches("\\d+(\\.\\d+)?") ? Double.parseDouble(over) : DefaultRanges[i][1]);
                    voltageRangeLimits.add(overLimit);
                    JsonObject underLimit = new JsonObject();
                    underLimit.addProperty("VoltageRangeUpperLimit", upperLimit);
                    underLimit.addProperty("Condition", "Under-Voltage");
                    underLimit.addProperty("Enable", true);
                    underLimit.addProperty("Value", under.matches("\\d+(\\.\\d+)?") ? Double.parseDouble(under) : DefaultRanges[i][2]);
                    voltageRangeLimits.add(underLimit);
                }
            }
            LoadFlowParams.add("VoltageRangeLimits", voltageRangeLimits);
            jsonObject.add("LoadflowParams", LoadFlowParams);
            if (mListener != null) {
                mListener.onJsonObjectReceived(jsonObject, dashBoardJsonObject, list);
            }
        }
    }
}
