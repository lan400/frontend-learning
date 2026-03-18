package com.xiaoshen.site.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public final class UserDtos {

    private UserDtos() {
    }

    public record ProfileRequest(
            @NotBlank(message = "昵称不能为空")
            @Size(max = 32, message = "昵称最多 32 个字符")
            String nickname,
            @Size(max = 255, message = "头像地址过长")
            String avatarUrl,
            @Size(max = 500, message = "简介最多 500 个字符")
            String bio
    ) {
    }

    public record UserResponse(
            Long id,
            String username,
            String nickname,
            String avatarUrl,
            String bio,
            String role,
            String status,
            LocalDateTime createdAt
    ) {
    }

    public record MyCommentResponse(
            Long id,
            String body,
            String contentTitle,
            LocalDateTime createdAt
    ) {
    }
}

