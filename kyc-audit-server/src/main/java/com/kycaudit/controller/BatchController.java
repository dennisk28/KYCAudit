package com.kycaudit.controller;

import com.kycaudit.dto.CreateBatchRequest;
import com.kycaudit.model.BatchTask;
import com.kycaudit.model.KycAuditResult;
import com.kycaudit.repository.BatchTaskRepository;
import com.kycaudit.repository.KycAuditResultRepository;
import com.kycaudit.service.BatchProcessingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/batch")
@CrossOrigin(origins = "*")
public class BatchController {
    
    private static final Logger logger = LoggerFactory.getLogger(BatchController.class);
    
    private final BatchTaskRepository batchTaskRepository;
    private final KycAuditResultRepository auditResultRepository;
    private final BatchProcessingService batchProcessingService;

    @Autowired
    public BatchController(BatchTaskRepository batchTaskRepository,
                          KycAuditResultRepository auditResultRepository,
                          BatchProcessingService batchProcessingService) {
        this.batchTaskRepository = batchTaskRepository;
        this.auditResultRepository = auditResultRepository;
        this.batchProcessingService = batchProcessingService;
    }

    @PostMapping("/create")
    public ResponseEntity<Map<String, String>> createBatch(@RequestBody CreateBatchRequest request) {
        try {
            double threshold = request.getSimilarityThreshold() != null ? request.getSimilarityThreshold() : 0.7;
            String service = request.getPhotoComparisonService() != null ? request.getPhotoComparisonService() : "aws";
            
            CompletableFuture<String> future = batchProcessingService.startBatchProcessing(
                    request.getBatchName(),
                    request.getStartDate(),
                    request.getEndDate(),
                    threshold,
                    service
            );
            
            String batchId = future.get();
            return ResponseEntity.ok(Map.of("batchId", batchId, "message", "Batch processing started"));
        } catch (Exception e) {
            logger.error("Failed to create batch", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to create batch: " + e.getMessage()));
        }
    }

    @GetMapping("/list")
    public ResponseEntity<Page<BatchTask>> listBatches(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        Pageable pageable = PageRequest.of(page, size);
        
        try {
            Page<BatchTask> batches;
            
            if (status != null && startDate != null && endDate != null) {
                BatchTask.BatchStatus batchStatus = BatchTask.BatchStatus.valueOf(status.toUpperCase());
                LocalDateTime startDateTime = startDate.atStartOfDay();
                LocalDateTime endDateTime = endDate.atTime(23, 59, 59);
                batches = batchTaskRepository.findByStatusAndCreatedAtBetween(batchStatus, startDateTime, endDateTime, pageable);
            } else if (startDate != null && endDate != null) {
                LocalDateTime startDateTime = startDate.atStartOfDay();
                LocalDateTime endDateTime = endDate.atTime(23, 59, 59);
                batches = batchTaskRepository.findByCreatedAtBetween(startDateTime, endDateTime, pageable);
            } else {
                batches = batchTaskRepository.findAllByOrderByCreatedAtDesc(pageable);
            }
            
            return ResponseEntity.ok(batches);
        } catch (Exception e) {
            logger.error("Failed to list batches", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<BatchTask> getBatch(@PathVariable String id) {
        Optional<BatchTask> batch = batchTaskRepository.findById(id);
        return batch.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<Map<String, String>> startBatch(@PathVariable String id) {
        try {
            Optional<BatchTask> batchOpt = batchTaskRepository.findById(id);
            if (batchOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            BatchTask batch = batchOpt.get();
            if (batch.getStatus() != BatchTask.BatchStatus.PENDING) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Batch is not in PENDING status"));
            }
            
            BatchTask.ScanDateRange dateRange = batch.getScanDateRange();
            BatchTask.BatchConfiguration config = batch.getConfiguration();
            
            CompletableFuture<String> future = batchProcessingService.startBatchProcessing(
                    batch.getBatchName(),
                    dateRange.getStartDate(),
                    dateRange.getEndDate(),
                    config.getSimilarityThreshold(),
                    config.getPhotoComparisonService()
            );
            
            return ResponseEntity.ok(Map.of("message", "Batch processing started"));
        } catch (Exception e) {
            logger.error("Failed to start batch", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to start batch: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}/results")
    public ResponseEntity<Page<KycAuditResult>> getBatchResults(
            @PathVariable String id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        Pageable pageable = PageRequest.of(page, size);
        
        try {
            Page<KycAuditResult> results;
            
            if (status != null && startDate != null && endDate != null) {
                KycAuditResult.AuditStatus auditStatus = KycAuditResult.AuditStatus.valueOf(status.toUpperCase());
                results = auditResultRepository.findByBatchIdAndStatus(id, auditStatus, pageable);
            } else if (startDate != null && endDate != null) {
                results = auditResultRepository.findByBatchIdAndApplicationDateBetween(id, startDate, endDate, pageable);
            } else {
                results = auditResultRepository.findByBatchIdOrderByApplicationDateDesc(id, pageable);
            }
            
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            logger.error("Failed to get batch results", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}