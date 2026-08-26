package com.techlabs.apdcl.models;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import javax.annotation.processing.Generated;

@Generated("jsonschema2pojo")
public class CreateSXSTModel {

    @SerializedName("success")
    @Expose
    private Boolean success;

    @SerializedName("message")
    @Expose
    private String message;

    // 1. Change type from Data to JsonElement
    @SerializedName("data")
    @Expose
    private JsonElement dataElement;

    public Boolean getSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    // 2. Safely parse the JsonElement into your Data class ONLY if it is an object
    public Data getData() {
        if (dataElement != null && dataElement.isJsonObject()) {
            return new Gson().fromJson(dataElement, Data.class);
        }
        // Returns null if the API returns an empty array [] on failure
        return null;
    }

    public void setDataElement(JsonElement dataElement) {
        this.dataElement = dataElement;
    }

    public class Data {

        @SerializedName("task_id")
        @Expose
        private String taskId;

        @SerializedName("propose_db")
        @Expose
        private String proposeDb;

        @SerializedName("production_db")
        @Expose
        private String productionDb;

        public String getTaskId() {
            return taskId;
        }

        public void setTaskId(String taskId) {
            this.taskId = taskId;
        }

        public String getProposeDb() {
            return proposeDb;
        }

        public void setProposeDb(String proposeDb) {
            this.proposeDb = proposeDb;
        }

        public String getProductionDb() {
            return productionDb;
        }

        public void setProductionDb(String productionDb) {
            this.productionDb = productionDb;
        }
    }
}