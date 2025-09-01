package com.kycaudit.batch.service;

import com.kycaudit.batch.model.BatchJobExecution;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class BatchJobExecutionService {
    
    private static final Logger logger = LoggerFactory.getLogger(BatchJobExecutionService.class);
    
    @Autowired
    private MongoTemplate mongoTemplate;
    
    @Autowired
    private BatchAuditResultService batchAuditResultService;

    public void initializeJobExecution(JobExecution jobExecution) {
        try {
            String batchJobId = extractBatchJobId(jobExecution);
            
            BatchJobExecution batchJobExec = new BatchJobExecution();
            batchJobExec.setBatchJobId(batchJobId);
            batchJobExec.setJobName(jobExecution.getJobInstance().getJobName());
            batchJobExec.setStartTime(LocalDateTime.now());
            batchJobExec.setStatus(BatchJobExecution.JobStatus.STARTED);
            
            // Extract job parameters
            Map<String, Object> jobParams = new HashMap<>();
            jobExecution.getJobParameters().getParameters().forEach((key, value) -> {
                if (value instanceof JobParameter) {
                    JobParameter<?> param = (JobParameter<?>) value;
                    jobParams.put(key, param.getValue());
                }
            });
            batchJobExec.setJobParameters(jobParams);
            
            // Set scan date range from parameters
            if (jobParams.containsKey("startDate")) {
                batchJobExec.setScanStartDate(LocalDate.parse(jobParams.get("startDate").toString()));
            }
            if (jobParams.containsKey("endDate")) {
                batchJobExec.setScanEndDate(LocalDate.parse(jobParams.get("endDate").toString()));
            }
            if (jobParams.containsKey("similarityThreshold")) {
                batchJobExec.setSimilarityThreshold(Double.parseDouble(jobParams.get("similarityThreshold").toString()));
            }
            if (jobParams.containsKey("photoComparisonService")) {
                batchJobExec.setPhotoComparisonService(jobParams.get("photoComparisonService").toString());
            }
            
            mongoTemplate.save(batchJobExec);
            
            // Store batchJobId in job execution context for use by steps
            jobExecution.getExecutionContext().putString("batchJobId", batchJobId);
            
            logger.info("Initialized batch job execution: {} for job: {}", 
                       batchJobId, jobExecution.getJobInstance().getJobName());
                       
        } catch (Exception e) {
            logger.error("Failed to initialize batch job execution", e);
        }
    }

    public void finalizeJobExecution(JobExecution jobExecution) {
        try {
            String batchJobId = extractBatchJobId(jobExecution);
            
            BatchJobExecution batchJobExec = mongoTemplate.findById(batchJobId, BatchJobExecution.class);
            if (batchJobExec == null) {
                logger.warn("Batch job execution not found: {}", batchJobId);
                return;
            }
            
            batchJobExec.setEndTime(LocalDateTime.now());
            
            // Update status based on job execution status
            switch (jobExecution.getStatus()) {
                case COMPLETED:
                    batchJobExec.setStatus(BatchJobExecution.JobStatus.COMPLETED);
                    break;
                case FAILED:
                    batchJobExec.setStatus(BatchJobExecution.JobStatus.FAILED);
                    batchJobExec.setErrorMessage(extractErrorMessage(jobExecution));
                    break;
                case STOPPED:
                    batchJobExec.setStatus(BatchJobExecution.JobStatus.STOPPED);
                    break;
                case ABANDONED:
                    batchJobExec.setStatus(BatchJobExecution.JobStatus.ABANDONED);
                    break;
                default:
                    batchJobExec.setStatus(BatchJobExecution.JobStatus.STOPPED);
            }
            
            // Update statistics
            updateJobStatistics(batchJobExec, jobExecution);
            
            mongoTemplate.save(batchJobExec);
            
            logger.info("Finalized batch job execution: {} with status: {}", 
                       batchJobId, batchJobExec.getStatus());
                       
        } catch (Exception e) {
            logger.error("Failed to finalize batch job execution", e);
        }
    }

    private void updateJobStatistics(BatchJobExecution batchJobExec, JobExecution jobExecution) {
        BatchJobExecution.BatchStatistics stats = batchJobExec.getStatistics();
        
        // Aggregate statistics from step executions
        long totalRead = jobExecution.getStepExecutions().stream()
                .mapToLong(se -> se.getReadCount()).sum();
        long totalWritten = jobExecution.getStepExecutions().stream()
                .mapToLong(se -> se.getWriteCount()).sum();
        long totalSkipped = jobExecution.getStepExecutions().stream()
                .mapToLong(se -> se.getSkipCount()).sum();
        
        stats.setTotalKycRecords(totalRead);
        stats.setProcessedRecords(totalWritten);
        stats.setSkippedRecords(totalSkipped);
        
        // Get suspicious count from audit results
        long suspiciousCount = batchAuditResultService.countSuspiciousResults(batchJobExec.getBatchJobId());
        stats.setSuspiciousRecords(suspiciousCount);
        
        // Calculate failed records
        long failedRecords = totalRead - totalWritten - totalSkipped;
        stats.setFailedRecords(Math.max(0, failedRecords));
        
        batchJobExec.setStatistics(stats);
    }

    private String extractBatchJobId(JobExecution jobExecution) {
        // Try to get from execution context first
        String batchJobId = jobExecution.getExecutionContext().getString("batchJobId");
        if (batchJobId != null) {
            return batchJobId;
        }
        
        // Try to get from job parameters
        Map<String, Object> jobParams = new HashMap<>();
        jobExecution.getJobParameters().getParameters().forEach((key, value) -> {
            if (value instanceof JobParameter) {
                JobParameter<?> param = (JobParameter<?>) value;
                jobParams.put(key, param.getValue());
            }
        });
        
        if (jobParams.containsKey("batchJobId")) {
            return jobParams.get("batchJobId").toString();
        }
        
        // Generate new one if not found
        return UUID.randomUUID().toString();
    }

    private String extractErrorMessage(JobExecution jobExecution) {
        StringBuilder errorMsg = new StringBuilder();
        
        jobExecution.getAllFailureExceptions().forEach(throwable -> {
            if (errorMsg.length() > 0) {
                errorMsg.append("; ");
            }
            errorMsg.append(throwable.getMessage());
        });
        
        return errorMsg.toString();
    }

    public BatchJobExecution getBatchJobExecution(String batchJobId) {
        try {
            return mongoTemplate.findById(batchJobId, BatchJobExecution.class);
        } catch (Exception e) {
            logger.error("Failed to retrieve batch job execution: {}", batchJobId, e);
            return null;
        }
    }

    public List<BatchJobExecution> getAllBatchJobExecutions() {
        try {
            return mongoTemplate.findAll(BatchJobExecution.class);
        } catch (Exception e) {
            logger.error("Failed to retrieve all batch job executions", e);
            return List.of();
        }
    }

    public void updateJobStatus(String batchJobId, BatchJobExecution.JobStatus status) {
        try {
            BatchJobExecution batchJobExec = mongoTemplate.findById(batchJobId, BatchJobExecution.class);
            if (batchJobExec != null) {
                batchJobExec.setStatus(status);
                mongoTemplate.save(batchJobExec);
                logger.info("Updated batch job status: {} -> {}", batchJobId, status);
            }
        } catch (Exception e) {
            logger.error("Failed to update batch job status for: {}", batchJobId, e);
        }
    }
}