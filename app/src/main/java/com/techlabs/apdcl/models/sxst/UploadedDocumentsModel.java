package com.techlabs.apdcl.models.sxst;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

public class UploadedDocumentsModel {

    @SerializedName("status")
    @Expose
    private String status;

    @SerializedName("success")
    @Expose
    private Boolean success;

    @SerializedName("message")
    @Expose
    private String message;

    @SerializedName("total_works")
    @Expose
    private Integer totalWorks;

    @SerializedName("works")
    @Expose
    private List<Work> works;

    @SerializedName("report")
    @Expose
    private List<Document> report;

    @SerializedName("sld")
    @Expose
    private List<Document> sld;

    public String getStatus() {
        return status;
    }

    public Boolean getSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public Integer getTotalWorks() {
        return totalWorks;
    }

    public List<Work> getWorks() {
        return works;
    }

    public List<Document> getReport() {
        return getReport(null);
    }

    public List<Document> getReport(String targetWorkId) {
        if (works != null && !works.isEmpty()) {
            if (targetWorkId != null) {
                for (Work w : works) {
                    if (targetWorkId.equalsIgnoreCase(w.getWorkId()) && w.getReport() != null) {
                        return w.getReport();
                    }
                }
            }
            List<Document> allReports = new ArrayList<>();
            for (Work w : works) {
                if (w.getReport() != null) {
                    allReports.addAll(w.getReport());
                }
            }
            if (!allReports.isEmpty()) {
                return allReports;
            }
        }
        return report != null ? report : new ArrayList<>();
    }

    public List<Document> getSld() {
        return getSld(null);
    }

    public List<Document> getSld(String targetWorkId) {
        if (works != null && !works.isEmpty()) {
            if (targetWorkId != null) {
                for (Work w : works) {
                    if (targetWorkId.equalsIgnoreCase(w.getWorkId()) && w.getSld() != null) {
                        return w.getSld();
                    }
                }
            }
            List<Document> allSld = new ArrayList<>();
            for (Work w : works) {
                if (w.getSld() != null) {
                    allSld.addAll(w.getSld());
                }
            }
            if (!allSld.isEmpty()) {
                return allSld;
            }
        }
        return sld != null ? sld : new ArrayList<>();
    }

    public static class Work {
        @SerializedName("work_id")
        @Expose
        private String workId;

        @SerializedName("report")
        @Expose
        private List<Document> report;

        @SerializedName("sld")
        @Expose
        private List<Document> sld;

        @SerializedName("sxst")
        @Expose
        private List<Document> sxst;

        public String getWorkId() {
            return workId;
        }

        public List<Document> getReport() {
            return report;
        }

        public List<Document> getSld() {
            return sld;
        }

        public List<Document> getSxst() {
            return sxst;
        }
    }

    public static class Document {

        @SerializedName("filename")
        @Expose
        private String filename;
        @SerializedName("url")
        @Expose
        private String url;

        public String getFilename() {
            return filename;
        }

        public String getUrl() {
            return url;
        }
    }
}
