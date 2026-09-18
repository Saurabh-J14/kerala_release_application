package com.techlabs.apdcl.models.sxst;

import com.google.gson.JsonElement;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class EqpModIfViewModel {

    @SerializedName("output")
    private String output;

    @SerializedName("id")
    private String id;

    @SerializedName("workid")
    private String workid;

    @SerializedName("filename")
    private String filename;

    @SerializedName("modifications_count")
    private Integer modificationsCount;

    @SerializedName("results")
    private Results results;

    @SerializedName("status")
    private Integer status;

    public String getOutput() {
        return output;
    }

    public String getId() {
        return id;
    }

    public String getWorkid() {
        return workid;
    }

    public String getFilename() {
        return filename;
    }

    public Integer getModificationsCount() {
        return modificationsCount;
    }

    public Results getResults() {
        return results;
    }

    public Integer getStatus() {
        return status;
    }

    public static class Results {
        @SerializedName("Modifications")
        private List<Modification> modifications;

        public List<Modification> getModifications() {
            return modifications;
        }
    }

    public static class Modification {
        @SerializedName("ModifID")
        private String modifId;

        @SerializedName("Description")
        private String description;

        @SerializedName("NormalizedDescription")
        private String normalizedDescription;

        @SerializedName("Transactions")
        private List<Transaction> transactions;

        public String getModifId() {
            return modifId;
        }

        public String getDescription() {
            return description;
        }

        public String getNormalizedDescription() {
            return normalizedDescription;
        }

        public List<Transaction> getTransactions() {
            return transactions;
        }
    }

    public static class Transaction {
        @SerializedName("ModifType")
        private String modifType;

        @SerializedName("DeviceNumber")
        private String deviceNumber;

        @SerializedName("SectionID")
        private String sectionId;

        @SerializedName("OldValue")
        private JsonElement oldValue;

        @SerializedName("NewValue")
        private JsonElement newValue;

        public String getModifType() {
            return modifType;
        }

        public String getDeviceNumber() {
            return deviceNumber;
        }

        public String getSectionId() {
            return sectionId;
        }

        public JsonElement getOldValue() {
            return oldValue;
        }

        public JsonElement getNewValue() {
            return newValue;
        }
    }
}
