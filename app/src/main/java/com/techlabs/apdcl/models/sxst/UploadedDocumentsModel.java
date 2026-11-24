package com.techlabs.apdcl.models.sxst;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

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

    // @SerializedName("report")
    // @Expose
    // private List<Document> report;
    // "report" may come as a list or as an object ({"before": {...}}), so read it raw
    @SerializedName("report")
    @Expose
    private JsonElement report;

    @SerializedName("sld")
    @Expose
    private List<Document> sld;

    // list -> documents as is; object -> every nested {filename, url}, no duplicate filenames
    private static List<Document> toDocuments(JsonElement element) {
        List<Document> docs = new ArrayList<>();
        if (element == null || element.isJsonNull()) return docs;
        if (element.isJsonArray()) {
            for (JsonElement item : element.getAsJsonArray()) {
                if (item.isJsonObject()) docs.add(new Gson().fromJson(item, Document.class));
            }
        } else if (element.isJsonObject()) {
            collectDocuments(element.getAsJsonObject(), docs, new HashSet<>());
        }
        return docs;
    }

    private static void collectDocuments(JsonObject object, List<Document> docs, Set<String> seen) {
        if (object.has("filename") && object.get("filename").isJsonPrimitive()) {
            Document doc = new Gson().fromJson(object, Document.class);
            if (doc.getFilename() != null && seen.add(doc.getFilename())) docs.add(doc);
        }
        for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
            if (entry.getValue().isJsonObject()) collectDocuments(entry.getValue().getAsJsonObject(), docs, seen);
        }
    }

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
        // return report != null ? report : new ArrayList<>();
        return toDocuments(report);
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

        // @SerializedName("report")
        // @Expose
        // private List<Document> report;
        @SerializedName("report")
        @Expose
        private JsonElement report;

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
            // return report;
            return report == null ? null : toDocuments(report);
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
