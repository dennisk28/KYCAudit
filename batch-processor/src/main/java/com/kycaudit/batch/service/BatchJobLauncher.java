package com.kycaudit.batch.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class BatchJobLauncher {
    
    private static final Logger logger = LoggerFactory.getLogger(BatchJobLauncher.class);
    
    @Autowired
    private JobLauncher jobLauncher;
    
    @Autowired
    private Job kycAuditJob;

    public String launchKycAuditJob(LocalDate startDate, LocalDate endDate, 
                                   double similarityThreshold, String photoComparisonService) {
        try {
            String batchJobId = UUID.randomUUID().toString();
            
            JobParameters jobParameters = new JobParametersBuilder()
                    .addString("batchJobId", batchJobId)
                    .addString("startDate", startDate.toString())
                    .addString("endDate", endDate.toString())
                    .addDouble("similarityThreshold", similarityThreshold)
                    .addString("photoComparisonService", photoComparisonService)
                    .addString("timestamp", LocalDateTime.now().toString())
                    .toJobParameters();
            
            logger.info("Launching KYC Audit Job - BatchJobId: {}, DateRange: {} to {}, Threshold: {}, Service: {}", 
                       batchJobId, startDate, endDate, similarityThreshold, photoComparisonService);
            
            JobExecution jobExecution = jobLauncher.run(kycAuditJob, jobParameters);
            
            logger.info("KYC Audit Job launched successfully - JobExecutionId: {}, BatchJobId: {}", 
                       jobExecution.getId(), batchJobId);
            
            return batchJobId;
            
        } catch (Exception e) {
            logger.error("Failed to launch KYC Audit Job", e);
            throw new RuntimeException("Failed to launch batch job", e);
        }
    }

    public String launchKycAuditJobWithDefaults() {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(7);
        
        return launchKycAuditJob(startDate, endDate, 0.7, "aws");
    }
}