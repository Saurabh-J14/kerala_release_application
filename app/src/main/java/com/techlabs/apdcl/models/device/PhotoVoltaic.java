package com.techlabs.apdcl.models.device;

import com.google.gson.annotations.SerializedName;

public class PhotoVoltaic {

    @SerializedName("output")
    private Output output;

    public Output getOutput() {
        return output;
    }

    public static class Output {

        @SerializedName("DeviceNumber")
        private String deviceNumber;

        @SerializedName(value = "Networkid", alternate = {"NetworkId"})
        private String networkId;

        @SerializedName(value = "EquipmentId", alternate = {"EquipmentID"})
        private String equipmentId;

        @SerializedName("Phase")
        private Integer phase;

        @SerializedName("Status")
        private Integer status;

        @SerializedName("ConnectionStatus")
        private String connectionStatus;

        @SerializedName("ConnectionConfiguration")
        private String connectionConfiguration;

        @SerializedName(value = "Ctconnection", alternate = {"CTConnection"})
        private Integer ctconnection;

        @SerializedName(value = "Useactivepowercontrols", alternate = {"UseActivePowerControls"})
        private Integer useactivepowercontrols;

        @SerializedName("Symbolsize")
        private Double symbolsize;

        @SerializedName(value = "Devicetype", alternate = {"DeviceType"})
        private Integer devicetype;

        @SerializedName("SectionId")
        private String sectionId;

        @SerializedName("Location")
        private Integer location;

        @SerializedName("Capacity")
        private Double capacity;

        @SerializedName("ActivePower")
        private Double activePower;

        @SerializedName("ReactivePower")
        private Double reactivePower;

        @SerializedName("ConvDevicetype")
        private Integer convDevicetype;

        @SerializedName("Acdcconverterid")
        private String acdcconverterid;

        @SerializedName("Model")
        private String model;

        @SerializedName("Internalcouplingelement")
        private Integer internalcouplingelement;

        @SerializedName("Modelcontrol")
        private Integer modelcontrol;

        @SerializedName("Usedccapacitor")
        private Integer usedccapacitor;

        @SerializedName(value = "Fromnodeid", alternate = {"FromNodeId"})
        private String fromnodeid;

        @SerializedName(value = "FromnodeX", alternate = {"FromNode_X"})
        private Double fromnodeX;

        @SerializedName(value = "FromnodeY", alternate = {"FromNode_Y"})
        private Double fromnodeY;

        @SerializedName(value = "Tonodeid", alternate = {"ToNodeId"})
        private String tonodeid;

        @SerializedName(value = "TonodeX", alternate = {"ToNode_X"})
        private Double tonodeX;

        @SerializedName(value = "TonodeY", alternate = {"ToNode_Y"})
        private Double tonodeY;

        @SerializedName(value = "DevicetypeLine", alternate = {"DeviceTypeLine"})
        private Integer devicetypeLine;

        @SerializedName(value = "DevicenumberLine", alternate = {"LineDeviceNumber"})
        private String devicenumberLine;

        public String getDeviceNumber() {
            return deviceNumber;
        }

        public String getNetworkId() {
            return networkId;
        }

        public String getEquipmentId() {
            return equipmentId;
        }

        public Integer getPhase() {
            return phase;
        }

        public Integer getStatus() {
            return status;
        }

        public String getConnectionStatus() {
            return connectionStatus;
        }

        public String getConnectionConfiguration() {
            return connectionConfiguration;
        }

        public Integer getCtconnection() {
            return ctconnection;
        }

        public Integer getUseactivepowercontrols() {
            return useactivepowercontrols;
        }

        public Double getSymbolsize() {
            return symbolsize;
        }

        public Integer getDevicetype() {
            return devicetype;
        }

        public String getSectionId() {
            return sectionId;
        }

        public Integer getLocation() {
            return location;
        }

        public Double getCapacity() {
            return capacity;
        }

        public Double getActivePower() {
            return activePower;
        }

        public Double getReactivePower() {
            return reactivePower;
        }

        public Integer getConvDevicetype() {
            return convDevicetype;
        }

        public String getAcdcconverterid() {
            return acdcconverterid;
        }

        public String getModel() {
            return model;
        }

        public Integer getInternalcouplingelement() {
            return internalcouplingelement;
        }

        public Integer getModelcontrol() {
            return modelcontrol;
        }

        public Integer getUsedccapacitor() {
            return usedccapacitor;
        }

        public String getFromnodeid() {
            return fromnodeid;
        }

        public Double getFromnodeX() {
            return fromnodeX;
        }

        public Double getFromnodeY() {
            return fromnodeY;
        }

        public String getTonodeid() {
            return tonodeid;
        }

        public Double getTonodeX() {
            return tonodeX;
        }

        public Double getTonodeY() {
            return tonodeY;
        }

        public Integer getDevicetypeLine() {
            return devicetypeLine;
        }

        public String getDevicenumberLine() {
            return devicenumberLine;
        }
    }
}
