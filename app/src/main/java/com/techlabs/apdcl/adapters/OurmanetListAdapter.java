package com.techlabs.apdcl.adapters;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.databinding.ItemScenarioNetworkRowBinding;
import com.techlabs.apdcl.models.DeleteSXSTModel;
import com.techlabs.apdcl.models.sxst.OurmanetNetworkListModel;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;
import com.techlabs.apdcl.view.activity.MapActivity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OurmanetListAdapter extends RecyclerView.Adapter<OurmanetListAdapter.ViewHolder> {

    private final Context context;
    private final String Mode;
    private final String X;
    private final String Y;
    private final List<ScenarioRow> items;
    private final List<ScenarioRow> originalItems;
    private final Set<Integer> expandedPositions = new HashSet<>();

    private static class ScenarioRow {
        final String applicationId;
        final String filename;
        final String status;
        final String feederId;
        final String dtrId;
        final String poleNo;
        final String locationX;
        final String locationY;
        final String consumerDemand;
        final String taskUpdatedName;
        final String finalizeStatus;

        ScenarioRow(String applicationId, String filename, String status, String feederId, String dtrId,
                    String poleNo, String locationX, String locationY, String consumerDemand,
                    String taskUpdatedName, String finalizeStatus) {
            this.applicationId = applicationId;
            this.filename = filename;
            this.status = status;
            this.feederId = feederId;
            this.dtrId = dtrId;
            this.poleNo = poleNo;
            this.locationX = locationX;
            this.locationY = locationY;
            this.consumerDemand = consumerDemand;
            this.taskUpdatedName = taskUpdatedName;
            this.finalizeStatus = finalizeStatus;
        }
    }

    public OurmanetListAdapter(Context context, List<OurmanetNetworkListModel.Item> output, String Mode, String X, String Y) {
        this.context = context;
        this.Mode = Mode;
        this.X = X;
        this.Y = Y;

        List<ScenarioRow> rows = buildScenarioRows(output != null ? output : new ArrayList<>());
        this.items = new ArrayList<>(rows);
        this.originalItems = new ArrayList<>(rows);
    }

    private static List<ScenarioRow> buildScenarioRows(List<OurmanetNetworkListModel.Item> source) {
        LinkedHashMap<String, List<OurmanetNetworkListModel.Item>> rowsByFilename = new LinkedHashMap<>();
        for (OurmanetNetworkListModel.Item item : source) {
            String filename = item.getFileName();
            if (filename == null) continue;
            rowsByFilename.computeIfAbsent(filename, key -> new ArrayList<>()).add(item);
        }

        List<ScenarioRow> result = new ArrayList<>();
        for (Map.Entry<String, List<OurmanetNetworkListModel.Item>> entry : rowsByFilename.entrySet()) {
            result.add(buildScenarioRow(entry.getKey(), entry.getValue()));
        }
        return result;
    }

    private static ScenarioRow buildScenarioRow(String filename, List<OurmanetNetworkListModel.Item> group) {
        OurmanetNetworkListModel.Item used = null;
        for (OurmanetNetworkListModel.Item item : group) {
            if ("used".equalsIgnoreCase(item.getTaskStatus())) {
                used = item;
                break;
            }
        }
        OurmanetNetworkListModel.Item primary = used != null ? used : group.get(0);
        String status = used != null ? "used" : (isEmpty(primary.getFinalizeStatus()) ? "Pending" : primary.getFinalizeStatus().trim());

        OurmanetNetworkListModel.Orumanet orumanet = primary.getOrumanet();
        return new ScenarioRow(
                primary.getApplicationId(),
                filename,
                status,
                orumanet != null ? safe(orumanet.getFeederId()) : safe(primary.getFeederId()),
                orumanet != null ? safe(orumanet.getDtrId()) : safe(primary.getDtrId()),
                orumanet != null ? safe(orumanet.getPoleNo()) : safe(primary.getPoleNo()),
                orumanet != null ? safe(orumanet.getLocationX()) : "-",
                orumanet != null ? safe(orumanet.getLocationY()) : "-",
                orumanet != null ? safe(orumanet.getConsumerDemand()) : safe(primary.getConsumerDemand()),
                safe(primary.getTaskUpdatedName()),
                safe(primary.getFinalizeStatus())
        );
    }

    private static boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static String safe(String value) {
        return isEmpty(value) ? "-" : value.trim();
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

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemScenarioNetworkRowBinding binding = ItemScenarioNetworkRowBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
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

    private void confirmDelete(ScenarioRow item, ItemScenarioNetworkRowBinding binding) {
        new AlertDialog.Builder(context)
                .setTitle("Delete")
                .setMessage("Do you want to delete " + item.filename + "?")
                .setPositiveButton("Yes", (d, w) -> DeleteScenarioList(item, binding))
                .setNegativeButton("No", (d, w) -> d.dismiss())
                .show();
    }

    private void DeleteScenarioList(ScenarioRow item, ItemScenarioNetworkRowBinding binding) {
        binding.deleteBtn.setVisibility(View.GONE);
        binding.deleteProgress.setVisibility(View.VISIBLE);

        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("application_id", item.applicationId);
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
                        notifyItemRemoved(position);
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

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemScenarioNetworkRowBinding binding;

        ViewHolder(ItemScenarioNetworkRowBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        @SuppressLint("SetTextI18n")
        void bind(ScenarioRow item, boolean expanded, int position) {
            binding.scenarioFileNameTv.setText(safe(item.filename));
            binding.scenarioStatusTv.setText(capitalize(safe(item.status)));
            binding.scenarioStatusTv.setTextColor(statusTextColor(item.status));
            binding.scenarioApplicationIdTv.setText(safe(item.applicationId));
            binding.scenarioFeederIdTv.setText(item.feederId);

            binding.detailsContainer.setVisibility(expanded ? View.VISIBLE : View.GONE);
            binding.expandIcon.setImageResource(expanded ? R.drawable.down_arrow : R.drawable.right_arrow);

            if (expanded) {
                binding.scenarioDtrIdTv.setText(item.dtrId);
                binding.scenarioPoleNoTv.setText(item.poleNo);
                binding.scenarioLocationXTv.setText(item.locationX);
                binding.scenarioLocationYTv.setText(item.locationY);
                binding.scenarioConsumerDemandTv.setText(item.consumerDemand);
                binding.scenarioTaskUpdatedNameTv.setText(item.taskUpdatedName);
                binding.scenarioFinalizeStatusTv.setText(item.finalizeStatus);
            }

            binding.foldedLayout.setOnClickListener(v -> {
                if (expandedPositions.contains(position)) {
                    expandedPositions.remove(position);
                } else {
                    expandedPositions.add(position);
                }
                notifyItemChanged(position);
            });

            if (Mode != null && Mode.equalsIgnoreCase("Edit")) {
                binding.roleBtn.setText("Edit");
            } else {
                binding.roleBtn.setText("View");
            }

            binding.roleBtn.setOnClickListener(v -> {
                if (item.filename == null || item.filename.trim().isEmpty()) {
                    return;
                }
                Intent intent = new Intent(context, MapActivity.class);
                if (Mode != null && Mode.equalsIgnoreCase("View")) {
                    intent.putExtra("Type", "Load");
                } else {
                    intent.putExtra("Type", "LoadEdit");
                }
                intent.putExtra("WorkId", item.applicationId);
                intent.putExtra("FileName", item.filename);
                intent.putExtra("location_x", X);
                intent.putExtra("location_y", Y);
                context.startActivity(intent);
            });

            binding.deleteProgress.setVisibility(View.GONE);
            binding.deleteBtn.setVisibility(View.VISIBLE);
            binding.deleteBtn.setOnClickListener(v -> confirmDelete(item, binding));
        }
    }
}
