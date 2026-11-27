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
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;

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
import com.techlabs.apdcl.models.LoginModel;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;

import net.openid.appauth.AuthState;
import net.openid.appauth.AuthorizationRequest;

import org.json.JSONObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private PrefManager prefManager;
    private ActivityLoginBinding binding;
    private boolean isPasswordVisible = false;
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

        binding.loginBtn.setOnClickListener(view -> {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            view = getCurrentFocus();
            if (view != null) {
                imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
            CheckDetails();
        });

        binding.imgVisible.setOnClickListener(v -> {
            if (isPasswordVisible) {
                binding.passwordEdtTxt.setTransformationMethod(PasswordTransformationMethod.getInstance());
                binding.imgVisible.setImageResource(R.drawable.ic_visibility_off);
            } else {
                binding.passwordEdtTxt.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                binding.imgVisible.setImageResource(R.drawable.ic_visibility);
            }
            isPasswordVisible = !isPasswordVisible;
            binding.passwordEdtTxt.setSelection(binding.passwordEdtTxt.getText().length());
        });

//         testing: SSO off, show the normal login form
        if (!BuildConfig.KSEB_GIS_USER_ID.isEmpty() && !BuildConfig.KSEB_GIS_PASSWORD.isEmpty()) {
            binding.mainCard.setVisibility(View.GONE);
            binding.splashOverlay.setVisibility(View.VISIBLE);
        }

        if (savedInstanceState == null) {
            KSEBSsoManager.refreshToken(new KSEBSsoManager.Callback() {
                @Override
                public void onSuccess(@NonNull AuthState authState, @androidx.annotation.Nullable JSONObject idTokenClaims) {
                    if (isFinishing()) return;
                    if (BuildConfig.DEBUG) {
                        Log.d("KSEBSsoToken", "Renewed KSEB SSO access token: " + prefManager.getKsebSsoAccessToken());
                    }
                    autoLogin();
                }

                @Override
                public void onFailure(@NonNull String message) {
                    if (isFinishing()) return;
                    prefManager.setKsebSsoAccessToken("");
                    startKsebSso();
                }
            });
        }
    }

    private void autoLogin() {
        if (!BuildConfig.KSEB_GIS_USER_ID.isEmpty() && !BuildConfig.KSEB_GIS_PASSWORD.isEmpty()) {
            SendLoginData(BuildConfig.KSEB_GIS_USER_ID, BuildConfig.KSEB_GIS_PASSWORD);
        } else {
            binding.mainCard.setVisibility(View.VISIBLE);
            binding.splashOverlay.setVisibility(View.GONE);
            Snackbar.make(binding.getRoot(), "KSEB SSO login successful, enter your user ID and password", Snackbar.LENGTH_LONG).setAnchorView(binding.linearLayout3).show();
            binding.userNameEdtTxt.requestFocus();
        }
    }

    private void loginFailed(String message) {
        if (!BuildConfig.KSEB_GIS_USER_ID.isEmpty() && !BuildConfig.KSEB_GIS_PASSWORD.isEmpty()) {
            Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_INDEFINITE).setAnchorView(binding.linearLayout3).setAction("Retry", v -> autoLogin()).show();
        } else {
            binding.mainCard.setVisibility(View.VISIBLE);
            binding.splashOverlay.setVisibility(View.GONE);
            Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_LONG).setAnchorView(binding.linearLayout3).show();
        }
    }

    private void startKsebSso() {
        if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(LoginActivity.this)) {
            AuthorizationRequest request = KSEBSsoManager.buildAuthRequest();
            Intent ssoIntent = new Intent(LoginActivity.this, KSEBSsoWebViewActivity.class);
            ssoIntent.putExtra(KSEBSsoWebViewActivity.EXTRA_AUTH_URL, request.toUri().toString());
            ssoIntent.putExtra(KSEBSsoWebViewActivity.EXTRA_REQUEST_JSON, request.jsonSerializeString());
            KSEBSsoLauncher.launch(ssoIntent);
        } else {
            Snackbar.make(binding.getRoot(), getString(R.string.no_internet_connection), Snackbar.LENGTH_INDEFINITE).setAnchorView(binding.linearLayout3)
                    .setAction("Retry", v -> startKsebSso()).show();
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
            Snackbar.make(binding.getRoot(), "KSEB SSO login cancelled", Snackbar.LENGTH_INDEFINITE).setAnchorView(binding.linearLayout3).setAction("Retry", v -> startKsebSso()).show();
            return;
        }
        String requestJson = data.getStringExtra(KSEBSsoWebViewActivity.EXTRA_REQUEST_JSON);
        String code = data.getStringExtra(KSEBSsoWebViewActivity.EXTRA_CODE);
        String state = data.getStringExtra(KSEBSsoWebViewActivity.EXTRA_STATE);
        String error = data.getStringExtra(KSEBSsoWebViewActivity.EXTRA_ERROR);
        if (requestJson == null) {
            Snackbar.make(binding.getRoot(), "KSEB SSO login cancelled", Snackbar.LENGTH_INDEFINITE).setAnchorView(binding.linearLayout3).setAction("Retry", v -> startKsebSso()).show();
            return;
        }
        KSEBSsoManager.handleWebViewRedirect(requestJson, code, state, error, new KSEBSsoManager.Callback() {
            @Override
            public void onSuccess(@NonNull AuthState authState, @androidx.annotation.Nullable JSONObject idTokenClaims) {
                prefManager.setKsebSsoAccessToken(authState.getAccessToken());
                if (BuildConfig.DEBUG) {
                    Log.d("KSEBSsoToken", "Saved KSEB SSO access token: " + prefManager.getKsebSsoAccessToken());
                }
                autoLogin();
            }

            @Override
            public void onFailure(@NonNull String message) {
                Snackbar.make(binding.getRoot(), "KSEB SSO login failed: " + message, Snackbar.LENGTH_INDEFINITE).setAnchorView(binding.linearLayout3).setAction("Retry", v -> startKsebSso()).show();
            }
        });
    }

    // Employee details for Profile (also called from Profile when nothing is saved yet): employee code = "preferred_username" of the KSEB SSO (web view) login
    static void getEmployeeSeats(Context context, PrefManager prefManager, Runnable onSaved) {
        String employeeCode = "";
        try {
            employeeCode = new JSONObject(prefManager.getKsebAccessTokenClaims()).optString("preferred_username", "");
        } catch (Exception ignored) {
        }
        if (employeeCode.isEmpty()) return;
        ApiInterface apiInterface = RetrofitClient.getClient(context.getApplicationContext()).create(ApiInterface.class);
        apiInterface.getSeatsForEmployeeCode(employeeCode).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(@NonNull Call<JsonObject> call, @NonNull Response<JsonObject> response) {
                JsonObject body = response.body();
                if (!response.isSuccessful() || body == null || !body.has("result_data") || !body.get("result_data").isJsonArray()
                        || body.getAsJsonArray("result_data").size() == 0) return;
                // Main seat (category_flag = 1), else the first one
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
                if (onSaved != null) onSaved.run();
            }

            @Override
            public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
                Log.d("EmployeeSeats", String.valueOf(t.getMessage()));
            }
        });
    }

    private void CheckDetails() {
        binding.userNameEdtTxt.setError(null);
        binding.passwordEdtTxt.setError(null);
        boolean isCancel = false;
        View focusView = null;

        if (binding.passwordEdtTxt.getText().toString().trim().isEmpty()) {
            binding.passwordEdtTxt.setError("Please enter the password");
            focusView = binding.passwordEdtTxt;
            isCancel = true;
        }

        if (binding.userNameEdtTxt.getText().toString().trim().isEmpty()) {
            binding.userNameEdtTxt.setError("Please enter the username");
            focusView = binding.userNameEdtTxt;
            isCancel = true;
        } else if (binding.userNameEdtTxt.getText().toString().trim().length() < 3) {
            binding.userNameEdtTxt.setError("Please enter minimum three letter");
            focusView = binding.userNameEdtTxt;
            isCancel = true;
        }

        if (isCancel) {
            focusView.requestFocus();
//            testing: SSO off, show the normal login form
         } else if (prefManager.getKsebSsoAccessToken().isEmpty()) {
             Snackbar.make(binding.getRoot(), "Login with KSEB SSO first", Snackbar.LENGTH_LONG).setAnchorView(binding.linearLayout3).show();
             startKsebSso();
        } else {
            if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(LoginActivity.this)) {
                SendLoginData(binding.userNameEdtTxt.getText().toString().trim(), binding.passwordEdtTxt.getText().toString().trim());
            } else {
                Snackbar snackbar = Snackbar.make(binding.getRoot(), getString(R.string.no_internet_connection), Snackbar.LENGTH_INDEFINITE).setAnchorView(binding.linearLayout3);
                snackbar.setAction("Retry", v -> {
                    if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(LoginActivity.this)) {
                        snackbar.dismiss();
                        SendLoginData(
                                binding.userNameEdtTxt.getText().toString().trim(),
                                binding.passwordEdtTxt.getText().toString().trim()
                        );
                    }
                });
                snackbar.show();
            }
        }
    }

    private void SendLoginData(String userName, String passWord) {
        binding.mainCard.setVisibility(View.GONE);
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("user_id", userName);
        jsonObject.addProperty("password", passWord);
        ApiInterface apiInterface = RetrofitClient.getClient(this).create(ApiInterface.class);
        Call<LoginModel> call = apiInterface.login(jsonObject);
        call.enqueue(new Callback<LoginModel>() {
            @Override
            public void onResponse(@NonNull Call<LoginModel> call, @NonNull Response<LoginModel> response) {
                if (response.code() == 200) {
                    try {
                        LoginModel loginModel = response.body();
                        if (loginModel != null) {
                            if (loginModel.getMsg() != null && loginModel.getUsername() != null && !loginModel.getUsername().isEmpty() && !loginModel.getUsername().contains("Logged in successfully")) {
                                prefManager.setIsUserLogin(true);
                                prefManager.setUserName(loginModel.getUsername());
                                prefManager.setUserType(loginModel.getUsertype());
                                prefManager.setOriginalUserType(loginModel.getUsertype());
                                prefManager.setAccessToken(loginModel.getAccess());
                                prefManager.setName(loginModel.getName());
                                prefManager.setEmail(loginModel.getEmail());
                                prefManager.setLastLogin(loginModel.getLoginTime());
                                prefManager.setLastLogout(loginModel.getLogoutTime());
                                prefManager.setDesignation(loginModel.getDesignation() != null ? String.valueOf(loginModel.getDesignation()) : "");
                                prefManager.setPlace_Of_Work(loginModel.getPlaceOfWork() != null ? String.valueOf(loginModel.getPlaceOfWork()) : "");
                                prefManager.setRegion(loginModel.getRegion() != null ? String.valueOf(loginModel.getRegion()) : "");
                                prefManager.setZone(loginModel.getZone() != null ? String.valueOf(loginModel.getZone()) : "");
                                prefManager.setCircle(loginModel.getCircle() != null ? String.valueOf(loginModel.getCircle()) : "");
                                getEmployeeSeats(getApplicationContext(), prefManager, null);
                                startActivity(new Intent(LoginActivity.this, ModuleSelectActivity.class));
                                finish();
                            } else {
                                loginFailed(loginModel.getMsg() != null ? loginModel.getMsg() : getString(R.string.error_msg));
                            }
                        } else {
                            loginFailed(getString(R.string.error_msg));
                        }
                    } catch (Exception e) {
                        Log.d("Exception", String.valueOf(e.getLocalizedMessage()));
                        loginFailed(getString(R.string.error_msg));
                    }
                } else if (response.code() == 401) {
                    // SSO turned off for API testing:
                     prefManager.setKsebSsoAccessToken("");
                     startKsebSso();
                    loginFailed(response.message() + " - " + response.code());
                } else {
                    loginFailed(response.message() + " - " + response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<LoginModel> call, @NonNull Throwable t) {
                loginFailed(getString(R.string.error_msg));
            }
        });
    }
}
