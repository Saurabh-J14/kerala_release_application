package com.techlabs.apdcl.view.activity;

import static com.techlabs.apdcl.Utils.Config.networkIdList;

import android.annotation.SuppressLint;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.RotateAnimation;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;
import com.techlabs.apdcl.DataBase.Room.NetworkDBAdaptor;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.databinding.ActivitySplashScreenBinding;
import com.techlabs.apdcl.models.NetworkListResponse;
import com.techlabs.apdcl.models.NetworkResponse;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

@SuppressLint("CustomSplashScreen")
public class SplashScreen extends AppCompatActivity {
    private ActivitySplashScreenBinding binding;
    private PrefManager prefManager;

    @SuppressLint("NewApi")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySplashScreenBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);

        prefManager = new PrefManager(SplashScreen.this);
        boolean isFirstTimeUser = prefManager.getIsFirstTimeUser();

        if (!isFirstTimeUser) {
            startActivity(new Intent(SplashScreen.this, MainActivity.class));
            SplashScreen.this.finish();
            finish();
        } else {
            boolean hasLoggedIn = prefManager.getIsUserLogin();
            if (!hasLoggedIn) {
                startActivity(new Intent(SplashScreen.this, LoginActivity.class));
                finish();
            } else {
                RotateAnimation rotate = new RotateAnimation(90, 360, Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
                rotate.setDuration(300);
                rotate.setRepeatCount(Animation.INFINITE);
                Animation fadeIn = AnimationUtils.loadAnimation(this, com.techlabs.apdcl.R.anim.fade_in);
                Animation scaleFadeIn = AnimationUtils.loadAnimation(this, com.techlabs.apdcl.R.anim.scale_fade_in);
                binding.tech.startAnimation(scaleFadeIn);
                fadeIn.setStartOffset(500);
                binding.t1.startAnimation(fadeIn);
                binding.t2.startAnimation(fadeIn);
                binding.v1.startAnimation(fadeIn);
                binding.v2.startAnimation(fadeIn);
                binding.img.startAnimation(AnimationUtils.loadAnimation(SplashScreen.this, R.anim.rotate));
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        startActivity(new Intent(SplashScreen.this, DropDownActivity.class));
                        finish();
                    }
                }, 2000);
                
            }

        }
    }

}