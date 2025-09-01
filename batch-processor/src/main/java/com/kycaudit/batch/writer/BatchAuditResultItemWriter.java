package com.kycaudit.batch.writer;

import com.kycaudit.batch.model.BatchAuditResult;
import com.kycaudit.batch.service.BatchAuditResultService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;

public class BatchAuditResultItemWriter implements ItemWriter<BatchAuditResult> {
    
    private static final Logger logger = LoggerFactory.getLogger(BatchAuditResultItemWriter.class);
    
    @Autowired
    private BatchAuditResultService batchAuditResultService;

    @Override
    public void write(Chunk<? extends BatchAuditResult> chunk) throws Exception {
        logger.debug("Writing {} batch audit results", chunk.size());
        
        for (BatchAuditResult auditResult : chunk) {
            try {
                batchAuditResultService.saveAuditResult(auditResult);
                logger.debug("Saved audit result for KYC: {} with status: {}", 
                            auditResult.getKycId(), auditResult.getStatus());
                
                // Also send result to main batch API if needed
                sendResultToMainApi(auditResult);
                
            } catch (Exception e) {
                logger.error("Failed to write audit result for KYC: {}", auditResult.getKycId(), e);
                throw e;
            }
        }
        
        logger.info("Successfully wrote {} batch audit results", chunk.size());
    }

    private void sendResultToMainApi(BatchAuditResult auditResult) {
        try {
            // Convert to main API format and send
            batchAuditResultService.sendToMainApi(auditResult);
        } catch (Exception e) {
            logger.warn("Failed to send result to main API for KYC: {} - {}", 
                       auditResult.getKycId(), e.getMessage());
            // Don't fail the batch job if main API is unavailable
        }
    }
}