package com.xiaoshen.site.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

public final class CommentDtos {

    private CommentDtos() {
    }

    public record CommentRequest(
            @NotNull(message = "内容编号不能为空")
            Long contentId,
            Long parentId,
            @NotBlank(message = "评论内容不能为空")
            @Size(max = 1000, message = "评论内容最多 1000 个字符")
            String body
    ) {
    }

    public record CommentResponse(
            Long id,
            Long authorId,
            String authorNickname,
            String replyToNickname,
            String body,
            String status,
            LocalDateTime createdAt,
            List<CommentResponse> replies
    ) {
    }

    public record CommentAdminResponse(
            Long id,
            Long authorId,
            String authorNickname,
            String contentTitle,
            String body,
            String status,
            LocalDateTime createdAt
    ) {
    }
}

