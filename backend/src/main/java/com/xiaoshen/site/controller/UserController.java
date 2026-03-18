package com.xiaoshen.site.controller;

import com.xiaoshen.site.dto.ApiResponse;
import com.xiaoshen.site.dto.ContentDtos;
import com.xiaoshen.site.dto.PageResponse;
import com.xiaoshen.site.dto.UserDtos;
import com.xiaoshen.site.service.ContentService;
import com.xiaoshen.site.service.InteractionService;
import com.xiaoshen.site.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;
    private final ContentService contentService;
    private final InteractionService interactionService;

    public UserController(UserService userService,
                          ContentService contentService,
                          InteractionService interactionService) {
        this.userService = userService;
        this.contentService = contentService;
        this.interactionService = interactionService;
    }

    @GetMapping("/profile")
    public ApiResponse<UserDtos.UserResponse> profile() {
        return ApiResponse.ok(userService.getProfile());
    }

    @PutMapping("/profile")
    public ApiResponse<UserDtos.UserResponse> updateProfile(@Valid @RequestBody UserDtos.ProfileRequest request) {
        return ApiResponse.ok("资料已更新", userService.updateProfile(request));
    }

    @GetMapping("/contents")
    public ApiResponse<PageResponse<ContentDtos.ContentSummary>> myContents(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String visibility,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ApiResponse.ok(contentService.getMyContents(keyword, visibility, page, size));
    }

    @GetMapping("/contents/{id}")
    public ApiResponse<ContentDtos.ContentDetail> myContent(@PathVariable Long id) {
        return ApiResponse.ok(contentService.getMyContent(id));
    }

    @PostMapping("/contents")
    public ApiResponse<ContentDtos.ContentSummary> createContent(@Valid @RequestBody ContentDtos.ContentRequest request) {
        return ApiResponse.ok("内容已创建", contentService.createContent(request));
    }

    @PutMapping("/contents/{id}")
    public ApiResponse<ContentDtos.ContentSummary> updateContent(@PathVariable Long id,
                                                                 @Valid @RequestBody ContentDtos.ContentRequest request) {
        return ApiResponse.ok("内容已更新", contentService.updateContent(id, request));
    }

    @PutMapping("/contents/{id}/visibility")
    public ApiResponse<ContentDtos.ContentSummary> updateContentVisibility(@PathVariable Long id,
                                                                           @Valid @RequestBody ContentDtos.VisibilityUpdateRequest request) {
        return ApiResponse.ok("内容状态已更新", contentService.updateContentVisibility(id, request.visibility()));
    }

    @DeleteMapping("/contents/{id}")
    public ApiResponse<Void> deleteContent(@PathVariable Long id) {
        contentService.deleteOwnContent(id);
        return ApiResponse.ok("内容已删除", null);
    }

    @GetMapping("/favorites")
    public ApiResponse<List<ContentDtos.ContentSummary>> favorites() {
        return ApiResponse.ok(interactionService.getMyFavorites());
    }

    @GetMapping("/comments")
    public ApiResponse<List<UserDtos.MyCommentResponse>> myComments() {
        return ApiResponse.ok(userService.getMyComments());
    }
}
