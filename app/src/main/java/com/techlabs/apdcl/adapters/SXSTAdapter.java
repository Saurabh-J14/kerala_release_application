package com.techlabs.apdcl.adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.Utils.ResponseDataUtils;
import com.techlabs.apdcl.databinding.ItemSxstBinding;
import com.techlabs.apdcl.models.DeleteSXSTModel;
import com.techlabs.apdcl.models.sxst.SXSTListModel;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;
import com.techlabs.apdcl.view.activity.MapActivity;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SXSTAdapter extends RecyclerView.Adapter<SXSTAdapter.ViewHolder> {

    private final Context context;
    private final List<SXSTListModel.Output> items;
    private final List<SXSTListModel.Output> originalItems;
    private PrefManager prefManager;

    public SXSTAdapter(Context context, List<SXSTListModel.Output> items) {
        this.context = context;
        this.items = new ArrayList<>(items);
        this.originalItems = new ArrayList<>(items);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        ItemSxstBinding binding = ItemSxstBinding.inflate(inflater, parent, false);
        prefManager = new PrefManager(context);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(items.get(position));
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
            for (SXSTListModel.Output item : originalItems) {
                String fileID = safe(item.getId()).toLowerCase(Locale.US);
                if (fileID.contains(lower)) {
                    items.add(item);
                }
            }
        }
        notifyDataSetChanged();
    }

    private String safe(String value) {
        return value == null || value.trim().isEmpty() ? "UNDEFINED" : value.trim();
    }

    private String formatSize(Long bytes) {
        if (bytes == null) {
            return "UNDEFINED";
        }
        double mb = bytes / 1024d / 1024d;
        return String.format(Locale.US, "%.2f MB", mb);
    }

    private String formatDateTime(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "UNDEFINED";
        }
        try {
            OffsetDateTime dateTime = OffsetDateTime.parse(value.trim());
            return dateTime.atZoneSameInstant(ZoneId.systemDefault())
                    .format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a", Locale.US));
        } catch (Exception ignored) {
            try {
                Instant instant = Instant.parse(value.trim());
                return instant.atZone(ZoneId.systemDefault())
                        .format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a", Locale.US));
            } catch (Exception e) {
                return value.trim();
            }
        }
    }

    private void DeleteSXST(String id, String fileName, String folderName, ItemSxstBinding binding) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("id", id);
        jsonObject.addProperty("FolderName", folderName);
        jsonObject.addProperty("file_name", fileName);
        jsonObject.addProperty("UploadId", id);
        ApiInterface apiInterface = RetrofitClient.getClient(context).create(ApiInterface.class);
        Call<DeleteSXSTModel> call = apiInterface.deleteSXST(jsonObject);
        call.enqueue(new Callback<DeleteSXSTModel>() {
            @Override
            public void onResponse(@NonNull Call<DeleteSXSTModel> call, @NonNull Response<DeleteSXSTModel> response) {
                binding.deleteProgress.setVisibility(View.GONE);
                binding.deleteBtn.setVisibility(View.VISIBLE);
                binding.deleteBtn.setEnabled(true);
                DeleteSXSTModel deleteSXSTModel = response.body();
                if (response.isSuccessful() && deleteSXSTModel != null && "200".equals(deleteSXSTModel.getStatus())) {
                    removeItemById(id);
                } else {
                    Toast.makeText(context, deleteFailedMessage(response, deleteSXSTModel), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<DeleteSXSTModel> call, @NonNull Throwable t) {
                binding.deleteProgress.setVisibility(View.GONE);
                binding.deleteBtn.setVisibility(View.VISIBLE);
                binding.deleteBtn.setEnabled(true);
                Toast.makeText(context, context.getString(R.string.error_msg), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String deleteFailedMessage(Response<DeleteSXSTModel> response, DeleteSXSTModel body) {
        if (body != null && body.getOutput() != null && !body.getOutput().trim().isEmpty()) {
            return body.getOutput().trim();
        }
        if (!response.isSuccessful()) {
            return "Delete failed - " + response.code();
        }
        return "Delete failed";
    }

    private void removeItemById(String id) {
        int position = -1;
        for (int i = 0; i < items.size(); i++) {
            if (id.equals(items.get(i).getId())) {
                position = i;
                break;
            }
        }

        if (position != -1) {
            items.remove(position);
            notifyItemRemoved(position);
        }

        for (int i = 0; i < originalItems.size(); i++) {
            if (id.equals(originalItems.get(i).getId())) {
                originalItems.remove(i);
                break;
            }
        }
    }

    private void showDeleteDialog(SXSTListModel.Output item, ItemSxstBinding binding) {
        AlertDialog dialog = new com.google.android.material.dialog.MaterialAlertDialogBuilder(context)
                .setTitle("Delete \"" + item.getFileName() + "\"?")
                .setIcon(R.drawable.delete)
                .setMessage("You are about to permanently remove \"" + item.getFileName() + "\" from your device list.\n\nThis action is irreversible and the file's contents will be lost.")
                .setNegativeButton("Cancel", (d, which) -> d.dismiss())
                .setPositiveButton("Delete", (d, which) -> {
                    binding.deleteBtn.setEnabled(false);
                    binding.deleteBtn.setVisibility(View.INVISIBLE);
                    binding.deleteProgress.setVisibility(View.VISIBLE);
                    DeleteSXST(item.getId(), item.getFileName(), item.getFolderName(), binding);
                })
                .create();

        dialog.show();

        Button positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        if (positiveButton != null) {
            positiveButton.setTextColor(ContextCompat.getColor(context, android.R.color.holo_red_dark));
        }
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemSxstBinding binding;

        ViewHolder(ItemSxstBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(SXSTListModel.Output item) {
            binding.fileNameTv.setText(safe(item.getFileName()));
            binding.fileIdTv.setText(safe(item.getId()));
            binding.filePathTv.setText(safe(item.getFilePath()));
            binding.fileSizeTv.setText(formatSize(item.getFileSize()));
            binding.uploadedAtTv.setText(formatDateTime(item.getUploadedAt()));

            binding.loadBtn.setOnClickListener(v -> {
                Intent intent = new Intent(context, MapActivity.class);
                intent.putExtra("Type", "SXST");
                intent.putExtra("ID", item.getId());
                intent.putExtra("FilePath", item.getFilePath());
                prefManager.setEditMode("SXST");
                prefManager.setApplicationID(item.getId());
                context.startActivity(intent);
            });

            binding.deleteBtn.setOnClickListener(v -> {
                if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(context)) {
                    showDeleteDialog(item, binding);
                } else {
                    Snackbar snackbar = Snackbar.make(binding.getRoot(), context.getString(R.string.no_internet_connection), Snackbar.LENGTH_INDEFINITE);
                    snackbar.setAction("Retry", view -> {
                        if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(context)) {
                            snackbar.dismiss();
                            showDeleteDialog(item, binding);
                        }
                    });
                    snackbar.show();
                }
            });
        }
    }

}
