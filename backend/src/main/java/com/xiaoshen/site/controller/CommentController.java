package com.xiaoshen.site.controller;

import com.xiaoshen.site.dto.ApiResponse;
import com.xiaoshen.site.dto.CommentDtos;
import com.xiaoshen.site.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping
    public ApiResponse<CommentDtos.CommentResponse> createComment(@Valid @RequestBody CommentDtos.CommentRequest request) {
        return ApiResponse.ok("评论已发布", commentService.createComment(request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteComment(@PathVariable Long id) {
        commentService.deleteComment(id);
        return ApiResponse.ok("评论已删除", null);
    }
}

