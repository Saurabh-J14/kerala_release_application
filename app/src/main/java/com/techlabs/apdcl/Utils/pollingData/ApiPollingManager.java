package com.techlabs.apdcl.Utils.pollingData;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import retrofit2.Call;
import retrofit2.Response;

public class ApiPollingManager {
    private final Handler mainThreadHandler = new Handler(Looper.getMainLooper());
    private ScheduledExecutorService scheduler;
    private ScheduledFuture<?> scheduledTask;
    private boolean isPolling = false;
    private int errorCount = 0;
    private static final int MAX_ERRORS = 10;
    private static final long MAX_POLL_MILLIS = 10 * 60 * 1000; // give up after 10 min (a task stuck in PENDING kept the overlay forever)
    private long pollStartTime = 0;

    public ApiPollingManager() {
    }

    public <T> void startPolling(final Call<T> apiCall, final PollingCallback<T> callback) {
        if (isPolling) return;

        scheduler = Executors.newSingleThreadScheduledExecutor();
        isPolling = true;
        errorCount = 0;
        pollStartTime = System.currentTimeMillis();

        scheduledTask = scheduler.scheduleWithFixedDelay(new Runnable() {
            @Override
            public void run() {
                if (System.currentTimeMillis() - pollStartTime > MAX_POLL_MILLIS) {
                    stopPolling();
                    mainThreadHandler.post(() -> callback.onError("Server is taking too long, please try again"));
                    return;
                }
                try {
                    Response<T> response = apiCall.clone().execute();

                    if (response.isSuccessful() && response.body() != null) {

                        errorCount = 0;
                        final T data = response.body();

                        mainThreadHandler.post(new Runnable() {
                            @Override
                            public void run() {
                                callback.onDataReceived(data);
                            }
                        });

                        if (callback.isPollingFinished(data)) {
                            stopPolling();
                            mainThreadHandler.post(new Runnable() {
                                @Override
                                public void run() {
                                    callback.onPollingStopped();
                                }
                            });
                        }

                    } else {
                        sendErrorToUI("API Error Code: " + response.code(), callback);
                    }

                } catch (Exception e) {
                    sendErrorToUI("Network Error: " + e.getMessage(), callback);
                }
            }
        }, 0, 200, TimeUnit.MILLISECONDS);
    }

    private <T> void sendErrorToUI(final String errorMsg, final PollingCallback<T> callback) {
        Log.e("ApiPolling", errorMsg);
        if (++errorCount < MAX_ERRORS) return;
        stopPolling();
        mainThreadHandler.post(new Runnable() {
            @Override
            public void run() {
                callback.onError(errorMsg);
            }
        });
    }

    public void stopPolling() {
        isPolling = false;
        if (scheduledTask != null && !scheduledTask.isCancelled()) {
            scheduledTask.cancel(true);
        }
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdown();
        }
    }
}