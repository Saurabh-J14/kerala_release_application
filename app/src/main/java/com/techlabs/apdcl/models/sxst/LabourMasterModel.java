package com.techlabs.apdcl.models.sxst;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class LabourMasterModel {

    @SerializedName("result_flag")
    @Expose
    private Integer resultFlag;
    @SerializedName("result_message")
    @Expose
    private String resultMessage;
    @SerializedName("source")
    @Expose
    private String source;
    @SerializedName("created_records")
    @Expose
    private Integer createdRecords;
    @SerializedName("updated_records")
    @Expose
    private Integer updatedRecords;
    @SerializedName("rates_synced_records")
    @Expose
    private Integer ratesSyncedRecords;
    @SerializedName("uom_synced_records")
    @Expose
    private Integer uomSyncedRecords;
    @SerializedName("processed_records")
    @Expose
    private Integer processedRecords;
    @SerializedName("total_labour_in_db")
    @Expose
    private Integer totalLabourInDb;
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

    public Integer getRatesSyncedRecords() {
        return ratesSyncedRecords;
    }

    public void setRatesSyncedRecords(Integer ratesSyncedRecords) {
        this.ratesSyncedRecords = ratesSyncedRecords;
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

    public Integer getTotalLabourInDb() {
        return totalLabourInDb;
    }

    public void setTotalLabourInDb(Integer totalLabourInDb) {
        this.totalLabourInDb = totalLabourInDb;
    }

    public ResultData getResultData() {
        return resultData;
    }

    public void setResultData(ResultData resultData) {
        this.resultData = resultData;
    }

    public static class ResultData {

        @SerializedName("list")
        @Expose
        private List<Labour> list;

        public List<Labour> getList() {
            return list;
        }

        public void setList(List<Labour> list) {
            this.list = list;
        }
    }

    public static class Labour {

        @SerializedName("id")
        @Expose
        private Integer id;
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
        @SerializedName("param_count")
        @Expose
        private Integer paramCount;
        @SerializedName("mst_uom_id")
        @Expose
        private Integer mstUomId;
        @SerializedName("mst_labour_category_id")
        @Expose
        private Integer mstLabourCategoryId;
        @SerializedName("status_flag")
        @Expose
        private Integer statusFlag;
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
        @SerializedName("is_premeasureable")
        @Expose
        private Boolean isPremeasureable;
        @SerializedName("is_approved")
        @Expose
        private Boolean isApproved;
        @SerializedName("is_custom")
        @Expose
        private Boolean isCustom;
        @SerializedName("custom_ref_module")
        @Expose
        private Object customRefModule;
        @SerializedName("custom_ref_id")
        @Expose
        private Object customRefId;
        @SerializedName("custom_offices")
        @Expose
        private String customOffices;
        @SerializedName("is_visible_flag")
        @Expose
        private Boolean isVisibleFlag;
        @SerializedName("is_admin_gen_exp")
        @Expose
        private Boolean isAdminGenExp;
        @SerializedName("mst_chart_of_account_id")
        @Expose
        private Object mstChartOfAccountId;
        @SerializedName("mst_labour_schedule_id")
        @Expose
        private Object mstLabourScheduleId;
        @SerializedName("start_date")
        @Expose
        private String startDate;
        @SerializedName("end_date")
        @Expose
        private String endDate;
        @SerializedName("is_cost_index_applicable")
        @Expose
        private Boolean isCostIndexApplicable;
        @SerializedName("category")
        @Expose
        private String category;
        @SerializedName("mst_uom")
        @Expose
        private Uom mstUom;
        @SerializedName("mst_labour_rate")
        @Expose
        private List<LabourRate> mstLabourRate;

        private int qty = 1;

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getRate() {
            return rate;
        }

        public void setRate(String rate) {
            this.rate = rate;
        }

        public Integer getParamCount() {
            return paramCount;
        }

        public void setParamCount(Integer paramCount) {
            this.paramCount = paramCount;
        }

        public Integer getMstUomId() {
            return mstUomId;
        }

        public void setMstUomId(Integer mstUomId) {
            this.mstUomId = mstUomId;
        }

        public Integer getMstLabourCategoryId() {
            return mstLabourCategoryId;
        }

        public void setMstLabourCategoryId(Integer mstLabourCategoryId) {
            this.mstLabourCategoryId = mstLabourCategoryId;
        }

        public Integer getStatusFlag() {
            return statusFlag;
        }

        public void setStatusFlag(Integer statusFlag) {
            this.statusFlag = statusFlag;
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

        public Boolean getIsPremeasureable() {
            return isPremeasureable;
        }

        public void setIsPremeasureable(Boolean isPremeasureable) {
            this.isPremeasureable = isPremeasureable;
        }

        public Boolean getIsApproved() {
            return isApproved;
        }

        public void setIsApproved(Boolean isApproved) {
            this.isApproved = isApproved;
        }

        public Boolean getIsCustom() {
            return isCustom;
        }

        public void setIsCustom(Boolean isCustom) {
            this.isCustom = isCustom;
        }

        public Object getCustomRefModule() {
            return customRefModule;
        }

        public void setCustomRefModule(Object customRefModule) {
            this.customRefModule = customRefModule;
        }

        public Object getCustomRefId() {
            return customRefId;
        }

        public void setCustomRefId(Object customRefId) {
            this.customRefId = customRefId;
        }

        public String getCustomOffices() {
            return customOffices;
        }

        public void setCustomOffices(String customOffices) {
            this.customOffices = customOffices;
        }

        public Boolean getIsVisibleFlag() {
            return isVisibleFlag;
        }

        public void setIsVisibleFlag(Boolean isVisibleFlag) {
            this.isVisibleFlag = isVisibleFlag;
        }

        public Boolean getIsAdminGenExp() {
            return isAdminGenExp;
        }

        public void setIsAdminGenExp(Boolean isAdminGenExp) {
            this.isAdminGenExp = isAdminGenExp;
        }

        public Object getMstChartOfAccountId() {
            return mstChartOfAccountId;
        }

        public void setMstChartOfAccountId(Object mstChartOfAccountId) {
            this.mstChartOfAccountId = mstChartOfAccountId;
        }

        public Object getMstLabourScheduleId() {
            return mstLabourScheduleId;
        }

        public void setMstLabourScheduleId(Object mstLabourScheduleId) {
            this.mstLabourScheduleId = mstLabourScheduleId;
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

        public Boolean getIsCostIndexApplicable() {
            return isCostIndexApplicable;
        }

        public void setIsCostIndexApplicable(Boolean isCostIndexApplicable) {
            this.isCostIndexApplicable = isCostIndexApplicable;
        }

        public String getCategory() {
            return category;
        }

        public void setCategory(String category) {
            this.category = category;
        }

        public Uom getMstUom() {
            return mstUom;
        }

        public void setMstUom(Uom mstUom) {
            this.mstUom = mstUom;
        }

        public List<LabourRate> getMstLabourRate() {
            return mstLabourRate;
        }

        public void setMstLabourRate(List<LabourRate> mstLabourRate) {
            this.mstLabourRate = mstLabourRate;
        }

        public int getQty() {
            return qty;
        }

        public void setQty(int qty) {
            this.qty = qty;
        }
    }

    public static class Uom {

        @SerializedName("id")
        @Expose
        private Integer id;
        @SerializedName("uom_code")
        @Expose
        private String uomCode;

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
    }

    public static class LabourRate {

        @SerializedName("id")
        @Expose
        private Integer id;
        @SerializedName("mst_labour_id")
        @Expose
        private Integer mstLabourId;
        @SerializedName("rate_fixed_part")
        @Expose
        private String rateFixedPart;
        @SerializedName("rate_variable_part")
        @Expose
        private String rateVariablePart;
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

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }

        public Integer getMstLabourId() {
            return mstLabourId;
        }

        public void setMstLabourId(Integer mstLabourId) {
            this.mstLabourId = mstLabourId;
        }

        public String getRateFixedPart() {
            return rateFixedPart;
        }

        public void setRateFixedPart(String rateFixedPart) {
            this.rateFixedPart = rateFixedPart;
        }

        public String getRateVariablePart() {
            return rateVariablePart;
        }

        public void setRateVariablePart(String rateVariablePart) {
            this.rateVariablePart = rateVariablePart;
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
    }
}
