package com.kycaudit.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "batch_tasks")
public class BatchTask {
    
    @Id
    private String batchId;
    private String batchName;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private ScanDateRange scanDateRange;
    private BatchStatus status;
    private BatchConfiguration configuration;
    private BatchStatistics statistics;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static class ScanDateRange {
        private LocalDate startDate;
        private LocalDate endDate;

        public ScanDateRange() {}

        public ScanDateRange(LocalDate startDate, LocalDate endDate) {
            this.startDate = startDate;
            this.endDate = endDate;
        }

        public LocalDate getStartDate() { return startDate; }
        public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
        public LocalDate getEndDate() { return endDate; }
        public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    }

    public static class BatchConfiguration {
        private double similarityThreshold;
        private String photoComparisonService;

        public BatchConfiguration() {}

        public BatchConfiguration(double similarityThreshold, String photoComparisonService) {
            this.similarityThreshold = similarityThreshold;
            this.photoComparisonService = photoComparisonService;
        }

        public double getSimilarityThreshold() { return similarityThreshold; }
        public void setSimilarityThreshold(double similarityThreshold) { this.similarityThreshold = similarityThreshold; }
        public String getPhotoComparisonService() { return photoComparisonService; }
        public void setPhotoComparisonService(String photoComparisonService) { this.photoComparisonService = photoComparisonService; }
    }

    public static class BatchStatistics {
        private int totalKycChecked;
        private int suspiciousCount;
        private int processedCount;

        public BatchStatistics() {}

        public BatchStatistics(int totalKycChecked, int suspiciousCount, int processedCount) {
            this.totalKycChecked = totalKycChecked;
            this.suspiciousCount = suspiciousCount;
            this.processedCount = processedCount;
        }

        public int getTotalKycChecked() { return totalKycChecked; }
        public void setTotalKycChecked(int totalKycChecked) { this.totalKycChecked = totalKycChecked; }
        public int getSuspiciousCount() { return suspiciousCount; }
        public void setSuspiciousCount(int suspiciousCount) { this.suspiciousCount = suspiciousCount; }
        public int getProcessedCount() { return processedCount; }
        public void setProcessedCount(int processedCount) { this.processedCount = processedCount; }
    }

    public enum BatchStatus {
        PENDING, RUNNING, COMPLETED, FAILED
    }

    public BatchTask() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.status = BatchStatus.PENDING;
        this.statistics = new BatchStatistics();
    }

    public String getBatchId() { return batchId; }
    public void setBatchId(String batchId) { this.batchId = batchId; }
    
    public String getBatchName() { return batchName; }
    public void setBatchName(String batchName) { this.batchName = batchName; }
    
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    
    public ScanDateRange getScanDateRange() { return scanDateRange; }
    public void setScanDateRange(ScanDateRange scanDateRange) { this.scanDateRange = scanDateRange; }
    
    public BatchStatus getStatus() { return status; }
    public void setStatus(BatchStatus status) { 
        this.status = status; 
        this.updatedAt = LocalDateTime.now();
    }
    
    public BatchConfiguration getConfiguration() { return configuration; }
    public void setConfiguration(BatchConfiguration configuration) { this.configuration = configuration; }
    
    public BatchStatistics getStatistics() { return statistics; }
    public void setStatistics(BatchStatistics statistics) { this.statistics = statistics; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}