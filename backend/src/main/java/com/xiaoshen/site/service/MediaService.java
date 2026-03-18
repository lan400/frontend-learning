package com.xiaoshen.site.service;

import com.xiaoshen.site.dto.ContentDtos;
import com.xiaoshen.site.entity.MediaFile;
import com.xiaoshen.site.entity.MediaType;
import com.xiaoshen.site.entity.RoleType;
import com.xiaoshen.site.entity.UserAccount;
import com.xiaoshen.site.exception.AppException;
import com.xiaoshen.site.repository.MediaFileRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Service
public class MediaService {

    private final MediaFileRepository mediaFileRepository;
    private final UserService userService;
    private final DtoMapperService dtoMapperService;

    @Value("${app.upload-dir}")
    private String uploadDir;

    @Value("${app.image-max-size}")
    private long imageMaxSize;

    @Value("${app.video-max-size}")
    private long videoMaxSize;

    public MediaService(MediaFileRepository mediaFileRepository,
                        UserService userService,
                        DtoMapperService dtoMapperService) {
        this.mediaFileRepository = mediaFileRepository;
        this.userService = userService;
        this.dtoMapperService = dtoMapperService;
    }

    @Transactional
    public ContentDtos.MediaResponse upload(MultipartFile file, String typeValue) {
        if (file == null || file.isEmpty()) {
            throw new AppException(HttpStatus.BAD_REQUEST, "上传文件不能为空");
        }

        MediaType mediaType = resolveMediaType(file, typeValue);
        validateFile(file, mediaType);
        UserAccount owner = userService.getCurrentUser();

        try {
            Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(uploadPath);

            String originalName = file.getOriginalFilename() == null ? "file" : file.getOriginalFilename();
            String extension = "";
            int dotIndex = originalName.lastIndexOf('.');
            if (dotIndex >= 0) {
                extension = originalName.substring(dotIndex);
            }
            String storedName = UUID.randomUUID() + extension;
            Path storedPath = uploadPath.resolve(storedName);
            Files.copy(file.getInputStream(), storedPath, StandardCopyOption.REPLACE_EXISTING);

            MediaFile mediaFile = new MediaFile();
            mediaFile.setOwner(owner);
            mediaFile.setType(mediaType);
            mediaFile.setFileSize(file.getSize());
            mediaFile.setFileName(storedName);
            mediaFile.setOriginalName(originalName);
            mediaFile.setUrl("/uploads/" + storedName);
            mediaFileRepository.save(mediaFile);

            return dtoMapperService.toMediaResponse(mediaFile);
        } catch (IOException exception) {
            throw new AppException(HttpStatus.INTERNAL_SERVER_ERROR, "文件保存失败");
        }
    }

    @Transactional(readOnly = true)
    public List<MediaFile> resolveOwnedMedia(UserAccount owner, Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }

        List<MediaFile> mediaFiles = mediaFileRepository.findByOwnerIdAndIdIn(owner.getId(), ids);
        if (mediaFiles.size() != ids.size()) {
            throw new AppException(HttpStatus.BAD_REQUEST, "存在无权限关联的媒体文件");
        }
        return mediaFiles;
    }

    @Transactional(readOnly = true)
    public List<ContentDtos.MediaResponse> getContentMedia(Long contentId) {
        return mediaFileRepository.findByContentId(contentId)
                .stream()
                .map(dtoMapperService::toMediaResponse)
                .toList();
    }

    @Transactional
    public void deleteMedia(Long id) {
        UserAccount currentUser = userService.getCurrentUser();
        MediaFile mediaFile = mediaFileRepository.findById(id)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "媒体文件不存在"));

        if (!mediaFile.getOwner().getId().equals(currentUser.getId()) && currentUser.getRole() != RoleType.ADMIN) {
            throw new AppException(HttpStatus.FORBIDDEN, "没有权限删除该媒体文件");
        }

        mediaFileRepository.delete(mediaFile);

        try {
            Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.deleteIfExists(uploadPath.resolve(mediaFile.getFileName()));
        } catch (IOException exception) {
            throw new AppException(HttpStatus.INTERNAL_SERVER_ERROR, "媒体文件删除失败");
        }
    }

    private MediaType resolveMediaType(MultipartFile file, String typeValue) {
        if (typeValue != null && !typeValue.isBlank()) {
            try {
                return MediaType.valueOf(typeValue.trim().toUpperCase());
            } catch (IllegalArgumentException exception) {
                throw new AppException(HttpStatus.BAD_REQUEST, "不支持的媒体类型");
            }
        }
        String contentType = file.getContentType();
        if (contentType != null && contentType.startsWith("video/")) {
            return MediaType.VIDEO;
        }
        return MediaType.IMAGE;
    }

    private void validateFile(MultipartFile file, MediaType mediaType) {
        String contentType = file.getContentType();
        if (mediaType == MediaType.IMAGE) {
            if (contentType == null || !contentType.startsWith("image/")) {
                throw new AppException(HttpStatus.BAD_REQUEST, "只允许上传图片文件");
            }
            if (file.getSize() > imageMaxSize) {
                throw new AppException(HttpStatus.BAD_REQUEST, "图片大小不能超过 10MB");
            }
        } else {
            if (contentType == null || !contentType.startsWith("video/")) {
                throw new AppException(HttpStatus.BAD_REQUEST, "只允许上传视频文件");
            }
            if (file.getSize() > videoMaxSize) {
                throw new AppException(HttpStatus.BAD_REQUEST, "视频大小不能超过 50MB");
            }
        }
    }
}
