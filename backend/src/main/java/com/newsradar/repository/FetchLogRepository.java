package com.newsradar.repository;

import com.newsradar.model.FetchLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FetchLogRepository extends JpaRepository<FetchLog, Long> {

    List<FetchLog> findBySourceIdOrderByStartedAtDesc(Long sourceId);
}
