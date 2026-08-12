package com.techlabs.apdcl.adapters.CustAdapter;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.JsonObject;
import com.techlabs.apdcl.Utils.OnCustomer;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.adapters.DisplayItem;
import com.techlabs.apdcl.databinding.ChildRowLayoutBinding;
import com.techlabs.apdcl.databinding.CustomersLayoutBinding;
import com.techlabs.apdcl.models.DeleteFeature;
import com.techlabs.apdcl.models.del.DeleteModel;
import com.techlabs.apdcl.models.device.SpotLoad;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CustomersAdapter extends RecyclerView.Adapter<CustomersAdapter.ParentViewHolder> {

    private final Context mainContext;
    private final PrefManager prefManager;
    private final String deviceNumber;
    private final String networkId;
    private final List<SpotLoad.Output.CustomerData> customerDataList;
    private final Map<String, CustomerCommonData> customerCommonDataMap;
    private final Map<String, List<DisplayItem>> customerChildMap;
    private final Map<String, Boolean> selectedCustomerMap;
    private final boolean isSxstMode;
    private final String sxstId;
    private OnCustomer onCustomers;

    private static class CustomerCommonData {
        String customerNumber;
        String consumerClassId;
        String status;
        String loadYear;

        CustomerCommonData(SpotLoad.Output.CustomerData customer) {
            this.customerNumber = customer.getCustomerNumber() != null && !customer.getCustomerNumber().isEmpty()
                    ? customer.getCustomerNumber() : "";
            this.consumerClassId = customer.getConsumerClassId() != null && !customer.getConsumerClassId().isEmpty()
                    ? customer.getConsumerClassId() : "";
            String s = customer.getStatus();
            if (s == null) {
                this.status = "N/A";
            } else if ("Connected".equalsIgnoreCase(s) || "0".equals(s)) {
                this.status = "Connected";
            } else if ("Disconnected".equalsIgnoreCase(s) || "1".equals(s)) {
                this.status = "Disconnected";
            } else {
                try {
                    int val = Integer.parseInt(s);
                    this.status = (val == 0 ? "Connected" : val == 1 ? "Disconnected" : "Unknown");
                } catch (Exception e) {
                    this.status = s;
                }
            }
            this.loadYear = customer.getLoadYear() != null ? customer.getLoadYear() : "";
        }
    }

    public CustomersAdapter(Context mainContext, List<SpotLoad.Output.CustomerData> customerDataList, String deviceNumber, String networkId, boolean isSxstMode, String sxstId) {
        this.mainContext = mainContext;
        this.prefManager = new PrefManager(mainContext);
        this.deviceNumber = deviceNumber;
        this.networkId = networkId;
        this.customerDataList = customerDataList;
        this.isSxstMode = isSxstMode;
        this.sxstId = sxstId;
        this.customerCommonDataMap = new HashMap<>();
        this.customerChildMap = new HashMap<>();
        this.selectedCustomerMap = new HashMap<>();


        for (SpotLoad.Output.CustomerData customer : customerDataList) {
            if (customer != null) {
                String customerKey = customer.getCustomerNumber() != null ? customer.getCustomerNumber() : String.valueOf(System.currentTimeMillis());
                customerCommonDataMap.putIfAbsent(customerKey, new CustomerCommonData(customer));
                customerChildMap.put(customerKey, childIItems(customer));
                selectedCustomerMap.put(customerKey, false);
            }
        }
    }

    public void setCallback(OnCustomer callback) {
        this.onCustomers = callback;
    }

    public void validateAndCollect() {
        for (int i = 0; i < customerDataList.size(); i++) {
            SpotLoad.Output.CustomerData data = customerDataList.get(i);

            if (data.getCustomerNumber() == null ||
                    data.getCustomerNumber().trim().isEmpty()) {

                if (onCustomers != null) {
                    onCustomers.onError("Consumer name missing at row " + (i + 1));
                }
                return;
            }
        }

        if (onCustomers != null) {
            onCustomers.onSuccess(new ArrayList<>(customerDataList));
        }
    }

    @NonNull
    @Override
    public ParentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        CustomersLayoutBinding binding = CustomersLayoutBinding.inflate(layoutInflater, parent, false);
        return new ParentViewHolder(binding, customerCommonDataMap, customerChildMap, selectedCustomerMap);
    }

    @Override
    public void onBindViewHolder(@NonNull ParentViewHolder holder, int position) {
        SpotLoad.Output.CustomerData customer = customerDataList.get(position);
        holder.bindView(customer, isSxstMode, prefManager);
    }

    @Override
    public int getItemCount() {
        return customerDataList.size();
    }

    public boolean addCustomer() {
        if (customerDataList == null || customerDataList.isEmpty()) {
            return false;
        }

        SpotLoad.Output.CustomerData template = customerDataList.get(customerDataList.size() - 1);
        SpotLoad.Output output = null;
        try {
            Field field = template.getClass().getDeclaredField("this$0");
            field.setAccessible(true);
            Object outer = field.get(template);
            if (outer instanceof SpotLoad.Output) {
                output = (SpotLoad.Output) outer;
            }
        } catch (Exception ignored) {
        }
        if (output == null) {
            output = new SpotLoad().new Output();
        }

        SpotLoad.Output.CustomerData newCustomer = output.new CustomerData();
        Random random = new Random();
        String value;
        boolean exists;
        do {
            value = String.valueOf(random.nextInt(9000) + 1000);
            exists = false;
            for (int i = 0; i < customerDataList.size(); i++) {
                SpotLoad.Output.CustomerData data = customerDataList.get(i);
                if (data != null && value.equals(data.getCustomerNumber())) {
                    exists = true;
                    break;
                }
            }
        } while (exists);
        newCustomer.setCustomerNumber(value);
        newCustomer.setConsumerClassId(template.getConsumerClassId() != null ? template.getConsumerClassId() : "");
        newCustomer.setStatus((template.getStatus() != null ? template.getStatus() : "0"));
        newCustomer.setLoadYear(template.getLoadYear() != null ? template.getLoadYear() : "");
        newCustomer.setNormalPriority(template.getNormalPriority());
        newCustomer.setEmergencyPriority(template.getEmergencyPriority());
        newCustomer.setLockDuringLoadAllocation(template.getLockDuringLoadAllocation());

        SpotLoad.Output.Phase phase = output.new Phase();
        if (template.getPhase() != null) {
            phase.set1(template.getPhase().get1() != null ? template.getPhase().get1() : 0);
            phase.set2(template.getPhase().get2() != null ? template.getPhase().get2() : 0);
            phase.set3(template.getPhase().get3() != null ? template.getPhase().get3() : 0);
            phase.set7(template.getPhase().get7() != null ? template.getPhase().get7() : 0);
        } else {
            phase.set1(0);
            phase.set2(0);
            phase.set3(0);
            phase.set7(0);
        }
        newCustomer.setPhase(phase);

        SpotLoad.Output.CustomerData.ActualKW actualKW = newCustomer.new ActualKW();
        actualKW.set1("00");
        actualKW.set2("00");
        actualKW.set3("00");
        actualKW.set7("00");
        newCustomer.setActualKW(actualKW);

        SpotLoad.Output.CustomerData.PowerFactor powerFactor = newCustomer.new PowerFactor();
        powerFactor.set1("00");
        powerFactor.set2("00");
        powerFactor.set3("00");
        powerFactor.set7("00");
        newCustomer.setPowerFactor(powerFactor);

        SpotLoad.Output.CustomerData.ConnectedKVA connectedKVA = newCustomer.new ConnectedKVA();
        connectedKVA.set1("00");
        connectedKVA.set2("00");
        connectedKVA.set3("00");
        connectedKVA.set7("00");
        newCustomer.setConnectedKVA(connectedKVA);

        SpotLoad.Output.CustomerData.KWH kwh = newCustomer.new KWH();
        kwh.set1("00");
        kwh.set2("00");
        kwh.set3("00");
        kwh.set7("00");
        newCustomer.setKWH(kwh);

        SpotLoad.Output.CustomerData.CustomerCount customerCount = newCustomer.new CustomerCount();
        customerCount.set1("01");
        customerCount.set2("01");
        customerCount.set3("01");
        customerCount.set7("01");
        newCustomer.setCustomerCount(customerCount);

        customerDataList.add(newCustomer);

        String customerKey = newCustomer.getCustomerNumber();
        customerCommonDataMap.putIfAbsent(customerKey, new CustomerCommonData(newCustomer));
        customerChildMap.put(customerKey, childIItems(newCustomer));
        selectedCustomerMap.put(customerKey, false);
        notifyItemInserted(customerDataList.size() - 1);
        return true;
    }

    public boolean removeCustomer() {
        if (customerDataList == null || customerDataList.size() <= 1) {
            return false;
        }
        List<String> selectedKeys = new ArrayList<>();
        for (Map.Entry<String, java.lang.Boolean> entry : selectedCustomerMap.entrySet()) {
            if (java.lang.Boolean.TRUE.equals(entry.getValue())) {
                selectedKeys.add(entry.getKey());
            }
        }

        if (selectedKeys.isEmpty()) {
            Toast.makeText(mainContext, "Please select at least one customer", Toast.LENGTH_SHORT).show();
            return true;
        }
        if (selectedKeys.size() >= customerDataList.size()) {
            Toast.makeText(mainContext, "At least one customer is required", Toast.LENGTH_SHORT).show();
            return true;
        }
        ProgressDialog progressDialog = new ProgressDialog(mainContext);
        progressDialog.setTitle("Please Wait");
        progressDialog.setMessage("Deleting data...");
        progressDialog.setCancelable(false);
        progressDialog.show();
        for (String customerKey : selectedKeys) {
            int removeIndex = -1;
            for (int i = 0; i < customerDataList.size(); i++) {
                SpotLoad.Output.CustomerData data = customerDataList.get(i);
                if (data != null && customerKey.equals(data.getCustomerNumber())) {
                    removeIndex = i;
                    break;
                }
            }
            if (removeIndex != -1) {
                if (isSxstMode) {
                    JsonObject jsonObject = new JsonObject();
                    jsonObject.addProperty("CustomerNumber", customerKey);
                    jsonObject.addProperty("CYMDBNET", prefManager.getDBName());
                    jsonObject.addProperty("DeviceNumber", Integer.parseInt(deviceNumber));
                    jsonObject.addProperty("NetworkId", networkId);
                    jsonObject.addProperty("id", sxstId);
                    ApiInterface apiInterface = RetrofitClient.getClient(mainContext).create(ApiInterface.class);
                    Call<DeleteFeature> call = apiInterface.deleteSXSTDevice(jsonObject);
                    final int index = removeIndex;
                    call.enqueue(new Callback() {
                        @SuppressLint("NotifyDataSetChanged")
                        @Override
                        public void onResponse(@NonNull Call call, @NonNull Response response) {
                            if (response.code() == 200) {
                                progressDialog.dismiss();
                                if (index < customerDataList.size()) {
                                    customerDataList.remove(index);
                                    customerCommonDataMap.remove(customerKey);
                                    customerChildMap.remove(customerKey);
                                    selectedCustomerMap.remove(customerKey);
                                    notifyDataSetChanged();
                                }
                                return;
                            }
                            Toast.makeText(mainContext, "Unable to delete customer (" + response.code() + ")", Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onFailure(@NonNull Call call, @NonNull Throwable t) {
                            progressDialog.dismiss();
                            Log.d("DeleteFeature", "failure=" + t.getLocalizedMessage(), t);
                            Toast.makeText(mainContext, t.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                } else {
                    JsonObject jsonObject = new JsonObject();
                    jsonObject.addProperty("CustomerNumber", customerKey);
                    jsonObject.addProperty("DeviceNumber", deviceNumber);
                    jsonObject.addProperty("NetworkId", networkId);
                    ApiInterface apiInterface = RetrofitClient.getClient(mainContext).create(ApiInterface.class);
                    Call<DeleteModel> call = apiInterface.DeleteFeatures(jsonObject);
                    final int index = removeIndex;
                    call.enqueue(new Callback() {
                        @SuppressLint("NotifyDataSetChanged")
                        @Override
                        public void onResponse(@NonNull Call call, @NonNull Response response) {
                            if (response.code() == 200) {
                                progressDialog.dismiss();
                                if (index < customerDataList.size()) {
                                    customerDataList.remove(index);
                                    customerCommonDataMap.remove(customerKey);
                                    customerChildMap.remove(customerKey);
                                    selectedCustomerMap.remove(customerKey);
                                    notifyDataSetChanged();
                                }
                                return;
                            }
                            Toast.makeText(mainContext, "Unable to delete customer (" + response.code() + ")", Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onFailure(@NonNull Call call, @NonNull Throwable t) {
                            progressDialog.dismiss();
                            Log.d("DeleteFeature", "failure=" + t.getLocalizedMessage(), t);
                            Toast.makeText(mainContext, t.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                }

            }
        }
        return true;
    }

    private List<DisplayItem> childIItems(SpotLoad.Output.CustomerData customer) {
        List<DisplayItem> childItems = new ArrayList<>();
        if (customer.getPhase() != null) {
            boolean isPhaseA = customer.getPhase().get1() != null && customer.getPhase().get1() != 0;
            boolean isPhaseB = customer.getPhase().get2() != null && customer.getPhase().get2() != 0;
            boolean isPhaseC = customer.getPhase().get3() != null && customer.getPhase().get3() != 0;
            boolean isPhaseABC = customer.getPhase().get7() != null && customer.getPhase().get7() != 0;

            if (isPhaseABC) {
                childItems.add(new DisplayItem(customer, 7));
            } else {
                if (isPhaseA) childItems.add(new DisplayItem(customer, 1));
                if (isPhaseB) childItems.add(new DisplayItem(customer, 2));
                if (isPhaseC) childItems.add(new DisplayItem(customer, 3));
            }
        } else {
            childItems.add(new DisplayItem(customer, -1));
        }
        return childItems;
    }

    public static class ParentViewHolder extends RecyclerView.ViewHolder {
        private final CustomersLayoutBinding binding;
        private final Map<String, CustomerCommonData> customerCommonDataMap;
        private final Map<String, List<DisplayItem>> customerChildMap;
        private final Map<String, java.lang.Boolean> selectedCustomerMap;

        public ParentViewHolder(@NonNull CustomersLayoutBinding binding,
                                Map<String, CustomerCommonData> customerCommonDataMap,
                                Map<String, List<DisplayItem>> customerChildMap,
                                Map<String, java.lang.Boolean> selectedCustomerMap) {
            super(binding.getRoot());
            this.binding = binding;
            this.customerCommonDataMap = customerCommonDataMap;
            this.customerChildMap = customerChildMap;
            this.selectedCustomerMap = selectedCustomerMap;
        }

        @SuppressLint("SetTextI18n")
        public void bindView(SpotLoad.Output.CustomerData customer, boolean isSxstMode, PrefManager prefManager) {
            String customerKey = customer.getCustomerNumber() != null ? customer.getCustomerNumber() : String.valueOf(System.currentTimeMillis());
            CustomerCommonData commonData = customerCommonDataMap.get(customerKey);

            if (commonData != null) {
                binding.customerNumber.setText(commonData.customerNumber);
                binding.CType.setText(commonData.consumerClassId);
                binding.status.setText(commonData.status);
                binding.year.setText(commonData.loadYear);

                if (isSxstMode) {
                    binding.CType.setOnClickListener(v -> {
                        List<String> classes = prefManager.getConsumerClasses();
                        if (classes != null && !classes.isEmpty()) {
                            String[] items = classes.toArray(new String[0]);
                            new AlertDialog.Builder(v.getContext())
                                    .setTitle("Select Customer Type")
                                    .setItems(items, (dialog, which) -> {
                                        String selected = items[which];
                                        binding.CType.setText(selected);
                                        commonData.consumerClassId = selected;
                                        customer.setConsumerClassId(selected);
                                    })
                                    .show();
                        } else {
                            Toast.makeText(v.getContext(), "No customer types available from server", Toast.LENGTH_SHORT).show();
                        }
                    });

                    binding.status.setOnClickListener(v -> {
                        String[] items = {"Connected", "Disconnected"};
                        new AlertDialog.Builder(v.getContext())
                                .setTitle("Select Status")
                                .setItems(items, (dialog, which) -> {
                                    String selected = items[which];
                                    binding.status.setText(selected);
                                    commonData.status = selected;
                                    customer.setStatus(which == 0 ? "0" : "1");
                                })
                                .show();
                    });

                    binding.year.setOnClickListener(v -> {
                        EditText input = new EditText(v.getContext());
                        input.setInputType(InputType.TYPE_CLASS_NUMBER);
                        input.setText(commonData.loadYear);
                        new AlertDialog.Builder(v.getContext())
                                .setTitle("Enter Year")
                                .setView(input)
                                .setPositiveButton("OK", (dialog, which) -> {
                                    String value = input.getText().toString().trim();
                                    binding.year.setText(value);
                                    commonData.loadYear = value;
                                    customer.setLoadYear(value);
                                })
                                .setNegativeButton("Cancel", null)
                                .show();
                    });

                    binding.customerNumber.setOnClickListener(v -> {
                        EditText input = new EditText(v.getContext());
                        input.setText(commonData.customerNumber);
                        new AlertDialog.Builder(v.getContext())
                                .setTitle("Enter Customer Number")
                                .setView(input)
                                .setPositiveButton("OK", (dialog, which) -> {
                                    String value = input.getText().toString().trim();
                                    if (!value.isEmpty()) {
                                        binding.customerNumber.setText(value);
                                        commonData.customerNumber = value;
                                        customer.setCustomerNumber(value);
                                    }
                                })
                                .setNegativeButton("Cancel", null)
                                .show();
                    });
                }
            }

            binding.childTable.removeAllViews();

            List<DisplayItem> childItems = customerChildMap.get(customerKey);
            if (childItems != null) {
                for (DisplayItem displayItem : childItems) {
                    ChildRowLayoutBinding childBinding = ChildRowLayoutBinding.inflate(
                            LayoutInflater.from(binding.getRoot().getContext()),
                            binding.childTable,
                            false
                    );
                    bindChildView(childBinding, displayItem);
                    binding.childTable.addView(childBinding.getRoot());
                }
            }

            binding.customerCheckBox.setOnCheckedChangeListener(null);
            binding.customerCheckBox.setChecked(Boolean.TRUE.equals(selectedCustomerMap.get(customerKey)));
            binding.customerCheckBox.setOnCheckedChangeListener((buttonView, isChecked) -> selectedCustomerMap.put(customerKey, isChecked));
        }


        @SuppressLint({"SetTextI18n", "DefaultLocale"})
        private void bindChildView(ChildRowLayoutBinding binding, DisplayItem displayItem) {
            SpotLoad.Output.CustomerData item = displayItem.getCustomerData();
            int phaseValue = displayItem.getPhase();
            binding.aKva.setVisibility(View.GONE);
            binding.actualPF.setVisibility(View.GONE);
            binding.connectedKva.setVisibility(View.GONE);
            binding.kWh.setVisibility(View.GONE);
            binding.Cust.setVisibility(View.GONE);

            switch (phaseValue) {
                case 1:
                    binding.phase.setText("A");
                    if (item.getActualKW() != null && item.getActualKW().get1() != null) {
                        binding.aKva.setText(String.format("%.2f", Float.parseFloat(item.getActualKW().get1())));
                        binding.aKva.addTextChangedListener(new SimpleTextWatcher(
                                text -> item.getActualKW().set1(text)));
                        binding.aKva.setVisibility(View.VISIBLE);
                    }

                    if (item.getPowerFactor() != null && item.getPowerFactor().get1() != null) {
                        binding.actualPF.setText(String.format("%.2f", Float.parseFloat(item.getPowerFactor().get1())));
                        binding.actualPF.addTextChangedListener(new SimpleTextWatcher(
                                text -> item.getPowerFactor().set1(text)));
                        binding.actualPF.setVisibility(View.VISIBLE);
                    }

                    if (item.getConnectedKVA() != null && item.getConnectedKVA().get1() != null) {
                        binding.connectedKva.setText(String.format("%.2f", Float.parseFloat(item.getConnectedKVA().get1())));
                        binding.connectedKva.addTextChangedListener(new SimpleTextWatcher(
                                text -> item.getConnectedKVA().set1(text)));
                        binding.connectedKva.setVisibility(View.VISIBLE);
                    }
                    if (item.getKWH() != null && item.getKWH().get1() != null) {
                        binding.kWh.setText(String.format("%.2f", Float.parseFloat(item.getKWH().get1())));
                        binding.kWh.addTextChangedListener(new SimpleTextWatcher(
                                text -> item.getKWH().set1(text)));
                        binding.kWh.setVisibility(View.VISIBLE);
                    }
                    if (item.getCustomerCount() != null && item.getCustomerCount().get1() != null) {
                        binding.Cust.setText(String.format("%.2f", Float.parseFloat(item.getCustomerCount().get1())));
                        binding.Cust.addTextChangedListener(new SimpleTextWatcher(
                                text -> item.getCustomerCount().set1(text)));
                        binding.Cust.setVisibility(View.VISIBLE);
                    }
                    break;
                case 2:
                    binding.phase.setText("B");
                    if (item.getActualKW() != null && item.getActualKW().get2() != null) {
                        binding.aKva.setText(String.format("%.2f", Float.parseFloat(item.getActualKW().get2())));
                        binding.aKva.addTextChangedListener(new SimpleTextWatcher(
                                text -> item.getActualKW().set2(text)));
                        binding.aKva.setVisibility(View.VISIBLE);
                    }

                    if (item.getPowerFactor() != null && item.getPowerFactor().get2() != null) {
                        binding.actualPF.setText(String.format("%.2f", Float.parseFloat(item.getPowerFactor().get2())));
                        binding.actualPF.addTextChangedListener(new SimpleTextWatcher(
                                text -> item.getPowerFactor().set2(text)));
                        binding.actualPF.setVisibility(View.VISIBLE);
                    }

                    if (item.getConnectedKVA() != null && item.getConnectedKVA().get2() != null) {
                        binding.connectedKva.setText(String.format("%.2f", Float.parseFloat(item.getConnectedKVA().get2())));
                        binding.connectedKva.addTextChangedListener(new SimpleTextWatcher(
                                text -> item.getConnectedKVA().set2(text)));
                        binding.connectedKva.setVisibility(View.VISIBLE);
                    }

                    if (item.getKWH() != null && item.getKWH().get2() != null) {
                        binding.kWh.setText(String.format("%.2f", Float.parseFloat(item.getKWH().get2())));
                        binding.kWh.addTextChangedListener(new SimpleTextWatcher(
                                text -> item.getKWH().set2(text)));
                        binding.kWh.setVisibility(View.VISIBLE);
                    }

                    if (item.getCustomerCount() != null && item.getCustomerCount().get2() != null) {
                        binding.Cust.setText(String.format("%.2f", Float.parseFloat(item.getCustomerCount().get2())));
                        binding.Cust.addTextChangedListener(new SimpleTextWatcher(
                                text -> item.getCustomerCount().set2(text)));
                        binding.Cust.setVisibility(View.VISIBLE);
                    }
                    break;
                case 3:
                    binding.phase.setText("C");
                    if (item.getActualKW() != null && item.getActualKW().get3() != null) {
                        binding.aKva.setText(String.format("%.2f", Float.parseFloat(item.getActualKW().get3())));
                        binding.aKva.addTextChangedListener(new SimpleTextWatcher(
                                text -> item.getActualKW().set3(text)));
                        binding.aKva.setVisibility(View.VISIBLE);
                    }
                    if (item.getPowerFactor() != null && item.getPowerFactor().get3() != null) {
                        binding.actualPF.setText(String.format("%.2f", Float.parseFloat(item.getPowerFactor().get3())));
                        binding.actualPF.addTextChangedListener(new SimpleTextWatcher(
                                text -> item.getPowerFactor().set3(text)));
                        binding.actualPF.setVisibility(View.VISIBLE);
                    }
                    if (item.getConnectedKVA() != null && item.getConnectedKVA().get3() != null) {
                        binding.connectedKva.setText(String.format("%.2f", Float.parseFloat(item.getConnectedKVA().get3())));
                        binding.connectedKva.addTextChangedListener(new SimpleTextWatcher(
                                text -> item.getConnectedKVA().set3(text)));
                        binding.connectedKva.setVisibility(View.VISIBLE);
                    }
                    if (item.getKWH() != null && item.getKWH().get3() != null) {
                        binding.kWh.setText(String.format("%.2f", Float.parseFloat(item.getKWH().get3())));
                        binding.kWh.addTextChangedListener(new SimpleTextWatcher(
                                text -> item.getKWH().set3(text)));
                        binding.kWh.setVisibility(View.VISIBLE);
                    }
                    if (item.getCustomerCount() != null && item.getCustomerCount().get3() != null) {
                        binding.Cust.setText(String.format("%.2f", Float.parseFloat(item.getCustomerCount().get3())));
                        binding.Cust.addTextChangedListener(new SimpleTextWatcher(
                                text -> item.getCustomerCount().set3(text)));
                        binding.Cust.setVisibility(View.VISIBLE);
                    }
                    break;
                case 7:
                    binding.phase.setText("ABC");
                    if (item.getActualKW() != null && item.getActualKW().get7() != null) {
                        binding.aKva.setText(String.format("%.2f", Float.parseFloat(item.getActualKW().get7())));
                        binding.aKva.addTextChangedListener(new SimpleTextWatcher(
                                text -> item.getActualKW().set7(text)));
                        binding.aKva.setVisibility(View.VISIBLE);
                    }
                    if (item.getPowerFactor() != null && item.getPowerFactor().get7() != null) {
                        binding.actualPF.setText(String.format("%.2f", Float.parseFloat(item.getPowerFactor().get7())));
                        binding.actualPF.addTextChangedListener(new SimpleTextWatcher(
                                text -> item.getPowerFactor().set7(text)));
                        binding.actualPF.setVisibility(View.VISIBLE);
                    }
                    if (item.getConnectedKVA() != null && item.getConnectedKVA().get7() != null) {
                        binding.connectedKva.setText(String.format("%.2f", Float.parseFloat(item.getConnectedKVA().get7())));
                        binding.connectedKva.addTextChangedListener(new SimpleTextWatcher(
                                text -> item.getConnectedKVA().set7(text)));
                        binding.connectedKva.setVisibility(View.VISIBLE);
                    }
                    if (item.getKWH() != null && item.getKWH().get7() != null) {
                        binding.kWh.setText(String.format("%.2f", Float.parseFloat(item.getKWH().get7())));
                        binding.kWh.addTextChangedListener(new SimpleTextWatcher(
                                text -> item.getKWH().set7(text)));
                        binding.kWh.setVisibility(View.VISIBLE);
                    }
                    if (item.getCustomerCount() != null && item.getCustomerCount().get7() != null) {
                        binding.Cust.setText(String.format("%.2f", Float.parseFloat(item.getCustomerCount().get7())));
                        binding.Cust.addTextChangedListener(new SimpleTextWatcher(
                                text -> item.getCustomerCount().set7(text)));
                        binding.Cust.setVisibility(View.VISIBLE);
                    }
                    break;
                default:
                    binding.phase.setText("N/A");
                    break;
            }
        }
    }

    static class SimpleTextWatcher implements TextWatcher {
        interface OnChange {
            void onChange(String text);
        }

        private final OnChange listener;

        SimpleTextWatcher(OnChange listener) {
            this.listener = listener;
        }

        @Override
        public void beforeTextChanged(CharSequence s, int a, int b, int c) {
        }

        @Override
        public void afterTextChanged(Editable s) {
        }

        @Override
        public void onTextChanged(CharSequence s, int a, int b, int c) {
            listener.onChange(s.toString());
        }
    }
}