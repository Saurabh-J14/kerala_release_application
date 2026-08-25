package com.techlabs.apdcl.view.LayerInfo;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.view.Window;
import android.view.WindowManager;

import androidx.annotation.NonNull;

import com.techlabs.apdcl.databinding.CreateSxstLayoutBinding;

public class CreateSxSt extends Dialog {

    private CreateSxstLayoutBinding binding;

    public CreateSxSt(@NonNull Context context) {
        super(context);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        binding = CreateSxstLayoutBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Window window = getWindow();
        if (window != null) {
            WindowManager.LayoutParams windowParams = new WindowManager.LayoutParams();
            windowParams.copyFrom(window.getAttributes());
            int margin = (int) (16 * getContext().getResources().getDisplayMetrics().density);
            windowParams.width = getContext().getResources().getDisplayMetrics().widthPixels - (margin * 2);
            windowParams.height = WindowManager.LayoutParams.WRAP_CONTENT;
            windowParams.gravity = Gravity.CENTER;
            window.setAttributes(windowParams);
            window.setBackgroundDrawableResource(android.R.color.transparent);
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }


        setCanceledOnTouchOutside(false);
        binding.cancelBtn.setOnClickListener(view -> dismiss());
    }

    public CreateSxstLayoutBinding getBinding() {
        return binding;
    }

}
