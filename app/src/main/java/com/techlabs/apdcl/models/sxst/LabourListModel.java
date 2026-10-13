package com.techlabs.apdcl.models.sxst;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class LabourListModel {

    @SerializedName("success")
    @Expose
    private Boolean success;
    @SerializedName("Output")
    @Expose
    private List<LabourMasterModel.Labour> output;
    @SerializedName("TotalRecords")
    @Expose
    private Integer totalRecords;
    @SerializedName("status")
    @Expose
    private Integer status;

    public Boolean getSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }

    public List<LabourMasterModel.Labour> getOutput() {
        return output;
    }

    public void setOutput(List<LabourMasterModel.Labour> output) {
        this.output = output;
    }

    public Integer getTotalRecords() {
        return totalRecords;
    }

    public void setTotalRecords(Integer totalRecords) {
        this.totalRecords = totalRecords;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
