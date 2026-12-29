package com.techlabs.apdcl.view.fragment;


import com.techlabs.apdcl.Utils.ResponseDataUtils;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.snackbar.Snackbar;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.LoadFlowArgument;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.databinding.FragmentControlsBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


public class ControlsFragment extends Fragment {

    private FragmentControlsBinding binding;
    private final String[] TransformerTabOperation = {"Normal Tap Operation", "Lock Tap at their Specified Position", "Disable Tap Changer", "Infinite Taps"};
    private final String[] RegulatorTabOperation = {"Normal Tap Operation", "Normal Tap Operation - Lowest Tap In Range",
            "Normal Tap Operation - Highest Tap In Range", "Infinite Taps",
            "Lock Taps At Their Specified Positions", "Disable Tap Changer"};
    private LoadFlowArgument mListener;
    private PrefManager prefManager;

    public ControlsFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        try {
            mListener = (LoadFlowArgument) getActivity();
        } catch (ClassCastException e) {
            throw new ClassCastException(getActivity() + " must implement BottomSheetListener");
        }
        binding = FragmentControlsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        prefManager = new PrefManager(getActivity());

        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireActivity(), R.layout.custom_spinner, TransformerTabOperation);
        binding.transformerTabOperation.setAdapter(adapter);
        ArrayAdapter<String> adapter1 = new ArrayAdapter<>(requireActivity(), R.layout.custom_spinner, RegulatorTabOperation);
        binding.regularTabOperation.setAdapter(adapter1);

        // Include: a tap on a heading opens or closes the check boxes under it
        for (int i = 0; i < binding.includeLayout.getChildCount(); i += 2) {
            TextView heading = (TextView) binding.includeLayout.getChildAt(i);
            View group = binding.includeLayout.getChildAt(i + 1);
            heading.setOnClickListener(v -> {
                group.setVisibility(group.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
                heading.setCompoundDrawablesRelativeWithIntrinsicBounds(group.getVisibility() == View.VISIBLE ? R.drawable.down_arrow : R.drawable.right_arrow, 0, 0, 0);
                ResponseDataUtils.fitPagerToPage(view.getRootView().findViewById(R.id.view_pager), 2);
            });
        }

       /* binding.okBtn.setOnClickListener(view1 -> {
            Bundle bundle = this.getArguments();
            sendJsonObjectToActivity();

        });

        binding.cancelBtn.setOnClickListener(view1 -> {
            JsonObject jsonObject = new JsonObject();
            JsonObject dashBoardJsonObject = new JsonObject();
            List<String> list = new ArrayList<>();
            jsonObject.addProperty("isLoadFlow", false);
            if (mListener != null) {
                mListener.onJsonObjectReceived(jsonObject, dashBoardJsonObject, list);
            }
        });*/

    }

    public void sendJsonObjectToActivity(LoadFlowArgument mListener) {
        // only Normal has a known server value, the others must not be sent as Normal
        if (binding.transformerTabOperation.getSelectedItemPosition() != 0) {
            Snackbar.make(binding.getRoot(), "This transformer tap operation is not available yet!", Snackbar.LENGTH_LONG).show();
            return;
        }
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

            String cymdbnet = prefManager.getDBName();
            if (cymdbnet != null && !cymdbnet.isEmpty() && !"null".equalsIgnoreCase(cymdbnet)) {
                jsonObject.addProperty("CYMDBNET", cymdbnet);
            } else {
                jsonObject.add("CYMDBNET", com.google.gson.JsonNull.INSTANCE);
            }

            android.content.Intent intent = getActivity().getIntent();
            boolean isSXST = intent != null && "SXST".equals(intent.getStringExtra("Type"));
            if (isSXST) {
                jsonObject.addProperty("Loadflowtype", "SXST");
                String idVal = intent.getStringExtra("id");
                if (idVal == null) idVal = intent.getStringExtra("ID");
                try {
                    assert idVal != null;
                    jsonObject.addProperty("id", Integer.parseInt(idVal));
                } catch (Exception e) {
                    jsonObject.addProperty("id", idVal);
                }
            } else {
                jsonObject.addProperty("Loadflowtype", "Database");
            }
            jsonObject.addProperty("method", "NewtonRaphsonUnbalanced");
            jsonObject.addProperty("Tolerance", "0.1");
            jsonObject.addProperty("Iterations", "60");
            jsonObject.addProperty("AmbientTemperature", "25");
            jsonObject.addProperty("hour", "11");
            jsonObject.addProperty("minute", "56");
            jsonObject.addProperty("TransformerTapOperationMode", "Normal");
            jsonObject.addProperty("EquipmentRatings", "0");
            jsonObject.addProperty("ProtectiveDeviceRatings", "0");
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
            loadflowParams.addProperty("FixedCapStatus", binding.fixedCapCb.isChecked());
            loadflowParams.addProperty("VoltageCapStatus", binding.voltageCapCb.isChecked());
            loadflowParams.addProperty("CurrentCapStatus", binding.currentCapCb.isChecked());
            loadflowParams.addProperty("ReactiveCurrentCapStatus", binding.reactiveCurrentCapCb.isChecked());
            loadflowParams.addProperty("KVARCapStatus", binding.kvarCapCb.isChecked());
            loadflowParams.addProperty("PowerFactorCapStatus", binding.powerFactorCapCb.isChecked());
            loadflowParams.addProperty("TemperatureCapStatus", binding.temperatureCapCb.isChecked());
            loadflowParams.addProperty("TimeCapStatus", binding.timeCapCb.isChecked());
            loadflowParams.addProperty("PythonScriptCapStatus", binding.pythonScriptCapCb.isChecked());
            loadflowParams.addProperty("MultiStageSwitchableShuntStatus", binding.multiStageSwitchableShuntCb.isChecked());
            loadflowParams.addProperty("SVCStatus", binding.svcCb.isChecked());
            loadflowParams.addProperty("VARCompensatorStatus", binding.varCompensatorCb.isChecked());
            loadflowParams.addProperty("InductionGeneratorStatus", binding.inductionGeneratorCb.isChecked());
            loadflowParams.addProperty("SynchronousGeneratorStatus", binding.synchronousGeneratorCb.isChecked());
            loadflowParams.addProperty("ElectronicallyCoupledGeneratorStatus", binding.electronicallyCoupledGeneratorCb.isChecked());
            loadflowParams.addProperty("WecsStatus", binding.wecsCb.isChecked());
            loadflowParams.addProperty("SofcStatus", binding.sofcCb.isChecked());
            loadflowParams.addProperty("PhotovoltaicStatus", binding.photovoltaicCb.isChecked());
            loadflowParams.addProperty("MicroTurbineStatus", binding.microTurbineCb.isChecked());
            loadflowParams.addProperty("BESSStatus", binding.bessCb.isChecked());
            loadflowParams.addProperty("InductionMotorStatus", binding.inductionMotorCb.isChecked());
            loadflowParams.addProperty("SynchronousMotorStatus", binding.synchronousMotorCb.isChecked());
            loadflowParams.addProperty("RatingType", "Level1");
            loadflowParams.addProperty("ApplyLoadingLimitsFactors", false);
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
            loadflowParams.add("LoadingLimits", loadingLimits);
            loadflowParams.addProperty("UseGlobalVoltageLimits", false);
            // {VoltageRangeUpperLimit, Over-Voltage %, Under-Voltage %}
            double[][] voltageRanges = {{1.0, 105.0, 95.0}, {100.0, 105.0, 97.5}, {1000.0, 105.0, 97.5}};
            JsonArray voltageRangeLimits = new JsonArray();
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
        } else {
            ResponseDataUtils.showSnackbar(binding != null ? binding.getRoot() : null, getActivity(), "Please Select Network");
        }
    }


    public boolean hasValidData() {
        if (binding == null || binding.transformerTabOperation == null || binding.regularTabOperation == null) {
            return false;
        }
        String transformerSelection = binding.transformerTabOperation.getSelectedItem().toString();
        String regulatorSelection = binding.regularTabOperation.getSelectedItem().toString();
        return !transformerSelection.isEmpty() && !regulatorSelection.isEmpty();
    }

}
