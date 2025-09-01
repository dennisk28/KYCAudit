package com.kycaudit.batch.config;

import com.kycaudit.batch.model.BatchAuditResult;
import com.kycaudit.batch.model.KycRequestBatch;
import com.kycaudit.batch.processor.KycAuditItemProcessor;
import com.kycaudit.batch.reader.KycRequestItemReader;
import com.kycaudit.batch.writer.BatchAuditResultItemWriter;
import com.kycaudit.batch.service.BatchJobExecutionService;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class BatchJobConfig {

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Autowired
    private BatchJobExecutionService batchJobExecutionService;

    @Value("${batch.processing.chunk.size:10}")
    private int chunkSize;

    @Bean
    public ItemReader<KycRequestBatch> kycRequestItemReader() {
        return new KycRequestItemReader();
    }

    @Bean
    public ItemProcessor<KycRequestBatch, BatchAuditResult> kycAuditItemProcessor() {
        return new KycAuditItemProcessor();
    }

    @Bean
    public ItemWriter<BatchAuditResult> batchAuditResultItemWriter() {
        return new BatchAuditResultItemWriter();
    }

    @Bean
    public Step kycAuditStep() {
        return new StepBuilder("kycAuditStep", jobRepository)
                .<KycRequestBatch, BatchAuditResult>chunk(chunkSize, transactionManager)
                .reader(kycRequestItemReader())
                .processor(kycAuditItemProcessor())
                .writer(batchAuditResultItemWriter())
                .faultTolerant()
                .skipLimit(10)
                .skip(Exception.class)
                .retryLimit(3)
                .retry(Exception.class)
                .build();
    }

    @Bean
    public Job kycAuditJob() {
        return new JobBuilder("kycAuditJob", jobRepository)
                .incrementer(new RunIdIncrementer())
                .start(kycAuditStep())
                .listener(new KycAuditJobExecutionListener(batchJobExecutionService))
                .build();
    }
}