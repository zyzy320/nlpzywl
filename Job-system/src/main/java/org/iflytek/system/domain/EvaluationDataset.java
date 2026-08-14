package org.iflytek.system.domain;

import java.util.Date;

public class EvaluationDataset {
    private Long id;
    private String datasetCode;
    private String datasetName;
    private String version;
    private String rawFileName;
    private String rawFilePath;
    private String rawFileHash;
    private String goldFileName;
    private String goldFilePath;
    private String goldFileHash;
    private Integer sampleCount;
    private Integer devCount;
    private Integer regressionCount;
    private Integer blindCount;
    private String status;
    private String validationResult;
    private String createBy;
    private Date createTime;
    private Date freezeTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getDatasetCode() { return datasetCode; }
    public void setDatasetCode(String datasetCode) { this.datasetCode = datasetCode; }
    public String getDatasetName() { return datasetName; }
    public void setDatasetName(String datasetName) { this.datasetName = datasetName; }
    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }
    public String getRawFileName() { return rawFileName; }
    public void setRawFileName(String rawFileName) { this.rawFileName = rawFileName; }
    public String getRawFilePath() { return rawFilePath; }
    public void setRawFilePath(String rawFilePath) { this.rawFilePath = rawFilePath; }
    public String getRawFileHash() { return rawFileHash; }
    public void setRawFileHash(String rawFileHash) { this.rawFileHash = rawFileHash; }
    public String getGoldFileName() { return goldFileName; }
    public void setGoldFileName(String goldFileName) { this.goldFileName = goldFileName; }
    public String getGoldFilePath() { return goldFilePath; }
    public void setGoldFilePath(String goldFilePath) { this.goldFilePath = goldFilePath; }
    public String getGoldFileHash() { return goldFileHash; }
    public void setGoldFileHash(String goldFileHash) { this.goldFileHash = goldFileHash; }
    public Integer getSampleCount() { return sampleCount; }
    public void setSampleCount(Integer sampleCount) { this.sampleCount = sampleCount; }
    public Integer getDevCount() { return devCount; }
    public void setDevCount(Integer devCount) { this.devCount = devCount; }
    public Integer getRegressionCount() { return regressionCount; }
    public void setRegressionCount(Integer regressionCount) { this.regressionCount = regressionCount; }
    public Integer getBlindCount() { return blindCount; }
    public void setBlindCount(Integer blindCount) { this.blindCount = blindCount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getValidationResult() { return validationResult; }
    public void setValidationResult(String validationResult) { this.validationResult = validationResult; }
    public String getCreateBy() { return createBy; }
    public void setCreateBy(String createBy) { this.createBy = createBy; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public Date getFreezeTime() { return freezeTime; }
    public void setFreezeTime(Date freezeTime) { this.freezeTime = freezeTime; }
}
