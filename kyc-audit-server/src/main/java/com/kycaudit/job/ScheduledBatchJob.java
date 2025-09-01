package com.kycaudit.job;

import com.kycaudit.model.SchedulerConfig;
import com.kycaudit.repository.SchedulerConfigRepository;
import com.kycaudit.service.BatchProcessingService;
import org.quartz.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Optional;

@Component
public class ScheduledBatchJob implements Job {
    
    private static final Logger logger = LoggerFactory.getLogger(ScheduledBatchJob.class);
    
    @Autowired
    private BatchProcessingService batchProcessingService;
    
    @Autowired
    private SchedulerConfigRepository schedulerConfigRepository;

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        logger.info("Executing scheduled batch job");
        
        try {
            Optional<SchedulerConfig> configOpt = schedulerConfigRepository.findAll()
                    .stream()
                    .filter(SchedulerConfig::isEnabled)
                    .findFirst();
            
            if (configOpt.isEmpty()) {
                logger.warn("No enabled scheduler configuration found");
                return;
            }
            
            SchedulerConfig config = configOpt.get();
            
            LocalDate endDate = LocalDate.now().minusDays(1);
            LocalDate startDate = endDate.minusDays(config.getScanDaysBefore() != null ? config.getScanDaysBefore() : 7);
            
            String batchName = "Scheduled Batch - " + LocalDate.now();
            
            batchProcessingService.startBatchProcessing(
                    batchName,
                    startDate,
                    endDate,
                    config.getSimilarityThreshold(),
                    config.getPhotoComparisonService()
            );
            
            logger.info("Started scheduled batch processing: {}", batchName);
            
        } catch (Exception e) {
            logger.error("Failed to execute scheduled batch job", e);
            throw new JobExecutionException(e);
        }
    }
}