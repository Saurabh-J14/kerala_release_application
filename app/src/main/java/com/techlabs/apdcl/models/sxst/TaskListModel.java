package com.techlabs.apdcl.models.sxst;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class TaskListModel {

    @SerializedName("success")
    @Expose
    private Boolean success;
    @SerializedName("Output")
    @Expose
    private List<Task> output;
    @SerializedName("structures")
    @Expose
    private List<Task> structures;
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

    public List<Task> getOutput() {
        return output;
    }

    public void setOutput(List<Task> output) {
        this.output = output;
    }

    public List<Task> getStructures() {
        return structures;
    }

    public void setStructures(List<Task> structures) {
        this.structures = structures;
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

    public static class Task {

        @SerializedName("id")
        @Expose
        private Integer id;
        @SerializedName("task_id")
        @Expose
        private String taskId;
        @SerializedName("task_code")
        @Expose
        private String taskCode;
        @SerializedName("task_name")
        @Expose
        private String taskName;
        @SerializedName("task_uom")
        @Expose
        private String taskUom;

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }

        public String getTaskId() {
            return taskId;
        }

        public void setTaskId(String taskId) {
            this.taskId = taskId;
        }

        public String getTaskCode() {
            return taskCode;
        }

        public void setTaskCode(String taskCode) {
            this.taskCode = taskCode;
        }

        public String getTaskName() {
            return taskName;
        }

        public void setTaskName(String taskName) {
            this.taskName = taskName;
        }

        public String getTaskUom() {
            return taskUom;
        }

        public void setTaskUom(String taskUom) {
            this.taskUom = taskUom;
        }
    }
}
