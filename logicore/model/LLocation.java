package com.logicore.model;

public class LLocation {
    private int locId;
    private String locCode;
    private String locUnitType;
    private String locType;
    private Integer lLed;

    public LLocation() {
    }

    public LLocation(int locId) {
        this.locId = locId;
    }

    public LLocation(int locId, String locCode, String locUnitType, String locType) {
        this.locId = locId;
        this.locCode = locCode;
        this.locUnitType = locUnitType;
        this.locType = locType;
    }

    public LLocation(int locId, String locCode, String locUnitType, String locType, Integer lLed) {
        this.locId = locId;
        this.locCode = locCode;
        this.locUnitType = locUnitType;
        this.locType = locType;
        this.lLed = lLed;
    }

    public int getLocId() {
        return locId;
    }

    public void setLocId(int locId) {
        this.locId = locId;
    }

    public String getLocCode() {
        return locCode;
    }

    public void setLocCode(String locCode) {
        this.locCode = locCode;
    }

    public String getLocUnitType() {
        return locUnitType;
    }

    public void setLocUnitType(String locUnitType) {
        this.locUnitType = locUnitType;
    }

    public String getLocType() {
        return locType;
    }

    public void setLocType(String locType) {
        this.locType = locType;
    }

    public Integer getLLed() {
        return lLed;
    }

    public void setLLed(Integer lLed) {
        this.lLed = lLed;
    }

    @Override
    public String toString() {
        return "LLocation{locId=" + locId
                + ", locCode='" + locCode + "'"
                + ", locUnitType='" + locUnitType + "'"
                + ", locType='" + locType + "'"
                + ", lLed=" + lLed + "}";
    }
}