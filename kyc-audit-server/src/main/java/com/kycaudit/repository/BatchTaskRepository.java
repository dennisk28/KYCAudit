package com.kycaudit.repository;

import com.kycaudit.model.BatchTask;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
@ConditionalOnProperty(name = "spring.profiles.active", havingValue = "mongodb", matchIfMissing = true)
public interface BatchTaskRepository extends MongoRepository<BatchTask, String> {
    
    Page<BatchTask> findAllByOrderByCreatedAtDesc(Pageable pageable);
    
    List<BatchTask> findByStatus(BatchTask.BatchStatus status);
    
    @Query("{'createdAt': {$gte: ?0, $lte: ?1}}")
    Page<BatchTask> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    
    @Query("{'status': ?0, 'createdAt': {$gte: ?1, $lte: ?2}}")
    Page<BatchTask> findByStatusAndCreatedAtBetween(BatchTask.BatchStatus status, LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
}