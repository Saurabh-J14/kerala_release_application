package com.techlabs.apdcl.view.activity;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.techlabs.apdcl.databinding.ActivityModuleSelectBinding;

public class ModuleSelectActivity extends AppCompatActivity {

    private ActivityModuleSelectBinding binding;
    private ObjectAnimator backgroundAnimator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityModuleSelectBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        WindowInsetsControllerCompat insetsController = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        insetsController.setAppearanceLightStatusBars(true);
        insetsController.setAppearanceLightNavigationBars(true);

        backgroundAnimator = ObjectAnimator.ofPropertyValuesHolder(binding.imgBackground,
                PropertyValuesHolder.ofFloat(View.SCALE_X, 1.0f, 1.25f),
                PropertyValuesHolder.ofFloat(View.SCALE_Y, 1.0f, 1.25f),
                PropertyValuesHolder.ofFloat(View.TRANSLATION_X, 0f, -40f));
        backgroundAnimator.setDuration(12000);
        backgroundAnimator.setRepeatCount(ValueAnimator.INFINITE);
        backgroundAnimator.setRepeatMode(ValueAnimator.REVERSE);
        backgroundAnimator.start();

        View[] views = {binding.logoTile, binding.tvTitle, binding.tvSubtitle, binding.cardSso, binding.cardSamagra};
        for (int i = 0; i < views.length; i++) {
            views[i].setAlpha(0f);
            views[i].setTranslationY(60f);
            views[i].animate().alpha(1f).translationY(0f).setStartDelay(150L * i).setDuration(500).start();
        }

        binding.cardSso.setOnClickListener(v -> startActivity(new Intent(this, DropDownActivity.class)));
        binding.cardSamagra.setOnClickListener(v -> startActivity(new Intent(this, WorkMeasurementActivity.class)));
    }

    @Override
    protected void onDestroy() {
        if (backgroundAnimator != null) backgroundAnimator.cancel();
        super.onDestroy();
    }
}
