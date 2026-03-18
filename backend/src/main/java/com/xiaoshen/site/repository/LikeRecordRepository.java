package com.xiaoshen.site.repository;

import com.xiaoshen.site.entity.LikeRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LikeRecordRepository extends JpaRepository<LikeRecord, Long> {

    Optional<LikeRecord> findByUserIdAndContentId(Long userId, Long contentId);

    void deleteByContentId(Long contentId);
}
