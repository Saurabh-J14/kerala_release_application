package com.techlabs.apdcl.view.newConnection;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.text.Editable;
import android.text.Html;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.Args;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.databinding.DialogSelectTaskBinding;
import com.techlabs.apdcl.databinding.ItemMeasurementStructureRowBinding;
import com.techlabs.apdcl.databinding.LayoutTaskDialogPickerBinding;
import com.techlabs.apdcl.databinding.LayoutTaskDialogTaskPageBinding;
import com.techlabs.apdcl.models.sxst.GetLabourDataModel;
import com.techlabs.apdcl.models.sxst.GetTaskStructureModel;
import com.techlabs.apdcl.models.sxst.LabourListModel;
import com.techlabs.apdcl.models.sxst.LabourMasterModel;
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
        showTaskDialog(context, prefManager, deviceTypeLabel, null);
    }


    public static void showTaskDialog(Context context, PrefManager prefManager, String deviceTypeLabel, @Nullable String deviceNumber) {
        LayoutInflater inflater = LayoutInflater.from(context);
        DialogSelectTaskBinding taskBinding = DialogSelectTaskBinding.inflate(inflater);
        LayoutTaskDialogTaskPageBinding taskPage = LayoutTaskDialogTaskPageBinding.inflate(inflater);
        LayoutTaskDialogPickerBinding structurePicker = LayoutTaskDialogPickerBinding.inflate(inflater);
        LayoutTaskDialogPickerBinding labourPicker = LayoutTaskDialogPickerBinding.inflate(inflater);

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setView(taskBinding.getRoot())
                .setCancelable(true)
                .create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        }

        taskBinding.taskDialogTitleTv.setText(context.getString(R.string.select_task) + "-" + (deviceNumber != null ? deviceNumber : deviceTypeLabel));
        taskPage.appIdTv.setText(prefManager.getApplicationID());

        taskBinding.closeTaskDialogIcon.setOnClickListener(v -> dialog.dismiss());
        taskBinding.closeTaskDialogBtn.setOnClickListener(v -> dialog.dismiss());

        List<TaskListModel.Task> fetchedTasks = new ArrayList<>();
        List<StructureListModel.Structure> structures = new ArrayList<>();
        List<StructureListModel.Structure> shownStructures = new ArrayList<>();
        List<String> shownStructureNames = new ArrayList<>();
        List<StructureListModel.Structure> selectedStructures = new ArrayList<>();
        List<LabourMasterModel.Labour> labours = new ArrayList<>();
        List<LabourMasterModel.Labour> shownLabours = new ArrayList<>();
        List<String> shownLabourNames = new ArrayList<>();
        List<LabourMasterModel.Labour> selectedLabours = new ArrayList<>();
        String[] savedTaskName = {""};
        Runnable selectSavedTask = () -> {
            for (TaskListModel.Task task : fetchedTasks) {
                if (task.getTaskName() != null && task.getTaskName().equalsIgnoreCase(savedTaskName[0])) {
                    taskPage.newTaskNameEdt.setText(task.getTaskName(), false);
                    break;
                }
            }
        };

        ArrayAdapter<String> structureAdapter = new ArrayAdapter<>(context, R.layout.item_task_dialog_option, shownStructureNames);
        structurePicker.optionListView.setAdapter(structureAdapter);
        structurePicker.optionListView.setEmptyView(structurePicker.emptyTv);
        structurePicker.searchEdt.setHint("Search structure by name...");

        ArrayAdapter<String> labourAdapter = new ArrayAdapter<>(context, R.layout.item_task_dialog_option, shownLabourNames);
        labourPicker.optionListView.setAdapter(labourAdapter);
        labourPicker.optionListView.setEmptyView(labourPicker.emptyTv);
        labourPicker.searchEdt.setHint("Search labour by name...");

        View[] pages = {taskPage.getRoot(), structurePicker.getRoot(), labourPicker.getRoot()};
        int[] pageTitles = {R.string.task_label, R.string.task_update_structure, R.string.task_update_labour};
        taskBinding.taskViewPager.setOffscreenPageLimit(pages.length - 1);
        taskBinding.taskViewPager.setAdapter(new RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            @NonNull
            @Override
            public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                View page = pages[viewType];
                page.setLayoutParams(new RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                return new RecyclerView.ViewHolder(page) {
                };
            }

            @Override
            public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            }

            @Override
            public int getItemViewType(int position) {
                return position;
            }

            @Override
            public int getItemCount() {
                return pages.length;
            }
        });
        new TabLayoutMediator(taskBinding.taskTabLayout, taskBinding.taskViewPager, (tab, position) -> tab.setText(pageTitles[position])).attach();
        // Task tab only has Application ID and Task, so the pager wraps it; Structure / Labour keep room for their lists
        float density = context.getResources().getDisplayMetrics().density;
        int dialogWidth = Math.min((int) (336 * density), context.getResources().getDisplayMetrics().widthPixels);
        taskPage.getRoot().measure(View.MeasureSpec.makeMeasureSpec(dialogWidth - (int) (24 * density), View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        int taskPageHeight = taskPage.getRoot().getMeasuredHeight();
        int listPageHeight = (int) (300 * density);
        taskBinding.taskViewPager.getLayoutParams().height = taskPageHeight;
        taskBinding.taskViewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                int pageHeight = position == 0 ? taskPageHeight : listPageHeight;
                taskBinding.taskViewPager.post(() -> {
                    ViewGroup.LayoutParams pagerParams = taskBinding.taskViewPager.getLayoutParams();
                    if (pagerParams.height != pageHeight) {
                        pagerParams.height = pageHeight;
                        taskBinding.taskViewPager.setLayoutParams(pagerParams);
                    }
                });
            }
        });

        taskBinding.taskTabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                int position = tab.getPosition();

                if (position == 1) {
                    String selectedTask = taskPage.newTaskNameEdt.getText() != null
                            ? taskPage.newTaskNameEdt.getText().toString().trim() : "";
                    if (selectedTask.equals(structurePicker.optionListView.getTag())) {
                        return;
                    }
                    String selectedTaskId = null;
                    for (TaskListModel.Task task : fetchedTasks) {
                        if (task.getTaskName() != null && task.getTaskName().equalsIgnoreCase(selectedTask)) {
                            selectedTaskId = task.getTaskId();
                            break;
                        }
                    }

                    structurePicker.optionListView.setTag(selectedTask);
                    structures.clear();
                    selectedStructures.clear();
                    structurePicker.selectedContainer.removeAllViews();
                    structurePicker.selectedCountTv.setText("0 selected");
                    structurePicker.searchEdt.setText("");
                    if (selectedTaskId == null) {
                        structurePicker.emptyTv.setText("Please select task first");
                        return;
                    }
                    structurePicker.emptyTv.setText("Loading structures...");

                    JsonObject structureObject = new JsonObject();
                    structureObject.addProperty("type", "structure");
                    structureObject.addProperty("task_id", selectedTaskId);
                    ApiInterface apiInterface = RetrofitClient.getClient(context).create(ApiInterface.class);
                    apiInterface.getStructureList(structureObject).enqueue(new Callback<StructureListModel>() {
                        @Override
                        public void onResponse(@NonNull Call<StructureListModel> call, @NonNull Response<StructureListModel> response) {
                            if (!dialog.isShowing() || !selectedTask.equals(structurePicker.optionListView.getTag())) return;
                            if (response.code() == 200 && response.body() != null && response.body().getOutput() != null) {
                                structures.addAll(response.body().getOutput());
                            }
                            structurePicker.emptyTv.setText("No structures found");
                            structurePicker.searchEdt.setText("");
                        }

                        @Override
                        public void onFailure(@NonNull Call<StructureListModel> call, @NonNull Throwable t) {
                            if (!dialog.isShowing() || !selectedTask.equals(structurePicker.optionListView.getTag())) return;
                            structurePicker.emptyTv.setText("No structures found");
                            Snackbar.make(taskBinding.getRoot(), context.getString(R.string.error_msg), Snackbar.LENGTH_LONG).show();
                        }
                    });
                } else if (position == 2 && labourPicker.optionListView.getTag() == null) {
                    labourPicker.optionListView.setTag(true);
                    labourPicker.emptyTv.setText("Loading labour...");

                    JsonObject labourObject = new JsonObject();
                    labourObject.addProperty("type", "labour");
                    ApiInterface apiInterface = RetrofitClient.getClient(context).create(ApiInterface.class);
                    apiInterface.getLabourList(labourObject).enqueue(new Callback<LabourListModel>() {
                        @Override
                        public void onResponse(@NonNull Call<LabourListModel> call, @NonNull Response<LabourListModel> response) {
                            if (!dialog.isShowing()) return;
                            if (response.code() == 200 && response.body() != null && response.body().getOutput() != null) {
                                labours.addAll(response.body().getOutput());
                            } else {
                                labourPicker.optionListView.setTag(null);
                            }
                            labourPicker.emptyTv.setText("No labour found");
                            labourPicker.searchEdt.setText("");
                        }

                        @Override
                        public void onFailure(@NonNull Call<LabourListModel> call, @NonNull Throwable t) {
                            if (!dialog.isShowing()) return;
                            labourPicker.optionListView.setTag(null);
                            labourPicker.emptyTv.setText("No labour found");
                            Snackbar.make(taskBinding.getRoot(), context.getString(R.string.error_msg), Snackbar.LENGTH_LONG).show();
                        }
                    });
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });

        structurePicker.searchEdt.addTextChangedListener(new TextWatcher() {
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
                structurePicker.optionListView.clearChoices();
                for (int i = 0; i < shownStructures.size(); i++) {
                    if (selectedStructures.contains(shownStructures.get(i))) {
                        structurePicker.optionListView.setItemChecked(i, true);
                    }
                }
            }
        });

        structurePicker.optionListView.setOnItemClickListener((parent, view, position, id) -> {
            StructureListModel.Structure structure = shownStructures.get(position);
            LinearLayout selectedContainer = structurePicker.selectedContainer;
            if (structurePicker.optionListView.isItemChecked(position)) {
                selectedStructures.add(structure);
                ItemMeasurementStructureRowBinding rowBinding = ItemMeasurementStructureRowBinding.inflate(inflater, selectedContainer, false);
                rowBinding.structureIndexTv.setVisibility(View.GONE);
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
                rowBinding.removeStructureBtn.setOnClickListener(x -> {
                    if (!shownStructures.contains(structure)) {
                        structurePicker.searchEdt.setText("");
                    }
                    int shownPosition = shownStructures.indexOf(structure);
                    structurePicker.optionListView.performItemClick(null, shownPosition, shownPosition);
                });
                rowBinding.getRoot().setTag(structure);
                selectedContainer.addView(rowBinding.getRoot());
            } else {
                selectedStructures.remove(structure);
                selectedContainer.removeView(selectedContainer.findViewWithTag(structure));
            }
            structurePicker.selectedCountTv.setText(selectedStructures.size() + " selected");
        });

        labourPicker.searchEdt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                String query = s.toString().trim().toLowerCase(Locale.US);
                shownLabours.clear();
                shownLabourNames.clear();
                for (LabourMasterModel.Labour labour : labours) {
                    if (labour.getName() != null && labour.getName().toLowerCase(Locale.US).contains(query)) {
                        shownLabours.add(labour);
                        shownLabourNames.add(labour.getName());
                    }
                }
                labourAdapter.notifyDataSetChanged();
                labourPicker.optionListView.clearChoices();
                for (int i = 0; i < shownLabours.size(); i++) {
                    if (selectedLabours.contains(shownLabours.get(i))) {
                        labourPicker.optionListView.setItemChecked(i, true);
                    }
                }
            }
        });

        labourPicker.optionListView.setOnItemClickListener((parent, view, position, id) -> {
            LabourMasterModel.Labour labour = shownLabours.get(position);
            LinearLayout selectedContainer = labourPicker.selectedContainer;
            if (labourPicker.optionListView.isItemChecked(position)) {
                selectedLabours.add(labour);
                ItemMeasurementStructureRowBinding rowBinding = ItemMeasurementStructureRowBinding.inflate(inflater, selectedContainer, false);
                rowBinding.structureIndexTv.setVisibility(View.GONE);
                rowBinding.structureNameTv.setText(labour.getName());
                rowBinding.structureUomTv.setText(labour.getMstUom() != null && labour.getMstUom().getUomCode() != null ? labour.getMstUom().getUomCode().toUpperCase(Locale.US) : "");
                rowBinding.qtyEdt.setText(String.valueOf(labour.getQty()));
                rowBinding.qtyEdt.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                    }

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                    }

                    @Override
                    public void afterTextChanged(Editable s) {
                        labour.setQty(s.toString().isEmpty() ? 0 : Integer.parseInt(s.toString()));
                    }
                });
                rowBinding.qtyMinusBtn.setOnClickListener(x -> rowBinding.qtyEdt.setText(String.valueOf(Math.max(1, labour.getQty() - 1))));
                rowBinding.qtyPlusBtn.setOnClickListener(x -> rowBinding.qtyEdt.setText(String.valueOf(labour.getQty() + 1)));
                rowBinding.removeStructureBtn.setOnClickListener(x -> {
                    if (!shownLabours.contains(labour)) {
                        labourPicker.searchEdt.setText("");
                    }
                    int shownPosition = shownLabours.indexOf(labour);
                    labourPicker.optionListView.performItemClick(null, shownPosition, shownPosition);
                });
                rowBinding.getRoot().setTag(labour);
                selectedContainer.addView(rowBinding.getRoot());
            } else {
                selectedLabours.remove(labour);
                selectedContainer.removeView(selectedContainer.findViewWithTag(labour));
            }
            labourPicker.selectedCountTv.setText(selectedLabours.size() + " selected");
        });

        taskBinding.okTaskBtn.setOnClickListener(v -> {
            String selectedTask = taskPage.newTaskNameEdt.getText() != null
                    ? taskPage.newTaskNameEdt.getText().toString().trim() : "";
            if (selectedTask.isEmpty()) {
                taskBinding.taskTabLayout.selectTab(taskBinding.taskTabLayout.getTabAt(0));
                taskPage.newTaskNameEdt.setError(Html.fromHtml("<font color='red'>Please Select Task</font>"));
                return;
            }
            JsonArray structuresArray = new JsonArray();
            if (selectedTask.equals(structurePicker.optionListView.getTag())) {
                for (StructureListModel.Structure s : selectedStructures) {
                    if (s.getQty() <= 0) {
                        taskBinding.taskTabLayout.selectTab(taskBinding.taskTabLayout.getTabAt(1));
                        Snackbar.make(taskBinding.getRoot(), "Enter quantity for " + s.getStructureName(), Snackbar.LENGTH_SHORT).show();
                        return;
                    }
                    int structureCode;
                    try {
                        structureCode = Integer.parseInt(s.getStructureCode().trim());
                    } catch (Exception e) {
                        Snackbar.make(taskBinding.getRoot(), "Invalid structure code for " + s.getStructureName(), Snackbar.LENGTH_SHORT).show();
                        return;
                    }
                    JsonObject structureJson = new JsonObject();
                    structureJson.addProperty("structure_name", s.getStructureName());
                    structureJson.addProperty("structure_code", structureCode);
                    structureJson.addProperty("structure_quantity", s.getQty());
                    structureJson.addProperty("structure_unit", s.getStructureUom());
                    structuresArray.add(structureJson);
                }
            }
            JsonArray laboursArray = new JsonArray();
            for (LabourMasterModel.Labour l : selectedLabours) {
                if (l.getQty() <= 0) {
                    taskBinding.taskTabLayout.selectTab(taskBinding.taskTabLayout.getTabAt(2));
                    Snackbar.make(taskBinding.getRoot(), "Enter quantity for " + l.getName(), Snackbar.LENGTH_SHORT).show();
                    return;
                }
                JsonObject labourJson = new JsonObject();
                labourJson.addProperty("code", l.getCode());
                labourJson.addProperty("name", l.getName());
                labourJson.addProperty("quantity", (double) l.getQty());
                labourJson.addProperty("rate", l.getRate());
                laboursArray.add(labourJson);
            }
            JsonObject taskSelection = new JsonObject();
            taskSelection.addProperty("task_name", selectedTask);
            taskSelection.addProperty("old_task", savedTaskName[0]);
            taskSelection.add("Structure", structuresArray);
            taskSelection.add("Labour", laboursArray);
            Args.setNSCSelectedTaskName(selectedTask);
            Args.setNSCTaskSelection(deviceNumber != null ? deviceNumber : deviceTypeLabel, taskSelection);
            for (TaskListModel.Task task : fetchedTasks) {
                if (task.getTaskName() != null && task.getTaskName().equalsIgnoreCase(selectedTask)) {
                    prefManager.setStructureTaskId(task.getTaskId());
                    break;
                }
            }
            dialog.dismiss();
        });

        if (deviceNumber != null) {
            ApiInterface savedApiInterface = RetrofitClient.getClient(context).create(ApiInterface.class);
            savedApiInterface.getTaskStructure(deviceNumber).enqueue(new Callback<GetTaskStructureModel>() {
                @Override
                public void onResponse(@NonNull Call<GetTaskStructureModel> call, @NonNull Response<GetTaskStructureModel> response) {
                    if (!dialog.isShowing() || response.code() != 200 || response.body() == null || response.body().getData() == null || response.body().getData().isEmpty()) {
                        return;
                    }
                    List<GetTaskStructureModel.Structure> savedStructures = response.body().getData();
                    for (GetTaskStructureModel.Structure saved : savedStructures) {
                        Double quantity = saved.getStructureQuantity();
                        ItemMeasurementStructureRowBinding rowBinding = ItemMeasurementStructureRowBinding.inflate(inflater, structurePicker.savedContainer, false);
                        rowBinding.structureIndexTv.setVisibility(View.GONE);
                        rowBinding.structureNameTv.setText(saved.getStructureName());
                        rowBinding.savedQtyTv.setText(quantity == null ? "0" : quantity % 1 == 0 ? String.valueOf(quantity.intValue()) : String.valueOf(quantity));
                        rowBinding.savedQtyTv.setVisibility(View.VISIBLE);
                        rowBinding.qtyStepperLayout.setVisibility(View.GONE);
                        rowBinding.structureUomTv.setText(saved.getStructureUnit() != null ? saved.getStructureUnit().toUpperCase(Locale.US) : "");
                        rowBinding.removeStructureBtn.setVisibility(View.GONE);
                        structurePicker.savedContainer.addView(rowBinding.getRoot());
                        if (savedTaskName[0].isEmpty() && saved.getTaskName() != null) {
                            savedTaskName[0] = saved.getTaskName();
                        }
                    }
                    structurePicker.savedCountTv.setText(savedStructures.size() + " saved");
                    structurePicker.savedLayout.setVisibility(View.VISIBLE);
                    selectSavedTask.run();
                }

                @Override
                public void onFailure(@NonNull Call<GetTaskStructureModel> call, @NonNull Throwable t) {
                }
            });
            savedApiInterface.getLabourData(deviceNumber).enqueue(new Callback<GetLabourDataModel>() {
                @Override
                public void onResponse(@NonNull Call<GetLabourDataModel> call, @NonNull Response<GetLabourDataModel> response) {
                    if (!dialog.isShowing() || response.code() != 200 || response.body() == null || response.body().getOutput() == null || response.body().getOutput().isEmpty()) {
                        return;
                    }
                    List<GetLabourDataModel.Labour> savedLabours = response.body().getOutput();
                    for (GetLabourDataModel.Labour saved : savedLabours) {
                        Double quantity = saved.getQuantity();
                        ItemMeasurementStructureRowBinding rowBinding = ItemMeasurementStructureRowBinding.inflate(inflater, labourPicker.savedContainer, false);
                        rowBinding.structureIndexTv.setVisibility(View.GONE);
                        rowBinding.structureNameTv.setText(saved.getName());
                        rowBinding.savedQtyTv.setText(quantity == null ? "0" : quantity % 1 == 0 ? String.valueOf(quantity.intValue()) : String.valueOf(quantity));
                        rowBinding.savedQtyTv.setVisibility(View.VISIBLE);
                        rowBinding.qtyStepperLayout.setVisibility(View.GONE);
                        rowBinding.structureUomTv.setText(saved.getUom() != null ? saved.getUom().toUpperCase(Locale.US) : "");
                        rowBinding.removeStructureBtn.setVisibility(View.GONE);
                        labourPicker.savedContainer.addView(rowBinding.getRoot());
                        if (savedTaskName[0].isEmpty() && saved.getTaskName() != null) {
                            savedTaskName[0] = saved.getTaskName();
                        }
                    }
                    labourPicker.savedCountTv.setText(savedLabours.size() + " saved");
                    labourPicker.savedLayout.setVisibility(View.VISIBLE);
                    selectSavedTask.run();
                }

                @Override
                public void onFailure(@NonNull Call<GetLabourDataModel> call, @NonNull Throwable t) {
                }
            });
        }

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

                ArrayAdapter<String> taskAdapter = new ArrayAdapter<>(context, R.layout.item_task_dropdown, taskNames);
                taskPage.newTaskNameEdt.setAdapter(taskAdapter);
                taskPage.newTaskNameEdt.setThreshold(0);
                int maxDropDownHeightPx = (int) (280 * density);
                // Dropdown wraps a short list and scrolls inside 280dp for a long one
                taskPage.newTaskNameEdt.setDropDownHeight(taskNames.size() > 6 ? maxDropDownHeightPx : ViewGroup.LayoutParams.WRAP_CONTENT);
                taskPage.newTaskNameEdt.setDropDownBackgroundResource(R.drawable.bg_task_dialog_field);
                taskPage.newTaskNameEdt.setDropDownVerticalOffset((int) (4 * density));
                taskPage.newTaskNameEdt.setOnClickListener(v -> taskPage.newTaskNameEdt.showDropDown());

                if (!taskNames.isEmpty()) {
                    taskPage.newTaskNameEdt.setText(taskNames.get(0), false);
                    selectSavedTask.run();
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
        // AlertDialog makes the custom view match_parent of a wrap_content window, so the 336dp of the layout is lost and
        // ViewPager2 measures its pages to their content width. A fixed window width keeps every page full width.
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(dialogWidth, WindowManager.LayoutParams.WRAP_CONTENT);
        }
    }
}
