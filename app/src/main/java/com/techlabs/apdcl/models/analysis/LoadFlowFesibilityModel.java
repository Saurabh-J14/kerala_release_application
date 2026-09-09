package com.techlabs.apdcl.models.analysis;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

import javax.annotation.processing.Generated;

@Generated("jsonschema2pojo")
public class LoadFlowFesibilityModel {

    @SerializedName("success")
    @Expose
    private Boolean success;
    @SerializedName("state")
    @Expose
    private String state;
    @SerializedName("message")
    @Expose
    private String message;
    @SerializedName("result")
    @Expose
    private Result result;

    public Boolean getSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Result getResult() {
        return result;
    }

    public void setResult(Result result) {
        this.result = result;
    }

    public class Result {

        @SerializedName("success")
        @Expose
        private Boolean success;
        @SerializedName("message")
        @Expose
        private String message;
        @SerializedName("data")
        @Expose
        private Data data;
        @SerializedName("all_messages")
        @Expose
        private List<AllMessage> allMessages;
        @SerializedName("return_code")
        @Expose
        private Integer returnCode;

        public Boolean getSuccess() {
            return success;
        }

        public void setSuccess(Boolean success) {
            this.success = success;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public Data getData() {
            return data;
        }

        public void setData(Data data) {
            this.data = data;
        }

        public List<AllMessage> getAllMessages() {
            return allMessages;
        }

        public void setAllMessages(List<AllMessage> allMessages) {
            this.allMessages = allMessages;
        }

        public Integer getReturnCode() {
            return returnCode;
        }

        public void setReturnCode(Integer returnCode) {
            this.returnCode = returnCode;
        }

        public class Data {

            @SerializedName("overload")
            @Expose
            private List<Overload> overload;
            @SerializedName("overload_color")
            @Expose
            private String overloadColor;
            @SerializedName("undervoltage")
            @Expose
            private List<Undervoltage> undervoltage;
            @SerializedName("undervoltage_color")
            @Expose
            private String undervoltageColor;
            @SerializedName("overVoltage")
            @Expose
            private List<OverVoltage> overVoltage;
            @SerializedName("overVoltage_color")
            @Expose
            private String overVoltageColor;
            @SerializedName("DTGISID")
            @Expose
            private String dtgisid;
            @SerializedName("NodeID")
            @Expose
            private String nodeID;
            @SerializedName("VR")
            @Expose
            private String vr;
            @SerializedName("DTLoading")
            @Expose
            private String dTLoading;
            @SerializedName("Message")
            @Expose
            private List<Object> message;
            @SerializedName("Status")
            @Expose
            private String status;
            @SerializedName("Before_Percentage_VR")
            @Expose
            private String beforePercentageVR;
            @SerializedName("After_Percentage_VR")
            @Expose
            private String afterPercentageVR;
            @SerializedName("Before_DTLoading")
            @Expose
            private String beforeDTLoading;
            @SerializedName("After_DTLoading")
            @Expose
            private String afterDTLoading;
            @SerializedName("Feasibility")
            @Expose
            private String feasibility;

            public String getBeforePercentageVR() {
                return beforePercentageVR;
            }

            public void setBeforePercentageVR(String beforePercentageVR) {
                this.beforePercentageVR = beforePercentageVR;
            }

            public String getAfterPercentageVR() {
                return afterPercentageVR;
            }

            public void setAfterPercentageVR(String afterPercentageVR) {
                this.afterPercentageVR = afterPercentageVR;
            }

            public String getBeforeDTLoading() {
                return beforeDTLoading;
            }

            public void setBeforeDTLoading(String beforeDTLoading) {
                this.beforeDTLoading = beforeDTLoading;
            }

            public String getAfterDTLoading() {
                return afterDTLoading;
            }

            public void setAfterDTLoading(String afterDTLoading) {
                this.afterDTLoading = afterDTLoading;
            }

            public String getFeasibility() {
                return feasibility;
            }

            public void setFeasibility(String feasibility) {
                this.feasibility = feasibility;
            }

            public List<Overload> getOverload() {
                return overload;
            }

            public void setOverload(List<Overload> overload) {
                this.overload = overload;
            }

            public String getOverloadColor() {
                return overloadColor;
            }

            public void setOverloadColor(String overloadColor) {
                this.overloadColor = overloadColor;
            }

            public List<Undervoltage> getUndervoltage() {
                return undervoltage;
            }

            public void setUndervoltage(List<Undervoltage> undervoltage) {
                this.undervoltage = undervoltage;
            }

            public String getUndervoltageColor() {
                return undervoltageColor;
            }

            public void setUndervoltageColor(String undervoltageColor) {
                this.undervoltageColor = undervoltageColor;
            }

            public List<OverVoltage> getOverVoltage() {
                return overVoltage;
            }

            public void setOverVoltage(List<OverVoltage> overVoltage) {
                this.overVoltage = overVoltage;
            }

            public String getOverVoltageColor() {
                return overVoltageColor;
            }

            public void setOverVoltageColor(String overVoltageColor) {
                this.overVoltageColor = overVoltageColor;
            }

            public String getDtgisid() {
                return dtgisid;
            }

            public void setDtgisid(String dtgisid) {
                this.dtgisid = dtgisid;
            }

            public String getNodeID() {
                return nodeID;
            }

            public void setNodeID(String nodeID) {
                this.nodeID = nodeID;
            }

            public String getVr() {
                return vr;
            }

            public void setVr(String vr) {
                this.vr = vr;
            }

            public String getDTLoading() {
                return dTLoading;
            }

            public void setDTLoading(String dTLoading) {
                this.dTLoading = dTLoading;
            }

            public List<Object> getMessage() {
                return message;
            }

            public void setMessage(List<Object> message) {
                this.message = message;
            }

            public String getStatus() {
                return status;
            }

            public void setStatus(String status) {
                this.status = status;
            }

            public class Overload {

                @SerializedName("Type")
                @Expose
                private Integer type;
                @SerializedName("ID")
                @Expose
                private String id;
                @SerializedName("ItemType")
                @Expose
                private Integer itemType;

                public Integer getType() {
                    return type;
                }

                public void setType(Integer type) {
                    this.type = type;
                }

                public String getId() {
                    return id;
                }

                public void setId(String id) {
                    this.id = id;
                }

                public Integer getItemType() {
                    return itemType;
                }

                public void setItemType(Integer itemType) {
                    this.itemType = itemType;
                }

            }

            public class OverVoltage {

                @SerializedName("Type")
                @Expose
                private Integer type;
                @SerializedName("ID")
                @Expose
                private String id;
                @SerializedName("ItemType")
                @Expose
                private Integer itemType;

                public Integer getType() {
                    return type;
                }

                public void setType(Integer type) {
                    this.type = type;
                }

                public String getId() {
                    return id;
                }

                public void setId(String id) {
                    this.id = id;
                }

                public Integer getItemType() {
                    return itemType;
                }

                public void setItemType(Integer itemType) {
                    this.itemType = itemType;
                }

            }

            public class Undervoltage {

                @SerializedName("Type")
                @Expose
                private Integer type;
                @SerializedName("ID")
                @Expose
                private String id;
                @SerializedName("ItemType")
                @Expose
                private Integer itemType;

                public Integer getType() {
                    return type;
                }

                public void setType(Integer type) {
                    this.type = type;
                }

                public String getId() {
                    return id;
                }

                public void setId(String id) {
                    this.id = id;
                }

                public Integer getItemType() {
                    return itemType;
                }

                public void setItemType(Integer itemType) {
                    this.itemType = itemType;
                }

            }

        }

        public class AllMessage {

            @SerializedName("status")
            @Expose
            private String status;
            @SerializedName("message")
            @Expose
            private String message;

            public String getStatus() {
                return status;
            }

            public void setStatus(String status) {
                this.status = status;
            }

            public String getMessage() {
                return message;
            }

            public void setMessage(String message) {
                this.message = message;
            }

        }

    }

}


