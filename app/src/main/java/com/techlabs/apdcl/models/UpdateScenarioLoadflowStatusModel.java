package com.techlabs.apdcl.models;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class UpdateScenarioLoadflowStatusModel {

    @SerializedName("success")
    @Expose
    private Boolean success;
    @SerializedName("message")
    @Expose
    private String message;
    @SerializedName("updated_count")
    @Expose
    private Integer updatedCount;
    @SerializedName("updated_ids")
    @Expose
    private List<Integer> updatedIds;
    @SerializedName("work_id")
    @Expose
    private String workId;
    @SerializedName("application_id")
    @Expose
    private String applicationId;
    @SerializedName("filename")
    @Expose
    private String filename;
    @SerializedName("loadflow_before")
    @Expose
    private String loadflowBefore;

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

    public Integer getUpdatedCount() {
        return updatedCount;
    }

    public void setUpdatedCount(Integer updatedCount) {
        this.updatedCount = updatedCount;
    }

    public List<Integer> getUpdatedIds() {
        return updatedIds;
    }

    public void setUpdatedIds(List<Integer> updatedIds) {
        this.updatedIds = updatedIds;
    }

    public String getWorkId() {
        return workId;
    }

    public void setWorkId(String workId) {
        this.workId = workId;
    }

    public String getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(String applicationId) {
        this.applicationId = applicationId;
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public String getLoadflowBefore() {
        return loadflowBefore;
    }

    public void setLoadflowBefore(String loadflowBefore) {
        this.loadflowBefore = loadflowBefore;
    }
}
