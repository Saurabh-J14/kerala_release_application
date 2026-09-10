package com.techlabs.apdcl.adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.databinding.ItemScenarioListBinding;
import com.techlabs.apdcl.models.sxst.ScenarioListModel;
import com.techlabs.apdcl.view.activity.MapActivity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class ScenarioListAdapter extends RecyclerView.Adapter<ScenarioListAdapter.ViewHolder> {

    private final Context context;
    private final List<ScenarioListModel.Scenario> items;
    private final List<ScenarioListModel.Scenario> originalItems;
    private final Set<Integer> expandedPositions = new HashSet<>();
    private PrefManager prefManager;
    private final String Mode;
    private final String X;
    private final String Y;
    private final String applicationId;
    private final ScenarioListModel.Orumanet orumanet;

    public ScenarioListAdapter(Context context, ScenarioListModel.Output output, String Mode, String X, String Y) {
        this.context = context;
        List<ScenarioListModel.Scenario> scenarioList = output.getScenario() != null ? output.getScenario() : new ArrayList<>();
        List<ScenarioListModel.Scenario> deduped = dedupeAndMergeByFilename(scenarioList);
        this.items = new ArrayList<>(deduped);
        this.originalItems = new ArrayList<>(deduped);
        this.Mode = Mode;
        this.X = X;
        this.Y = Y;
        String responseApplicationId = output.getApplicationId();
        this.applicationId = (responseApplicationId != null && !responseApplicationId.trim().isEmpty())
                ? responseApplicationId
                : new PrefManager(context).getApplicationID();
        this.orumanet = (output.getOrumanet() != null && !output.getOrumanet().isEmpty()) ? output.getOrumanet().get(0) : null;
    }

    private static List<ScenarioListModel.Scenario> dedupeAndMergeByFilename(List<ScenarioListModel.Scenario> source) {
        LinkedHashMap<String, List<ScenarioListModel.Scenario>> grouped = new LinkedHashMap<>();
        for (ScenarioListModel.Scenario scenario : source) {
            String filename = scenario.getFilename();
            if (filename == null) continue;
            grouped.computeIfAbsent(filename, key -> new ArrayList<>()).add(scenario);
        }

        List<ScenarioListModel.Scenario> result = new ArrayList<>();
        for (List<ScenarioListModel.Scenario> group : grouped.values()) {
            List<ScenarioListModel.Scenario> usedEntries = new ArrayList<>();
            for (ScenarioListModel.Scenario scenario : group) {
                if ("used".equalsIgnoreCase(scenario.getTaskStatus())) {
                    usedEntries.add(scenario);
                }
            }

            if (usedEntries.isEmpty()) {
                result.add(group.get(0));
                continue;
            }

            ScenarioListModel.Scenario merged = usedEntries.get(0);
            LinkedHashSet<String> mergedDeviceNumbers = new LinkedHashSet<>();
            String taskUpdatedName = null;
            for (ScenarioListModel.Scenario used : usedEntries) {
                if (used.getDeviceNumbers() != null) {
                    mergedDeviceNumbers.addAll(used.getDeviceNumbers());
                }
                String candidateName = used.getTaskUpdatedName();
                if (taskUpdatedName == null && candidateName != null && !candidateName.trim().isEmpty()
                        && !candidateName.trim().equalsIgnoreCase(used.getFilename())) {
                    taskUpdatedName = candidateName.trim();
                }
            }
            merged.setTaskUpdatedName(taskUpdatedName != null ? taskUpdatedName : usedEntries.get(0).getTaskUpdatedName());
            merged.setDeviceNumber(String.join(", ", mergedDeviceNumbers));
            merged.setDeviceNumbers(new ArrayList<>(mergedDeviceNumbers));
            result.add(merged);
        }
        return result;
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
            for (ScenarioListModel.Scenario item : originalItems) {
                String fileName = safe(item.getFilename()).toLowerCase(Locale.US);
                String taskUpdatedName = safe(item.getTaskUpdatedName()).toLowerCase(Locale.US);
                if (fileName.contains(lower) || taskUpdatedName.contains(lower)) {
                    items.add(item);
                }
            }
        }
        expandedPositions.clear();
        notifyDataSetChanged();
    }

    private String safe(String value) {
        return value == null || value.trim().isEmpty() ? "UNDEFINED" : value.trim();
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

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemScenarioListBinding binding;

        ViewHolder(ItemScenarioListBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        @SuppressLint("SetTextI18n")
        void bind(ScenarioListModel.Scenario item, boolean expanded, int position) {
            binding.fileNameTv.setText("File Name : " + safe(item.getFilename()));
            binding.applicationIdTv.setText(safe(applicationId));
            binding.taskNameTv.setText(safe(item.getTaskUpdatedName()));
            binding.feederIdTv.setText(orumanet != null ? safe(orumanet.getFeederId()) : "UNDEFINED");
            binding.appIdTv.setText(safe(applicationId));
            binding.taskIdTv.setText(safe(item.getDeviceId()));
            binding.finalizeStatusTv.setText(safe(item.getFinalizeStatus()));
            binding.finalizeStatusTv.setTextColor(statusTextColor(item.getFinalizeStatus()));
            binding.dtrIdTv.setText(orumanet != null ? safe(orumanet.getDtrId()) : "UNDEFINED");
            binding.poleNoTv.setText(orumanet != null ? safe(orumanet.getPoleNo()) : "UNDEFINED");
            binding.fileUrlTv.setText(safe(item.getDeviceNumber()));

            String taskStatus = item.getTaskStatus();
            binding.taskStatusTv.setText(safe(taskStatus));
            binding.taskStatusTv.setTextColor(statusTextColor(taskStatus));

            String taskUpdatedName = item.getTaskUpdatedName();
            if (taskUpdatedName != null && !taskUpdatedName.trim().isEmpty()) {
                binding.taskUpdatedNameRow.setVisibility(View.VISIBLE);
                binding.taskUpdatedNameTv.setText(taskUpdatedName.trim());
            } else {
                binding.taskUpdatedNameRow.setVisibility(View.GONE);
            }

            if (orumanet != null && orumanet.getConsumerDemand() != null) {
                binding.consumerDemandRow.setVisibility(View.VISIBLE);
                binding.consumerDemandTv.setText(String.valueOf(orumanet.getConsumerDemand()));
            } else {
                binding.consumerDemandRow.setVisibility(View.GONE);
            }

            if (orumanet != null && orumanet.getLocationX() != null && orumanet.getLocationY() != null) {
                binding.locationRow.setVisibility(View.VISIBLE);
                binding.locationTv.setText("X: " + orumanet.getLocationX() + " , Y: " + orumanet.getLocationY());
            } else {
                binding.locationRow.setVisibility(View.GONE);
            }

            binding.empCodeRow.setVisibility(View.GONE);

            binding.detailsContainer.setVisibility(expanded ? View.VISIBLE : View.GONE);
            binding.expandIcon.setImageResource(expanded ? R.drawable.down_arrow : R.drawable.right_arrow);

            binding.foldedLayout.setOnClickListener(v -> {
                if (expandedPositions.contains(position)) {
                    expandedPositions.remove(position);
                } else {
                    expandedPositions.add(position);
                }
                notifyItemChanged(position);
            });

            if (Mode.equalsIgnoreCase("Edit")) {
                binding.roleBtn.setText("Edit");
            } else {
                binding.roleBtn.setText("View");
            }

            binding.roleBtn.setOnClickListener(v -> {
                if (item.getFilename() == null || item.getFilename().trim().isEmpty()) {
                    return;
                }
                Intent intent = new Intent(context, MapActivity.class);
                if (Mode.equalsIgnoreCase("View")) {
                    intent.putExtra("Type", "Load");
                } else {
                    intent.putExtra("Type", "LoadEdit");
                }
                intent.putExtra("WorkId", applicationId);
                intent.putExtra("FileName", item.getFilename());
                intent.putExtra("location_x", X);
                intent.putExtra("location_y", Y);
                context.startActivity(intent);
            });

        }
    }
}
