package com.techlabs.apdcl.view.fragment;

import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.NumberPicker;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.snackbar.Snackbar;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.LoadFlowArgument;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.databinding.FragmentParametersBinding;
import com.techlabs.apdcl.databinding.SheetTimePickerBinding;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

public class ParametersFragment extends Fragment {

    private FragmentParametersBinding binding;
    // private HashMap<String, String> CalculationMethodMap = new HashMap<String, String>();
    // a HashMap has no fixed order, so setSelection(5) picked Voltage Drop -Unbalanced instead of Newton Raphson -Unbalanced
    private HashMap<String, String> CalculationMethodMap = new java.util.LinkedHashMap<String, String>();
    private final String[] LoadScaling = {"Global", "As Defined", "By Zone", "By Network"};
    private final String[] MotorScaling = {"As Defined", "Global", "Connected"};
    private final String[] GeneratorScaling = {"As Defined", "Global"};
    private LoadFlowArgument mListener;
    // private TimePickerDialog mTimePicker;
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

        CalculationMethodMap.put("Newton Raphson -Unbalanced", "NewtonRaphsonUnbalanced"); // default, same as web
        CalculationMethodMap.put("Voltage Drop -Unbalanced", "VoltageDropUnbalanced");
        CalculationMethodMap.put("Voltage Drop -Balanced", "VoltageDropBalanced");
        CalculationMethodMap.put("Fast Decoupled -Balanced", "FastDecoupled");
        CalculationMethodMap.put("Gauss Seidel -Balanced", "GaussSeidel");
        CalculationMethodMap.put("Newton Raphson -Balanced", "NewtonRaphson");

        ArrayList<String> spinnerData = new ArrayList<>(CalculationMethodMap.keySet());

        ArrayAdapter<String> calculationAdapters = new ArrayAdapter<>(getActivity(), R.layout.custom_spinner, spinnerData);
        binding.calculationMethod.setAdapter(calculationAdapters);
        // binding.calculationMethod.setSelection(5); // Newton Raphson -Unbalanced
        binding.calculationMethod.setSelection(0); // first method in the list is the default

        binding.loadScalingFactor.setAdapter(new ArrayAdapter<>(requireActivity(), R.layout.custom_spinner, LoadScaling));
        binding.motorScalingFactor.setAdapter(new ArrayAdapter<>(requireActivity(), R.layout.custom_spinner, MotorScaling));
        binding.generatorScalingFactor.setAdapter(new ArrayAdapter<>(requireActivity(), R.layout.custom_spinner, GeneratorScaling));

        // start with the current time, the user can still pick another one
        Calendar currentTime = Calendar.getInstance();
        hours = String.valueOf(currentTime.get(Calendar.HOUR_OF_DAY));
        minutes = String.valueOf(currentTime.get(Calendar.MINUTE));
        binding.timeEdt.setText(String.format(Locale.US, "%d:%02d", currentTime.get(Calendar.HOUR_OF_DAY), currentTime.get(Calendar.MINUTE)));

        /* old clock dialog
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
                    binding.timeEdt.setText(String.format(java.util.Locale.US, "%d:%02d", selectedHour, selectedMinute));
                }
            }, hour, minute, true);
            mTimePicker.setTitle("Select Time");
            mTimePicker.show();
        });
        */
        binding.timeEdt.setOnClickListener(view1 -> {
            SheetTimePickerBinding timeBinding = SheetTimePickerBinding.inflate(getLayoutInflater());
            BottomSheetDialog timeSheet = new BottomSheetDialog(requireActivity());
            timeSheet.setContentView(timeBinding.getRoot());
            ((View) timeBinding.getRoot().getParent()).setBackgroundColor(Color.TRANSPARENT);
            // the sheet must stay still while the wheels are scrolled
            timeSheet.getBehavior().setDraggable(false);
            timeSheet.getBehavior().setSkipCollapsed(true);
            timeSheet.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);

            timeBinding.hourPicker.setMaxValue(23);
            timeBinding.minutePicker.setMaxValue(59);
            for (NumberPicker picker : new NumberPicker[]{timeBinding.hourPicker, timeBinding.minutePicker}) {
                picker.setFormatter(value -> String.format(Locale.US, "%02d", value));
                picker.setWrapSelectorWheel(true);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    picker.setTextColor(ContextCompat.getColor(requireActivity(), R.color.blue));
                    picker.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 26, getResources().getDisplayMetrics()));
                    picker.setSelectionDividerHeight(0);
                }
            }
            timeBinding.hourPicker.setValue(Integer.parseInt(hours));
            timeBinding.minutePicker.setValue(Integer.parseInt(minutes));

            timeBinding.nowBtn.setOnClickListener(v -> {
                Calendar now = Calendar.getInstance();
                timeBinding.hourPicker.setValue(now.get(Calendar.HOUR_OF_DAY));
                timeBinding.minutePicker.setValue(now.get(Calendar.MINUTE));
            });
            timeBinding.timeCancelBtn.setOnClickListener(v -> timeSheet.dismiss());
            timeBinding.timeSetBtn.setOnClickListener(v -> {
                hours = String.valueOf(timeBinding.hourPicker.getValue());
                minutes = String.valueOf(timeBinding.minutePicker.getValue());
                binding.timeEdt.setText(String.format(Locale.US, "%d:%02d", timeBinding.hourPicker.getValue(), timeBinding.minutePicker.getValue()));
                timeSheet.dismiss();
            });
            timeSheet.show();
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

    public void sendJsonObjectToActivity(LoadFlowArgument mListener) {
        // only the first choice of each list has a known server value, the others must not be sent as the default
        if (binding.loadScalingFactor.getSelectedItemPosition() != 0 || binding.motorScalingFactor.getSelectedItemPosition() != 0
                || binding.generatorScalingFactor.getSelectedItemPosition() != 0) {
            Snackbar.make(binding.getRoot(), "This scaling factor is not available yet!", Snackbar.LENGTH_LONG).show();
            return;
        }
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

            if (binding.ambientTemperatureEdt.getText() != null && !binding.ambientTemperatureEdt.getText().toString().isEmpty()) {
                jsonObject.addProperty("AmbientTemperature", binding.ambientTemperatureEdt.getText().toString().trim());
            } else {
                jsonObject.addProperty("AmbientTemperature", "25");
            }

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
            loadScaling.addProperty("P", binding.pEdt.getText().toString().trim().matches("\\d+(\\.\\d+)?") ? Double.parseDouble(binding.pEdt.getText().toString().trim()) : 100.0);
            loadScaling.addProperty("Q", binding.QEdt.getText().toString().trim().matches("\\d+(\\.\\d+)?") ? Double.parseDouble(binding.QEdt.getText().toString().trim()) : 100.0);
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