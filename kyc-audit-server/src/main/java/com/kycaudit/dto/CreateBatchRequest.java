package com.kycaudit.dto;

import java.time.LocalDate;

public class CreateBatchRequest {
    private String batchName;
    private LocalDate startDate;
    private LocalDate endDate;
    private Double similarityThreshold;
    private String photoComparisonService;

    public CreateBatchRequest() {}

    public String getBatchName() { return batchName; }
    public void setBatchName(String batchName) { this.batchName = batchName; }
    
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    
    public Double getSimilarityThreshold() { return similarityThreshold; }
    public void setSimilarityThreshold(Double similarityThreshold) { this.similarityThreshold = similarityThreshold; }
    
    public String getPhotoComparisonService() { return photoComparisonService; }
    public void setPhotoComparisonService(String photoComparisonService) { this.photoComparisonService = photoComparisonService; }
}