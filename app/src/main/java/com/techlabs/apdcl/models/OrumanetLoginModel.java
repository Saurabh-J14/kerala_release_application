package com.techlabs.apdcl.models;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import javax.annotation.processing.Generated;

@Generated("jsonschema2pojo")
public class OrumanetLoginModel {

    @SerializedName("status")
    @Expose
    private Integer status;
    @SerializedName("msg")
    @Expose
    private String msg;
    @SerializedName("access")
    @Expose
    private String access;
    @SerializedName("refresh")
    @Expose
    private String refresh;
    @SerializedName("application_id")
    @Expose
    private String applicationId;
    @SerializedName("feeder_id")
    @Expose
    private String feederId;
    @SerializedName("dtr_id")
    @Expose
    private String dtrId;
    @SerializedName("pole_no")
    @Expose
    private String poleNo;
    @SerializedName("location_x")
    @Expose
    private Float locationX;
    @SerializedName("location_y")
    @Expose
    private Float locationY;
    @SerializedName("consumer_demand")
    @Expose
    private Float consumerDemand;
    @SerializedName("employee")
    @Expose
    private Employee employee;

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public String getAccess() {
        return access;
    }

    public void setAccess(String access) {
        this.access = access;
    }

    public String getRefresh() {
        return refresh;
    }

    public void setRefresh(String refresh) {
        this.refresh = refresh;
    }

    public String getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(String applicationId) {
        this.applicationId = applicationId;
    }

    public String getFeederId() {
        return feederId;
    }

    public void setFeederId(String feederId) {
        this.feederId = feederId;
    }

    public String getDtrId() {
        return dtrId;
    }

    public void setDtrId(String dtrId) {
        this.dtrId = dtrId;
    }

    public String getPoleNo() {
        return poleNo;
    }

    public void setPoleNo(String poleNo) {
        this.poleNo = poleNo;
    }

    public Float getLocationX() {
        return locationX;
    }

    public void setLocationX(Float locationX) {
        this.locationX = locationX;
    }

    public Float getLocationY() {
        return locationY;
    }

    public void setLocationY(Float locationY) {
        this.locationY = locationY;
    }

    public Float getConsumerDemand() {
        return consumerDemand;
    }

    public void setConsumerDemand(Float consumerDemand) {
        this.consumerDemand = consumerDemand;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public class Employee {

        @SerializedName("employee_code")
        @Expose
        private String employeeCode;
        @SerializedName("employee_name")
        @Expose
        private String employeeName;
        @SerializedName("mail")
        @Expose
        private String mail;
        @SerializedName("mobile")
        @Expose
        private String mobile;
        @SerializedName("office_name")
        @Expose
        private String officeName;
        @SerializedName("designation")
        @Expose
        private String designation;
        @SerializedName("position")
        @Expose
        private String position;

        public String getEmployeeCode() {
            return employeeCode;
        }

        public void setEmployeeCode(String employeeCode) {
            this.employeeCode = employeeCode;
        }

        public String getEmployeeName() {
            return employeeName;
        }

        public void setEmployeeName(String employeeName) {
            this.employeeName = employeeName;
        }

        public String getMail() {
            return mail;
        }

        public void setMail(String mail) {
            this.mail = mail;
        }

        public String getMobile() {
            return mobile;
        }

        public void setMobile(String mobile) {
            this.mobile = mobile;
        }

        public String getOfficeName() {
            return officeName;
        }

        public void setOfficeName(String officeName) {
            this.officeName = officeName;
        }

        public String getDesignation() {
            return designation;
        }

        public void setDesignation(String designation) {
            this.designation = designation;
        }

        public String getPosition() {
            return position;
        }

        public void setPosition(String position) {
            this.position = position;
        }

    }

}

