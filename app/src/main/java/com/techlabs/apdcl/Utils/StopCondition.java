package com.techlabs.apdcl.Utils;

public interface StopCondition<T> {
    boolean shouldStop(T response);
}