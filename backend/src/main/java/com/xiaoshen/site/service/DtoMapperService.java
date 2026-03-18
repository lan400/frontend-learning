package com.xiaoshen.site.service;

import com.xiaoshen.site.dto.CommentDtos;
import com.xiaoshen.site.dto.ContentDtos;
import com.xiaoshen.site.dto.UserDtos;
import com.xiaoshen.site.entity.Category;
import com.xiaoshen.site.entity.Comment;
import com.xiaoshen.site.entity.Content;
import com.xiaoshen.site.entity.ContentVisibility;
import com.xiaoshen.site.entity.MediaFile;
import com.xiaoshen.site.entity.Tag;
import com.xiaoshen.site.entity.UserAccount;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class DtoMapperService {

    public UserDtos.UserResponse toUserResponse(UserAccount user) {
        if (user == null) {
            return null;
        }
        return new UserDtos.UserResponse(
                user.getId(),
                user.getUsername(),
                user.getNickname(),
                user.getAvatarUrl(),
                user.getBio(),
                user.getRole().name(),
                user.getStatus().name(),
                user.getCreatedAt()
        );
    }

    public UserDtos.MyCommentResponse toMyCommentResponse(Comment comment) {
        return new UserDtos.MyCommentResponse(
                comment.getId(),
                comment.getBody(),
                comment.getContent().getTitle(),
                comment.getCreatedAt()
        );
    }

    public ContentDtos.CategoryResponse toCategoryResponse(Category category) {
        if (category == null) {
            return null;
        }
        return new ContentDtos.CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription(),
                category.getSortOrder(),
                category.getEnabled()
        );
    }

    public ContentDtos.TagResponse toTagResponse(Tag tag) {
        return new ContentDtos.TagResponse(tag.getId(), tag.getName());
    }

    public ContentDtos.MediaResponse toMediaResponse(MediaFile mediaFile) {
        return new ContentDtos.MediaResponse(
                mediaFile.getId(),
                mediaFile.getFileName(),
                mediaFile.getOriginalName(),
                mediaFile.getUrl(),
                mediaFile.getType().name(),
                mediaFile.getFileSize()
        );
    }

    public ContentDtos.ContentSummary toContentSummary(Content content) {
        return new ContentDtos.ContentSummary(
                content.getId(),
                content.getTitle(),
                content.getSummary(),
                content.getPlainText(),
                content.getCoverImage(),
                content.getVisibility().name(),
                visibilityLabel(content.getVisibility()),
                content.getCreatedAt(),
                content.getPublishedAt(),
                content.getViewCount(),
                content.getLikeCount(),
                content.getFavoriteCount(),
                content.getCommentCount(),
                content.getAuthor().getId(),
                content.getAuthor().getNickname(),
                toCategoryResponse(content.getCategory()),
                content.getTags()
                        .stream()
                        .sorted(Comparator.comparing(Tag::getName))
                        .map(this::toTagResponse)
                        .toList()
        );
    }

    public ContentDtos.ContentDetail toContentDetail(Content content,
                                                     List<ContentDtos.MediaResponse> mediaFiles,
                                                     boolean liked,
                                                     boolean favorited,
                                                     List<CommentDtos.CommentResponse> comments) {
        return new ContentDtos.ContentDetail(
                content.getId(),
                content.getTitle(),
                content.getSummary(),
                content.getHtmlContent(),
                content.getPlainText(),
                content.getCoverImage(),
                content.getVisibility().name(),
                visibilityLabel(content.getVisibility()),
                content.getCreatedAt(),
                content.getPublishedAt(),
                content.getViewCount(),
                content.getLikeCount(),
                content.getFavoriteCount(),
                content.getCommentCount(),
                content.getAuthor().getId(),
                content.getAuthor().getNickname(),
                toCategoryResponse(content.getCategory()),
                content.getTags()
                        .stream()
                        .sorted(Comparator.comparing(Tag::getName))
                        .map(this::toTagResponse)
                        .toList(),
                mediaFiles,
                liked,
                favorited,
                comments
        );
    }

    public CommentDtos.CommentResponse toCommentResponse(Comment comment,
                                                         String replyToNickname,
                                                         List<CommentDtos.CommentResponse> replies) {
        return new CommentDtos.CommentResponse(
                comment.getId(),
                comment.getAuthor().getId(),
                comment.getAuthor().getNickname(),
                replyToNickname,
                comment.getBody(),
                comment.getStatus().name(),
                comment.getCreatedAt(),
                replies
        );
    }

    public CommentDtos.CommentAdminResponse toCommentAdminResponse(Comment comment) {
        return new CommentDtos.CommentAdminResponse(
                comment.getId(),
                comment.getAuthor().getId(),
                comment.getAuthor().getNickname(),
                comment.getContent().getTitle(),
                comment.getBody(),
                comment.getStatus().name(),
                comment.getCreatedAt()
        );
    }

    public String visibilityLabel(ContentVisibility visibility) {
        return switch (visibility) {
            case PUBLIC -> "公开";
            case PRIVATE -> "私密";
            case DRAFT -> "草稿";
        };
    }
}

