package com.xiaoshen.site.service;

import com.xiaoshen.site.dto.ContentDtos;
import com.xiaoshen.site.dto.PageResponse;
import com.xiaoshen.site.entity.Category;
import com.xiaoshen.site.entity.Content;
import com.xiaoshen.site.entity.ContentVisibility;
import com.xiaoshen.site.entity.MediaFile;
import com.xiaoshen.site.entity.RoleType;
import com.xiaoshen.site.entity.Tag;
import com.xiaoshen.site.entity.UserAccount;
import com.xiaoshen.site.exception.AppException;
import com.xiaoshen.site.repository.CategoryRepository;
import com.xiaoshen.site.repository.CommentRepository;
import com.xiaoshen.site.repository.ContentRepository;
import com.xiaoshen.site.repository.FavoriteRecordRepository;
import com.xiaoshen.site.repository.LikeRecordRepository;
import com.xiaoshen.site.repository.MediaFileRepository;
import com.xiaoshen.site.repository.TagRepository;
import com.xiaoshen.site.repository.UserAccountRepository;
import org.jsoup.Jsoup;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class ContentService {

    private final ContentRepository contentRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final MediaFileRepository mediaFileRepository;
    private final LikeRecordRepository likeRecordRepository;
    private final FavoriteRecordRepository favoriteRecordRepository;
    private final CommentRepository commentRepository;
    private final UserAccountRepository userAccountRepository;
    private final UserService userService;
    private final MediaService mediaService;
    private final CommentService commentService;
    private final DtoMapperService dtoMapperService;

    public ContentService(ContentRepository contentRepository,
                          CategoryRepository categoryRepository,
                          TagRepository tagRepository,
                          MediaFileRepository mediaFileRepository,
                          LikeRecordRepository likeRecordRepository,
                          FavoriteRecordRepository favoriteRecordRepository,
                          CommentRepository commentRepository,
                          UserAccountRepository userAccountRepository,
                          UserService userService,
                          MediaService mediaService,
                          CommentService commentService,
                          DtoMapperService dtoMapperService) {
        this.contentRepository = contentRepository;
        this.categoryRepository = categoryRepository;
        this.tagRepository = tagRepository;
        this.mediaFileRepository = mediaFileRepository;
        this.likeRecordRepository = likeRecordRepository;
        this.favoriteRecordRepository = favoriteRecordRepository;
        this.commentRepository = commentRepository;
        this.userAccountRepository = userAccountRepository;
        this.userService = userService;
        this.mediaService = mediaService;
        this.commentService = commentService;
        this.dtoMapperService = dtoMapperService;
    }

    @Transactional(readOnly = true)
    public ContentDtos.HomeResponse getHomeData() {
        UserAccount owner = userAccountRepository.findFirstByRoleOrderByIdAsc(RoleType.ADMIN).orElse(null);
        if (owner == null && !userAccountRepository.findAll().isEmpty()) {
            owner = userAccountRepository.findAll().get(0);
        }

        List<ContentDtos.ContentSummary> latest = contentRepository
                .findTop6ByVisibilityOrderByPublishedAtDescCreatedAtDesc(ContentVisibility.PUBLIC)
                .stream()
                .map(dtoMapperService::toContentSummary)
                .toList();

        List<ContentDtos.ContentSummary> featured = contentRepository
                .findTop3ByVisibilityOrderByLikeCountDescPublishedAtDesc(ContentVisibility.PUBLIC)
                .stream()
                .map(dtoMapperService::toContentSummary)
                .toList();

        ContentDtos.HomeStats stats = new ContentDtos.HomeStats(
                contentRepository.countByVisibility(ContentVisibility.PUBLIC),
                commentRepository.count(),
                categoryRepository.count()
        );

        return new ContentDtos.HomeResponse(
                dtoMapperService.toUserResponse(owner),
                stats,
                categoryRepository.findByEnabledTrueOrderBySortOrderAscIdDesc().stream()
                        .map(dtoMapperService::toCategoryResponse)
                        .toList(),
                latest,
                featured
        );
    }

    @Transactional(readOnly = true)
    public PageResponse<ContentDtos.ContentSummary> getPublicContents(String keyword, Long categoryId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Order.desc("publishedAt"), Sort.Order.desc("createdAt")));
        Page<Content> contentPage = contentRepository.findAll(
                buildContentSpecification(null, keyword, categoryId, ContentVisibility.PUBLIC),
                pageable
        );
        return new PageResponse<>(
                contentPage.getContent().stream().map(dtoMapperService::toContentSummary).toList(),
                contentPage.getTotalElements(),
                page,
                size
        );
    }

    @Transactional
    public ContentDtos.ContentDetail getPublicContentDetail(Long id) {
        Content content = contentRepository.findById(id)
                .filter(item -> item.getVisibility() == ContentVisibility.PUBLIC)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "公开内容不存在"));
        content.setViewCount(content.getViewCount() + 1);
        contentRepository.save(content);

        Optional<UserAccount> currentUser = userService.getCurrentUserOptional();
        boolean liked = currentUser.isPresent() && likeRecordRepository.findByUserIdAndContentId(currentUser.get().getId(), id).isPresent();
        boolean favorited = currentUser.isPresent() && favoriteRecordRepository.findByUserIdAndContentId(currentUser.get().getId(), id).isPresent();

        return dtoMapperService.toContentDetail(
                content,
                mediaService.getContentMedia(id),
                liked,
                favorited,
                commentService.getVisibleComments(id)
        );
    }

    @Transactional(readOnly = true)
    public PageResponse<ContentDtos.ContentSummary> getMyContents(String keyword, String visibilityValue, int page, int size) {
        UserAccount currentUser = userService.getCurrentUser();
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Order.desc("createdAt")));
        Page<Content> contentPage = contentRepository.findAll(
                buildContentSpecification(currentUser.getId(), keyword, null, resolveVisibility(visibilityValue)),
                pageable
        );
        return new PageResponse<>(
                contentPage.getContent().stream().map(dtoMapperService::toContentSummary).toList(),
                contentPage.getTotalElements(),
                page,
                size
        );
    }

    @Transactional(readOnly = true)
    public ContentDtos.ContentDetail getMyContent(Long id) {
        Content content = requireManageableContent(id);
        return dtoMapperService.toContentDetail(
                content,
                mediaService.getContentMedia(id),
                false,
                false,
                commentService.getVisibleComments(id)
        );
    }

    @Transactional
    public ContentDtos.ContentSummary createContent(ContentDtos.ContentRequest request) {
        UserAccount author = userService.getCurrentUser();
        Content content = new Content();
        content.setAuthor(author);
        applyRequest(content, request);
        contentRepository.save(content);
        attachMedia(content, request.mediaIds(), author);
        return dtoMapperService.toContentSummary(contentRepository.save(content));
    }

    @Transactional
    public ContentDtos.ContentSummary updateContent(Long id, ContentDtos.ContentRequest request) {
        Content content = requireManageableContent(id);
        applyRequest(content, request);
        contentRepository.save(content);
        attachMedia(content, request.mediaIds(), content.getAuthor());
        return dtoMapperService.toContentSummary(contentRepository.save(content));
    }

    @Transactional
    public void deleteOwnContent(Long id) {
        Content content = requireManageableContent(id);
        deleteContentGraph(content);
    }

    @Transactional(readOnly = true)
    public PageResponse<ContentDtos.ContentSummary> getAdminContents(String keyword,
                                                                     String visibilityValue,
                                                                     Long categoryId,
                                                                     int page,
                                                                     int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Order.desc("createdAt")));
        Page<Content> contentPage = contentRepository.findAll(
                buildContentSpecification(null, keyword, categoryId, resolveVisibility(visibilityValue)),
                pageable
        );
        return new PageResponse<>(
                contentPage.getContent().stream().map(dtoMapperService::toContentSummary).toList(),
                contentPage.getTotalElements(),
                page,
                size
        );
    }

    @Transactional
    public void deleteContentByAdmin(Long id) {
        Content content = contentRepository.findById(id)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "内容不存在"));
        deleteContentGraph(content);
    }

    @Transactional
    public ContentDtos.ContentSummary updateContentVisibility(Long id, String visibilityValue) {
        Content content = requireManageableContent(id);
        ContentVisibility visibility = resolveVisibility(visibilityValue);
        if (visibility == null) {
            throw new AppException(HttpStatus.BAD_REQUEST, "内容状态不能为空");
        }

        content.setVisibility(visibility);
        if (visibility == ContentVisibility.DRAFT) {
            content.setPublishedAt(null);
        } else if (content.getPublishedAt() == null) {
            content.setPublishedAt(LocalDateTime.now());
        }

        return dtoMapperService.toContentSummary(contentRepository.save(content));
    }

    private Specification<Content> buildContentSpecification(Long authorId,
                                                             String keyword,
                                                             Long categoryId,
                                                             ContentVisibility visibility) {
        return (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (authorId != null) {
                predicates.add(builder.equal(root.get("author").get("id"), authorId));
            }

            if (visibility != null) {
                predicates.add(builder.equal(root.get("visibility"), visibility));
            }

            if (categoryId != null) {
                predicates.add(builder.equal(root.get("category").get("id"), categoryId));
            }

            if (keyword != null && !keyword.isBlank()) {
                String likeText = "%" + keyword.trim() + "%";
                var tagJoin = root.join("tags", JoinType.LEFT);
                predicates.add(builder.or(
                        builder.like(root.get("title"), likeText),
                        builder.like(root.get("summary"), likeText),
                        builder.like(root.get("plainText"), likeText),
                        builder.like(tagJoin.get("name"), likeText)
                ));
                query.distinct(true);
            }

            return builder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private ContentVisibility resolveVisibility(String visibilityValue) {
        if (visibilityValue == null || visibilityValue.isBlank()) {
            return null;
        }

        try {
            return ContentVisibility.valueOf(visibilityValue.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new AppException(HttpStatus.BAD_REQUEST, "内容状态不正确");
        }
    }

    private Content requireManageableContent(Long id) {
        UserAccount currentUser = userService.getCurrentUser();
        Content content = contentRepository.findById(id)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "内容不存在"));
        if (!content.getAuthor().getId().equals(currentUser.getId()) && currentUser.getRole() != RoleType.ADMIN) {
            throw new AppException(HttpStatus.FORBIDDEN, "没有权限管理该内容");
        }
        return content;
    }

    private void applyRequest(Content content, ContentDtos.ContentRequest request) {
        content.setTitle(request.title().trim());
        content.setSummary(blankToNull(request.summary()));
        content.setHtmlContent(request.htmlContent().trim());
        content.setPlainText(Jsoup.parse(request.htmlContent()).text());
        content.setCoverImage(blankToNull(request.coverImage()));

        ContentVisibility visibility = request.visibility() == null || request.visibility().isBlank()
                ? ContentVisibility.PUBLIC
                : ContentVisibility.valueOf(request.visibility().trim().toUpperCase());
        content.setVisibility(visibility);

        if (visibility == ContentVisibility.DRAFT) {
            content.setPublishedAt(null);
        } else if (content.getPublishedAt() == null) {
            content.setPublishedAt(LocalDateTime.now());
        }

        Category category = null;
        if (request.categoryId() != null) {
            category = categoryRepository.findById(request.categoryId())
                    .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "分类不存在"));
        }
        content.setCategory(category);
        content.setTags(resolveTags(request.tagNames()));
    }

    private Set<Tag> resolveTags(List<String> tagNames) {
        if (tagNames == null || tagNames.isEmpty()) {
            return new LinkedHashSet<>();
        }

        List<String> normalizedNames = tagNames.stream()
                .filter(item -> item != null && !item.isBlank())
                .map(String::trim)
                .distinct()
                .toList();

        List<Tag> existingTags = tagRepository.findByNameIn(normalizedNames);
        Set<String> existingNameSet = existingTags.stream().map(Tag::getName).collect(java.util.stream.Collectors.toSet());

        List<Tag> newTags = normalizedNames.stream()
                .filter(name -> !existingNameSet.contains(name))
                .map(name -> {
                    Tag tag = new Tag();
                    tag.setName(name);
                    return tag;
                })
                .toList();

        if (!newTags.isEmpty()) {
            tagRepository.saveAll(newTags);
            existingTags = new ArrayList<>(existingTags);
            existingTags.addAll(newTags);
        }

        return new LinkedHashSet<>(existingTags);
    }

    private void attachMedia(Content content, List<Long> mediaIds, UserAccount owner) {
        List<MediaFile> oldMedia = mediaFileRepository.findByContentId(content.getId());
        oldMedia.forEach(item -> item.setContent(null));
        mediaFileRepository.saveAll(oldMedia);

        List<MediaFile> mediaFiles = mediaService.resolveOwnedMedia(owner, mediaIds);
        mediaFiles.forEach(item -> item.setContent(content));
        mediaFileRepository.saveAll(mediaFiles);
    }

    private void deleteContentGraph(Content content) {
        List<MediaFile> mediaFiles = mediaFileRepository.findByContentId(content.getId());
        mediaFiles.forEach(media -> media.setContent(null));
        mediaFileRepository.saveAll(mediaFiles);
        likeRecordRepository.deleteByContentId(content.getId());
        favoriteRecordRepository.deleteByContentId(content.getId());
        commentRepository.deleteByContentId(content.getId());
        contentRepository.delete(content);
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
