package com.techlabs.apdcl.models;

import javax.annotation.processing.Generated;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

@Generated("jsonschema2pojo")
public class SXSTStausModel {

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
        @SerializedName("filename")
        @Expose
        private String filename;
        @SerializedName("file_path")
        @Expose
        private String filePath;
        @SerializedName("file_url")
        @Expose
        private String fileUrl;
        @SerializedName("size")
        @Expose
        private Integer size;
        @SerializedName("feeders")
        @Expose
        private List<String> feeders;
        @SerializedName("user_id")
        @Expose
        private String userId;
        @SerializedName("workid")
        @Expose
        private String workid;
        @SerializedName("file_slug")
        @Expose
        private String fileSlug;
        @SerializedName("process_status")
        @Expose
        private String processStatus;
        @SerializedName("generated_files")
        @Expose
        private List<String> generatedFiles;
        @SerializedName("extracted_data")
        @Expose
        private ExtractedData extractedData;
        @SerializedName("copied_from_production")
        @Expose
        private List<String> copiedFromProduction;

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

        public String getFilename() {
            return filename;
        }

        public void setFilename(String filename) {
            this.filename = filename;
        }

        public String getFilePath() {
            return filePath;
        }

        public void setFilePath(String filePath) {
            this.filePath = filePath;
        }

        public String getFileUrl() {
            return fileUrl;
        }

        public void setFileUrl(String fileUrl) {
            this.fileUrl = fileUrl;
        }

        public Integer getSize() {
            return size;
        }

        public void setSize(Integer size) {
            this.size = size;
        }

        public List<String> getFeeders() {
            return feeders;
        }

        public void setFeeders(List<String> feeders) {
            this.feeders = feeders;
        }

        public String getUserId() {
            return userId;
        }

        public void setUserId(String userId) {
            this.userId = userId;
        }

        public String getWorkid() {
            return workid;
        }

        public void setWorkid(String workid) {
            this.workid = workid;
        }

        public String getFileSlug() {
            return fileSlug;
        }

        public void setFileSlug(String fileSlug) {
            this.fileSlug = fileSlug;
        }

        public String getProcessStatus() {
            return processStatus;
        }

        public void setProcessStatus(String processStatus) {
            this.processStatus = processStatus;
        }

        public List<String> getGeneratedFiles() {
            return generatedFiles;
        }

        public void setGeneratedFiles(List<String> generatedFiles) {
            this.generatedFiles = generatedFiles;
        }

        public ExtractedData getExtractedData() {
            return extractedData;
        }

        public void setExtractedData(ExtractedData extractedData) {
            this.extractedData = extractedData;
        }

        public List<String> getCopiedFromProduction() {
            return copiedFromProduction;
        }

        public void setCopiedFromProduction(List<String> copiedFromProduction) {
            this.copiedFromProduction = copiedFromProduction;
        }

        public class ExtractedData {

            @SerializedName("Networks")
            @Expose
            private Integer networks;
            @SerializedName("Sources")
            @Expose
            private Integer sources;
            @SerializedName("Sections")
            @Expose
            private Integer sections;
            @SerializedName("SectionDevices")
            @Expose
            private Integer sectionDevices;
            @SerializedName("Nodes")
            @Expose
            private Integer nodes;
            @SerializedName("IntermediateNodes")
            @Expose
            private Integer intermediateNodes;
            @SerializedName("UndergroundLines")
            @Expose
            private Integer undergroundLines;
            @SerializedName("OverheadLines")
            @Expose
            private Integer overheadLines;
            @SerializedName("OverheadLineUnbalanced")
            @Expose
            private Integer overheadLineUnbalanced;
            @SerializedName("Transformers")
            @Expose
            private Integer transformers;
            @SerializedName("Switches")
            @Expose
            private Integer switches;
            @SerializedName("Breakers")
            @Expose
            private Integer breakers;
            @SerializedName("Fuses")
            @Expose
            private Integer fuses;
            @SerializedName("Loads")
            @Expose
            private Integer loads;
            @SerializedName("BESS")
            @Expose
            private Integer bess;
            @SerializedName("PV")
            @Expose
            private Integer pv;
            @SerializedName("Reclosers")
            @Expose
            private Integer reclosers;
            @SerializedName("ShuntReactors")
            @Expose
            private Integer shuntReactors;
            @SerializedName("ShuntCapacitor")
            @Expose
            private Integer shuntCapacitor;
            @SerializedName("BusDisplay")
            @Expose
            private Integer busDisplay;
            @SerializedName("WECS")
            @Expose
            private Integer wecs;

