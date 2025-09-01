package com.kycaudit.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Document(collection = "scheduler_config")
public class SchedulerConfig {
    
    @Id
    private String id;
    private String cronExpression;
    private String scanDateRangeType;
    private Integer scanDaysBefore;
    private Double similarityThreshold;
    private String photoComparisonService;
    private boolean enabled;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public SchedulerConfig() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.enabled = true;
        this.similarityThreshold = 0.7;
        this.photoComparisonService = "aws";
        this.scanDateRangeType = "DAYS_BEFORE";
        this.scanDaysBefore = 7;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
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
    
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}