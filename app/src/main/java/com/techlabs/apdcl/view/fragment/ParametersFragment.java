package com.techlabs.apdcl.view.fragment;

import android.annotation.SuppressLint;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TimePicker;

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
import com.techlabs.apdcl.databinding.FragmentParametersBinding;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;

public class ParametersFragment extends Fragment {

    private FragmentParametersBinding binding;
    private HashMap<String, String> CalculationMethodMap = new HashMap<String, String>();
    private LoadFlowArgument mListener;
    private TimePickerDialog mTimePicker;
    private String hours = null;
    private String minutes = null;
    private PrefManager prefManager;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        try {
            mListener = (LoadFlowArgument) getActivity();
        } catch (ClassCastException e) {
            throw new ClassCastException(getActivity() + " must implement BottomSheetListener");
        }
        binding = FragmentParametersBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        prefManager = new PrefManager(getActivity());

        CalculationMethodMap.put("Voltage Drop -Unbalanced", "VoltageDropUnbalanced");
        CalculationMethodMap.put("Voltage Drop -Balanced", "VoltageDropBalanced");
        CalculationMethodMap.put("Fast Decoupled -Balanced", "FastDecoupled");
        CalculationMethodMap.put("Gauss Seidel -Balanced", "GaussSeidel");
        CalculationMethodMap.put("Newton Raphson -Balanced", "NewtonRaphson");
        CalculationMethodMap.put("Newton Raphson -Unbalanced", "NewtonRaphsonUnbalanced");

        ArrayList<String> spinnerData = new ArrayList<>(CalculationMethodMap.keySet());

        ArrayAdapter<String> calculationAdapters = new ArrayAdapter<>(getActivity(), R.layout.custom_spinner, spinnerData);
        binding.calculationMethod.setAdapter(calculationAdapters);
        binding.calculationMethod.setSelection(5);

        binding.timeEdt.setOnClickListener(view1 -> {
            Calendar mcurrentTime = Calendar.getInstance();
            int hour = mcurrentTime.get(Calendar.HOUR_OF_DAY);
            int minute = mcurrentTime.get(Calendar.MINUTE);
            mTimePicker = new TimePickerDialog(getActivity(), new TimePickerDialog.OnTimeSetListener() {
                @SuppressLint("SetTextI18n")
                @Override
                public void onTimeSet(TimePicker timePicker, int selectedHour, int selectedMinute) {
                    hours = String.valueOf(selectedHour);
                    minutes = String.valueOf(selectedMinute);
                    binding.timeEdt.setText(selectedHour + ":" + selectedMinute);
                }
            }, hour, minute, true);
            mTimePicker.setTitle("Select Time");
            mTimePicker.show();
        });

        /*binding.okBtn.setOnClickListener(view1 -> {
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

    public void sendJsonObjectToActivity() {
        JsonObject jsonObject = new JsonObject();
        JsonObject dashBoardJsonObject = new JsonObject();

        Bundle bundle = this.getArguments();
        assert bundle != null;
        if (bundle.get("Network") != null) {
            List<String> list = new ArrayList<String>((ArrayList<String>) bundle.get("Network"));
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
                String idVal = intent != null ? intent.getStringExtra("id") : null;
                if (idVal == null && intent != null) idVal = intent.getStringExtra("ID");
                try {
                    jsonObject.addProperty("id", Integer.parseInt(idVal));
                } catch (Exception e) {
                    jsonObject.addProperty("id", idVal);
                }
            } else {
                jsonObject.addProperty("Loadflowtype", "Database");
            }

            if (binding.calculationMethod.getSelectedItem() != null && CalculationMethodMap.get(binding.calculationMethod.getSelectedItem().toString()) != null) {
                jsonObject.addProperty("method", CalculationMethodMap.get(binding.calculationMethod.getSelectedItem().toString()));
            } else {
                jsonObject.addProperty("method", "NewtonRaphsonUnbalanced");
            }

            if (binding.toleRanceEdt.getText() != null && !binding.toleRanceEdt.getText().toString().isEmpty()) {
                jsonObject.addProperty("Tolerance", binding.toleRanceEdt.getText().toString().trim());
            } else {
                jsonObject.addProperty("Tolerance", "0.1");
            }

            if (binding.itrationsEdt.getText() != null && !binding.itrationsEdt.getText().toString().isEmpty()) {
                jsonObject.addProperty("Iterations", binding.itrationsEdt.getText().toString().trim());
            } else {
                jsonObject.addProperty("Iterations", "60");
            }

            jsonObject.addProperty("AmbientTemperature", "25");

            if (hours != null) {
                jsonObject.addProperty("hour", hours);
            } else {
                jsonObject.addProperty("hour", "11");
            }

            if (minutes != null) {
                jsonObject.addProperty("minute", minutes);
            } else {
                jsonObject.addProperty("minute", "56");
            }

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
            Snackbar snack = Snackbar.make(getActivity().findViewById(android.R.id.content), "Please Select Network!", Snackbar.LENGTH_LONG);
            snack.show();
        }
    }


        public boolean hasValidData() {
        if (binding == null) return false;

        if (binding.calculationMethod.getSelectedItem() == null ||
                binding.calculationMethod.getSelectedItem().toString().trim().isEmpty()) {
            return false;
        }

        if (binding.toleRanceEdt.getText() == null ||
                binding.toleRanceEdt.getText().toString().trim().isEmpty()) {
            return false;
        }

        if (binding.timeEdt.getText() == null ||
                binding.timeEdt.getText().toString().trim().isEmpty()) {
            return false;
        }

        if (binding.itrationsEdt.getText() == null ||
                binding.itrationsEdt.getText().toString().trim().isEmpty()) {
            return false;
        }

        return true;
    }

}