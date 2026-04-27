package com.techlabs.apdcl.Utils;

public interface ApiListener<T> {

    void onSuccess(T data);

    void onError(Throwable t);

    default void onComplete() {
        // polling complete
    }
}