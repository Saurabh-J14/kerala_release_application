package com.techlabs.apdcl.view.sxst.device;

import static com.techlabs.apdcl.Utils.ResponseDataUtils.getSafeDouble;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Html;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;

import com.google.gson.JsonObject;
import com.techlabs.apdcl.DataBase.Room.AppDatabase;
import com.techlabs.apdcl.DataBase.Room.CustomerData;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.Args;
import com.techlabs.apdcl.databinding.FragmentSpotLoadDialogBinding;
import com.techlabs.apdcl.view.sxst.AddCustomerInfoDialog;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

public class SpotLoadDialogFragment extends Fragment {

    private final String[] locations = {"At ToNode", "At FromNode"};
    private final String[] status = {"Connected", "Disconnected"};
    private final String phaseType;
    private FragmentSpotLoadDialogBinding binding;
    private String phase;
    private AddCustomerInfoDialog addCustomerInfoDialog;
    private int location;
    private String loadType;
    private AppDatabase appDatabase;

    private String uploadId;
    private String applicationId;
    private String fileName;
    private List<CustomerData> currentCustomerList;

    public SpotLoadDialogFragment(String phaseType, String phase, int location) {
        this(phaseType, phase, location, null, null, null);
    }

    public SpotLoadDialogFragment(String phaseType, String phase, int location, String uploadId) {
        this(phaseType, phase, location, uploadId, null, null);
    }

