package com.techlabs.apdcl.models.sxst;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class GetTaskStructureModel {

    @SerializedName("status")
    @Expose
    private Integer status;
    @SerializedName("success")
    @Expose
    private Boolean success;
    @SerializedName("task_id")
    @Expose
    private String taskId;
    @SerializedName("taskid")
    @Expose
    private String taskid;
    @SerializedName("task_name")
    @Expose
    private String taskName;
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
    private List<Structure> data;
    @SerializedName("structures")
    @Expose
    private List<Structure> structures;
    @SerializedName("message")
    @Expose
    private String message;

    public Integer getStatus() {
        return status;
    }

    public Boolean getSuccess() {
        return success;
    }

    public String getTaskId() {
        return taskId;
    }

    public String getTaskid() {
        return taskid;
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

    public Integer getTotalRecords() {
        return totalRecords;
    }

    public List<Structure> getData() {
        return data;
    }

    public List<Structure> getStructures() {
        return structures;
    }

    public String getMessage() {
        return message;
    }

    public static class Structure {

        @SerializedName("id")
        @Expose
        private Integer id;
        @SerializedName("task_id")
        @Expose
        private Integer taskId;
        @SerializedName("taskid")
        @Expose
        private String taskid;
        @SerializedName("task_name")
        @Expose
        private String taskName;
        @SerializedName("scenario_id")
        @Expose
        private Integer scenarioId;
        @SerializedName("scenario_name")
        @Expose
        private String scenarioName;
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

        public Integer getTaskId() {
            return taskId;
        }

        public String getTaskid() {
            return taskid;
        }

        public String getTaskName() {
            return taskName;
        }

        public Integer getScenarioId() {
            return scenarioId;
        }

        public String getScenarioName() {
            return scenarioName;
        }

        public String getDeviceNumber() {
            return deviceNumber;
        }

        public String getFilename() {
            return filename;
        }

        public Integer getStructureCode() {
            return structureCode;
        }

        public String getStructureName() {
            return structureName;
        }

        public Double getStructureQuantity() {
            return structureQuantity;
        }

        public String getStructureUnit() {
            return structureUnit;
        }
    }
}
