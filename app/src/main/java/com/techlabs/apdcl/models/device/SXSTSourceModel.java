package com.techlabs.apdcl.models.device;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class SXSTSourceModel {

    @SerializedName("output")
    @Expose
    private List<Output> output;

    @SerializedName("status")
    @Expose
    private Integer status;

    public List<Output> getOutput() {
        return output;
    }

    public void setOutput(List<Output> output) {
        this.output = output;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public static class Output {
        @SerializedName("DeviceNumber")
        @Expose
        private String deviceNumber;

        @SerializedName("NetworkId")
        @Expose
        private String networkId;

        @SerializedName("NodeId")
        @Expose
        private String nodeId;

        @SerializedName("EquipmentId")
        @Expose
        private String equipmentId;

        @SerializedName("NetworkType")
        @Expose
        private String networkType;

        @SerializedName("Group1")
        @Expose
        private String group1;

        @SerializedName("Group2")
        @Expose
        private String group2;

        @SerializedName("Group3")
        @Expose
        private String group3;

        @SerializedName("Group4")
        @Expose
        private String group4;

        @SerializedName("Group5")
        @Expose
        private String group5;

        @SerializedName("Group6")
        @Expose
        private String group6;

        @SerializedName("AmbientTemperature")
        @Expose
        private String ambientTemperature;

        @SerializedName("X")
        @Expose
        private String x;

        @SerializedName("Y")
        @Expose
        private String y;

        public String getDeviceNumber() {
            return deviceNumber;
        }

        public String getNetworkId() {
            return networkId;
        }

        public String getNodeId() {
            return nodeId;
        }

        public String getEquipmentId() {
            return equipmentId;
        }

        public String getNetworkType() {
            return networkType;
        }

        public String getGroup1() {
            return group1;
        }

        public String getGroup2() {
            return group2;
        }

        public String getGroup3() {
            return group3;
        }

        public String getGroup4() {
            return group4;
        }

        public String getGroup5() {
            return group5;
        }

        public String getGroup6() {
            return group6;
        }

        public String getAmbientTemperature() {
            return ambientTemperature;
        }

        public String getX() {
            return x;
        }

        public String getY() {
            return y;
        }
    }
}
