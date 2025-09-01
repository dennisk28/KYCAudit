package com.kycaudit.repository;

import com.kycaudit.model.SchedulerConfig;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = "spring.profiles.active", havingValue = "mongodb", matchIfMissing = true)
public interface SchedulerConfigRepository extends MongoRepository<SchedulerConfig, String> {
}