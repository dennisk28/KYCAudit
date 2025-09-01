package com.kycaudit.batch.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import java.util.concurrent.Executor;

@Configuration
public class BatchProcessorConfig {

    @Value("${external.kyc.api.base.url}")
    private String kycApiBaseUrl;

    @Value("${external.batch.api.base.url}")
    private String batchApiBaseUrl;

    @Bean(name = "kycApiWebClient")
    public WebClient kycApiWebClient() {
        return WebClient.builder()
                .baseUrl(kycApiBaseUrl)
                .build();
    }

    @Bean(name = "batchApiWebClient")
    public WebClient batchApiWebClient() {
        return WebClient.builder()
                .baseUrl(batchApiBaseUrl)
                .build();
    }

    @Bean(name = "batchProcessorTaskExecutor")
    public Executor batchProcessorTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(10);
        executor.setQueueCapacity(25);
        executor.setThreadNamePrefix("BatchProcessor-");
        executor.initialize();
        return executor;
    }
}