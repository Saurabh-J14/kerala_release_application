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

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.snackbar.Snackbar;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.Utils.ResponseDataUtils;
import com.techlabs.apdcl.databinding.ActivityLoginBinding;
import com.techlabs.apdcl.models.LoginModel;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;

import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {
    private PrefManager prefManager;
    private ActivityLoginBinding binding;
    private boolean isPasswordVisible = false;

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        prefManager = new PrefManager(LoginActivity.this);

        Glide.with(LoginActivity.this).load(R.raw.electric_tower).into(binding.imageView);

        binding.loginBtn.setOnClickListener(view -> {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            view = getCurrentFocus();
            if (view != null) {
                imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
            CheckDetails();
        });

        binding.imgVisible.setOnClickListener(v -> togglePasswordVisibility());

    }

    private void togglePasswordVisibility() {
        if (isPasswordVisible) {
            binding.passwordEdtTxt.setTransformationMethod(PasswordTransformationMethod.getInstance());
            binding.imgVisible.setImageResource(R.drawable.ic_visibility_off);
        } else {
            binding.passwordEdtTxt.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
            binding.imgVisible.setImageResource(R.drawable.ic_visibility);
        }
        isPasswordVisible = !isPasswordVisible;
        binding.passwordEdtTxt.setSelection(binding.passwordEdtTxt.getText().length());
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
                        Log.d("Exception", Objects.requireNonNull(e.getLocalizedMessage()));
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
