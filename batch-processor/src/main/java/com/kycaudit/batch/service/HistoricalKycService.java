package com.kycaudit.batch.service;

import com.kycaudit.batch.model.KycRequestBatch;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDate;
import java.util.List;

@Service
public class HistoricalKycService {
    
    private static final Logger logger = LoggerFactory.getLogger(HistoricalKycService.class);
    
    @Autowired
    @Qualifier("kycApiWebClient")
    private WebClient kycApiWebClient;

    public List<KycRequestBatch> getHistoricalRequests(String applicantName, LocalDate birthDate, LocalDate beforeDate) {
        logger.debug("Fetching historical requests for applicant: {} before date: {}", applicantName, beforeDate);
        
        try {
            List<KycRequestBatch> historicalRequests = kycApiWebClient
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/by-applicant")
                            .queryParam("applicantName", applicantName)
                            .queryParam("birthDate", birthDate.toString())
                            .queryParam("beforeDate", beforeDate.toString())
                            .build())
                    .retrieve()
                    .bodyToFlux(KycRequestBatch.class)
                    .collectList()
                    .block();
            
            logger.debug("Found {} historical requests for applicant: {}", 
                        historicalRequests != null ? historicalRequests.size() : 0, applicantName);
            
            return historicalRequests != null ? historicalRequests : List.of();
            
        } catch (Exception e) {
            logger.error("Failed to fetch historical requests for applicant: {}", applicantName, e);
            return List.of();
        }
    }

    public KycRequestBatch getKycRequestById(String kycId) {
        logger.debug("Fetching KYC request by ID: {}", kycId);
        
        try {
            return kycApiWebClient
                    .get()
                    .uri("/{id}", kycId)
                    .retrieve()
                    .bodyToMono(KycRequestBatch.class)
                    .block();
                    
        } catch (Exception e) {
            logger.error("Failed to fetch KYC request by ID: {}", kycId, e);
            return null;
        }
    }
}