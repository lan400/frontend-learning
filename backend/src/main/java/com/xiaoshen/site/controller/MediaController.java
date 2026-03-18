package com.xiaoshen.site.controller;

import com.xiaoshen.site.dto.ApiResponse;
import com.xiaoshen.site.dto.ContentDtos;
import com.xiaoshen.site.service.MediaService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/media")
public class MediaController {

    private final MediaService mediaService;

    public MediaController(MediaService mediaService) {
        this.mediaService = mediaService;
    }

    @PostMapping("/upload")
    public ApiResponse<ContentDtos.MediaResponse> upload(@RequestParam("file") MultipartFile file,
                                                         @RequestParam(required = false) String type) {
        return ApiResponse.ok("上传成功", mediaService.upload(file, type));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        mediaService.deleteMedia(id);
        return ApiResponse.ok("媒体文件已删除", null);
    }
}
