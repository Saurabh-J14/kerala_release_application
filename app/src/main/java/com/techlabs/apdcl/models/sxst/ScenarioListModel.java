package com.techlabs.apdcl.models.sxst;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ScenarioListModel {

    @SerializedName("output")
    @Expose
    private List<Output> output;

    @SerializedName("TotalRecords")
    @Expose
    private Integer totalRecords;

    @SerializedName("status")
    @Expose
    private Integer status;

    public List<Output> getOutput() {
        return output;
    }

    public void setOutput(List<Output> output) {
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

    public static class Output {

        @SerializedName("id")
        @Expose
        private Integer id;

        @SerializedName("application_id")
        @Expose
        private String applicationId;

        @SerializedName("work_id")
        @Expose
        private String workId;

        @SerializedName("file_name")
        @Expose
        private String fileName;

        @SerializedName("type")
        @Expose
        private String type;

        @SerializedName("task_id")
        @Expose
        private String taskId;

        @SerializedName("task_name")
        @Expose
        private String taskName;

        @SerializedName("task_updated_name")
        @Expose
        private String taskUpdatedName;

        @SerializedName("task_status")
        @Expose
        private String taskStatus;

        @SerializedName("finalize_status")
        @Expose
        private String finalizeStatus;

        @SerializedName("feeder_id")
        @Expose
        private String feederId;

        @SerializedName("dtr_id")
        @Expose
        private String dtrId;

        @SerializedName("pole_no")
        @Expose
        private String poleNo;

        @SerializedName("consumer_demand")
        @Expose
        private String consumerDemand;

        @SerializedName("file_url")
        @Expose
        private String fileUrl;

        @SerializedName("orumanet")
        @Expose
        private Orumanet orumanet;

        @SerializedName("samagra")
        @Expose
        private Samagra samagra;

        public Integer getId() {
            return id;
        }

        public String getApplicationId() {
            return applicationId;
        }

        public String getWorkId() {
            return workId;
        }

        public String getFileName() {
            return fileName;
        }

        public String getType() {
            return type;
        }

        public String getTaskId() {
            return taskId;
        }

        public String getTaskName() {
            return taskName;
        }

        public String getTaskUpdatedName() {
            return taskUpdatedName;
        }

        public String getTaskStatus() {
            return taskStatus;
        }

        public String getFinalizeStatus() {
            return finalizeStatus;
        }

        public String getFeederId() {
            return feederId;
        }

        public String getDtrId() {
            return dtrId;
        }

        public String getPoleNo() {
            return poleNo;
        }

        public String getConsumerDemand() {
            return consumerDemand;
        }

        public String getFileUrl() {
            return fileUrl;
        }

        public Orumanet getOrumanet() {
            return orumanet;
        }

        public Samagra getSamagra() {
            return samagra;
        }
    }

    public static class Orumanet {

        @SerializedName("feeder_id")
        @Expose
        private String feederId;

        @SerializedName("dtr_id")
        @Expose
        private String dtrId;

        @SerializedName("pole_no")
        @Expose
        private String poleNo;

        @SerializedName("location_x")
        @Expose
        private String locationX;

        @SerializedName("location_y")
        @Expose
        private String locationY;

        @SerializedName("consumer_demand")
        @Expose
        private String consumerDemand;

        public String getFeederId() {
            return feederId;
        }

        public String getDtrId() {
            return dtrId;
        }

        public String getPoleNo() {
            return poleNo;
        }

        public String getLocationX() {
            return locationX;
        }

        public String getLocationY() {
            return locationY;
        }

        public String getConsumerDemand() {
            return consumerDemand;
        }
    }

    public static class Samagra {

        @SerializedName("feeder_id")
        @Expose
        private String feederId;

        @SerializedName("dtr_id")
        @Expose
        private String dtrId;

        @SerializedName("emp_code")
        @Expose
        private String empCode;

        public String getFeederId() {
            return feederId;
        }

        public String getDtrId() {
            return dtrId;
        }

        public String getEmpCode() {
            return empCode;
        }
    }
}
