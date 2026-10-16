package com.techlabs.apdcl.models.sxst;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class SaveLabourModel {

    @SerializedName("success")
    @Expose
    private Boolean success;
    @SerializedName("message")
    @Expose
    private String message;
    @SerializedName("status")
    @Expose
    private Integer status;
    @SerializedName("taskid")
    @Expose
    private String taskid;
    @SerializedName("devicenumber")
    @Expose
    private String deviceNumber;
    @SerializedName("filename")
    @Expose
    private String filename;
    @SerializedName("total_records")
    @Expose
    private Integer totalRecords;
    @SerializedName("output")
    @Expose
    private List<SavedLabour> output;

    public Boolean getSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public Integer getStatus() {
        return status;
    }

    public String getTaskid() {
        return taskid;
    }

    public String getDeviceNumber() {
        return deviceNumber;
    }

    public String getFilename() {
        return filename;
    }

    public Integer getTotalRecords() {
        return totalRecords;
    }

    public List<SavedLabour> getOutput() {
        return output;
    }

    public static class SavedLabour {

        @SerializedName("id")
        @Expose
        private Integer id;
        @SerializedName("taskid")
        @Expose
        private String taskid;
        @SerializedName("task_id")
        @Expose
        private Integer taskId;
        @SerializedName("task_name")
        @Expose
        private String taskName;
        @SerializedName("devicenumber")
        @Expose
        private String deviceNumber;
        @SerializedName("filename")
        @Expose
        private String filename;
        @SerializedName("labour_code")
        @Expose
        private String labourCode;
        @SerializedName("labour_name")
        @Expose
        private String labourName;
        @SerializedName("description")
        @Expose
        private String description;
        @SerializedName("labour_rate")
        @Expose
        private String labourRate;
        @SerializedName("labour_quantity")
        @Expose
        private Double labourQuantity;
        @SerializedName("labour_unit")
        @Expose
        private String labourUnit;

        public Integer getId() {
            return id;
        }

        public String getTaskid() {
            return taskid;
        }

        public Integer getTaskId() {
            return taskId;
        }

        public String getTaskName() {
            return taskName;
        }

        public String getDeviceNumber() {
            return deviceNumber;
        }

        public String getFilename() {
            return filename;
        }

        public String getLabourCode() {
            return labourCode;
        }

        public String getLabourName() {
            return labourName;
        }

        public String getDescription() {
            return description;
        }

        public String getLabourRate() {
            return labourRate;
        }

        public Double getLabourQuantity() {
            return labourQuantity;
        }

        public String getLabourUnit() {
            return labourUnit;
        }
    }
}
