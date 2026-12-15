package com.techlabs.apdcl.Utils;

import android.app.Activity;
import android.app.Dialog;
import android.app.DownloadManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Environment;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.google.firebase.remoteconfig.FirebaseRemoteConfig;
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings;
import com.techlabs.apdcl.BuildConfig;
import com.techlabs.apdcl.databinding.DialogAppUpdateBinding;

import java.io.File;


public class AppUpdateChecker {

    private static final String TAG = "AppUpdateChecker";
    private static final String APK_NAME = "NA_App_update.apk";
    private static Dialog updateDialog;
    private static long skippedVersion = 0;
    private static long downloadId = -1;

    public static void check(Activity activity) {
        // the dialog belongs to the screen it was shown on; if that screen closed (e.g. Login after auto-login), forget it
        if (updateDialog != null && updateDialog.getOwnerActivity() != null && updateDialog.getOwnerActivity().isDestroyed()) updateDialog = null;
        if (updateDialog != null && updateDialog.isShowing()) return;
        FirebaseRemoteConfig remoteConfig = FirebaseRemoteConfig.getInstance();
        remoteConfig.setConfigSettingsAsync(new FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(BuildConfig.DEBUG ? 0 : 900)
                .build());
        remoteConfig.fetchAndActivate().addOnCompleteListener(task -> {
            long latestCode = remoteConfig.getLong("latest_version_code");
            String apkUrl = remoteConfig.getString("apk_url");
            boolean forceUpdate = remoteConfig.getBoolean("force_update");
            Log.d(TAG, "installed " + BuildConfig.VERSION_CODE + ", latest " + latestCode);
            if (latestCode <= BuildConfig.VERSION_CODE || apkUrl.isEmpty()) return;
            if (!forceUpdate && skippedVersion == latestCode) return;
            if (activity.isFinishing() || activity.isDestroyed()) return;
            if (updateDialog != null && updateDialog.isShowing()) return;
            showUpdateDialog(activity, latestCode, remoteConfig.getString("latest_version_name"),
                    remoteConfig.getString("release_notes"), apkUrl, forceUpdate);
        });
    }

    private static void showUpdateDialog(Activity activity, long latestCode, String versionName, String notes, String apkUrl, boolean forceUpdate) {
        DialogAppUpdateBinding binding = DialogAppUpdateBinding.inflate(activity.getLayoutInflater());
        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(binding.getRoot());
        dialog.setCancelable(!forceUpdate);
        binding.updateVersionTv.setText("Version " + versionName + "  (installed " + BuildConfig.VERSION_NAME + ")");
        if (notes.isEmpty()) {
            binding.updateNotesTv.setVisibility(View.GONE);
        } else {
            binding.updateNotesTv.setText(notes.replace("\\n", "\n"));
        }
        binding.updateLaterBtn.setVisibility(forceUpdate ? View.GONE : View.VISIBLE);
        binding.updateLaterBtn.setOnClickListener(v -> {
            skippedVersion = latestCode;
            dialog.dismiss();
        });
        binding.updateNowBtn.setOnClickListener(v -> {
            binding.updateNowBtn.setEnabled(false);
            binding.updateNowBtn.setText("Downloading...");
            binding.updateLaterBtn.setEnabled(false);
            downloadApk(activity, apkUrl, versionName);
        });
        updateDialog = dialog;
        dialog.setOnDismissListener(d -> updateDialog = null);
        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int maxWidth = (int) (340 * activity.getResources().getDisplayMetrics().density);
            int screenWidth = (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.90f);
            dialog.getWindow().setLayout(Math.min(maxWidth, screenWidth), ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    private static void downloadApk(Activity activity, String apkUrl, String versionName) {
        Context appContext = activity.getApplicationContext();
        File apkFile = new File(appContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), APK_NAME);
        if (apkFile.exists()) apkFile.delete();

        DownloadManager.Request request = new DownloadManager.Request(Uri.parse(apkUrl));
        request.setTitle("NetAnalysis update " + versionName);
        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE);
        request.setMimeType("application/vnd.android.package-archive");
        request.setDestinationInExternalFilesDir(appContext, Environment.DIRECTORY_DOWNLOADS, APK_NAME);
        DownloadManager downloadManager = (DownloadManager) appContext.getSystemService(Context.DOWNLOAD_SERVICE);
        downloadId = downloadManager.enqueue(request);

        BroadcastReceiver receiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1) != downloadId) return;
                appContext.unregisterReceiver(this);
                // if (updateDialog != null && updateDialog.isShowing()) updateDialog.dismiss();
                // dismissing a dialog whose screen is already closed crashes ("View not attached to window manager")
                if (updateDialog != null && updateDialog.isShowing() && updateDialog.getOwnerActivity() != null && !updateDialog.getOwnerActivity().isDestroyed()) updateDialog.dismiss();
                updateDialog = null;
                if (apkFile.exists() && apkFile.length() > 0) {
                    installApk(appContext, apkFile);
                } else {
                    Toast.makeText(appContext, "Update download failed, please try again", Toast.LENGTH_LONG).show();
                }
            }
        };
        ContextCompat.registerReceiver(appContext, receiver,
                new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE), ContextCompat.RECEIVER_EXPORTED);
    }

    private static void installApk(Context context, File apkFile) {
        if (!context.getPackageManager().canRequestPackageInstalls()) {
            Toast.makeText(context, "Allow install from this app, then open the app again to update", Toast.LENGTH_LONG).show();
            Intent settings = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + context.getPackageName()));
            settings.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(settings);
            return;
        }
        Uri apkUri = FileProvider.getUriForFile(context, context.getPackageName() + ".fileprovider", apkFile);
        Intent install = new Intent(Intent.ACTION_VIEW);
        install.setDataAndType(apkUri, "application/vnd.android.package-archive");
        install.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(install);
    }
}
