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
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.models.sxst.MaterialModel;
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
import java.util.Map;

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
        LayoutTaskDialogPickerBinding materialPicker = LayoutTaskDialogPickerBinding.inflate(inflater);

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
        List<MaterialModel.Material> materials = new ArrayList<>();
        List<MaterialModel.Material> shownMaterials = new ArrayList<>();
        List<String> shownMaterialNames = new ArrayList<>();
        List<MaterialModel.Material> selectedMaterials = new ArrayList<>();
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

        ArrayAdapter<String> materialAdapter = new ArrayAdapter<>(context, R.layout.item_task_dialog_option, shownMaterialNames);
        materialPicker.optionListView.setAdapter(materialAdapter);
        materialPicker.optionListView.setEmptyView(materialPicker.emptyTv);
        materialPicker.searchEdt.setHint("Search material by name or code...");

        View[] pages = {taskPage.getRoot(), structurePicker.getRoot(), labourPicker.getRoot(), materialPicker.getRoot()};
        int[] pageTitles = {R.string.task_label, R.string.task_update_structure, R.string.task_update_labour, R.string.task_update_material};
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
                            } else {
                                structurePicker.optionListView.setTag(null); // reopening the tab retries (like labour/material)
                            }
                            structurePicker.emptyTv.setText("No structures found");
                            structurePicker.searchEdt.setText("");
                        }

                        @Override
                        public void onFailure(@NonNull Call<StructureListModel> call, @NonNull Throwable t) {
                            if (!dialog.isShowing() || !selectedTask.equals(structurePicker.optionListView.getTag())) return;
                            structurePicker.optionListView.setTag(null); // reopening the tab retries (like labour/material)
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
                } else if (position == 3 && materialPicker.optionListView.getTag() == null) {
                    materialPicker.optionListView.setTag(true);
                    materialPicker.emptyTv.setText("Loading materials...");
                    ApiInterface apiInterface = RetrofitClient.getClient(context).create(ApiInterface.class);
                    apiInterface.getMaterials(null).enqueue(new Callback<JsonObject>() {
                        @Override
                        public void onResponse(@NonNull Call<JsonObject> call, @NonNull Response<JsonObject> response) {
                            if (!dialog.isShowing()) return;
                            if (response.code() == 200 && response.body() != null) {
                                JsonObject body = response.body();
                                JsonObject source = body.has("result_data") && body.get("result_data").isJsonObject()
                                        ? body.getAsJsonObject("result_data") : body;
                                Gson gson = new Gson();
                                for (Map.Entry<String, JsonElement> entry : source.entrySet()) {
                                    if (entry.getValue().isJsonArray()) {
                                        for (JsonElement element : entry.getValue().getAsJsonArray()) {
                                            if (element.isJsonObject()) materials.add(gson.fromJson(element, MaterialModel.Material.class));
                                        }
                                        break;
                                    }
                                }
                            } else {
                                materialPicker.optionListView.setTag(null);
                            }
                            materialPicker.emptyTv.setText("No materials found");
                            materialPicker.searchEdt.setText("");
                        }

                        @Override
                        public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
                            if (!dialog.isShowing()) return;
                            materialPicker.optionListView.setTag(null);
                            materialPicker.emptyTv.setText("No materials found");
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

        materialPicker.searchEdt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                String query = s.toString().trim().toLowerCase(Locale.US);
                shownMaterials.clear();
                shownMaterialNames.clear();
                for (MaterialModel.Material material : materials) {
                    String name = material.getMaterialName() != null ? material.getMaterialName() : "";
                    String code = material.getMaterialCode() != null ? material.getMaterialCode() : "";
                    if (name.toLowerCase(Locale.US).contains(query) || code.toLowerCase(Locale.US).contains(query)) {
                        shownMaterials.add(material);
                        shownMaterialNames.add(name);
                    }
                }
                materialAdapter.notifyDataSetChanged();
                materialPicker.optionListView.clearChoices();
                for (int i = 0; i < shownMaterials.size(); i++) {
                    if (selectedMaterials.contains(shownMaterials.get(i))) {
                        materialPicker.optionListView.setItemChecked(i, true);
                    }
                }
            }
        });

        materialPicker.optionListView.setOnItemClickListener((parent, view, position, id) -> {
            MaterialModel.Material material = shownMaterials.get(position);
            LinearLayout selectedContainer = materialPicker.selectedContainer;
            if (materialPicker.optionListView.isItemChecked(position)) {
                selectedMaterials.add(material);
                ItemMeasurementStructureRowBinding rowBinding = ItemMeasurementStructureRowBinding.inflate(inflater, selectedContainer, false);
                rowBinding.structureIndexTv.setVisibility(View.GONE);
                rowBinding.structureNameTv.setText(material.getMaterialName());
                rowBinding.structureUomTv.setText(material.getMstStockUom() != null && material.getMstStockUom().getUomCode() != null
                        ? material.getMstStockUom().getUomCode().toUpperCase(Locale.US) : "");
                rowBinding.qtyEdt.setText(String.valueOf(material.getQty()));
                rowBinding.qtyEdt.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                    }

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                    }

                    @Override
                    public void afterTextChanged(Editable s) {
                        material.setQty(s.toString().isEmpty() ? 0 : Integer.parseInt(s.toString()));
                    }
                });
                rowBinding.qtyMinusBtn.setOnClickListener(x -> rowBinding.qtyEdt.setText(String.valueOf(Math.max(1, material.getQty() - 1))));
                rowBinding.qtyPlusBtn.setOnClickListener(x -> rowBinding.qtyEdt.setText(String.valueOf(material.getQty() + 1)));
                rowBinding.removeStructureBtn.setOnClickListener(x -> {
                    if (!shownMaterials.contains(material)) {
                        materialPicker.searchEdt.setText("");
                    }
                    int shownPosition = shownMaterials.indexOf(material);
                    materialPicker.optionListView.performItemClick(null, shownPosition, shownPosition);
                });
                rowBinding.getRoot().setTag(material);
                selectedContainer.addView(rowBinding.getRoot());
            } else {
                selectedMaterials.remove(material);
                selectedContainer.removeView(selectedContainer.findViewWithTag(material));
            }
            materialPicker.selectedCountTv.setText(selectedMaterials.size() + " selected");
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
            JsonArray materialsArray = new JsonArray();
            for (MaterialModel.Material m : selectedMaterials) {
                if (m.getQty() <= 0) {
                    taskBinding.taskTabLayout.selectTab(taskBinding.taskTabLayout.getTabAt(3));
                    Snackbar.make(taskBinding.getRoot(), "Enter quantity for " + m.getMaterialName(), Snackbar.LENGTH_SHORT).show();
                    return;
                }
                Double rate = null;
                try {
                    if (m.getRate() != null) rate = Double.parseDouble(m.getRate());
                } catch (NumberFormatException ignored) {
                }
                MaterialModel.MaterialGroup group = m.getMstMaterialGroup();
                JsonObject materialJson = new JsonObject();
                materialJson.addProperty("material_id", m.getId());
                materialJson.addProperty("material_code", m.getMaterialCode());
                materialJson.addProperty("material_name", m.getMaterialName());
                materialJson.addProperty("material_descr", m.getMaterialDescr());
                materialJson.addProperty("quantity", m.getQty());
                materialJson.addProperty("unit", m.getMstStockUom() != null ? m.getMstStockUom().getUomCode() : null);
                materialJson.addProperty("rate", rate);
                materialJson.addProperty("rate_source", m.getRateSource());
                materialJson.addProperty("material_group_id", m.getMstMaterialGroupId());
                materialJson.addProperty("material_group_code", group != null ? group.getMaterialGroupCode() : null);
                materialJson.addProperty("material_group_name", group != null ? group.getMaterialGroupName() : null);
                materialsArray.add(materialJson);
            }
            JsonObject taskSelection = new JsonObject();
            taskSelection.addProperty("task_name", selectedTask);
            taskSelection.addProperty("old_task", savedTaskName[0]);
            taskSelection.add("Structure", structuresArray);
            taskSelection.add("Labour", laboursArray);
            taskSelection.add("Material", materialsArray);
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
             savedApiInterface.getSavedMaterials(deviceNumber).enqueue(new Callback<JsonObject>() {
                @Override
                public void onResponse(@NonNull Call<JsonObject> call, @NonNull Response<JsonObject> response) {
                    if (!dialog.isShowing() || response.code() != 200 || response.body() == null
                            || !response.body().has("output") || !response.body().get("output").isJsonArray()) {
                        return;
                    }
                    JsonArray savedMaterials = response.body().getAsJsonArray("output");
                    int count = 0;
                    for (JsonElement element : savedMaterials) {
                        if (!element.isJsonObject()) continue;
                        JsonObject saved = element.getAsJsonObject();
                        String name = saved.has("material_name") && !saved.get("material_name").isJsonNull() ? saved.get("material_name").getAsString() : "-";
                        double quantity = saved.has("quantity") && !saved.get("quantity").isJsonNull() ? saved.get("quantity").getAsDouble() : 0;
                        String unit = saved.has("unit") && !saved.get("unit").isJsonNull() ? saved.get("unit").getAsString() : "";
                        ItemMeasurementStructureRowBinding rowBinding = ItemMeasurementStructureRowBinding.inflate(inflater, materialPicker.savedContainer, false);
                        rowBinding.structureIndexTv.setVisibility(View.GONE);
                        rowBinding.structureNameTv.setText(name);
                        rowBinding.savedQtyTv.setText(quantity % 1 == 0 ? String.valueOf((long) quantity) : String.valueOf(quantity));
                        rowBinding.savedQtyTv.setVisibility(View.VISIBLE);
                        rowBinding.qtyStepperLayout.setVisibility(View.GONE);
                        rowBinding.structureUomTv.setText(unit.toUpperCase(Locale.US));
                        rowBinding.removeStructureBtn.setVisibility(View.GONE);
                        materialPicker.savedContainer.addView(rowBinding.getRoot());
                        if (savedTaskName[0].isEmpty() && saved.has("task_name") && !saved.get("task_name").isJsonNull()
                                && !saved.get("task_name").getAsString().isEmpty()) {
                            savedTaskName[0] = saved.get("task_name").getAsString();
                        }
                        count++;
                    }
                    if (count == 0) return;
                    materialPicker.savedCountTv.setText(count + " saved");
                    materialPicker.savedLayout.setVisibility(View.VISIBLE);
                    selectSavedTask.run();
                }

                @Override
                public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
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
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(dialogWidth, WindowManager.LayoutParams.WRAP_CONTENT);
        }
    }
}
