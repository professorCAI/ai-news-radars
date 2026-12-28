package com.newsradar.repository;

import com.newsradar.model.KeywordStat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface KeywordStatRepository extends JpaRepository<KeywordStat, Long> {

    List<KeywordStat> findByStatDateBetween(LocalDate start, LocalDate end);

    List<KeywordStat> findByKeywordAndStatDateBetween(String keyword, LocalDate start, LocalDate end);

    @Modifying
    @Query("delete from KeywordStat k where k.statDate = :date")
    void deleteByStatDate(@Param("date") LocalDate date);
}
