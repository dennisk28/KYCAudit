package com.kycaudit.controller;

import com.kycaudit.dto.SchedulerConfigRequest;
import com.kycaudit.model.SchedulerConfig;
import com.kycaudit.service.SchedulerService;
import org.quartz.SchedulerException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/schedule")
@CrossOrigin(origins = "*")
public class ScheduleController {
    
    private static final Logger logger = LoggerFactory.getLogger(ScheduleController.class);
    
    private final SchedulerService schedulerService;

    @Autowired
    public ScheduleController(SchedulerService schedulerService) {
        this.schedulerService = schedulerService;
    }

    @PostMapping("/config")
    public ResponseEntity<Map<String, String>> updateSchedulerConfig(@RequestBody SchedulerConfigRequest request) {
        try {
            SchedulerConfig config = new SchedulerConfig();
            config.setCronExpression(request.getCronExpression());
            config.setScanDateRangeType(request.getScanDateRangeType());
            config.setScanDaysBefore(request.getScanDaysBefore());
            config.setSimilarityThreshold(request.getSimilarityThreshold());
            config.setPhotoComparisonService(request.getPhotoComparisonService());
            config.setEnabled(request.getEnabled() != null ? request.getEnabled() : true);
            
            schedulerService.updateSchedule(config);
            
            return ResponseEntity.ok(Map.of("message", "Scheduler configuration updated successfully"));
        } catch (SchedulerException e) {
            logger.error("Failed to update scheduler configuration", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to update scheduler: " + e.getMessage()));
        }
    }

    @GetMapping("/config")
    public ResponseEntity<SchedulerConfig> getSchedulerConfig() {
        Optional<SchedulerConfig> config = schedulerService.getSchedulerConfig();
        return config.map(ResponseEntity::ok)
                .orElse(ResponseEntity.ok(new SchedulerConfig()));
    }
}