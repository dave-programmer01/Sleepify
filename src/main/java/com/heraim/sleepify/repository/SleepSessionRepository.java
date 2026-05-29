package com.heraim.sleepify.repository;

import com.heraim.sleepify.entity.SleepSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface SleepSessionRepository extends MongoRepository<SleepSession, String> {
    Page<SleepSession> findByUserId(String userId, Pageable pageable);
    List<SleepSession> findByUserIdOrderByCreatedAtDesc(String userId);
    Optional<SleepSession> findByIdAndUserId(String id, String userId);
}
