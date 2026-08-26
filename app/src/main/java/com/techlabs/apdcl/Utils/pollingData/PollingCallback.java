package com.techlabs.apdcl.Utils.pollingData;


public interface PollingCallback<T> {

    void onDataReceived(T data);

    void onError(String errorMessage);

    void onPollingStopped();

    boolean isPollingFinished(T data);
}