            public Integer getNetworks() {
                return networks;
            }

            public void setNetworks(Integer networks) {
                this.networks = networks;
            }

            public Integer getSources() {
                return sources;
            }

            public void setSources(Integer sources) {
                this.sources = sources;
            }

            public Integer getSections() {
                return sections;
            }

            public void setSections(Integer sections) {
                this.sections = sections;
            }

            public Integer getSectionDevices() {
                return sectionDevices;
            }

            public void setSectionDevices(Integer sectionDevices) {
                this.sectionDevices = sectionDevices;
            }

            public Integer getNodes() {
                return nodes;
            }

            public void setNodes(Integer nodes) {
                this.nodes = nodes;
            }

            public Integer getIntermediateNodes() {
                return intermediateNodes;
            }

            public void setIntermediateNodes(Integer intermediateNodes) {
                this.intermediateNodes = intermediateNodes;
            }

            public Integer getUndergroundLines() {
                return undergroundLines;
            }

            public void setUndergroundLines(Integer undergroundLines) {
                this.undergroundLines = undergroundLines;
            }

            public Integer getOverheadLines() {
                return overheadLines;
            }

            public void setOverheadLines(Integer overheadLines) {
                this.overheadLines = overheadLines;
            }

            public Integer getOverheadLineUnbalanced() {
                return overheadLineUnbalanced;
            }

            public void setOverheadLineUnbalanced(Integer overheadLineUnbalanced) {
                this.overheadLineUnbalanced = overheadLineUnbalanced;
            }

            public Integer getTransformers() {
                return transformers;
            }

            public void setTransformers(Integer transformers) {
                this.transformers = transformers;
            }

            public Integer getSwitches() {
                return switches;
            }

            public void setSwitches(Integer switches) {
                this.switches = switches;
            }

            public Integer getBreakers() {
                return breakers;
            }

            public void setBreakers(Integer breakers) {
                this.breakers = breakers;
            }

            public Integer getFuses() {
                return fuses;
            }

            public void setFuses(Integer fuses) {
                this.fuses = fuses;
            }

            public Integer getLoads() {
                return loads;
            }

            public void setLoads(Integer loads) {
                this.loads = loads;
            }

            public Integer getBess() {
                return bess;
            }

            public void setBess(Integer bess) {
                this.bess = bess;
            }

            public Integer getPv() {
                return pv;
            }

            public void setPv(Integer pv) {
                this.pv = pv;
            }

            public Integer getReclosers() {
                return reclosers;
            }

            public void setReclosers(Integer reclosers) {
                this.reclosers = reclosers;
            }

            public Integer getShuntReactors() {
                return shuntReactors;
            }

            public void setShuntReactors(Integer shuntReactors) {
                this.shuntReactors = shuntReactors;
            }

            public Integer getShuntCapacitor() {
                return shuntCapacitor;
            }

            public void setShuntCapacitor(Integer shuntCapacitor) {
                this.shuntCapacitor = shuntCapacitor;
            }

            public Integer getBusDisplay() {
                return busDisplay;
            }

            public void setBusDisplay(Integer busDisplay) {
                this.busDisplay = busDisplay;
            }

            public Integer getWecs() {
                return wecs;
            }

            public void setWecs(Integer wecs) {
                this.wecs = wecs;
            }

        }

    }

}

