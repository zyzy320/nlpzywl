package org.iflytek.system.domain.vo;

public class PositionYearOverviewVO {

    private String positionName;
    private String standardPositionName;
    private Integer year;
    private Integer sampleCount;

    public String getPositionName() { return positionName; }
    public void setPositionName(String positionName) { this.positionName = positionName; }
    public String getStandardPositionName() { return standardPositionName; }
    public void setStandardPositionName(String standardPositionName) { this.standardPositionName = standardPositionName; }
    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }
    public Integer getSampleCount() { return sampleCount; }
    public void setSampleCount(Integer sampleCount) { this.sampleCount = sampleCount; }
}
