package com.kycaudit.batch.config;

import com.kycaudit.batch.service.BatchJobExecutionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;

public class KycAuditJobExecutionListener implements JobExecutionListener {
    
    private static final Logger logger = LoggerFactory.getLogger(KycAuditJobExecutionListener.class);
    
    private final BatchJobExecutionService batchJobExecutionService;

    public KycAuditJobExecutionListener(BatchJobExecutionService batchJobExecutionService) {
        this.batchJobExecutionService = batchJobExecutionService;
    }

    @Override
    public void beforeJob(JobExecution jobExecution) {
        logger.info("Starting KYC Audit Job: {} with execution id: {}", 
                   jobExecution.getJobInstance().getJobName(), 
                   jobExecution.getJobId());
        
        try {
            batchJobExecutionService.initializeJobExecution(jobExecution);
        } catch (Exception e) {
            logger.error("Failed to initialize job execution tracking", e);
        }
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        logger.info("Completed KYC Audit Job: {} with status: {}", 
                   jobExecution.getJobInstance().getJobName(), 
                   jobExecution.getStatus());
        
        logger.info("Job Statistics - Read: {}, Write: {}, Skip: {}, Commit: {}", 
                   jobExecution.getStepExecutions().stream().mapToLong(se -> se.getReadCount()).sum(),
                   jobExecution.getStepExecutions().stream().mapToLong(se -> se.getWriteCount()).sum(),
                   jobExecution.getStepExecutions().stream().mapToLong(se -> se.getSkipCount()).sum(),
                   jobExecution.getStepExecutions().stream().mapToLong(se -> se.getCommitCount()).sum());
        
        try {
            batchJobExecutionService.finalizeJobExecution(jobExecution);
        } catch (Exception e) {
            logger.error("Failed to finalize job execution tracking", e);
        }
    }
}