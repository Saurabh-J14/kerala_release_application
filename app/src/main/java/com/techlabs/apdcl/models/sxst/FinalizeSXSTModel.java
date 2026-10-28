package com.techlabs.apdcl.models.sxst;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class FinalizeSXSTModel {

    @SerializedName("output")
    @Expose
    private Output output;

    @SerializedName("status")
    @Expose
    private Integer status;

    @SerializedName("message")
    @Expose
    private String message;

    public Output getOutput() {
        return output;
    }

    public Integer getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public static class Output {

        @SerializedName("success")
        @Expose
        private Boolean success;

        @SerializedName("workid")
        @Expose
        private String workid;

        @SerializedName("filename")
        @Expose
        private String filename;

        @SerializedName("finalize_status")
        @Expose
        private String finalizeStatus;

        @SerializedName("scenarios_updated")
        @Expose
        private Integer scenariosUpdated;

        @SerializedName("sections_updated")
        @Expose
        private Integer sectionsUpdated;

        @SerializedName("devices_updated")
        @Expose
        private Integer devicesUpdated;

        @SerializedName("propose_synced")
        @Expose
        private Boolean proposeSynced;

        @SerializedName("folder_path")
        @Expose
        private String folderPath;

        @SerializedName("xml_path")
        @Expose
        private String xmlPath;

        @SerializedName("dms_upload_response")
        @Expose
        private DmsUploadResponse dmsUploadResponse;

        public Boolean getSuccess() {
            return success;
        }

        public String getWorkid() {
            return workid;
        }

        public String getFilename() {
            return filename;
        }

        public String getFinalizeStatus() {
            return finalizeStatus;
        }

        public Integer getScenariosUpdated() {
            return scenariosUpdated;
        }

        public Integer getSectionsUpdated() {
            return sectionsUpdated;
        }

        public Integer getDevicesUpdated() {
            return devicesUpdated;
        }

        public Boolean getProposeSynced() {
            return proposeSynced;
        }

        public String getFolderPath() {
            return folderPath;
        }

        public String getXmlPath() {
            return xmlPath;
        }

        public DmsUploadResponse getDmsUploadResponse() {
            return dmsUploadResponse;
        }
    }

    public static class DmsUploadResponse {

        @SerializedName("status")
        @Expose
        private String status;

        @SerializedName("message")
        @Expose
        private String message;

        @SerializedName("statusCode")
        @Expose
        private Integer statusCode;

        public String getStatus() {
            return status;
        }

        public String getMessage() {
            return message;
        }

        public Integer getStatusCode() {
            return statusCode;
        }
    }
}
