package com.techlabs.apdcl.models.sxst;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class SaveStructureModel {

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
    @SerializedName("data")
    @Expose
    private List<SavedStructure> data;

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

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getTaskid() {
        return taskid;
    }

    public void setTaskid(String taskid) {
        this.taskid = taskid;
    }

    public String getDeviceNumber() {
        return deviceNumber;
    }

    public void setDeviceNumber(String deviceNumber) {
        this.deviceNumber = deviceNumber;
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public Integer getTotalRecords() {
        return totalRecords;
    }

    public void setTotalRecords(Integer totalRecords) {
        this.totalRecords = totalRecords;
    }

    public List<SavedStructure> getData() {
        return data;
    }

    public void setData(List<SavedStructure> data) {
        this.data = data;
    }

    public static class SavedStructure {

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
        @SerializedName("structure_code")
        @Expose
        private Integer structureCode;
        @SerializedName("structure_name")
        @Expose
        private String structureName;
        @SerializedName("structure_quantity")
        @Expose
        private Double structureQuantity;
        @SerializedName("structure_unit")
        @Expose
        private String structureUnit;

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }

        public String getTaskid() {
            return taskid;
        }

        public void setTaskid(String taskid) {
            this.taskid = taskid;
        }

        public Integer getTaskId() {
            return taskId;
        }

        public void setTaskId(Integer taskId) {
            this.taskId = taskId;
        }

        public String getTaskName() {
            return taskName;
        }

        public void setTaskName(String taskName) {
            this.taskName = taskName;
        }

        public String getDeviceNumber() {
            return deviceNumber;
        }

        public void setDeviceNumber(String deviceNumber) {
            this.deviceNumber = deviceNumber;
        }

        public String getFilename() {
            return filename;
        }

        public void setFilename(String filename) {
            this.filename = filename;
        }

        public Integer getStructureCode() {
            return structureCode;
        }

        public void setStructureCode(Integer structureCode) {
            this.structureCode = structureCode;
        }

        public String getStructureName() {
            return structureName;
        }

        public void setStructureName(String structureName) {
            this.structureName = structureName;
        }

        public Double getStructureQuantity() {
            return structureQuantity;
        }

        public void setStructureQuantity(Double structureQuantity) {
            this.structureQuantity = structureQuantity;
        }

        public String getStructureUnit() {
            return structureUnit;
        }

        public void setStructureUnit(String structureUnit) {
            this.structureUnit = structureUnit;
        }
    }
}
