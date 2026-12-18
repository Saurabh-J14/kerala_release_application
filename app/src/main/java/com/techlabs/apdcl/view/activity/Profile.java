package com.techlabs.apdcl.view.activity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.snackbar.Snackbar;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.Utils.ResponseDataUtils;
import com.techlabs.apdcl.Utils.sso.KSEBSsoManager;
import com.techlabs.apdcl.databinding.ActivityProfileBinding;
import com.techlabs.apdcl.models.Logout;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;

import org.json.JSONObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class Profile extends AppCompatActivity {
    private ActivityProfileBinding binding;
    private PrefManager prefManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        prefManager = new PrefManager(this);

        int logoutMargin = ((ViewGroup.MarginLayoutParams) binding.btnLogout.getLayoutParams()).bottomMargin;
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.navigationBars());
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) binding.btnLogout.getLayoutParams();
            lp.bottomMargin = logoutMargin + bars.bottom;
            binding.btnLogout.setLayoutParams(lp);
            return insets;
        });

        getProfileData();
        if (prefManager.getEmployeeSeat() == null || prefManager.getEmployeeSeat().isBlank()) {
            LoginActivity.getEmployeeSeats(this, prefManager, () -> {
                if (!isFinishing() && !isDestroyed()) getProfileData();
            });
        }

        binding.btnLogout.setOnClickListener(v -> {
            if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(this)) {
                getLogout();
            } else {
                Snackbar.make(binding.getRoot(), getString(R.string.no_internet_connection), Snackbar.LENGTH_INDEFINITE)
                        .setAction("Retry", v1 -> {
                            if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(Profile.this)) {
                                getLogout();
                            }
                        }).show();
            }
        });
    }

    @SuppressLint("SetTextI18n")
    private void getProfileData() {
        try {
            JSONObject seat = new JSONObject();
            String seatJson = prefManager.getEmployeeSeat();
            if (seatJson != null && !seatJson.isBlank()) seat = new JSONObject(seatJson);
            String employeeCode = "";
            try {
                employeeCode = new JSONObject(prefManager.getKsebAccessTokenClaims()).optString("preferred_username", "");
            } catch (Exception ignored) {
            }

            binding.profileName.setText(seat.optString("employee_name", "").trim());
            String designation = seat.optString("designation", "").trim();
            if (!employeeCode.isEmpty()) {
                binding.empProfileIdTv.setText((designation.isEmpty() ? "" : designation + " | ") + "Emp Code: " + employeeCode);
            } else {
                binding.empProfileIdTv.setText(designation);
            }

            String email = seat.optString("email", "").trim();
            String mobile = seat.optString("mobile", "").trim();
            if (email.equalsIgnoreCase("null")) email = "";
            if (mobile.equalsIgnoreCase("null")) mobile = "";
            binding.emailTv.setText(email);
            binding.mobileNoTv.setText(mobile);
            binding.emailRow.setVisibility(email.isEmpty() ? View.GONE : View.VISIBLE);
            binding.mobileRow.setVisibility(mobile.isEmpty() ? View.GONE : View.VISIBLE);
            binding.contactDivider.setVisibility(!email.isEmpty() && !mobile.isEmpty() ? View.VISIBLE : View.GONE);
            binding.contactCard.setVisibility(email.isEmpty() && mobile.isEmpty() ? View.GONE : View.VISIBLE);

            binding.placeWorkTv.setText(seat.optString("office_name", "").trim());
            binding.officeGroupTv.setText(seat.optString("office_group", "").trim());
            binding.roleTv.setText(seat.optString("role_description", "").trim());
            binding.seatCodeTv.setText(seat.optString("seat_code", "").trim());
            String assignDate = seat.optString("assign_date", "").trim();
            try {
                binding.assignDateTv.setText(assignDate.isEmpty() ? "" : ResponseDataUtils.formatDateTime(assignDate));
            } catch (Exception e) {
                binding.assignDateTv.setText(assignDate);
            }
        } catch (Exception e) {
            Log.d("ProfileException", String.valueOf(e.getLocalizedMessage()));
        }

    }


    private void getLogout() {
        if (!binding.btnLogout.isEnabled()) return;
        binding.btnLogout.setEnabled(false);

        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("token", prefManager.getAccessToken());
        Retrofit retrofit = RetrofitClient.getClient(this);
        ApiInterface apiInterface = retrofit.create(ApiInterface.class);
        Call<Logout> call = apiInterface.logout(jsonObject);

        call.enqueue(new Callback<Logout>() {
            @Override
            public void onResponse(@NonNull Call<Logout> call, @NonNull Response<Logout> response) {
                Log.d("Logout", "server logout: " + response.code());
            }

            @Override
            public void onFailure(@NonNull Call<Logout> call, @NonNull Throwable t) {
                Log.d("Logout", "server logout failed: " + t.getMessage());
            }
        });
        clearPrefDataToLogin();
    }

    private void clearPrefDataToLogin() {
        new KSEBSsoManager(this).logout(new KSEBSsoManager.LogoutCallback() {
            @Override
            public void onSuccess() {
                prefManager.clearLoginSession();
                Intent intent = new Intent(Profile.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }

            @Override
            public void onFailure(@NonNull String message) {
                Log.e("KSEBSsoManager", "Failed to end KSEB SSO session: " + message);
                prefManager.clearLoginSession();
                Intent intent = new Intent(Profile.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });
    }

}