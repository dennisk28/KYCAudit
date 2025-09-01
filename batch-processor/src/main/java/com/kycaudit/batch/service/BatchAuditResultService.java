package com.kycaudit.batch.service;

import com.kycaudit.batch.model.BatchAuditResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BatchAuditResultService {
    
    private static final Logger logger = LoggerFactory.getLogger(BatchAuditResultService.class);
    
    @Autowired
    private MongoTemplate mongoTemplate;
    
    @Autowired
    @Qualifier("batchApiWebClient")
    private WebClient batchApiWebClient;

    public void saveAuditResult(BatchAuditResult auditResult) {
        try {
            auditResult.setUpdatedAt(LocalDateTime.now());
            mongoTemplate.save(auditResult);
            logger.debug("Saved audit result: {} for KYC: {}", auditResult.getAuditId(), auditResult.getKycId());
        } catch (Exception e) {
            logger.error("Failed to save audit result for KYC: {}", auditResult.getKycId(), e);
            throw e;
        }
    }

    public List<BatchAuditResult> getAuditResultsByBatchJobId(String batchJobId) {
        try {
            return mongoTemplate.findAll(BatchAuditResult.class).stream()
                    .filter(result -> batchJobId.equals(result.getBatchJobId()))
                    .toList();
        } catch (Exception e) {
            logger.error("Failed to retrieve audit results for batch job: {}", batchJobId, e);
            throw e;
        }
    }

    public BatchAuditResult getAuditResultById(String auditId) {
        try {
            return mongoTemplate.findById(auditId, BatchAuditResult.class);
        } catch (Exception e) {
            logger.error("Failed to retrieve audit result: {}", auditId, e);
            return null;
        }
    }

    public void sendToMainApi(BatchAuditResult auditResult) {
        try {
            // Convert to main API format
            Map<String, Object> mainApiFormat = convertToMainApiFormat(auditResult);
            
            batchApiWebClient
                    .post()
                    .uri("/audit-results")
                    .bodyValue(mainApiFormat)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
                    
            logger.debug("Sent audit result to main API for KYC: {}", auditResult.getKycId());
            
        } catch (Exception e) {
            logger.warn("Failed to send audit result to main API for KYC: {}", auditResult.getKycId(), e);
            throw e;
        }
    }

    private Map<String, Object> convertToMainApiFormat(BatchAuditResult auditResult) {
        Map<String, Object> converted = new HashMap<>();
        converted.put("auditId", auditResult.getAuditId());
        converted.put("batchId", auditResult.getBatchJobId());
        converted.put("kycId", auditResult.getKycId());
        converted.put("applicantName", auditResult.getApplicantName());
        converted.put("applicationDate", auditResult.getApplicationDate().toString());
        converted.put("currentPhotos", auditResult.getCurrentPhotos());
        converted.put("historicalComparisons", auditResult.getHistoricalComparisons());
        converted.put("status", auditResult.getStatus().toString());
        converted.put("createdAt", auditResult.getCreatedAt().toString());
        
        return converted;
    }

    public long countSuspiciousResults(String batchJobId) {
        try {
            return mongoTemplate.findAll(BatchAuditResult.class).stream()
                    .filter(result -> batchJobId.equals(result.getBatchJobId()))
                    .filter(result -> result.getStatus() == BatchAuditResult.AuditStatus.SUSPICIOUS)
                    .count();
        } catch (Exception e) {
            logger.error("Failed to count suspicious results for batch job: {}", batchJobId, e);
            return 0;
        }
    }

    public long countCompletedResults(String batchJobId) {
        try {
            return mongoTemplate.findAll(BatchAuditResult.class).stream()
                    .filter(result -> batchJobId.equals(result.getBatchJobId()))
                    .filter(result -> result.getProcessingStatus() == BatchAuditResult.ProcessingStatus.COMPLETED)
                    .count();
        } catch (Exception e) {
            logger.error("Failed to count completed results for batch job: {}", batchJobId, e);
            return 0;
        }
    }
}