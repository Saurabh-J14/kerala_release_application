package com.techlabs.apdcl.view.LayerInfo.DeviceInfo;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.snackbar.Snackbar;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.OnCustomer;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.Utils.ResponseDataUtils;
import com.techlabs.apdcl.adapters.CustAdapter.CustomersAdapter;
import com.techlabs.apdcl.databinding.CustmbtnLayoutBinding;
import com.techlabs.apdcl.models.device.SpotLoad;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class CustomerDetailsDialog extends Dialog {
    private final Context mainContext;
    private final String[] formatList = {"kVA & PF", "kW & PF"};
    private final String[] loadList = {"DEFAULT"};
    private final List<SpotLoad.Output.CustomerData> customerData;
    private final String deviceNumber;
    private final String location;
    int indexToSelect = 1;
    private String loadType;
    private CustmbtnLayoutBinding binding;
    private CustomersAdapter customersAdapter;
    private PrefManager prefManager;
    private String phaseType;
    private String sectionId;
    private String networkId;
    private String phase;
    private String fromNodeId;
    private boolean isSxstDevice;
    private String sxstId;

    public CustomerDetailsDialog(@NonNull Context context,  List<SpotLoad.Output.CustomerData> customerData, String deviceNumber, String location, String loadType, String sectionId, String fromNodeId, String networkId, String phase, boolean isSxstDevice, String sxstId) {
        super(context);
        this.mainContext = context;
        this.customerData = customerData;
        this.deviceNumber = deviceNumber;
        this.location = location;
        this.loadType = loadType;
        this.sectionId = sectionId;
        this.fromNodeId = fromNodeId;
        this.networkId = networkId;
        this.phase = phase;
        this.isSxstDevice = isSxstDevice;
        this.sxstId = sxstId;
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = CustmbtnLayoutBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        prefManager = new PrefManager(mainContext);

        if ("NSC".equalsIgnoreCase(prefManager.getEditMode()) || isSxstDevice){
            binding.editLayout.setVisibility(VISIBLE);
        } else {
            binding.editLayout.setVisibility(GONE);
        }

        if ("NSC".equalsIgnoreCase(prefManager.getEditMode()) || isSxstDevice){
            binding.addRemoveView.setVisibility(VISIBLE);
        }else {
            binding.addRemoveView.setVisibility(GONE);
        }

        if ("1".equalsIgnoreCase(loadType)) {
            indexToSelect = 0;
        } else if ("2".equalsIgnoreCase(loadType)) {
            indexToSelect = 1;
        }

        binding.formatSpinner.setSelection(indexToSelect);

        ArrayAdapter<String> loadAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, loadList);
        binding.loadModelSpinner.setAdapter(loadAdapter);

        ArrayAdapter<String> formatAdapter = new ArrayAdapter<>(mainContext, R.layout.custom_spinner, formatList);
        binding.formatSpinner.setAdapter(formatAdapter);

        binding.recyclerView.setLayoutManager(new LinearLayoutManager(mainContext));
        if (customerData != null && !customerData.isEmpty()) {
            customersAdapter = new CustomersAdapter(mainContext, customerData, deviceNumber, networkId, isSxstDevice, sxstId);
            binding.recyclerView.setAdapter(customersAdapter);
        } else {
            Toast.makeText(mainContext, "No customer data to display", Toast.LENGTH_SHORT).show();
        }

        if (binding.formatSpinner.getAdapter() != null && indexToSelect < binding.formatSpinner.getAdapter().getCount()) {
            binding.formatSpinner.setSelection(indexToSelect);
        }

        customersAdapter.setCallback(new OnCustomer() {
            @Override
            public void onSuccess(List<SpotLoad.Output.CustomerData> updatedList) {
                if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(mainContext)) {
                    sendJsonToApi(updatedList);
                } else {
                    Snackbar.make(binding.getRoot(), mainContext.getString(R.string.no_internet_connection), Snackbar.LENGTH_INDEFINITE).setAction("Retry", new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            sendJsonToApi(updatedList);
                        }
                    }).show();
                }

            }

            @Override
            public void onError(String message) {
                Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
            }
        });

        binding.imgClose.setOnClickListener(v ->
                dismiss()
        );

        binding.okBtn.setOnClickListener(v -> {
            customersAdapter.validateAndCollect();
        });

        binding.cancelBtn.setOnClickListener(v -> {
            dismiss();
        });

        binding.addNewCustomer.setOnClickListener(v -> {
            if (customersAdapter != null) {
                boolean added = customersAdapter.addCustomer();
                if (!added) {
                    Snackbar.make(findViewById(android.R.id.content), "Unable to add customer", Snackbar.LENGTH_SHORT).show();
                }
            }
        });

        binding.removeCustomer.setOnClickListener(v -> {
            if (customersAdapter != null) {
                boolean removed = customersAdapter.removeCustomer();
                if (!removed) {
                    Snackbar.make(findViewById(android.R.id.content), "At least one customer is required", Snackbar.LENGTH_SHORT).show();
                }
            }
        });

        binding.formatSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateCustomerUnit(binding.formatSpinner.getSelectedItem().toString().trim());
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        getConsumerClasses();
    }

    private void getConsumerClasses() {
        if (sxstId == null || sxstId.isEmpty()) {
            return;
        }
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("Type", "ConsumerClass");
        try {
            jsonObject.addProperty("UploadId", Integer.parseInt(sxstId));
        } catch (Exception e) {
            jsonObject.addProperty("UploadId", sxstId);
        }

        ApiInterface apiInterface = RetrofitClient.getClient(mainContext).create(ApiInterface.class);
        Call<JsonObject> call = apiInterface.getSXSTConsumerClass(jsonObject);
        call.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(@NonNull Call<JsonObject> call, @NonNull Response<JsonObject> response) {
                if (response.code() == 200 && response.body() != null) {
                    JsonObject body = response.body();
                    List<String> consumerClasses = new ArrayList<>();
                    if (body.has("ConsumerClassID") && body.get("ConsumerClassID").isJsonArray()) {
                        JsonArray array = body.getAsJsonArray("ConsumerClassID");
                        for (int i = 0; i < array.size(); i++) {
                            consumerClasses.add(array.get(i).getAsString());
                        }
                    } else if (body.has("EquipmentId") && body.get("EquipmentId").isJsonArray()) {
                        JsonArray array = body.getAsJsonArray("EquipmentId");
                        for (int i = 0; i < array.size(); i++) {
                            consumerClasses.add(array.get(i).getAsString());
                        }
                    } else if (body.has("AllEquipmentId") && body.get("AllEquipmentId").isJsonObject()) {
                        JsonObject allEquipment = body.getAsJsonObject("AllEquipmentId");
                        if (allEquipment.has("EquipmentId") && allEquipment.get("EquipmentId").isJsonArray()) {
                            JsonArray array = allEquipment.getAsJsonArray("EquipmentId");
                            for (int i = 0; i < array.size(); i++) {
                                consumerClasses.add(array.get(i).getAsString());
                            }
                        }
                    }

                    if (!consumerClasses.isEmpty()) {
                        prefManager.saveConsumerClasses(consumerClasses);
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
                t.printStackTrace();
            }
        });
    }

    @SuppressLint({"NotifyDataSetChanged", "SetTextI18n"})
    private void updateCustomerUnit(String selectedItem) {
        try {
            //format ==   "KVA & PF": 1,  "KW & Kvar": 0 , "KW & PF": 2
            if (customerData.get(0).getPhase().get7() == 0) {
                if (phase.equalsIgnoreCase("1")) {
                    //KVA & PF": 1
                    if (selectedItem.equalsIgnoreCase("kVA & PF")) {
                        binding.AKva.setText("Actual kVa");
                        binding.ActualPF.setText("Actual PF");
                        for (int i = 0; i < customerData.size(); i++) {
                            //return kw / pf;
                            double kw = Double.parseDouble(customerData.get(i).getActualKW().get1());
                            double pf = Double.parseDouble(ResponseDataUtils.formatToZeroDot(Double.parseDouble(customerData.get(i).getPowerFactor().get1())));
                            customerData.get(i).getActualKW().set1(String.valueOf(ResponseDataUtils.kwToKva(kw, pf)));
                        }
                        loadType = "1";
                        customersAdapter.notifyDataSetChanged();

                        //"KW & PF": 2
                    } else if (selectedItem.equalsIgnoreCase("kW & PF")) {
                        binding.AKva.setText("Actual kW");
                        binding.ActualPF.setText("Actual PF");

                        //"KVA & PF": 1
                        if (loadType.equalsIgnoreCase("1")) {
                            for (int i = 0; i < customerData.size(); i++) {
                                double kva = Double.parseDouble(customerData.get(i).getActualKW().get1());
                                double pf = Double.parseDouble(ResponseDataUtils.formatToZeroDot(Double.parseDouble(customerData.get(i).getPowerFactor().get1())));
                                customerData.get(i).getActualKW().set1(String.valueOf(ResponseDataUtils.kvaToKw(kva, pf)));
                            }
                        }
                        loadType = "2";
                        customersAdapter.notifyDataSetChanged();

                        //"KW & Kvar": 0
                    }

                } else if (phase.equalsIgnoreCase("2")) {
                    //KVA & PF": 1
                    if (selectedItem.equalsIgnoreCase("kVA & PF")) {
                        binding.AKva.setText("Actual kVa");
                        binding.ActualPF.setText("Actual PF");
                        for (int i = 0; i < customerData.size(); i++) {
                            //return kw / pf;
                            double kw = Double.parseDouble(customerData.get(i).getActualKW().get2());
                            double pf = Double.parseDouble(ResponseDataUtils.formatToZeroDot(Double.parseDouble(customerData.get(i).getPowerFactor().get2())));
                            customerData.get(i).getActualKW().set2(String.valueOf(ResponseDataUtils.kwToKva(kw, pf)));
                        }
                        loadType = "1";
                        customersAdapter.notifyDataSetChanged();

                        //"KW & PF": 2
                    } else if (selectedItem.equalsIgnoreCase("kW & PF")) {
                        binding.AKva.setText("Actual kW");
                        binding.ActualPF.setText("Actual PF");

                        //"KVA & PF": 1
                        if (loadType.equalsIgnoreCase("1")) {
                            for (int i = 0; i < customerData.size(); i++) {
                                double kva = Double.parseDouble(customerData.get(i).getActualKW().get2());
                                double pf = Double.parseDouble(ResponseDataUtils.formatToZeroDot(Double.parseDouble(customerData.get(i).getPowerFactor().get2())));
                                customerData.get(i).getActualKW().set2(String.valueOf(ResponseDataUtils.kvaToKw(kva, pf)));
                            }
                        }

                        loadType = "2";
                        customersAdapter.notifyDataSetChanged();
                    }

                } else if (phase.equalsIgnoreCase("3")) {
                    //KVA & PF": 1
                    if (selectedItem.equalsIgnoreCase("kVA & PF")) {
                        binding.AKva.setText("Actual kVa");
                        binding.ActualPF.setText("Actual PF");
                        for (int i = 0; i < customerData.size(); i++) {
                            //return kw / pf;
                            double kw = Double.parseDouble(customerData.get(i).getActualKW().get3());
                            double pf = Double.parseDouble(ResponseDataUtils.formatToZeroDot(Double.parseDouble(customerData.get(i).getPowerFactor().get3())));
                            customerData.get(i).getActualKW().set3(String.valueOf(ResponseDataUtils.kwToKva(kw, pf)));
                        }
                        loadType = "1";
                        customersAdapter.notifyDataSetChanged();

                        //"KW & PF": 2
                    } else if (selectedItem.equalsIgnoreCase("kW & PF")) {
                        binding.AKva.setText("Actual kW");
                        binding.ActualPF.setText("Actual PF");

                        //"KVA & PF": 1
                        if (loadType.equalsIgnoreCase("1")) {
                            for (int i = 0; i < customerData.size(); i++) {
                                double kva = Double.parseDouble(customerData.get(i).getActualKW().get3());
                                double pf = Double.parseDouble(ResponseDataUtils.formatToZeroDot(Double.parseDouble(customerData.get(i).getPowerFactor().get3())));
                                customerData.get(i).getActualKW().set3(String.valueOf(ResponseDataUtils.kvaToKw(kva, pf)));
                            }
                        }

                        loadType = "2";
                        customersAdapter.notifyDataSetChanged();

                        //"KW & Kvar": 0
                    }

                } else if (phase.equalsIgnoreCase("4")) {
                    //KVA & PF": 1
                    if (selectedItem.equalsIgnoreCase("kVA & PF")) {
                        binding.AKva.setText("Actual kVa");
                        binding.ActualPF.setText("Actual PF");
                        for (int i = 0; i < customerData.size(); i++) {
                            //return kw / pf;
                            double kw1 = Double.parseDouble(customerData.get(i).getActualKW().get1());
                            double kw2 = Double.parseDouble(customerData.get(i).getActualKW().get2());
                            double pf1 = Double.parseDouble(ResponseDataUtils.formatToZeroDot(Double.parseDouble(customerData.get(i).getPowerFactor().get1())));
                            double pf2 = Double.parseDouble(ResponseDataUtils.formatToZeroDot(Double.parseDouble(customerData.get(i).getPowerFactor().get2())));
                            customerData.get(i).getActualKW().set1(String.valueOf(ResponseDataUtils.kwToKva(kw1, pf1)));
                            customerData.get(i).getActualKW().set2(String.valueOf(ResponseDataUtils.kwToKva(kw2, pf2)));
                        }
                        loadType = "1";
                        customersAdapter.notifyDataSetChanged();

                        //"KW & PF": 2
                    } else if (selectedItem.equalsIgnoreCase("kW & PF")) {
                        binding.AKva.setText("Actual kW");
                        binding.ActualPF.setText("Actual PF");

                        //"KVA & PF": 1
                        if (loadType.equalsIgnoreCase("1")) {
                            for (int i = 0; i < customerData.size(); i++) {
                                double kva1 = Double.parseDouble(customerData.get(i).getActualKW().get1());
                                double kva2 = Double.parseDouble(customerData.get(i).getActualKW().get2());
                                double pf1 = Double.parseDouble(ResponseDataUtils.formatToZeroDot(Double.parseDouble(customerData.get(i).getPowerFactor().get1())));
                                double pf2 = Double.parseDouble(ResponseDataUtils.formatToZeroDot(Double.parseDouble(customerData.get(i).getPowerFactor().get2())));
                                customerData.get(i).getActualKW().set1(String.valueOf(ResponseDataUtils.kvaToKw(kva1, pf1)));
                                customerData.get(i).getActualKW().set2(String.valueOf(ResponseDataUtils.kvaToKw(kva2, pf2)));
                            }
                        }
                        loadType = "2";
                        customersAdapter.notifyDataSetChanged();
                    }

                } else if (phase.equalsIgnoreCase("5")) {
                    //KVA & PF": 1
                    if (selectedItem.equalsIgnoreCase("kVA & PF")) {
                        binding.AKva.setText("Actual kVa");
                        binding.ActualPF.setText("Actual PF");
                        for (int i = 0; i < customerData.size(); i++) {
                            //return kw / pf;
                            double kw1 = Double.parseDouble(customerData.get(i).getActualKW().get1());
                            double kw3 = Double.parseDouble(customerData.get(i).getActualKW().get3());
                            double pf1 = Double.parseDouble(ResponseDataUtils.formatToZeroDot(Double.parseDouble(customerData.get(i).getPowerFactor().get1())));
                            double pf3 = Double.parseDouble(ResponseDataUtils.formatToZeroDot(Double.parseDouble(customerData.get(i).getPowerFactor().get3())));
                            customerData.get(i).getActualKW().set1(String.valueOf(ResponseDataUtils.kwToKva(kw1, pf1)));
                            customerData.get(i).getActualKW().set3(String.valueOf(ResponseDataUtils.kwToKva(kw3, pf3)));
                        }
                        loadType = "1";
                        customersAdapter.notifyDataSetChanged();

                        //"KW & PF": 2
                    } else if (selectedItem.equalsIgnoreCase("kW & PF")) {
                        binding.AKva.setText("Actual kW");
                        binding.ActualPF.setText("Actual PF");

                        //"KVA & PF": 1
                        if (loadType.equalsIgnoreCase("1")) {
                            for (int i = 0; i < customerData.size(); i++) {
                                double kva1 = Double.parseDouble(customerData.get(i).getActualKW().get1());
                                double kva3 = Double.parseDouble(customerData.get(i).getActualKW().get3());
                                double pf1 = Double.parseDouble(ResponseDataUtils.formatToZeroDot(Double.parseDouble(customerData.get(i).getPowerFactor().get1())));
                                double pf3 = Double.parseDouble(ResponseDataUtils.formatToZeroDot(Double.parseDouble(customerData.get(i).getPowerFactor().get3())));
                                customerData.get(i).getActualKW().set1(String.valueOf(ResponseDataUtils.kvaToKw(kva1, pf1)));
                                customerData.get(i).getActualKW().set3(String.valueOf(ResponseDataUtils.kvaToKw(kva3, pf3)));
                            }
                        }

                        loadType = "2";
                        customersAdapter.notifyDataSetChanged();

                        //"KW & Kvar": 0
                    }

                } else if (phase.equalsIgnoreCase("6")) {
                    //KVA & PF": 1
                    if (selectedItem.equalsIgnoreCase("kVA & PF")) {
                        binding.AKva.setText("Actual kVa");
                        binding.ActualPF.setText("Actual PF");
                        for (int i = 0; i < customerData.size(); i++) {
                            //return kw / pf;
                            double kw2 = Double.parseDouble(customerData.get(i).getActualKW().get2());
                            double kw3 = Double.parseDouble(customerData.get(i).getActualKW().get3());
                            double pf2 = Double.parseDouble(ResponseDataUtils.formatToZeroDot(Double.parseDouble(customerData.get(i).getPowerFactor().get2())));
                            double pf3 = Double.parseDouble(ResponseDataUtils.formatToZeroDot(Double.parseDouble(customerData.get(i).getPowerFactor().get3())));
                            customerData.get(i).getActualKW().set2(String.valueOf(ResponseDataUtils.kwToKva(kw2, pf2)));
                            customerData.get(i).getActualKW().set3(String.valueOf(ResponseDataUtils.kwToKva(kw3, pf3)));
                        }
                        loadType = "1";
                        customersAdapter.notifyDataSetChanged();

                        //"KW & PF": 2
                    } else if (selectedItem.equalsIgnoreCase("kW & PF")) {
                        binding.AKva.setText("Actual kW");
                        binding.ActualPF.setText("Actual PF");

                        //"KVA & PF": 1
                        if (loadType.equalsIgnoreCase("1")) {
                            for (int i = 0; i < customerData.size(); i++) {
                                double kva2 = Double.parseDouble(customerData.get(i).getActualKW().get2());
                                double kva3 = Double.parseDouble(customerData.get(i).getActualKW().get3());
                                double pf2 = Double.parseDouble(ResponseDataUtils.formatToZeroDot(Double.parseDouble(customerData.get(i).getPowerFactor().get2())));
                                double pf3 = Double.parseDouble(ResponseDataUtils.formatToZeroDot(Double.parseDouble(customerData.get(i).getPowerFactor().get3())));
                                customerData.get(i).getActualKW().set2(String.valueOf(ResponseDataUtils.kvaToKw(kva2, pf2)));
                                customerData.get(i).getActualKW().set3(String.valueOf(ResponseDataUtils.kvaToKw(kva3, pf3)));
                            }
                        }
                        loadType = "2";
                        customersAdapter.notifyDataSetChanged();

                        //"KW & Kvar": 0
                    }

                } else {
                    //KVA & PF": 1
                    if (selectedItem.equalsIgnoreCase("kVA & PF")) {
                        binding.AKva.setText("Actual kVa");
                        binding.ActualPF.setText("Actual PF");
                        for (int i = 0; i < customerData.size(); i++) {
                            //return kw / pf;
                            double kw1 = Double.parseDouble(customerData.get(i).getActualKW().get1());
                            double kw2 = Double.parseDouble(customerData.get(i).getActualKW().get2());
                            double kw3 = Double.parseDouble(customerData.get(i).getActualKW().get3());
                            double pf1 = Double.parseDouble(ResponseDataUtils.formatToZeroDot(Double.parseDouble(customerData.get(i).getPowerFactor().get1())));
                            double pf2 = Double.parseDouble(ResponseDataUtils.formatToZeroDot(Double.parseDouble(customerData.get(i).getPowerFactor().get2())));
                            double pf3 = Double.parseDouble(ResponseDataUtils.formatToZeroDot(Double.parseDouble(customerData.get(i).getPowerFactor().get3())));
                            customerData.get(i).getActualKW().set1(String.valueOf(ResponseDataUtils.kwToKva(kw1, pf1)));
                            customerData.get(i).getActualKW().set2(String.valueOf(ResponseDataUtils.kwToKva(kw2, pf2)));
                            customerData.get(i).getActualKW().set3(String.valueOf(ResponseDataUtils.kwToKva(kw3, pf3)));
                        }
                        loadType = "1";
                        customersAdapter.notifyDataSetChanged();

                        //"KW & PF": 2
                    } else if (selectedItem.equalsIgnoreCase("kW & PF")) {
                        binding.AKva.setText("Actual kW");
                        binding.ActualPF.setText("Actual PF");

                        //"KVA & PF": 1
                        if (loadType.equalsIgnoreCase("1")) {
                            for (int i = 0; i < customerData.size(); i++) {
                                double kva1 = Double.parseDouble(customerData.get(i).getActualKW().get1());
                                double kva2 = Double.parseDouble(customerData.get(i).getActualKW().get2());
                                double kva3 = Double.parseDouble(customerData.get(i).getActualKW().get3());
                                double pf1 = Double.parseDouble(ResponseDataUtils.formatToZeroDot(Double.parseDouble(customerData.get(i).getPowerFactor().get1())));
                                double pf2 = Double.parseDouble(ResponseDataUtils.formatToZeroDot(Double.parseDouble(customerData.get(i).getPowerFactor().get2())));
                                double pf3 = Double.parseDouble(ResponseDataUtils.formatToZeroDot(Double.parseDouble(customerData.get(i).getPowerFactor().get3())));
                                customerData.get(i).getActualKW().set1(String.valueOf(ResponseDataUtils.kvaToKw(kva1, pf1)));
                                customerData.get(i).getActualKW().set2(String.valueOf(ResponseDataUtils.kvaToKw(kva2, pf2)));
                                customerData.get(i).getActualKW().set3(String.valueOf(ResponseDataUtils.kvaToKw(kva3, pf3)));
                            }
                        }

                        loadType = "2";
                        customersAdapter.notifyDataSetChanged();

                        //"KW & Kvar": 0
                    }

                }
            } else {
                //KVA & PF": 1
                if (selectedItem.equalsIgnoreCase("kVA & PF")) {
                    binding.AKva.setText("Actual kVa");
                    binding.ActualPF.setText("Actual PF");
                    for (int i = 0; i < customerData.size(); i++) {
                        //return kw / pf;
                        double kw = Double.parseDouble(customerData.get(i).getActualKW().get7());
                        double pf = Double.parseDouble(ResponseDataUtils.formatToZeroDot(Double.parseDouble(customerData.get(i).getPowerFactor().get7())));
                        customerData.get(i).getActualKW().set7(String.valueOf(ResponseDataUtils.kwToKva(kw, pf)));

                    }
                    loadType = "1";
                    customersAdapter.notifyDataSetChanged();

                    //"KW & PF": 2
                } else if (selectedItem.equalsIgnoreCase("kW & PF")) {
                    binding.AKva.setText("Actual kW");
                    binding.ActualPF.setText("Actual PF");

                    //"KVA & PF": 1
                    if (loadType.equalsIgnoreCase("1")) {
                        for (int i = 0; i < customerData.size(); i++) {
                            double kva = Double.parseDouble(customerData.get(i).getActualKW().get7());
                            double pf = Double.parseDouble(ResponseDataUtils.formatToZeroDot(Double.parseDouble(customerData.get(i).getPowerFactor().get7())));
                            customerData.get(i).getActualKW().set7(String.valueOf(ResponseDataUtils.kvaToKw(kva, pf)));
                        }
                    }
                    loadType = "2";
                    customersAdapter.notifyDataSetChanged();

                    //"KW & Kvar": 0
                }

            }
        } catch (Exception e) {
            Log.d("CustomerException", "updateCustomerUnit: " + e.getLocalizedMessage());
        }
    }

    private void sendJsonToApi(List<SpotLoad.Output.CustomerData> updatedList) {
        try {
            JsonArray customerArray = new JsonArray();

            for (int i = 0; i < updatedList.size(); i++) {
                SpotLoad.Output.CustomerData data = updatedList.get(i);
                JsonObject customerObj = new JsonObject();

                customerObj.addProperty("CustomerNumber", data.getCustomerNumber());
                customerObj.addProperty("CustomerType", data.getConsumerClassId());
                customerObj.addProperty("Status", data.getStatus());

                JsonObject phase = new JsonObject();
                phase.addProperty("1", data.getPhase().get1());
                phase.addProperty("2", data.getPhase().get2());
                phase.addProperty("3", data.getPhase().get3());
                if (data.getPhase().get7() == 1) {
                    phase.addProperty("7", "7");
                } else {
                    phase.addProperty("7", "0");
                }

                customerObj.add("Phase", phase);

                if (data.getPhase().get7() == 0) {
                    phaseType = "SinglePhase";
                } else {
                    phaseType = "ThreePhase";
                }

                JsonObject actualKW = new JsonObject();
                actualKW.addProperty("1", data.getActualKW().get1());
                actualKW.addProperty("2", data.getActualKW().get2());
                actualKW.addProperty("3", data.getActualKW().get3());
                actualKW.addProperty("7", data.getActualKW().get7());
                customerObj.add("ActualKW", actualKW);

                JsonObject actualPF = new JsonObject();
                actualPF.addProperty("1", data.getPowerFactor().get1());
                actualPF.addProperty("2", data.getPowerFactor().get2());
                actualPF.addProperty("3", data.getPowerFactor().get3());
                actualPF.addProperty("7", data.getPowerFactor().get7());
                customerObj.add("ActualPF", actualPF);

                JsonObject kwh = new JsonObject();
                kwh.addProperty("1", data.getKWH().get1());
                kwh.addProperty("2", data.getKWH().get2());
                kwh.addProperty("3", data.getKWH().get3());
                kwh.addProperty("7", data.getKWH().get7());
                customerObj.add("kWh", kwh);

                JsonObject kva = new JsonObject();
                kva.addProperty("1", data.getConnectedKVA().get1());
                kva.addProperty("2", data.getConnectedKVA().get2());
                kva.addProperty("3", data.getConnectedKVA().get3());
                kva.addProperty("7", data.getConnectedKVA().get7());
                customerObj.add("ConnectedKVA", kva);

                JsonObject count = new JsonObject();
                count.addProperty("1", data.getCustomerCount().get1());
                count.addProperty("2", data.getCustomerCount().get2());
                count.addProperty("3", data.getCustomerCount().get3());
                count.addProperty("7", data.getCustomerCount().get7());
                customerObj.add("CustomerCount", count);

                customerArray.add(customerObj);
            }

            JsonObject deviceObject = new JsonObject();
            deviceObject.addProperty("DeviceNumber", deviceNumber);
            deviceObject.addProperty("DeviceType", "20");
            deviceObject.addProperty("Location", location);
            deviceObject.addProperty("PhaseType", phaseType);
            deviceObject.addProperty("LoadValueType", loadType);
            deviceObject.addProperty("NumberOfCustomer", String.valueOf(updatedList.size()));
            deviceObject.add("CustomerData", customerArray);

            JsonArray deviceArray = new JsonArray();
            deviceArray.add(deviceObject);

            JsonObject sectionData = new JsonObject();
            sectionData.addProperty("Username", prefManager.getUserName());
            sectionData.addProperty("SectionId", sectionId);
            sectionData.addProperty("Phase", phase);
            sectionData.addProperty("NetworkId", networkId);
            sectionData.addProperty("FromNodeID", fromNodeId);
            sectionData.addProperty("Mode", "Mobile");
            sectionData.addProperty("CYMDBNET", prefManager.getDBName());
            sectionData.add("X", new JsonArray());
            sectionData.add("Y", new JsonArray());

            JsonObject wrapper = new JsonObject();
            wrapper.add("Section", sectionData);
            wrapper.add("Device", deviceArray);

            JsonArray dataArray = new JsonArray();
            dataArray.add(wrapper);

            JsonObject root = new JsonObject();
            if (isSxstDevice) {
                root.addProperty("id", sxstId);
            }
            root.add("Data", dataArray);
            updateCustomer(root);
        } catch (Exception e) {
            Log.d("ExceptionParameterCalculate", "sendJsonToApi: " + e.getLocalizedMessage());
        }
    }

    private void updateCustomer(JsonObject root) {
        ProgressDialog progressDialog = new ProgressDialog(mainContext);
        progressDialog.setTitle("Please Wait");
        progressDialog.setMessage("Loading data...");
        progressDialog.setCancelable(false);
        progressDialog.show();
        Retrofit retrofit = RetrofitClient.getClient(mainContext);
        ApiInterface apiInterface = retrofit.create(ApiInterface.class);
        Call<JsonObject> call = isSxstDevice ? apiInterface.getNetworkData("SXST/ssxt_NewConnectionData/", root) : apiInterface.getNetworkData("NewConnectionData/", root);
        call.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(@NonNull Call<JsonObject> call, @NonNull Response<JsonObject> response) {
                if (response.code() == 200) {
                    try {
                        Snackbar.make(binding.getRoot(), "Customer Update Successfully", Snackbar.LENGTH_SHORT).show();
                        progressDialog.dismiss();
                        dismiss();
                    } catch (Exception e) {
                        Log.d("ExceptionCustomerUpdate", "OnResponse" + e.getLocalizedMessage());
                    }
                } else {
                    progressDialog.dismiss();
                    Snackbar.make(binding.getRoot(), response.code() + mainContext.getString(R.string.error_msg), Snackbar.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
                progressDialog.dismiss();
                Snackbar.make(binding.getRoot(), mainContext.getString(R.string.error_msg), Snackbar.LENGTH_LONG).show();
            }
        });
    }

}


