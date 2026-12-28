package com.newsradar.repository;

import com.newsradar.model.Rule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RuleRepository extends JpaRepository<Rule, Long> {

    List<Rule> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Rule> findByEnabledTrue();
}
