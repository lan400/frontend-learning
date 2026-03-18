package com.xiaoshen.site.repository;

import com.xiaoshen.site.entity.Comment;
import com.xiaoshen.site.entity.CommentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long>, JpaSpecificationExecutor<Comment> {

    List<Comment> findAllByOrderByCreatedAtDesc();

    List<Comment> findByContentIdAndStatusOrderByCreatedAtAsc(Long contentId, CommentStatus status);

    List<Comment> findByAuthorIdOrderByCreatedAtDesc(Long authorId);

    List<Comment> findTop5ByOrderByCreatedAtDesc();

    List<Comment> findByParentId(Long parentId);

    void deleteByContentId(Long contentId);
}
