package com.techlabs.apdcl.models.sxst;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class StructureMasterModel {

    @SerializedName("result_flag")
    @Expose
    private Integer resultFlag;
    @SerializedName("result_message")
    @Expose
    private String resultMessage;
    @SerializedName("source")
    @Expose
    private String source;
    @SerializedName("task_id")
    @Expose
    private String taskId;
    @SerializedName("created_records")
    @Expose
    private Integer createdRecords;
    @SerializedName("updated_records")
    @Expose
    private Integer updatedRecords;
    @SerializedName("uom_synced_records")
    @Expose
    private Integer uomSyncedRecords;
    @SerializedName("processed_records")
    @Expose
    private Integer processedRecords;
    @SerializedName("total_structures_in_db")
    @Expose
    private Integer totalStructuresInDb;
    @SerializedName("result_data")
    @Expose
    private ResultData resultData;

    public Integer getResultFlag() {
        return resultFlag;
    }

    public void setResultFlag(Integer resultFlag) {
        this.resultFlag = resultFlag;
    }

    public String getResultMessage() {
        return resultMessage;
    }

    public void setResultMessage(String resultMessage) {
        this.resultMessage = resultMessage;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public Integer getCreatedRecords() {
        return createdRecords;
    }

    public void setCreatedRecords(Integer createdRecords) {
        this.createdRecords = createdRecords;
    }

    public Integer getUpdatedRecords() {
        return updatedRecords;
    }

    public void setUpdatedRecords(Integer updatedRecords) {
        this.updatedRecords = updatedRecords;
    }

    public Integer getUomSyncedRecords() {
        return uomSyncedRecords;
    }

    public void setUomSyncedRecords(Integer uomSyncedRecords) {
        this.uomSyncedRecords = uomSyncedRecords;
    }

    public Integer getProcessedRecords() {
        return processedRecords;
    }

    public void setProcessedRecords(Integer processedRecords) {
        this.processedRecords = processedRecords;
    }

    public Integer getTotalStructuresInDb() {
        return totalStructuresInDb;
    }

    public void setTotalStructuresInDb(Integer totalStructuresInDb) {
        this.totalStructuresInDb = totalStructuresInDb;
    }

    public ResultData getResultData() {
        return resultData;
    }

    public void setResultData(ResultData resultData) {
        this.resultData = resultData;
    }

    public static class ResultData {

        @SerializedName("structureMaster")
        @Expose
        private List<Structure> structureMaster;

        public List<Structure> getStructureMaster() {
            return structureMaster;
        }

        public void setStructureMaster(List<Structure> structureMaster) {
            this.structureMaster = structureMaster;
        }
    }

    public static class Structure {

        @SerializedName("id")
        @Expose
        private Integer id;
        @SerializedName("structure_code")
        @Expose
        private String structureCode;
        @SerializedName("structure_name")
        @Expose
        private String structureName;
        @SerializedName("mst_uom_id")
        @Expose
        private Integer mstUomId;
        @SerializedName("status_flag")
        @Expose
        private Integer statusFlag;
        @SerializedName("start_date")
        @Expose
        private String startDate;
        @SerializedName("end_date")
        @Expose
        private String endDate;
        @SerializedName("created_at")
        @Expose
        private String createdAt;
        @SerializedName("updated_at")
        @Expose
        private String updatedAt;
        @SerializedName("created_user_id")
        @Expose
        private Object createdUserId;
        @SerializedName("created_seat_id")
        @Expose
        private Object createdSeatId;
        @SerializedName("created_activity_id")
        @Expose
        private Object createdActivityId;
        @SerializedName("updated_user_id")
        @Expose
        private Object updatedUserId;
        @SerializedName("updated_seat_id")
        @Expose
        private Object updatedSeatId;
        @SerializedName("updated_activity_id")
        @Expose
        private Object updatedActivityId;
        @SerializedName("deleted_user_id")
        @Expose
        private Object deletedUserId;
        @SerializedName("deleted_seat_id")
        @Expose
        private Object deletedSeatId;
        @SerializedName("deleted_activity_id")
        @Expose
        private Object deletedActivityId;
        @SerializedName("deleted_at")
        @Expose
        private String deletedAt;
        @SerializedName("mst_main_structure_id")
        @Expose
        private Integer mstMainStructureId;
        @SerializedName("mst_structure_filter_one_id")
        @Expose
        private Integer mstStructureFilterOneId;
        @SerializedName("mst_structure_filter_two_id")
        @Expose
        private Integer mstStructureFilterTwoId;
        @SerializedName("mst_structure_filter_three_id")
        @Expose
        private Integer mstStructureFilterThreeId;
        @SerializedName("is_labour_only")
        @Expose
        private Boolean isLabourOnly;
        @SerializedName("possible_asset_ids")
        @Expose
        private String possibleAssetIds;
        @SerializedName("mst_acc_asset_id")
        @Expose
        private Object mstAccAssetId;
        @SerializedName("pivot")
        @Expose
        private Pivot pivot;
        @SerializedName("mst_uom")
        @Expose
        private Uom mstUom;

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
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

        public Integer getMstUomId() {
            return mstUomId;
        }

        public void setMstUomId(Integer mstUomId) {
            this.mstUomId = mstUomId;
        }

        public Integer getStatusFlag() {
            return statusFlag;
        }

        public void setStatusFlag(Integer statusFlag) {
            this.statusFlag = statusFlag;
        }

        public String getStartDate() {
            return startDate;
        }

        public void setStartDate(String startDate) {
            this.startDate = startDate;
        }

        public String getEndDate() {
            return endDate;
        }

        public void setEndDate(String endDate) {
            this.endDate = endDate;
        }

        public String getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(String createdAt) {
            this.createdAt = createdAt;
        }

        public String getUpdatedAt() {
            return updatedAt;
        }

        public void setUpdatedAt(String updatedAt) {
            this.updatedAt = updatedAt;
        }

        public Object getCreatedUserId() {
            return createdUserId;
        }

        public void setCreatedUserId(Object createdUserId) {
            this.createdUserId = createdUserId;
        }

        public Object getCreatedSeatId() {
            return createdSeatId;
        }

        public void setCreatedSeatId(Object createdSeatId) {
            this.createdSeatId = createdSeatId;
        }

        public Object getCreatedActivityId() {
            return createdActivityId;
        }

        public void setCreatedActivityId(Object createdActivityId) {
            this.createdActivityId = createdActivityId;
        }

        public Object getUpdatedUserId() {
            return updatedUserId;
        }

        public void setUpdatedUserId(Object updatedUserId) {
            this.updatedUserId = updatedUserId;
        }

        public Object getUpdatedSeatId() {
            return updatedSeatId;
        }

        public void setUpdatedSeatId(Object updatedSeatId) {
            this.updatedSeatId = updatedSeatId;
        }

        public Object getUpdatedActivityId() {
            return updatedActivityId;
        }

        public void setUpdatedActivityId(Object updatedActivityId) {
            this.updatedActivityId = updatedActivityId;
        }

        public Object getDeletedUserId() {
            return deletedUserId;
        }

        public void setDeletedUserId(Object deletedUserId) {
            this.deletedUserId = deletedUserId;
        }

        public Object getDeletedSeatId() {
            return deletedSeatId;
        }

        public void setDeletedSeatId(Object deletedSeatId) {
            this.deletedSeatId = deletedSeatId;
        }

        public Object getDeletedActivityId() {
            return deletedActivityId;
        }

        public void setDeletedActivityId(Object deletedActivityId) {
            this.deletedActivityId = deletedActivityId;
        }

        public String getDeletedAt() {
            return deletedAt;
        }

        public void setDeletedAt(String deletedAt) {
            this.deletedAt = deletedAt;
        }

        public Integer getMstMainStructureId() {
            return mstMainStructureId;
        }

        public void setMstMainStructureId(Integer mstMainStructureId) {
            this.mstMainStructureId = mstMainStructureId;
        }

        public Integer getMstStructureFilterOneId() {
            return mstStructureFilterOneId;
        }

        public void setMstStructureFilterOneId(Integer mstStructureFilterOneId) {
            this.mstStructureFilterOneId = mstStructureFilterOneId;
        }

        public Integer getMstStructureFilterTwoId() {
            return mstStructureFilterTwoId;
        }

        public void setMstStructureFilterTwoId(Integer mstStructureFilterTwoId) {
            this.mstStructureFilterTwoId = mstStructureFilterTwoId;
        }

        public Integer getMstStructureFilterThreeId() {
            return mstStructureFilterThreeId;
        }

        public void setMstStructureFilterThreeId(Integer mstStructureFilterThreeId) {
            this.mstStructureFilterThreeId = mstStructureFilterThreeId;
        }

        public Boolean getIsLabourOnly() {
            return isLabourOnly;
        }

        public void setIsLabourOnly(Boolean isLabourOnly) {
            this.isLabourOnly = isLabourOnly;
        }

        public String getPossibleAssetIds() {
            return possibleAssetIds;
        }

        public void setPossibleAssetIds(String possibleAssetIds) {
            this.possibleAssetIds = possibleAssetIds;
        }

        public Object getMstAccAssetId() {
            return mstAccAssetId;
        }

        public void setMstAccAssetId(Object mstAccAssetId) {
            this.mstAccAssetId = mstAccAssetId;
        }

        public Pivot getPivot() {
            return pivot;
        }

        public void setPivot(Pivot pivot) {
            this.pivot = pivot;
        }

        public Uom getMstUom() {
            return mstUom;
        }

        public void setMstUom(Uom mstUom) {
            this.mstUom = mstUom;
        }
    }

    public static class Pivot {

        @SerializedName("mst_task_id")
        @Expose
        private Integer mstTaskId;
        @SerializedName("mst_structure_id")
        @Expose
        private Integer mstStructureId;
        @SerializedName("status_flag")
        @Expose
        private Integer statusFlag;
        @SerializedName("start_date")
        @Expose
        private String startDate;
        @SerializedName("created_at")
        @Expose
        private String createdAt;
        @SerializedName("updated_at")
        @Expose
        private String updatedAt;

        public Integer getMstTaskId() {
            return mstTaskId;
        }

        public void setMstTaskId(Integer mstTaskId) {
            this.mstTaskId = mstTaskId;
        }

        public Integer getMstStructureId() {
            return mstStructureId;
        }

        public void setMstStructureId(Integer mstStructureId) {
            this.mstStructureId = mstStructureId;
        }

        public Integer getStatusFlag() {
            return statusFlag;
        }

        public void setStatusFlag(Integer statusFlag) {
            this.statusFlag = statusFlag;
        }

        public String getStartDate() {
            return startDate;
        }

        public void setStartDate(String startDate) {
            this.startDate = startDate;
        }

        public String getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(String createdAt) {
            this.createdAt = createdAt;
        }

        public String getUpdatedAt() {
            return updatedAt;
        }

        public void setUpdatedAt(String updatedAt) {
            this.updatedAt = updatedAt;
        }
    }

    public static class Uom {

        @SerializedName("id")
        @Expose
        private Integer id;
        @SerializedName("uom_code")
        @Expose
        private String uomCode;
        @SerializedName("uom_descr")
        @Expose
        private String uomDescr;
        @SerializedName("is_roundable")
        @Expose
        private String isRoundable;
        @SerializedName("status_flag")
        @Expose
        private Integer statusFlag;
        @SerializedName("start_date")
        @Expose
        private String startDate;
        @SerializedName("end_date")
        @Expose
        private String endDate;
        @SerializedName("created_at")
        @Expose
        private String createdAt;
        @SerializedName("updated_at")
        @Expose
        private String updatedAt;
        @SerializedName("deleted_at")
        @Expose
        private String deletedAt;
        @SerializedName("created_user_id")
        @Expose
        private Object createdUserId;
        @SerializedName("created_seat_id")
        @Expose
        private Object createdSeatId;
        @SerializedName("created_activity_id")
        @Expose
        private Object createdActivityId;
        @SerializedName("updated_user_id")
        @Expose
        private Object updatedUserId;
        @SerializedName("updated_seat_id")
        @Expose
        private Object updatedSeatId;
        @SerializedName("updated_activity_id")
        @Expose
        private Object updatedActivityId;
        @SerializedName("deleted_user_id")
        @Expose
        private Object deletedUserId;
        @SerializedName("deleted_seat_id")
        @Expose
        private Object deletedSeatId;
        @SerializedName("deleted_activity_id")
        @Expose
        private Object deletedActivityId;

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }

        public String getUomCode() {
            return uomCode;
        }

        public void setUomCode(String uomCode) {
            this.uomCode = uomCode;
        }

        public String getUomDescr() {
            return uomDescr;
        }

        public void setUomDescr(String uomDescr) {
            this.uomDescr = uomDescr;
        }

        public String getIsRoundable() {
            return isRoundable;
        }

        public void setIsRoundable(String isRoundable) {
            this.isRoundable = isRoundable;
        }

        public Integer getStatusFlag() {
            return statusFlag;
        }

        public void setStatusFlag(Integer statusFlag) {
            this.statusFlag = statusFlag;
        }

        public String getStartDate() {
            return startDate;
        }

        public void setStartDate(String startDate) {
            this.startDate = startDate;
        }

        public String getEndDate() {
            return endDate;
        }

        public void setEndDate(String endDate) {
            this.endDate = endDate;
        }

        public String getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(String createdAt) {
            this.createdAt = createdAt;
        }

        public String getUpdatedAt() {
            return updatedAt;
        }

        public void setUpdatedAt(String updatedAt) {
            this.updatedAt = updatedAt;
        }

        public String getDeletedAt() {
            return deletedAt;
        }

        public void setDeletedAt(String deletedAt) {
            this.deletedAt = deletedAt;
        }

        public Object getCreatedUserId() {
            return createdUserId;
        }

        public void setCreatedUserId(Object createdUserId) {
            this.createdUserId = createdUserId;
        }

        public Object getCreatedSeatId() {
            return createdSeatId;
        }

        public void setCreatedSeatId(Object createdSeatId) {
            this.createdSeatId = createdSeatId;
        }

        public Object getCreatedActivityId() {
            return createdActivityId;
        }

        public void setCreatedActivityId(Object createdActivityId) {
            this.createdActivityId = createdActivityId;
        }

        public Object getUpdatedUserId() {
            return updatedUserId;
        }

        public void setUpdatedUserId(Object updatedUserId) {
            this.updatedUserId = updatedUserId;
        }

        public Object getUpdatedSeatId() {
            return updatedSeatId;
        }

        public void setUpdatedSeatId(Object updatedSeatId) {
            this.updatedSeatId = updatedSeatId;
        }

        public Object getUpdatedActivityId() {
            return updatedActivityId;
        }

        public void setUpdatedActivityId(Object updatedActivityId) {
            this.updatedActivityId = updatedActivityId;
        }

        public Object getDeletedUserId() {
            return deletedUserId;
        }

        public void setDeletedUserId(Object deletedUserId) {
            this.deletedUserId = deletedUserId;
        }

        public Object getDeletedSeatId() {
            return deletedSeatId;
        }

        public void setDeletedSeatId(Object deletedSeatId) {
            this.deletedSeatId = deletedSeatId;
        }

        public Object getDeletedActivityId() {
            return deletedActivityId;
        }

        public void setDeletedActivityId(Object deletedActivityId) {
            this.deletedActivityId = deletedActivityId;
        }
    }
}
