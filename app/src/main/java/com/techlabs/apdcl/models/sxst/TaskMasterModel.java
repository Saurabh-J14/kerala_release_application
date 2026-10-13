package com.techlabs.apdcl.models.sxst;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class TaskMasterModel {

    @SerializedName("result_flag")
    @Expose
    private Integer resultFlag;
    @SerializedName("result_message")
    @Expose
    private String resultMessage;
    @SerializedName("source")
    @Expose
    private String source;
    @SerializedName("category_id")
    @Expose
    private Integer categoryId;
    @SerializedName("created_records")
    @Expose
    private Integer createdRecords;
    @SerializedName("updated_records")
    @Expose
    private Integer updatedRecords;
    @SerializedName("processed_records")
    @Expose
    private Integer processedRecords;
    @SerializedName("total_tasks_in_db")
    @Expose
    private Integer totalTasksInDb;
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

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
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

    public Integer getProcessedRecords() {
        return processedRecords;
    }

    public void setProcessedRecords(Integer processedRecords) {
        this.processedRecords = processedRecords;
    }

    public Integer getTotalTasksInDb() {
        return totalTasksInDb;
    }

    public void setTotalTasksInDb(Integer totalTasksInDb) {
        this.totalTasksInDb = totalTasksInDb;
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
        private List<Task> list;

        public List<Task> getList() {
            return list;
        }

        public void setList(List<Task> list) {
            this.list = list;
        }
    }

    public static class Task {

        @SerializedName("id")
        @Expose
        private Integer id;
        @SerializedName("task_name")
        @Expose
        private String taskName;

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }

        public String getTaskName() {
            return taskName;
        }

        public void setTaskName(String taskName) {
            this.taskName = taskName;
        }
    }
}
