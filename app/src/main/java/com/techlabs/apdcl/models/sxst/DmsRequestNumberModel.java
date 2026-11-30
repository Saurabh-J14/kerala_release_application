package com.techlabs.apdcl.models.sxst;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

/**
 * AdminPanel/user/getRequestNumber/ response:
 * { status, success, message, request_number, document_id: { documentids: [], total } }
 */
public class DmsRequestNumberModel {

    @SerializedName("status")
    @Expose
    private Integer status;

    @SerializedName("success")
    @Expose
    private Boolean success;

    @SerializedName("message")
    @Expose
    private String message;

    @SerializedName("request_number")
    @Expose
    private String requestNumber;

    @SerializedName("document_id")
    @Expose
    private DocumentId documentId;

    public Integer getStatus() {
        return status;
    }

    public Boolean getSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public String getRequestNumber() {
        return requestNumber;
    }

    public DocumentId getDocumentId() {
        return documentId;
    }

    public static class DocumentId {

        @SerializedName("documentids")
        @Expose
        private List<String> documentIds;

        @SerializedName("documents")
        @Expose
        private List<Document> documents;

        @SerializedName("total")
        @Expose
        private Integer total;
        public List<String> getDocumentIds() {
            List<String> ids = documentIds != null ? new ArrayList<>(documentIds) : new ArrayList<>();
            for (Document document : getDocuments()) {
                if (document.getDocumentId() != null) ids.add(document.getDocumentId());
            }
            return ids;
        }

        public List<Document> getDocuments() {
            return documents != null ? documents : new ArrayList<>();
        }

        public Integer getTotal() {
            return total;
        }
    }

    public static class Document {

        @SerializedName("document_id")
        @Expose
        private String documentId;

        @SerializedName("filename")
        @Expose
        private String filename;

        public String getDocumentId() {
            return documentId;
        }

        public String getFilename() {
            return filename;
        }
    }
}
