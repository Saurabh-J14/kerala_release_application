package com.techlabs.apdcl.view.activity;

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
import com.google.gson.Gson;
import com.google.gson.JsonObject;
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

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private static final String KSEB_SSO_LOGIN_NEW_URL = "https://hris.kseb.in/ipdstest/api/ipds/gis/AdminPanel/user/loginNew/";
    private static final String GIS_API_KEY = "a57a53b49a258aa97021735f9b9540709004fd0ae0a583a12f24590d17c78691d4249be46dd20dae";

    private PrefManager prefManager;
    private ActivityLoginBinding binding;
    private boolean isPasswordVisible = false;
    private KSEBSsoManager KSEBSsoManager;
    private final OkHttpClient ksebGatewayHttpClient = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build();
    private final ActivityResultLauncher<Intent> KSEBSsoLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), this::onKSEBSsoResult);

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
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

        binding.ksebSsoBtn.setOnClickListener(v -> {
            if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(LoginActivity.this)) {
                AuthorizationRequest request = KSEBSsoManager.buildAuthRequest();
                Intent ssoIntent = new Intent(LoginActivity.this, KSEBSsoWebViewActivity.class);
                ssoIntent.putExtra(KSEBSsoWebViewActivity.EXTRA_AUTH_URL, request.toUri().toString());
                ssoIntent.putExtra(KSEBSsoWebViewActivity.EXTRA_REQUEST_JSON, request.jsonSerializeString());
                KSEBSsoLauncher.launch(ssoIntent);
            } else {
                Snackbar.make(binding.getRoot(), getString(R.string.no_internet_connection), Snackbar.LENGTH_LONG).show();
            }
        });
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
            Snackbar.make(binding.getRoot(), "KSEB SSO login cancelled", Snackbar.LENGTH_LONG).show();
            return;
        }
        String requestJson = data.getStringExtra(KSEBSsoWebViewActivity.EXTRA_REQUEST_JSON);
        String code = data.getStringExtra(KSEBSsoWebViewActivity.EXTRA_CODE);
        String state = data.getStringExtra(KSEBSsoWebViewActivity.EXTRA_STATE);
        String error = data.getStringExtra(KSEBSsoWebViewActivity.EXTRA_ERROR);
        if (requestJson == null) {
            Snackbar.make(binding.getRoot(), "KSEB SSO login cancelled", Snackbar.LENGTH_LONG).show();
            return;
        }
        KSEBSsoManager.handleWebViewRedirect(requestJson, code, state, error, new KSEBSsoManager.Callback() {
            @Override
            public void onSuccess(@NonNull AuthState authState, @androidx.annotation.Nullable JSONObject idTokenClaims) {
                prefManager.setKsebSsoAccessToken(authState.getAccessToken());
                JSONObject claims = idTokenClaims;
                if (claims == null || claims.optString("preferred_username").isEmpty()) {
                    try {
                        claims = new JSONObject(prefManager.getKsebAccessTokenClaims());
                    } catch (Exception e) {
                        claims = new JSONObject();
                    }
                }
                String employeeCode = claims.optString("preferred_username");
                if (employeeCode.isEmpty()) {
                    Snackbar.make(binding.getRoot(), "KSEB SSO login failed: employee code not found", Snackbar.LENGTH_LONG).show();
                    return;
                }
                long authTime = claims.optLong("auth_time");
                prefManager.setIsUserLogin(true);
                prefManager.setUserName(employeeCode);
                prefManager.setAccessToken(authState.getAccessToken());
                prefManager.setName(claims.optString("name"));
                prefManager.setEmail(claims.optString("email"));
                prefManager.setLastLogin(authTime > 0 ? new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date(authTime * 1000)) : "");
                startActivity(new Intent(LoginActivity.this, DropDownActivity.class));
                finish();
            }

/*
            public void onSuccess(@NonNull AuthState authState, @androidx.annotation.Nullable JSONObject idTokenClaims) {
                prefManager.setKsebSsoAccessToken(authState.getAccessToken());
                String employeeCode = idTokenClaims != null ? idTokenClaims.optString("preferred_username") : "";
                if (employeeCode.isEmpty()) {
                    try {
                        employeeCode = new JSONObject(prefManager.getKsebAccessTokenClaims()).optString("preferred_username");
                    } catch (Exception e) {
                        employeeCode = "";
                    }
                }
                if (employeeCode.isEmpty()) {
                    Snackbar.make(binding.getRoot(), "KSEB SSO login failed: employee code not found", Snackbar.LENGTH_LONG).show();
                    return;
                }
                callKSEBSsoLoginNew(employeeCode);
            }
*/

            @Override
            public void onFailure(@NonNull String message) {
                Snackbar.make(binding.getRoot(), "KSEB SSO login failed: " + message, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void callKSEBSsoLoginNew(String employeeCode) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("user_id", employeeCode);
        jsonObject.addProperty("password", "ttpl@123");

        RequestBody body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), jsonObject.toString());
        Request request = new Request.Builder()
                .url(KSEB_SSO_LOGIN_NEW_URL)
                .post(body)
                .addHeader("Content-Type", "application/json")
                .addHeader("x-api-key", GIS_API_KEY)
                .addHeader("Authorization", "Bearer " + prefManager.getKsebSsoAccessToken())
                .build();

        ksebGatewayHttpClient.newCall(request).enqueue(new okhttp3.Callback() {
            @Override
            public void onFailure(@NonNull okhttp3.Call call, @NonNull IOException e) {
                Log.e("KSEBSsoLoginNew", "GIS loginNew failed for " + employeeCode, e);
                String reason = e.getMessage() != null ? e.getMessage() : getString(R.string.error_msg);
                runOnUiThread(() -> Snackbar.make(binding.getRoot(), "GIS login failed (" + employeeCode + "): " + reason, Snackbar.LENGTH_LONG).show());
            }

            @Override
            public void onResponse(@NonNull okhttp3.Call call, @NonNull okhttp3.Response response) {
                try (ResponseBody responseBody = response.body()) {
                    String bodyStr = responseBody != null ? responseBody.string() : "";
                    if (!response.isSuccessful()) {
                        int code = response.code();
                        String serverMessage = "";
                        try {
                            JSONObject errorJson = new JSONObject(bodyStr);
                            serverMessage = errorJson.optString("msg", errorJson.optString("detail", errorJson.optString("message", "")));
                        } catch (Exception e) {
                            serverMessage = "";
                        }
                        String errorText = !serverMessage.isEmpty() ? serverMessage + " (" + employeeCode + ")" : response.message() + " - " + code;
                        runOnUiThread(() -> Snackbar.make(binding.getRoot(), errorText, Snackbar.LENGTH_LONG).show());
                        return;
                    }
                    LoginModel loginModel = new Gson().fromJson(bodyStr, LoginModel.class);
                    runOnUiThread(() -> {
                        if (loginModel != null && loginModel.getMsg() != null && loginModel.getUsername() != null && !loginModel.getUsername().isEmpty() && !loginModel.getUsername().contains("Logged in successfully")) {
                            prefManager.setIsUserLogin(true);
                            prefManager.setUserName(loginModel.getUsername());
                            prefManager.setUserType(loginModel.getUsertype());
                            prefManager.setOriginalUserType(loginModel.getUsertype());
                            prefManager.setAccessToken(loginModel.getAccess());
                            prefManager.setName(loginModel.getName());
                            prefManager.setEmail(loginModel.getEmail());
                            prefManager.setLastLogin(loginModel.getLoginTime());
                            prefManager.setLastLogout(loginModel.getLogoutTime());
                            startActivity(new Intent(LoginActivity.this, SplashScreen.class));
                            finish();
                        } else {
                            String message = loginModel != null && loginModel.getMsg() != null ? loginModel.getMsg() : getString(R.string.error_msg);
                            Snackbar.make(binding.getRoot(), message + " (" + employeeCode + ")", Snackbar.LENGTH_LONG).show();
                        }
                    });
                } catch (Exception e) {
                    Log.d("Exception", String.valueOf(e.getLocalizedMessage()));
                }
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
        } else {
            if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(LoginActivity.this)) {
                SendLoginData(binding.userNameEdtTxt.getText().toString().trim(), binding.passwordEdtTxt.getText().toString().trim());
            } else {
                Snackbar snackbar = Snackbar.make(binding.getRoot(), getString(R.string.no_internet_connection), Snackbar.LENGTH_INDEFINITE);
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
                            if (loginModel.getMsg() != null && !loginModel.getUsername().isEmpty() && !loginModel.getUsername().contains("Logged in successfully")) {
                                prefManager.setIsUserLogin(true);
                                prefManager.setUserName(loginModel.getUsername());
                                prefManager.setUserType(loginModel.getUsertype());
                                prefManager.setOriginalUserType(loginModel.getUsertype());
                                prefManager.setAccessToken(loginModel.getAccess());
                                prefManager.setName(loginModel.getName());
                                prefManager.setEmail(loginModel.getEmail());
                                prefManager.setLastLogin(loginModel.getLoginTime());
                                prefManager.setLastLogout(loginModel.getLogoutTime());
                                startActivity(new Intent(LoginActivity.this, SplashScreen.class));
                                finish();
                            } else {
                                binding.mainCard.setVisibility(View.VISIBLE);
                                Snackbar snack = Snackbar.make(findViewById(android.R.id.content), getString(R.string.error_msg), Snackbar.LENGTH_SHORT);
                                snack.show();
                            }
                        }
                    } catch (Exception e) {
                        Log.d("Exception", String.valueOf(e.getLocalizedMessage()));
                    }
                } else {
                    binding.mainCard.setVisibility(View.VISIBLE);
                    Snackbar snack = Snackbar.make(findViewById(android.R.id.content), response.message() + " - " + response.code(), Snackbar.LENGTH_LONG);
                    snack.show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<LoginModel> call, @NonNull Throwable t) {
                binding.mainCard.setVisibility(View.VISIBLE);
                Snackbar snack = Snackbar.make(findViewById(android.R.id.content), getString(R.string.error_msg), Snackbar.LENGTH_LONG);
                snack.show();
            }
        });
    }
}
