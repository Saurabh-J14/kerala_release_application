package com.techlabs.apdcl.models.measurement;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.techlabs.apdcl.models.sxst.SamagraListModel;

import java.util.List;

public class WorkMeasurementListModel {

    @SerializedName("output")
    @Expose
    private Output output;

    @SerializedName("TotalRecords")
    @Expose
    private Integer totalRecords;

    @SerializedName("TotalTasks")
    @Expose
    private Integer totalTasks;

    @SerializedName("TotalScenario")
    @Expose
    private Integer totalScenario;

    @SerializedName("status")
    @Expose
    private Integer status;

    public Output getOutput() {
        return output;
    }

    public Integer getTotalRecords() {
        return totalRecords;
    }

    public Integer getTotalTasks() {
        return totalTasks;
    }

    public Integer getTotalScenario() {
        return totalScenario;
    }

    public Integer getStatus() {
        return status;
    }

    public static class Output {

        @SerializedName("type")
        @Expose
        private String type;

        @SerializedName("workid")
        @Expose
        private String workId;

        @SerializedName("samagra")
        @Expose
        private List<Samagra> samagra;

        @SerializedName("tasks")
        @Expose
        private List<Task> tasks;

        @SerializedName("scenario")
        @Expose
        private List<SamagraListModel.Scenario> scenario;

        @SerializedName("default_task")
        @Expose
        private List<DefaultTask> defaultTask;

        public String getType() {
            return type;
        }

        public String getWorkId() {
            return workId;
        }

        public List<Samagra> getSamagra() {
            return samagra;
        }

        public List<Task> getTasks() {
            return tasks;
        }

        public List<SamagraListModel.Scenario> getScenario() {
            return scenario;
        }

        public List<DefaultTask> getDefaultTask() {
            return defaultTask;
        }
    }

    public static class Samagra {

        @SerializedName("id")
        @Expose
        private Integer id;

        @SerializedName("work_id")
        @Expose
        private String workId;

        @SerializedName("feeder_id")
        @Expose
        private String feederId;

        @SerializedName("dtr_id")
        @Expose
        private String dtrId;

        @SerializedName("emp_code")
        @Expose
        private String empCode;

        @SerializedName("dms_request_number")
        @Expose
        private String dmsRequestNumber;

        public String getDmsRequestNumber() {
            return dmsRequestNumber;
        }

        public Integer getId() {
            return id;
        }

        public String getWorkId() {
            return workId;
        }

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

    public static class Task {

        @SerializedName("id")
        @Expose
        private Integer id;

        @SerializedName("work")
        @Expose
        private Integer work;

        @SerializedName("task_name")
        @Expose
        private String taskName;

        @SerializedName("is_default")
        @Expose
        private Boolean isDefault;

        @SerializedName("scenarios")
        @Expose
        private List<String> scenarios;

        public Integer getId() {
            return id;
        }

        public Integer getWork() {
            return work;
        }

        public String getTaskName() {
            return taskName;
        }

        public Boolean getIsDefault() {
            return isDefault;
        }

        public List<String> getScenarios() {
            return scenarios;
        }
    }

    public static class DefaultTask {

        @SerializedName("taskid")
        @Expose
        private Integer taskId;

        @SerializedName("workid")
        @Expose
        private Integer workId;

        @SerializedName("task_name")
        @Expose
        private String taskName;

        public Integer getTaskId() {
            return taskId;
        }

        public Integer getWorkId() {
            return workId;
        }

        public String getTaskName() {
            return taskName;
        }
    }
}
