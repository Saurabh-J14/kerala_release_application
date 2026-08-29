package com.techlabs.apdcl.view.sxst;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.google.android.material.snackbar.Snackbar;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.DataBase.Room.AppDatabase;
import com.techlabs.apdcl.DataBase.Room.CustomerData;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.ListDataManager;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.Utils.ResponseDataUtils;
import com.techlabs.apdcl.databinding.AddCustomerLayoutSxstBinding;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddCustomerInfoDialog extends Dialog {

    private final String phaseValue;
    private final String phaseType;
    private final String loadType;
    private final List<View> viewList = new ArrayList<>();
    private final Context mainContext;
    private AddCustomerLayoutSxstBinding binding;
    private LayoutInflater layoutInflater;
    private int a = 1;
    private PrefManager prefManager;
    private AppDatabase appDatabase;
    private String uploadId;
    private String applicationId;
    private String fileName;


    public AddCustomerInfoDialog(@NonNull Context context, String phaseType, String phase, String loadType, String uploadId) {
        this(context, phaseType, phase, loadType, uploadId, null, null);
    }

    public AddCustomerInfoDialog(@NonNull Context context, String phaseType, String phase, String loadType, String uploadId, String applicationId, String fileName) {
        super(context);
        this.mainContext = context;
        this.phaseType = phaseType;
        this.phaseValue = phase;
        this.loadType = loadType;
        this.uploadId = uploadId;
        this.applicationId = applicationId;
        this.fileName = fileName;
    }

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = AddCustomerLayoutSxstBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        layoutInflater = getLayoutInflater();
        prefManager = new PrefManager(mainContext);
        appDatabase = AppDatabase.getInstance(mainContext);

        @SuppressLint("InflateParams")
        View child = layoutInflater.inflate(R.layout.add_header_title_sxst_layout, null);
        binding.dynamicLayout.addView(child);
        final int random = new Random().nextInt(61) + 20;
        TextView actualKva = child.findViewById(R.id.actual_kva);
        TextView actualPf = child.findViewById(R.id.actual_pf);
        TextView connectedKva = child.findViewById(R.id.connected_kva);
        TextView customer = child.findViewById(R.id.customer);

        if (loadType.equalsIgnoreCase("1")) {
            //KVA & PF
            actualKva.setText("Actual kVa");
            actualPf.setText("Actual PF");
            connectedKva.setText("Conn kVa");
            customer.setText("Cust.#");
        } else if (loadType.equalsIgnoreCase("0")) {
            //KW & Kvar
            actualKva.setText("Actual kW");
            actualPf.setText("Actual kVar");
            connectedKva.setText("Conn kVa");
            customer.setText("Cust.#");
        } else {
            //KW & PF
            actualKva.setText("Actual kW");
            actualPf.setText("Actual PF");
            connectedKva.setText("Conn kVa");
            customer.setText("Cust.#");
        }

        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                final List<CustomerData> list = appDatabase.customerDataDao().getUniqueCustomers();
                new Handler(Looper.getMainLooper()).post(() -> {
                    if (binding != null) {
                        if (list.isEmpty()) {
                            AddDefaultCustomer(random);
                        } else {
                            updateUi(list);
                        }
                    }
                });
            } catch (Exception e) {
                Log.e("SpotLoad", "Database Error", e);
            }
        });

        ListDataManager.clearData();
        ListDataManager.clearDefaultData();

        binding.okbtn.setOnClickListener(v -> Executors.newSingleThreadExecutor().execute(() -> {
            appDatabase.customerDataDao().deleteAll();
            new Handler(Looper.getMainLooper()).post(this::checkDetails);
        }));

        binding.add.setOnClickListener(v -> {
            addDynamicViews(random, a++);
        });

        binding.remove.setOnClickListener(v -> {
            removeDynamicViews();
        });

        binding.canclebtn.setOnClickListener(v -> {
            dismiss();
        });

        getConsumerClasses();
    }

    private void AddDefaultCustomer(int random) {
        if (phaseType.equals("ThreePhase")) {
            @SuppressLint("InflateParams")
            View child1 = layoutInflater.inflate(R.layout.three_phase_sxst_layout, null);
            binding.dynamicLayout.addView(child1);
            viewList.add(child1);
            EditText custNo = child1.findViewById(R.id.customerNumber);
            String combinedData = random + "-" + a;
            custNo.setText(combinedData);
            Spinner spinner = child1.findViewById(R.id.cust_type_spinnerBar);
            if (prefManager.getConsumerClasses() != null) {
                ArrayAdapter<String> locationAdapters = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, prefManager.getConsumerClasses());
                spinner.setAdapter(locationAdapters);
            }
        } else {
            if (phaseValue.equals("1")) {
                @SuppressLint("InflateParams")
                View byPhaseALayout = layoutInflater.inflate(R.layout.by_phase_a_sxst_layout, null);
                binding.dynamicLayout.addView(byPhaseALayout);
                viewList.add(byPhaseALayout);

                EditText editText = byPhaseALayout.findViewById(R.id.customerNumber);
                String combinedData = random + "-" + a;
                editText.setText(combinedData);
                Spinner spinner = byPhaseALayout.findViewById(R.id.cust_type_spinnerBar);
                if (prefManager.getConsumerClasses() != null) {
                    ArrayAdapter<String> locationAdapters = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, prefManager.getConsumerClasses());
                    spinner.setAdapter(locationAdapters);
                }
            } else if (phaseValue.equals("2")) {
                @SuppressLint("InflateParams")
                View byPhaseBLayout = layoutInflater.inflate(R.layout.by_phase_b_sxstlayout, null);
                binding.dynamicLayout.addView(byPhaseBLayout);
                viewList.add(byPhaseBLayout);

                EditText editText = byPhaseBLayout.findViewById(R.id.customerNumber);
                String combinedData = random + "-" + a;
                editText.setText(combinedData);
                Spinner spinner = byPhaseBLayout.findViewById(R.id.cust_type_spinnerBar);
                if (prefManager.getConsumerClasses() != null) {
                    ArrayAdapter<String> locationAdapters = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, prefManager.getConsumerClasses());
                    spinner.setAdapter(locationAdapters);
                }
            } else if (phaseValue.equals("3")) {
                @SuppressLint("InflateParams")
                View byPhaseCLayout = layoutInflater.inflate(R.layout.by_phase_c_layout, null);
                binding.dynamicLayout.addView(byPhaseCLayout);
                viewList.add(byPhaseCLayout);

                EditText editText = byPhaseCLayout.findViewById(R.id.customerNumber);
                String combinedData = random + "-" + a;
                editText.setText(combinedData);
                Spinner spinner = byPhaseCLayout.findViewById(R.id.cust_type_spinnerBar);
                if (prefManager.getConsumerClasses() != null) {
                    ArrayAdapter<String> locationAdapters = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, prefManager.getConsumerClasses());
                    spinner.setAdapter(locationAdapters);
                }
            } else if (phaseValue.equals("4")) {
                @SuppressLint("InflateParams")
                View byPhaseABLayout = layoutInflater.inflate(R.layout.by_phase_ab_layout, null);
                binding.dynamicLayout.addView(byPhaseABLayout);
                viewList.add(byPhaseABLayout);

                EditText editText = byPhaseABLayout.findViewById(R.id.customerNumber);
                String combinedData = random + "-" + a;
                editText.setText(combinedData);
                Spinner spinner = byPhaseABLayout.findViewById(R.id.cust_type_spinnerBar);
                if (prefManager.getConsumerClasses() != null) {
                    ArrayAdapter<String> locationAdapters = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, prefManager.getConsumerClasses());
                    spinner.setAdapter(locationAdapters);
                }
            } else if (phaseValue.equals("5")) {
                @SuppressLint("InflateParams")
                View byPhaseACLayout = layoutInflater.inflate(R.layout.by_phase_ac_layout, null);
                binding.dynamicLayout.addView(byPhaseACLayout);
                viewList.add(byPhaseACLayout);

                EditText editText = byPhaseACLayout.findViewById(R.id.customerNumber);
                String combinedData = random + "-" + a;
                editText.setText(combinedData);

                Spinner spinner = byPhaseACLayout.findViewById(R.id.cust_type_spinnerBar);
                if (prefManager.getConsumerClasses() != null) {
                    ArrayAdapter<String> locationAdapters = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, prefManager.getConsumerClasses());
                    spinner.setAdapter(locationAdapters);
                }

            } else if (phaseValue.equals("6")) {
                @SuppressLint("InflateParams")
                View byPhaseBCLayout = layoutInflater.inflate(R.layout.by_phase_bc_layout, null);
                binding.dynamicLayout.addView(byPhaseBCLayout);
                viewList.add(byPhaseBCLayout);

                EditText editText = byPhaseBCLayout.findViewById(R.id.customerNumber);
                String combinedData = random + "-" + a;
                editText.setText(combinedData);

                Spinner spinner = byPhaseBCLayout.findViewById(R.id.cust_type_spinnerBar);
                if (prefManager.getConsumerClasses() != null) {
                    ArrayAdapter<String> locationAdapters = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, prefManager.getConsumerClasses());
                    spinner.setAdapter(locationAdapters);
                }

            } else {
                @SuppressLint("InflateParams")
                View byPhaseABCLayout = layoutInflater.inflate(R.layout.by_phase_abc_layout, null);
                binding.dynamicLayout.addView(byPhaseABCLayout);
                viewList.add(byPhaseABCLayout);

                EditText editText = byPhaseABCLayout.findViewById(R.id.customerNumber);
                String combinedData = random + "-" + a;
                editText.setText(combinedData);
                Spinner spinner = byPhaseABCLayout.findViewById(R.id.cust_type_spinnerBar);
                if (prefManager.getConsumerClasses() != null) {
                    ArrayAdapter<String> locationAdapters = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, prefManager.getConsumerClasses());
                    spinner.setAdapter(locationAdapters);
                }
            }
        }
    }

    private String[] getFormattedDisplayValues(JsonObject kwObject, JsonObject pfObject, String phaseKey) {
        double kw = ResponseDataUtils.getSafeDouble(kwObject, phaseKey);
        double pf = ResponseDataUtils.getSafeDouble(pfObject, phaseKey);

        double displayKw = kw;
        double displayPf = pf;

        if (loadType != null) {
            if (loadType.equalsIgnoreCase("1")) {
                displayKw = pf > 0 ? (kw * 100.0) / pf : 0.0;
                displayPf = pf;
            } else if (loadType.equalsIgnoreCase("0")) {
                double kva = pf > 0 ? (kw * 100.0) / pf : 0.0;
                displayKw = kw;
                displayPf = Math.sqrt(Math.max(0.0, (kva * kva) - (kw * kw)));
            }
        }

        return new String[]{
            String.format(java.util.Locale.US, "%.3f", displayKw),
            String.format(java.util.Locale.US, "%.3f", displayPf)
        };
    }

    private void updateUi(List<CustomerData> list) {
        if (list == null || list.isEmpty()) return;
        if (list.get(0).getPhaseType().equalsIgnoreCase("ThreePhase")) {
            for (int i = 0; i < list.size(); i++) {
                @SuppressLint("InflateParams")
                View child1 = layoutInflater.inflate(R.layout.three_phase_sxst_layout, null);
                binding.dynamicLayout.addView(child1);
                viewList.add(child1);
                EditText custNo = child1.findViewById(R.id.customerNumber);
                custNo.setText(list.get(i).getCustomerNumber());

                Spinner spinner = child1.findViewById(R.id.cust_type_spinnerBar);
                if (prefManager.getConsumerClasses() != null) {
                    ArrayAdapter<String> locationAdapters = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, prefManager.getConsumerClasses());
                    spinner.setAdapter(locationAdapters);
                    if (list.get(i).getCustomerType() != null && !list.get(i).getCustomerType().isEmpty()) {
                        String item = list.get(i).getCustomerType();
                        int spinnerPosition = locationAdapters.getPosition(item);
                        if (spinnerPosition != -1) {
                            spinner.setSelection(spinnerPosition);
                        }
                    }
                }

                Spinner statusSpinner = child1.findViewById(R.id.statusSpinnerBar);
                int savedStatus = list.get(i).getStatus();
                String targetStatus = (savedStatus == 0) ? "Connected" : "DisConnected";
                for (int j = 0; j < statusSpinner.getCount(); j++) {
                    if (statusSpinner.getItemAtPosition(j).toString().equalsIgnoreCase(targetStatus)) {
                        statusSpinner.setSelection(j);
                        break;
                    }
                }

                TextView phase = child1.findViewById(R.id.Phase);
                phase.setText("ABC");

                JsonObject kwObject = list.get(i).getActualKWObject();
                JsonObject pfObject = list.get(i).getActualPfObject();
                JsonObject kVaObject = list.get(i).getConnKVAObject();
                JsonObject custObject = list.get(i).getCustNoObject();

                String[] formattedVals = getFormattedDisplayValues(kwObject, pfObject, "7");

                EditText actualKw = child1.findViewById(R.id.actualKva);
                actualKw.setText(formattedVals[0]);

                //Actual PF
                EditText actualPf = child1.findViewById(R.id.actualpf);
                actualPf.setText(formattedVals[1]);

                EditText connectedKva = child1.findViewById(R.id.connectedKva);
                connectedKva.setText(String.valueOf(ResponseDataUtils.getSafeDouble(kVaObject, "7")));

                EditText custCount = child1.findViewById(R.id.custCount);
                custCount.setText(String.valueOf(ResponseDataUtils.getSafeDouble(custObject, "7")));

            }
        } else {
            if (phaseValue.equalsIgnoreCase("1")) {
                for (int i = 0; i < list.size(); i++) {
                    @SuppressLint("InflateParams")
                    View byPhaseALayout = layoutInflater.inflate(R.layout.by_phase_a_sxst_layout, null);
                    binding.dynamicLayout.addView(byPhaseALayout);
                    viewList.add(byPhaseALayout);

                    EditText editText = byPhaseALayout.findViewById(R.id.customerNumber);
                    editText.setText(list.get(i).getCustomerNumber());

                    Spinner spinner = byPhaseALayout.findViewById(R.id.cust_type_spinnerBar);
                    if (prefManager.getConsumerClasses() != null) {
                        ArrayAdapter<String> locationAdapters = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, prefManager.getConsumerClasses());
                        spinner.setAdapter(locationAdapters);
                        if (list.get(i).getCustomerType() != null && !list.get(i).getCustomerType().isEmpty()) {
                            String item = list.get(i).getCustomerType();
                            int spinnerPosition = locationAdapters.getPosition(item);
                            if (spinnerPosition != -1) {
                                spinner.setSelection(spinnerPosition);
                            }
                        }
                    }

                    Spinner statusSpinner = byPhaseALayout.findViewById(R.id.statusSpinnerBar);
                    int savedStatus = list.get(i).getStatus();
                    String targetStatus = (savedStatus == 0) ? "Connected" : "DisConnected";
                    for (int j = 0; j < statusSpinner.getCount(); j++) {
                        if (statusSpinner.getItemAtPosition(j).toString().equalsIgnoreCase(targetStatus)) {
                            statusSpinner.setSelection(j);
                            break;
                        }
                    }

                    TextView phase = byPhaseALayout.findViewById(R.id.Phase);
                    phase.setText("A");

                    JsonObject kwObject = list.get(i).getActualKWObject();
                    JsonObject pfObject = list.get(i).getActualPfObject();
                    JsonObject kVaObject = list.get(i).getConnKVAObject();
                    JsonObject custObject = list.get(i).getCustNoObject();

                    String[] formattedVals = getFormattedDisplayValues(kwObject, pfObject, "1");
                    EditText actualKw = byPhaseALayout.findViewById(R.id.actualKva);
                    actualKw.setText(formattedVals[0]);

                    //Actual PF
                    EditText actualPf = byPhaseALayout.findViewById(R.id.aActualPf);
                    actualPf.setText(formattedVals[1]);

                    EditText connectedKva = byPhaseALayout.findViewById(R.id.connectedKva);
                    connectedKva.setText(String.valueOf(ResponseDataUtils.getSafeDouble(kVaObject, "1")));

                    EditText custCount = byPhaseALayout.findViewById(R.id.customerCount);
                    custCount.setText(String.valueOf(ResponseDataUtils.getSafeDouble(custObject, "1")));

                }
            } else if (phaseValue.equalsIgnoreCase("2")) {
                for (int i = 0; i < list.size(); i++) {
                    @SuppressLint("InflateParams")
                    View byPhaseBLayout = layoutInflater.inflate(R.layout.by_phase_b_sxstlayout, null);
                    binding.dynamicLayout.addView(byPhaseBLayout);
                    viewList.add(byPhaseBLayout);

                    EditText editText = byPhaseBLayout.findViewById(R.id.customerNumber);
                    editText.setText(list.get(i).getCustomerNumber());

                    Spinner spinner = byPhaseBLayout.findViewById(R.id.cust_type_spinnerBar);
                    if (prefManager.getConsumerClasses() != null) {
                        ArrayAdapter<String> locationAdapters = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, prefManager.getConsumerClasses());
                        spinner.setAdapter(locationAdapters);
                        if (list.get(i).getCustomerType() != null && !list.get(i).getCustomerType().isEmpty()) {
                            String item = list.get(i).getCustomerType();
                            int spinnerPosition = locationAdapters.getPosition(item);
                            if (spinnerPosition != -1) {
                                spinner.setSelection(spinnerPosition);
                            }
                        }
                    }

                    Spinner statusSpinner = byPhaseBLayout.findViewById(R.id.statusSpinnerBar);
                    int savedStatus = list.get(i).getStatus();
                    String targetStatus = (savedStatus == 0) ? "Connected" : "DisConnected";
                    for (int j = 0; j < statusSpinner.getCount(); j++) {
                        if (statusSpinner.getItemAtPosition(j).toString().equalsIgnoreCase(targetStatus)) {
                            statusSpinner.setSelection(j);
                            break;
                        }
                    }

                    TextView phase = byPhaseBLayout.findViewById(R.id.bPhase);
                    phase.setText("B");

                    JsonObject kwObject = list.get(i).getActualKWObject();
                    JsonObject pfObject = list.get(i).getActualPfObject();
                    JsonObject kVaObject = list.get(i).getConnKVAObject();
                    JsonObject custObject = list.get(i).getCustNoObject();

                    String[] formattedVals = getFormattedDisplayValues(kwObject, pfObject, "2");
                    EditText actualKw = byPhaseBLayout.findViewById(R.id.actualBKva);
                    actualKw.setText(formattedVals[0]);

                    //Actual PF
                    EditText actualPf = byPhaseBLayout.findViewById(R.id.actualBPF);
                    actualPf.setText(formattedVals[1]);

                    EditText connectedKva = byPhaseBLayout.findViewById(R.id.connectedBKva);
                    connectedKva.setText(String.valueOf(ResponseDataUtils.getSafeDouble(kVaObject, "2")));

                    EditText custCount = byPhaseBLayout.findViewById(R.id.customerBCount);
                    custCount.setText(String.valueOf(ResponseDataUtils.getSafeDouble(custObject, "2")));

                }

            } else if (phaseValue.equalsIgnoreCase("3")) {
                for (int i = 0; i < list.size(); i++) {
                    @SuppressLint("InflateParams")
                    View byPhaseCLayout = layoutInflater.inflate(R.layout.by_phase_c_layout, null);
                    binding.dynamicLayout.addView(byPhaseCLayout);
                    viewList.add(byPhaseCLayout);

                    EditText editText = byPhaseCLayout.findViewById(R.id.customerNumber);
                    editText.setText(list.get(i).getCustomerNumber());

                    Spinner spinner = byPhaseCLayout.findViewById(R.id.cust_type_spinnerBar);
                    if (prefManager.getConsumerClasses() != null) {
                        ArrayAdapter<String> locationAdapters = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, prefManager.getConsumerClasses());
                        spinner.setAdapter(locationAdapters);
                        if (list.get(i).getCustomerType() != null && !list.get(i).getCustomerType().isEmpty()) {
                            String item = list.get(i).getCustomerType();
                            int spinnerPosition = locationAdapters.getPosition(item);
                            if (spinnerPosition != -1) {
                                spinner.setSelection(spinnerPosition);
                            }
                        }
                    }

                    Spinner statusSpinner = byPhaseCLayout.findViewById(R.id.statusSpinnerBar);
                    int savedStatus = list.get(i).getStatus();
                    String targetStatus = (savedStatus == 0) ? "Connected" : "DisConnected";
                    for (int j = 0; j < statusSpinner.getCount(); j++) {
                        if (statusSpinner.getItemAtPosition(j).toString().equalsIgnoreCase(targetStatus)) {
                            statusSpinner.setSelection(j);
                            break;
                        }
                    }

                    TextView phase = byPhaseCLayout.findViewById(R.id.cPhase);
                    phase.setText("C");

                    JsonObject kwObject = list.get(i).getActualKWObject();
                    JsonObject pfObject = list.get(i).getActualPfObject();
                    JsonObject kVaObject = list.get(i).getConnKVAObject();
                    JsonObject custObject = list.get(i).getCustNoObject();

                    String[] formattedVals = getFormattedDisplayValues(kwObject, pfObject, "3");
                    EditText actualKw = byPhaseCLayout.findViewById(R.id.actualCKva);
                    actualKw.setText(formattedVals[0]);

                    //Actual PF
                    EditText actualPf = byPhaseCLayout.findViewById(R.id.actualCPf);
                    actualPf.setText(formattedVals[1]);

                    EditText connectedKva = byPhaseCLayout.findViewById(R.id.connectedCKva);
                    connectedKva.setText(String.valueOf(ResponseDataUtils.getSafeDouble(kVaObject, "3")));

                    EditText custCount = byPhaseCLayout.findViewById(R.id.customerCCount);
                    custCount.setText(String.valueOf(ResponseDataUtils.getSafeDouble(custObject, "3")));

                }

            } else if (phaseValue.equalsIgnoreCase("4")) {
                for (int i = 0; i < list.size(); i++) {
                    @SuppressLint("InflateParams")
                    View byPhaseABLayout = layoutInflater.inflate(R.layout.by_phase_ab_layout, null);
                    binding.dynamicLayout.addView(byPhaseABLayout);
                    viewList.add(byPhaseABLayout);

                    EditText editText = byPhaseABLayout.findViewById(R.id.customerNumber);
                    editText.setText(list.get(i).getCustomerNumber());

                    Spinner spinner = byPhaseABLayout.findViewById(R.id.cust_type_spinnerBar);
                    if (prefManager.getConsumerClasses() != null) {
                        ArrayAdapter<String> locationAdapters = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, prefManager.getConsumerClasses());
                        spinner.setAdapter(locationAdapters);
                        if (list.get(i).getCustomerType() != null && !list.get(i).getCustomerType().isEmpty()) {
                            String item = list.get(i).getCustomerType();
                            int spinnerPosition = locationAdapters.getPosition(item);
                            if (spinnerPosition != -1) {
                                spinner.setSelection(spinnerPosition);
                            }
                        }
                    }

                    Spinner statusSpinner = byPhaseABLayout.findViewById(R.id.statusSpinnerBar);
                    int savedStatus = list.get(i).getStatus();
                    String targetStatus = (savedStatus == 0) ? "Connected" : "DisConnected";
                    for (int j = 0; j < statusSpinner.getCount(); j++) {
                        if (statusSpinner.getItemAtPosition(j).toString().equalsIgnoreCase(targetStatus)) {
                            statusSpinner.setSelection(j);
                            break;
                        }
                    }

                    TextView phaseA = byPhaseABLayout.findViewById(R.id.aPhase);
                    TextView phaseB = byPhaseABLayout.findViewById(R.id.bPhase);
                    phaseA.setText("A");
                    phaseB.setText("B");

                    JsonObject kwObject = list.get(i).getActualKWObject();
                    JsonObject pfObject = list.get(i).getActualPfObject();
                    JsonObject kVaObject = list.get(i).getConnKVAObject();
                    JsonObject custObject = list.get(i).getCustNoObject();

                    String[] formattedValsA = getFormattedDisplayValues(kwObject, pfObject, "1");
                    String[] formattedValsB = getFormattedDisplayValues(kwObject, pfObject, "2");

                    EditText actualKwA = byPhaseABLayout.findViewById(R.id.actualAKva);
                    EditText actualKwB = byPhaseABLayout.findViewById(R.id.actualBKva);
                    actualKwA.setText(formattedValsA[0]);
                    actualKwB.setText(formattedValsB[0]);

                    //Actual PF
                    EditText actualPfA = byPhaseABLayout.findViewById(R.id.actualAPf);
                    EditText actualPfB = byPhaseABLayout.findViewById(R.id.actualBPf);
                    actualPfA.setText(formattedValsA[1]);
                    actualPfB.setText(formattedValsB[1]);

                    EditText connectedKvaA = byPhaseABLayout.findViewById(R.id.connectedAKva);
                    EditText connectedKvaB = byPhaseABLayout.findViewById(R.id.connectedBKva);
                    connectedKvaA.setText(String.valueOf(ResponseDataUtils.getSafeDouble(kVaObject, "1")));
                    connectedKvaB.setText(String.valueOf(ResponseDataUtils.getSafeDouble(kVaObject, "2")));

                    EditText custCountA = byPhaseABLayout.findViewById(R.id.customerACount);
                    EditText custCountB = byPhaseABLayout.findViewById(R.id.customerBCount);
                    custCountA.setText(String.valueOf(ResponseDataUtils.getSafeDouble(custObject, "1")));
                    custCountB.setText(String.valueOf(ResponseDataUtils.getSafeDouble(custObject, "2")));

                }

            } else if (phaseValue.equalsIgnoreCase("5")) {
                for (int i = 0; i < list.size(); i++) {
                    @SuppressLint("InflateParams")
                    View byPhaseACLayout = layoutInflater.inflate(R.layout.by_phase_ac_layout, null);
                    binding.dynamicLayout.addView(byPhaseACLayout);
                    viewList.add(byPhaseACLayout);

                    EditText editText = byPhaseACLayout.findViewById(R.id.customerNumber);
                    editText.setText(list.get(i).getCustomerNumber());

                    Spinner spinner = byPhaseACLayout.findViewById(R.id.cust_type_spinnerBar);
                    if (prefManager.getConsumerClasses() != null) {
                        ArrayAdapter<String> locationAdapters = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, prefManager.getConsumerClasses());
                        spinner.setAdapter(locationAdapters);
                        if (list.get(i).getCustomerType() != null && !list.get(i).getCustomerType().isEmpty()) {
                            String item = list.get(i).getCustomerType();
                            int spinnerPosition = locationAdapters.getPosition(item);
                            if (spinnerPosition != -1) {
                                spinner.setSelection(spinnerPosition);
                            }
                        }
                    }

                    Spinner statusSpinner = byPhaseACLayout.findViewById(R.id.statusSpinnerBar);
                    int savedStatus = list.get(i).getStatus();
                    String targetStatus = (savedStatus == 0) ? "Connected" : "DisConnected";
                    for (int j = 0; j < statusSpinner.getCount(); j++) {
                        if (statusSpinner.getItemAtPosition(j).toString().equalsIgnoreCase(targetStatus)) {
                            statusSpinner.setSelection(j);
                            break;
                        }
                    }

                    TextView phaseA = byPhaseACLayout.findViewById(R.id.aPhase);
                    TextView phaseC = byPhaseACLayout.findViewById(R.id.bPhase);
                    phaseA.setText("A");
                    phaseC.setText("C");

                    JsonObject kwObject = list.get(i).getActualKWObject();
                    JsonObject pfObject = list.get(i).getActualPfObject();
                    JsonObject kVaObject = list.get(i).getConnKVAObject();
                    JsonObject custObject = list.get(i).getCustNoObject();

                    String[] formattedValsA = getFormattedDisplayValues(kwObject, pfObject, "1");
                    String[] formattedValsC = getFormattedDisplayValues(kwObject, pfObject, "3");

                    EditText actualKwA = byPhaseACLayout.findViewById(R.id.actualAKva);
                    EditText actualKwC = byPhaseACLayout.findViewById(R.id.actualCKva);
                    actualKwA.setText(formattedValsA[0]);
                    actualKwC.setText(formattedValsC[0]);

                    //Actual PF
                    EditText actualPfA = byPhaseACLayout.findViewById(R.id.actualAPf);
                    EditText actualPfC = byPhaseACLayout.findViewById(R.id.actualCPf);
                    actualPfA.setText(formattedValsA[1]);
                    actualPfC.setText(formattedValsC[1]);

                    EditText connectedKvaA = byPhaseACLayout.findViewById(R.id.connectedAKva);
                    EditText connectedKvaC = byPhaseACLayout.findViewById(R.id.connectedCKva);
                    connectedKvaA.setText(String.valueOf(ResponseDataUtils.getSafeDouble(kVaObject, "1")));
                    connectedKvaC.setText(String.valueOf(ResponseDataUtils.getSafeDouble(kVaObject, "3")));

                    EditText custCountA = byPhaseACLayout.findViewById(R.id.customerACount);
                    EditText custCountC = byPhaseACLayout.findViewById(R.id.customerCCount);
                    custCountA.setText(String.valueOf(ResponseDataUtils.getSafeDouble(custObject, "1")));
                    custCountC.setText(String.valueOf(ResponseDataUtils.getSafeDouble(custObject, "3")));
                }
            } else if (phaseValue.equalsIgnoreCase("6")) {
                for (int i = 0; i < list.size(); i++) {
                    @SuppressLint("InflateParams")
                    View byPhaseBCLayout = layoutInflater.inflate(R.layout.by_phase_bc_layout, null);
                    binding.dynamicLayout.addView(byPhaseBCLayout);
                    viewList.add(byPhaseBCLayout);

                    EditText editText = byPhaseBCLayout.findViewById(R.id.customerNumber);
                    editText.setText(list.get(i).getCustomerNumber());

                    Spinner spinner = byPhaseBCLayout.findViewById(R.id.cust_type_spinnerBar);
                    if (prefManager.getConsumerClasses() != null) {
                        ArrayAdapter<String> locationAdapters = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, prefManager.getConsumerClasses());
                        spinner.setAdapter(locationAdapters);
                        if (list.get(i).getCustomerType() != null && !list.get(i).getCustomerType().isEmpty()) {
                            String item = list.get(i).getCustomerType();
                            int spinnerPosition = locationAdapters.getPosition(item);
                            if (spinnerPosition != -1) {
                                spinner.setSelection(spinnerPosition);
                            }
                        }
                    }

                    Spinner statusSpinner = byPhaseBCLayout.findViewById(R.id.statusSpinnerBar);
                    int savedStatus = list.get(i).getStatus();
                    String targetStatus = (savedStatus == 0) ? "Connected" : "DisConnected";
                    for (int j = 0; j < statusSpinner.getCount(); j++) {
                        if (statusSpinner.getItemAtPosition(j).toString().equalsIgnoreCase(targetStatus)) {
                            statusSpinner.setSelection(j);
                            break;
                        }
                    }

                    TextView phaseB = byPhaseBCLayout.findViewById(R.id.bPhase);
                    TextView phaseC = byPhaseBCLayout.findViewById(R.id.cPhase);
                    phaseB.setText("B");
                    phaseC.setText("C");

                    JsonObject kwObject = list.get(i).getActualKWObject();
                    JsonObject pfObject = list.get(i).getActualPfObject();
                    JsonObject kVaObject = list.get(i).getConnKVAObject();
                    JsonObject custObject = list.get(i).getCustNoObject();

                    String[] formattedValsB = getFormattedDisplayValues(kwObject, pfObject, "2");
                    String[] formattedValsC = getFormattedDisplayValues(kwObject, pfObject, "3");

                    EditText actualKwB = byPhaseBCLayout.findViewById(R.id.actualBKva);
                    EditText actualKwC = byPhaseBCLayout.findViewById(R.id.actualCKva);
                    actualKwB.setText(formattedValsB[0]);
                    actualKwC.setText(formattedValsC[0]);

                    //Actual PF
                    EditText actualPfB = byPhaseBCLayout.findViewById(R.id.actualBPf);
                    EditText actualPfC = byPhaseBCLayout.findViewById(R.id.actualCPf);
                    actualPfB.setText(formattedValsB[1]);
                    actualPfC.setText(formattedValsC[1]);

                    EditText connectedKvaB = byPhaseBCLayout.findViewById(R.id.connectedBKva);
                    EditText connectedKvaC = byPhaseBCLayout.findViewById(R.id.connectedCKva);
                    connectedKvaB.setText(String.valueOf(ResponseDataUtils.getSafeDouble(kVaObject, "2")));
                    connectedKvaC.setText(String.valueOf(ResponseDataUtils.getSafeDouble(kVaObject, "3")));

                    EditText custCountB = byPhaseBCLayout.findViewById(R.id.customerBCount);
                    EditText custCountC = byPhaseBCLayout.findViewById(R.id.customerCCount);
                    custCountB.setText(String.valueOf(ResponseDataUtils.getSafeDouble(custObject, "2")));
                    custCountC.setText(String.valueOf(ResponseDataUtils.getSafeDouble(custObject, "3")));
                }


            } else {
                for (int i = 0; i < list.size(); i++) {
                    @SuppressLint("InflateParams")
                    View byPhaseABCLayout = layoutInflater.inflate(R.layout.by_phase_abc_layout, null);
                    binding.dynamicLayout.addView(byPhaseABCLayout);
                    viewList.add(byPhaseABCLayout);

                    EditText editText = byPhaseABCLayout.findViewById(R.id.customerNumber);
                    editText.setText(list.get(i).getCustomerNumber());

                    Spinner spinner = byPhaseABCLayout.findViewById(R.id.cust_type_spinnerBar);
                    if (prefManager.getConsumerClasses() != null) {
                        ArrayAdapter<String> locationAdapters = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, prefManager.getConsumerClasses());
                        spinner.setAdapter(locationAdapters);
                        if (list.get(i).getCustomerType() != null && !list.get(i).getCustomerType().isEmpty()) {
                            String item = list.get(i).getCustomerType();
                            int spinnerPosition = locationAdapters.getPosition(item);
                            if (spinnerPosition != -1) {
                                spinner.setSelection(spinnerPosition);
                            }
                        }
                    }

                    Spinner statusSpinner = byPhaseABCLayout.findViewById(R.id.statusSpinnerBar);
                    int savedStatus = list.get(i).getStatus();
                    String targetStatus = (savedStatus == 0) ? "Connected" : "DisConnected";
                    for (int j = 0; j < statusSpinner.getCount(); j++) {
                        if (statusSpinner.getItemAtPosition(j).toString().equalsIgnoreCase(targetStatus)) {
                            statusSpinner.setSelection(j);
                            break;
                        }
                    }

                    TextView phaseA = byPhaseABCLayout.findViewById(R.id.aPhase);
                    TextView phaseB = byPhaseABCLayout.findViewById(R.id.bPhase);
                    TextView phaseC = byPhaseABCLayout.findViewById(R.id.cPhase);
                    phaseA.setText("A");
                    phaseB.setText("B");
                    phaseC.setText("C");

                    JsonObject kwObject = list.get(i).getActualKWObject();
                    JsonObject pfObject = list.get(i).getActualPfObject();
                    JsonObject kVaObject = list.get(i).getConnKVAObject();
                    JsonObject custObject = list.get(i).getCustNoObject();

                    String[] formattedValsA = getFormattedDisplayValues(kwObject, pfObject, "1");
                    String[] formattedValsB = getFormattedDisplayValues(kwObject, pfObject, "2");
                    String[] formattedValsC = getFormattedDisplayValues(kwObject, pfObject, "3");

                    EditText actualKwA = byPhaseABCLayout.findViewById(R.id.actualAKva);
                    EditText actualKwB = byPhaseABCLayout.findViewById(R.id.actualBKva);
                    EditText actualKwC = byPhaseABCLayout.findViewById(R.id.actualCKva);
                    actualKwA.setText(formattedValsA[0]);
                    actualKwB.setText(formattedValsB[0]);
                    actualKwC.setText(formattedValsC[0]);

                    //Actual PF
                    EditText actualPfA = byPhaseABCLayout.findViewById(R.id.actualAPf);
                    EditText actualPfB = byPhaseABCLayout.findViewById(R.id.actualBPf);
                    EditText actualPfC = byPhaseABCLayout.findViewById(R.id.actualCPf);
                    actualPfA.setText(formattedValsA[1]);
                    actualPfB.setText(formattedValsB[1]);
                    actualPfC.setText(formattedValsC[1]);

                    EditText connectedKvaA = byPhaseABCLayout.findViewById(R.id.connectedAKva);
                    EditText connectedKvaB = byPhaseABCLayout.findViewById(R.id.connectedBKva);
                    EditText connectedKvaC = byPhaseABCLayout.findViewById(R.id.connectedCKva);
                    connectedKvaA.setText(String.valueOf(ResponseDataUtils.getSafeDouble(kVaObject, "1")));
                    connectedKvaB.setText(String.valueOf(ResponseDataUtils.getSafeDouble(kVaObject, "2")));
                    connectedKvaC.setText(String.valueOf(ResponseDataUtils.getSafeDouble(kVaObject, "3")));

                    EditText custCountA = byPhaseABCLayout.findViewById(R.id.customerACount);
                    EditText custCountB = byPhaseABCLayout.findViewById(R.id.customerBCount);
                    EditText custCountC = byPhaseABCLayout.findViewById(R.id.customerCCount);
                    custCountA.setText(String.valueOf(ResponseDataUtils.getSafeDouble(custObject, "1")));
                    custCountB.setText(String.valueOf(ResponseDataUtils.getSafeDouble(custObject, "2")));
                    custCountC.setText(String.valueOf(ResponseDataUtils.getSafeDouble(custObject, "3")));

                }

            }

        }

    }

    private double[] getRawKwAndPf(String inputKwStr, String inputPfStr) {
        double inputKw = 0.0;
        double inputPf = 0.0;
        try {
            if (inputKwStr != null && !inputKwStr.isEmpty()) {
                inputKw = Double.parseDouble(inputKwStr.trim());
            }
        } catch (Exception ignored) {}
        try {
            if (inputPfStr != null && !inputPfStr.isEmpty()) {
                inputPf = Double.parseDouble(inputPfStr.trim());
            }
        } catch (Exception ignored) {}

        double rawKw = inputKw;
        double rawPf = inputPf;

        if (loadType != null) {
            if (loadType.equalsIgnoreCase("1")) {
                rawKw = (inputKw * inputPf) / 100.0;
                rawPf = inputPf;
            } else if (loadType.equalsIgnoreCase("0")) {
                double kva = Math.sqrt((inputKw * inputKw) + (inputPf * inputPf));
                rawKw = inputKw;
                rawPf = kva > 0 ? (inputKw * 100.0) / kva : 0.0;
            }
        }

        return new double[]{rawKw, rawPf};
    }

    private void checkDetails() {
        if (phaseType.equals("ThreePhase")) {
            try {
                List<CustomerData> customerList = new ArrayList<>();
                int viewSize = viewList.size();

                for (int i = 0; i < viewSize; i++) {
                    // FIX 1: Variables declared INSIDE loop to prevent data leaking
                    String customerNumber = "";
                    String customerType = "";
                    int status = 0;

                    JsonObject jsonObject = new JsonObject();

                    EditText custNumber = viewList.get(i).findViewById(R.id.customerNumber);
                    if (!custNumber.getText().toString().isEmpty()) {
                        jsonObject.addProperty("CustomerNumber", custNumber.getText().toString().trim());
                        customerNumber = custNumber.getText().toString().trim();
                    }

                    Spinner custSpinner = viewList.get(i).findViewById(R.id.cust_type_spinnerBar);
                    if (!custSpinner.getSelectedItem().toString().isEmpty()) {
                        jsonObject.addProperty("CustomerType", custSpinner.getSelectedItem().toString().trim());
                        customerType = custSpinner.getSelectedItem().toString().trim();
                    }

                    Spinner statusSpinner = viewList.get(i).findViewById(R.id.statusSpinnerBar);
                    if (!statusSpinner.getSelectedItem().toString().isEmpty()) {
                        if (statusSpinner.getSelectedItem().equals("Connected")) {
                            jsonObject.addProperty("Status", "0");
                            status = 0;
                        } else {
                            jsonObject.addProperty("Status", "1");
                            status = 1;
                        }
                    }

                    TextView phase = viewList.get(i).findViewById(R.id.Phase);
                    JsonObject phaseObject = new JsonObject();
                    if (!phase.getText().toString().isEmpty()) {
                        phaseObject.addProperty("1", "0");
                        phaseObject.addProperty("2", "0");
                        phaseObject.addProperty("3", "0");
                        phaseObject.addProperty("7", "7");
                        jsonObject.add("Phase", phaseObject);
                    }

                    EditText actualKw = viewList.get(i).findViewById(R.id.actualKva);
                    EditText actualPf = viewList.get(i).findViewById(R.id.actualpf);
                    String displayKwStr = actualKw != null ? actualKw.getText().toString().trim() : "0.0";
                    String displayPfStr = actualPf != null ? actualPf.getText().toString().trim() : "0.0";

                    double[] rawVals = getRawKwAndPf(displayKwStr, displayPfStr);

                    JsonObject actualKwObject = new JsonObject();
                    actualKwObject.addProperty("1", "0");
                    actualKwObject.addProperty("2", "0");
                    actualKwObject.addProperty("3", "0");
                    actualKwObject.addProperty("7", String.valueOf(rawVals[0]));

                    JsonObject actualPfObject = new JsonObject();
                    actualPfObject.addProperty("1", "0");
                    actualPfObject.addProperty("2", "0");
                    actualPfObject.addProperty("3", "0");
                    actualPfObject.addProperty("7", String.valueOf(rawVals[1]));

                    JsonObject serverKwObject = new JsonObject();
                    serverKwObject.addProperty("1", "0");
                    serverKwObject.addProperty("2", "0");
                    serverKwObject.addProperty("3", "0");
                    serverKwObject.addProperty("7", displayKwStr);
                    jsonObject.add("ActualKW", serverKwObject);

                    JsonObject serverPfObject = new JsonObject();
                    serverPfObject.addProperty("1", "0");
                    serverPfObject.addProperty("2", "0");
                    serverPfObject.addProperty("3", "0");
                    serverPfObject.addProperty("7", displayPfStr);
                    jsonObject.add("ActualPF", serverPfObject);

                    EditText connectedKva = viewList.get(i).findViewById(R.id.connectedKva);
                    JsonObject connectedKvaObject = new JsonObject();
                    if (!connectedKva.getText().toString().isEmpty()) {
                        connectedKvaObject.addProperty("1", "0");
                        connectedKvaObject.addProperty("2", "0");
                        connectedKvaObject.addProperty("3", "0");
                        connectedKvaObject.addProperty("7", connectedKva.getText().toString().trim());
                        jsonObject.add("ConnectedKVA", connectedKvaObject);
                    } else {
                        connectedKvaObject.addProperty("1", "0");
                        connectedKvaObject.addProperty("2", "0");
                        connectedKvaObject.addProperty("3", "0");
                        connectedKvaObject.addProperty("7", "0.0");
                        jsonObject.add("ConnectedKVA", connectedKvaObject);
                    }

                    EditText custCount = viewList.get(i).findViewById(R.id.custCount);
                    JsonObject customerCountObject = new JsonObject();
                    if (!custCount.getText().toString().isEmpty()) {
                        customerCountObject.addProperty("1", "0");
                        customerCountObject.addProperty("2", "0");
                        customerCountObject.addProperty("3", "0");
                        customerCountObject.addProperty("7", custCount.getText().toString().trim());
                        jsonObject.add("CustomerCount", customerCountObject);
                    } else {
                        customerCountObject.addProperty("1", "0");
                        customerCountObject.addProperty("2", "0");
                        customerCountObject.addProperty("3", "0"); // Fixed typo "13"
                        customerCountObject.addProperty("7", "0.0");
                        jsonObject.add("CustomerCount", customerCountObject);
                    }

                    ListDataManager.sendData(jsonObject);
                    CustomerData customerData = new CustomerData(phaseType, Integer.parseInt(phaseValue), customerNumber, customerType, status, phaseObject, actualKwObject, actualPfObject, connectedKvaObject, customerCountObject);
                    customerList.add(customerData);
                }

                if (!customerList.isEmpty()) {
                    Executors.newSingleThreadExecutor().execute(() -> {
                        try {
                            appDatabase.customerDataDao().insertAll(customerList);
                            Log.d("Database", "Successfully inserted " + customerList.size() + " customers");
                            dismiss();
                        } catch (Exception e) {
                            dismiss();
                            Log.e("DatabaseError", "Bulk insert failed", e);
                        }
                    });
                } else {
                    dismiss();
                }

            } catch (Exception e) {
                e.getLocalizedMessage();
            }
        } else {
            if (phaseValue.equals("1")) {
                try {
                    List<CustomerData> customerList = new ArrayList<>();
                    int viewSize = viewList.size();
                    for (int i = 0; i < viewSize; i++) {
                        String customerNumber = "";
                        String customerType = "";
                        int status = 0;

                        JsonObject jsonObject = new JsonObject();
                        EditText custNumber = viewList.get(i).findViewById(R.id.customerNumber);
                        if (!custNumber.getText().toString().isEmpty()) {
                            jsonObject.addProperty("CustomerNumber", custNumber.getText().toString().trim());
                            customerNumber = custNumber.getText().toString().trim();
                        }

                        Spinner custSpinner = viewList.get(i).findViewById(R.id.cust_type_spinnerBar);
                        if (!custSpinner.getSelectedItem().toString().isEmpty()) {
                            jsonObject.addProperty("CustomerType", custSpinner.getSelectedItem().toString().trim());
                            customerType = custSpinner.getSelectedItem().toString().trim();
                        }

                        Spinner statusSpinner = viewList.get(i).findViewById(R.id.statusSpinnerBar);
                        if (!statusSpinner.getSelectedItem().toString().isEmpty()) {
                            if (statusSpinner.getSelectedItem().equals("Connected")) {
                                jsonObject.addProperty("Status", "0");
                                status = 0;
                            } else {
                                jsonObject.addProperty("Status", "1");
                                status = 1;
                            }
                        }

                        TextView phase = viewList.get(i).findViewById(R.id.Phase);
                        JsonObject phaseObject = new JsonObject();
                        if (!phase.getText().toString().isEmpty()) {
                            phaseObject.addProperty("1", "1");
                            phaseObject.addProperty("2", "0");
                            phaseObject.addProperty("3", "0");
                            phaseObject.addProperty("7", "0");
                            jsonObject.add("Phase", phaseObject);
                        }

                        EditText actualKw = viewList.get(i).findViewById(R.id.actualKva);
                        EditText actualPf = viewList.get(i).findViewById(R.id.aActualPf);
                        String displayKwStr = actualKw != null ? actualKw.getText().toString().trim() : "0.0";
                        String displayPfStr = actualPf != null ? actualPf.getText().toString().trim() : "0.0";

                        double[] rawVals = getRawKwAndPf(displayKwStr, displayPfStr);

                        JsonObject actualKwObject = new JsonObject();
                        actualKwObject.addProperty("1", String.valueOf(rawVals[0]));
                        actualKwObject.addProperty("2", "0");
                        actualKwObject.addProperty("3", "0");
                        actualKwObject.addProperty("7", "0");

                        JsonObject actualPfObject = new JsonObject();
                        actualPfObject.addProperty("1", String.valueOf(rawVals[1]));
                        actualPfObject.addProperty("2", "0");
                        actualPfObject.addProperty("3", "0");
                        actualPfObject.addProperty("7", "0");

                        JsonObject serverKwObject = new JsonObject();
                        serverKwObject.addProperty("1", displayKwStr);
                        serverKwObject.addProperty("2", "0");
                        serverKwObject.addProperty("3", "0");
                        serverKwObject.addProperty("7", "0");
                        jsonObject.add("ActualKW", serverKwObject);

                        JsonObject serverPfObject = new JsonObject();
                        serverPfObject.addProperty("1", displayPfStr);
                        serverPfObject.addProperty("2", "0");
                        serverPfObject.addProperty("3", "0");
                        serverPfObject.addProperty("7", "0");
                        jsonObject.add("ActualPF", serverPfObject);

                        EditText connectedKva = viewList.get(i).findViewById(R.id.connectedKva);
                        JsonObject connectedKvaObject = new JsonObject();
                        if (!connectedKva.getText().toString().isEmpty()) {
                            connectedKvaObject.addProperty("1", connectedKva.getText().toString().trim());
                            connectedKvaObject.addProperty("2", "0");
                            connectedKvaObject.addProperty("3", "0");
                            connectedKvaObject.addProperty("7", "0");
                            jsonObject.add("ConnectedKVA", connectedKvaObject);
                        } else {
                            connectedKvaObject.addProperty("1", "0.0");
                            connectedKvaObject.addProperty("2", "0");
                            connectedKvaObject.addProperty("3", "0");
                            connectedKvaObject.addProperty("7", "0");
                            jsonObject.add("ConnectedKVA", connectedKvaObject);
                        }

                        EditText custCount = viewList.get(i).findViewById(R.id.customerCount);
                        JsonObject custCountObject = new JsonObject();
                        if (!custCount.getText().toString().isEmpty()) {
                            custCountObject.addProperty("1", custCount.getText().toString().trim());
                            custCountObject.addProperty("2", "0");
                            custCountObject.addProperty("3", "0");
                            custCountObject.addProperty("7", "0");
                            jsonObject.add("CustomerCount", custCountObject);
                        } else {
                            custCountObject.addProperty("1", "0.0");
                            custCountObject.addProperty("2", "0");
                            custCountObject.addProperty("3", "0"); // Fixed typo "13"
                            custCountObject.addProperty("7", "0");
                            jsonObject.add("CustomerCount", custCountObject);
                        }
                        ListDataManager.sendData(jsonObject);
                        CustomerData customerData = new CustomerData(phaseType, Integer.parseInt(phaseValue), customerNumber, customerType, status, phaseObject, actualKwObject, actualPfObject, connectedKvaObject, custCountObject);
                        customerList.add(customerData);
                    }

                    if (!customerList.isEmpty()) {
                        Executors.newSingleThreadExecutor().execute(() -> {
                            try {
                                appDatabase.customerDataDao().insertAll(customerList);
                                Log.d("Database", "Successfully inserted " + customerList.size() + " customers");
                                dismiss();
                            } catch (Exception e) {
                                dismiss();
                                Log.e("DatabaseError", "Bulk insert failed", e);
                            }
                        });
                    } else {
                        dismiss();
                    }
                } catch (Exception e) {
                    e.getLocalizedMessage();
                    dismiss();
                }
            } else if (phaseValue.equals("2")) {
                try {
                    List<CustomerData> customerList = new ArrayList<>();
                    int viewSize = viewList.size();
                    for (int i = 0; i < viewSize; i++) {
                        String customerNumber = "";
                        String customerType = "";
                        int status = 0;

                        JsonObject jsonObject = new JsonObject();
                        EditText custNumber = viewList.get(i).findViewById(R.id.customerNumber);
                        if (!custNumber.getText().toString().isEmpty()) {
                            jsonObject.addProperty("CustomerNumber", custNumber.getText().toString().trim());
                            customerNumber = custNumber.getText().toString().trim();
                        }

                        Spinner custSpinner = viewList.get(i).findViewById(R.id.cust_type_spinnerBar);
                        if (!custSpinner.getSelectedItem().toString().isEmpty()) {
                            jsonObject.addProperty("CustomerType", custSpinner.getSelectedItem().toString().trim());
                            customerType = custSpinner.getSelectedItem().toString().trim();
                        }

                        Spinner statusSpinner = viewList.get(i).findViewById(R.id.statusSpinnerBar);
                        if (!statusSpinner.getSelectedItem().toString().isEmpty()) {
                            if (statusSpinner.getSelectedItem().equals("Connected")) {
                                jsonObject.addProperty("Status", "0");
                                status = 0;
                            } else {
                                jsonObject.addProperty("Status", "1");
                                status = 1;
                            }
                        }

                        TextView phase = viewList.get(i).findViewById(R.id.bPhase);
                        JsonObject phaseObject = new JsonObject();
                        if (!phase.getText().toString().isEmpty()) {
                            phaseObject.addProperty("1", "0");
                            phaseObject.addProperty("2", "1");
                            phaseObject.addProperty("3", "0");
                            phaseObject.addProperty("7", "0");
                            jsonObject.add("Phase", phaseObject);
                        }

                        EditText actualKw = viewList.get(i).findViewById(R.id.actualBKva);
                        EditText actualPf = viewList.get(i).findViewById(R.id.actualBPF);
                        String displayKwStr = actualKw != null ? actualKw.getText().toString().trim() : "0.0";
                        String displayPfStr = actualPf != null ? actualPf.getText().toString().trim() : "0.0";

                        double[] rawVals = getRawKwAndPf(displayKwStr, displayPfStr);

                        JsonObject actualKwObject = new JsonObject();
                        actualKwObject.addProperty("1", "0");
                        actualKwObject.addProperty("2", String.valueOf(rawVals[0]));
                        actualKwObject.addProperty("3", "0");
                        actualKwObject.addProperty("7", "0");

                        JsonObject actualPfObject = new JsonObject();
                        actualPfObject.addProperty("1", "0");
                        actualPfObject.addProperty("2", String.valueOf(rawVals[1]));
                        actualPfObject.addProperty("3", "0");
                        actualPfObject.addProperty("7", "0");

                        JsonObject serverKwObject = new JsonObject();
                        serverKwObject.addProperty("1", "0");
                        serverKwObject.addProperty("2", displayKwStr);
                        serverKwObject.addProperty("3", "0");
                        serverKwObject.addProperty("7", "0");
                        jsonObject.add("ActualKW", serverKwObject);

                        JsonObject serverPfObject = new JsonObject();
                        serverPfObject.addProperty("1", "0");
                        serverPfObject.addProperty("2", displayPfStr);
                        serverPfObject.addProperty("3", "0");
                        serverPfObject.addProperty("7", "0");
                        jsonObject.add("ActualPF", serverPfObject);

                        EditText connectedKva = viewList.get(i).findViewById(R.id.connectedBKva);
                        JsonObject connectedKvaObject = new JsonObject();
                        if (!connectedKva.getText().toString().isEmpty()) {
                            connectedKvaObject.addProperty("1", "0");
                            connectedKvaObject.addProperty("2", connectedKva.getText().toString().trim());
                            connectedKvaObject.addProperty("3", "0");
                            connectedKvaObject.addProperty("7", "0");
                            jsonObject.add("ConnectedKVA", connectedKvaObject);
                        } else {
                            connectedKvaObject.addProperty("1", "0");
                            connectedKvaObject.addProperty("2", "0.0");
                            connectedKvaObject.addProperty("3", "0");
                            connectedKvaObject.addProperty("7", "0");
                            jsonObject.add("ConnectedKVA", connectedKvaObject);
                        }

                        EditText custCount = viewList.get(i).findViewById(R.id.customerBCount);
                        JsonObject custCountObject = new JsonObject();
                        if (!custCount.getText().toString().isEmpty()) {
                            custCountObject.addProperty("1", "0");
                            custCountObject.addProperty("2", custCount.getText().toString().trim());
                            custCountObject.addProperty("3", "0");
                            custCountObject.addProperty("7", "0");
                            jsonObject.add("CustomerCount", custCountObject);
                        } else {
                            custCountObject.addProperty("1", "0");
                            custCountObject.addProperty("2", "0.0");
                            custCountObject.addProperty("3", "0"); // Fixed typo "13"
                            custCountObject.addProperty("7", "0");
                            jsonObject.add("CustomerCount", custCountObject);
                        }
                        ListDataManager.sendData(jsonObject);
                        CustomerData customerData = new CustomerData(phaseType, Integer.parseInt(phaseValue), customerNumber, customerType, status, phaseObject, actualKwObject, actualPfObject, connectedKvaObject, custCountObject);
                        customerList.add(customerData);
                    }

                    // ... same executor logic ...
                    if (!customerList.isEmpty()) {
                        Executors.newSingleThreadExecutor().execute(() -> {
                            try {
                                appDatabase.customerDataDao().insertAll(customerList);
                                dismiss();
                            } catch (Exception e) {
                                dismiss();
                            }
                        });
                    } else {
                        dismiss();
                    }

                } catch (Exception e) {
                    e.getLocalizedMessage();
                    dismiss();
                }
            } else if (phaseValue.equals("3")) {
                try {
                    List<CustomerData> customerList = new ArrayList<>();
                    int viewSize = viewList.size();
                    for (int i = 0; i < viewSize; i++) {
                        String customerNumber = "";
                        String customerType = "";
                        int status = 0;

                        JsonObject jsonObject = new JsonObject();
                        EditText custNumber = viewList.get(i).findViewById(R.id.customerNumber);
                        if (!custNumber.getText().toString().isEmpty()) {
                            jsonObject.addProperty("CustomerNumber", custNumber.getText().toString().trim());
                            customerNumber = custNumber.getText().toString().trim();
                        }

                        // ... (Spinner logic same as above) ...
                        Spinner custSpinner = viewList.get(i).findViewById(R.id.cust_type_spinnerBar);
                        if (!custSpinner.getSelectedItem().toString().isEmpty()) {
                            jsonObject.addProperty("CustomerType", custSpinner.getSelectedItem().toString().trim());
                            customerType = custSpinner.getSelectedItem().toString().trim();
                        }

                        Spinner statusSpinner = viewList.get(i).findViewById(R.id.statusSpinnerBar);
                        if (!statusSpinner.getSelectedItem().toString().isEmpty()) {
                            if (statusSpinner.getSelectedItem().equals("Connected")) {
                                jsonObject.addProperty("Status", "0");
                                status = 0;
                            } else {
                                jsonObject.addProperty("Status", "1");
                                status = 1;
                            }
                        }

                        TextView phase = viewList.get(i).findViewById(R.id.cPhase);
                        JsonObject phaseObject = new JsonObject();
                        if (!phase.getText().toString().isEmpty()) {
                            phaseObject.addProperty("1", "0");
                            phaseObject.addProperty("2", "0");
                            phaseObject.addProperty("3", "1");
                            phaseObject.addProperty("7", "0");
                            jsonObject.add("Phase", phaseObject);
                        }

                        EditText actualKw = viewList.get(i).findViewById(R.id.actualCKva);
                        EditText actualPf = viewList.get(i).findViewById(R.id.actualCPf);
                        String displayKwStr = actualKw != null ? actualKw.getText().toString().trim() : "0.0";
                        String displayPfStr = actualPf != null ? actualPf.getText().toString().trim() : "0.0";

                        double[] rawVals = getRawKwAndPf(displayKwStr, displayPfStr);

                        JsonObject actualKwObject = new JsonObject();
                        actualKwObject.addProperty("1", "0");
                        actualKwObject.addProperty("2", "0");
                        actualKwObject.addProperty("3", String.valueOf(rawVals[0]));
                        actualKwObject.addProperty("7", "0");

                        JsonObject actualPfObject = new JsonObject();
                        actualPfObject.addProperty("1", "0");
                        actualPfObject.addProperty("2", "0");
                        actualPfObject.addProperty("3", String.valueOf(rawVals[1]));
                        actualPfObject.addProperty("7", "0");

                        JsonObject serverKwObject = new JsonObject();
                        serverKwObject.addProperty("1", "0");
                        serverKwObject.addProperty("2", "0");
                        serverKwObject.addProperty("3", displayKwStr);
                        serverKwObject.addProperty("7", "0");
                        jsonObject.add("ActualKW", serverKwObject);

                        JsonObject serverPfObject = new JsonObject();
                        serverPfObject.addProperty("1", "0");
                        serverPfObject.addProperty("2", "0");
                        serverPfObject.addProperty("3", displayPfStr);
                        serverPfObject.addProperty("7", "0");
                        jsonObject.add("ActualPF", serverPfObject);

                        EditText connectedKva = viewList.get(i).findViewById(R.id.connectedCKva);
                        JsonObject connectedKvaObject = new JsonObject();
                        if (!connectedKva.getText().toString().isEmpty()) {
                            connectedKvaObject.addProperty("1", "0");
                            connectedKvaObject.addProperty("2", "0");
                            connectedKvaObject.addProperty("3", connectedKva.getText().toString().trim());
                            connectedKvaObject.addProperty("7", "0");
                            jsonObject.add("ConnectedKVA", connectedKvaObject);
                        } else {
                            connectedKvaObject.addProperty("1", "0");
                            connectedKvaObject.addProperty("2", "0");
                            connectedKvaObject.addProperty("3", "0.0");
                            connectedKvaObject.addProperty("7", "0");
                            jsonObject.add("ConnectedKVA", connectedKvaObject);
                        }

                        EditText custCount = viewList.get(i).findViewById(R.id.customerCCount);
                        JsonObject customerCountObject = new JsonObject();
                        if (!custCount.getText().toString().isEmpty()) {
                            customerCountObject.addProperty("1", "0");
                            customerCountObject.addProperty("2", "0");
                            customerCountObject.addProperty("3", custCount.getText().toString().trim());
                            customerCountObject.addProperty("7", "0");
                            jsonObject.add("CustomerCount", customerCountObject);
                        } else {
                            customerCountObject.addProperty("1", "0");
                            customerCountObject.addProperty("2", "0");
                            customerCountObject.addProperty("3", "0"); // Fixed typo "13"
                            customerCountObject.addProperty("7", "0.0");
                            jsonObject.add("CustomerCount", customerCountObject);
                        }
                        ListDataManager.sendData(jsonObject);
                        CustomerData customerData = new CustomerData(phaseType, Integer.parseInt(phaseValue), customerNumber, customerType, status, phaseObject, actualKwObject, actualPfObject, connectedKvaObject, customerCountObject);
                        customerList.add(customerData);
                    }

                    if (!customerList.isEmpty()) {
                        Executors.newSingleThreadExecutor().execute(() -> {
                            try {
                                appDatabase.customerDataDao().insertAll(customerList);
                                dismiss();
                            } catch (Exception e) {
                                dismiss();
                            }
                        });
                    } else {
                        dismiss();
                    }

                } catch (Exception e) {
                    e.getLocalizedMessage();
                    dismiss();
                }
            } else if (phaseValue.equals("4")) {
                try {
                    List<CustomerData> customerList = new ArrayList<>();
                    int viewSize = viewList.size();
                    for (int i = 0; i < viewSize; i++) {
                        String customerNumber = "";
                        String customerType = "";
                        int status = 0;

                        JsonObject jsonObject = new JsonObject();
                        // ... basic fields ...
                        EditText custNumber = viewList.get(i).findViewById(R.id.customerNumber);
                        if (!custNumber.getText().toString().isEmpty()) {
                            jsonObject.addProperty("CustomerNumber", custNumber.getText().toString().trim());
                            customerNumber = custNumber.getText().toString().trim();
                        }

                        Spinner custSpinner = viewList.get(i).findViewById(R.id.cust_type_spinnerBar);
                        if (!custSpinner.getSelectedItem().toString().isEmpty()) {
                            jsonObject.addProperty("CustomerType", custSpinner.getSelectedItem().toString().trim());
                            customerType = custSpinner.getSelectedItem().toString().trim();
                        }

                        Spinner statusSpinner = viewList.get(i).findViewById(R.id.statusSpinnerBar);
                        if (!statusSpinner.getSelectedItem().toString().isEmpty()) {
                            if (statusSpinner.getSelectedItem().equals("Connected")) {
                                jsonObject.addProperty("Status", "0");
                                status = 0;
                            } else {
                                jsonObject.addProperty("Status", "1");
                                status = 1;
                            }
                        }

                        TextView aPhase = viewList.get(i).findViewById(R.id.aPhase);
                        TextView bPhase = viewList.get(i).findViewById(R.id.bPhase);
                        JsonObject phaseObject = new JsonObject();
                        if (!aPhase.getText().toString().isEmpty() && !bPhase.getText().toString().isEmpty()) {
                            phaseObject.addProperty("1", "1");
                            phaseObject.addProperty("2", "1");
                            phaseObject.addProperty("3", "0");
                            phaseObject.addProperty("7", "0");
                            jsonObject.add("Phase", phaseObject);
                        }

                        EditText actualAKva = viewList.get(i).findViewById(R.id.actualAKva);
                        EditText actualBKva = viewList.get(i).findViewById(R.id.actualBKva);
                        EditText actualAPf = viewList.get(i).findViewById(R.id.actualAPf);
                        EditText actualBPf = viewList.get(i).findViewById(R.id.actualBPf);

                        String aKwStr = actualAKva != null ? actualAKva.getText().toString().trim() : "0.0";
                        String bKwStr = actualBKva != null ? actualBKva.getText().toString().trim() : "0.0";
                        String aPfStr = actualAPf != null ? actualAPf.getText().toString().trim() : "0.0";
                        String bPfStr = actualBPf != null ? actualBPf.getText().toString().trim() : "0.0";

                        double[] rawValsA = getRawKwAndPf(aKwStr, aPfStr);
                        double[] rawValsB = getRawKwAndPf(bKwStr, bPfStr);

                        JsonObject actualABKvaObject = new JsonObject();
                        actualABKvaObject.addProperty("1", String.valueOf(rawValsA[0]));
                        actualABKvaObject.addProperty("2", String.valueOf(rawValsB[0]));
                        actualABKvaObject.addProperty("3", "0");
                        actualABKvaObject.addProperty("7", "0");

                        JsonObject actualABPfObject = new JsonObject();
                        actualABPfObject.addProperty("1", String.valueOf(rawValsA[1]));
                        actualABPfObject.addProperty("2", String.valueOf(rawValsB[1]));
                        actualABPfObject.addProperty("3", "0");
                        actualABPfObject.addProperty("7", "0");

                        JsonObject serverKwObject = new JsonObject();
                        serverKwObject.addProperty("1", aKwStr);
                        serverKwObject.addProperty("2", bKwStr);
                        serverKwObject.addProperty("3", "0");
                        serverKwObject.addProperty("7", "0");
                        jsonObject.add("ActualKW", serverKwObject);

                        JsonObject serverPfObject = new JsonObject();
                        serverPfObject.addProperty("1", aPfStr);
                        serverPfObject.addProperty("2", bPfStr);
                        serverPfObject.addProperty("3", "0");
                        serverPfObject.addProperty("7", "0");
                        jsonObject.add("ActualPF", serverPfObject);

                        EditText connectedAKva = viewList.get(i).findViewById(R.id.connectedAKva);
                        EditText connectedBKva = viewList.get(i).findViewById(R.id.connectedBKva);
                        JsonObject connectedABKvaObject = new JsonObject();
                        if (!connectedAKva.getText().toString().isEmpty() && !connectedBKva.getText().toString().isEmpty()) {
                            connectedABKvaObject.addProperty("1", connectedAKva.getText().toString().trim());
                            connectedABKvaObject.addProperty("2", connectedBKva.getText().toString().trim());
                            connectedABKvaObject.addProperty("3", "0");
                            connectedABKvaObject.addProperty("7", "0");
                            jsonObject.add("ConnectedKVA", connectedABKvaObject);
                        } else {
                            connectedABKvaObject.addProperty("1", "0.0");
                            connectedABKvaObject.addProperty("2", "0.0");
                            connectedABKvaObject.addProperty("3", "0");
                            connectedABKvaObject.addProperty("7", "0");
                            jsonObject.add("ConnectedKVA", connectedABKvaObject);
                        }

                        EditText custACount = viewList.get(i).findViewById(R.id.customerACount);
                        EditText custBCount = viewList.get(i).findViewById(R.id.customerBCount);
                        JsonObject custABCountObject = new JsonObject();
                        if (!custACount.getText().toString().isEmpty() && !custBCount.getText().toString().isEmpty()) {
                            custABCountObject.addProperty("1", custACount.getText().toString());
                            custABCountObject.addProperty("2", custBCount.getText().toString());
                            custABCountObject.addProperty("3", "0");
                            custABCountObject.addProperty("7", "0");
                            jsonObject.add("CustomerCount", custABCountObject);
                        } else {
                            custABCountObject.addProperty("1", "0.0");
                            custABCountObject.addProperty("2", "0.0");
                            custABCountObject.addProperty("3", "0"); // Fixed typo
                            custABCountObject.addProperty("7", "0");
                            jsonObject.add("CustomerCount", custABCountObject);
                        }
                        ListDataManager.sendData(jsonObject);
                        CustomerData customerData = new CustomerData(phaseType, Integer.parseInt(phaseValue), customerNumber, customerType, status, phaseObject, actualABKvaObject, actualABPfObject, connectedABKvaObject, custABCountObject);
                        customerList.add(customerData);
                    }

                    if (!customerList.isEmpty()) {
                        Executors.newSingleThreadExecutor().execute(() -> {
                            try {
                                appDatabase.customerDataDao().insertAll(customerList);
                                dismiss();
                            } catch (Exception e) {
                                dismiss();
                            }
                        });
                    } else {
                        dismiss();
                    }
                } catch (Exception e) {
                    e.getLocalizedMessage();
                    dismiss();
                }
            } else if (phaseValue.equals("5")) {
                try {
                    List<CustomerData> customerList = new ArrayList<>();
                    int viewSize = viewList.size();
                    for (int i = 0; i < viewSize; i++) {
                        String customerNumber = "";
                        String customerType = "";
                        int status = 0;

                        JsonObject jsonObject = new JsonObject();
                        // ... basic fields ...
                        EditText custNumber = viewList.get(i).findViewById(R.id.customerNumber);
                        if (!custNumber.getText().toString().isEmpty()) {
                            jsonObject.addProperty("CustomerNumber", custNumber.getText().toString().trim());
                            customerNumber = custNumber.getText().toString().trim();
                        }

                        Spinner custSpinner = viewList.get(i).findViewById(R.id.cust_type_spinnerBar);
                        if (!custSpinner.getSelectedItem().toString().isEmpty()) {
                            jsonObject.addProperty("CustomerType", custSpinner.getSelectedItem().toString().trim());
                            customerType = custSpinner.getSelectedItem().toString().trim();
                        }

                        Spinner statusSpinner = viewList.get(i).findViewById(R.id.statusSpinnerBar);
                        if (!statusSpinner.getSelectedItem().toString().isEmpty()) {
                            if (statusSpinner.getSelectedItem().equals("Connected")) {
                                jsonObject.addProperty("Status", "0");
                                status = 0;
                            } else {
                                jsonObject.addProperty("Status", "1");
                                status = 1;
                            }
                        }

                        TextView aPhase = viewList.get(i).findViewById(R.id.aPhase);
                        TextView cPhase = viewList.get(i).findViewById(R.id.cPhase);
                        JsonObject phaseObject = new JsonObject();
                        if (!aPhase.getText().toString().isEmpty() && !cPhase.getText().toString().isEmpty()) {
                            phaseObject.addProperty("1", "1");
                            phaseObject.addProperty("2", "0");
                            phaseObject.addProperty("3", "1");
                            phaseObject.addProperty("7", "0");
                            jsonObject.add("Phase", phaseObject);
                        }

                        EditText actualAKva = viewList.get(i).findViewById(R.id.actualAKva);
                        EditText actualCKva = viewList.get(i).findViewById(R.id.actualCKva);
                        EditText actualAPf = viewList.get(i).findViewById(R.id.actualAPf);
                        EditText actualCPf = viewList.get(i).findViewById(R.id.actualCPf);

                        String aKwStr = actualAKva != null ? actualAKva.getText().toString().trim() : "0.0";
                        String cKwStr = actualCKva != null ? actualCKva.getText().toString().trim() : "0.0";
                        String aPfStr = actualAPf != null ? actualAPf.getText().toString().trim() : "0.0";
                        String cPfStr = actualCPf != null ? actualCPf.getText().toString().trim() : "0.0";

                        double[] rawValsA = getRawKwAndPf(aKwStr, aPfStr);
                        double[] rawValsC = getRawKwAndPf(cKwStr, cPfStr);

                        JsonObject actualACKvaObject = new JsonObject();
                        actualACKvaObject.addProperty("1", String.valueOf(rawValsA[0]));
                        actualACKvaObject.addProperty("2", "0");
                        actualACKvaObject.addProperty("3", String.valueOf(rawValsC[0]));
                        actualACKvaObject.addProperty("7", "0");

                        JsonObject actualACPfObject = new JsonObject();
                        actualACPfObject.addProperty("1", String.valueOf(rawValsA[1]));
                        actualACPfObject.addProperty("2", "0");
                        actualACPfObject.addProperty("3", String.valueOf(rawValsC[1]));
                        actualACPfObject.addProperty("7", "0");

                        JsonObject serverKwObject = new JsonObject();
                        serverKwObject.addProperty("1", aKwStr);
                        serverKwObject.addProperty("2", "0");
                        serverKwObject.addProperty("3", cKwStr);
                        serverKwObject.addProperty("7", "0");
                        jsonObject.add("ActualKW", serverKwObject);

                        JsonObject serverPfObject = new JsonObject();
                        serverPfObject.addProperty("1", aPfStr);
                        serverPfObject.addProperty("2", "0");
                        serverPfObject.addProperty("3", cPfStr);
                        serverPfObject.addProperty("7", "0");
                        jsonObject.add("ActualPF", serverPfObject);

                        EditText connectedAKva = viewList.get(i).findViewById(R.id.connectedAKva);
                        EditText connectedCKva = viewList.get(i).findViewById(R.id.connectedCKva);
                        JsonObject connectedAKvaObject = new JsonObject();
                        if (!connectedAKva.getText().toString().isEmpty() && !connectedCKva.getText().toString().isEmpty()) {
                            connectedAKvaObject.addProperty("1", connectedAKva.getText().toString().trim());
                            connectedAKvaObject.addProperty("2", "0");
                            connectedAKvaObject.addProperty("3", connectedCKva.getText().toString().trim());
                            connectedAKvaObject.addProperty("7", "0");
                            jsonObject.add("ConnectedKVA", connectedAKvaObject);
                        } else {
                            connectedAKvaObject.addProperty("1", "0.0");
                            connectedAKvaObject.addProperty("2", "0");
                            connectedAKvaObject.addProperty("3", "0.0");
                            connectedAKvaObject.addProperty("7", "0");
                            jsonObject.add("ConnectedKVA", connectedAKvaObject);
                        }

                        EditText custACount = viewList.get(i).findViewById(R.id.customerACount);
                        EditText custCCount = viewList.get(i).findViewById(R.id.customerCCount);
                        JsonObject custACCountObject = new JsonObject();
                        if (!custACount.getText().toString().isEmpty() && !custCCount.getText().toString().isEmpty()) {
                            custACCountObject.addProperty("1", custACount.getText().toString().trim());
                            custACCountObject.addProperty("2", "0");
                            custACCountObject.addProperty("3", custCCount.getText().toString().trim());
                            custACCountObject.addProperty("7", "0");
                            jsonObject.add("CustomerCount", custACCountObject);
                        } else {
                            custACCountObject.addProperty("1", "0.0");
                            custACCountObject.addProperty("2", "0");
                            custACCountObject.addProperty("3", "0.0"); // Fixed typo "13"
                            custACCountObject.addProperty("7", "0");
                            jsonObject.add("CustomerCount", custACCountObject);
                        }
                        ListDataManager.sendData(jsonObject);
                        CustomerData customerData = new CustomerData(phaseType, Integer.parseInt(phaseValue), customerNumber, customerType, status, phaseObject, actualACKvaObject, actualACPfObject, connectedAKvaObject, custACCountObject);
                        customerList.add(customerData);
                    }

                    if (!customerList.isEmpty()) {
                        Executors.newSingleThreadExecutor().execute(() -> {
                            try {
                                appDatabase.customerDataDao().insertAll(customerList);
                                dismiss();
                            } catch (Exception e) {
                                dismiss();
                            }
                        });
                    } else {
                        dismiss();
                    }

                } catch (Exception e) {
                    e.getLocalizedMessage();
                    dismiss();
                }
            } else if (phaseValue.equals("6")) {
                try {
                    List<CustomerData> customerList = new ArrayList<>();
                    int viewSize = viewList.size();
                    for (int i = 0; i < viewSize; i++) {
                        String customerNumber = "";
                        String customerType = "";
                        int status = 0;

                        JsonObject jsonObject = new JsonObject();
                        // ... basic fields ...
                        EditText custNumber = viewList.get(i).findViewById(R.id.customerNumber);
                        if (!custNumber.getText().toString().isEmpty()) {
                            jsonObject.addProperty("CustomerNumber", custNumber.getText().toString().trim());
                            customerNumber = custNumber.getText().toString().trim();
                        }

                        Spinner custSpinner = viewList.get(i).findViewById(R.id.cust_type_spinnerBar);
                        if (!custSpinner.getSelectedItem().toString().isEmpty()) {
                            jsonObject.addProperty("CustomerType", custSpinner.getSelectedItem().toString().trim());
                            customerType = custSpinner.getSelectedItem().toString().trim();
                        }

                        Spinner statusSpinner = viewList.get(i).findViewById(R.id.statusSpinnerBar);
                        if (!statusSpinner.getSelectedItem().toString().isEmpty()) {
                            if (statusSpinner.getSelectedItem().equals("Connected")) {
                                jsonObject.addProperty("Status", "0");
                                status = 0;
                            } else {
                                jsonObject.addProperty("Status", "1");
                                status = 1;
                            }
                        }

                        TextView bPhase = viewList.get(i).findViewById(R.id.bPhase);
                        TextView cPhase = viewList.get(i).findViewById(R.id.cPhase);
                        JsonObject phaseObject = new JsonObject();
                        if (!bPhase.getText().toString().isEmpty() && !cPhase.getText().toString().isEmpty()) {
                            phaseObject.addProperty("1", "0");
                            phaseObject.addProperty("2", "1");
                            phaseObject.addProperty("3", "1");
                            phaseObject.addProperty("7", "0");
                            jsonObject.add("Phase", phaseObject);
                        }

                        EditText actualBKva = viewList.get(i).findViewById(R.id.actualBKva);
                        EditText actualCKva = viewList.get(i).findViewById(R.id.actualKva);
                        EditText actualBPf = viewList.get(i).findViewById(R.id.actualBPf);
                        EditText actualCPf = viewList.get(i).findViewById(R.id.actualCPf);

                        String bKwStr = actualBKva != null ? actualBKva.getText().toString().trim() : "0.0";
                        String cKwStr = actualCKva != null ? actualCKva.getText().toString().trim() : "0.0";
                        String bPfStr = actualBPf != null ? actualBPf.getText().toString().trim() : "0.0";
                        String cPfStr = actualCPf != null ? actualCPf.getText().toString().trim() : "0.0";

                        double[] rawValsB = getRawKwAndPf(bKwStr, bPfStr);
                        double[] rawValsC = getRawKwAndPf(cKwStr, cPfStr);

                        JsonObject actualBCKvaObject = new JsonObject();
                        actualBCKvaObject.addProperty("1", "0");
                        actualBCKvaObject.addProperty("2", String.valueOf(rawValsB[0]));
                        actualBCKvaObject.addProperty("3", String.valueOf(rawValsC[0]));
                        actualBCKvaObject.addProperty("7", "0");

                        JsonObject actualBCPfObject = new JsonObject();
                        actualBCPfObject.addProperty("1", "0");
                        actualBCPfObject.addProperty("2", String.valueOf(rawValsB[1]));
                        actualBCPfObject.addProperty("3", String.valueOf(rawValsC[1]));
                        actualBCPfObject.addProperty("7", "0");

                        JsonObject serverKwObject = new JsonObject();
                        serverKwObject.addProperty("1", "0");
                        serverKwObject.addProperty("2", bKwStr);
                        serverKwObject.addProperty("3", cKwStr);
                        serverKwObject.addProperty("7", "0");
                        jsonObject.add("ActualKW", serverKwObject);

                        JsonObject serverPfObject = new JsonObject();
                        serverPfObject.addProperty("1", "0");
                        serverPfObject.addProperty("2", bPfStr);
                        serverPfObject.addProperty("3", cPfStr);
                        serverPfObject.addProperty("7", "0");
                        jsonObject.add("ActualPF", serverPfObject);

                        EditText connectedBKva = viewList.get(i).findViewById(R.id.connectedBKva);
                        EditText connectedCKva = viewList.get(i).findViewById(R.id.connectedCKva);
                        JsonObject connectedBCKvaObject = new JsonObject();
                        if (!connectedBKva.getText().toString().isEmpty() && !connectedCKva.getText().toString().isEmpty()) {
                            connectedBCKvaObject.addProperty("1", "0");
                            connectedBCKvaObject.addProperty("2", connectedBKva.getText().toString().trim());
                            connectedBCKvaObject.addProperty("3", connectedCKva.getText().toString().trim());
                            connectedBCKvaObject.addProperty("7", "0");
                            jsonObject.add("ConnectedKVA", connectedBCKvaObject);
                        } else {
                            connectedBCKvaObject.addProperty("1", "0");
                            connectedBCKvaObject.addProperty("2", "0.0");
                            connectedBCKvaObject.addProperty("3", "0.0");
                            connectedBCKvaObject.addProperty("7", "0");
                            jsonObject.add("ConnectedKVA", connectedBCKvaObject);
                        }

                        EditText custBCount = viewList.get(i).findViewById(R.id.customerBCount);
                        EditText custCCount = viewList.get(i).findViewById(R.id.customerCCount);
                        JsonObject custBCCountObject = new JsonObject();
                        if (!custBCount.getText().toString().isEmpty() && !custCCount.getText().toString().isEmpty()) {
                            custBCCountObject.addProperty("1", "0");
                            custBCCountObject.addProperty("2", custBCount.getText().toString().trim());
                            custBCCountObject.addProperty("3", custCCount.getText().toString().trim());
                            custBCCountObject.addProperty("7", "0");
                            jsonObject.add("CustomerCount", custBCCountObject);
                        } else {
                            custBCCountObject.addProperty("1", "0");
                            custBCCountObject.addProperty("2", "0.0");
                            custBCCountObject.addProperty("3", "0.0"); // Fixed typo "13"
                            custBCCountObject.addProperty("7", "0");
                            jsonObject.add("CustomerCount", custBCCountObject);
                        }
                        ListDataManager.sendData(jsonObject);
                        CustomerData customerData = new CustomerData(phaseType, Integer.parseInt(phaseValue), customerNumber, customerType, status, phaseObject, actualBCKvaObject, actualBCPfObject, connectedBCKvaObject, custBCCountObject);
                        customerList.add(customerData);
                    }

                    if (!customerList.isEmpty()) {
                        Executors.newSingleThreadExecutor().execute(() -> {
                            try {
                                appDatabase.customerDataDao().insertAll(customerList);
                                dismiss();
                            } catch (Exception e) {
                                dismiss();
                            }
                        });
                    } else {
                        dismiss();
                    }

                } catch (Exception e) {
                    e.getLocalizedMessage();
                    dismiss();
                }
            } else {
                // ALL THREE PHASES
                try {
                    List<CustomerData> customerList = new ArrayList<>();
                    int viewSize = viewList.size();
                    for (int i = 0; i < viewSize; i++) {
                        String customerNumber = "";
                        String customerType = "";
                        int status = 0;

                        JsonObject jsonObject = new JsonObject();
                        EditText custNumber = viewList.get(i).findViewById(R.id.customerNumber);
                        if (!custNumber.getText().toString().isEmpty()) {
                            jsonObject.addProperty("CustomerNumber", custNumber.getText().toString().trim());
                            customerNumber = custNumber.getText().toString().trim();
                        }

                        Spinner custSpinner = viewList.get(i).findViewById(R.id.cust_type_spinnerBar);
                        if (!custSpinner.getSelectedItem().toString().isEmpty()) {
                            jsonObject.addProperty("CustomerType", custSpinner.getSelectedItem().toString().trim());
                            customerType = custSpinner.getSelectedItem().toString().trim();
                        }

                        Spinner statusSpinner = viewList.get(i).findViewById(R.id.statusSpinnerBar);
                        if (!statusSpinner.getSelectedItem().toString().isEmpty()) {
                            if (statusSpinner.getSelectedItem().equals("Connected")) {
                                jsonObject.addProperty("Status", "0");
                                status = 0;
                            } else {
                                jsonObject.addProperty("Status", "1");
                                status = 1;
                            }
                        }

                        TextView aPhase = viewList.get(i).findViewById(R.id.aPhase);
                        TextView bPhase = viewList.get(i).findViewById(R.id.bPhase);
                        TextView cPhase = viewList.get(i).findViewById(R.id.cPhase);
                        JsonObject phaseObject = new JsonObject();
                        if (!aPhase.getText().toString().isEmpty() && !bPhase.getText().toString().isEmpty() && !cPhase.getText().toString().isEmpty()) {
                            phaseObject.addProperty("1", "1");
                            phaseObject.addProperty("2", "1");
                            phaseObject.addProperty("3", "1");
                            phaseObject.addProperty("7", "0");
                            jsonObject.add("Phase", phaseObject);
                        }

                        EditText actualAKva = viewList.get(i).findViewById(R.id.actualAKva);
                        EditText actualBKva = viewList.get(i).findViewById(R.id.actualBKva);
                        EditText actualCKva = viewList.get(i).findViewById(R.id.actualCKva);
                        EditText actualAPf = viewList.get(i).findViewById(R.id.actualAPf);
                        EditText actualBPf = viewList.get(i).findViewById(R.id.actualBPf);
                        EditText actualCPf = viewList.get(i).findViewById(R.id.actualCPf);

                        String aKwStr = actualAKva != null ? actualAKva.getText().toString().trim() : "0.0";
                        String bKwStr = actualBKva != null ? actualBKva.getText().toString().trim() : "0.0";
                        String cKwStr = actualCKva != null ? actualCKva.getText().toString().trim() : "0.0";
                        String aPfStr = actualAPf != null ? actualAPf.getText().toString().trim() : "0.0";
                        String bPfStr = actualBPf != null ? actualBPf.getText().toString().trim() : "0.0";
                        String cPfStr = actualCPf != null ? actualCPf.getText().toString().trim() : "0.0";

                        double[] rawValsA = getRawKwAndPf(aKwStr, aPfStr);
                        double[] rawValsB = getRawKwAndPf(bKwStr, bPfStr);
                        double[] rawValsC = getRawKwAndPf(cKwStr, cPfStr);

                        JsonObject actualABCKvaObject = new JsonObject();
                        actualABCKvaObject.addProperty("1", String.valueOf(rawValsA[0]));
                        actualABCKvaObject.addProperty("2", String.valueOf(rawValsB[0]));
                        actualABCKvaObject.addProperty("3", String.valueOf(rawValsC[0]));
                        actualABCKvaObject.addProperty("7", "0");

                        JsonObject actualABCPfObject = new JsonObject();
                        actualABCPfObject.addProperty("1", String.valueOf(rawValsA[1]));
                        actualABCPfObject.addProperty("2", String.valueOf(rawValsB[1]));
                        actualABCPfObject.addProperty("3", String.valueOf(rawValsC[1]));
                        actualABCPfObject.addProperty("7", "0");

                        JsonObject serverKwObject = new JsonObject();
                        serverKwObject.addProperty("1", aKwStr);
                        serverKwObject.addProperty("2", bKwStr);
                        serverKwObject.addProperty("3", cKwStr);
                        serverKwObject.addProperty("7", "0");
                        jsonObject.add("ActualKW", serverKwObject);

                        JsonObject serverPfObject = new JsonObject();
                        serverPfObject.addProperty("1", aPfStr);
                        serverPfObject.addProperty("2", bPfStr);
                        serverPfObject.addProperty("3", cPfStr);
                        serverPfObject.addProperty("7", "0");
                        jsonObject.add("ActualPF", serverPfObject);

                        EditText connectedAKva = viewList.get(i).findViewById(R.id.connectedAKva);
                        EditText connectedBKva = viewList.get(i).findViewById(R.id.connectedBKva);
                        EditText connectedCKva = viewList.get(i).findViewById(R.id.connectedCKva);
                        JsonObject connectedABCKvaObject = new JsonObject();
                        if (!connectedAKva.getText().toString().isEmpty() && !connectedBKva.getText().toString().isEmpty() && !connectedCKva.getText().toString().isEmpty()) {
                            connectedABCKvaObject.addProperty("1", connectedAKva.getText().toString().trim());
                            connectedABCKvaObject.addProperty("2", connectedBKva.getText().toString().trim());
                            connectedABCKvaObject.addProperty("3", connectedCKva.getText().toString().trim());
                            connectedABCKvaObject.addProperty("7", "0");
                            jsonObject.add("ConnectedKVA", connectedABCKvaObject);
                        } else {
                            connectedABCKvaObject.addProperty("1", "0.0");
                            connectedABCKvaObject.addProperty("2", "0.0");
                            connectedABCKvaObject.addProperty("3", "0.0");
                            connectedABCKvaObject.addProperty("7", "0");
                            jsonObject.add("ConnectedKVA", connectedABCKvaObject);
                        }

                        EditText custACount = viewList.get(i).findViewById(R.id.customerACount);
                        EditText custBCount = viewList.get(i).findViewById(R.id.customerBCount);
                        EditText custCCount = viewList.get(i).findViewById(R.id.customerCCount);
                        JsonObject custABCCountObject = new JsonObject();
                        if (!custACount.getText().toString().isEmpty() && !custBCount.getText().toString().isEmpty() && !custCCount.getText().toString().isEmpty()) {
                            custABCCountObject.addProperty("1", custACount.getText().toString().trim());
                            custABCCountObject.addProperty("2", custBCount.getText().toString().trim());
                            custABCCountObject.addProperty("3", custCCount.getText().toString().trim());
                            custABCCountObject.addProperty("7", "0");
                            jsonObject.add("CustomerCount", custABCCountObject);
                        } else {
                            custABCCountObject.addProperty("1", "0.0");
                            custABCCountObject.addProperty("2", "0.0");
                            custABCCountObject.addProperty("3", "0.0"); // Fixed typo
                            custABCCountObject.addProperty("7", "0");
                            jsonObject.add("CustomerCount", custABCCountObject);
                        }
                        ListDataManager.sendData(jsonObject);
                        CustomerData customerData = new CustomerData(phaseType, Integer.parseInt(phaseValue), customerNumber, customerType, status, phaseObject, actualABCKvaObject, actualABCPfObject, connectedABCKvaObject, custABCCountObject);
                        customerList.add(customerData);
                    }

                    if (!customerList.isEmpty()) {
                        Executors.newSingleThreadExecutor().execute(() -> {
                            try {
                                appDatabase.customerDataDao().insertAll(customerList);
                                Log.d("Database", "Successfully inserted " + customerList.size() + " customers");
                                dismiss();
                            } catch (Exception e) {
                                dismiss();
                                Log.e("DatabaseError", "Bulk insert failed", e);
                            }
                        });
                    } else {
                        dismiss();
                    }

                } catch (Exception e) {
                    e.getLocalizedMessage();
                    dismiss();
                }
            }
        }
    }

    private void removeDynamicViews() {
        try {
            if (viewList.size() > 1) {
                View lastView = viewList.get(viewList.size() - 1);
                binding.dynamicLayout.removeView(lastView);
                viewList.remove(viewList.size() - 1);
            } else {
                Snackbar.make(binding.getRoot(), "The load must have at least one customer.", Snackbar.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            e.getLocalizedMessage();
        }
    }

    private void addDynamicViews(int random, int a) {
        try {
            if (phaseType.equals("ThreePhase")) {
                @SuppressLint("InflateParams")
                View child1 = layoutInflater.inflate(R.layout.three_phase_sxst_layout, null);
                binding.dynamicLayout.addView(child1);
                viewList.add(child1);
                EditText custNo = child1.findViewById(R.id.customerNumber);
                String combinedData = random + "-" + ++a;
                custNo.setText(combinedData);

                Spinner spinner = child1.findViewById(R.id.cust_type_spinnerBar);
                if (prefManager.getConsumerClasses() != null) {
                    ArrayAdapter<String> locationAdapters = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, prefManager.getConsumerClasses());
                    spinner.setAdapter(locationAdapters);
                }
            } else {
                if (phaseValue.equals("1")) {
                    @SuppressLint("InflateParams")
                    View byPhaseALayout = layoutInflater.inflate(R.layout.by_phase_a_sxst_layout, null);
                    binding.dynamicLayout.addView(byPhaseALayout);
                    viewList.add(byPhaseALayout);

                    EditText editText = byPhaseALayout.findViewById(R.id.customerNumber);
                    String combinedData = random + "-" + ++a;
                    editText.setText(combinedData);

                    Spinner spinner = byPhaseALayout.findViewById(R.id.cust_type_spinnerBar);
                    if (prefManager.getConsumerClasses() != null) {
                        ArrayAdapter<String> locationAdapters = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, prefManager.getConsumerClasses());
                        spinner.setAdapter(locationAdapters);
                    }

                } else if (phaseValue.equals("2")) {
                    @SuppressLint("InflateParams")
                    View byPhaseBLayout = layoutInflater.inflate(R.layout.by_phase_b_sxstlayout, null);
                    binding.dynamicLayout.addView(byPhaseBLayout);
                    viewList.add(byPhaseBLayout);

                    EditText editText = byPhaseBLayout.findViewById(R.id.customerNumber);
                    String combinedData = random + "-" + ++a;
                    editText.setText(combinedData);

                    Spinner spinner = byPhaseBLayout.findViewById(R.id.cust_type_spinnerBar);
                    if (prefManager.getConsumerClasses() != null) {
                        ArrayAdapter<String> locationAdapters = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, prefManager.getConsumerClasses());
                        spinner.setAdapter(locationAdapters);
                    }

                } else if (phaseValue.equals("3")) {
                    @SuppressLint("InflateParams")
                    View byPhaseCLayout = layoutInflater.inflate(R.layout.by_phase_c_layout, null);
                    binding.dynamicLayout.addView(byPhaseCLayout);
                    viewList.add(byPhaseCLayout);

                    EditText editText = byPhaseCLayout.findViewById(R.id.customerNumber);
                    String combinedData = random + "-" + ++a;
                    editText.setText(combinedData);

                    Spinner spinner = byPhaseCLayout.findViewById(R.id.cust_type_spinnerBar);
                    if (prefManager.getConsumerClasses() != null) {
                        ArrayAdapter<String> locationAdapters = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, prefManager.getConsumerClasses());
                        spinner.setAdapter(locationAdapters);
                    }

                } else if (phaseValue.equals("4")) {
                    @SuppressLint("InflateParams")
                    View byPhaseABLayout = layoutInflater.inflate(R.layout.by_phase_ab_layout, null);
                    binding.dynamicLayout.addView(byPhaseABLayout);
                    viewList.add(byPhaseABLayout);

                    EditText editText = byPhaseABLayout.findViewById(R.id.customerNumber);
                    String combinedData = random + "-" + ++a;
                    editText.setText(combinedData);

                    Spinner spinner = byPhaseABLayout.findViewById(R.id.cust_type_spinnerBar);
                    if (prefManager.getConsumerClasses() != null) {
                        ArrayAdapter<String> locationAdapters = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, prefManager.getConsumerClasses());
                        spinner.setAdapter(locationAdapters);
                    }

                } else if (phaseValue.equals("5")) {
                    @SuppressLint("InflateParams")
                    View byPhaseACLayout = layoutInflater.inflate(R.layout.by_phase_ac_layout, null);
                    binding.dynamicLayout.addView(byPhaseACLayout);
                    viewList.add(byPhaseACLayout);

                    EditText editText = byPhaseACLayout.findViewById(R.id.customerNumber);
                    String combinedData = random + "-" + ++a;
                    editText.setText(combinedData);

                    Spinner spinner = byPhaseACLayout.findViewById(R.id.cust_type_spinnerBar);
                    if (prefManager.getConsumerClasses() != null) {
                        ArrayAdapter<String> locationAdapters = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, prefManager.getConsumerClasses());
                        spinner.setAdapter(locationAdapters);
                    }

                } else if (phaseValue.equals("6")) {
                    @SuppressLint("InflateParams")
                    View byPhaseBCLayout = layoutInflater.inflate(R.layout.by_phase_bc_layout, null);
                    binding.dynamicLayout.addView(byPhaseBCLayout);
                    viewList.add(byPhaseBCLayout);

                    EditText editText = byPhaseBCLayout.findViewById(R.id.customerNumber);
                    String combinedData = random + "-" + ++a;
                    editText.setText(combinedData);

                    Spinner spinner = byPhaseBCLayout.findViewById(R.id.cust_type_spinnerBar);
                    if (prefManager.getConsumerClasses() != null) {
                        ArrayAdapter<String> locationAdapters = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, prefManager.getConsumerClasses());
                        spinner.setAdapter(locationAdapters);
                    }

                } else {
                    @SuppressLint("InflateParams")
                    View byPhaseABCLayout = layoutInflater.inflate(R.layout.by_phase_abc_layout, null);
                    binding.dynamicLayout.addView(byPhaseABCLayout);
                    viewList.add(byPhaseABCLayout);

                    EditText editText = byPhaseABCLayout.findViewById(R.id.customerNumber);
                    String combinedData = random + "-" + ++a;
                    editText.setText(combinedData);

                    Spinner spinner = byPhaseABCLayout.findViewById(R.id.cust_type_spinnerBar);
                    if (prefManager.getConsumerClasses() != null) {
                        ArrayAdapter<String> locationAdapters = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, prefManager.getConsumerClasses());
                        spinner.setAdapter(locationAdapters);
                    }
                }
            }
        } catch (Exception e) {
            e.getLocalizedMessage();
        }
    }

    private void getConsumerClasses() {
        boolean hasUploadId = uploadId != null && !uploadId.isEmpty();
        boolean hasApplicationId = applicationId != null && !applicationId.isEmpty();
        if (!hasUploadId && !hasApplicationId) {
            return;
        }
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("Type", "ConsumerClass");
        if (hasUploadId) {
            try {
                jsonObject.addProperty("UploadId", Integer.parseInt(uploadId));
            } catch (Exception e) {
                jsonObject.addProperty("UploadId", uploadId);
            }
        } else {
            jsonObject.addProperty("application_id", applicationId);
            jsonObject.addProperty("filename", fileName);
        }

        ApiInterface apiInterface = RetrofitClient.getClient(mainContext).create(ApiInterface.class);
        Call<JsonObject> call = apiInterface.getSXSTConsumerClass(jsonObject);
        call.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(@NonNull Call<JsonObject> call, @NonNull Response<JsonObject> response) {
                if (response.code() == 200 && response.body() != null) {
                    JsonObject body = response.body();
                    Log.d("AddCustomerInfoDialog", "onResponse body: " + body.toString());
                    List<String> consumerClasses = new ArrayList<>();
                    if (body.has("ConsumerClassID") && body.get("ConsumerClassID").isJsonArray()) {
                        com.google.gson.JsonArray array = body.getAsJsonArray("ConsumerClassID");
                        for (int i = 0; i < array.size(); i++) {
                            consumerClasses.add(array.get(i).getAsString());
                        }
                    } else if (body.has("EquipmentId") && body.get("EquipmentId").isJsonArray()) {
                        com.google.gson.JsonArray array = body.getAsJsonArray("EquipmentId");
                        for (int i = 0; i < array.size(); i++) {
                            consumerClasses.add(array.get(i).getAsString());
                        }
                    } else if (body.has("AllEquipmentId") && body.get("AllEquipmentId").isJsonObject()) {
                        JsonObject allEquipment = body.getAsJsonObject("AllEquipmentId");
                        if (allEquipment.has("EquipmentId") && allEquipment.get("EquipmentId").isJsonArray()) {
                            com.google.gson.JsonArray array = allEquipment.getAsJsonArray("EquipmentId");
                            for (int i = 0; i < array.size(); i++) {
                                consumerClasses.add(array.get(i).getAsString());
                            }
                        }
                    }

                    if (!consumerClasses.isEmpty()) {
                        prefManager.saveConsumerClasses(consumerClasses);
                        updateAllSpinners(consumerClasses);
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
                t.printStackTrace();
            }
        });
    }

    private void updateAllSpinners(List<String> consumerClasses) {
        if (consumerClasses == null || consumerClasses.isEmpty()) return;
        for (View view : viewList) {
            if (view != null) {
                Spinner spinner = view.findViewById(R.id.cust_type_spinnerBar);
                if (spinner != null) {
                    String selectedItem = null;
                    if (spinner.getSelectedItem() != null) {
                        selectedItem = spinner.getSelectedItem().toString();
                    }
                    ArrayAdapter<String> locationAdapters = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, consumerClasses);
                    spinner.setAdapter(locationAdapters);
                    if (selectedItem != null && !selectedItem.isEmpty()) {
                        int pos = locationAdapters.getPosition(selectedItem);
                        if (pos != -1) {
                            spinner.setSelection(pos);
                        }
                    }
                }
            }
        }
    }

    @Override
    public void dismiss() {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            super.dismiss();
            binding = null;
        } else {
            new Handler(Looper.getMainLooper()).post(() -> {
                super.dismiss();
                binding = null;
            });
        }
    }

}
