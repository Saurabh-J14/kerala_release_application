package com.techlabs.apdcl.models;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Logout {
    @SerializedName("message")
    @Expose
    private String message;
    @SerializedName("sessions_closed")
    @Expose
    private Integer sessionsClosed;
    @SerializedName("matched_by")
    @Expose
    private String matchedBy;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Integer getSessionsClosed() {
        return sessionsClosed;
    }

    public void setSessionsClosed(Integer sessionsClosed) {
        this.sessionsClosed = sessionsClosed;
    }

    public String getMatchedBy() {
        return matchedBy;
    }

    public void setMatchedBy(String matchedBy) {
        this.matchedBy = matchedBy;
    }
}
