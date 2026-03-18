package com.xiaoshen.site.controller;

import com.xiaoshen.site.dto.ApiResponse;
import com.xiaoshen.site.service.InteractionService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/interactions/contents")
public class InteractionController {

    private final InteractionService interactionService;

    public InteractionController(InteractionService interactionService) {
        this.interactionService = interactionService;
    }

    @PostMapping("/{id}/like")
    public ApiResponse<Void> like(@PathVariable Long id) {
        interactionService.likeContent(id);
        return ApiResponse.ok("点赞成功", null);
    }

    @DeleteMapping("/{id}/like")
    public ApiResponse<Void> unlike(@PathVariable Long id) {
        interactionService.unlikeContent(id);
        return ApiResponse.ok("已取消点赞", null);
    }

    @PostMapping("/{id}/favorite")
    public ApiResponse<Void> favorite(@PathVariable Long id) {
        interactionService.favoriteContent(id);
        return ApiResponse.ok("收藏成功", null);
    }

    @DeleteMapping("/{id}/favorite")
    public ApiResponse<Void> unfavorite(@PathVariable Long id) {
        interactionService.unfavoriteContent(id);
        return ApiResponse.ok("已取消收藏", null);
    }
}

