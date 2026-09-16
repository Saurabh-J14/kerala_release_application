package com.techlabs.apdcl.models.sxst;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class StructureListModel {

    @SerializedName("success")
    @Expose
    private Boolean success;
    @SerializedName("Output")
    @Expose
    private List<Structure> output;
    @SerializedName("structures")
    @Expose
    private List<Structure> structures;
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

    public List<Structure> getStructures() {
        return structures;
    }

    public void setStructures(List<Structure> structures) {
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
        @SerializedName("devicenumber")
        @Expose
        private String deviceNumber;
        @SerializedName("filename")
        @Expose
        private String filename;
        @SerializedName("structure_code")
        @Expose
        private String structureCode;
        @SerializedName("structure_name")
        @Expose
        private String structureName;
        @SerializedName("structure_quantity")
        @Expose
        private Double structureQuantity;
        @SerializedName("structure_unit")
        @Expose
        private String structureUnit;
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
