package com.xiaoshen.site.service;

import com.xiaoshen.site.dto.AdminDtos;
import com.xiaoshen.site.dto.CommentDtos;
import com.xiaoshen.site.dto.ContentDtos;
import com.xiaoshen.site.dto.PageResponse;
import com.xiaoshen.site.dto.UserDtos;
import com.xiaoshen.site.entity.AdminLog;
import com.xiaoshen.site.entity.Comment;
import com.xiaoshen.site.entity.CommentStatus;
import com.xiaoshen.site.entity.RoleType;
import com.xiaoshen.site.entity.UserAccount;
import com.xiaoshen.site.entity.UserStatus;
import com.xiaoshen.site.exception.AppException;
import com.xiaoshen.site.repository.AdminLogRepository;
import com.xiaoshen.site.repository.CommentRepository;
import com.xiaoshen.site.repository.ContentRepository;
import com.xiaoshen.site.repository.UserAccountRepository;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AdminService {

    private final UserAccountRepository userAccountRepository;
    private final ContentRepository contentRepository;
    private final CommentRepository commentRepository;
    private final AdminLogRepository adminLogRepository;
    private final UserService userService;
    private final CommentService commentService;
    private final DtoMapperService dtoMapperService;

    public AdminService(UserAccountRepository userAccountRepository,
                        ContentRepository contentRepository,
                        CommentRepository commentRepository,
                        AdminLogRepository adminLogRepository,
                        UserService userService,
                        CommentService commentService,
                        DtoMapperService dtoMapperService) {
        this.userAccountRepository = userAccountRepository;
        this.contentRepository = contentRepository;
        this.commentRepository = commentRepository;
        this.adminLogRepository = adminLogRepository;
        this.userService = userService;
        this.commentService = commentService;
        this.dtoMapperService = dtoMapperService;
    }

    @Transactional(readOnly = true)
    public AdminDtos.DashboardResponse getDashboard() {
        AdminDtos.DashboardStats stats = new AdminDtos.DashboardStats(
                userAccountRepository.count(),
                contentRepository.count(),
                commentRepository.count(),
                contentRepository.countByPublishedAtAfter(LocalDateTime.now().minusDays(7))
        );

        List<ContentDtos.ContentSummary> recentContents = contentRepository.findTop5ByOrderByCreatedAtDesc()
                .stream()
                .map(dtoMapperService::toContentSummary)
                .toList();

        List<CommentDtos.CommentAdminResponse> recentComments = commentRepository.findTop5ByOrderByCreatedAtDesc()
                .stream()
                .map(dtoMapperService::toCommentAdminResponse)
                .toList();

        return new AdminDtos.DashboardResponse(stats, recentContents, recentComments);
    }

    @Transactional(readOnly = true)
    public PageResponse<UserDtos.UserResponse> getUsers(String keyword, String roleValue, String statusValue, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Order.desc("createdAt")));
        Page<UserAccount> userPage = userAccountRepository.findAll(
                buildUserSpecification(keyword, roleValue, statusValue),
                pageable
        );
        return new PageResponse<>(
                userPage.getContent().stream().map(dtoMapperService::toUserResponse).toList(),
                userPage.getTotalElements(),
                page,
                size
        );
    }

    @Transactional
    public void updateUserStatus(Long id, String statusValue) {
        UserAccount operator = userService.getCurrentUser();
        UserAccount userAccount = userAccountRepository.findById(id)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "用户不存在"));
        UserStatus status = UserStatus.valueOf(statusValue.trim().toUpperCase());
        if (operator.getId().equals(id) && status == UserStatus.BLOCKED) {
            throw new AppException(HttpStatus.BAD_REQUEST, "不能封禁当前登录的管理员账号");
        }
        userAccount.setStatus(status);
        userAccountRepository.save(userAccount);
        logAction("UPDATE_USER_STATUS", "USER", id, "更新状态为 " + status.name());
    }

    @Transactional
    public void updateUserRole(Long id, String roleValue) {
        UserAccount operator = userService.getCurrentUser();
        UserAccount userAccount = userAccountRepository.findById(id)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "用户不存在"));
        RoleType role = RoleType.valueOf(roleValue.trim().toUpperCase());
        if (operator.getId().equals(id) && role != RoleType.ADMIN) {
            throw new AppException(HttpStatus.BAD_REQUEST, "不能取消当前登录管理员的管理员身份");
        }
        userAccount.setRole(role);
        userAccountRepository.save(userAccount);
        logAction("UPDATE_USER_ROLE", "USER", id, "更新角色为 " + role.name());
    }

    @Transactional(readOnly = true)
    public PageResponse<CommentDtos.CommentAdminResponse> getComments(String keyword, String statusValue, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Order.desc("createdAt")));
        Page<Comment> commentPage = commentRepository.findAll(buildCommentSpecification(keyword, statusValue), pageable);
        return new PageResponse<>(
                commentPage.getContent().stream().map(dtoMapperService::toCommentAdminResponse).toList(),
                commentPage.getTotalElements(),
                page,
                size
        );
    }

    @Transactional
    public void updateCommentStatus(Long id, String statusValue) {
        CommentStatus status = CommentStatus.valueOf(statusValue.trim().toUpperCase());
        commentService.updateCommentStatus(id, status);
        logAction("UPDATE_COMMENT_STATUS", "COMMENT", id, "更新评论状态为 " + status.name());
    }

    @Transactional
    public void deleteComment(Long id) {
        commentService.deleteByAdmin(id);
        logAction("DELETE_COMMENT", "COMMENT", id, "删除评论");
    }

    @Transactional
    public void logAction(String action, String targetType, Long targetId, String detail) {
        AdminLog adminLog = new AdminLog();
        adminLog.setOperator(userService.getCurrentUser());
        adminLog.setAction(action);
        adminLog.setTargetType(targetType);
        adminLog.setTargetId(targetId);
        adminLog.setDetail(detail);
        adminLogRepository.save(adminLog);
    }

    private Specification<UserAccount> buildUserSpecification(String keyword, String roleValue, String statusValue) {
        return (root, query, builder) -> {
            List<Predicate> predicates = new java.util.ArrayList<>();

            if (keyword != null && !keyword.isBlank()) {
                String likeText = "%" + keyword.trim() + "%";
                predicates.add(builder.or(
                        builder.like(root.get("username"), likeText),
                        builder.like(root.get("nickname"), likeText)
                ));
            }

            if (roleValue != null && !roleValue.isBlank()) {
                predicates.add(builder.equal(root.get("role"), resolveRole(roleValue)));
            }

            if (statusValue != null && !statusValue.isBlank()) {
                predicates.add(builder.equal(root.get("status"), resolveUserStatus(statusValue)));
            }

            return builder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private Specification<Comment> buildCommentSpecification(String keyword, String statusValue) {
        return (root, query, builder) -> {
            List<Predicate> predicates = new java.util.ArrayList<>();

            if (keyword != null && !keyword.isBlank()) {
                String likeText = "%" + keyword.trim() + "%";
                var authorJoin = root.join("author", JoinType.LEFT);
                var contentJoin = root.join("content", JoinType.LEFT);
                predicates.add(builder.or(
                        builder.like(root.get("body"), likeText),
                        builder.like(authorJoin.get("username"), likeText),
                        builder.like(authorJoin.get("nickname"), likeText),
                        builder.like(contentJoin.get("title"), likeText)
                ));
                query.distinct(true);
            }

            if (statusValue != null && !statusValue.isBlank()) {
                predicates.add(builder.equal(root.get("status"), resolveCommentStatus(statusValue)));
            }

            return builder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private RoleType resolveRole(String roleValue) {
        try {
            return RoleType.valueOf(roleValue.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new AppException(HttpStatus.BAD_REQUEST, "用户角色不正确");
        }
    }

    private UserStatus resolveUserStatus(String statusValue) {
        try {
            return UserStatus.valueOf(statusValue.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new AppException(HttpStatus.BAD_REQUEST, "用户状态不正确");
        }
    }

    private CommentStatus resolveCommentStatus(String statusValue) {
        try {
            return CommentStatus.valueOf(statusValue.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new AppException(HttpStatus.BAD_REQUEST, "评论状态不正确");
        }
    }
}
