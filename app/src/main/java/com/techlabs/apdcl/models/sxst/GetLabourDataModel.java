package com.techlabs.apdcl.models.sxst;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class GetLabourDataModel {

    @SerializedName("status")
    @Expose
    private Integer status;
    @SerializedName("success")
    @Expose
    private Boolean success;
    @SerializedName("task_id")
    @Expose
    private String taskId;
    @SerializedName("output")
    @Expose
    private List<Labour> output;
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

    public List<Labour> getOutput() {
        return output;
    }

    public String getMessage() {
        return message;
    }

    public static class Labour {

        @SerializedName("id")
        @Expose
        private Integer id;
        @SerializedName("task_id")
        @Expose
        private Integer taskId;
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
        @SerializedName("code")
        @Expose
        private String code;
        @SerializedName("name")
        @Expose
        private String name;
        @SerializedName("description")
        @Expose
        private String description;
        @SerializedName("rate")
        @Expose
        private String rate;
        @SerializedName("quantity")
        @Expose
        private Double quantity;
        @SerializedName("uom")
        @Expose
        private String uom;
        @SerializedName("unit")
        @Expose
        private String unit;
        @SerializedName("category")
        @Expose
        private String category;
        @SerializedName("mst_labour_category_id")
        @Expose
        private Integer mstLabourCategoryId;
        @SerializedName("param_count")
        @Expose
        private Integer paramCount;

        public Integer getId() {
            return id;
        }

        public Integer getTaskId() {
            return taskId;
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

        public String getCode() {
            return code;
        }

        public String getName() {
            return name;
        }

        public String getDescription() {
            return description;
        }

        public String getRate() {
            return rate;
        }

        public Double getQuantity() {
            return quantity;
        }

        public String getUom() {
            return uom;
        }

        public String getUnit() {
            return unit;
        }

        public String getCategory() {
            return category;
        }

        public Integer getMstLabourCategoryId() {
            return mstLabourCategoryId;
        }

        public Integer getParamCount() {
            return paramCount;
        }
    }
}
