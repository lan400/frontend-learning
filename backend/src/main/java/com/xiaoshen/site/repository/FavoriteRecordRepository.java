package com.xiaoshen.site.repository;

import com.xiaoshen.site.entity.FavoriteRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FavoriteRecordRepository extends JpaRepository<FavoriteRecord, Long> {

    Optional<FavoriteRecord> findByUserIdAndContentId(Long userId, Long contentId);

    List<FavoriteRecord> findByUserIdOrderByCreatedAtDesc(Long userId);

    void deleteByContentId(Long contentId);
}
