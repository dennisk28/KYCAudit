package com.kycaudit.batch.reader;

import com.kycaudit.batch.model.KycRequestBatch;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.annotation.BeforeStep;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.batch.item.ItemReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDate;
import java.util.Iterator;
import java.util.List;

public class KycRequestItemReader implements ItemReader<KycRequestBatch> {
    
    private static final Logger logger = LoggerFactory.getLogger(KycRequestItemReader.class);
    
    @Autowired
    @Qualifier("kycApiWebClient")
    private WebClient kycApiWebClient;
    
    private Iterator<KycRequestBatch> kycRequestIterator;
    private LocalDate startDate;
    private LocalDate endDate;

    @BeforeStep
    public void beforeStep(StepExecution stepExecution) {
        ExecutionContext jobContext = stepExecution.getJobExecution().getExecutionContext();
        
        this.startDate = LocalDate.parse(jobContext.getString("startDate", LocalDate.now().minusDays(7).toString()));
        this.endDate = LocalDate.parse(jobContext.getString("endDate", LocalDate.now().toString()));
        
        logger.info("Initializing KycRequestItemReader with date range: {} to {}", startDate, endDate);
        
        try {
            loadKycRequests();
        } catch (Exception e) {
            logger.error("Failed to load KYC requests", e);
            throw new RuntimeException("Failed to initialize KYC request reader", e);
        }
    }

    @Override
    public KycRequestBatch read() {
        if (kycRequestIterator != null && kycRequestIterator.hasNext()) {
            KycRequestBatch request = kycRequestIterator.next();
            logger.debug("Reading KYC request: {}", request.getKycId());
            return request;
        }
        return null;
    }

    private void loadKycRequests() {
        logger.info("Loading KYC requests from external API for date range: {} to {}", startDate, endDate);
        
        try {
            List<KycRequestBatch> kycRequests = kycApiWebClient
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/list")
                            .queryParam("startDate", startDate.toString())
                            .queryParam("endDate", endDate.toString())
                            .build())
                    .retrieve()
                    .bodyToFlux(KycRequestBatch.class)
                    .collectList()
                    .block();
            
            if (kycRequests != null && !kycRequests.isEmpty()) {
                this.kycRequestIterator = kycRequests.iterator();
                logger.info("Loaded {} KYC requests for processing", kycRequests.size());
            } else {
                logger.warn("No KYC requests found for the specified date range");
                this.kycRequestIterator = List.<KycRequestBatch>of().iterator();
            }
            
        } catch (Exception e) {
            logger.error("Failed to load KYC requests from API", e);
            throw new RuntimeException("Failed to load KYC requests", e);
        }
    }
}