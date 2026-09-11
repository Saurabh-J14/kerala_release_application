package com.techlabs.apdcl.adapters;

import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.techlabs.apdcl.R;
import com.techlabs.apdcl.databinding.ItemStructureListBinding;
import com.techlabs.apdcl.models.sxst.StructureListModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class StructureListAdapter extends RecyclerView.Adapter<StructureListAdapter.ViewHolder> {

    private final List<StructureListModel.Structure> items;
    private final List<StructureListModel.Structure> originalItems;
    private final Runnable onSelectionChanged;

    public StructureListAdapter(Context context, List<StructureListModel.Structure> structures, Runnable onSelectionChanged) {
        this.originalItems = structures;
        this.items = new ArrayList<>(structures);
        this.onSelectionChanged = onSelectionChanged;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemStructureListBinding binding = ItemStructureListBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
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

    public void filter(String query) {
        items.clear();
        if (query == null || query.trim().isEmpty()) {
            items.addAll(originalItems);
        } else {
            String lower = query.trim().toLowerCase(Locale.US);
            for (StructureListModel.Structure item : originalItems) {
                String name = item.getStructureName() != null ? item.getStructureName().toLowerCase(Locale.US) : "";
                String code = item.getStructureCode() != null ? item.getStructureCode().toLowerCase(Locale.US) : "";
                if (name.contains(lower) || code.contains(lower)) {
                    items.add(item);
                }
            }
        }
        notifyDataSetChanged();
    }

    public List<StructureListModel.Structure> getSelectedStructures() {
        List<StructureListModel.Structure> selected = new ArrayList<>();
        for (StructureListModel.Structure item : originalItems) {
            if (item.isSelected()) {
                selected.add(item);
            }
        }
        return selected;
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemStructureListBinding binding;
        private StructureListModel.Structure item;

        ViewHolder(ItemStructureListBinding binding) {
            super(binding.getRoot());
            this.binding = binding;

            binding.structureCheckBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (item == null) return;
                item.setSelected(isChecked);
                binding.qtyRow.setVisibility(isChecked ? View.VISIBLE : View.GONE);
                binding.getRoot().setBackgroundResource(isChecked ? R.drawable.bg_structure_row_selected : R.drawable.bg_structure_row_unselected);
                onSelectionChanged.run();
            });

            binding.qtyEdt.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                    if (item != null) {
                        item.setQty(s.toString().isEmpty() ? 0 : Integer.parseInt(s.toString()));
                    }
                }
            });
        }

        void bind(StructureListModel.Structure structure) {
            item = structure;
            binding.structureNameTv.setText(structure.getStructureName());
            binding.structureUomTv.setText(structure.getStructureUom() != null ? structure.getStructureUom().toUpperCase(Locale.US) : "");
            binding.qtyEdt.setText(String.valueOf(structure.getQty()));
            binding.structureCheckBox.setChecked(structure.isSelected());
            binding.qtyRow.setVisibility(structure.isSelected() ? View.VISIBLE : View.GONE);
            binding.getRoot().setBackgroundResource(structure.isSelected() ? R.drawable.bg_structure_row_selected : R.drawable.bg_structure_row_unselected);
        }
    }
}
