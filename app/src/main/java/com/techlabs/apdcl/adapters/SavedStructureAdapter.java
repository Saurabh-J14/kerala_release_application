package com.techlabs.apdcl.adapters;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.techlabs.apdcl.databinding.ItemSavedStructureRowBinding;
import com.techlabs.apdcl.models.sxst.GetTaskStructureModel;

import java.util.List;

public class SavedStructureAdapter extends RecyclerView.Adapter<SavedStructureAdapter.ViewHolder> {

    private final List<GetTaskStructureModel.Structure> structures;

    public SavedStructureAdapter(List<GetTaskStructureModel.Structure> structures) {
        this.structures = structures;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemSavedStructureRowBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(structures.get(position));
    }

    @Override
    public int getItemCount() {
        return structures.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemSavedStructureRowBinding binding;

        ViewHolder(ItemSavedStructureRowBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        @SuppressLint("SetTextI18n")
        void bind(GetTaskStructureModel.Structure structure) {
            binding.savedStructureNameTv.setText(structure.getStructureName());
            binding.savedStructureQtyTv.setText(structure.getStructureQuantity() + " " + structure.getStructureUnit());
        }
    }
}
