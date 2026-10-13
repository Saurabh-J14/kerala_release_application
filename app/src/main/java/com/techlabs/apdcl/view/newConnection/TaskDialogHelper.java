package com.techlabs.apdcl.view.newConnection;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.text.Editable;
import android.text.Html;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayout;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.Args;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.databinding.DialogSelectTaskBinding;
import com.techlabs.apdcl.databinding.ItemMeasurementStructureRowBinding;
import com.techlabs.apdcl.models.sxst.StructureListModel;
import com.techlabs.apdcl.models.sxst.TaskListModel;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TaskDialogHelper {

    private TaskDialogHelper() {
    }

    public static void showTaskDialog(Context context, PrefManager prefManager, String deviceTypeLabel) {
        DialogSelectTaskBinding taskBinding = DialogSelectTaskBinding.inflate(LayoutInflater.from(context));

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setView(taskBinding.getRoot())
                .setCancelable(true)
                .create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        taskBinding.taskDialogTitleTv.setText(context.getString(R.string.select_task) + "-" + deviceTypeLabel);
        taskBinding.appIdTv.setText(prefManager.getApplicationID());

        taskBinding.closeTaskDialogIcon.setOnClickListener(v -> dialog.dismiss());
        taskBinding.closeTaskDialogBtn.setOnClickListener(v -> dialog.dismiss());

        List<TaskListModel.Task> fetchedTasks = new ArrayList<>();
        List<StructureListModel.Structure> structures = new ArrayList<>();
        List<StructureListModel.Structure> shownStructures = new ArrayList<>();
        List<String> shownStructureNames = new ArrayList<>();
        List<StructureListModel.Structure> selectedStructures = new ArrayList<>();
        LayoutInflater inflater = LayoutInflater.from(context);

        ArrayAdapter<String> structureAdapter = new ArrayAdapter<>(context, android.R.layout.simple_list_item_multiple_choice, shownStructureNames);
        taskBinding.structureListView.setAdapter(structureAdapter);
        taskBinding.structureListView.setEmptyView(taskBinding.noStructuresTv);

        taskBinding.taskTabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                boolean isStructureTab = tab.getPosition() == 1;
                taskBinding.taskTabContent.setVisibility(isStructureTab ? View.GONE : View.VISIBLE);
                taskBinding.structureTabContent.setVisibility(isStructureTab ? View.VISIBLE : View.GONE);

                String selectedTask = taskBinding.newTaskNameEdt.getText() != null
                        ? taskBinding.newTaskNameEdt.getText().toString().trim() : "";
                // Structure list is loaded for the selected task, reload only when the task changes
                if (!isStructureTab || selectedTask.equals(taskBinding.structureListView.getTag())) {
                    return;
                }
                String selectedTaskId = null;
                for (TaskListModel.Task task : fetchedTasks) {
                    if (task.getTaskName() != null && task.getTaskName().equalsIgnoreCase(selectedTask)) {
                        selectedTaskId = task.getTaskId();
                        break;
                    }
                }

                taskBinding.structureListView.setTag(selectedTask);
                structures.clear();
                selectedStructures.clear();
                taskBinding.selectedStructuresContainer.removeAllViews();
                taskBinding.selectedCountTv.setText("0 selected");
                taskBinding.structureSearchEdt.setText("");
                if (selectedTaskId == null) {
                    taskBinding.noStructuresTv.setText("Please select task first");
                    return;
                }
                taskBinding.noStructuresTv.setText("Loading structures...");

                JsonObject structureObject = new JsonObject();
                structureObject.addProperty("type", "structure");
                structureObject.addProperty("task_id", selectedTaskId);
                ApiInterface apiInterface = RetrofitClient.getClient(context).create(ApiInterface.class);
                apiInterface.getStructureList(structureObject).enqueue(new Callback<StructureListModel>() {
                    @Override
                    public void onResponse(@NonNull Call<StructureListModel> call, @NonNull Response<StructureListModel> response) {
                        if (!dialog.isShowing() || !selectedTask.equals(taskBinding.structureListView.getTag())) return;
                        if (response.code() == 200 && response.body() != null && response.body().getOutput() != null) {
                            structures.addAll(response.body().getOutput());
                        }
                        taskBinding.noStructuresTv.setText("No structures found");
                        taskBinding.structureSearchEdt.setText("");
                    }

                    @Override
                    public void onFailure(@NonNull Call<StructureListModel> call, @NonNull Throwable t) {
                        if (!dialog.isShowing() || !selectedTask.equals(taskBinding.structureListView.getTag())) return;
                        taskBinding.noStructuresTv.setText("No structures found");
                        Snackbar.make(taskBinding.getRoot(), context.getString(R.string.error_msg), Snackbar.LENGTH_LONG).show();
                    }
                });
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });

        taskBinding.structureSearchEdt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                String query = s.toString().trim().toLowerCase(Locale.US);
                shownStructures.clear();
                shownStructureNames.clear();
                for (StructureListModel.Structure structure : structures) {
                    if (structure.getStructureName() != null && structure.getStructureName().toLowerCase(Locale.US).contains(query)) {
                        shownStructures.add(structure);
                        shownStructureNames.add(structure.getStructureName());
                    }
                }
                structureAdapter.notifyDataSetChanged();
                taskBinding.structureListView.clearChoices();
                for (int i = 0; i < shownStructures.size(); i++) {
                    if (selectedStructures.contains(shownStructures.get(i))) {
                        taskBinding.structureListView.setItemChecked(i, true);
                    }
                }
            }
        });

        taskBinding.structureListView.setOnItemClickListener((parent, view, position, id) -> {
            StructureListModel.Structure structure = shownStructures.get(position);
            LinearLayout selectedContainer = taskBinding.selectedStructuresContainer;
            if (taskBinding.structureListView.isItemChecked(position)) {
                selectedStructures.add(structure);
                ItemMeasurementStructureRowBinding rowBinding = ItemMeasurementStructureRowBinding.inflate(inflater, selectedContainer, false);
                rowBinding.structureNameTv.setText(structure.getStructureName());
                rowBinding.structureUomTv.setText(structure.getStructureUom() != null ? structure.getStructureUom().toUpperCase(Locale.US) : "");
                rowBinding.qtyEdt.setText(String.valueOf(structure.getQty()));
                rowBinding.qtyEdt.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                    }

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                    }

                    @Override
                    public void afterTextChanged(Editable s) {
                        structure.setQty(s.toString().isEmpty() ? 0 : Integer.parseInt(s.toString()));
                    }
                });
                rowBinding.qtyMinusBtn.setOnClickListener(x -> rowBinding.qtyEdt.setText(String.valueOf(Math.max(1, structure.getQty() - 1))));
                rowBinding.qtyPlusBtn.setOnClickListener(x -> rowBinding.qtyEdt.setText(String.valueOf(structure.getQty() + 1)));
                // Remove goes through the list item so the list check and the row stay in sync
                rowBinding.removeStructureBtn.setOnClickListener(x -> {
                    if (!shownStructures.contains(structure)) {
                        taskBinding.structureSearchEdt.setText("");
                    }
                    int shownPosition = shownStructures.indexOf(structure);
                    taskBinding.structureListView.performItemClick(null, shownPosition, shownPosition);
                });
                rowBinding.getRoot().setTag(structure);
                selectedContainer.addView(rowBinding.getRoot());
            } else {
                selectedStructures.remove(structure);
                selectedContainer.removeView(selectedContainer.findViewWithTag(structure));
            }
            for (int i = 0; i < selectedContainer.getChildCount(); i++) {
                ItemMeasurementStructureRowBinding.bind(selectedContainer.getChildAt(i)).structureIndexTv.setText(String.valueOf(i + 1));
            }
            taskBinding.selectedCountTv.setText(selectedStructures.size() + " selected");
        });

        taskBinding.okTaskBtn.setOnClickListener(v -> {
            String selectedTask = taskBinding.newTaskNameEdt.getText() != null
                    ? taskBinding.newTaskNameEdt.getText().toString().trim() : "";
            if (selectedTask.isEmpty()) {
                taskBinding.taskTabLayout.selectTab(taskBinding.taskTabLayout.getTabAt(0));
                taskBinding.newTaskNameEdt.setError(Html.fromHtml("<font color='red'>Please Select Task</font>"));
                return;
            }
            // Selected structures are passed only when they were picked for the selected task
            JsonArray structuresArray = new JsonArray();
            if (selectedTask.equals(taskBinding.structureListView.getTag())) {
                for (StructureListModel.Structure s : selectedStructures) {
                    if (s.getQty() <= 0) {
                        taskBinding.taskTabLayout.selectTab(taskBinding.taskTabLayout.getTabAt(1));
                        Snackbar.make(taskBinding.getRoot(), "Enter quantity for " + s.getStructureName(), Snackbar.LENGTH_SHORT).show();
                        return;
                    }
                    JsonObject structureJson = new JsonObject();
                    structureJson.addProperty("structure_name", s.getStructureName());
                    structureJson.addProperty("structure_code", Integer.parseInt(s.getStructureCode()));
                    structureJson.addProperty("structure_quantity", s.getQty());
                    structureJson.addProperty("structure_unit", s.getStructureUom());
                    structuresArray.add(structureJson);
                }
            }
            Args.setNSCSelectedTaskName(selectedTask);
            Args.setNSCSelectedStructures(deviceTypeLabel, structuresArray);
            for (TaskListModel.Task task : fetchedTasks) {
                if (task.getTaskName() != null && task.getTaskName().equalsIgnoreCase(selectedTask)) {
                    prefManager.setStructureTaskId(task.getTaskId());
                    break;
                }
            }
            dialog.dismiss();
        });

        taskBinding.taskShimmerLayout.startShimmer();

        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("type", "task");
        ApiInterface apiInterface = RetrofitClient.getClient(context).create(ApiInterface.class);
        apiInterface.getTaskList(jsonObject).enqueue(new Callback<TaskListModel>() {
            @Override
            public void onResponse(@NonNull Call<TaskListModel> call, @NonNull Response<TaskListModel> response) {
                if (!dialog.isShowing()) return;
                taskBinding.taskShimmerLayout.stopShimmer();
                taskBinding.taskShimmerLayout.setVisibility(View.GONE);
                taskBinding.taskContentLayout.setVisibility(View.VISIBLE);

                List<String> taskNames = new ArrayList<>();
                if (response.code() == 200 && response.body() != null && response.body().getOutput() != null) {
                    fetchedTasks.addAll(response.body().getOutput());
                    for (TaskListModel.Task task : fetchedTasks) {
                        if (task.getTaskName() != null) {
                            taskNames.add(task.getTaskName());
                        }
                    }
                }

                ArrayAdapter<String> taskAdapter = new ArrayAdapter<>(context, R.layout.custom_spinner, taskNames);
                taskBinding.newTaskNameEdt.setAdapter(taskAdapter);
                taskBinding.newTaskNameEdt.setThreshold(0);
                int maxDropDownHeightPx = (int) (280 * context.getResources().getDisplayMetrics().density);
                taskBinding.newTaskNameEdt.setDropDownHeight(maxDropDownHeightPx);
                taskBinding.newTaskNameEdt.setOnClickListener(v -> taskBinding.newTaskNameEdt.showDropDown());

                if (!taskNames.isEmpty()) {
                    taskBinding.newTaskNameEdt.setText(taskNames.get(0), false);
                }
            }

            @Override
            public void onFailure(@NonNull Call<TaskListModel> call, @NonNull Throwable t) {
                if (!dialog.isShowing()) return;
                taskBinding.taskShimmerLayout.stopShimmer();
                taskBinding.taskShimmerLayout.setVisibility(View.GONE);
                taskBinding.taskContentLayout.setVisibility(View.VISIBLE);
                Snackbar.make(taskBinding.getRoot(), context.getString(R.string.error_msg), Snackbar.LENGTH_LONG).show();
            }
        });

        dialog.show();
    }
}
