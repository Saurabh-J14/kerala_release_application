package com.techlabs.apdcl.models.del;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class DeleteModel {

    @SerializedName("Message")
    @Expose
    private String message;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

}