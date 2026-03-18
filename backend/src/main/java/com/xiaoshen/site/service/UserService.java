package com.xiaoshen.site.service;

import com.xiaoshen.site.dto.UserDtos;
import com.xiaoshen.site.entity.UserAccount;
import com.xiaoshen.site.exception.AppException;
import com.xiaoshen.site.repository.CommentRepository;
import com.xiaoshen.site.repository.UserAccountRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserAccountRepository userAccountRepository;
    private final CommentRepository commentRepository;
    private final DtoMapperService dtoMapperService;

    public UserService(UserAccountRepository userAccountRepository,
                       CommentRepository commentRepository,
                       DtoMapperService dtoMapperService) {
        this.userAccountRepository = userAccountRepository;
        this.commentRepository = commentRepository;
        this.dtoMapperService = dtoMapperService;
    }

    @Transactional(readOnly = true)
    public Optional<UserAccount> getCurrentUserOptional() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return Optional.empty();
        }
        return userAccountRepository.findByUsername(authentication.getName());
    }

    @Transactional(readOnly = true)
    public UserAccount getCurrentUser() {
        return getCurrentUserOptional()
                .orElseThrow(() -> new AppException(HttpStatus.UNAUTHORIZED, "请先登录"));
    }

    @Transactional(readOnly = true)
    public UserDtos.UserResponse getProfile() {
        return dtoMapperService.toUserResponse(getCurrentUser());
    }

    @Transactional
    public UserDtos.UserResponse updateProfile(UserDtos.ProfileRequest request) {
        UserAccount userAccount = getCurrentUser();
        userAccount.setNickname(request.nickname().trim());
        userAccount.setAvatarUrl(blankToNull(request.avatarUrl()));
        userAccount.setBio(blankToNull(request.bio()));
        return dtoMapperService.toUserResponse(userAccountRepository.save(userAccount));
    }

    @Transactional(readOnly = true)
    public List<UserDtos.MyCommentResponse> getMyComments() {
        return commentRepository.findByAuthorIdOrderByCreatedAtDesc(getCurrentUser().getId())
                .stream()
                .map(dtoMapperService::toMyCommentResponse)
                .toList();
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}

