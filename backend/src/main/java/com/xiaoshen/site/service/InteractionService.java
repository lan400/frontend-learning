package com.xiaoshen.site.service;

import com.xiaoshen.site.dto.ContentDtos;
import com.xiaoshen.site.entity.Content;
import com.xiaoshen.site.entity.ContentVisibility;
import com.xiaoshen.site.entity.FavoriteRecord;
import com.xiaoshen.site.entity.LikeRecord;
import com.xiaoshen.site.entity.UserAccount;
import com.xiaoshen.site.exception.AppException;
import com.xiaoshen.site.repository.ContentRepository;
import com.xiaoshen.site.repository.FavoriteRecordRepository;
import com.xiaoshen.site.repository.LikeRecordRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InteractionService {

    private final LikeRecordRepository likeRecordRepository;
    private final FavoriteRecordRepository favoriteRecordRepository;
    private final ContentRepository contentRepository;
    private final UserService userService;
    private final DtoMapperService dtoMapperService;

    public InteractionService(LikeRecordRepository likeRecordRepository,
                              FavoriteRecordRepository favoriteRecordRepository,
                              ContentRepository contentRepository,
                              UserService userService,
                              DtoMapperService dtoMapperService) {
        this.likeRecordRepository = likeRecordRepository;
        this.favoriteRecordRepository = favoriteRecordRepository;
        this.contentRepository = contentRepository;
        this.userService = userService;
        this.dtoMapperService = dtoMapperService;
    }

    @Transactional
    public void likeContent(Long contentId) {
        UserAccount user = userService.getCurrentUser();
        Content content = requirePublicContent(contentId);

        if (likeRecordRepository.findByUserIdAndContentId(user.getId(), contentId).isPresent()) {
            return;
        }

        LikeRecord likeRecord = new LikeRecord();
        likeRecord.setUser(user);
        likeRecord.setContent(content);
        likeRecordRepository.save(likeRecord);
        content.setLikeCount(content.getLikeCount() + 1);
        contentRepository.save(content);
    }

    @Transactional
    public void unlikeContent(Long contentId) {
        UserAccount user = userService.getCurrentUser();
        Content content = requirePublicContent(contentId);
        likeRecordRepository.findByUserIdAndContentId(user.getId(), contentId)
                .ifPresent(record -> {
                    likeRecordRepository.delete(record);
                    content.setLikeCount(Math.max(0, content.getLikeCount() - 1));
                    contentRepository.save(content);
                });
    }

    @Transactional
    public void favoriteContent(Long contentId) {
        UserAccount user = userService.getCurrentUser();
        Content content = requirePublicContent(contentId);

        if (favoriteRecordRepository.findByUserIdAndContentId(user.getId(), contentId).isPresent()) {
            return;
        }

        FavoriteRecord favoriteRecord = new FavoriteRecord();
        favoriteRecord.setUser(user);
        favoriteRecord.setContent(content);
        favoriteRecordRepository.save(favoriteRecord);
        content.setFavoriteCount(content.getFavoriteCount() + 1);
        contentRepository.save(content);
    }

    @Transactional
    public void unfavoriteContent(Long contentId) {
        UserAccount user = userService.getCurrentUser();
        Content content = requirePublicContent(contentId);
        favoriteRecordRepository.findByUserIdAndContentId(user.getId(), contentId)
                .ifPresent(record -> {
                    favoriteRecordRepository.delete(record);
                    content.setFavoriteCount(Math.max(0, content.getFavoriteCount() - 1));
                    contentRepository.save(content);
                });
    }

    @Transactional(readOnly = true)
    public List<ContentDtos.ContentSummary> getMyFavorites() {
        UserAccount user = userService.getCurrentUser();
        return favoriteRecordRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(FavoriteRecord::getContent)
                .map(dtoMapperService::toContentSummary)
                .toList();
    }

    @Transactional(readOnly = true)
    public boolean isLiked(Long userId, Long contentId) {
        return likeRecordRepository.findByUserIdAndContentId(userId, contentId).isPresent();
    }

    @Transactional(readOnly = true)
    public boolean isFavorited(Long userId, Long contentId) {
        return favoriteRecordRepository.findByUserIdAndContentId(userId, contentId).isPresent();
    }

    private Content requirePublicContent(Long contentId) {
        Content content = contentRepository.findById(contentId)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "内容不存在"));
        if (content.getVisibility() != ContentVisibility.PUBLIC) {
            throw new AppException(HttpStatus.FORBIDDEN, "当前内容不可互动");
        }
        return content;
    }
}

