package com.techlabs.apdcl.adapters;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.databinding.DialogMeasurementDevicesBinding;
import com.techlabs.apdcl.databinding.ItemMeasurementDeviceRowBinding;
import com.techlabs.apdcl.databinding.ItemTaskUsageRowBinding;
import com.techlabs.apdcl.databinding.ItemWorkMeasurementBinding;
import com.techlabs.apdcl.models.measurement.WorkMeasurementListModel;
import com.techlabs.apdcl.models.sxst.SamagraListModel;
import com.techlabs.apdcl.models.sxst.StructureListModel;
import com.techlabs.apdcl.models.sxst.TaskListModel;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;
import com.techlabs.apdcl.view.activity.MapActivity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class WorkMeasurementAdapter extends RecyclerView.Adapter<WorkMeasurementAdapter.ViewHolder> {

    private final Context context;
    private final String workId;
    private final WorkMeasurementListModel.Samagra samagra;
    private final List<ScenarioRow> items;
    private final List<ScenarioRow> originalItems;
    private final Set<Integer> expandedPositions = new HashSet<>();

    private static class ScenarioRow {
        final String filename;
        boolean finalized;
        final LinkedHashSet<String> taskNames = new LinkedHashSet<>();
        final LinkedHashMap<String, List<String>> usedTasks = new LinkedHashMap<>();

        ScenarioRow(String filename) {
            this.filename = filename;
        }
    }

    public WorkMeasurementAdapter(Context context, WorkMeasurementListModel.Output output, String workId) {
        this.context = context;
        this.workId = workId;
        List<WorkMeasurementListModel.Samagra> samagraList = output.getSamagra();
        this.samagra = samagraList != null && !samagraList.isEmpty() ? samagraList.get(0) : null;

        LinkedHashMap<String, ScenarioRow> rowsByFilename = new LinkedHashMap<>();
        List<SamagraListModel.Scenario> scenarios = output.getScenario() != null ? output.getScenario() : new ArrayList<>();
        for (SamagraListModel.Scenario scenario : scenarios) {
            if (scenario.getFilename() == null) continue;
            ScenarioRow row = rowsByFilename.computeIfAbsent(scenario.getFilename(), ScenarioRow::new);
            if ("Done".equalsIgnoreCase(scenario.getFinalizeStatus())) {
                row.finalized = true;
            }
            String taskName = scenario.getTaskUpdatedName() != null ? scenario.getTaskUpdatedName().trim() : "";
            if ("used".equalsIgnoreCase(scenario.getTaskStatus()) && !taskName.isEmpty() && !taskName.equalsIgnoreCase(row.filename)) {
                row.usedTasks.putIfAbsent(taskName, scenario.getDeviceNumbers() != null ? scenario.getDeviceNumbers() : new ArrayList<>());
            }
        }

        // Task list per scenario = default tasks + tasks mapped to the scenario + tasks already used in it
        for (ScenarioRow row : rowsByFilename.values()) {
            if (output.getDefaultTask() != null) {
                for (WorkMeasurementListModel.DefaultTask task : output.getDefaultTask()) {
                    if (task.getTaskName() != null) row.taskNames.add(task.getTaskName().trim());
                }
            }
            if (output.getTasks() != null) {
                for (WorkMeasurementListModel.Task task : output.getTasks()) {
                    if (task.getTaskName() != null && task.getScenarios() != null && task.getScenarios().contains(row.filename)
                            && !task.getTaskName().trim().equalsIgnoreCase(row.filename)) {
                        row.taskNames.add(task.getTaskName().trim());
                    }
                }
            }
            row.taskNames.addAll(row.usedTasks.keySet());
        }

        this.items = new ArrayList<>(rowsByFilename.values());
        this.originalItems = new ArrayList<>(rowsByFilename.values());
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemWorkMeasurementBinding binding = ItemWorkMeasurementBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(items.get(position), expandedPositions.contains(position), position);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    @SuppressLint("NotifyDataSetChanged")
    public void filter(String query) {
        items.clear();
        if (query == null || query.trim().isEmpty()) {
            items.addAll(originalItems);
        } else {
            String lower = query.trim().toLowerCase(Locale.US);
            for (ScenarioRow item : originalItems) {
                if (item.filename.toLowerCase(Locale.US).contains(lower)) {
                    items.add(item);
                }
            }
        }
        expandedPositions.clear();
        notifyDataSetChanged();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemWorkMeasurementBinding binding;

        ViewHolder(ItemWorkMeasurementBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        @SuppressLint("SetTextI18n")
        void bind(ScenarioRow item, boolean expanded, int position) {
            boolean hasUsedTasks = !item.usedTasks.isEmpty();
            binding.fileNameTv.setText(item.filename);
            binding.usedBadgeTv.setText(item.usedTasks.size() + "/" + item.taskNames.size() + " used");
            binding.usedBadgeTv.setBackgroundTintList(ColorStateList.valueOf(context.getColor(hasUsedTasks ? R.color.task_update_material : R.color.nav_sec_feeder_tile)));
            binding.usedBadgeTv.setTextColor(context.getColor(hasUsedTasks ? R.color.white : R.color.black));
            binding.finalizedBadgeTv.setVisibility(item.finalized ? View.VISIBLE : View.GONE);
            binding.expandIcon.setImageResource(expanded ? R.drawable.down_arrow : R.drawable.right_arrow);
            binding.getRoot().setStrokeColor(context.getColor(expanded ? R.color.blue : R.color.nav_group_stroke_active));
            binding.taskSectionContainer.setVisibility(expanded ? View.VISIBLE : View.GONE);

            if (expanded) {
                binding.taskRowsContainer.removeAllViews();
                binding.noTasksTv.setVisibility(item.taskNames.isEmpty() ? View.VISIBLE : View.GONE);
                LayoutInflater inflater = LayoutInflater.from(context);
                for (String taskName : item.taskNames) {
                    ItemTaskUsageRowBinding rowBinding = ItemTaskUsageRowBinding.inflate(inflater, binding.taskRowsContainer, false);
                    rowBinding.taskNameRowTv.setText(taskName);
                    List<String> devices = item.usedTasks.get(taskName);
                    if (devices == null) {
                        rowBinding.usageBadgeTv.setText("—");
                        rowBinding.usageBadgeTv.setBackground(null);
                        rowBinding.usageBadgeTv.setTextColor(context.getColor(R.color.black));
                    } else {
                        rowBinding.usageBadgeTv.setText(context.getString(R.string.task_usage_count, devices.size()));
                        rowBinding.usageBadgeTv.setOnClickListener(v -> showDeviceListDialog(taskName, devices, item.filename));
                    }
                    binding.taskRowsContainer.addView(rowBinding.getRoot());
                }
            }

            binding.foldedLayout.setOnClickListener(v -> {
                if (expandedPositions.contains(position)) {
                    expandedPositions.remove(position);
                } else {
                    expandedPositions.add(position);
                }
                notifyItemChanged(position);
            });

            binding.loadStudyBtn.setOnClickListener(v -> {
                Intent intent = new Intent(context, MapActivity.class);
                intent.putExtra("Type", "LoadEdit");
                intent.putExtra("WorkId", workId);
                intent.putExtra("FileName", item.filename);
                if (samagra != null) {
                    intent.putExtra("feeder_id", samagra.getFeederId());
                    intent.putExtra("dtr_id", samagra.getDtrId());
                }
                context.startActivity(intent);
            });
        }

        @SuppressLint("SetTextI18n")
        private void showDeviceListDialog(String taskName, List<String> devices, String filename) {
            DialogMeasurementDevicesBinding dialogBinding = DialogMeasurementDevicesBinding.inflate(LayoutInflater.from(context));
            dialogBinding.taskNameTv.setText(taskName);
            dialogBinding.deviceCountTv.setText(devices.size() + " devices");
            dialogBinding.fileNameTv.setText(filename);
            dialogBinding.noDevicesTv.setVisibility(devices.isEmpty() ? View.VISIBLE : View.GONE);

            List<ItemMeasurementDeviceRowBinding> deviceRows = new ArrayList<>();
            LayoutInflater inflater = LayoutInflater.from(context);
            for (int i = 0; i < devices.size(); i++) {
                String device = devices.get(i);
                ItemMeasurementDeviceRowBinding deviceRowBinding = ItemMeasurementDeviceRowBinding.inflate(inflater, dialogBinding.deviceListContainer, false);
                deviceRowBinding.deviceIndexTv.setText(String.valueOf(i + 1));
                deviceRowBinding.deviceNameTv.setText(device);
                deviceRowBinding.structureBtn.setOnClickListener(v -> getStructureList(taskName, device, filename, dialogBinding));
                //Pending - material and labour measurement APIs
                deviceRowBinding.materialBtn.setOnClickListener(v ->
                        Snackbar.make(dialogBinding.getRoot(), device + " - Material", Snackbar.LENGTH_SHORT).show());
                deviceRowBinding.labourBtn.setOnClickListener(v ->
                        Snackbar.make(dialogBinding.getRoot(), device + " - Labour", Snackbar.LENGTH_SHORT).show());
                dialogBinding.deviceListContainer.addView(deviceRowBinding.getRoot());
                deviceRows.add(deviceRowBinding);
            }

            dialogBinding.deviceSearchEdt.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                    String query = s.toString().trim().toLowerCase(Locale.US);
                    for (ItemMeasurementDeviceRowBinding row : deviceRows) {
                        boolean matches = row.deviceNameTv.getText().toString().toLowerCase(Locale.US).contains(query);
                        row.getRoot().setVisibility(matches ? View.VISIBLE : View.GONE);
                    }
                }
            });

            AlertDialog dialog = new AlertDialog.Builder(context)
                    .setView(dialogBinding.getRoot())
                    .setCancelable(true)
                    .create();
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }
            dialogBinding.closeDialogIcon.setOnClickListener(v -> dialog.dismiss());
            dialogBinding.closeBtn.setOnClickListener(v -> dialog.dismiss());
            dialog.show();
        }

        private void getStructureList(String taskName, String device, String filename, DialogMeasurementDevicesBinding devicesBinding) {
            ApiInterface apiInterface = RetrofitClient.getClient(context).create(ApiInterface.class);
            JsonObject taskJson = new JsonObject();
            taskJson.addProperty("type", "task");
            apiInterface.getTaskList(taskJson).enqueue(new Callback<TaskListModel>() {
                @Override
                public void onResponse(@NonNull Call<TaskListModel> call, @NonNull Response<TaskListModel> response) {
                    if (response.code() != 200 || response.body() == null || response.body().getOutput() == null) {
                        Snackbar.make(devicesBinding.getRoot(), context.getString(R.string.error_msg), Snackbar.LENGTH_SHORT).show();
                        return;
                    }
                    String taskId = null;
                    for (TaskListModel.Task task : response.body().getOutput()) {
                        if (task.getTaskName() != null && task.getTaskName().trim().equalsIgnoreCase(taskName)) {
                            taskId = task.getTaskId();
                            break;
                        }
                    }
                    if (taskId == null) {
                        Snackbar.make(devicesBinding.getRoot(), "Task not found in task master", Snackbar.LENGTH_SHORT).show();
                        return;
                    }
                    String structureTaskId = taskId;
                    JsonObject structureJson = new JsonObject();
                    structureJson.addProperty("type", "structure");
                    structureJson.addProperty("task_id", structureTaskId);
                    apiInterface.getStructureList(structureJson).enqueue(new Callback<StructureListModel>() {
                        @Override
                        public void onResponse(@NonNull Call<StructureListModel> call, @NonNull Response<StructureListModel> response) {
                            if (response.code() != 200 || response.body() == null || response.body().getOutput() == null) {
                                Snackbar.make(devicesBinding.getRoot(), context.getString(R.string.error_msg), Snackbar.LENGTH_SHORT).show();
                                return;
                            }
                            SamagraListAdapter.structureDialog(context, taskName, structureTaskId, device, filename, response.body().getOutput());
                        }

                        @Override
                        public void onFailure(@NonNull Call<StructureListModel> call, @NonNull Throwable t) {
                            Snackbar.make(devicesBinding.getRoot(), context.getString(R.string.error_msg), Snackbar.LENGTH_SHORT).show();
                        }
                    });
                }

                @Override
                public void onFailure(@NonNull Call<TaskListModel> call, @NonNull Throwable t) {
                    Snackbar.make(devicesBinding.getRoot(), context.getString(R.string.error_msg), Snackbar.LENGTH_SHORT).show();
                }
            });
        }
    }
}
