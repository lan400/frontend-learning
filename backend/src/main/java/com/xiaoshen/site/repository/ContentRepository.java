package com.xiaoshen.site.repository;

import com.xiaoshen.site.entity.Content;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ContentRepository extends JpaRepository<Content, Long>, JpaSpecificationExecutor<Content> {

    Page<Content> findByAuthorIdOrderByCreatedAtDesc(Long authorId, Pageable pageable);

    Optional<Content> findByIdAndAuthorId(Long id, Long authorId);

    List<Content> findAllByOrderByCreatedAtDesc();

    List<Content> findByCategoryId(Long categoryId);

    List<Content> findTop6ByVisibilityOrderByPublishedAtDescCreatedAtDesc(com.xiaoshen.site.entity.ContentVisibility visibility);

    List<Content> findTop3ByVisibilityOrderByLikeCountDescPublishedAtDesc(com.xiaoshen.site.entity.ContentVisibility visibility);

    long countByPublishedAtAfter(LocalDateTime publishedAtAfter);

    long countByVisibility(com.xiaoshen.site.entity.ContentVisibility visibility);

    List<Content> findTop5ByOrderByCreatedAtDesc();
}
