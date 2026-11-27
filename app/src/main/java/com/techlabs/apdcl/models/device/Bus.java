package com.techlabs.apdcl.models.device;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

/**
 * Bus info from LayermodelInfo / SXST/SSXT_LayermodelInfo (DeviceType "Bus"):
 * { output: { NodeId, NetworkId, X1, Y1, X2, Y2, Width }, status }
 */
public class Bus {

    @SerializedName("output")
    @Expose
    private Output output;

    @SerializedName("status")
    @Expose
    private Integer status;

    public Output getOutput() {
        return output;
    }

    public Integer getStatus() {
        return status;
    }

    public static class Output {

        @SerializedName("NodeId")
        @Expose
        private String nodeId;

        @SerializedName("NetworkId")
        @Expose
        private String networkId;

        @SerializedName("X1")
        @Expose
        private Double x1;

        @SerializedName("Y1")
        @Expose
        private Double y1;

        @SerializedName("X2")
        @Expose
        private Double x2;

        @SerializedName("Y2")
        @Expose
        private Double y2;

        @SerializedName("Width")
        @Expose
        private Double width;

        public String getNodeId() {
            return nodeId;
        }

        public String getNetworkId() {
            return networkId;
        }

        public Double getX1() {
            return x1;
        }

        public Double getY1() {
            return y1;
        }

        public Double getX2() {
            return x2;
        }

        public Double getY2() {
            return y2;
        }

        public Double getWidth() {
            return width;
        }
    }
}