    public SpotLoadDialogFragment(String phaseType, String phase, int location, String uploadId, String applicationId, String fileName) {
        this.phaseType = phaseType;
        this.phase = phase;
        this.location = location;
        this.uploadId = uploadId;
        this.applicationId = applicationId;
        this.fileName = fileName;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentSpotLoadDialogBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        appDatabase = AppDatabase.getInstance(requireContext());
        getCustomerData();

        if (phaseType.equals("byPhase")) {
            binding.singlePhaseCheckedLayout.setVisibility(View.VISIBLE);
            binding.threePhaseCheckedLayout.setVisibility(View.GONE);
        } else {
            binding.singlePhaseCheckedLayout.setVisibility(View.GONE);
            binding.threePhaseCheckedLayout.setVisibility(View.VISIBLE);
        }

        ArrayAdapter<String> statusAdapters = new ArrayAdapter<>(requireActivity(), R.layout.custom_spinner, status);
        binding.statusSpinnerBar.setAdapter(statusAdapters);

        ArrayAdapter<String> locationAdapters = new ArrayAdapter<>(requireActivity(), R.layout.custom_spinner, locations);
        binding.locationSpinnerBar.setAdapter(locationAdapters);

        ArrayAdapter<CharSequence> formatAdapter = ArrayAdapter.createFromResource(
                requireActivity(),
                R.array.format,
                R.layout.custom_spinner
        );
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

        if (location != 0) {
            if (location == 2) {
                binding.locationSpinnerBar.setSelection(0);
            } else {
                binding.locationSpinnerBar.setSelection(1);
            }
        }

        Args.getIsSpotloadValidate().observe(getViewLifecycleOwner(), new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean aBoolean) {
                if (aBoolean) {
                    checkDetails();
                }
            }
        });

        Args.getIsPhaseValidate().observe(getViewLifecycleOwner(), new Observer<String>() {
            @Override
            public void onChanged(String s) {
                if (s != null) {
                    phase = s;
                }
            }
        });

        binding.customDetails.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addCustomerInfoDialog = new AddCustomerInfoDialog(requireActivity(), phaseType, phase, loadType, uploadId, applicationId, fileName);
                addCustomerInfoDialog.setCancelable(false);
                addCustomerInfoDialog.setOnDismissListener(dialog -> {
                    getCustomerData();
                });
                addCustomerInfoDialog.show();
            }
        });

        binding.spNumberEdt.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                Args.deviceNumberChanged.setValue(s.toString());
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });

    }

    private void getCustomerData() {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                final List<CustomerData> list = appDatabase.customerDataDao().getUniqueCustomers();
                new Handler(Looper.getMainLooper()).post(() -> {
                    if (isAdded() && binding != null) {
                        updateUi(list);
                    }
                });
            } catch (Exception e) {
                Log.e("SpotLoad", "Database Error", e);
            }
        });
    }

    @SuppressLint("DefaultLocale")
    private void updateUi(List<CustomerData> dataList) {
        if (dataList == null || dataList.isEmpty()) return;
        this.currentCustomerList = dataList;

        String selectedFormat = "kW & PF";
        if (binding.formatSpinnerBar.getSelectedItem() != null) {
            selectedFormat = binding.formatSpinnerBar.getSelectedItem().toString();
        }
        getDataFormat(selectedFormat);
    }

    private double[] getValues(double kw, double pf, String selectedFormat) {
        double displayRealPower = kw;
        double displayPowerFactorOrKVar = pf;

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

            for (int i = 0; i < currentCustomerList.size(); i++) {
                JsonObject kwObject = currentCustomerList.get(i).getActualKWObject();
                JsonObject pfObject = currentCustomerList.get(i).getActualPfObject();
                JsonObject kVaObject = currentCustomerList.get(i).getConnKVAObject();
                JsonObject custObject = currentCustomerList.get(i).getCustNoObject();

                threePhaseRealPower += getSafeDouble(kwObject, "7");
                double pf = getSafeDouble(pfObject, "7");
                if (pf > 0) {
                    threePhaseTotalPowerFactor += pf;
                    powerFactorCount++;
                }
                threePhaseConnectedCapacity += getSafeDouble(kVaObject, "7");
                threePhaseCustomer += getSafeDouble(custObject, "7");
            }

            double overallPF = getCalculation(
                    new double[]{threePhaseRealPower},
                    new double[]{powerFactorCount > 0
                            ? threePhaseTotalPowerFactor / powerFactorCount
                            : 0.0}
            );

            double[] displayVals = getValues(threePhaseRealPower, overallPF, selectedFormat);

            binding.threePhaseRealPowerTvEdt.setText(String.format(Locale.US, "%.3f", displayVals[0]));
            binding.threePhasePowerFactorEdt.setText(String.format(Locale.US, "%.3f", displayVals[1]));
            binding.spConnectedCapacityEdt.setText(String.format(Locale.US, "%.3f", threePhaseConnectedCapacity));
            binding.spCustomersEdt.setText(String.format(Locale.US, "%.0f", threePhaseCustomer));
        } else {
            binding.singlePhaseCheckedLayout.setVisibility(View.VISIBLE);
            binding.threePhaseCheckedLayout.setVisibility(View.GONE);
            if (phase.equalsIgnoreCase("1")) {
                double aKw = 0.0;
                double aPF = 0.0;
                double aConnKva = 0.0;
                double aCust = 0.0;
                powerFactorCount = 0;

                for (int i = 0; i < currentCustomerList.size(); i++) {
                    JsonObject kwObject = currentCustomerList.get(i).getActualKWObject();
                    JsonObject pfObject = currentCustomerList.get(i).getActualPfObject();
                    JsonObject kVaObject = currentCustomerList.get(i).getConnKVAObject();
                    JsonObject custObject = currentCustomerList.get(i).getCustNoObject();

                    aKw += getSafeDouble(kwObject, "1");
                    double pf = getSafeDouble(pfObject, "1");
                    if (pf > 0) {
                        aPF += pf;
                        powerFactorCount++;
                    }
                    aConnKva += getSafeDouble(kVaObject, "1");
                    aCust += getSafeDouble(custObject, "1");
                }

                double averagePF = powerFactorCount > 0 ? aPF / powerFactorCount : 0.0;
                double[] displayVals = getValues(aKw, averagePF, selectedFormat);

                binding.singlePhaseRealPowerAEdt.setText(String.format(Locale.US, "%.3f", displayVals[0]));
                binding.singlePhaseRealPowerTotalEdt.setText(String.format(Locale.US, "%.3f", displayVals[0]));

                binding.singlePhasePowerFactorAEdt.setText(String.format(Locale.US, "%.3f", displayVals[1]));
                binding.singlePhasePowerFactorTotalEdt.setText(String.format(Locale.US, "%.3f", displayVals[1]));

                binding.ccAEdt.setText(String.format(Locale.US, "%.3f", aConnKva));
                binding.connectedCapacityTotalEdt.setText(String.format(Locale.US, "%.3f", aConnKva));
                binding.customerAEdt.setText(String.format(Locale.US, "%.0f", aCust));
                binding.customerTotalTv.setText(String.format(Locale.US, "%.0f", aCust));
            } else if (phase.equalsIgnoreCase("2")) {
                double bKw = 0.0;
                double bPF = 0.0;
                double bConnKva = 0.0;
                double bCust = 0.0;
                powerFactorCount = 0;

                for (int i = 0; i < currentCustomerList.size(); i++) {
                    JsonObject kwObject = currentCustomerList.get(i).getActualKWObject();
                    JsonObject pfObject = currentCustomerList.get(i).getActualPfObject();
                    JsonObject kVaObject = currentCustomerList.get(i).getConnKVAObject();
                    JsonObject custObject = currentCustomerList.get(i).getCustNoObject();

                    bKw += getSafeDouble(kwObject, "2");
                    double pf = getSafeDouble(pfObject, "2");
                    if (pf > 0) {
                        bPF += pf;
                        powerFactorCount++;
                    }
                    bConnKva += getSafeDouble(kVaObject, "2");
                    bCust += getSafeDouble(custObject, "2");
                }

                double averagePF = powerFactorCount > 0 ? bPF / powerFactorCount : 0.0;
                double[] displayVals = getValues(bKw, averagePF, selectedFormat);

                binding.singlePhaseRealPowerBEdt.setText(String.format(Locale.US, "%.3f", displayVals[0]));
                binding.singlePhaseRealPowerTotalEdt.setText(String.format(Locale.US, "%.3f", displayVals[0]));

                binding.singlePhasePowerFactorBEdt.setText(String.format(Locale.US, "%.3f", displayVals[1]));
                binding.singlePhasePowerFactorTotalEdt.setText(String.format(Locale.US, "%.3f", displayVals[1]));

                binding.ccBEdt.setText(String.format(Locale.US, "%.3f", bConnKva));
                binding.connectedCapacityTotalEdt.setText(String.format(Locale.US, "%.3f", bConnKva));

                binding.customerBEdt.setText(String.format(Locale.US, "%.0f", bCust));
                binding.customerTotalTv.setText(String.format(Locale.US, "%.0f", bCust));
            } else if (phase.equalsIgnoreCase("3")) {
                double cKw = 0.0;
                double cPF = 0.0;
                double cConnKva = 0.0;
                double cCust = 0.0;
                powerFactorCount = 0;

                for (int i = 0; i < currentCustomerList.size(); i++) {
                    JsonObject kwObject = currentCustomerList.get(i).getActualKWObject();
                    JsonObject pfObject = currentCustomerList.get(i).getActualPfObject();
                    JsonObject kVaObject = currentCustomerList.get(i).getConnKVAObject();
                    JsonObject custObject = currentCustomerList.get(i).getCustNoObject();

                    cKw += getSafeDouble(kwObject, "3");
                    double pf = getSafeDouble(pfObject, "3");
                    if (pf > 0) {
                        cPF += pf;
                        powerFactorCount++;
                    }
                    cConnKva += getSafeDouble(kVaObject, "3");
                    cCust += getSafeDouble(custObject, "3");
                }

                double averagePF = powerFactorCount > 0 ? cPF / powerFactorCount : 0.0;
                double[] displayVals = getValues(cKw, averagePF, selectedFormat);

                binding.singlePhaseRealPowerCEdt.setText(String.format(Locale.US, "%.3f", displayVals[0]));
                binding.singlePhaseRealPowerTotalEdt.setText(String.format(Locale.US, "%.3f", displayVals[0]));

                binding.singlePhasePowerFactorCEdt.setText(String.format(Locale.US, "%.3f", displayVals[1]));
                binding.singlePhasePowerFactorTotalEdt.setText(String.format(Locale.US, "%.3f", displayVals[1]));

                binding.ccCEdt.setText(String.format(Locale.US, "%.3f", cConnKva));
                binding.connectedCapacityTotalEdt.setText(String.format(Locale.US, "%.3f", cConnKva));

                binding.customerCEdt.setText(String.format(Locale.US, "%.0f", cCust));
                binding.customerTotalTv.setText(String.format(Locale.US, "%.0f", cCust));
            } else if (phase.equalsIgnoreCase("4")) {
                double aKw = 0.0;
                double bKw = 0.0;
                double aPF = 0.0;
                double bPF = 0.0;
                double aConnKva = 0.0;
                double bConnKva = 0.0;
                double aCust = 0.0;
                double bCust = 0.0;
                powerFactorCount = 0;

                for (int i = 0; i < currentCustomerList.size(); i++) {
                    JsonObject kwObject = currentCustomerList.get(i).getActualKWObject();
                    JsonObject pfObject = currentCustomerList.get(i).getActualPfObject();
                    JsonObject kVaObject = currentCustomerList.get(i).getConnKVAObject();
                    JsonObject custObject = currentCustomerList.get(i).getCustNoObject();

                    aKw += getSafeDouble(kwObject, "1");
                    bKw += getSafeDouble(kwObject, "2");

                    aPF += getSafeDouble(pfObject, "1");
                    bPF += getSafeDouble(pfObject, "2");
                    powerFactorCount++;

                    aConnKva += getSafeDouble(kVaObject, "1");
                    bConnKva += getSafeDouble(kVaObject, "2");
                    aCust += getSafeDouble(custObject, "1");
                    bCust += getSafeDouble(custObject, "2");
                }

                double avgAPF = powerFactorCount > 0 ? aPF / powerFactorCount : 0.0;
                double avgBPF = powerFactorCount > 0 ? bPF / powerFactorCount : 0.0;
                double overallPF = getCalculation(
                        new double[]{aKw, bKw},
                        new double[]{avgAPF, avgBPF}
                );

                double[] aVals = getValues(aKw, avgAPF, selectedFormat);
                double[] bVals = getValues(bKw, avgBPF, selectedFormat);
                double[] totalVals = getValues(aKw + bKw, overallPF, selectedFormat);

                binding.singlePhaseRealPowerAEdt.setText(String.format(Locale.US, "%.3f", aVals[0]));
                binding.singlePhaseRealPowerBEdt.setText(String.format(Locale.US, "%.3f", bVals[0]));
                binding.singlePhaseRealPowerTotalEdt.setText(String.format(Locale.US, "%.3f", totalVals[0]));

                binding.singlePhasePowerFactorAEdt.setText(String.format(Locale.US, "%.3f", aVals[1]));
                binding.singlePhasePowerFactorBEdt.setText(String.format(Locale.US, "%.3f", bVals[1]));
                binding.singlePhasePowerFactorTotalEdt.setText(String.format(Locale.US, "%.3f", totalVals[1]));

                binding.ccAEdt.setText(String.format(Locale.US, "%.3f", aConnKva));
                binding.ccBEdt.setText(String.format(Locale.US, "%.3f", bConnKva));
                binding.connectedCapacityTotalEdt.setText(String.format(Locale.US, "%.3f", aConnKva + bConnKva));

                binding.customerAEdt.setText(String.format(Locale.US, "%.0f", aCust));
                binding.customerBEdt.setText(String.format(Locale.US, "%.0f", bCust));
                binding.customerTotalTv.setText(String.format(Locale.US, "%.0f", aCust + bCust));
            } else if (phase.equalsIgnoreCase("5")) {
                double aKw = 0.0;
                double cKw = 0.0;
                double aPF = 0.0;
                double cPF = 0.0;
                double aConnKva = 0.0;
                double cConnKva = 0.0;
                double aCust = 0.0;
                double cCust = 0.0;
                powerFactorCount = 0;

                for (int i = 0; i < currentCustomerList.size(); i++) {
                    JsonObject kwObject = currentCustomerList.get(i).getActualKWObject();
                    JsonObject pfObject = currentCustomerList.get(i).getActualPfObject();
                    JsonObject kVaObject = currentCustomerList.get(i).getConnKVAObject();
                    JsonObject custObject = currentCustomerList.get(i).getCustNoObject();

                    aKw += getSafeDouble(kwObject, "1");
                    cKw += getSafeDouble(kwObject, "3");

                    aPF += getSafeDouble(pfObject, "1");
                    cPF += getSafeDouble(pfObject, "3");
                    powerFactorCount++;

                    aConnKva += getSafeDouble(kVaObject, "1");
                    cConnKva += getSafeDouble(kVaObject, "3");

                    aCust += getSafeDouble(custObject, "1");
                    cCust += getSafeDouble(custObject, "3");
                }

                double avgAPF = powerFactorCount > 0 ? aPF / powerFactorCount : 0.0;
                double avgCPF = powerFactorCount > 0 ? cPF / powerFactorCount : 0.0;
                double overallPF = getCalculation(
                        new double[]{aKw, cKw},
                        new double[]{avgAPF, avgCPF}
                );

                double[] aVals = getValues(aKw, avgAPF, selectedFormat);
                double[] cVals = getValues(cKw, avgCPF, selectedFormat);
                double[] totalVals = getValues(aKw + cKw, overallPF, selectedFormat);

                binding.singlePhaseRealPowerAEdt.setText(String.format(Locale.US, "%.3f", aVals[0]));
                binding.singlePhaseRealPowerCEdt.setText(String.format(Locale.US, "%.3f", cVals[0]));
                binding.singlePhaseRealPowerTotalEdt.setText(String.format(Locale.US, "%.3f", totalVals[0]));

                binding.singlePhasePowerFactorAEdt.setText(String.format(Locale.US, "%.3f", aVals[1]));
                binding.singlePhasePowerFactorCEdt.setText(String.format(Locale.US, "%.3f", cVals[1]));
                binding.singlePhasePowerFactorTotalEdt.setText(String.format(Locale.US, "%.3f", totalVals[1]));

                binding.ccAEdt.setText(String.format(Locale.US, "%.3f", aConnKva));
                binding.ccCEdt.setText(String.format(Locale.US, "%.3f", cConnKva));
                binding.connectedCapacityTotalEdt.setText(String.format(Locale.US, "%.3f", aConnKva + cConnKva));

                binding.customerAEdt.setText(String.format(Locale.US, "%.0f", aCust));
                binding.customerCEdt.setText(String.format(Locale.US, "%.0f", cCust));
                binding.customerTotalTv.setText(String.format(Locale.US, "%.0f", aCust + cCust));
            } else if (phase.equalsIgnoreCase("6")) {
                double bKw = 0.0;
                double cKw = 0.0;
                double bPF = 0.0;
                double cPF = 0.0;
                double bConnKva = 0.0;
                double cConnKva = 0.0;
                double bCust = 0.0;
                double cCust = 0.0;
                powerFactorCount = 0;

                for (int i = 0; i < currentCustomerList.size(); i++) {
                    JsonObject kwObject = currentCustomerList.get(i).getActualKWObject();
                    JsonObject pfObject = currentCustomerList.get(i).getActualPfObject();
                    JsonObject kVaObject = currentCustomerList.get(i).getConnKVAObject();
                    JsonObject custObject = currentCustomerList.get(i).getCustNoObject();

                    bKw += getSafeDouble(kwObject, "2");
                    cKw += getSafeDouble(kwObject, "3");

                    bPF += getSafeDouble(pfObject, "2");
                    cPF += getSafeDouble(pfObject, "3");
                    powerFactorCount++;

                    bConnKva += getSafeDouble(kVaObject, "2");
                    cConnKva += getSafeDouble(kVaObject, "3");

                    bCust += getSafeDouble(custObject, "2");
                    cCust += getSafeDouble(custObject, "3");
                }

                double avgBPF = powerFactorCount > 0 ? bPF / powerFactorCount : 0.0;
                double avgCPF = powerFactorCount > 0 ? cPF / powerFactorCount : 0.0;
                double overallPF = getCalculation(
                        new double[]{bKw, cKw},
                        new double[]{avgBPF, avgCPF}
                );

                double[] bVals = getValues(bKw, avgBPF, selectedFormat);
                double[] cVals = getValues(cKw, avgCPF, selectedFormat);
                double[] totalVals = getValues(bKw + cKw, overallPF, selectedFormat);

                binding.singlePhaseRealPowerBEdt.setText(String.format(Locale.US, "%.3f", bVals[0]));
                binding.singlePhaseRealPowerCEdt.setText(String.format(Locale.US, "%.3f", cVals[0]));
                binding.singlePhaseRealPowerTotalEdt.setText(String.format(Locale.US, "%.3f", totalVals[0]));

                binding.singlePhasePowerFactorBEdt.setText(String.format(Locale.US, "%.3f", bVals[1]));
                binding.singlePhasePowerFactorCEdt.setText(String.format(Locale.US, "%.3f", cVals[1]));
                binding.singlePhasePowerFactorTotalEdt.setText(String.format(Locale.US, "%.3f", totalVals[1]));

                binding.ccBEdt.setText(String.format(Locale.US, "%.3f", bConnKva));
                binding.ccCEdt.setText(String.format(Locale.US, "%.3f", cConnKva));
                binding.connectedCapacityTotalEdt.setText(String.format(Locale.US, "%.3f", bConnKva + cConnKva));

                binding.customerBEdt.setText(String.format(Locale.US, "%.0f", bCust));
                binding.customerCEdt.setText(String.format(Locale.US, "%.0f", cCust));
                binding.customerTotalTv.setText(String.format(Locale.US, "%.0f", bCust + cCust));
            } else {
                double aKw = 0.0;
                double bKw = 0.0;
                double cKw = 0.0;
                double aPF = 0.0;
                double bPF = 0.0;
                double cPF = 0.0;
                double aConnKva = 0.0;
                double bConnKva = 0.0;
                double cConnKva = 0.0;
                double aCust = 0.0;
                double bCust = 0.0;
                double cCust = 0.0;
                powerFactorCount = 0;

                for (int i = 0; i < currentCustomerList.size(); i++) {
                    JsonObject kwObject = currentCustomerList.get(i).getActualKWObject();
                    JsonObject pfObject = currentCustomerList.get(i).getActualPfObject();
                    JsonObject kVaObject = currentCustomerList.get(i).getConnKVAObject();
                    JsonObject custObject = currentCustomerList.get(i).getCustNoObject();

                    aKw += getSafeDouble(kwObject, "1");
                    bKw += getSafeDouble(kwObject, "2");
                    cKw += getSafeDouble(kwObject, "3");

                    aPF += getSafeDouble(pfObject, "1");
                    bPF += getSafeDouble(pfObject, "2");
                    cPF += getSafeDouble(pfObject, "3");
                    powerFactorCount++;

                    aConnKva += getSafeDouble(kVaObject, "1");
                    bConnKva += getSafeDouble(kVaObject, "2");
                    cConnKva += getSafeDouble(kVaObject, "3");

                    aCust += getSafeDouble(custObject, "1");
                    bCust += getSafeDouble(custObject, "2");
                    cCust += getSafeDouble(custObject, "3");
                }

                double avgAPF = powerFactorCount > 0 ? aPF / powerFactorCount : 0.0;
                double avgBPF = powerFactorCount > 0 ? bPF / powerFactorCount : 0.0;
                double avgCPF = powerFactorCount > 0 ? cPF / powerFactorCount : 0.0;
                double overallPF = getCalculation(
                        new double[]{aKw, bKw, cKw},
                        new double[]{avgAPF, avgBPF, avgCPF}
                );

                double[] aVals = getValues(aKw, avgAPF, selectedFormat);
                double[] bVals = getValues(bKw, avgBPF, selectedFormat);
                double[] cVals = getValues(cKw, avgCPF, selectedFormat);
                double[] totalVals = getValues(aKw + bKw + cKw, overallPF, selectedFormat);

                binding.singlePhaseRealPowerAEdt.setText(String.format(Locale.US, "%.3f", aVals[0]));
                binding.singlePhaseRealPowerBEdt.setText(String.format(Locale.US, "%.3f", bVals[0]));
                binding.singlePhaseRealPowerCEdt.setText(String.format(Locale.US, "%.3f", cVals[0]));
                binding.singlePhaseRealPowerTotalEdt.setText(String.format(Locale.US, "%.3f", totalVals[0]));

                binding.singlePhasePowerFactorAEdt.setText(String.format(Locale.US, "%.3f", aVals[1]));
                binding.singlePhasePowerFactorBEdt.setText(String.format(Locale.US, "%.3f", bVals[1]));
                binding.singlePhasePowerFactorCEdt.setText(String.format(Locale.US, "%.3f", cVals[1]));
                binding.singlePhasePowerFactorTotalEdt.setText(String.format(Locale.US, "%.3f", totalVals[1]));

                binding.ccAEdt.setText(String.format(Locale.US, "%.3f", aConnKva));
                binding.ccBEdt.setText(String.format(Locale.US, "%.3f", bConnKva));
                binding.ccCEdt.setText(String.format(Locale.US, "%.3f", cConnKva));
                binding.connectedCapacityTotalEdt.setText(String.format(Locale.US, "%.3f", aConnKva + bConnKva + cConnKva));

                binding.customerAEdt.setText(String.format(Locale.US, "%.0f", aCust));
                binding.customerBEdt.setText(String.format(Locale.US, "%.0f", bCust));
                binding.customerCEdt.setText(String.format(Locale.US, "%.0f", cCust));
                binding.customerTotalTv.setText(String.format(Locale.US, "%.0f", aCust + bCust + cCust));
            }
        }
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
            if (binding != null && binding.spNumberEdt.getText() != null && binding.locationSpinnerBar.getSelectedItem() != null && binding.statusSpinnerBar.getSelectedItem() != null) {
                Bundle bundle = new Bundle();
                bundle.putString("DeviceNumber", binding.spNumberEdt.getText().toString().trim().toUpperCase(java.util.Locale.US));
                bundle.putString("DeviceType", "SpotLoad");

                if (binding.locationSpinnerBar.getSelectedItem().toString().equals("At ToNode")) {
                    bundle.putString("Location", "2");
                } else {
                    bundle.putString("Location", "1");
                }

                if (phaseType.equals("ThreePhase")) {
                    bundle.putString("PhaseType", "ThreePhase");
                } else {
                    bundle.putString("PhaseType", "SinglePhase");
                }

                bundle.putString("LoadValue", loadType);

                Args.setSpotloadParameter(bundle);
            }
        }

    }

    @Override
    public void onResume() {
        super.onResume();
        requireView().requestLayout();
    }

}