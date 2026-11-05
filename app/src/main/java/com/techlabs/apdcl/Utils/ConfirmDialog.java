package com.techlabs.apdcl.Utils;

import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.NonNull;

import com.techlabs.apdcl.R;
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

        if ("SLD Upload Required".equalsIgnoreCase(title)) {
            binding.confirmIcon.setImageResource(R.drawable.ic_warning);
            binding.confirmIcon.setImageTintList(ColorStateList.valueOf(Color.parseColor("#E8720C")));
            binding.confirmYesBtn.setVisibility(View.GONE);
            binding.confirmNoBtn.setVisibility(View.GONE);
            if (binding.confirmYesBtn.getParent() instanceof View) {
                ((View) binding.confirmYesBtn.getParent()).setVisibility(View.GONE);
            }
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                try {
                    if (dialog.isShowing()) {
                        dialog.dismiss();
                    }
                } catch (Exception ignored) {
                }
            }, 300);
        } else {
            binding.confirmIcon.setImageResource(R.drawable.ic_check_circle);
            binding.confirmIcon.setImageTintList(ColorStateList.valueOf(context.getColor(R.color.blue)));
            binding.confirmYesBtn.setVisibility(View.VISIBLE);
            binding.confirmNoBtn.setVisibility(View.VISIBLE);
            if (binding.confirmYesBtn.getParent() instanceof View) {
                ((View) binding.confirmYesBtn.getParent()).setVisibility(View.VISIBLE);
            }
            binding.confirmYesBtn.setOnClickListener(v -> {
                dialog.dismiss();
                onConfirm.run();
            });
            binding.confirmNoBtn.setOnClickListener(v -> dialog.dismiss());
        }

        dialog.show();
    }
}
