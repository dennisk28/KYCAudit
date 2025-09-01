package com.kycaudit.repository;

import com.kycaudit.model.KycAuditResult;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
@ConditionalOnProperty(name = "spring.profiles.active", havingValue = "mongodb", matchIfMissing = true)
public interface KycAuditResultRepository extends MongoRepository<KycAuditResult, String> {
    
    Page<KycAuditResult> findByBatchIdOrderByApplicationDateDesc(String batchId, Pageable pageable);
    
    List<KycAuditResult> findByBatchId(String batchId);
    
    @Query("{'batchId': ?0, 'status': ?1}")
    Page<KycAuditResult> findByBatchIdAndStatus(String batchId, KycAuditResult.AuditStatus status, Pageable pageable);
    
    @Query("{'batchId': ?0, 'applicationDate': {$gte: ?1, $lte: ?2}}")
    Page<KycAuditResult> findByBatchIdAndApplicationDateBetween(String batchId, LocalDate startDate, LocalDate endDate, Pageable pageable);
    
    long countByBatchIdAndStatus(String batchId, KycAuditResult.AuditStatus status);
}