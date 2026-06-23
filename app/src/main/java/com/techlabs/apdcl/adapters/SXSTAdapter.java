package com.techlabs.apdcl.adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;
import com.techlabs.apdcl.databinding.ItemSxstBinding;
import com.techlabs.apdcl.models.sxst.SXSTListModel;
import com.techlabs.apdcl.view.activity.MapActivity;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SXSTAdapter extends RecyclerView.Adapter<SXSTAdapter.ViewHolder> {

    private final Context context;
    private final OnItemActionListener listener;
    private final List<SXSTListModel.Output> items;
    private final List<SXSTListModel.Output> originalItems;
    public SXSTAdapter(Context context, List<SXSTListModel.Output> items, OnItemActionListener listener) {
        this.context = context;
        this.listener = listener;
        this.items = new ArrayList<>(items);
        this.originalItems = new ArrayList<>(items);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        ItemSxstBinding binding = ItemSxstBinding.inflate(inflater, parent, false);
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
                String fileName = safe(item.getFileName()).toLowerCase(Locale.US);
                String fileID = safe(item.getId()).toLowerCase(Locale.US);
                String filePath = safe(item.getFilePath()).toLowerCase(Locale.US);
                String uploadedBy = safe(item.getUploadedByName()).toLowerCase(Locale.US);
                if (/*fileName.contains(lower) || filePath.contains(lower) || uploadedBy.contains(lower) ||*/ fileID.contains(lower)) {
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

    public interface OnItemActionListener {
        void onLoadClick(SXSTListModel.Output item);

        void onDeleteClick(SXSTListModel.Output item);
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
                if (listener != null) {
                    listener.onLoadClick(item);
                    Intent intent = new Intent(context, MapActivity.class);
                    intent.putExtra("Type", "SXST");
                    intent.putExtra("ID", item.getId());
                    context.startActivity(intent);
                } else {
                    Snackbar.make(binding.getRoot(), "Load clicked", Snackbar.LENGTH_SHORT).show();
                }
            });

            binding.deleteBtn.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteClick(item);
                } else {
                    Snackbar.make(binding.getRoot(), "Delete clicked", Snackbar.LENGTH_SHORT).show();
                }
            });
        }
    }
}
