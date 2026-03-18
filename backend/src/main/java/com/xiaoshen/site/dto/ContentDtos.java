package com.xiaoshen.site.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

public final class ContentDtos {

    private ContentDtos() {
    }

    public record CategoryResponse(
            Long id,
            String name,
            String description,
            Integer sortOrder,
            Boolean enabled
    ) {
    }

    public record TagResponse(Long id, String name) {
    }

    public record MediaResponse(
            Long id,
            String fileName,
            String originalName,
            String url,
            String type,
            Long fileSize
    ) {
    }

    public record ContentRequest(
            @NotBlank(message = "标题不能为空")
            @Size(max = 120, message = "标题最多 120 个字符")
            String title,
            @Size(max = 300, message = "摘要最多 300 个字符")
            String summary,
            @NotBlank(message = "正文不能为空")
            String htmlContent,
            String coverImage,
            Long categoryId,
            String visibility,
            List<String> tagNames,
            List<Long> mediaIds
    ) {
    }

    public record VisibilityUpdateRequest(
            @NotBlank(message = "内容状态不能为空")
            String visibility
    ) {
    }

    public record ContentSummary(
            Long id,
            String title,
            String summary,
            String plainText,
            String coverImage,
            String visibility,
            String visibilityLabel,
            LocalDateTime createdAt,
            LocalDateTime publishedAt,
            Long viewCount,
            Long likeCount,
            Long favoriteCount,
            Long commentCount,
            Long authorId,
            String authorNickname,
            CategoryResponse category,
            List<TagResponse> tags
    ) {
    }

    public record ContentDetail(
            Long id,
            String title,
            String summary,
            String htmlContent,
            String plainText,
            String coverImage,
            String visibility,
            String visibilityLabel,
            LocalDateTime createdAt,
            LocalDateTime publishedAt,
            Long viewCount,
            Long likeCount,
            Long favoriteCount,
            Long commentCount,
            Long authorId,
            String authorNickname,
            CategoryResponse category,
            List<TagResponse> tags,
            List<MediaResponse> mediaFiles,
            boolean liked,
            boolean favorited,
            List<CommentDtos.CommentResponse> comments
    ) {
    }

    public record HomeStats(long contentCount, long commentCount, long categoryCount) {
    }

    public record HomeResponse(
            UserDtos.UserResponse owner,
            HomeStats stats,
            List<CategoryResponse> categories,
            List<ContentSummary> latest,
            List<ContentSummary> featured
    ) {
    }
}
