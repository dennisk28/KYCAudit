package com.kycaudit.service;

import com.kycaudit.model.*;
import com.kycaudit.repository.BatchTaskRepository;
import com.kycaudit.repository.KycAuditResultRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
public class BatchProcessingService {
    
    private static final Logger logger = LoggerFactory.getLogger(BatchProcessingService.class);
    
    private final BatchTaskRepository batchTaskRepository;
    private final KycAuditResultRepository auditResultRepository;
    private final ExternalKycService externalKycService;
    private final PhotoComparisonServiceFactory photoComparisonServiceFactory;
    
    @Value("${batch.processing.default.page.size:100}")
    private int defaultPageSize;

    @Autowired
    public BatchProcessingService(BatchTaskRepository batchTaskRepository,
                                KycAuditResultRepository auditResultRepository,
                                ExternalKycService externalKycService,
                                PhotoComparisonServiceFactory photoComparisonServiceFactory) {
        this.batchTaskRepository = batchTaskRepository;
        this.auditResultRepository = auditResultRepository;
        this.externalKycService = externalKycService;
        this.photoComparisonServiceFactory = photoComparisonServiceFactory;
    }

    @Async
    public CompletableFuture<String> startBatchProcessing(String batchName, LocalDate startDate, LocalDate endDate, 
                                                         double similarityThreshold, String photoComparisonService) {
        String batchId = UUID.randomUUID().toString();
        
        BatchTask batchTask = new BatchTask();
        batchTask.setBatchId(batchId);
        batchTask.setBatchName(batchName);
        batchTask.setScanDateRange(new BatchTask.ScanDateRange(startDate, endDate));
        batchTask.setConfiguration(new BatchTask.BatchConfiguration(similarityThreshold, photoComparisonService));
        batchTask.setStatus(BatchTask.BatchStatus.RUNNING);
        batchTask.setStartTime(LocalDateTime.now());
        
        batchTaskRepository.save(batchTask);
        
        try {
            logger.info("Starting batch processing for batch: {} ({})", batchName, batchId);
            
            List<KycRequest> kycRequests = externalKycService.getKycRequestsByDateRange(startDate, endDate);
            logger.info("Found {} KYC requests in date range", kycRequests.size());
            
            batchTask.getStatistics().setTotalKycChecked(kycRequests.size());
            batchTaskRepository.save(batchTask);
            
            PhotoComparisonService comparisonService = photoComparisonServiceFactory.getService(photoComparisonService);
            int processedCount = 0;
            int suspiciousCount = 0;
            
            for (KycRequest kycRequest : kycRequests) {
                try {
                    KycAuditResult auditResult = processKycRequest(batchId, kycRequest, comparisonService, similarityThreshold);
                    auditResultRepository.save(auditResult);
                    
                    if (auditResult.getStatus() == KycAuditResult.AuditStatus.SUSPICIOUS) {
                        suspiciousCount++;
                    }
                    processedCount++;
                    
                    if (processedCount % 10 == 0) {
                        batchTask.getStatistics().setProcessedCount(processedCount);
                        batchTask.getStatistics().setSuspiciousCount(suspiciousCount);
                        batchTaskRepository.save(batchTask);
                        logger.info("Processed {}/{} KYC requests", processedCount, kycRequests.size());
                    }
                    
                } catch (Exception e) {
                    logger.error("Failed to process KYC request {}: {}", kycRequest.getKycId(), e.getMessage());
                }
            }
            
            batchTask.setStatus(BatchTask.BatchStatus.COMPLETED);
            batchTask.setEndTime(LocalDateTime.now());
            batchTask.getStatistics().setProcessedCount(processedCount);
            batchTask.getStatistics().setSuspiciousCount(suspiciousCount);
            batchTaskRepository.save(batchTask);
            
            logger.info("Completed batch processing for batch: {} ({}). Processed: {}, Suspicious: {}", 
                       batchName, batchId, processedCount, suspiciousCount);
                       
        } catch (Exception e) {
            logger.error("Batch processing failed for batch: {} ({})", batchName, batchId, e);
            batchTask.setStatus(BatchTask.BatchStatus.FAILED);
            batchTask.setEndTime(LocalDateTime.now());
            batchTaskRepository.save(batchTask);
        }
        
        return CompletableFuture.completedFuture(batchId);
    }

    private KycAuditResult processKycRequest(String batchId, KycRequest kycRequest, 
                                           PhotoComparisonService comparisonService, 
                                           double similarityThreshold) {
        KycAuditResult auditResult = new KycAuditResult();
        auditResult.setAuditId(UUID.randomUUID().toString());
        auditResult.setBatchId(batchId);
        auditResult.setKycId(kycRequest.getKycId());
        auditResult.setApplicantName(kycRequest.getApplicantName());
        auditResult.setApplicationDate(kycRequest.getApplicationDate());
        auditResult.setCurrentPhotos(kycRequest.getPhotos());
        
        List<KycRequest> historicalRequests = externalKycService.getHistoricalKycRequestsByApplicant(
                kycRequest.getApplicantName(), 
                kycRequest.getBirthDate(), 
                kycRequest.getApplicationDate()
        );
        
        List<KycAuditResult.HistoricalComparison> comparisons = new ArrayList<>();
        boolean hasSuspiciousComparison = false;
        
        for (KycRequest historicalRequest : historicalRequests) {
            KycAuditResult.HistoricalComparison comparison = new KycAuditResult.HistoricalComparison();
            comparison.setHistoricalKycId(historicalRequest.getKycId());
            comparison.setHistoricalDate(historicalRequest.getApplicationDate());
            comparison.setHistoricalPhotos(historicalRequest.getPhotos());
            
            List<KycAuditResult.SimilarityResult> similarities = comparePhotos(
                    kycRequest.getPhotos(), 
                    historicalRequest.getPhotos(), 
                    comparisonService
            );
            
            comparison.setSimilarities(similarities);
            comparisons.add(comparison);
            
            boolean hasLowSimilarity = similarities.stream()
                    .anyMatch(s -> s.getSimilarityScore() < similarityThreshold);
            
            if (hasLowSimilarity) {
                hasSuspiciousComparison = true;
            }
        }
        
        auditResult.setHistoricalComparisons(comparisons);
        auditResult.setStatus(hasSuspiciousComparison ? 
                KycAuditResult.AuditStatus.SUSPICIOUS : 
                KycAuditResult.AuditStatus.NORMAL);
        
        return auditResult;
    }

    private List<KycAuditResult.SimilarityResult> comparePhotos(List<String> currentPhotos, 
                                                              List<String> historicalPhotos, 
                                                              PhotoComparisonService comparisonService) {
        List<KycAuditResult.SimilarityResult> results = new ArrayList<>();
        
        for (int i = 0; i < currentPhotos.size(); i++) {
            PhotoComparisonService.ComparisonResult comparisonResult = 
                    comparisonService.compareFaces(currentPhotos.get(i), historicalPhotos);
            
            if (comparisonResult.isSuccess()) {
                for (PhotoComparisonService.SimilarityScore score : comparisonResult.getSimilarities()) {
                    results.add(new KycAuditResult.SimilarityResult(
                            i, 
                            score.getComparisonPhotoIndex(), 
                            score.getSimilarityScore()
                    ));
                }
            }
        }
        
        return results;
    }
}