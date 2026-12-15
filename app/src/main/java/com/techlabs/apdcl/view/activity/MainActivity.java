package com.techlabs.apdcl.view.activity;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.databinding.ActivityMainBinding;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    public static final int MULTIPLE_PERMISSIONS = 10;
    private String[] permissions;
    private String[] permissions1;
    private Intent intent;

    @RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        intent = getIntent();
        permissions = new String[]{
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.INTERNET
        };

        permissions1 = new String[]{
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO,
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.INTERNET
        };

        binding.getStart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (checkPermissions()) {
                    proceedToNextScreen();
                }
            }
        });
    }

    private boolean checkPermissions() {
        List<String> listPermissionsNeeded = new ArrayList<>();
        String[] targetPermissions = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) ? permissions1 : permissions;

        for (String p : targetPermissions) {
            if (ContextCompat.checkSelfPermission(this, p) != PackageManager.PERMISSION_GRANTED) {
                listPermissionsNeeded.add(p);
            }
        }

        if (!listPermissionsNeeded.isEmpty()) {
            ActivityCompat.requestPermissions(this, listPermissionsNeeded.toArray(new String[0]), MULTIPLE_PERMISSIONS);
            return false;
        }
        return true;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == MULTIPLE_PERMISSIONS) {
            boolean allGranted = true;

            if (grantResults.length > 0) {
                for (int result : grantResults) {
                    if (result != PackageManager.PERMISSION_GRANTED) {
                        allGranted = false;
                        break;
                    }
                }
            } else {
                allGranted = false;
            }

            // if (allGranted) {
            //     proceedToNextScreen();
            // } else {
            //     Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            //     Uri uri = Uri.fromParts("package", getPackageName(), null);
            //     intent.setData(uri);
            //     startActivityForResult(intent, 100);
            // }
            // the app works without photo/video/location access, so a denied or "limited" choice must not block Get Started
            if (!allGranted) Log.d("Permissions", "some permissions not granted, continuing");
            proceedToNextScreen();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100) {
            if (checkPermissions()) {
                proceedToNextScreen();
            }
        }
    }

    private void proceedToNextScreen() {
        PrefManager prefManager = new PrefManager(MainActivity.this);
        prefManager.setIsFirstTimeUser(true);
        if (intent.getStringExtra("Type") != null){
            Log.d("ROLE", "proceedToNextScreen: Passed Data from MainActivity class");
            String feederId = intent.getStringExtra("feeder_id");
            String dtrId = intent.getStringExtra("dtr_id");
            String poleNo = intent.getStringExtra("pole_no");
            String locationX = intent.getStringExtra("location_x");
            String locationY = intent.getStringExtra("location_y");
            String consumerDemand = intent.getStringExtra("consumer_demand");
            String applicationId = intent.getStringExtra("application_id");
            String accessToken = intent.getStringExtra("access_token");
            String type = intent.getStringExtra("Type");
            Intent intent1 = new Intent(MainActivity.this, SplashScreen.class);
            intent1.putExtra("feeder_id", feederId);
            intent1.putExtra("dtr_id", dtrId);
            intent1.putExtra("pole_no", poleNo);
            intent1.putExtra("location_x", locationX);
            intent1.putExtra("location_y", locationY);
            intent1.putExtra("consumer_demand", consumerDemand);
            intent1.putExtra("application_id", applicationId);
            intent1.putExtra("access_token", accessToken);
            intent1.putExtra("Type", type);
            startActivity(intent1);
        } else {
            Log.d("ROLE", "proceedToNextScreen: No Passed Data from MainActivity class");

            startActivity(new Intent(MainActivity.this, SplashScreen.class));
            finish();
        }

    }
}