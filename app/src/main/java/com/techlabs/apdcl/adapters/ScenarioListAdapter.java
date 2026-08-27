package com.techlabs.apdcl.adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.databinding.ItemScenarioListBinding;
import com.techlabs.apdcl.models.sxst.ScenarioListModel;
import com.techlabs.apdcl.view.activity.MapActivity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class ScenarioListAdapter extends RecyclerView.Adapter<ScenarioListAdapter.ViewHolder> {

    private final Context context;
    private final List<ScenarioListModel.Output> items;
    private final List<ScenarioListModel.Output> originalItems;
    private final Set<Integer> expandedPositions = new HashSet<>();
    private PrefManager prefManager;

    public ScenarioListAdapter(Context context, List<ScenarioListModel.Output> items) {
        this.context = context;
        this.items = new ArrayList<>(items);
        this.originalItems = new ArrayList<>(items);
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
            for (ScenarioListModel.Output item : originalItems) {
                String fileName = safe(item.getFileName()).toLowerCase(Locale.US);
                String applicationId = safe(item.getApplicationId()).toLowerCase(Locale.US);
                if (fileName.contains(lower) || applicationId.contains(lower)) {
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

    private int finaliseColor(String finalizeStatus) {
        if (finalizeStatus == null) {
            return Color.parseColor("#FFC107");
        }
        switch (finalizeStatus.trim().toLowerCase(Locale.US)) {
            case "pending":
            default:
                return Color.parseColor("#FFC107");
        }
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
        void bind(ScenarioListModel.Output item, boolean expanded, int position) {
            binding.fileNameTv.setText("File Name : " + safe(item.getFileName()));
            binding.applicationIdTv.setText(safe(item.getApplicationId()));
            binding.taskNameTv.setText(safe(item.getTaskName()));
            binding.feederIdTv.setText(safe(item.getFeederId()));
            binding.workIdTv.setText(safe(item.getWorkId()));
            binding.taskIdTv.setText(safe(item.getTaskId()));
            binding.finalizeStatusTv.setText(safe(item.getFinalizeStatus()));
            binding.finalizeStatusTv.setTextColor(statusTextColor(item.getFinalizeStatus()));
            binding.dtrIdTv.setText(safe(item.getDtrId()));
            binding.poleNoTv.setText(safe(item.getPoleNo()));
            binding.fileUrlTv.setText(safe(item.getFileUrl()));

            String taskStatus = item.getTaskStatus();
            binding.taskStatusTv.setText(safe(taskStatus));
            binding.taskStatusTv.setTextColor(statusTextColor(taskStatus));

            binding.finaliseBtn.setBackgroundTintList(ColorStateList.valueOf(finaliseColor(item.getFinalizeStatus())));

            String taskUpdatedName = item.getTaskUpdatedName();
            if (taskUpdatedName != null && !taskUpdatedName.trim().isEmpty()) {
                binding.taskUpdatedNameRow.setVisibility(View.VISIBLE);
                binding.taskUpdatedNameTv.setText(taskUpdatedName.trim());
            } else {
                binding.taskUpdatedNameRow.setVisibility(View.GONE);
            }

            String consumerDemand = item.getConsumerDemand();
            if (consumerDemand != null && !consumerDemand.trim().isEmpty()) {
                binding.consumerDemandRow.setVisibility(View.VISIBLE);
                binding.consumerDemandTv.setText(consumerDemand.trim());
            } else {
                binding.consumerDemandRow.setVisibility(View.GONE);
            }

            if (item.getOrumanet() != null) {
                binding.locationRow.setVisibility(View.VISIBLE);
                binding.locationTv.setText("X: " + safe(item.getOrumanet().getLocationX()) + " , Y: " + safe(item.getOrumanet().getLocationY()));
            } else {
                binding.locationRow.setVisibility(View.GONE);
            }

            if (item.getSamagra() != null) {
                binding.empCodeRow.setVisibility(View.VISIBLE);
                binding.empCodeTv.setText(safe(item.getSamagra().getEmpCode()));
            } else {
                binding.empCodeRow.setVisibility(View.GONE);
            }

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

            binding.viewBtn.setOnClickListener(v -> {
                if (item.getId() == null) {
                    return;
                }
                Intent intent = new Intent(context, MapActivity.class);
                intent.putExtra("Type", "NSC");
                intent.putExtra("ID", String.valueOf(item.getId()));
                intent.putExtra("WorkId", item.getApplicationId());
                intent.putExtra("FileName", item.getFileName());
                prefManager.setEditMode("NSC");
                context.startActivity(intent);
            });

            binding.deleteBtn.setOnClickListener(v ->
                    Snackbar.make(binding.getRoot(), "Delete is not available yet", Snackbar.LENGTH_SHORT).show());

            binding.finaliseBtn.setOnClickListener(v ->
                    Snackbar.make(binding.getRoot(), "Finalise is not available yet", Snackbar.LENGTH_SHORT).show());
        }
    }
}
