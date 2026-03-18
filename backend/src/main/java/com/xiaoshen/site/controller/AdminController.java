package com.xiaoshen.site.controller;

import com.xiaoshen.site.dto.AdminDtos;
import com.xiaoshen.site.dto.ApiResponse;
import com.xiaoshen.site.dto.CommentDtos;
import com.xiaoshen.site.dto.ContentDtos;
import com.xiaoshen.site.dto.PageResponse;
import com.xiaoshen.site.dto.UserDtos;
import com.xiaoshen.site.service.AdminService;
import com.xiaoshen.site.service.CategoryService;
import com.xiaoshen.site.service.ContentService;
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
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final ContentService contentService;
    private final CategoryService categoryService;

    public AdminController(AdminService adminService,
                           ContentService contentService,
                           CategoryService categoryService) {
        this.adminService = adminService;
        this.contentService = contentService;
        this.categoryService = categoryService;
    }

    @GetMapping("/dashboard")
    public ApiResponse<AdminDtos.DashboardResponse> dashboard() {
        return ApiResponse.ok(adminService.getDashboard());
    }

    @GetMapping("/users")
    public ApiResponse<PageResponse<UserDtos.UserResponse>> users(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ApiResponse.ok(adminService.getUsers(keyword, role, status, page, size));
    }

    @PutMapping("/users/{id}/status")
    public ApiResponse<Void> updateUserStatus(@PathVariable Long id,
                                              @Valid @RequestBody AdminDtos.StatusUpdateRequest request) {
        adminService.updateUserStatus(id, request.status());
        return ApiResponse.ok("用户状态已更新", null);
    }

    @PutMapping("/users/{id}/role")
    public ApiResponse<Void> updateUserRole(@PathVariable Long id,
                                            @Valid @RequestBody AdminDtos.RoleUpdateRequest request) {
        adminService.updateUserRole(id, request.role());
        return ApiResponse.ok("用户角色已更新", null);
    }

    @GetMapping("/contents")
    public ApiResponse<PageResponse<ContentDtos.ContentSummary>> contents(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String visibility,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ApiResponse.ok(contentService.getAdminContents(keyword, visibility, categoryId, page, size));
    }

    @DeleteMapping("/contents/{id}")
    public ApiResponse<Void> deleteContent(@PathVariable Long id) {
        contentService.deleteContentByAdmin(id);
        adminService.logAction("DELETE_CONTENT", "CONTENT", id, "后台删除内容");
        return ApiResponse.ok("内容已删除", null);
    }

    @GetMapping("/comments")
    public ApiResponse<PageResponse<CommentDtos.CommentAdminResponse>> comments(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ApiResponse.ok(adminService.getComments(keyword, status, page, size));
    }

    @PutMapping("/comments/{id}/status")
    public ApiResponse<Void> updateCommentStatus(@PathVariable Long id,
                                                 @Valid @RequestBody AdminDtos.StatusUpdateRequest request) {
        adminService.updateCommentStatus(id, request.status());
        return ApiResponse.ok("评论状态已更新", null);
    }

    @DeleteMapping("/comments/{id}")
    public ApiResponse<Void> deleteComment(@PathVariable Long id) {
        adminService.deleteComment(id);
        return ApiResponse.ok("评论已删除", null);
    }

    @GetMapping("/categories")
    public ApiResponse<PageResponse<ContentDtos.CategoryResponse>> categories(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Boolean enabled,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ApiResponse.ok(categoryService.getAdminCategories(keyword, enabled, page, size));
    }

    @PostMapping("/categories")
    public ApiResponse<ContentDtos.CategoryResponse> createCategory(
            @Valid @RequestBody AdminDtos.CategoryRequest request) {
        ContentDtos.CategoryResponse response = categoryService.createCategory(request);
        adminService.logAction("CREATE_CATEGORY", "CATEGORY", response.id(), "新增分类");
        return ApiResponse.ok("分类已创建", response);
    }

    @PutMapping("/categories/{id}")
    public ApiResponse<ContentDtos.CategoryResponse> updateCategory(@PathVariable Long id,
                                                                    @Valid @RequestBody AdminDtos.CategoryRequest request) {
        ContentDtos.CategoryResponse response = categoryService.updateCategory(id, request);
        adminService.logAction("UPDATE_CATEGORY", "CATEGORY", id, "更新分类");
        return ApiResponse.ok("分类已更新", response);
    }

    @DeleteMapping("/categories/{id}")
    public ApiResponse<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        adminService.logAction("DELETE_CATEGORY", "CATEGORY", id, "删除分类");
        return ApiResponse.ok("分类已删除", null);
    }
}
