package com.techlabs.apdcl.adapters;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.techlabs.apdcl.databinding.ItemMaterialOptionBinding;
import com.techlabs.apdcl.models.sxst.MaterialModel;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class MaterialOptionAdapter extends RecyclerView.Adapter<MaterialOptionAdapter.ViewHolder> {

    public interface OnToggleListener {
        void onToggle(MaterialModel.Material material, boolean checked);
    }

    private final List<MaterialModel.Material> allMaterials;
    private final List<MaterialModel.Material> shownMaterials;
    private final Set<MaterialModel.Material> selected = new LinkedHashSet<>();
    private final OnToggleListener listener;

    public MaterialOptionAdapter(List<MaterialModel.Material> materials, OnToggleListener listener) {
        this.allMaterials = materials;
        this.shownMaterials = new ArrayList<>(materials);
        this.listener = listener;
    }

    @SuppressLint("NotifyDataSetChanged")
    public int filter(String query) {
        String q = query.trim().toLowerCase(Locale.US);
        shownMaterials.clear();
        for (MaterialModel.Material m : allMaterials) {
            String text = ((m.getMaterialName() != null ? m.getMaterialName() : "") + " "
                    + (m.getMaterialCode() != null ? m.getMaterialCode() : "")).toLowerCase(Locale.US);
            if (q.isEmpty() || text.contains(q)) shownMaterials.add(m);
        }
        notifyDataSetChanged();
        return shownMaterials.size();
    }

    public void setChecked(MaterialModel.Material material, boolean checked) {
        if (checked ? selected.add(material) : selected.remove(material)) {
            int index = shownMaterials.indexOf(material);
            if (index >= 0) notifyItemChanged(index);
            listener.onToggle(material, checked);
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    public void clearSelection() {
        for (MaterialModel.Material m : new ArrayList<>(selected)) setChecked(m, false);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemMaterialOptionBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MaterialModel.Material material = shownMaterials.get(position);
        holder.binding.materialNameTv.setText(material.getMaterialName() != null ? material.getMaterialName() : "-");
        String uom = material.getMstStockUom() != null ? material.getMstStockUom().getUomCode() : null;
        String code = material.getMaterialCode() != null ? material.getMaterialCode() : "";
        SpannableStringBuilder info = new SpannableStringBuilder(code);
        if (material.getDisplayRate() != null) {
            info.append("  •  ");
            int start = info.length();
            info.append(material.getDisplayRate()).append(uom != null ? " / " + uom : "");
            info.setSpan(new ForegroundColorSpan(Color.BLACK), start, info.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            info.setSpan(new StyleSpan(Typeface.BOLD), start, info.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        holder.binding.materialInfoTv.setText(info);
        holder.binding.materialCb.setChecked(selected.contains(material));
        holder.binding.getRoot().setOnClickListener(v -> setChecked(material, !selected.contains(material)));
    }

    @Override
    public int getItemCount() {
        return shownMaterials.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemMaterialOptionBinding binding;

        ViewHolder(ItemMaterialOptionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
