package com.techlabs.apdcl.view.activity;

import androidx.core.view.WindowInsetsControllerCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.ViewCompat;
import androidx.core.graphics.Insets;
import android.view.ViewGroup;
import android.graphics.Color;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.snackbar.Snackbar;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.BuildConfig;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.Utils.ResponseDataUtils;
import com.techlabs.apdcl.Utils.sso.KSEBSsoManager;
import com.techlabs.apdcl.databinding.ActivityLoginBinding;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;

import net.openid.appauth.AuthState;
import net.openid.appauth.AuthorizationRequest;

import org.json.JSONObject;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private PrefManager prefManager;
    private ActivityLoginBinding binding;
    private KSEBSsoManager KSEBSsoManager;
    private final ActivityResultLauncher<Intent> KSEBSsoLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), this::onKSEBSsoResult);

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        WindowInsetsControllerCompat insetsController = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        insetsController.setAppearanceLightStatusBars(false);
        insetsController.setAppearanceLightNavigationBars(false);
        int footerMargin = ((ViewGroup.MarginLayoutParams) binding.linearLayout3.getLayoutParams()).bottomMargin;
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            binding.loginScroll.setPadding(0, bars.top, 0, 0);
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) binding.linearLayout3.getLayoutParams();
            lp.bottomMargin = footerMargin + bars.bottom;
            binding.linearLayout3.setLayoutParams(lp);
            return insets;
        });
        prefManager = new PrefManager(LoginActivity.this);
        KSEBSsoManager = new KSEBSsoManager(this);

        Glide.with(LoginActivity.this).load(R.raw.electric_tower).into(binding.imageView);

        // the old user ID / password form is not used any more: show the splash while the KSEB login runs
        binding.mainCard.setVisibility(View.GONE);
        binding.splashOverlay.setVisibility(View.VISIBLE);

        if (savedInstanceState == null) {
            KSEBSsoManager.refreshToken(new KSEBSsoManager.Callback() {
                @Override
                public void onSuccess(@NonNull AuthState authState, @androidx.annotation.Nullable JSONObject idTokenClaims) {
                    if (isFinishing()) return;
                    if (BuildConfig.DEBUG) {
                        Log.d("KSEBSsoToken", "KSEB SSO access token renewed" + prefManager.getKsebSsoAccessToken());
                    }
                    autoLogin();
                }

                @Override
                public void onFailure(@NonNull String message) {
                    if (isFinishing()) return;
                    prefManager.setKsebSsoAccessToken("");
                    getKSEBSsoPage();
                }
            });
        }
    }

    private void autoLogin() {

        binding.mainCard.setVisibility(View.GONE);
        binding.splashOverlay.setVisibility(View.VISIBLE);
        String employeeCode = "";
        try {
            employeeCode = new JSONObject(prefManager.getKsebAccessTokenClaims()).optString("preferred_username", "");
        } catch (Exception ignored) {
        }
        if (employeeCode.isEmpty()) {
            Snackbar.make(binding.getRoot(), "Employee code not found in KSEB SSO login", Snackbar.LENGTH_INDEFINITE).setAnchorView(binding.linearLayout3).setAction("Retry", v -> getKSEBSsoPage()).show();
            return;
        }
        String finalEmployeeCode = employeeCode;
        prefManager.setEmployeeSeat("");
        getEmployeeSeats(getApplicationContext(), prefManager, () -> {
            if (isFinishing()) return;
            JSONObject seat = new JSONObject();
            try {
                seat = new JSONObject(prefManager.getEmployeeSeat());
            } catch (Exception ignored) {
            }
            if (seat.length() == 0) {
                Snackbar.make(binding.getRoot(), "Employee details not found, try again", Snackbar.LENGTH_INDEFINITE).setAnchorView(binding.linearLayout3).setAction("Retry", v -> getKSEBSsoPage()).show();
                return;
            }
            String designation = seat.optString("designation", "").trim();
            SendSsoLanding(designation, designation, seat.optString("office_name", "").trim(), seat.optString("mobile", "").trim(),
                    seat.optString("email", "").trim(), seat.optString("employee_name", "").trim(), finalEmployeeCode);
        });
    }
    private void SendSsoLanding(String position, String designation, String officeName, String mobile, String mail, String employeeName, String employeeCode) {
        binding.mainCard.setVisibility(View.GONE);
        ApiInterface apiInterface = RetrofitClient.getClient(this).create(ApiInterface.class);

        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("position", position);
        jsonObject.addProperty("designation", designation);
        jsonObject.addProperty("office_name", officeName);
        jsonObject.addProperty("mobile", mobile);
        jsonObject.addProperty("mail", mail);
        jsonObject.addProperty("employee_name", employeeName);
        jsonObject.addProperty("employee_code", employeeCode);
        jsonObject.addProperty("client", "mobile");
        apiInterface.ssoLanding(jsonObject).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                if ("already_logged_in".equalsIgnoreCase(response.raw().request().url().queryParameter("sso"))) {
                    Snackbar.make(binding.getRoot(), "User is already logged in", Snackbar.LENGTH_INDEFINITE).setAnchorView(binding.linearLayout3).setAction("Retry", v -> getKSEBSsoPage()).show();
                    return;
                }
                String code = response.raw().request().url().queryParameter("code");
                if (code == null) code = "";
                if (code.isEmpty()) {
                    try {
                        if (response.isSuccessful() && response.body() != null) {
                            code = response.body().string().trim();
                        }
                    } catch (Exception e) {
                        Log.d("Exception", String.valueOf(e.getLocalizedMessage()));
                    }
                    if (code.startsWith("{")) {
                        try {
                            JSONObject json = new JSONObject(code);
                            JSONObject data = json.optJSONObject("data") != null ? json.optJSONObject("data") : json;
                            if ("already_logged_in".equalsIgnoreCase(data.optString("sso", json.optString("sso", "")))) {
                                Snackbar.make(binding.getRoot(), "User is already logged in", Snackbar.LENGTH_INDEFINITE).setAnchorView(binding.linearLayout3).setAction("Retry", v -> getKSEBSsoPage()).show();
                                return;
                            }
                            code = data.optString("code", json.optString("code", "")).trim();
                        } catch (Exception e) {
                            Log.d("Exception", String.valueOf(e.getLocalizedMessage()));
                            code = "";
                        }
                    } else if (code.contains("code=")) {
                        code = code.substring(code.indexOf("code=") + 5).replace("\"", "").trim();
                    } else {
                        code = "";
                    }
                }
                if (code.isEmpty()) {
                    Snackbar.make(binding.getRoot(), response.message() + " - " + response.code(), Snackbar.LENGTH_INDEFINITE).setAnchorView(binding.linearLayout3).setAction("Retry", v -> getKSEBSsoPage()).show();
                    return;
                }
                ExchangeCode(code);
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                Snackbar.make(binding.getRoot(), getString(R.string.error_msg), Snackbar.LENGTH_INDEFINITE).setAnchorView(binding.linearLayout3).setAction("Retry", v -> getKSEBSsoPage()).show();
            }
        });
    }
    private void ExchangeCode(String code) {
        ApiInterface apiInterface = RetrofitClient.getClient(this).create(ApiInterface.class);
        apiInterface.exchangeCode(code).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(@NonNull Call<JsonObject> call, @NonNull Response<JsonObject> response) {
                JsonObject body = response.body();
                if (!response.isSuccessful() || body == null || !body.has("data") || !body.get("data").isJsonObject()) {
                    Snackbar.make(binding.getRoot(), response.message() + " - " + response.code(), Snackbar.LENGTH_INDEFINITE).setAnchorView(binding.linearLayout3).setAction("Retry", v -> getKSEBSsoPage()).show();
                    return;
                }
                JsonObject data = body.getAsJsonObject("data");
                String access = data.has("access") && data.get("access").isJsonPrimitive() ? data.get("access").getAsString() : "";
                String userName = data.has("Username") && data.get("Username").isJsonPrimitive() ? data.get("Username").getAsString() : "";
                if (access.isEmpty() || userName.isEmpty()) {
                    Snackbar.make(binding.getRoot(), getString(R.string.error_msg), Snackbar.LENGTH_INDEFINITE).setAnchorView(binding.linearLayout3).setAction("Retry", v -> getKSEBSsoPage()).show();
                    return;
                }
                prefManager.setIsUserLogin(true);
                prefManager.setUserName(userName);
                prefManager.setAccessToken(access);
                prefManager.setRefreshToken(data.has("refresh") && data.get("refresh").isJsonPrimitive() ? data.get("refresh").getAsString() : "");
                if (data.has("usertype") && data.get("usertype").isJsonPrimitive()) {
                    prefManager.setUserType(data.get("usertype").getAsString());
                    prefManager.setOriginalUserType(data.get("usertype").getAsString());
                } else {
                    prefManager.setUserType("Admin");
                    prefManager.setOriginalUserType("Admin");
                }
                startActivity(new Intent(LoginActivity.this, ModuleSelectActivity.class));
                finish();
            }

            @Override
            public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
                Snackbar.make(binding.getRoot(), getString(R.string.error_msg), Snackbar.LENGTH_INDEFINITE).setAnchorView(binding.linearLayout3).setAction("Retry", v -> getKSEBSsoPage()).show();
            }
        });
    }

    private void getKSEBSsoPage() {
        if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(LoginActivity.this)) {
            AuthorizationRequest request = KSEBSsoManager.buildAuthRequest();
            Intent ssoIntent = new Intent(LoginActivity.this, KSEBSsoWebViewActivity.class);
            ssoIntent.putExtra(KSEBSsoWebViewActivity.EXTRA_AUTH_URL, request.toUri().toString());
            ssoIntent.putExtra(KSEBSsoWebViewActivity.EXTRA_REQUEST_JSON, request.jsonSerializeString());
            KSEBSsoLauncher.launch(ssoIntent);
        } else {
            Snackbar.make(binding.getRoot(), getString(R.string.no_internet_connection), Snackbar.LENGTH_INDEFINITE).setAnchorView(binding.linearLayout3)
                    .setAction("Retry", v -> getKSEBSsoPage()).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (KSEBSsoManager != null) {
            KSEBSsoManager.dispose();
        }
    }

    private void onKSEBSsoResult(androidx.activity.result.ActivityResult result) {
        Intent data = result.getData();
        if (data == null) {
            Snackbar.make(binding.getRoot(), "KSEB SSO login cancelled", Snackbar.LENGTH_INDEFINITE).setAnchorView(binding.linearLayout3).setAction("Retry", v -> getKSEBSsoPage()).show();
            return;
        }
        String requestJson = data.getStringExtra(KSEBSsoWebViewActivity.EXTRA_REQUEST_JSON);
        String code = data.getStringExtra(KSEBSsoWebViewActivity.EXTRA_CODE);
        String state = data.getStringExtra(KSEBSsoWebViewActivity.EXTRA_STATE);
        String error = data.getStringExtra(KSEBSsoWebViewActivity.EXTRA_ERROR);
        if (requestJson == null) {
            Snackbar.make(binding.getRoot(), "KSEB SSO login cancelled", Snackbar.LENGTH_INDEFINITE).setAnchorView(binding.linearLayout3).setAction("Retry", v -> getKSEBSsoPage()).show();
            return;
        }
        KSEBSsoManager.handleWebViewRedirect(requestJson, code, state, error, new KSEBSsoManager.Callback() {
            @Override
            public void onSuccess(@NonNull AuthState authState, @androidx.annotation.Nullable JSONObject idTokenClaims) {
                prefManager.setKsebSsoAccessToken(authState.getAccessToken());
                if (BuildConfig.DEBUG) {
                    Log.d("KSEBSsoToken", "KSEB SSO access token saved" + prefManager.getKsebSsoAccessToken());
                }
                autoLogin();
            }

            @Override
            public void onFailure(@NonNull String message) {
                Snackbar.make(binding.getRoot(), "KSEB SSO login failed: " + message, Snackbar.LENGTH_INDEFINITE).setAnchorView(binding.linearLayout3).setAction("Retry", v -> getKSEBSsoPage()).show();
            }
        });
    }

    static void getEmployeeSeats(Context context, PrefManager prefManager, Runnable onSaved) {
        String employeeCode = "";
        try {
            employeeCode = new JSONObject(prefManager.getKsebAccessTokenClaims()).optString("preferred_username", "");
        } catch (Exception ignored) {
        }
        if (employeeCode.isEmpty()) {
            if (onSaved != null) onSaved.run();
            return;
        }
        ApiInterface apiInterface = RetrofitClient.getClient(context.getApplicationContext()).create(ApiInterface.class);
        apiInterface.getSeatsForEmployeeCode(employeeCode).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(@NonNull Call<JsonObject> call, @NonNull Response<JsonObject> response) {
                JsonObject body = response.body();
                if (!response.isSuccessful() || body == null || !body.has("result_data") || !body.get("result_data").isJsonArray()
                        || body.getAsJsonArray("result_data").size() == 0) {
                    if (onSaved != null) onSaved.run();
                    return;
                }

                try {
                    JsonObject seat = body.getAsJsonArray("result_data").get(0).getAsJsonObject();
                    for (JsonElement element : body.getAsJsonArray("result_data")) {
                        JsonObject item = element.getAsJsonObject();
                        if (item.has("category_flag") && !item.get("category_flag").isJsonNull() && item.get("category_flag").getAsInt() == 1) {
                            seat = item;
                            break;
                        }
                    }
                    if (seat.has("employee_name") && !seat.get("employee_name").isJsonNull()) prefManager.setName(seat.get("employee_name").getAsString().trim());
                    if (seat.has("designation") && !seat.get("designation").isJsonNull()) prefManager.setDesignation(seat.get("designation").getAsString().trim());
                    if (seat.has("office_name") && !seat.get("office_name").isJsonNull()) prefManager.setPlace_Of_Work(seat.get("office_name").getAsString().trim());
                    prefManager.setEmployeeSeat(seat.toString());
                } catch (Exception e) {
                    Log.d("EmployeeSeats", String.valueOf(e.getMessage()));
                }
                if (onSaved != null) onSaved.run();
            }

            @Override
            public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
                Log.d("EmployeeSeats", String.valueOf(t.getMessage()));
                if (onSaved != null) onSaved.run();
            }
        });
    }

}
