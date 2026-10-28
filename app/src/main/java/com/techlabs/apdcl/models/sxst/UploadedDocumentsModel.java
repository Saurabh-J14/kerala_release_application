package com.techlabs.apdcl.models.sxst;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class UploadedDocumentsModel {

    @SerializedName("status")
    @Expose
    private String status;
    @SerializedName("message")
    @Expose
    private String message;
    @SerializedName("report")
    @Expose
    private List<Document> report;
    @SerializedName("sld")
    @Expose
    private List<Document> sld;

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public List<Document> getReport() {
        return report;
    }

    public List<Document> getSld() {
        return sld;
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
