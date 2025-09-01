package com.kycaudit.service;

import com.kycaudit.job.ScheduledBatchJob;
import com.kycaudit.model.SchedulerConfig;
import com.kycaudit.repository.SchedulerConfigRepository;
import org.quartz.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class SchedulerService {
    
    private static final Logger logger = LoggerFactory.getLogger(SchedulerService.class);
    private static final String JOB_NAME = "ScheduledBatchJob";
    private static final String JOB_GROUP = "BatchProcessing";
    private static final String TRIGGER_NAME = "ScheduledBatchTrigger";
    private static final String TRIGGER_GROUP = "BatchProcessing";
    
    private final Scheduler scheduler;
    private final SchedulerConfigRepository schedulerConfigRepository;

    @Autowired
    public SchedulerService(Scheduler scheduler, SchedulerConfigRepository schedulerConfigRepository) {
        this.scheduler = scheduler;
        this.schedulerConfigRepository = schedulerConfigRepository;
    }

    public void updateSchedule(SchedulerConfig config) throws SchedulerException {
        schedulerConfigRepository.deleteAll();
        config.setUpdatedAt(LocalDateTime.now());
        schedulerConfigRepository.save(config);
        
        unscheduleJob();
        
        if (config.isEnabled() && config.getCronExpression() != null) {
            scheduleJob(config.getCronExpression());
        }
        
        logger.info("Scheduler configuration updated. Enabled: {}, Cron: {}", 
                   config.isEnabled(), config.getCronExpression());
    }

    public Optional<SchedulerConfig> getSchedulerConfig() {
        return schedulerConfigRepository.findAll().stream().findFirst();
    }

    private void scheduleJob(String cronExpression) throws SchedulerException {
        JobDetail jobDetail = JobBuilder.newJob(ScheduledBatchJob.class)
                .withIdentity(JOB_NAME, JOB_GROUP)
                .build();

        CronTrigger trigger = TriggerBuilder.newTrigger()
                .withIdentity(TRIGGER_NAME, TRIGGER_GROUP)
                .withSchedule(CronScheduleBuilder.cronSchedule(cronExpression))
                .build();

        scheduler.scheduleJob(jobDetail, trigger);
        logger.info("Scheduled job with cron expression: {}", cronExpression);
    }

    private void unscheduleJob() throws SchedulerException {
        TriggerKey triggerKey = TriggerKey.triggerKey(TRIGGER_NAME, TRIGGER_GROUP);
        if (scheduler.checkExists(triggerKey)) {
            scheduler.unscheduleJob(triggerKey);
            logger.info("Unscheduled existing job");
        }
    }

    public boolean isJobScheduled() throws SchedulerException {
        TriggerKey triggerKey = TriggerKey.triggerKey(TRIGGER_NAME, TRIGGER_GROUP);
        return scheduler.checkExists(triggerKey);
    }
}