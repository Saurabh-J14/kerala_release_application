package com.techlabs.apdcl.view.activity;


import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.Utils.ResponseDataUtils;
import com.techlabs.apdcl.Utils.sso.KSEBSsoManager;
import com.techlabs.apdcl.databinding.ActivitySplashScreenBinding;
import com.techlabs.apdcl.models.OrumanetLoginModel;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;

import net.openid.appauth.AuthState;

import org.json.JSONObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

@SuppressLint("CustomSplashScreen")
public class SplashScreen extends AppCompatActivity {
    private ActivitySplashScreenBinding binding;
    private PrefManager prefManager;
    private Intent intent;

    @SuppressLint("NewApi")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySplashScreenBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        intent = getIntent();
        prefManager = new PrefManager(SplashScreen.this);
        boolean isFirstTimeUser = prefManager.getIsFirstTimeUser();

        if (!isFirstTimeUser) {
            if (intent.getStringExtra("Type") != null){
                Intent intent1 = new Intent(SplashScreen.this, MainActivity.class);

                String feederId = intent.getStringExtra("feeder_id");
                String dtrId = intent.getStringExtra("dtr_id");
                String poleNo = intent.getStringExtra("pole_no");
                String locationX = intent.getStringExtra("location_x");
                String locationY = intent.getStringExtra("location_y");
                String consumerDemand = intent.getStringExtra("consumer_demand");
                String applicationId = intent.getStringExtra("application_id");
                String accessToken = intent.getStringExtra("access_token");
                String type = intent.getStringExtra("Type");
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
                finish();
            }else {
                startActivity(new Intent(SplashScreen.this, MainActivity.class));
                SplashScreen.this.finish();
                finish();
            }
        } else {
            if (intent.getStringExtra("Type") != null) {
                ScaleAnimation scaleAnimation = new ScaleAnimation(
                        1.0f, 1.4f,
                        1.0f, 1.4f,
                        Animation.RELATIVE_TO_SELF, 0.5f,
                        Animation.RELATIVE_TO_SELF, 0.5f
                );
                scaleAnimation.setDuration(3000);
                scaleAnimation.setFillAfter(true);
                binding.imgMainLogo.startAnimation(scaleAnimation);
                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        String feederId = intent.getStringExtra("feeder_id");
                        String dtrId = intent.getStringExtra("dtr_id");
                        String poleNo = intent.getStringExtra("pole_no");
                        String locationX = intent.getStringExtra("location_x");
                        String locationY = intent.getStringExtra("location_y");
                        String consumerDemand = intent.getStringExtra("consumer_demand");
                        String applicationId = intent.getStringExtra("application_id");
                        String consumerID = intent.getStringExtra("consumerID");
                        String accessToken = intent.getStringExtra("access_token");
                        /*String ApplicationDate = intent.getStringExtra("ApplicationDate");
                        String ConnectionID = intent.getStringExtra("ConnectionID");
                        String EmployeeCode = intent.getStringExtra("EmployeeCode");
                        String ConnectedLoad = intent.getStringExtra("ConnectedLoad");
                        String SectionCode = intent.getStringExtra("SectionCode");
                        String consumerID = intent.getStringExtra("consumerID");*/
                        String type = intent.getStringExtra("Type");
                        if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(SplashScreen.this)) {
                            loginOrumanet(applicationId, feederId, dtrId, poleNo, locationX, locationY, consumerDemand, type, consumerID, accessToken);
                        } else {
                            Snackbar.make(binding.getRoot(), getString(R.string.no_internet_connection), Snackbar.LENGTH_INDEFINITE).setAction("Retry", new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(SplashScreen.this)) {
                                        loginOrumanet(applicationId, feederId, dtrId, poleNo, locationX, locationY, consumerDemand, type, consumerID, accessToken);
                                    }
                                }
                            }).show();
                        }
                    }
                }, 1000);
            } else {
                boolean hasLoggedIn = prefManager.getIsUserLogin();
                if (!hasLoggedIn) {
                    ScaleAnimation scaleAnimation = new ScaleAnimation(
                            1.0f, 1.2f,
                            1.0f, 1.2f,
                            Animation.RELATIVE_TO_SELF, 0.5f,
                            Animation.RELATIVE_TO_SELF, 0.5f
                    );
                    scaleAnimation.setDuration(500);
                    scaleAnimation.setFillAfter(true);
                    binding.imgMainLogo.startAnimation(scaleAnimation);
                    new Handler(Looper.getMainLooper()).postDelayed(() -> {
                        startActivity(new Intent(SplashScreen.this, LoginActivity.class));
                        finish();
                    }, 1500);
                } else {
                    ScaleAnimation scaleAnimation = new ScaleAnimation(
                            1.0f, 1.4f,
                            1.0f, 1.4f,
                            Animation.RELATIVE_TO_SELF, 0.5f,
                            Animation.RELATIVE_TO_SELF, 0.5f
                    );
                    scaleAnimation.setDuration(2000);
                    scaleAnimation.setFillAfter(true);
                    binding.imgMainLogo.startAnimation(scaleAnimation);
                    /*new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            startActivity(new Intent(SplashScreen.this, DropDownActivity.class));
                            finish();
                        }
                    }, 2000);*/
                    new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            KSEBSsoManager ksebSsoManager = new KSEBSsoManager(SplashScreen.this);
                            if (ksebSsoManager.loadAuthState() != null) {
                                ksebSsoManager.refreshToken(new KSEBSsoManager.Callback() {
                                    @Override
                                    public void onSuccess(@NonNull AuthState authState, @Nullable JSONObject idTokenClaims) {
                                        startActivity(new Intent(SplashScreen.this, DropDownActivity.class));
                                        finish();
                                    }

                                    @Override
                                    public void onFailure(@NonNull String message) {
                                        Log.e("SplashScreen", "KSEB SSO token refresh failed: " + message);
                                        startActivity(new Intent(SplashScreen.this, DropDownActivity.class));
                                        finish();
                                    }
                                });
                            } else {
                                startActivity(new Intent(SplashScreen.this, DropDownActivity.class));
                                finish();
                            }
                        }
                    }, 2000);

                }
            }

        }
    }

    private void loginOrumanet(String applicationId, String feederId, String dtrId, String poleNo, String locationX, String locationY, String consumerDemand, String type, String consumerID, String accessToken) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("application_id", applicationId);
        jsonObject.addProperty("feeder_id", feederId);
        jsonObject.addProperty("dtr_id", dtrId);
        jsonObject.addProperty("pole_no", poleNo);
        jsonObject.addProperty("location_x", locationX);
        jsonObject.addProperty("location_y", locationY);
        jsonObject.addProperty("consumer_demand", consumerDemand);
        jsonObject.addProperty("consumerID", consumerID);
        jsonObject.addProperty("access_token", accessToken);
        ApiInterface apiInterface = RetrofitClient.getClient(SplashScreen.this).create(ApiInterface.class);
        Call<OrumanetLoginModel> call = apiInterface.orumanetLogin(jsonObject);
        call.enqueue(new Callback<OrumanetLoginModel>() {
            @Override
            public void onResponse(@NonNull Call<OrumanetLoginModel> call, @NonNull Response<OrumanetLoginModel> response) {
                if (response.code() == 200) {
                    OrumanetLoginModel orumanetLoginModel = response.body();
                    assert orumanetLoginModel != null;
                    if (orumanetLoginModel.getMsg().equalsIgnoreCase("ORUMANET data received successfully")) {
                        prefManager.setUserName(orumanetLoginModel.getEmployee().getEmployeeName());
                        prefManager.setUserType(orumanetLoginModel.getEmployee().getEmployeeCode());
                        prefManager.setAccessToken(orumanetLoginModel.getAccess());
                        prefManager.setName(orumanetLoginModel.getEmployee().getEmployeeName());
                        prefManager.setEmail(orumanetLoginModel.getEmployee().getMail());
                        Intent intent = new Intent(SplashScreen.this, MapActivity.class);
                        intent.putExtra("feeder_id", feederId);
                        intent.putExtra("dtr_id", dtrId);
                        intent.putExtra("pole_no", poleNo);
                        intent.putExtra("location_x", locationX);
                        intent.putExtra("location_y", locationY);
                        intent.putExtra("consumer_demand", consumerDemand);
                        intent.putExtra("application_id", applicationId);
                        intent.putExtra("consumerID", consumerID);
                        intent.putExtra("access_token", accessToken);
                        intent.putExtra("Type", type);
                        startActivity(intent);
                        finish();
                    } else {
                        Snackbar.make(binding.getRoot(), orumanetLoginModel.getMsg(), Snackbar.LENGTH_LONG).show();
                    }
                } else {
                    Snackbar snack = Snackbar.make(binding.getRoot(), response.message() + " - " + response.code(), Snackbar.LENGTH_INDEFINITE);
                    snack.show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<OrumanetLoginModel> call, @NonNull Throwable t) {
                Snackbar.make(binding.getRoot(), getString(R.string.error_msg), Snackbar.LENGTH_LONG).show();
            }
        });
    }

}