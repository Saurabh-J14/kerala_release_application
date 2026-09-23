package com.techlabs.apdcl.Utils;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;

import androidx.annotation.NonNull;

import com.techlabs.apdcl.databinding.DialogConfirmBinding;

public class ConfirmDialog {

    private ConfirmDialog() {
    }

    public static void show(@NonNull Context context, @NonNull String title, @NonNull String message, @NonNull Runnable onConfirm) {
        DialogConfirmBinding binding = DialogConfirmBinding.inflate(LayoutInflater.from(context));
        binding.confirmTitleTv.setText(title);
        binding.confirmMessageTv.setText(message);

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setView(binding.getRoot())
                .setCancelable(true)
                .create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        binding.confirmYesBtn.setOnClickListener(v -> {
            dialog.dismiss();
            onConfirm.run();
        });
        binding.confirmNoBtn.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }
}
