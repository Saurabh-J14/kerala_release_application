package com.techlabs.apdcl.view.sxst;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.pdf.PdfDocument;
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
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;

import java.io.File;
import java.io.FileOutputStream;
import java.net.SocketTimeoutException;
import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

/**
 * Screenshot of the drawn network: edit it (crop / draw / arrow / text), see the lines and devices drawn
 * in this session, and upload it as a one page PDF to SXST/upload_sld/.
 */
public class SldUploadDialog {

    public record DrawnItem(Drawable icon, String name, String type) {
    }

    private SldUploadDialog() {
    }

    @SuppressLint("SetTextI18n")
    public static void show(Activity activity, Bitmap screenshot, List<DrawnItem> drawnItems) {
        PrefManager prefManager = new PrefManager(activity);
        LayoutInflater inflater = LayoutInflater.from(activity);
        DialogSldUploadBinding binding = DialogSldUploadBinding.inflate(inflater);
        AlertDialog dialog = new AlertDialog.Builder(activity).setView(binding.getRoot()).setCancelable(false).create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            // Pan instead of resize, so the image does not move under the text box when the keyboard opens
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        }

        binding.sldFileTv.setText("File: " + prefManager.getFileName() + "  |  App_Id: " + prefManager.getApplicationID());
        binding.sldEditor.setBitmap(screenshot);

        // Text typed in the box is written into the image when the user taps elsewhere, presses done or picks another tool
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

        // Tools: tapping the selected tool again turns it off so the image can be viewed without editing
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

        // Colour for draw, arrow and text, the selected one gets a black ring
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
            String fileName = prefManager.getFileName() != null ? prefManager.getFileName() : "";
            File pdfFile = new File(activity.getCacheDir(), fileName.replace(".sxst", "") + "_sld.pdf");
            Bitmap bitmap = binding.sldEditor.getBitmap();
            PdfDocument pdf = new PdfDocument();
            PdfDocument.Page page = pdf.startPage(new PdfDocument.PageInfo.Builder(bitmap.getWidth(), bitmap.getHeight(), 1).create());
            page.getCanvas().drawBitmap(bitmap, 0, 0, null);
            pdf.finishPage(page);
            try (FileOutputStream out = new FileOutputStream(pdfFile)) {
                pdf.writeTo(out);
            } catch (Exception e) {
                Snackbar.make(binding.getRoot(), activity.getString(R.string.error_msg), Snackbar.LENGTH_SHORT).show();
                return;
            } finally {
                pdf.close();
            }

            binding.sldUploadingLayout.setVisibility(View.VISIBLE);
            MultipartBody.Part sldPart = MultipartBody.Part.createFormData("sld", pdfFile.getName(), RequestBody.create(MediaType.parse("application/pdf"), pdfFile));
            MultipartBody.Part fileNamePart = MultipartBody.Part.createFormData("filename", fileName);
            // workid takes the application id
            MultipartBody.Part workIdPart = MultipartBody.Part.createFormData("workid", prefManager.getApplicationID());
            // The server takes more than the default 30s to store the SLD, so only this upload waits up to 2 minutes
            Retrofit retrofit = RetrofitClient.getClient(activity);
            OkHttpClient uploadClient = ((OkHttpClient) retrofit.callFactory()).newBuilder()
                    .readTimeout(2, TimeUnit.MINUTES)
                    .writeTimeout(2, TimeUnit.MINUTES)
                    .build();
            ApiInterface apiInterface = retrofit.newBuilder().client(uploadClient).build().create(ApiInterface.class);
            apiInterface.uploadSld(sldPart, fileNamePart, workIdPart).enqueue(new Callback<JsonObject>() {
                @Override
                public void onResponse(@NonNull Call<JsonObject> call, @NonNull Response<JsonObject> response) {
                    binding.sldUploadingLayout.setVisibility(View.GONE);
                    if (response.isSuccessful()) {
                        dialog.dismiss();
                        String message = response.body() != null && response.body().has("message") ? response.body().get("message").getAsString() : "SLD uploaded successfully";
                        Snackbar.make(activity.findViewById(android.R.id.content), message, Snackbar.LENGTH_LONG).show();
                    } else {
                        Snackbar.make(binding.getRoot(), response.message() + " - " + response.code(), Snackbar.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
                    binding.sldUploadingLayout.setVisibility(View.GONE);
                    String message = t instanceof SocketTimeoutException ? "Server did not respond in time. Please try again." : activity.getString(R.string.error_msg);
                    Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_LONG).show();
                }
            });
        });

        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
        }
    }
}
