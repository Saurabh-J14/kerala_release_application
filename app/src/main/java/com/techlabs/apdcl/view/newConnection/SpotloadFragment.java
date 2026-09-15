package com.techlabs.apdcl.view.newConnection;

import static com.techlabs.apdcl.Utils.ResponseDataUtils.getSafeDouble;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;

import com.google.gson.JsonObject;
import com.techlabs.apdcl.DataBase.Room.AppDatabase;
import com.techlabs.apdcl.DataBase.Room.CustomerData;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.Args;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.databinding.FragmentSpotloadBinding;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

public class SpotloadFragment extends Fragment {

    private FragmentSpotloadBinding binding;
    private final String[] location = {"At ToNode", "At FromNode"};
    private final String[] status = {"Connected", "DisConnected"};
    private final String phaseType;
    private String phase;
    private final String applicationID;
    private AddCustomerInfoDialog addCustomerInfoDialog;
    private final Context mainContext;
    private AppDatabase appDatabase;
    private List<CustomerData> currentCustomerList;
    private String loadType = "2";

    public SpotloadFragment(String phaseType, String phase, String applicationID, Context context) {
        this.phaseType = phaseType;
        this.phase = phase;
        this.applicationID = applicationID;
        this.mainContext = context;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentSpotloadBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.spNumberEdt.setText("SP_");
        appDatabase = AppDatabase.getInstance(mainContext);

        PrefManager prefManager = new PrefManager(mainContext);
        binding.workTaskTv.setText(prefManager.getApplicationID());
        binding.addTaskBtn.setOnClickListener(v -> TaskDialogHelper.showTaskDialog(requireContext(), prefManager, "SpotLoad"));

        if (phaseType.equals("byPhase")) {
            binding.singlePhaseCheckedLayout.setVisibility(View.VISIBLE);
            binding.threePhaseCheckedLayout.setVisibility(View.GONE);
        } else {
            binding.singlePhaseCheckedLayout.setVisibility(View.GONE);
            binding.threePhaseCheckedLayout.setVisibility(View.VISIBLE);
        }

        ArrayAdapter<String> statusAdapters = new ArrayAdapter<>(requireActivity(), R.layout.custom_spinner, status);
        binding.statusSpinnerBar.setAdapter(statusAdapters);

        ArrayAdapter<String> locationAdapters = new ArrayAdapter<>(requireActivity(), R.layout.custom_spinner, location);
        binding.locationSpinnerBar.setAdapter(locationAdapters);

        ArrayAdapter<CharSequence> formatAdapter = ArrayAdapter.createFromResource(requireActivity(), R.array.format, R.layout.custom_spinner);
        binding.formatSpinnerBar.setAdapter(formatAdapter);

        binding.formatSpinnerBar.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedFormat = parent.getItemAtPosition(position).toString();
                setExtension(selectedFormat);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        Args.getNSCIsSpotloadValidate().observe(getViewLifecycleOwner(), aBoolean -> {
            if (aBoolean) {
                checkDetails();
            }
        });

        Args.getNSCIsPhaseValidate().observe(getViewLifecycleOwner(), s -> {
            if (s != null) {
                phase = s;
            }
        });

        binding.customDetails.setOnClickListener(v -> {
            addCustomerInfoDialog = new AddCustomerInfoDialog(requireActivity(), phaseType, phase, loadType);
            addCustomerInfoDialog.setCancelable(false);
            addCustomerInfoDialog.setOnDismissListener(dialog -> getCustomerData());
            addCustomerInfoDialog.show();
        });

        getCustomerData();
    }

