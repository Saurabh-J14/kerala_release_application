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
        // server sends them as strings: ["6523", "6524"]
        private List<String> documentIds;

        @SerializedName("total")
        @Expose
        private Integer total;

        public List<String> getDocumentIds() {
            return documentIds != null ? documentIds : new ArrayList<>();
        }

        public Integer getTotal() {
            return total;
        }
    }
}
