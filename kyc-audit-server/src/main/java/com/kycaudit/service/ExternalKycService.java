package com.kycaudit.service;

import com.kycaudit.model.KycRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

@Service
public class ExternalKycService {

    private final WebClient webClient;

    public ExternalKycService(@Value("${external.kyc.api.base.url}") String baseUrl,
                              @Value("${external.kyc.api.timeout:30000}") int timeout) {
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public List<KycRequest> getKycRequestsByDateRange(LocalDate startDate, LocalDate endDate) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/list")
                        .queryParam("startDate", startDate.toString())
                        .queryParam("endDate", endDate.toString())
                        .build())
                .retrieve()
                .bodyToFlux(KycRequest.class)
                .timeout(Duration.ofMillis(30000))
                .collectList()
                .onErrorReturn(List.of())
                .block();
    }

    public KycRequest getKycRequestById(String kycId) {
        return webClient.get()
                .uri("/{id}", kycId)
                .retrieve()
                .bodyToMono(KycRequest.class)
                .timeout(Duration.ofMillis(10000))
                .onErrorReturn(null)
                .block();
    }

    public List<KycRequest> getHistoricalKycRequestsByApplicant(String applicantName, LocalDate birthDate, LocalDate beforeDate) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/by-applicant")
                        .queryParam("applicantName", applicantName)
                        .queryParam("birthDate", birthDate.toString())
                        .queryParam("beforeDate", beforeDate.toString())
                        .build())
                .retrieve()
                .bodyToFlux(KycRequest.class)
                .timeout(Duration.ofMillis(30000))
                .collectList()
                .onErrorReturn(List.of())
                .block();
    }
}