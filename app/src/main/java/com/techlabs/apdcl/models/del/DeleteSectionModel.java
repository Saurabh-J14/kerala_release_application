package com.techlabs.apdcl.models.del;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class DeleteSectionModel {

    @SerializedName("Message")
    @Expose
    private String message;

    @SerializedName("output")
    @Expose
    private Output output;

    public static class Output {
        @SerializedName("msg")
        @Expose
        private String msg;

        public String getMsg() {
            return msg;
        }

        public void setMsg(String msg) {
            this.msg = msg;
        }
    }

    public String getMessage() {
        if (message != null) {
            return message;
        }
        if (output != null) {
            return output.getMsg();
        }
        return null;
    }

    public void setMessage(String message) {
        this.message = message;
    }

}
