package com.techlabs.apdcl.view.activity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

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

        loadProfileData();
        if (prefManager.getEmployeeSeat() == null || prefManager.getEmployeeSeat().isBlank()) {
            LoginActivity.getEmployeeSeats(this, prefManager, () -> {
                if (!isFinishing() && !isDestroyed()) loadProfileData();
            });
        }

        binding.btnLogout.setOnClickListener(v -> {
            if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(this)) {
                logout();
            } else {
                Snackbar.make(binding.getRoot(), getString(R.string.no_internet_connection), Snackbar.LENGTH_INDEFINITE)
                        .setAction("Retry", v1 -> {
                            if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(Profile.this)) {
                                logout();
                            }
                        }).show();
            }
        });
    }

    @SuppressLint("SetTextI18n")
    private void loadProfileData() {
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

            binding.emailTv.setText(seat.optString("email", "").trim());
            binding.mobileNoTv.setText(seat.optString("mobile", "").trim());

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

        /* Backup: previous profile data from the 905 app login (Region row and Session card are hidden in the layout)
         String name = prefManager.getName();
         binding.profileName.setText((name != null && !name.isBlank()) ? name : "");
         String designation = prefManager.getDesignation();
         String userType = designation != null && !designation.isBlank() ? designation : prefManager.getUserType();
         String userName = prefManager.getUserName();
         if (userType != null && !userType.isBlank() && userName != null && !userName.isBlank()) {
             binding.empProfileIdTv.setText(userType + " | ID: " + userName);
         } else if (userName != null && !userName.isBlank()) {
             binding.empProfileIdTv.setText("ID: " + userName);
         } else {
             binding.empProfileIdTv.setText("");
         }
         String email = prefManager.getEmail();
         binding.emailTv.setText((email != null && !email.isBlank()) ? email : "");
         binding.mobileNoTv.setText("");
         binding.placeWorkTv.setText(prefManager.getPlace_Of_Work());
         StringBuilder area = new StringBuilder();
         for (String part : new String[]{prefManager.getRegion(), prefManager.getZone(), prefManager.getCircle()}) {
             if (part != null && !part.isBlank()) {
                 if (area.length() > 0) area.append(" / ");
                 area.append(part);
             }
         }
         binding.regionDivisionCircleTv.setText(area.toString());
         String lastLogin = prefManager.getLastLogin();
         binding.tvLastLogin.setText(lastLogin != null && !lastLogin.isBlank() ? ResponseDataUtils.formatDateTime(lastLogin) : "");
         String lastLogout = prefManager.getLastLogout();
         binding.tvLastLogout.setText(lastLogout != null && !lastLogout.isBlank() ? ResponseDataUtils.formatDateTime(lastLogout) : "");*/
    }


    private void logout() {

        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("token", prefManager.getAccessToken());
        Retrofit retrofit = RetrofitClient.getClient(this);
        ApiInterface apiInterface = retrofit.create(ApiInterface.class);
        Call<Logout> call = apiInterface.logout(jsonObject);
        call.enqueue(new Callback<Logout>() {
            @Override
            public void onResponse(@NonNull Call<Logout> call, @NonNull Response<Logout> response) {
                if (response.code() == 200) {
                    Logout logout = response.body();
                    assert logout != null;
                    // if (logout.getMessage().equalsIgnoreCase("Logout successful")||logout.getMessage().equalsIgnoreCase("Already logged out")) {
                    // assert is off on Android, so check body and message for null here
                    if (logout != null && logout.getMessage() != null && (logout.getMessage().equalsIgnoreCase("Logout successful") || logout.getMessage().equalsIgnoreCase("Already logged out"))) {
                        clearPrefAndGoToLogin();
                    } else {
                        showErrorToast(logout != null && logout.getMessage() != null ? logout.getMessage() : getString(R.string.error_msg));
                    }
                } else if (response.code() == 401) {
                    clearPrefAndGoToLogin();
                } else {
                    showErrorToast(response.message() + " - " + response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<Logout> call, @NonNull Throwable t) {
                showErrorToast(getString(R.string.error));
            }
        });
    }

    private void clearPrefAndGoToLogin() {
        prefManager.clearLoginSession();
        new KSEBSsoManager(this).logout(new KSEBSsoManager.LogoutCallback() {
            @Override
            public void onSuccess() {
                Intent intent = new Intent(Profile.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }

            @Override
            public void onFailure(@NonNull String message) {
                Log.e("KSEBSsoManager", "Failed to end KSEB SSO session: " + message);
                Intent intent = new Intent(Profile.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });
    }

    @SuppressLint("InflateParams")
    private void showErrorToast(String headerMessage) {
        View layout = LayoutInflater.from(Profile.this).inflate(R.layout.toast_layout, null);
        TextView ok = layout.findViewById(R.id.okBtn);
        TextView header = layout.findViewById(R.id.headerTv);
        TextView description = layout.findViewById(R.id.descripTv);
        header.setText(headerMessage);
        description.setText(getString(R.string.error_msg));
        ok.setOnClickListener(v -> logout());
        Toast toast = new Toast(Profile.this);
        toast.setGravity(Gravity.FILL_HORIZONTAL | Gravity.BOTTOM, 0, 0);
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setView(layout);
        toast.show();
    }
}