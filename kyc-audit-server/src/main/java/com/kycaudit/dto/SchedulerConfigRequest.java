package com.kycaudit.dto;

public class SchedulerConfigRequest {
    private String cronExpression;
    private String scanDateRangeType;
    private Integer scanDaysBefore;
    private Double similarityThreshold;
    private String photoComparisonService;
    private Boolean enabled;

    public SchedulerConfigRequest() {}

    public String getCronExpression() { return cronExpression; }
    public void setCronExpression(String cronExpression) { this.cronExpression = cronExpression; }
    
    public String getScanDateRangeType() { return scanDateRangeType; }
    public void setScanDateRangeType(String scanDateRangeType) { this.scanDateRangeType = scanDateRangeType; }
    
    public Integer getScanDaysBefore() { return scanDaysBefore; }
    public void setScanDaysBefore(Integer scanDaysBefore) { this.scanDaysBefore = scanDaysBefore; }
    
    public Double getSimilarityThreshold() { return similarityThreshold; }
    public void setSimilarityThreshold(Double similarityThreshold) { this.similarityThreshold = similarityThreshold; }
    
    public String getPhotoComparisonService() { return photoComparisonService; }
    public void setPhotoComparisonService(String photoComparisonService) { this.photoComparisonService = photoComparisonService; }
    
    public Boolean getEnabled() { return enabled; }
    public void setEnabled(Boolean enabled) { this.enabled = enabled; }
}