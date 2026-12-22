package com.techlabs.apdcl.adapters;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.OvershootInterpolator;
import android.view.animation.ScaleAnimation;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.Utils.Args;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.ConfirmDialog;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.Utils.ResponseDataUtils;
import com.techlabs.apdcl.databinding.DialogMeasurementLabourBinding;
import com.techlabs.apdcl.databinding.DialogMeasurementMaterialBinding;
import com.techlabs.apdcl.databinding.DialogMeasurementStructureBinding;
import com.techlabs.apdcl.databinding.DialogSuccessPopupBinding;
import com.techlabs.apdcl.databinding.DialogTaskDevicesBinding;
import com.techlabs.apdcl.databinding.ItemDeviceRowBinding;
import com.techlabs.apdcl.databinding.ItemMeasurementStructureRowBinding;
import com.techlabs.apdcl.databinding.ItemScenarioListBinding;
import com.techlabs.apdcl.databinding.ItemTaskUsageRowBinding;
import com.techlabs.apdcl.models.DeleteSXSTModel;
import com.techlabs.apdcl.models.sxst.CheckSldUploadedModel;
import com.techlabs.apdcl.models.sxst.FinalizeSXSTModel;
import com.techlabs.apdcl.models.sxst.GetLabourDataModel;
import com.techlabs.apdcl.models.sxst.GetTaskStructureModel;
import com.techlabs.apdcl.models.sxst.LabourListModel;
import com.techlabs.apdcl.models.sxst.LabourMasterModel;
import com.techlabs.apdcl.models.sxst.MaterialModel;
import com.techlabs.apdcl.models.sxst.SaveLabourModel;
import com.techlabs.apdcl.models.sxst.SaveStructureModel;
import com.techlabs.apdcl.models.sxst.SamagraListModel;
import com.techlabs.apdcl.models.sxst.StructureListModel;
import com.techlabs.apdcl.models.sxst.TaskListModel;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;
import com.techlabs.apdcl.view.activity.MapActivity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SamagraListAdapter extends RecyclerView.Adapter<SamagraListAdapter.ViewHolder> {

    private final Context context;
    private final List<ScenarioRow> items;
    private final List<ScenarioRow> originalItems;
    private final Set<Integer> expandedPositions = new HashSet<>();
    private PrefManager prefManager;
    private final String Mode;
    private final String X;
    private final String Y;
    private final String applicationId;
    private final String highlightFilename;
    private final SamagraListModel.Orumanet orumanet;
    private Runnable onFinalizeSuccess;

    private static class ScenarioRow {
        final String filename;
        final String status;
        final String taskUpdatedName;
        final String finalizeStatus;
        final List<TaskUsage> tasks;
        boolean loadflowBefore;

        ScenarioRow(String filename, String status, String taskUpdatedName, String finalizeStatus, List<TaskUsage> tasks) {
            this.filename = filename;
            this.status = status;
            this.taskUpdatedName = taskUpdatedName;
            this.finalizeStatus = finalizeStatus;
            this.tasks = tasks;
        }
    }

    private static class TaskUsage {
        final String taskName;
        final List<String> deviceNumbers;

        TaskUsage(String taskName, List<String> deviceNumbers) {
            this.taskName = taskName;
            this.deviceNumbers = deviceNumbers;
        }
    }

    public SamagraListAdapter(Context context, SamagraListModel.Output output, String Mode, String X, String Y, String highlightFilename) {
        this.context = context;
        this.Mode = Mode;
        this.X = X;
        this.Y = Y;
        this.highlightFilename = highlightFilename;

        List<SamagraListModel.Scenario> scenarioList = output.getScenario() != null ? output.getScenario() : new ArrayList<>();
        List<ScenarioRow> rows = buildScenarioRows(scenarioList);
        rows.sort(Comparator.comparingInt(row -> "used".equalsIgnoreCase(row.status) ? 0 : 1));
        this.items = new ArrayList<>(rows);
        this.originalItems = new ArrayList<>(rows);

        this.applicationId = isEmpty(output.getApplicationId()) ? new PrefManager(context).getApplicationID() : output.getApplicationId();

        List<SamagraListModel.Orumanet> orumanetList = output.getOrumanet();
        this.orumanet = (orumanetList != null && !orumanetList.isEmpty()) ? orumanetList.get(0) : null;
    }

    public void setOnFinalizeSuccess(Runnable onFinalizeSuccess) {
        this.onFinalizeSuccess = onFinalizeSuccess;
    }

    public int getPositionForFilename(String filename) {
        if (isEmpty(filename)) return -1;
        for (int i = 0; i < items.size(); i++) {
            if (filename.equalsIgnoreCase(items.get(i).filename)) {
                return i;
            }
        }
        return -1;
    }

    private static List<ScenarioRow> buildScenarioRows(List<SamagraListModel.Scenario> source) {
        LinkedHashMap<String, List<SamagraListModel.Scenario>> rowsByFilename = new LinkedHashMap<>();
        for (SamagraListModel.Scenario scenario : source) {
            String filename = scenario.getFilename();
            if (filename == null) continue;
            rowsByFilename.computeIfAbsent(filename, key -> new ArrayList<>()).add(scenario);
        }

        List<ScenarioRow> result = new ArrayList<>();
        for (Map.Entry<String, List<SamagraListModel.Scenario>> entry : rowsByFilename.entrySet()) {
            result.add(buildScenarioRow(entry.getKey(), entry.getValue()));
        }
        return result;
    }

    private static ScenarioRow buildScenarioRow(String filename, List<SamagraListModel.Scenario> group) {
        SamagraListModel.Scenario used = null;
        for (SamagraListModel.Scenario scenario : group) {
            if ("used".equalsIgnoreCase(scenario.getTaskStatus())) {
                used = scenario;
                break;
            }
        }
        SamagraListModel.Scenario primary = used != null ? used : group.get(0);
        String status = used != null ? "used" : (isEmpty(primary.getFinalizeStatus()) ? "Pending" : primary.getFinalizeStatus().trim());

        LinkedHashMap<String, LinkedHashSet<String>> devicesByTaskName = new LinkedHashMap<>();
        for (SamagraListModel.Scenario scenario : group) {
            if (!"used".equalsIgnoreCase(scenario.getTaskStatus())) continue;
            String taskName = isRealTaskName(scenario.getTaskUpdatedName(), filename)
                    ? scenario.getTaskUpdatedName().trim()
                    : "Unnamed Task";
            LinkedHashSet<String> devices = devicesByTaskName.computeIfAbsent(taskName, key -> new LinkedHashSet<>());
            if (scenario.getDeviceNumbers() != null) {
                devices.addAll(scenario.getDeviceNumbers());
            }
        }
        List<TaskUsage> tasks = new ArrayList<>();
        for (Map.Entry<String, LinkedHashSet<String>> taskEntry : devicesByTaskName.entrySet()) {
            tasks.add(new TaskUsage(taskEntry.getKey(), new ArrayList<>(taskEntry.getValue())));
        }

        // return new ScenarioRow(filename, status, primary.getTaskUpdatedName(), primary.getFinalizeStatus(), tasks);
        ScenarioRow row = new ScenarioRow(filename, status, primary.getTaskUpdatedName(), primary.getFinalizeStatus(), tasks);
        // one file can come in several rows and only one of them carries the status
        for (SamagraListModel.Scenario scenario : group) {
            if ("true".equalsIgnoreCase(scenario.getLoadflowBefore())) {
                row.loadflowBefore = true;
                break;
            }
        }
        return row;
    }

    private static boolean isRealTaskName(String taskName, String filename) {
        return taskName != null && !taskName.trim().isEmpty() && !taskName.trim().equalsIgnoreCase(filename);
    }

    private static boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemScenarioListBinding binding = ItemScenarioListBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        prefManager = new PrefManager(context);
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
                if (safe(item.filename).toLowerCase(Locale.US).contains(lower)) {
                    items.add(item);
                }
            }
        }
        expandedPositions.clear();
        notifyDataSetChanged();
    }

    private String safe(String value) {
        return isEmpty(value) ? "UNDEFINED" : value.trim();
    }

    private static String capitalize(String value) {
        if (value == null || value.isEmpty()) return value;
        return Character.toUpperCase(value.charAt(0)) + value.substring(1);
    }

    private int statusTextColor(String status) {
        if (status == null) {
            return Color.parseColor("#1D6FD8");
        }
        switch (status.trim().toLowerCase(Locale.US)) {
            case "pending":
                return Color.parseColor("#FFC107");
            case "used":
                return Color.parseColor("#6B7280");
            default:
                return Color.parseColor("#1D6FD8");
        }
    }
    private void showButtonTooltip(View anchor, String label) {
        TextView tooltipTv = new TextView(context);
        tooltipTv.setText(label);
        tooltipTv.setTextColor(Color.WHITE);
        tooltipTv.setBackgroundColor(Color.parseColor("#CC000000"));
        tooltipTv.setPadding(24, 12, 24, 12);
        android.widget.PopupWindow tooltipPopup = new android.widget.PopupWindow(tooltipTv, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, false);
        tooltipPopup.setOutsideTouchable(true);
        tooltipPopup.showAsDropDown(anchor, 0, -anchor.getHeight() - 90, android.view.Gravity.CENTER_HORIZONTAL);
        new Handler(Looper.getMainLooper()).postDelayed(tooltipPopup::dismiss, 500);
    }

    private void setToggleState(ItemScenarioListBinding binding, boolean isOn, boolean animate) {
        binding.finalizeToggle.setBackgroundResource(isOn ? R.drawable.bg_toggle_track_on : R.drawable.bg_toggle_track_off);
        binding.finalizeToggleThumb.setBackgroundResource(isOn ? R.drawable.bg_toggle_thumb_on : R.drawable.bg_toggle_thumb_off);
        binding.finalizeToggleIcon.setImageResource(isOn ? R.drawable.ic_toggle_check : R.drawable.ic_toggle_exclaim);

        float density = context.getResources().getDisplayMetrics().density;
        float thumbOnTranslationX = (55 - 18 - 5 - 5) * density;
        float thumbTargetX = isOn ? thumbOnTranslationX : 0f;

        float iconOnTranslationX = -(55 - 15 - 4 - 4) * density;
        float iconTargetX = isOn ? iconOnTranslationX : 0f;

        if (animate) {
            binding.finalizeToggleThumb.animate().translationX(thumbTargetX).setDuration(180).start();
            binding.finalizeToggleIcon.animate().translationX(iconTargetX).setDuration(180).start();
        } else {
            binding.finalizeToggleThumb.animate().cancel();
            binding.finalizeToggleThumb.setTranslationX(thumbTargetX);
            binding.finalizeToggleIcon.animate().cancel();
            binding.finalizeToggleIcon.setTranslationX(iconTargetX);
        }
    }
    private void DeleteScenarioList(ScenarioRow item, ItemScenarioListBinding binding) {
        binding.deleteBtn.setVisibility(View.GONE);
        binding.deleteProgress.setVisibility(View.VISIBLE);

        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("application_id", applicationId);
        jsonObject.addProperty("filename", item.filename);
        ApiInterface apiInterface = RetrofitClient.getClient(context).create(ApiInterface.class);
        apiInterface.deleteSXST(jsonObject).enqueue(new Callback<DeleteSXSTModel>() {
            @Override
            public void onResponse(@NonNull Call<DeleteSXSTModel> call, @NonNull Response<DeleteSXSTModel> response) {
                binding.deleteProgress.setVisibility(View.GONE);
                binding.deleteBtn.setVisibility(View.VISIBLE);
                DeleteSXSTModel deleteSXSTModel = response.body();

                if (response.isSuccessful() && deleteSXSTModel != null && "200".equals(deleteSXSTModel.getStatus())) {
                    int position = items.indexOf(item);
                    if (position != -1) {
                        items.remove(position);
                        expandedPositions.clear();
                        notifyItemRemoved(position);
                        notifyItemRangeChanged(position, items.size() - position);
                    }
                    originalItems.remove(item);
                    Snackbar.make(binding.getRoot(), "SXST Deleted Successfully", Snackbar.LENGTH_SHORT).show();
                } else {
                    String message = deleteSXSTModel != null && !isEmpty(deleteSXSTModel.getOutput()) ? deleteSXSTModel.getOutput().trim() : "Delete failed";
                    Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<DeleteSXSTModel> call, @NonNull Throwable t) {
                binding.deleteProgress.setVisibility(View.GONE);
                binding.deleteBtn.setVisibility(View.VISIBLE);
                Snackbar.make(binding.getRoot(), context.getString(R.string.error_msg), Snackbar.LENGTH_SHORT).show();
            }
        });
    }

    @SuppressLint("SetTextI18n")
    public static void structureDialog(Context context, String taskName, String taskId, String device, String filename, List<StructureListModel.Structure> structures) {
        DialogMeasurementStructureBinding dialogBinding = DialogMeasurementStructureBinding.inflate(LayoutInflater.from(context));
        dialogBinding.taskNameTv.setText(taskName);
        dialogBinding.deviceChipTv.setText("Device  " + device);
        dialogBinding.fileNameTv.setText(filename);
        dialogBinding.selectedCountTv.setText("0 selected");
        dialogBinding.structureDropdownTv.setText("Select structures");
        dialogBinding.pendingCountTv.setText("0 new structures to save");
        dialogBinding.noStructuresTv.setVisibility(structures.isEmpty() ? View.VISIBLE : View.GONE);
        dialogBinding.structureDropdownContainer.setVisibility(View.VISIBLE);

        dialogBinding.structureDropdownTv.setOnClickListener(v -> {
            boolean isOpen = dialogBinding.structureDropdownContainer.getVisibility() == View.VISIBLE;
            dialogBinding.structureDropdownContainer.setVisibility(isOpen ? View.GONE : View.VISIBLE);
        });

        List<StructureListModel.Structure> selectedStructures = new ArrayList<>();
        List<CheckBox> structureOptions = new ArrayList<>();
        LayoutInflater inflater = LayoutInflater.from(context);
        int optionPadding = (int) (8 * context.getResources().getDisplayMetrics().density);
        for (StructureListModel.Structure structure : structures) {
            CheckBox optionCb = new CheckBox(context);
            optionCb.setText(structure.getStructureName());
            optionCb.setTextColor(context.getColor(R.color.black));
            optionCb.setTextSize(11);
            optionCb.setTypeface(optionCb.getTypeface(), Typeface.BOLD);
            optionCb.setMaxLines(2);
            optionCb.setEllipsize(TextUtils.TruncateAt.END);
            optionCb.setGravity(Gravity.TOP | Gravity.START);
            optionCb.setPadding(optionPadding / 2, optionPadding, 0, optionPadding);
            optionCb.setOnCheckedChangeListener((buttonView, isChecked) -> {
                LinearLayout selectedContainer = dialogBinding.selectedStructuresContainer;
                if (isChecked) {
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
                    rowBinding.removeStructureBtn.setOnClickListener(x -> buttonView.setChecked(false));
                    rowBinding.getRoot().setTag(structure);
                    selectedContainer.addView(rowBinding.getRoot());
                } else {
                    selectedStructures.remove(structure);
                    for (int i = 0; i < selectedContainer.getChildCount(); i++) {
                        if (selectedContainer.getChildAt(i).getTag() == structure) {
                            selectedContainer.removeViewAt(i);
                            break;
                        }
                    }
                }
                for (int i = 0; i < selectedContainer.getChildCount(); i++) {
                    ItemMeasurementStructureRowBinding.bind(selectedContainer.getChildAt(i)).structureIndexTv.setText(String.valueOf(i + 1));
                }
                int count = selectedStructures.size();
                dialogBinding.selectedCountTv.setText(count + " selected");
                dialogBinding.structureDropdownTv.setText(count == 0 ? "Select structures" : count + " structures selected");
                dialogBinding.pendingCountTv.setText(count + " new structures to save");
            });
            dialogBinding.structureOptionsContainer.addView(optionCb);
            structureOptions.add(optionCb);
        }

        dialogBinding.structureSearchEdt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                String query = s.toString().trim().toLowerCase(Locale.US);
                for (CheckBox optionCb : structureOptions) {
                    boolean matches = optionCb.getText().toString().toLowerCase(Locale.US).contains(query);
                    optionCb.setVisibility(matches ? View.VISIBLE : View.GONE);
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
        dialogBinding.backDialogIcon.setOnClickListener(v -> dialog.dismiss());
        dialogBinding.closeDialogIcon.setOnClickListener(v -> dialog.dismiss());
        dialogBinding.cancelStructureBtn.setOnClickListener(v -> dialog.dismiss());
        dialogBinding.saveStructureBtn.setOnClickListener(v -> saveStructures(context, taskId, device, filename, selectedStructures, structureOptions, dialogBinding));
        dialog.show();

        loadSavedStructures(context, device, dialogBinding);
    }

    @SuppressLint("SetTextI18n")
    public static void labourDialog(Context context, String taskName, String taskId, String device, String filename, List<LabourMasterModel.Labour> labours) {
        DialogMeasurementLabourBinding dialogBinding = DialogMeasurementLabourBinding.inflate(LayoutInflater.from(context));
        dialogBinding.taskNameTv.setText(taskName);
        dialogBinding.deviceChipTv.setText("Device  " + device);
        dialogBinding.fileNameTv.setText(filename);
        dialogBinding.selectedCountTv.setText("0 selected");
        dialogBinding.labourDropdownTv.setText("Select labour");
        dialogBinding.pendingCountTv.setText("0 new labour to save");
        dialogBinding.noLabourTv.setVisibility(labours.isEmpty() ? View.VISIBLE : View.GONE);
        dialogBinding.labourDropdownContainer.setVisibility(View.VISIBLE);

        dialogBinding.labourDropdownTv.setOnClickListener(v -> {
            boolean isOpen = dialogBinding.labourDropdownContainer.getVisibility() == View.VISIBLE;
            dialogBinding.labourDropdownContainer.setVisibility(isOpen ? View.GONE : View.VISIBLE);
        });

        List<LabourMasterModel.Labour> selectedLabours = new ArrayList<>();
        List<CheckBox> labourOptions = new ArrayList<>();
        LayoutInflater inflater = LayoutInflater.from(context);
        int optionPadding = (int) (8 * context.getResources().getDisplayMetrics().density);
        for (LabourMasterModel.Labour labour : labours) {
            CheckBox optionCb = new CheckBox(context);
            optionCb.setText(labour.getName());
            optionCb.setTextColor(context.getColor(R.color.black));
            optionCb.setTextSize(11);
            optionCb.setTypeface(optionCb.getTypeface(), Typeface.BOLD);
            optionCb.setMaxLines(2);
            optionCb.setEllipsize(TextUtils.TruncateAt.END);
            optionCb.setGravity(Gravity.TOP | Gravity.START);
            optionCb.setPadding(optionPadding / 2, optionPadding, 0, optionPadding);
            optionCb.setOnCheckedChangeListener((buttonView, isChecked) -> {
                LinearLayout selectedContainer = dialogBinding.selectedLabourContainer;
                if (isChecked) {
                    selectedLabours.add(labour);
                    ItemMeasurementStructureRowBinding rowBinding = ItemMeasurementStructureRowBinding.inflate(inflater, selectedContainer, false);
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
                    rowBinding.removeStructureBtn.setOnClickListener(x -> buttonView.setChecked(false));
                    rowBinding.getRoot().setTag(labour);
                    selectedContainer.addView(rowBinding.getRoot());
                } else {
                    selectedLabours.remove(labour);
                    for (int i = 0; i < selectedContainer.getChildCount(); i++) {
                        if (selectedContainer.getChildAt(i).getTag() == labour) {
                            selectedContainer.removeViewAt(i);
                            break;
                        }
                    }
                }
                for (int i = 0; i < selectedContainer.getChildCount(); i++) {
                    ItemMeasurementStructureRowBinding.bind(selectedContainer.getChildAt(i)).structureIndexTv.setText(String.valueOf(i + 1));
                }
                int count = selectedLabours.size();
                dialogBinding.selectedCountTv.setText(count + " selected");
                dialogBinding.labourDropdownTv.setText(count == 0 ? "Select labour" : count + " labour selected");
                dialogBinding.pendingCountTv.setText(count + " new labour to save");
            });
            dialogBinding.labourOptionsContainer.addView(optionCb);
            labourOptions.add(optionCb);
        }

        dialogBinding.labourSearchEdt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                String query = s.toString().trim().toLowerCase(Locale.US);
                for (CheckBox optionCb : labourOptions) {
                    boolean matches = optionCb.getText().toString().toLowerCase(Locale.US).contains(query);
                    optionCb.setVisibility(matches ? View.VISIBLE : View.GONE);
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
        dialogBinding.backDialogIcon.setOnClickListener(v -> dialog.dismiss());
        dialogBinding.closeDialogIcon.setOnClickListener(v -> dialog.dismiss());
        dialogBinding.cancelLabourBtn.setOnClickListener(v -> dialog.dismiss());
        dialogBinding.saveLabourBtn.setOnClickListener(v -> saveLabours(context, taskId, device, filename, selectedLabours, labourOptions, dialogBinding));
        dialog.show();
        loadSavedLabours(context, device, dialogBinding);
    }

    private static void saveLabours(Context context, String taskId, String device, String filename, List<LabourMasterModel.Labour> selectedLabours, List<CheckBox> labourOptions, DialogMeasurementLabourBinding dialogBinding) {
        if (selectedLabours.isEmpty()) {
            Snackbar.make(dialogBinding.getRoot(), "Select at least one labour", Snackbar.LENGTH_SHORT).show();
            return;
        }

        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("taskid", taskId);
        jsonObject.addProperty("devicenumber", device);
        jsonObject.addProperty("filename", filename);
        JsonArray laboursArray = new JsonArray();
        for (LabourMasterModel.Labour l : selectedLabours) {
            if (l.getQty() <= 0) {
                Snackbar.make(dialogBinding.getRoot(), "Enter quantity for " + l.getName(), Snackbar.LENGTH_SHORT).show();
                return;
            }
            JsonObject labourJson = new JsonObject();
            labourJson.addProperty("labour_code", l.getCode());
            labourJson.addProperty("labour_name", l.getName());
            labourJson.addProperty("quantity", l.getQty());
            labourJson.addProperty("rate", l.getRate());
            labourJson.addProperty("unit", l.getMstUom() != null ? l.getMstUom().getUomCode() : "");
            labourJson.addProperty("description", l.getDescription());
            laboursArray.add(labourJson);
        }
        jsonObject.add("labours", laboursArray);

        dialogBinding.saveLabourBtn.setEnabled(false);
        ApiInterface apiInterface = RetrofitClient.getClient(context).create(ApiInterface.class);
        apiInterface.saveLabour(jsonObject).enqueue(new Callback<SaveLabourModel>() {
            @Override
            public void onResponse(@NonNull Call<SaveLabourModel> call, @NonNull Response<SaveLabourModel> response) {
                dialogBinding.saveLabourBtn.setEnabled(true);
                if (response.code() == 200 && response.body() != null && Boolean.TRUE.equals(response.body().getSuccess())) {
                    for (CheckBox optionCb : labourOptions) {
                        optionCb.setChecked(false);
                    }
                    dialogBinding.savedLabourContainer.removeAllViews();
                    loadSavedLabours(context, device, dialogBinding);
                    showSuccessPopup(context, response.body().getMessage());
                } else {
                    Snackbar.make(dialogBinding.getRoot(), context.getString(R.string.error_msg), Snackbar.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<SaveLabourModel> call, @NonNull Throwable t) {
                dialogBinding.saveLabourBtn.setEnabled(true);
                Snackbar.make(dialogBinding.getRoot(), context.getString(R.string.error_msg), Snackbar.LENGTH_SHORT).show();
            }
        });
    }

    private static void saveStructures(Context context, String taskId, String device, String filename, List<StructureListModel.Structure> selectedStructures, List<CheckBox> structureOptions, DialogMeasurementStructureBinding dialogBinding) {
        if (selectedStructures.isEmpty()) {
            Snackbar.make(dialogBinding.getRoot(), "Select at least one structure", Snackbar.LENGTH_SHORT).show();
            return;
        }

        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("taskid", taskId);
        jsonObject.addProperty("devicenumber", device);
        jsonObject.addProperty("filename", filename);
        JsonArray structuresArray = new JsonArray();
        for (StructureListModel.Structure s : selectedStructures) {
            if (s.getQty() <= 0) {
                Snackbar.make(dialogBinding.getRoot(), "Enter quantity for " + s.getStructureName(), Snackbar.LENGTH_SHORT).show();
                return;
            }
            int structureCode;
            try {
                structureCode = Integer.parseInt(s.getStructureCode().trim());
            } catch (Exception e) {
                Snackbar.make(dialogBinding.getRoot(), "Invalid structure code for " + s.getStructureName(), Snackbar.LENGTH_SHORT).show();
                return;
            }
            JsonObject structureJson = new JsonObject();
            structureJson.addProperty("structure_name", s.getStructureName());
            structureJson.addProperty("structure_code", structureCode);
            structureJson.addProperty("structure_quantity", s.getQty());
            structureJson.addProperty("structure_unit", s.getStructureUom());
            structuresArray.add(structureJson);
        }
        jsonObject.add("structures", structuresArray);

        dialogBinding.saveStructureBtn.setEnabled(false);
        ApiInterface apiInterface = RetrofitClient.getClient(context).create(ApiInterface.class);
        apiInterface.saveStructure(jsonObject).enqueue(new Callback<SaveStructureModel>() {
            @Override
            public void onResponse(@NonNull Call<SaveStructureModel> call, @NonNull Response<SaveStructureModel> response) {
                dialogBinding.saveStructureBtn.setEnabled(true);
                if (response.code() == 200 && response.body() != null && Boolean.TRUE.equals(response.body().getSuccess())) {
                    for (CheckBox optionCb : structureOptions) {
                        optionCb.setChecked(false);
                    }
                    dialogBinding.savedStructuresContainer.removeAllViews();
                    loadSavedStructures(context, device, dialogBinding);
                    showSuccessPopup(context, response.body().getMessage());
                } else {
                    Snackbar.make(dialogBinding.getRoot(), context.getString(R.string.error_msg), Snackbar.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<SaveStructureModel> call, @NonNull Throwable t) {
                dialogBinding.saveStructureBtn.setEnabled(true);
                Snackbar.make(dialogBinding.getRoot(), context.getString(R.string.error_msg), Snackbar.LENGTH_SHORT).show();
            }
        });
    }

    private static void loadSavedStructures(Context context, String device, DialogMeasurementStructureBinding dialogBinding) {
        ApiInterface apiInterface = RetrofitClient.getClient(context).create(ApiInterface.class);
        apiInterface.getTaskStructure(device).enqueue(new Callback<GetTaskStructureModel>() {
            @Override
            public void onResponse(@NonNull Call<GetTaskStructureModel> call, @NonNull Response<GetTaskStructureModel> response) {
                if (response.code() != 200 || response.body() == null || response.body().getData() == null || response.body().getData().isEmpty()) {
                    return;
                }
                List<GetTaskStructureModel.Structure> savedStructures = response.body().getData();
                LayoutInflater inflater = LayoutInflater.from(context);
                for (int i = 0; i < savedStructures.size(); i++) {
                    GetTaskStructureModel.Structure saved = savedStructures.get(i);
                    Double quantity = saved.getStructureQuantity();
                    ItemMeasurementStructureRowBinding rowBinding = ItemMeasurementStructureRowBinding.inflate(inflater, dialogBinding.savedStructuresContainer, false);
                    rowBinding.structureIndexTv.setText(String.valueOf(i + 1));
                    rowBinding.structureNameTv.setText(saved.getStructureName());
                    rowBinding.savedQtyTv.setText(quantity == null ? "0" : quantity % 1 == 0 ? String.valueOf(quantity.intValue()) : String.valueOf(quantity));
                    rowBinding.savedQtyTv.setVisibility(View.VISIBLE);
                    rowBinding.qtyStepperLayout.setVisibility(View.GONE);
                    rowBinding.structureUomTv.setVisibility(View.GONE);
                    rowBinding.removeStructureBtn.setVisibility(View.GONE);
                    dialogBinding.savedStructuresContainer.addView(rowBinding.getRoot());
                }
                dialogBinding.savedStructuresSection.setVisibility(View.VISIBLE);
            }

            @Override
            public void onFailure(@NonNull Call<GetTaskStructureModel> call, @NonNull Throwable t) {
            }
        });
    }

    @SuppressLint("SetTextI18n")
    private static void loadSavedLabours(Context context, String device, DialogMeasurementLabourBinding dialogBinding) {
        ApiInterface apiInterface = RetrofitClient.getClient(context).create(ApiInterface.class);
        apiInterface.getLabourData(device).enqueue(new Callback<GetLabourDataModel>() {
            @Override
            public void onResponse(@NonNull Call<GetLabourDataModel> call, @NonNull Response<GetLabourDataModel> response) {
                if (response.code() != 200 || response.body() == null || response.body().getOutput() == null || response.body().getOutput().isEmpty()) {
                    return;
                }
                List<GetLabourDataModel.Labour> savedLabours = response.body().getOutput();
                LayoutInflater inflater = LayoutInflater.from(context);
                for (int i = 0; i < savedLabours.size(); i++) {
                    GetLabourDataModel.Labour saved = savedLabours.get(i);
                    Double quantity = saved.getQuantity();
                    ItemMeasurementStructureRowBinding rowBinding = ItemMeasurementStructureRowBinding.inflate(inflater, dialogBinding.savedLabourContainer, false);
                    rowBinding.structureIndexTv.setText(String.valueOf(i + 1));
                    rowBinding.structureNameTv.setText(saved.getName());
                    rowBinding.savedQtyTv.setText(quantity == null ? "0" : quantity % 1 == 0 ? String.valueOf(quantity.intValue()) : String.valueOf(quantity));
                    rowBinding.savedQtyTv.setVisibility(View.VISIBLE);
                    rowBinding.qtyStepperLayout.setVisibility(View.GONE);
                    rowBinding.structureUomTv.setText(saved.getUom() != null ? saved.getUom().toUpperCase(Locale.US) : "");
                    rowBinding.removeStructureBtn.setVisibility(View.GONE);
                    dialogBinding.savedLabourContainer.addView(rowBinding.getRoot());
                }
                dialogBinding.savedLabourCountTv.setText(savedLabours.size() + " saved");
                dialogBinding.savedLabourSection.setVisibility(View.VISIBLE);
            }

            @Override
            public void onFailure(@NonNull Call<GetLabourDataModel> call, @NonNull Throwable t) {
            }
        });
    }
    @SuppressLint("SetTextI18n")
    public static void materialDialog(Context context, String taskName, String taskId, String device, String filename, String workId, List<MaterialModel.Material> materials) {
        DialogMeasurementMaterialBinding dialogBinding = DialogMeasurementMaterialBinding.inflate(LayoutInflater.from(context));
        dialogBinding.taskNameTv.setText(taskName);
        dialogBinding.deviceChipTv.setText("Device  " + device);
        dialogBinding.fileNameTv.setText(filename);
        dialogBinding.selectedCountTv.setText("0 selected");
        dialogBinding.materialDropdownTv.setText("Select materials");
        dialogBinding.pendingCountTv.setText("0 new materials to save");
        dialogBinding.materialProgress.setVisibility(View.GONE);
        dialogBinding.noMaterialsTv.setVisibility(materials.isEmpty() ? View.VISIBLE : View.GONE);
        dialogBinding.materialDropdownContainer.setVisibility(View.VISIBLE);

        dialogBinding.materialDropdownTv.setOnClickListener(v -> {
            boolean isOpen = dialogBinding.materialDropdownContainer.getVisibility() == View.VISIBLE;
            dialogBinding.materialDropdownContainer.setVisibility(isOpen ? View.GONE : View.VISIBLE);
        });

        List<MaterialModel.Material> selectedMaterials = new ArrayList<>();
        LayoutInflater inflater = LayoutInflater.from(context);
        MaterialOptionAdapter[] adapterRef = new MaterialOptionAdapter[1];
        MaterialOptionAdapter.OnToggleListener onToggle = (material, checked) -> {
            LinearLayout selectedContainer = dialogBinding.selectedMaterialsContainer;
            if (checked) {
                selectedMaterials.add(material);
                ItemMeasurementStructureRowBinding rowBinding = ItemMeasurementStructureRowBinding.inflate(inflater, selectedContainer, false);
                rowBinding.structureNameTv.setText(material.getMaterialName());
                String uom = material.getMstStockUom() != null ? material.getMstStockUom().getUomCode() : null;
                rowBinding.structureUomTv.setText(uom != null ? uom.toUpperCase(Locale.US) : "");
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
                rowBinding.removeStructureBtn.setOnClickListener(x -> adapterRef[0].setChecked(material, false));
                rowBinding.getRoot().setTag(material);
                selectedContainer.addView(rowBinding.getRoot());
            } else {
                selectedMaterials.remove(material);
                for (int i = 0; i < selectedContainer.getChildCount(); i++) {
                    if (selectedContainer.getChildAt(i).getTag() == material) {
                        selectedContainer.removeViewAt(i);
                        break;
                    }
                }
            }
            for (int i = 0; i < selectedContainer.getChildCount(); i++) {
                ItemMeasurementStructureRowBinding.bind(selectedContainer.getChildAt(i)).structureIndexTv.setText(String.valueOf(i + 1));
            }
            int count = selectedMaterials.size();
            dialogBinding.selectedCountTv.setText(count + " selected");
            dialogBinding.materialDropdownTv.setText(count == 0 ? "Select materials" : count + " materials selected");
            dialogBinding.pendingCountTv.setText(count + " new materials to save");
        };

        MaterialOptionAdapter adapter = new MaterialOptionAdapter(materials, onToggle);
        adapterRef[0] = adapter;
        dialogBinding.materialOptionsRecycler.setAdapter(adapter);

        dialogBinding.materialSearchEdt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                int shown = adapter.filter(s.toString());
                dialogBinding.noMaterialsTv.setVisibility(shown == 0 ? View.VISIBLE : View.GONE);
            }
        });

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setView(dialogBinding.getRoot())
                .setCancelable(true)
                .create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        dialogBinding.backDialogIcon.setOnClickListener(v -> dialog.dismiss());
        dialogBinding.closeDialogIcon.setOnClickListener(v -> dialog.dismiss());
        dialogBinding.cancelMaterialBtn.setOnClickListener(v -> dialog.dismiss());
        dialogBinding.saveMaterialBtn.setOnClickListener(v -> saveMaterials(context, device, filename, workId, selectedMaterials, adapter, dialogBinding));
        dialog.show();
        loadSavedMaterials(context, device, filename, dialogBinding);
    }

    private static void saveMaterials(Context context, String device, String filename, String workId, List<MaterialModel.Material> selectedMaterials, MaterialOptionAdapter adapter, DialogMeasurementMaterialBinding dialogBinding) {
        if (selectedMaterials.isEmpty()) {
            Snackbar.make(dialogBinding.getRoot(), "Select at least one material", Snackbar.LENGTH_SHORT).show();
            return;
        }

        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("devicenumber", device);
        jsonObject.addProperty("devicetype", device.contains("_") ? device.substring(0, device.lastIndexOf('_')) : device);
        jsonObject.addProperty("filename", filename);
        try {
            jsonObject.addProperty("workid", Long.parseLong(workId.trim()));
        } catch (Exception e) {
            jsonObject.addProperty("workid", workId);
        }
        JsonArray materialsArray = new JsonArray();
        for (MaterialModel.Material m : selectedMaterials) {
            if (m.getQty() <= 0) {
                Snackbar.make(dialogBinding.getRoot(), "Enter quantity for " + m.getMaterialName(), Snackbar.LENGTH_SHORT).show();
                return;
            }
            JsonObject materialJson = new JsonObject();
            materialJson.addProperty("material_code", m.getMaterialCode());
            materialJson.addProperty("material_name", m.getMaterialName());
            materialJson.addProperty("quantity", m.getQty());
            Double rate = null;
            try {
                // if (m.getRate() != null) rate = Double.parseDouble(m.getRate());
                // save the same rate the user saw (falls back to mst_material_rates when the top-level rate is null)
                if (m.getDisplayRate() != null) rate = Double.parseDouble(m.getDisplayRate().replace("₹", "").trim());
            } catch (NumberFormatException ignored) {
            }
            materialJson.addProperty("rate", rate);
            materialJson.addProperty("uom_code", m.getMstStockUom() != null ? m.getMstStockUom().getUomCode() : null);
            materialJson.addProperty("remarks", "");
            materialsArray.add(materialJson);
        }
        jsonObject.add("materials", materialsArray);

        dialogBinding.saveMaterialBtn.setEnabled(false);
        ApiInterface apiInterface = RetrofitClient.getClient(context).create(ApiInterface.class);
        apiInterface.saveMaterial(jsonObject).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(@NonNull Call<JsonObject> call, @NonNull Response<JsonObject> response) {
                dialogBinding.saveMaterialBtn.setEnabled(true);
                JsonObject body = response.body();
                boolean failed = body != null && body.has("success") && !body.get("success").isJsonNull() && !body.get("success").getAsBoolean();
                if ((response.code() == 200 || response.code() == 201) && body != null && !failed) {
                    adapter.clearSelection();
                    dialogBinding.savedMaterialsContainer.removeAllViews();
                    loadSavedMaterials(context, device, filename, dialogBinding);
                    showSuccessPopup(context, body.has("message") && !body.get("message").isJsonNull() ? body.get("message").getAsString() : "Materials saved");
                } else {
                    Snackbar.make(dialogBinding.getRoot(), context.getString(R.string.error_msg), Snackbar.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
                dialogBinding.saveMaterialBtn.setEnabled(true);
                Snackbar.make(dialogBinding.getRoot(), context.getString(R.string.error_msg), Snackbar.LENGTH_SHORT).show();
            }
        });
    }

    @SuppressLint("SetTextI18n")
    private static void loadSavedMaterials(Context context, String device, String filename, DialogMeasurementMaterialBinding dialogBinding) {
        ApiInterface apiInterface = RetrofitClient.getClient(context).create(ApiInterface.class);
        apiInterface.getSavedMaterials(device).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(@NonNull Call<JsonObject> call, @NonNull Response<JsonObject> response) {
                if (response.code() != 200 || response.body() == null || !response.body().has("output") || !response.body().get("output").isJsonArray()) {
                    return;
                }
                JsonArray savedMaterials = response.body().getAsJsonArray("output");
                if (savedMaterials.size() == 0) return;
                LayoutInflater inflater = LayoutInflater.from(context);
                dialogBinding.savedMaterialsContainer.removeAllViews();
                for (int i = 0; i < savedMaterials.size(); i++) {
                    if (!savedMaterials.get(i).isJsonObject()) continue;
                    JsonObject saved = savedMaterials.get(i).getAsJsonObject();
                    String name = saved.has("material_name") && !saved.get("material_name").isJsonNull() ? saved.get("material_name").getAsString() : "-";
                    String qty = saved.has("quantity") && !saved.get("quantity").isJsonNull() ? saved.get("quantity").getAsString() : "0";
                    if (qty.endsWith(".0")) qty = qty.substring(0, qty.length() - 2);
                    String uom = saved.has("unit") && !saved.get("unit").isJsonNull() ? saved.get("unit").getAsString() : "";
                    ItemMeasurementStructureRowBinding rowBinding = ItemMeasurementStructureRowBinding.inflate(inflater, dialogBinding.savedMaterialsContainer, false);
                    rowBinding.structureIndexTv.setText(String.valueOf(i + 1));
                    rowBinding.structureNameTv.setText(name);
                    rowBinding.savedQtyTv.setText(qty);
                    rowBinding.savedQtyTv.setVisibility(View.VISIBLE);
                    rowBinding.qtyStepperLayout.setVisibility(View.GONE);
                    rowBinding.structureUomTv.setText(uom.toUpperCase(Locale.US));
                    rowBinding.removeStructureBtn.setVisibility(View.GONE);
                    dialogBinding.savedMaterialsContainer.addView(rowBinding.getRoot());
                }
                dialogBinding.savedMaterialsSection.setVisibility(View.VISIBLE);
            }

            @Override
            public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
            }
        });
    }

    public static void setDeviceRowLoading(View loader, boolean loading, View... buttons) {
        loader.setVisibility(loading ? View.VISIBLE : View.GONE);
        for (View button : buttons) {
            button.setEnabled(!loading);
            button.setAlpha(loading ? 0.6f : 1f);
        }
    }

    public static void showSuccessPopup(Context context, String message) {
        if (context instanceof Activity && (((Activity) context).isFinishing() || ((Activity) context).isDestroyed())) return;
        DialogSuccessPopupBinding popupBinding = DialogSuccessPopupBinding.inflate(LayoutInflater.from(context));
        popupBinding.successMessageTv.setText(message != null ? message : "Saved successfully");

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setView(popupBinding.getRoot())
                .setCancelable(true)
                .create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        dialog.show();

        ScaleAnimation scaleAnimation = new ScaleAnimation(
                0f, 1f, 0f, 1f,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f);
        scaleAnimation.setDuration(500);
        scaleAnimation.setInterpolator(new OvershootInterpolator());
        popupBinding.successIcon.startAnimation(scaleAnimation);

        // new Handler(Looper.getMainLooper()).postDelayed(dialog::dismiss, 1800);
        // close only if the popup is still on screen (back pressed within 1.8 s closes the screen and dismiss would crash)
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (dialog.isShowing() && dialog.getWindow() != null && dialog.getWindow().getDecorView().isAttachedToWindow()) dialog.dismiss();
        }, 1800);
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemScenarioListBinding binding;

        ViewHolder(ItemScenarioListBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        @SuppressLint("SetTextI18n")
        void bind(ScenarioRow item, boolean expanded, int position) {
            binding.fileNameTv.setText(safe(item.filename));
            binding.taskStatusTv.setText(capitalize(safe(item.status)));
            binding.taskStatusTv.setTextColor(statusTextColor(item.status));
            binding.taskUpdatedNameTv.setText(item.taskUpdatedName);
            // no task applied yet: hide the label and its empty value
            binding.taskUpdatedNameLabel.setVisibility(isEmpty(item.taskUpdatedName) ? View.GONE : View.VISIBLE);
            binding.taskUpdatedNameTv.setVisibility(isEmpty(item.taskUpdatedName) ? View.GONE : View.VISIBLE);
            binding.finalizeStatusTv.setText(item.finalizeStatus);

            boolean isHighlighted = !isEmpty(highlightFilename) && highlightFilename.equalsIgnoreCase(item.filename);
            binding.getRoot().setStrokeColor(context.getResources().getColor(isHighlighted ? R.color.green : R.color.nav_divider));

            boolean isEditMode = Mode != null && Mode.equalsIgnoreCase("Edit");
            binding.taskRowsSectionContainer.setVisibility(expanded && isEditMode ? View.VISIBLE : View.GONE);
            binding.detailsContainer.setVisibility(expanded && !isEditMode ? View.VISIBLE : View.GONE);
            binding.expandIcon.setImageResource(expanded ? R.drawable.down_arrow : R.drawable.right_arrow);

            if (expanded && Mode != null && Mode.equalsIgnoreCase("View") && orumanet != null) {
                binding.detailApplicationIdTv.setText(applicationId);
                binding.detailFeederIdTv.setText(orumanet.getFeederId());
                binding.detailPoleNoTv.setText(orumanet.getPoleNo());
                binding.detailLocationXTv.setText(String.valueOf(orumanet.getLocationX()));
                binding.detailLocationYTv.setText(String.valueOf(orumanet.getLocationY()));
                binding.detailConsumerDemandTv.setText(String.valueOf(orumanet.getConsumerDemand()));
                binding.detailDtrIdTv.setText(orumanet.getDtrId());
            }

            if (expanded && Mode != null && Mode.equalsIgnoreCase("Edit")) {
                bindTaskRows(item.tasks, item.filename);
            }

            binding.foldedLayout.setOnClickListener(v -> {
                int currentPosition = getBindingAdapterPosition();
                if (currentPosition == RecyclerView.NO_POSITION) return;
                if (expandedPositions.contains(currentPosition)) {
                    expandedPositions.remove(currentPosition);
                } else {
                    expandedPositions.add(currentPosition);
                }
                notifyItemChanged(currentPosition);
            });

            boolean isViewOnly;
            if (Mode != null && Mode.equalsIgnoreCase("Edit")) {
                binding.roleBtn.setText("Edit");
                isViewOnly = false;
            } else {
                binding.roleBtn.setText("View");
                isViewOnly = true;
            }

            if (isViewOnly) {
                binding.finalizeToggle.setVisibility(View.GONE);
            } else {
                binding.finalizeToggle.setVisibility(View.VISIBLE);
                boolean[] currentState = {"Done".equalsIgnoreCase(item.finalizeStatus)};
                setToggleState(binding, currentState[0], false);
                binding.finalizeToggle.setOnClickListener(v -> {
                    boolean newState = !currentState[0];
                    showButtonTooltip(binding.finalizeToggleThumb, newState ? "Finalize" : "Unfinalize");
                    if (newState) {
                        boolean ifFinalized = false;
                        // for (ScenarioRow row : items) {
                        for (ScenarioRow row : originalItems) { // all scenarios, not only the search results
                            if (!row.filename.equalsIgnoreCase(item.filename) && "Done".equalsIgnoreCase(row.finalizeStatus)) {
                                ifFinalized = true;
                                break;
                            }
                        }
                        if (ifFinalized) {
                            Snackbar.make(binding.getRoot(), "You have already finalized for this application id", Snackbar.LENGTH_SHORT).show();
                            return;
                        }
                        if (!ResponseDataUtils.checkInternetConnectionAndInternetAccess(context)) {
                            Snackbar.make(binding.getRoot(), context.getString(R.string.no_internet_connection), Snackbar.LENGTH_SHORT).show();
                            return;
                        }
                        checkSldUploadedAndFinalize(item, binding, currentState);
                    } else {
                        ConfirmDialog.show(context, "Unfinalize Scenario", "Are you sure you want to unfinalize " + item.filename + "?", () -> {
                            Runnable onApiSuccess = () -> {
                                currentState[0] = false;
                                setToggleState(binding, currentState[0], true);
                            };
                            unFinalizeSXST(item, onApiSuccess);
                        });
                    }
                });
            }

            binding.roleBtn.setOnClickListener(v -> {
                if (item.filename == null || item.filename.trim().isEmpty()) {
                    return;
                }
                // same as the Orumanet list: tells the map whether the Before load flow is already done for this file
                Args.setLoadFlowBeforeValidate(item.loadflowBefore);
                Intent intent = new Intent(context, MapActivity.class);
                if (Mode != null && Mode.equalsIgnoreCase("View")) {
                    intent.putExtra("Type", "Load");
                } else {
                    intent.putExtra("Type", "LoadEdit");
                }
                intent.putExtra("WorkId", applicationId);
                intent.putExtra("FileName", item.filename);
                intent.putExtra("location_x", X);
                intent.putExtra("location_y", Y);
                if (orumanet != null) {
                    intent.putExtra("application_id", orumanet.getApplicationId());
                    intent.putExtra("feeder_id", orumanet.getFeederId());
                    intent.putExtra("dtr_id", orumanet.getDtrId());
                    intent.putExtra("pole_no", orumanet.getPoleNo());
                    intent.putExtra("consumer_demand", String.valueOf(orumanet.getConsumerDemand()));
                }
                context.startActivity(intent);
            });

            binding.deleteProgress.setVisibility(View.GONE);
            binding.deleteBtn.setVisibility(isViewOnly ? View.GONE : View.VISIBLE);
            binding.deleteBtn.setOnClickListener(v ->
                    ConfirmDialog.show(context, "Delete Scenario", "Do you want to delete " + item.filename + "?",
                    () -> DeleteScenarioList(item, binding)));
        }

        private void bindTaskRows(List<TaskUsage> tasks, String filename) {
            binding.taskRowsContainer.removeAllViews();

            if (tasks.isEmpty()) {
                binding.noTasksTv.setVisibility(View.VISIBLE);
                return;
            }
            binding.noTasksTv.setVisibility(View.GONE);

            LayoutInflater inflater = LayoutInflater.from(context);
            for (TaskUsage task : tasks) {
                ItemTaskUsageRowBinding rowBinding = ItemTaskUsageRowBinding.inflate(inflater, binding.taskRowsContainer, false);
                rowBinding.taskNameRowTv.setText(task.taskName);
                rowBinding.usageBadgeTv.setText(context.getString(R.string.task_usage_count, task.deviceNumbers.size()));
                rowBinding.usageBadgeTv.setOnClickListener(v -> showDeviceListDialog(task, filename));

                binding.taskRowsContainer.addView(rowBinding.getRoot());
            }
        }

        private void showDeviceListDialog(TaskUsage task, String filename) {
            DialogTaskDevicesBinding dialogBinding = DialogTaskDevicesBinding.inflate(LayoutInflater.from(context));
            dialogBinding.taskDevicesTitleTv.setText(task.taskName);

            if (task.deviceNumbers.isEmpty()) {
                TextView emptyTv = new TextView(context);
                emptyTv.setText("No devices linked to this task");
                emptyTv.setTextColor(Color.parseColor("#7A889D"));
                emptyTv.setTextSize(12);
                dialogBinding.deviceListContainer.addView(emptyTv);
            } else {
                // task id of THIS task from the task master (prefManager.getStructureTaskId() was the last task picked on the map)
                final String[] taskId = {null};
                JsonObject taskJson = new JsonObject();
                taskJson.addProperty("type", "task");
                RetrofitClient.getClient(context).create(ApiInterface.class).getTaskList(taskJson).enqueue(new Callback<TaskListModel>() {
                    @Override
                    public void onResponse(@NonNull Call<TaskListModel> call, @NonNull Response<TaskListModel> response) {
                        if (response.code() != 200 || response.body() == null || response.body().getOutput() == null) return;
                        for (TaskListModel.Task t : response.body().getOutput()) {
                            if (t.getTaskName() != null && t.getTaskName().trim().equalsIgnoreCase(task.taskName)) {
                                taskId[0] = t.getTaskId();
                                break;
                            }
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<TaskListModel> call, @NonNull Throwable t) {
                    }
                });
                LayoutInflater inflater = LayoutInflater.from(context);
                for (String device : task.deviceNumbers) {
                    ItemDeviceRowBinding deviceRowBinding = ItemDeviceRowBinding.inflate(inflater, dialogBinding.deviceListContainer, false);
                    deviceRowBinding.deviceNameTv.setText(device);
                    // deviceRowBinding.structureBtn.setOnClickListener(v -> {
                    //     getStructureList(task.taskName, deviceRowBinding, filename);
                    // });
                    // deviceRowBinding.materialBtn.setOnClickListener(v -> {
                    //     getMaterialList(task.taskName, deviceRowBinding, filename);
                    // });
                    // deviceRowBinding.labourBtn.setOnClickListener(v -> {
                    //     getLabourList(task.taskName, deviceRowBinding, filename);
                    // });
                    deviceRowBinding.structureBtn.setOnClickListener(v -> {
                        if (taskId[0] == null) { Snackbar.make(dialogBinding.getRoot(), "Task not found in task master", Snackbar.LENGTH_SHORT).show(); return; }
                        getStructureList(task.taskName, taskId[0], deviceRowBinding, filename);
                    });
                    deviceRowBinding.materialBtn.setOnClickListener(v -> {
                        if (taskId[0] == null) { Snackbar.make(dialogBinding.getRoot(), "Task not found in task master", Snackbar.LENGTH_SHORT).show(); return; }
                        getMaterialList(task.taskName, taskId[0], deviceRowBinding, filename);
                    });
                    deviceRowBinding.labourBtn.setOnClickListener(v -> {
                        if (taskId[0] == null) { Snackbar.make(dialogBinding.getRoot(), "Task not found in task master", Snackbar.LENGTH_SHORT).show(); return; }
                        getLabourList(task.taskName, taskId[0], deviceRowBinding, filename);
                    });
                    dialogBinding.deviceListContainer.addView(deviceRowBinding.getRoot());
                }
            }

            AlertDialog dialog = new AlertDialog.Builder(context)
                    .setView(dialogBinding.getRoot())
                    .setCancelable(true)
                    .create();
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }
            dialogBinding.closeTaskDevicesIcon.setOnClickListener(v -> dialog.dismiss());
            dialog.show();
        }

        private void getStructureList(String taskName, String taskId, ItemDeviceRowBinding deviceRowBinding, String filename) {
            setDeviceRowLoading(deviceRowBinding.deviceLoader, true, deviceRowBinding.structureBtn, deviceRowBinding.materialBtn, deviceRowBinding.labourBtn);
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("type", "structure");
            // jsonObject.addProperty("task_id", prefManager.getStructureTaskId());
            jsonObject.addProperty("task_id", taskId);
            ApiInterface apiInterface = RetrofitClient.getClient(context).create(ApiInterface.class);
            apiInterface.getStructureList(jsonObject).enqueue(new Callback<StructureListModel>() {
                @Override
                public void onResponse(@NonNull Call<StructureListModel> call, @NonNull Response<StructureListModel> response) {
                    setDeviceRowLoading(deviceRowBinding.deviceLoader, false, deviceRowBinding.structureBtn, deviceRowBinding.materialBtn, deviceRowBinding.labourBtn);
                    if (response.code() != 200 || response.body() == null || response.body().getOutput() == null) {
                        Snackbar.make(binding.getRoot(), context.getString(R.string.error_msg), Snackbar.LENGTH_SHORT).show();
                        return;
                    }
                    structureDialog(context, taskName, taskId, deviceRowBinding.deviceNameTv.getText().toString(), filename, response.body().getOutput());
                }

                @Override
                public void onFailure(@NonNull Call<StructureListModel> call, @NonNull Throwable t) {
                    setDeviceRowLoading(deviceRowBinding.deviceLoader, false, deviceRowBinding.structureBtn, deviceRowBinding.materialBtn, deviceRowBinding.labourBtn);
                    Snackbar.make(binding.getRoot(), context.getString(R.string.error_msg), Snackbar.LENGTH_SHORT).show();
                }
            });
        }

        private void getLabourList(String taskName, String taskId, ItemDeviceRowBinding deviceRowBinding, String filename) {
            setDeviceRowLoading(deviceRowBinding.deviceLoader, true, deviceRowBinding.structureBtn, deviceRowBinding.materialBtn, deviceRowBinding.labourBtn);
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("type", "labour");
            ApiInterface apiInterface = RetrofitClient.getClient(context).create(ApiInterface.class);
            apiInterface.getLabourList(jsonObject).enqueue(new Callback<LabourListModel>() {
                @Override
                public void onResponse(@NonNull Call<LabourListModel> call, @NonNull Response<LabourListModel> response) {
                    setDeviceRowLoading(deviceRowBinding.deviceLoader, false, deviceRowBinding.structureBtn, deviceRowBinding.materialBtn, deviceRowBinding.labourBtn);
                    if (response.code() != 200 || response.body() == null || response.body().getOutput() == null) {
                        Snackbar.make(binding.getRoot(), context.getString(R.string.error_msg), Snackbar.LENGTH_SHORT).show();
                        return;
                    }
                    labourDialog(context, taskName, taskId, deviceRowBinding.deviceNameTv.getText().toString(), filename, response.body().getOutput());
                }

                @Override
                public void onFailure(@NonNull Call<LabourListModel> call, @NonNull Throwable t) {
                    setDeviceRowLoading(deviceRowBinding.deviceLoader, false, deviceRowBinding.structureBtn, deviceRowBinding.materialBtn, deviceRowBinding.labourBtn);
                    Snackbar.make(binding.getRoot(), context.getString(R.string.error_msg), Snackbar.LENGTH_SHORT).show();
                }
            });
        }

        private void getMaterialList(String taskName, String taskId, ItemDeviceRowBinding deviceRowBinding, String filename) {
            setDeviceRowLoading(deviceRowBinding.deviceLoader, true, deviceRowBinding.structureBtn, deviceRowBinding.materialBtn, deviceRowBinding.labourBtn);
            ApiInterface apiInterface = RetrofitClient.getClient(context).create(ApiInterface.class);
            apiInterface.getMaterials(null).enqueue(new Callback<JsonObject>() {
                @Override
                public void onResponse(@NonNull Call<JsonObject> call, @NonNull Response<JsonObject> response) {
                    setDeviceRowLoading(deviceRowBinding.deviceLoader, false, deviceRowBinding.structureBtn, deviceRowBinding.materialBtn, deviceRowBinding.labourBtn);
                    if (response.code() != 200 || response.body() == null) {
                        Snackbar.make(binding.getRoot(), context.getString(R.string.error_msg), Snackbar.LENGTH_SHORT).show();
                        return;
                    }
                    JsonObject body = response.body();
                    JsonObject source = body.has("result_data") && body.get("result_data").isJsonObject() ? body.getAsJsonObject("result_data") : body;
                    List<MaterialModel.Material> materials = new ArrayList<>();
                    Gson gson = new Gson();
                    for (Map.Entry<String, JsonElement> entry : source.entrySet()) {
                        if (entry.getValue().isJsonArray()) {
                            for (JsonElement element : entry.getValue().getAsJsonArray()) {
                                if (element.isJsonObject()) materials.add(gson.fromJson(element, MaterialModel.Material.class));
                            }
                            break;
                        }
                    }
                    materialDialog(context, taskName, taskId, deviceRowBinding.deviceNameTv.getText().toString(), filename, applicationId, materials);
                }

                @Override
                public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
                    setDeviceRowLoading(deviceRowBinding.deviceLoader, false, deviceRowBinding.structureBtn, deviceRowBinding.materialBtn, deviceRowBinding.labourBtn);
                    Snackbar.make(binding.getRoot(), context.getString(R.string.error_msg), Snackbar.LENGTH_SHORT).show();
                }
            });
        }

        private void checkSldUploadedAndFinalize(ScenarioRow item, ItemScenarioListBinding binding, boolean[] currentState) {
            binding.finalizeToggle.setEnabled(false);
            binding.finalizeToggle.setAlpha(0.5f);

            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("workid", applicationId);
            jsonObject.addProperty("filename", item.filename);

            ApiInterface apiInterface = RetrofitClient.getClient(context).create(ApiInterface.class);
            apiInterface.checkSldUploaded(jsonObject).enqueue(new Callback<CheckSldUploadedModel>() {
                @Override
                public void onResponse(@NonNull Call<CheckSldUploadedModel> call, @NonNull Response<CheckSldUploadedModel> response) {
                    binding.finalizeToggle.setEnabled(true);
                    binding.finalizeToggle.setAlpha(1f);

                    if (response.code() == 200 && response.body() != null) {
                        CheckSldUploadedModel model = response.body();
                        if (model.isUploaded()) {
                            ConfirmDialog.show(context, "Finalize Scenario", "Are you sure you want to finalize " + item.filename + "?", () -> {
                                Runnable onApiSuccess = () -> {
                                    currentState[0] = true;
                                    setToggleState(binding, currentState[0], true);
                                };
                                finalizeSXST(item, onApiSuccess);
                            });
                        } else {
                            String message = model.getMessage();
                            if (message == null || message.trim().isEmpty()) {
                                message = "No SLD document uploaded for workid '" + applicationId + "' and filename '" + item.filename + "'.";
                            }
                            ConfirmDialog.show(context, "SLD Upload Required", message, () -> {});
                        }
                    } else {
                        String errorMsg = "Unable to verify SLD upload status. Please try again.";
                        try {
                            if (response.errorBody() != null) {
                                JsonObject err = new Gson().fromJson(response.errorBody().charStream(), JsonObject.class);
                                if (err != null && err.has("message") && !err.get("message").getAsString().trim().isEmpty()) {
                                    errorMsg = err.get("message").getAsString();
                                } else if (err != null && err.has("error") && !err.get("error").getAsString().trim().isEmpty()) {
                                    // Gateway 500: {"error":"Internal Server Error","message":""}
                                    errorMsg = err.get("error").getAsString();
                                }
                            }
                        } catch (Exception ignored) {
                        }
                        Snackbar.make(binding.getRoot(), errorMsg, Snackbar.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<CheckSldUploadedModel> call, @NonNull Throwable t) {
                    binding.finalizeToggle.setEnabled(true);
                    binding.finalizeToggle.setAlpha(1f);
                    Snackbar.make(binding.getRoot(), context.getString(R.string.error_msg), Snackbar.LENGTH_SHORT).show();
                }
            });
        }

        private void finalizeSXST(ScenarioRow item, @Nullable Runnable onSuccess) {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("workid", applicationId);
            jsonObject.addProperty("filename", item.filename);
            jsonObject.addProperty("finalize_status", "Done");
            jsonObject.addProperty("network_id", orumanet != null ? orumanet.getFeederId() : "");
            jsonObject.addProperty("user_id", prefManager.getUserType());
            jsonObject.addProperty("request_number", prefManager.getRequestNumber(applicationId));
            jsonObject.addProperty("requested_by", prefManager.getUserType());
            binding.finalizeToggle.setEnabled(false);
            binding.finalizeToggle.setAlpha(0.5f);
            ApiInterface apiInterface = RetrofitClient.getClient(context).create(ApiInterface.class);
            apiInterface.finalizeSXST(jsonObject).enqueue(new Callback<FinalizeSXSTModel>() {
                @Override
                public void onResponse(@NonNull Call<FinalizeSXSTModel> call, @NonNull Response<FinalizeSXSTModel> response) {
                    binding.finalizeToggle.setEnabled(true);
                    binding.finalizeToggle.setAlpha(1f);
                    if (response.code() == 200 && response.body() != null && response.body().getOutput() != null
                            && Boolean.TRUE.equals(response.body().getOutput().getSuccess())) {
                        showSuccessPopup(context, "Finalize status updated to 'Done'");
                        if (onSuccess != null) {
                            onSuccess.run();
                        }
                        if (onFinalizeSuccess != null) {
                            onFinalizeSuccess.run();
                        }
                    }  else {
                        Snackbar.make(binding.getRoot(), finalizeErrorMessage(response, "Finalize failed, please try again"), Snackbar.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<FinalizeSXSTModel> call, @NonNull Throwable t) {
                    binding.finalizeToggle.setEnabled(true);
                    binding.finalizeToggle.setAlpha(1f);
                    Snackbar.make(binding.getRoot(), context.getString(R.string.error_msg), Snackbar.LENGTH_SHORT).show();
                }
            });
        }

        private String finalizeErrorMessage(Response<FinalizeSXSTModel> response, String fallback) {
            try {
                FinalizeSXSTModel model = response.body();
                if (model == null && response.errorBody() != null) {
                    model = new Gson().fromJson(response.errorBody().charStream(), FinalizeSXSTModel.class);
                }
                if (model != null && model.getOutput() != null && model.getOutput().getDmsUploadResponse() != null
                        && model.getOutput().getDmsUploadResponse().getMessage() != null) {
                    return model.getOutput().getDmsUploadResponse().getMessage();
                }
                if (model != null && model.getMessage() != null) {
                    return model.getMessage();
                }
            } catch (Exception e) {
                Log.d("Finalize", String.valueOf(e.getMessage()));
            }
            return fallback;
        }

        private void unFinalizeSXST(ScenarioRow item, @Nullable Runnable onSuccess) {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("workid", applicationId);
            jsonObject.addProperty("filename", item.filename);
            jsonObject.addProperty("finalize_status", "Pending");
            jsonObject.addProperty("network_id", orumanet != null ? orumanet.getFeederId() : "");
            jsonObject.addProperty("user_id", prefManager.getUserType());
            jsonObject.addProperty("request_number", prefManager.getRequestNumber(applicationId));
            jsonObject.addProperty("requested_by", prefManager.getUserType());
            binding.finalizeToggle.setEnabled(false);
            binding.finalizeToggle.setAlpha(0.5f);
            ApiInterface apiInterface = RetrofitClient.getClient(context).create(ApiInterface.class);
            apiInterface.finalizeSXST(jsonObject).enqueue(new Callback<FinalizeSXSTModel>() {
                @Override
                public void onResponse(@NonNull Call<FinalizeSXSTModel> call, @NonNull Response<FinalizeSXSTModel> response) {
                    binding.finalizeToggle.setEnabled(true);
                    binding.finalizeToggle.setAlpha(1f);
                    if (response.code() == 200 && response.body() != null && response.body().getOutput() != null
                            && Boolean.TRUE.equals(response.body().getOutput().getSuccess())) {
                        showSuccessPopup(context, "Finalize status updated to 'Pending'");
                        if (onSuccess != null) {
                            onSuccess.run();
                        }
                        if (onFinalizeSuccess != null) {
                            onFinalizeSuccess.run();
                        }
                    }  else {
                        Snackbar.make(binding.getRoot(), finalizeErrorMessage(response, "Unfinalize failed, please try again"), Snackbar.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<FinalizeSXSTModel> call, @NonNull Throwable t) {
                    binding.finalizeToggle.setEnabled(true);
                    binding.finalizeToggle.setAlpha(1f);
                    Snackbar.make(binding.getRoot(), context.getString(R.string.error_msg), Snackbar.LENGTH_SHORT).show();
                }
            });
        }

    }
}
