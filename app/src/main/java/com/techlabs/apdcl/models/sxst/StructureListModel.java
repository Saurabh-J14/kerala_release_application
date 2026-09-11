package com.techlabs.apdcl.models.sxst;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class StructureListModel {

    @SerializedName("success")
    @Expose
    private Boolean success;
    @SerializedName("output")
    @Expose
    private List<Structure> output;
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

    public List<Structure> getOutput() {
        return output;
    }

    public void setOutput(List<Structure> output) {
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

    public static class Structure {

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
        @SerializedName("structure_code")
        @Expose
        private String structureCode;
        @SerializedName("structure_name")
        @Expose
        private String structureName;
        @SerializedName("structure_uom")
        @Expose
        private String structureUom;

        private boolean selected = false;
        private int qty = 1;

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

        public String getStructureCode() {
            return structureCode;
        }

        public void setStructureCode(String structureCode) {
            this.structureCode = structureCode;
        }

        public String getStructureName() {
            return structureName;
        }

        public void setStructureName(String structureName) {
            this.structureName = structureName;
        }

        public String getStructureUom() {
            return structureUom;
        }

        public void setStructureUom(String structureUom) {
            this.structureUom = structureUom;
        }

        public boolean isSelected() {
            return selected;
        }

        public void setSelected(boolean selected) {
            this.selected = selected;
        }

        public int getQty() {
            return qty;
        }

        public void setQty(int qty) {
            this.qty = qty;
        }
    }
}