    private void getCustomerData() {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                final List<CustomerData> list = appDatabase.customerDataDao().getUniqueCustomers();
                new Handler(Looper.getMainLooper()).post(() -> {
                    if (binding == null) {
                        return;
                    }
                    updateUi(list);
                });
            } catch (Exception e) {
                Log.e("SpotLoad", "Database Error", e);
            }
        });
    }

    @SuppressLint("DefaultLocale")
    private void updateUi(List<CustomerData> dataList) {
        this.currentCustomerList = dataList;

        if (dataList == null || dataList.isEmpty()) {
            if (phaseType.equals("byPhase")) {
                binding.ccAEdt.setText("0.0");
                binding.ccBEdt.setText("0.0");
                binding.ccCEdt.setText("0.0");
                binding.connectedCapacityTotalEdt.setText(String.format(Locale.US, "%.3f", 0.0d));
                binding.customerAEdt.setText("0.0");
                binding.customerBEdt.setText("0.0");
                binding.customerCEdt.setText("0.0");
                binding.customerTotalTv.setText("0.0");
            } else {
                binding.spConnectedCapacityEdt.setText("0.0");
                binding.spCustomersEdt.setText("0.0");
            }
            return;
        }

        String selectedFormat = "kW & PF";
        if (binding.formatSpinnerBar.getSelectedItem() != null) {
            selectedFormat = binding.formatSpinnerBar.getSelectedItem().toString();
        }
        getDataFormat(selectedFormat);
    }

    private double[] getValues(double kw, double pf, String selectedFormat) {
        double displayRealPower;
        double displayPowerFactorOrKVar;

        if ("kVA & PF".equalsIgnoreCase(selectedFormat)) {
            displayRealPower = pf > 0 ? (kw * 100.0) / pf : 0.0;
            displayPowerFactorOrKVar = pf;
        } else if ("kW & kVAr".equalsIgnoreCase(selectedFormat)) {
            double kva = pf > 0 ? (kw * 100.0) / pf : 0.0;
            displayRealPower = kw;
            displayPowerFactorOrKVar = Math.sqrt(Math.max(0.0, (kva * kva) - (kw * kw)));
        } else { // "kW & PF"
            displayRealPower = kw;
            displayPowerFactorOrKVar = pf;
        }

        return new double[]{displayRealPower, displayPowerFactorOrKVar};
    }

    private double getCalculation(double[] kw, double[] pf) {
        double totalKW = 0.0;
        double totalKVAr = 0.0;

        for (int i = 0; i < kw.length; i++) {
            if (kw[i] <= 0 || pf[i] <= 0) {
                continue;
            }
            double kva = (kw[i] * 100.0) / pf[i];
            double kvar = Math.sqrt(Math.max(0.0, (kva * kva) - (kw[i] * kw[i])));
            totalKW += kw[i];
            totalKVAr += kvar;
        }
        double totalKVA = Math.sqrt((totalKW * totalKW) + (totalKVAr * totalKVAr));
        return totalKVA > 0 ? (totalKW * 100.0) / totalKVA : 0.0;
    }

    @SuppressLint("DefaultLocale")
    private void getDataFormat(String selectedFormat) {
        if (currentCustomerList == null || currentCustomerList.isEmpty()) return;

        double threePhaseRealPower = 0.0;
        double threePhaseTotalPowerFactor = 0.0;
        double threePhaseConnectedCapacity = 0.0;
        double threePhaseCustomer = 0.0;
        double powerFactorCount = 0;

        if (currentCustomerList.get(0).phaseType.equalsIgnoreCase("ThreePhase")) {
            binding.singlePhaseCheckedLayout.setVisibility(View.GONE);
            binding.threePhaseCheckedLayout.setVisibility(View.VISIBLE);

            for (CustomerData data : currentCustomerList) {
                JsonObject kwObject = data.getActualKWObject();
                JsonObject pfObject = data.getActualPfObject();
                JsonObject kVaObject = data.getConnKVAObject();
                JsonObject custObject = data.getCustNoObject();

                threePhaseRealPower += getSafeDouble(kwObject, "7");
                double pf = getSafeDouble(pfObject, "7");
                if (pf > 0) {
                    threePhaseTotalPowerFactor += pf;
                    powerFactorCount++;
                }
                threePhaseConnectedCapacity += getSafeDouble(kVaObject, "7");
                threePhaseCustomer += getSafeDouble(custObject, "7");
            }

            double overallPF = powerFactorCount > 0 ? threePhaseTotalPowerFactor / powerFactorCount : 0.0;
            double[] displayVals = getValues(threePhaseRealPower, overallPF, selectedFormat);

            binding.threePhaseRealPowerTvEdt.setText(String.format(Locale.US, "%.3f", displayVals[0]));
            binding.threePhasePowerFactorEdt.setText(String.format(Locale.US, "%.3f", displayVals[1]));
            binding.spConnectedCapacityEdt.setText(String.format(Locale.US, "%.3f", threePhaseConnectedCapacity));
            binding.spCustomersEdt.setText(String.format(Locale.US, "%.0f", threePhaseCustomer));
            return;
        }

        binding.singlePhaseCheckedLayout.setVisibility(View.VISIBLE);
        binding.threePhaseCheckedLayout.setVisibility(View.GONE);

        String[][] phaseKeys = {
                {"1"},           // "1" -> A only
                {"2"},           // "2" -> B only
                {"3"},           // "3" -> C only
                {"1", "2"},      // "4" -> A+B
                {"1", "3"},      // "5" -> A+C
                {"2", "3"},      // "6" -> B+C
                {"1", "2", "3"}, // default -> A+B+C
        };
        String[] keys = phaseKeys[6];
        if ("1".equals(phase)) keys = phaseKeys[0];
        else if ("2".equals(phase)) keys = phaseKeys[1];
        else if ("3".equals(phase)) keys = phaseKeys[2];
        else if ("4".equals(phase)) keys = phaseKeys[3];
        else if ("5".equals(phase)) keys = phaseKeys[4];
        else if ("6".equals(phase)) keys = phaseKeys[5];

        double[] kwByKey = new double[keys.length];
        double[] pfByKey = new double[keys.length];
        double[] pfCountByKey = new double[keys.length];
        double[] connKvaByKey = new double[keys.length];
        double[] custByKey = new double[keys.length];

        for (CustomerData data : currentCustomerList) {
            JsonObject kwObject = data.getActualKWObject();
            JsonObject pfObject = data.getActualPfObject();
            JsonObject kVaObject = data.getConnKVAObject();
            JsonObject custObject = data.getCustNoObject();

            for (int i = 0; i < keys.length; i++) {
                kwByKey[i] += getSafeDouble(kwObject, keys[i]);
                double pf = getSafeDouble(pfObject, keys[i]);
                if (pf > 0) {
                    pfByKey[i] += pf;
                    pfCountByKey[i]++;
                }
                connKvaByKey[i] += getSafeDouble(kVaObject, keys[i]);
                custByKey[i] += getSafeDouble(custObject, keys[i]);
            }
        }

        double[] avgPfByKey = new double[keys.length];
        for (int i = 0; i < keys.length; i++) {
            avgPfByKey[i] = pfCountByKey[i] > 0 ? pfByKey[i] / pfCountByKey[i] : 0.0;
        }
        double overallPF = getCalculation(kwByKey, avgPfByKey);

        double totalKw = 0.0;
        double totalConnKva = 0.0;
        double totalCust = 0.0;
        for (int i = 0; i < keys.length; i++) {
            totalKw += kwByKey[i];
            totalConnKva += connKvaByKey[i];
            totalCust += custByKey[i];

            double[] vals = getValues(kwByKey[i], avgPfByKey[i], selectedFormat);
            switch (keys[i]) {
                case "1":
                    binding.singlePhaseRealPowerAEdt.setText(String.format(Locale.US, "%.3f", vals[0]));
                    binding.singlePhasePowerFactorAEdt.setText(String.format(Locale.US, "%.3f", vals[1]));
                    binding.ccAEdt.setText(String.format(Locale.US, "%.3f", connKvaByKey[i]));
                    binding.customerAEdt.setText(String.format(Locale.US, "%.0f", custByKey[i]));
                    break;
                case "2":
                    binding.singlePhaseRealPowerBEdt.setText(String.format(Locale.US, "%.3f", vals[0]));
                    binding.singlePhasePowerFactorBEdt.setText(String.format(Locale.US, "%.3f", vals[1]));
                    binding.ccBEdt.setText(String.format(Locale.US, "%.3f", connKvaByKey[i]));
                    binding.customerBEdt.setText(String.format(Locale.US, "%.0f", custByKey[i]));
                    break;
                case "3":
                    binding.singlePhaseRealPowerCEdt.setText(String.format(Locale.US, "%.3f", vals[0]));
                    binding.singlePhasePowerFactorCEdt.setText(String.format(Locale.US, "%.3f", vals[1]));
                    binding.ccCEdt.setText(String.format(Locale.US, "%.3f", connKvaByKey[i]));
                    binding.customerCEdt.setText(String.format(Locale.US, "%.0f", custByKey[i]));
                    break;
            }
        }

        double[] totalVals = getValues(totalKw, overallPF, selectedFormat);
        binding.singlePhaseRealPowerTotalEdt.setText(String.format(Locale.US, "%.3f", totalVals[0]));
        binding.singlePhasePowerFactorTotalEdt.setText(String.format(Locale.US, "%.3f", totalVals[1]));
        binding.connectedCapacityTotalEdt.setText(String.format(Locale.US, "%.3f", totalConnKva));
        binding.customerTotalTv.setText(String.format(Locale.US, "%.0f", totalCust));
    }

    @SuppressLint("SetTextI18n")
    private void setExtension(String selectedFormat) {
        switch (selectedFormat) {
            case "kVA & PF":
                binding.threePhaseRealPowerTv.setText("Apparent Power");
                binding.threePhaseRealPowerExtension.setText("kVA");
                binding.singlePhaseRealPowerTv.setText("Apparent Power");
                binding.singlePhaseRealPowerExtensionTv.setText("kVA");
                binding.threePhasePowerFactorTv.setText("Power Factor");
                binding.threePhasePowerFactorExtension.setText("%");
                binding.singlePhasePowerFactorTv.setText("Power Factor");
                binding.singlePhasePowerFactorExtensionTv.setText("%");
                loadType = "1";
                break;

            case "kW & kVAr":
                binding.threePhaseRealPowerTv.setText("Real Power");
                binding.threePhaseRealPowerExtension.setText("kW");
                binding.singlePhaseRealPowerTv.setText("Real Power");
                binding.singlePhaseRealPowerExtensionTv.setText("kW");
                binding.threePhasePowerFactorTv.setText("Reactive Power");
                binding.threePhasePowerFactorExtension.setText("kVar");
                binding.singlePhasePowerFactorTv.setText("Reactive Power");
                binding.singlePhasePowerFactorExtensionTv.setText("kVar");
                loadType = "0";
                break;

            case "kW & PF":
                binding.threePhaseRealPowerTv.setText("Real Power");
                binding.threePhaseRealPowerExtension.setText("kW");
                binding.singlePhaseRealPowerTv.setText("Real Power");
                binding.singlePhaseRealPowerExtensionTv.setText("kW");
                binding.threePhasePowerFactorTv.setText("Power Factor");
                binding.threePhasePowerFactorExtension.setText("%");
                binding.singlePhasePowerFactorTv.setText("Power Factor");
                binding.singlePhasePowerFactorExtensionTv.setText("%");
                loadType = "2";
                break;
        }

        if (currentCustomerList != null) {
            getDataFormat(selectedFormat);
        }
    }

    private void checkDetails() {
        binding.spNumberEdt.setError(null);
        boolean isCancel = false;
        View focusView = null;

        if (phaseType.equals("byPhase")) {
            if (binding.ccAEdt.getText().toString().trim().isEmpty()) {
                binding.ccAEdt.setError(Html.fromHtml("<font color='red'>All field required!</font>"));
                focusView = binding.ccAEdt;
                isCancel = true;
            }

            if (binding.ccBEdt.getText().toString().trim().isEmpty()) {
                binding.ccBEdt.setError(Html.fromHtml("<font color='red'>All field required!</font>"));
                focusView = binding.ccBEdt;
                isCancel = true;
            }

            if (binding.ccCEdt.getText().toString().trim().isEmpty()) {
                binding.ccCEdt.setError(Html.fromHtml("<font color='red'>All field required!</font>"));
                focusView = binding.ccCEdt;
                isCancel = true;
            }

            if (binding.customerAEdt.getText().toString().trim().isEmpty()) {
                binding.customerAEdt.setError(Html.fromHtml("<font color='red'>Customer Can't be empty! Please correct</font>"));
                focusView = binding.customerAEdt;
                isCancel = true;
            }

            if (binding.customerBEdt.getText().toString().trim().isEmpty()) {
                binding.customerBEdt.setError(Html.fromHtml("<font color='red'>Customer Can't be empty! Please correct</font>"));
                focusView = binding.customerBEdt;
                isCancel = true;
            }

            if (binding.customerCEdt.getText().toString().trim().isEmpty()) {
                binding.customerCEdt.setError(Html.fromHtml("<font color='red'>Customer Can't be empty! Please correct</font>"));
                focusView = binding.customerCEdt;
                isCancel = true;
            }

        } else {

            if (binding.spConnectedCapacityEdt.getText().toString().isEmpty()) {
                binding.spConnectedCapacityEdt.setError(Html.fromHtml("<font color='red'>Connected Capacity Can't be empty! Please correct</font>"));
                focusView = binding.spConnectedCapacityEdt;
                isCancel = true;
            }

            if (binding.spCustomersEdt.getText().toString().isEmpty()) {
                binding.spCustomersEdt.setError(Html.fromHtml("<font color='red'>Customer Can't be empty! Please correct</font>"));
                focusView = binding.spCustomersEdt;
                isCancel = true;
            }
        }

        if (isCancel) {
            focusView.requestFocus();
        } else {
            if (binding.spNumberEdt.getText() != null && binding.locationSpinnerBar.getSelectedItem() != null && binding.statusSpinnerBar.getSelectedItem() != null) {
                Bundle bundle = new Bundle();
                bundle.putString("DeviceNumber", binding.spNumberEdt.getText().toString().trim());
                bundle.putString("DeviceType", "20");
                bundle.putString("Status", binding.statusSpinnerBar.getSelectedItem().equals("Connected") ? "0" : "1");
                bundle.putString("PhaseType", phaseType.equals("ThreePhase") ? "ThreePhase" : "SinglePhase");
                bundle.putString("LoadValueType", loadType);
                if (binding.locationSpinnerBar.getSelectedItem().equals("At ToNode")){
                    bundle.putString("Location", "2");
                }else {
                    bundle.putString("Location", "1");
                }
                bundle.putString("ID","DEFAULT");
                Args.setNSCSpotloadParameter(bundle);
            }
        }

    }

    @Override
    public void onResume() {
        super.onResume();
        getView().requestLayout();
        getCustomerData();
    }

}
