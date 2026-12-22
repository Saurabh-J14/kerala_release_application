package com.techlabs.apdcl.models.sxst;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class SamagraListModel {

    @SerializedName("output")
    @Expose
    private Output output;

    @SerializedName("TotalRecords")
    @Expose
    private Integer totalRecords;

    @SerializedName("TotalScenario")
    @Expose
    private Integer totalScenario;

    @SerializedName("status")
    @Expose
    private Integer status;

    public Output getOutput() {
        return output;
    }

    public void setOutput(Output output) {
        this.output = output;
    }

    public Integer getTotalRecords() {
        return totalRecords;
    }

    public void setTotalRecords(Integer totalRecords) {
        this.totalRecords = totalRecords;
    }

    public Integer getTotalScenario() {
        return totalScenario;
    }

    public void setTotalScenario(Integer totalScenario) {
        this.totalScenario = totalScenario;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public static class Output {

        @SerializedName("type")
        @Expose
        private String type;

        @SerializedName("application_id")
        @Expose
        private String applicationId;

        @SerializedName("filename")
        @Expose
        private String filename;

        @SerializedName("orumanet")
        @Expose
        private List<Orumanet> orumanet;

        @SerializedName("scenario")
        @Expose
        private List<Scenario> scenario;

        public String getType() {
            return type;
        }

        public String getApplicationId() {
            return applicationId;
        }

        public String getFilename() {
            return filename;
        }

        public List<Orumanet> getOrumanet() {
            return orumanet;
        }

        public List<Scenario> getScenario() {
            return scenario;
        }
    }

    public static class Orumanet {

        @SerializedName("id")
        @Expose
        private Integer id;

        @SerializedName("application_id")
        @Expose
        private String applicationId;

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
        private Double locationX;

        @SerializedName("location_y")
        @Expose
        private Double locationY;

        @SerializedName("consumer_demand")
        @Expose
        private Double consumerDemand;

        public Integer getId() {
            return id;
        }

        public String getApplicationId() {
            return applicationId;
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

        public Double getLocationX() {
            return locationX;
        }

        public Double getLocationY() {
            return locationY;
        }

        public Double getConsumerDemand() {
            return consumerDemand;
        }
    }

    public static class Scenario {

        @SerializedName("filename")
        @Expose
        private String filename;

        @SerializedName("task_updated_name")
        @Expose
        private String taskUpdatedName;

        @SerializedName("task_status")
        @Expose
        private String taskStatus;

        @SerializedName("finalize_status")
        @Expose
        private String finalizeStatus;

        @SerializedName("loadflow_before")
        @Expose
        private String loadflowBefore;

        @SerializedName("devicenumber")
        @Expose
        private String deviceNumberDisplay;

        @SerializedName("device_number")
        @Expose
        private String deviceNumber;

        @SerializedName("device_id")
        @Expose
        private String deviceId;

        @SerializedName("device_numbers")
        @Expose
        private List<String> deviceNumbers;

        public String getFilename() {
            return filename;
        }

        public String getTaskUpdatedName() {
            return taskUpdatedName;
        }

        public String getTaskStatus() {
            return taskStatus;
        }

        public String getLoadflowBefore() {
            return loadflowBefore;
        }

        public String getFinalizeStatus() {
            return finalizeStatus;
        }

        public String getDeviceNumberDisplay() {
            return deviceNumberDisplay;
        }

        public String getDeviceNumber() {
            return deviceNumber;
        }

        public String getDeviceId() {
            return deviceId;
        }

        public void setTaskUpdatedName(String taskUpdatedName) {
            this.taskUpdatedName = taskUpdatedName;
        }

        public void setDeviceNumber(String deviceNumber) {
            this.deviceNumber = deviceNumber;
        }

        public void setDeviceNumbers(List<String> deviceNumbers) {
            this.deviceNumbers = deviceNumbers;
        }

        public List<String> getDeviceNumbers() {
            return deviceNumbers;
        }
    }
}
