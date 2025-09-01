package com.kycaudit.batch.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

@Document(collection = "batch_job_executions")
public class BatchJobExecution {
    
    @Id
    private String batchJobId;
    private String jobName;
    private LocalDate scanStartDate;
    private LocalDate scanEndDate;
    private double similarityThreshold;
    private String photoComparisonService;
    private JobStatus status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private BatchStatistics statistics;
    private Map<String, Object> jobParameters;
    private String errorMessage;

    public static class BatchStatistics {
        private long totalKycRecords;
        private long processedRecords;
        private long suspiciousRecords;
        private long failedRecords;
        private long skippedRecords;

        public BatchStatistics() {}

        public long getTotalKycRecords() { return totalKycRecords; }
        public void setTotalKycRecords(long totalKycRecords) { this.totalKycRecords = totalKycRecords; }
        
        public long getProcessedRecords() { return processedRecords; }
        public void setProcessedRecords(long processedRecords) { this.processedRecords = processedRecords; }
        
        public long getSuspiciousRecords() { return suspiciousRecords; }
        public void setSuspiciousRecords(long suspiciousRecords) { this.suspiciousRecords = suspiciousRecords; }
        
        public long getFailedRecords() { return failedRecords; }
        public void setFailedRecords(long failedRecords) { this.failedRecords = failedRecords; }
        
        public long getSkippedRecords() { return skippedRecords; }
        public void setSkippedRecords(long skippedRecords) { this.skippedRecords = skippedRecords; }
    }

    public enum JobStatus {
        STARTING, STARTED, STOPPING, STOPPED, FAILED, COMPLETED, ABANDONED
    }

    public BatchJobExecution() {
        this.statistics = new BatchStatistics();
        this.status = JobStatus.STARTING;
    }

    public String getBatchJobId() { return batchJobId; }
    public void setBatchJobId(String batchJobId) { this.batchJobId = batchJobId; }
    
    public String getJobName() { return jobName; }
    public void setJobName(String jobName) { this.jobName = jobName; }
    
    public LocalDate getScanStartDate() { return scanStartDate; }
    public void setScanStartDate(LocalDate scanStartDate) { this.scanStartDate = scanStartDate; }
    
    public LocalDate getScanEndDate() { return scanEndDate; }
    public void setScanEndDate(LocalDate scanEndDate) { this.scanEndDate = scanEndDate; }
    
    public double getSimilarityThreshold() { return similarityThreshold; }
    public void setSimilarityThreshold(double similarityThreshold) { this.similarityThreshold = similarityThreshold; }
    
    public String getPhotoComparisonService() { return photoComparisonService; }
    public void setPhotoComparisonService(String photoComparisonService) { this.photoComparisonService = photoComparisonService; }
    
    public JobStatus getStatus() { return status; }
    public void setStatus(JobStatus status) { this.status = status; }
    
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    
    public BatchStatistics getStatistics() { return statistics; }
    public void setStatistics(BatchStatistics statistics) { this.statistics = statistics; }
    
    public Map<String, Object> getJobParameters() { return jobParameters; }
    public void setJobParameters(Map<String, Object> jobParameters) { this.jobParameters = jobParameters; }
    
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
}