package com.techlabs.apdcl.Utils.custom;

import android.content.Context;
import android.net.Uri;
import android.os.Environment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.techlabs.apdcl.R;

import java.io.File;
import java.util.List;

public class PdfAdapter extends RecyclerView.Adapter<PdfAdapter.ViewHolder> {

    private static final String ROOT_FOLDER = "T-LABS-NetAnalysis";
    private static final String ANALYSIS_REPORT_FOLDER = "AnalysisReport";

    private Context context;
    private List<Uri> pdfUris;
    private OnPdfClickListener listener;
    // Long-press selection for deleting reports
    private final java.util.LinkedHashSet<Uri> selectedUris = new java.util.LinkedHashSet<>();
    private Runnable onSelectionChanged;

    public interface OnPdfClickListener {
        void onPdfClick(Uri uri);
    }

    public void setOnSelectionChanged(Runnable onSelectionChanged) {
        this.onSelectionChanged = onSelectionChanged;
    }

    public boolean isSelectionMode() {
        return !selectedUris.isEmpty();
    }

    public java.util.Set<Uri> getSelectedUris() {
        return selectedUris;
    }

    public void selectAll() {
        selectedUris.addAll(pdfUris);
        notifyDataSetChanged();
        if (onSelectionChanged != null) onSelectionChanged.run();
    }

    public void clearSelection() {
        selectedUris.clear();
        notifyDataSetChanged();
        if (onSelectionChanged != null) onSelectionChanged.run();
    }

    private void toggleSelection(Uri uri, int position) {
        if (!selectedUris.remove(uri)) selectedUris.add(uri);
        notifyItemChanged(position);
        if (onSelectionChanged != null) onSelectionChanged.run();
    }

    public PdfAdapter(Context context, List<Uri> pdfUris, OnPdfClickListener listener) {
        this.context = context;
        this.pdfUris = pdfUris;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_pdf, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Uri uri = pdfUris.get(position);
        // holder.name.setText(getFileName(uri));
        // holder.date.setText(getFileDateTime(uri));
        holder.name.setText(getReportTitle(getFileName(uri)));
        boolean isExcel = getFileName(uri).toLowerCase().endsWith(".xlsx");
        holder.date.setText((isExcel ? "Excel" : "PDF") + "  •  " + getFileDateTime(uri));
        holder.icon.setImageResource(isExcel ? R.drawable.ic_excel : R.drawable.pdf);
        // holder.eye.setOnClickListener(v -> listener.onPdfClick(uri));
        // holder.itemView.setOnClickListener(v -> listener.onPdfClick(uri));

        // Selected look: light-blue card, navy border, check instead of the eye
        boolean selected = selectedUris.contains(uri);
        if (holder.itemView instanceof com.google.android.material.card.MaterialCardView) {
            com.google.android.material.card.MaterialCardView card = (com.google.android.material.card.MaterialCardView) holder.itemView;
            float density = context.getResources().getDisplayMetrics().density;
            card.setCardBackgroundColor(selected ? android.graphics.Color.parseColor("#E8EEF9") : android.graphics.Color.WHITE);
            card.setStrokeColor(selected ? context.getColor(R.color.blue) : android.graphics.Color.parseColor("#E3E8F0"));
            card.setStrokeWidth((int) ((selected ? 2 : 1) * density));
        }
        holder.eye.setImageResource(selected ? R.drawable.ic_check_circle : R.drawable.ic_preview);

        // Tap opens the report, or toggles it while selecting; long press starts selecting
        View.OnClickListener click = v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;
            if (isSelectionMode()) toggleSelection(pdfUris.get(pos), pos);
            else listener.onPdfClick(pdfUris.get(pos));
        };
        holder.eye.setOnClickListener(click);
        holder.itemView.setOnClickListener(click);
        holder.itemView.setOnLongClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return false;
            toggleSelection(pdfUris.get(pos), pos);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return pdfUris.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name;
        TextView date;
        ImageView eye;
        ImageView icon;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.pdfName);
            date = itemView.findViewById(R.id.pdfDate);
            eye = itemView.findViewById(R.id.viewPdf);
            icon = itemView.findViewById(R.id.img);
        }
    }
    public static String getFileName(Uri uri) {
        String fallback = uri.getLastPathSegment();
        if (fallback == null) {
            return "PDF";
        }
        int slash = fallback.lastIndexOf('/');
        if (slash >= 0 && slash < fallback.length() - 1) {
            fallback = fallback.substring(slash + 1);
        }
        return fallback;
    }
    // "Load_Flow_Abnormal_conditions20261105_153012.pdf" -> "Load Flow Abnormal conditions"
    public static String getReportTitle(String fileName) {
        String title = fileName.replaceAll("(?i)\\.(pdf|xlsx)$", "").replaceAll("_?\\d{8}_\\d{6}$", "");
        title = title.replaceAll("[_-]+", " ").replaceAll("\\s+", " ").trim();
        return title.isEmpty() ? fileName : title;
    }

    private String getFileDateTime(Uri uri) {
        try {
            String fileName = getFileName(uri);
            File documentsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS);
            File file = new File(documentsDir, ROOT_FOLDER + "/" + ANALYSIS_REPORT_FOLDER + "/" + fileName);
            if (file.exists()) {
                java.text.SimpleDateFormat sdf =
                        new java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a");
                long kb = Math.max(1, file.length() / 1024);
                String size = kb >= 1024 ? String.format(java.util.Locale.getDefault(), "%.1f MB", kb / 1024f) : kb + " KB";
                return sdf.format(new java.util.Date(file.lastModified())) + "  •  " + size;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return "Unknown Date";
    }

}
