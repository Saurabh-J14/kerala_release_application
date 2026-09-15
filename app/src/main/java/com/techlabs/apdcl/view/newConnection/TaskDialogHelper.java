package com.techlabs.apdcl.view.newConnection;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import com.google.android.material.snackbar.Snackbar;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.Args;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.databinding.DialogSelectTaskBinding;
import com.techlabs.apdcl.models.sxst.TaskListModel;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TaskDialogHelper {

    private TaskDialogHelper() {
    }

    public static void showTaskDialog(Context context, PrefManager prefManager, String deviceTypeLabel) {
        DialogSelectTaskBinding taskBinding = DialogSelectTaskBinding.inflate(LayoutInflater.from(context));

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setView(taskBinding.getRoot())
                .setCancelable(true)
                .create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setElevation(0f);
        }

        taskBinding.taskDialogTitleTv.setText(context.getString(R.string.select_task) + "-" + deviceTypeLabel);
        taskBinding.appIdTv.setText(prefManager.getApplicationID());

        taskBinding.closeTaskDialogIcon.setOnClickListener(v -> dialog.dismiss());
        taskBinding.closeTaskDialogBtn.setOnClickListener(v -> dialog.dismiss());

        List<TaskListModel.Task> fetchedTasks = new ArrayList<>();

        taskBinding.okTaskBtn.setOnClickListener(v -> {
            String selectedTask = taskBinding.newTaskNameEdt.getText() != null
                    ? taskBinding.newTaskNameEdt.getText().toString().trim() : "";
            if (selectedTask.isEmpty()) {
                taskBinding.newTaskNameEdt.setError(Html.fromHtml("<font color='red'>Please Select Task</font>"));
                return;
            }
            Args.setNSCSelectedTaskName(selectedTask);
            for (TaskListModel.Task task : fetchedTasks) {
                if (task.getTaskName() != null && task.getTaskName().equalsIgnoreCase(selectedTask)) {
                    prefManager.setStructureTaskId(task.getTaskId());
                    break;
                }
            }
            dialog.dismiss();
        });

        taskBinding.taskShimmerLayout.startShimmer();

        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("type", "task");
        ApiInterface apiInterface = RetrofitClient.getClient(context).create(ApiInterface.class);
        apiInterface.getTaskList(jsonObject).enqueue(new Callback<TaskListModel>() {
            @Override
            public void onResponse(@NonNull Call<TaskListModel> call, @NonNull Response<TaskListModel> response) {
                if (!dialog.isShowing()) return;
                taskBinding.taskShimmerLayout.stopShimmer();
                taskBinding.taskShimmerLayout.setVisibility(View.GONE);
                taskBinding.taskContentLayout.setVisibility(View.VISIBLE);

                List<String> taskNames = new ArrayList<>();
                if (response.code() == 200 && response.body() != null && response.body().getOutput() != null) {
                    fetchedTasks.addAll(response.body().getOutput());
                    for (TaskListModel.Task task : fetchedTasks) {
                        if (task.getTaskName() != null) {
                            taskNames.add(task.getTaskName());
                        }
                    }
                }

                ArrayAdapter<String> taskAdapter = new ArrayAdapter<>(context, R.layout.custom_spinner, taskNames);
                taskBinding.newTaskNameEdt.setAdapter(taskAdapter);
                taskBinding.newTaskNameEdt.setThreshold(0);
                int maxDropDownHeightPx = (int) (280 * context.getResources().getDisplayMetrics().density);
                taskBinding.newTaskNameEdt.setDropDownHeight(maxDropDownHeightPx);
                taskBinding.newTaskNameEdt.setOnClickListener(v -> taskBinding.newTaskNameEdt.showDropDown());

                if (!taskNames.isEmpty()) {
                    taskBinding.newTaskNameEdt.setText(taskNames.get(0), false);
                }
            }

            @Override
            public void onFailure(@NonNull Call<TaskListModel> call, @NonNull Throwable t) {
                if (!dialog.isShowing()) return;
                taskBinding.taskShimmerLayout.stopShimmer();
                taskBinding.taskShimmerLayout.setVisibility(View.GONE);
                taskBinding.taskContentLayout.setVisibility(View.VISIBLE);
                Snackbar.make(taskBinding.getRoot(), context.getString(R.string.error_msg), Snackbar.LENGTH_LONG).show();
            }
        });

        dialog.show();
    }
}
