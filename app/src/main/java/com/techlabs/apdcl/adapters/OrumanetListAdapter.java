package com.techlabs.apdcl.adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.Args;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.Utils.ConfirmDialog;
import com.techlabs.apdcl.databinding.ItemScenarioNetworkRowBinding;
import com.techlabs.apdcl.models.DeleteSXSTModel;
import com.techlabs.apdcl.models.sxst.OrumanetNetworkListModel;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;
import com.techlabs.apdcl.view.activity.MapActivity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrumanetListAdapter extends RecyclerView.Adapter<OrumanetListAdapter.ScenarioViewHolder> {

    private final Context context;
    private final String Mode;
    private final String X;
    private final String Y;
    private final String applicationId;
    private final OrumanetNetworkListModel.Orumanet orumanet;
    private final PrefManager prefManager;

    private final List<OrumanetNetworkListModel.Scenario> scenarioItems;
    private final List<OrumanetNetworkListModel.Scenario> originalScenarioItems;
    private final Set<String> expandedFilenames = new HashSet<>();

    public OrumanetListAdapter(Context context, OrumanetNetworkListModel.Output output, String Mode, String X, String Y) {
        this.context = context;
        this.Mode = Mode;
        this.X = X;
        this.Y = Y;
        this.applicationId = output != null ? output.getApplicationId() : null;
        this.orumanet = output != null && output.getOrumanet() != null && !output.getOrumanet().isEmpty() ? output.getOrumanet().get(0) : null;
        this.prefManager = new PrefManager(context);

        // this.scenarioItems = output != null && output.getScenario() != null ? new ArrayList<>(output.getScenario()) : new ArrayList<>();
        // one file can come in several rows (e.g. after finalize): show one card per file, same as the Samagra list
        LinkedHashMap<String, OrumanetNetworkListModel.Scenario> itemsByFilename = new LinkedHashMap<>();
        if (output != null && output.getScenario() != null) {
            for (OrumanetNetworkListModel.Scenario scenario : output.getScenario()) {
                OrumanetNetworkListModel.Scenario first = itemsByFilename.putIfAbsent(scenario.getFilename(), scenario);
                if (first == null) continue;
                if ("true".equalsIgnoreCase(scenario.getLoadflowBefore())) {
                    first.setLoadflowBefore("true");
                }
                String taskName = scenario.getTaskUpdatedName() != null ? scenario.getTaskUpdatedName().trim() : "";
                String firstName = first.getTaskUpdatedName() != null ? first.getTaskUpdatedName().trim() : "";
                if (!taskName.isEmpty() && !Arrays.asList(firstName.split(", ")).contains(taskName)) {
                    first.setTaskUpdatedName(firstName.isEmpty() ? taskName : firstName + ", " + taskName);
                }
            }
        }
        this.scenarioItems = new ArrayList<>(itemsByFilename.values());
        this.originalScenarioItems = new ArrayList<>(scenarioItems);
    }

    @NonNull
    @Override
    public ScenarioViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ScenarioViewHolder(ItemScenarioNetworkRowBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ScenarioViewHolder holder, int position) {
        holder.bind(scenarioItems.get(position));
    }

    @Override
    public int getItemCount() {
        return scenarioItems.size();
    }

    @SuppressLint("NotifyDataSetChanged")
    public void filter(String query) {
        scenarioItems.clear();
        if (query == null || query.trim().isEmpty()) {
            scenarioItems.addAll(originalScenarioItems);
        } else {
            String lower = query.trim().toLowerCase(Locale.US);
            for (OrumanetNetworkListModel.Scenario item : originalScenarioItems) {
                if (item.getFilename() != null && item.getFilename().toLowerCase(Locale.US).contains(lower)) {
                    scenarioItems.add(item);
                }
            }
        }
        notifyDataSetChanged();
    }

    @SuppressLint("NotifyDataSetChanged")
    private void deleteScenario(OrumanetNetworkListModel.Scenario item, ItemScenarioNetworkRowBinding binding) {
        binding.deleteBtn.setVisibility(View.GONE);
        binding.deleteProgress.setVisibility(View.VISIBLE);

        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("application_id", applicationId);
        jsonObject.addProperty("filename", item.getFilename());
        ApiInterface apiInterface = RetrofitClient.getClient(context).create(ApiInterface.class);
        apiInterface.deleteSXST(jsonObject).enqueue(new Callback<DeleteSXSTModel>() {
            @Override
            public void onResponse(@NonNull Call<DeleteSXSTModel> call, @NonNull Response<DeleteSXSTModel> response) {
                binding.deleteProgress.setVisibility(View.GONE);
                binding.deleteBtn.setVisibility(View.VISIBLE);
                DeleteSXSTModel deleteSXSTModel = response.body();

                if (response.isSuccessful() && deleteSXSTModel != null && "200".equals(deleteSXSTModel.getStatus())) {
                    scenarioItems.remove(item);
                    originalScenarioItems.remove(item);
                    notifyDataSetChanged();
                    Snackbar.make(binding.getRoot(), "SXST Deleted Successfully", Snackbar.LENGTH_SHORT).show();
                } else {
                    String message = deleteSXSTModel != null && deleteSXSTModel.getOutput() != null ? deleteSXSTModel.getOutput() : "Delete failed";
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

    class ScenarioViewHolder extends RecyclerView.ViewHolder {
        private final ItemScenarioNetworkRowBinding binding;

        ScenarioViewHolder(ItemScenarioNetworkRowBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(OrumanetNetworkListModel.Scenario item) {
            boolean expanded = expandedFilenames.contains(item.getFilename());

            binding.scenarioFileNameTv.setText(item.getFilename());
            binding.scenarioStatusTv.setText(item.getFinalizeStatus());
            binding.scenarioTaskUpdatedNameTv.setText(item.getTaskUpdatedName());
            // no task applied yet: hide the label and its empty value
            boolean noTaskName = item.getTaskUpdatedName() == null || item.getTaskUpdatedName().trim().isEmpty();
            binding.scenarioTaskUpdatedNameLabel.setVisibility(noTaskName ? View.GONE : View.VISIBLE);
            binding.scenarioTaskUpdatedNameTv.setVisibility(noTaskName ? View.GONE : View.VISIBLE);
            binding.scenarioFinalizeStatusTv.setText(item.getFinalizeStatus());

            binding.detailsContainer.setVisibility(expanded ? View.VISIBLE : View.GONE);
            binding.expandIcon.setImageResource(expanded ? R.drawable.down_arrow : R.drawable.right_arrow);

            if (expanded) {
                if (orumanet != null) {
                    binding.scenarioApplicationIdTv.setText(orumanet.getApplicationId());
                    binding.scenarioFeederIdTv.setText(orumanet.getFeederId());
                    binding.scenarioDtrIdTv.setText(orumanet.getDtrId());
                    binding.scenarioPoleNoTv.setText(orumanet.getPoleNo());
                    binding.scenarioLocationXTv.setText(String.valueOf(orumanet.getLocationX()));
                    binding.scenarioLocationYTv.setText(String.valueOf(orumanet.getLocationY()));
                    binding.scenarioConsumerDemandTv.setText(String.valueOf(orumanet.getConsumerDemand()));
                }
            }

            binding.foldedLayout.setOnClickListener(v -> {
                if (expandedFilenames.contains(item.getFilename())) {
                    expandedFilenames.remove(item.getFilename());
                } else {
                    expandedFilenames.add(item.getFilename());
                }
                notifyItemChanged(getBindingAdapterPosition());
            });

            binding.roleBtn.setText(Mode != null && Mode.equalsIgnoreCase("Edit") ? "Edit" : "View");

            binding.roleBtn.setOnClickListener(v -> {
                if (item.getFilename() == null || item.getFilename().trim().isEmpty()) {
                    return;
                }
                Args.setLoadFlowBeforeValidate("true".equalsIgnoreCase(item.getLoadflowBefore()));
                Intent intent = new Intent(context, MapActivity.class);
                intent.putExtra("Type", Mode != null && Mode.equalsIgnoreCase("View") ? "Load" : "LoadEdit");
                intent.putExtra("WorkId", item.getApplicationId() != null && !item.getApplicationId().trim().isEmpty() ? item.getApplicationId() : applicationId);
                intent.putExtra("FileName", item.getFilename());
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
            // binding.deleteBtn.setVisibility(View.VISIBLE);
            // only Edit may delete; every other mode is view-only, same as the Samagra list
            binding.deleteBtn.setVisibility(Mode != null && Mode.equalsIgnoreCase("Edit") ? View.VISIBLE : View.GONE);
            binding.deleteBtn.setOnClickListener(v ->
                    ConfirmDialog.show(context, "Delete Scenario", "Do you want to delete " + item.getFilename() + "?",
                    () -> deleteScenario(item, binding)));
        }
    }
}
