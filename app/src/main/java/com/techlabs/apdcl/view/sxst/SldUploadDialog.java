package com.techlabs.apdcl.view.sxst;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import com.google.android.material.snackbar.Snackbar;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.databinding.DialogSldUploadBinding;
import com.techlabs.apdcl.databinding.ItemSldDrawnBinding;
// import com.techlabs.apdcl.models.sxst.DmsRequestNumberModel;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;

import java.io.ByteArrayOutputStream;
import java.net.SocketTimeoutException;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.json.JSONObject;

import okhttp3.OkHttpClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class SldUploadDialog {

    public record DrawnItem(Drawable icon, String name, String type) {
    }

    @SuppressLint({"SetTextI18n", "ThreadConstraint"})
    public static void show(Activity activity, Bitmap screenshot, List<DrawnItem> drawnItems) {
        PrefManager prefManager = new PrefManager(activity);
        LayoutInflater inflater = LayoutInflater.from(activity);
        DialogSldUploadBinding binding = DialogSldUploadBinding.inflate(inflater);
        AlertDialog dialog = new AlertDialog.Builder(activity).setView(binding.getRoot()).setCancelable(false).create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        }

        binding.sldFileTv.setText("File: " + prefManager.getFileName() + "  |  App_Id: " + prefManager.getApplicationID());
        binding.sldEditor.setBitmap(screenshot);

        InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
        Runnable writeText = () -> {
            String text = binding.sldTextEdt.getText().toString().trim();
            if (binding.sldTextEdt.getVisibility() == View.VISIBLE && !text.isEmpty()) {
                binding.sldEditor.addText(text, binding.sldTextEdt.getX() + binding.sldTextEdt.getPaddingLeft(),
                        binding.sldTextEdt.getY() + binding.sldTextEdt.getBaseline(), binding.sldTextEdt.getTextSize());
            }
            binding.sldTextEdt.setText("");
            binding.sldTextEdt.setVisibility(View.GONE);
            imm.hideSoftInputFromWindow(binding.sldTextEdt.getWindowToken(), 0);
        };
        binding.sldEditor.setOnTextPointListener((x, y) -> {
            writeText.run();
            binding.sldTextEdt.setX(Math.min(x, binding.sldEditor.getWidth() - binding.sldTextEdt.getMinWidth()));
            binding.sldTextEdt.setY(Math.max(0, y - binding.sldTextEdt.getTextSize()));
            binding.sldTextEdt.setVisibility(View.VISIBLE);
            binding.sldTextEdt.requestFocus();
            binding.sldTextEdt.post(() -> imm.showSoftInput(binding.sldTextEdt, InputMethodManager.SHOW_IMPLICIT));
        });
        binding.sldTextEdt.setOnEditorActionListener((v, actionId, event) -> {
            writeText.run();
            return true;
        });

        TextView[] toolButtons = {binding.cropToolBtn, binding.penToolBtn, binding.arrowToolBtn, binding.textToolBtn};
        int[] tools = {SldEditorView.TOOL_CROP, SldEditorView.TOOL_PEN, SldEditorView.TOOL_ARROW, SldEditorView.TOOL_TEXT};
        for (int i = 0; i < toolButtons.length; i++) {
            int tool = tools[i];
            toolButtons[i].setOnClickListener(v -> {
                writeText.run();
                binding.sldEditor.setTool(binding.sldEditor.getTool() == tool ? SldEditorView.TOOL_NONE : tool);
                for (int j = 0; j < toolButtons.length; j++) {
                    toolButtons[j].setBackgroundColor(binding.sldEditor.getTool() == tools[j] ? activity.getColor(R.color.nav_badge_surface) : Color.TRANSPARENT);
                }
            });
        }
        binding.undoToolBtn.setOnClickListener(v -> {
            writeText.run();
            binding.sldEditor.undo();
        });

        View[] colorButtons = {binding.redColorBtn, binding.greenColorBtn, binding.yellowColorBtn};
        int[] colors = {Color.RED, Color.parseColor("#00A651"), Color.parseColor("#FFD600")};
        float density = activity.getResources().getDisplayMetrics().density;
        for (int i = 0; i < colorButtons.length; i++) {
            int color = colors[i];
            colorButtons[i].setOnClickListener(v -> {
                binding.sldEditor.setColor(color);
                binding.sldTextEdt.setTextColor(color);
                for (int j = 0; j < colorButtons.length; j++) {
                    GradientDrawable swatch = new GradientDrawable();
                    swatch.setShape(GradientDrawable.OVAL);
                    swatch.setColor(colors[j]);
                    swatch.setStroke((int) (density * (colors[j] == color ? 3 : 1)), colors[j] == color ? Color.BLACK : Color.parseColor("#CBD5E1"));
                    colorButtons[j].setBackground(swatch);
                }
            });
        }
        colorButtons[0].performClick();

        binding.drawnCountTv.setText(drawnItems.isEmpty() ? "Nothing drawn yet" : drawnItems.size() + " item(s)");
        for (DrawnItem item : drawnItems) {
            ItemSldDrawnBinding row = ItemSldDrawnBinding.inflate(inflater, binding.drawnContainer, false);
            row.drawnIconIv.setImageDrawable(item.icon());
            row.drawnNameTv.setText(item.name());
            row.drawnTypeTv.setText(item.type());
            binding.drawnContainer.addView(row.getRoot());
        }

        binding.closeSldIcon.setOnClickListener(v -> dialog.dismiss());
        binding.cancelSldBtn.setOnClickListener(v -> dialog.dismiss());
        binding.uploadSldBtn.setOnClickListener(v -> {
            writeText.run();
            Bitmap bitmap = binding.sldEditor.getBitmap();
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream);
            String base64Sld = Base64.encodeToString(byteArrayOutputStream.toByteArray(), Base64.NO_WRAP);

            String fileName = prefManager.getFileName() != null ? prefManager.getFileName() : "";
            String workId = prefManager.getApplicationID();
            String employeeCode = "";
            try {
                employeeCode = new JSONObject(prefManager.getKsebAccessTokenClaims()).optString("preferred_username", "");
            } catch (Exception ignored) {
            }

            String empCode = employeeCode;
            binding.sldUploadingLayout.setVisibility(View.VISIBLE);
            Retrofit retrofit = RetrofitClient.getClient(activity);
            OkHttpClient uploadClient = ((OkHttpClient) retrofit.callFactory()).newBuilder()
                    .readTimeout(2, TimeUnit.MINUTES)
                    .writeTimeout(2, TimeUnit.MINUTES)
                    .build();
            ApiInterface apiInterface = retrofit.newBuilder().client(uploadClient).build().create(ApiInterface.class);

            Runnable uploadSld = () -> {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("workid", workId);
            jsonObject.addProperty("request_number", prefManager.getRequestNumber(workId));
            jsonObject.addProperty("filename", fileName);
            jsonObject.addProperty("sld", base64Sld);
            jsonObject.addProperty("employeecode", empCode);

            apiInterface.uploadSld(jsonObject).enqueue(new Callback<JsonObject>() {
                @Override
                public void onResponse(@NonNull Call<JsonObject> call, @NonNull Response<JsonObject> response) {
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    binding.sldUploadingLayout.setVisibility(View.GONE);
                    // null checks added: "status"/"message": null from the server crashed getAsString()
                    if (response.isSuccessful() && response.body() != null && response.body().has("status") && !response.body().get("status").isJsonNull() && "true".equalsIgnoreCase(response.body().get("status").getAsString())) {
                        try {
                            for (com.google.gson.JsonElement document : response.body().getAsJsonObject("dms_response").getAsJsonObject("recordDetail").getAsJsonArray("documents")) {
                                prefManager.setRequestNumber(workId, document.getAsJsonObject().get("request_number").getAsString());
                                prefManager.setDmsDocumentId(document.getAsJsonObject().get("document_name").getAsString(),
                                        document.getAsJsonObject().get("document_id").getAsString());
                            }
                        } catch (Exception ignored) {
                        }
                        prefManager.setSldDrawnIds(workId + "_" + fileName, "");
                        dialog.dismiss();
                        Snackbar.make(activity.findViewById(android.R.id.content), response.body().has("message") && !response.body().get("message").isJsonNull() ? response.body().get("message").getAsString() : "SLD uploaded successfully", Snackbar.LENGTH_LONG).show();
                    } else if (response.isSuccessful() && response.body() != null && response.body().has("message") && !response.body().get("message").isJsonNull()) {
                        Snackbar.make(binding.getRoot(), response.body().get("message").getAsString(), Snackbar.LENGTH_LONG).show();
                    } else {
                        try {
                            if (response.errorBody().string().contains("Invalid Request number")) {
                                prefManager.setRequestNumber(workId, "");
                                Snackbar.make(binding.getRoot(), "Request number expired, please upload again", Snackbar.LENGTH_LONG).show();
                                return;
                            }
                        } catch (Exception ignored) {
                        }
                        Snackbar.make(binding.getRoot(), response.message() + " - " + response.code(), Snackbar.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    binding.sldUploadingLayout.setVisibility(View.GONE);
                    Snackbar.make(binding.getRoot(), t instanceof SocketTimeoutException ? "Server did not respond in time. Please try again." : activity.getString(R.string.error_msg), Snackbar.LENGTH_LONG).show();
                }
            });
            };

            if (!prefManager.getRequestNumber(workId).isEmpty()) {
                uploadSld.run();
                return;
            }
            JsonObject requestNumberJson = new JsonObject();
            requestNumberJson.addProperty("workId", workId);
            requestNumberJson.addProperty("description", "SLD upload - work " + workId);
            apiInterface.createDmsRequestNumber(requestNumberJson).enqueue(new Callback<JsonObject>() {
                @Override
                public void onResponse(@NonNull Call<JsonObject> call, @NonNull Response<JsonObject> response) {
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    if (response.isSuccessful() && response.body() != null && response.body().has("request_number") && !response.body().get("request_number").isJsonNull()) {
                        prefManager.setRequestNumber(workId, response.body().get("request_number").getAsString());
                    }
                    uploadSld.run();
                }

                @Override
                public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    uploadSld.run();
                }
            });
            /* old: looked up the existing request number (returns the deleted one after a Select all delete)
            JsonObject requestJson = new JsonObject();
            requestJson.addProperty("workid", workId);
            requestJson.addProperty("emp_code", empCode);
            apiInterface.getDmsRequestNumber(requestJson).enqueue(new Callback<JsonObject>() {
                @Override
                public void onResponse(@NonNull Call<JsonObject> call, @NonNull Response<JsonObject> response) {
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    if (response.isSuccessful() && response.body() != null && response.body().has("request_number") && !response.body().get("request_number").isJsonNull()) {
                        prefManager.setRequestNumber(workId, response.body().get("request_number").getAsString());
                    }
                    uploadSld.run();
                }

                @Override
                public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    uploadSld.run();
                }
            }); */
        });

        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
        }
    }
}
