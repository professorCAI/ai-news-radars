package com.newsradar.repository;

import com.newsradar.model.Source;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SourceRepository extends JpaRepository<Source, Long> {

    /** 定时抓取只抓启用的源 */
    List<Source> findByEnabledTrue();
}
