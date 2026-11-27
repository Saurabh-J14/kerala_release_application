package com.techlabs.apdcl.Utils;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.os.Bundle;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.firebase.crashlytics.FirebaseCrashlytics;
import com.techlabs.apdcl.Utils.sso.KSEBSsoManager;
import com.techlabs.apdcl.view.activity.KSEBSsoWebViewActivity;
import com.techlabs.apdcl.view.activity.LoginActivity;
import com.techlabs.apdcl.view.activity.SplashScreen;

public class DayNightTheme extends Application implements Application.ActivityLifecycleCallbacks {

    private static final long INACTIVITY_LOGOUT_MS = 2 * 60 * 60 * 1000L;

    @Override
    public void onCreate() {
        super.onCreate();
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        boolean isDebuggable = (getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0;
        FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(!isDebuggable);
        registerActivityLifecycleCallbacks(this);
    }

    private boolean isLoginScreen(Activity activity) {
        return activity instanceof SplashScreen || activity instanceof LoginActivity || activity instanceof KSEBSsoWebViewActivity;
    }

    @Override
    public void onActivityResumed(@NonNull Activity activity) {
        if (!(activity instanceof SplashScreen)) AppUpdateChecker.check(activity);
        if (isLoginScreen(activity)) return;
        PrefManager prefManager = new PrefManager(activity);
        long lastActive = prefManager.getLastActiveTime();
        if (prefManager.getIsUserLogin() && lastActive > 0 && System.currentTimeMillis() - lastActive > INACTIVITY_LOGOUT_MS) {
            prefManager.setLastActiveTime(0);
            prefManager.clearLoginSession();
            new KSEBSsoManager(activity).logout(new KSEBSsoManager.LogoutCallback() {
                @Override
                public void onSuccess() {
                    openLogin(activity);
                }

                @Override
                public void onFailure(@NonNull String message) {
                    Log.e("InactivityLogout", "Failed to end KSEB SSO session: " + message);
                    openLogin(activity);
                }
            });
            return;
        }
        prefManager.setLastActiveTime(System.currentTimeMillis());
    }

    @Override
    public void onActivityPaused(@NonNull Activity activity) {
        if (!isLoginScreen(activity)) {
            new PrefManager(activity).setLastActiveTime(System.currentTimeMillis());
        }
    }

    private void openLogin(Activity activity) {
        Intent intent = new Intent(activity, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
    }

    @Override
    public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {
    }

    @Override
    public void onActivityStarted(@NonNull Activity activity) {
    }

    @Override
    public void onActivityStopped(@NonNull Activity activity) {
    }

    @Override
    public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {
    }

    @Override
    public void onActivityDestroyed(@NonNull Activity activity) {
    }
}
