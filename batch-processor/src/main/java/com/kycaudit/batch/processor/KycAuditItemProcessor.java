package com.kycaudit.batch.processor;

import com.kycaudit.batch.model.BatchAuditResult;
import com.kycaudit.batch.model.KycRequestBatch;
import com.kycaudit.batch.service.PhotoComparisonService;
import com.kycaudit.batch.service.HistoricalKycService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.annotation.BeforeStep;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class KycAuditItemProcessor implements ItemProcessor<KycRequestBatch, BatchAuditResult> {
    
    private static final Logger logger = LoggerFactory.getLogger(KycAuditItemProcessor.class);
    
    @Autowired
    private PhotoComparisonService photoComparisonService;
    
    @Autowired
    private HistoricalKycService historicalKycService;
    
    private String batchJobId;
    private double similarityThreshold;
    private String photoComparisonServiceName;

    @BeforeStep
    public void beforeStep(StepExecution stepExecution) {
        ExecutionContext jobContext = stepExecution.getJobExecution().getExecutionContext();
        
        this.batchJobId = jobContext.getString("batchJobId", UUID.randomUUID().toString());
        this.similarityThreshold = jobContext.getDouble("similarityThreshold", 0.7);
        this.photoComparisonServiceName = jobContext.getString("photoComparisonService", "aws");
        
        logger.info("Initialized KycAuditItemProcessor - BatchJobId: {}, Threshold: {}, Service: {}", 
                   batchJobId, similarityThreshold, photoComparisonServiceName);
    }

    @Override
    public BatchAuditResult process(KycRequestBatch kycRequest) throws Exception {
        logger.debug("Processing KYC request: {} for applicant: {}", 
                    kycRequest.getKycId(), kycRequest.getApplicantName());
        
        BatchAuditResult auditResult = new BatchAuditResult();
        auditResult.setAuditId(UUID.randomUUID().toString());
        auditResult.setBatchJobId(batchJobId);
        auditResult.setKycId(kycRequest.getKycId());
        auditResult.setApplicantName(kycRequest.getApplicantName());
        auditResult.setApplicationDate(kycRequest.getApplicationDate());
        auditResult.setCurrentPhotos(kycRequest.getPhotos());
        auditResult.setProcessingStatus(BatchAuditResult.ProcessingStatus.PROCESSING);
        
        try {
            // Get historical KYC requests for the same applicant
            List<KycRequestBatch> historicalRequests = historicalKycService.getHistoricalRequests(
                    kycRequest.getApplicantName(),
                    kycRequest.getBirthDate(),
                    kycRequest.getApplicationDate()
            );
            
            logger.debug("Found {} historical requests for applicant: {}", 
                        historicalRequests.size(), kycRequest.getApplicantName());
            
            List<BatchAuditResult.HistoricalComparison> comparisons = new ArrayList<>();
            boolean hasSuspiciousComparison = false;
            
            for (KycRequestBatch historicalRequest : historicalRequests) {
                BatchAuditResult.HistoricalComparison comparison = processHistoricalComparison(
                        kycRequest, historicalRequest);
                
                comparisons.add(comparison);
                
                // Check if any similarity scores are below threshold
                boolean isCurrentComparisonSuspicious = comparison.getSimilarities().stream()
                        .anyMatch(similarity -> similarity.getSimilarityScore() < similarityThreshold);
                
                if (isCurrentComparisonSuspicious) {
                    hasSuspiciousComparison = true;
                    logger.debug("Suspicious comparison detected for KYC: {} vs Historical: {}", 
                                kycRequest.getKycId(), historicalRequest.getKycId());
                }
            }
            
            auditResult.setHistoricalComparisons(comparisons);
            auditResult.setStatus(hasSuspiciousComparison ? 
                    BatchAuditResult.AuditStatus.SUSPICIOUS : 
                    BatchAuditResult.AuditStatus.NORMAL);
            auditResult.setProcessingStatus(BatchAuditResult.ProcessingStatus.COMPLETED);
            
            logger.debug("Completed processing KYC: {} - Status: {} (Historical records: {})", 
                        kycRequest.getKycId(), auditResult.getStatus(), historicalRequests.size());
            
        } catch (Exception e) {
            logger.error("Failed to process KYC request: {}", kycRequest.getKycId(), e);
            auditResult.setProcessingStatus(BatchAuditResult.ProcessingStatus.FAILED);
            auditResult.setErrorMessage("Processing failed: " + e.getMessage());
            throw e;
        }
        
        return auditResult;
    }

    private BatchAuditResult.HistoricalComparison processHistoricalComparison(
            KycRequestBatch currentRequest, KycRequestBatch historicalRequest) {
        
        BatchAuditResult.HistoricalComparison comparison = new BatchAuditResult.HistoricalComparison();
        comparison.setHistoricalKycId(historicalRequest.getKycId());
        comparison.setHistoricalDate(historicalRequest.getApplicationDate());
        comparison.setHistoricalPhotos(historicalRequest.getPhotos());
        
        List<BatchAuditResult.SimilarityResult> similarities = comparePhotos(
                currentRequest.getPhotos(),
                historicalRequest.getPhotos()
        );
        
        comparison.setSimilarities(similarities);
        return comparison;
    }

    private List<BatchAuditResult.SimilarityResult> comparePhotos(
            List<String> currentPhotos, List<String> historicalPhotos) {
        
        List<BatchAuditResult.SimilarityResult> results = new ArrayList<>();
        
        for (int i = 0; i < currentPhotos.size(); i++) {
            String currentPhoto = currentPhotos.get(i);
            
            try {
                var comparisonResult = photoComparisonService.compareFaces(
                        currentPhoto, historicalPhotos, photoComparisonServiceName);
                
                if (comparisonResult.isSuccess()) {
                    for (var score : comparisonResult.getSimilarities()) {
                        results.add(new BatchAuditResult.SimilarityResult(
                                i,
                                score.getComparisonPhotoIndex(),
                                score.getSimilarityScore(),
                                score.getConfidence()
                        ));
                    }
                } else {
                    logger.warn("Photo comparison failed for current photo index {}: {}", 
                               i, comparisonResult.getErrorMessage());
                }
                
            } catch (Exception e) {
                logger.error("Failed to compare photos at index {}", i, e);
            }
        }
        
        return results;
    }
}