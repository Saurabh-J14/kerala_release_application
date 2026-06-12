package com.techlabs.apdcl.models.sxst;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class SXSTListModel {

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

        @SerializedName("file_name")
        @Expose
        private String fileName;

        @SerializedName("file_path")
        @Expose
        private String filePath;

        @SerializedName("file_size")
        @Expose
        private Long fileSize;

        @SerializedName("folder_name")
        @Expose
        private String folderName;

        @SerializedName("folder_path")
        @Expose
        private String folderPath;

        @SerializedName("uploaded_by")
        @Expose
        private String uploadedBy;

        @SerializedName("uploaded_by_name")
        @Expose
        private String uploadedByName;

        @SerializedName("uploaded_by_email")
        @Expose
        private String uploadedByEmail;

        @SerializedName("uploaded_at")
        @Expose
        private String uploadedAt;

        @SerializedName("updated_at")
        @Expose
        private String updatedAt;

        @SerializedName("is_active")
        @Expose
        private Boolean active;

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }

        public String getFileName() {
            return fileName;
        }

        public void setFileName(String fileName) {
            this.fileName = fileName;
        }

        public String getFilePath() {
            return filePath;
        }

        public void setFilePath(String filePath) {
            this.filePath = filePath;
        }

        public Long getFileSize() {
            return fileSize;
        }

        public void setFileSize(Long fileSize) {
            this.fileSize = fileSize;
        }

        public String getFolderName() {
            return folderName;
        }

        public void setFolderName(String folderName) {
            this.folderName = folderName;
        }

        public String getFolderPath() {
            return folderPath;
        }

        public void setFolderPath(String folderPath) {
            this.folderPath = folderPath;
        }

        public String getUploadedBy() {
            return uploadedBy;
        }

        public void setUploadedBy(String uploadedBy) {
            this.uploadedBy = uploadedBy;
        }

        public String getUploadedByName() {
            return uploadedByName;
        }

        public void setUploadedByName(String uploadedByName) {
            this.uploadedByName = uploadedByName;
        }

        public String getUploadedByEmail() {
            return uploadedByEmail;
        }

        public void setUploadedByEmail(String uploadedByEmail) {
            this.uploadedByEmail = uploadedByEmail;
        }

        public String getUploadedAt() {
            return uploadedAt;
        }

        public void setUploadedAt(String uploadedAt) {
            this.uploadedAt = uploadedAt;
        }

        public String getUpdatedAt() {
            return updatedAt;
        }

        public void setUpdatedAt(String updatedAt) {
            this.updatedAt = updatedAt;
        }

        public Boolean getActive() {
            return active;
        }

        public void setActive(Boolean active) {
            this.active = active;
        }
    }
}
