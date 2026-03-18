package com.xiaoshen.site.service;

import com.xiaoshen.site.dto.CommentDtos;
import com.xiaoshen.site.entity.Comment;
import com.xiaoshen.site.entity.CommentStatus;
import com.xiaoshen.site.entity.Content;
import com.xiaoshen.site.entity.RoleType;
import com.xiaoshen.site.entity.UserAccount;
import com.xiaoshen.site.exception.AppException;
import com.xiaoshen.site.repository.CommentRepository;
import com.xiaoshen.site.repository.ContentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final ContentRepository contentRepository;
    private final UserService userService;
    private final DtoMapperService dtoMapperService;

    public CommentService(CommentRepository commentRepository,
                          ContentRepository contentRepository,
                          UserService userService,
                          DtoMapperService dtoMapperService) {
        this.commentRepository = commentRepository;
        this.contentRepository = contentRepository;
        this.userService = userService;
        this.dtoMapperService = dtoMapperService;
    }

    @Transactional(readOnly = true)
    public List<CommentDtos.CommentResponse> getVisibleComments(Long contentId) {
        List<Comment> comments = commentRepository.findByContentIdAndStatusOrderByCreatedAtAsc(contentId, CommentStatus.APPROVED);
        Map<Long, List<Comment>> childrenMap = new LinkedHashMap<>();
        List<Comment> roots = new ArrayList<>();

        for (Comment comment : comments) {
            if (comment.getParent() == null) {
                roots.add(comment);
            } else {
                childrenMap.computeIfAbsent(comment.getParent().getId(), key -> new ArrayList<>()).add(comment);
            }
        }

        return roots.stream()
                .map(comment -> toTree(comment, childrenMap))
                .toList();
    }

    @Transactional
    public CommentDtos.CommentResponse createComment(CommentDtos.CommentRequest request) {
        UserAccount user = userService.getCurrentUser();
        Content content = contentRepository.findById(request.contentId())
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "内容不存在"));

        if (content.getVisibility() != com.xiaoshen.site.entity.ContentVisibility.PUBLIC
                && !content.getAuthor().getId().equals(user.getId())
                && user.getRole() != RoleType.ADMIN) {
            throw new AppException(HttpStatus.FORBIDDEN, "当前内容不可评论");
        }

        Comment parent = null;
        if (request.parentId() != null) {
            parent = commentRepository.findById(request.parentId())
                    .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "父评论不存在"));
            if (!parent.getContent().getId().equals(content.getId())) {
                throw new AppException(HttpStatus.BAD_REQUEST, "评论归属不一致");
            }
        }

        Comment comment = new Comment();
        comment.setContent(content);
        comment.setAuthor(user);
        comment.setParent(parent);
        comment.setBody(request.body().trim());
        comment.setStatus(CommentStatus.APPROVED);
        commentRepository.save(comment);

        refreshCommentCount(content);
        return dtoMapperService.toCommentResponse(comment, parent == null ? null : parent.getAuthor().getNickname(), List.of());
    }

    @Transactional
    public void deleteComment(Long id) {
        UserAccount currentUser = userService.getCurrentUser();
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "评论不存在"));

        if (!comment.getAuthor().getId().equals(currentUser.getId()) && currentUser.getRole() != RoleType.ADMIN) {
            throw new AppException(HttpStatus.FORBIDDEN, "没有权限删除该评论");
        }

        Content content = comment.getContent();
        deleteRecursively(comment);
        refreshCommentCount(content);
    }

    @Transactional(readOnly = true)
    public List<CommentDtos.CommentAdminResponse> getAdminComments() {
        return commentRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(dtoMapperService::toCommentAdminResponse)
                .toList();
    }

    @Transactional
    public void updateCommentStatus(Long id, CommentStatus status) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "评论不存在"));
        updateStatusRecursively(comment, status);
        refreshCommentCount(comment.getContent());
    }

    @Transactional
    public void deleteByAdmin(Long id) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "评论不存在"));
        Content content = comment.getContent();
        deleteRecursively(comment);
        refreshCommentCount(content);
    }

    @Transactional
    public void refreshCommentCount(Content content) {
        long visibleCount = commentRepository.findByContentIdAndStatusOrderByCreatedAtAsc(content.getId(), CommentStatus.APPROVED).size();
        content.setCommentCount(visibleCount);
        contentRepository.save(content);
    }

    private CommentDtos.CommentResponse toTree(Comment comment, Map<Long, List<Comment>> childrenMap) {
        List<CommentDtos.CommentResponse> replies = childrenMap.getOrDefault(comment.getId(), List.of())
                .stream()
                .map(child -> toTree(child, childrenMap))
                .toList();
        String replyToNickname = comment.getParent() == null ? null : comment.getParent().getAuthor().getNickname();
        return dtoMapperService.toCommentResponse(comment, replyToNickname, replies);
    }

    private void deleteRecursively(Comment comment) {
        List<Comment> children = commentRepository.findByParentId(comment.getId());
        for (Comment child : children) {
            deleteRecursively(child);
        }
        commentRepository.delete(comment);
    }

    private void updateStatusRecursively(Comment comment, CommentStatus status) {
        comment.setStatus(status);
        commentRepository.save(comment);
        List<Comment> children = commentRepository.findByParentId(comment.getId());
        for (Comment child : children) {
            updateStatusRecursively(child, status);
        }
    }
}
