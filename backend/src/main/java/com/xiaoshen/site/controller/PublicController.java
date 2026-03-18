package com.xiaoshen.site.controller;

import com.xiaoshen.site.dto.ApiResponse;
import com.xiaoshen.site.dto.ContentDtos;
import com.xiaoshen.site.dto.PageResponse;
import com.xiaoshen.site.service.CategoryService;
import com.xiaoshen.site.service.ContentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/public")
public class PublicController {

    private final ContentService contentService;
    private final CategoryService categoryService;

    public PublicController(ContentService contentService, CategoryService categoryService) {
        this.contentService = contentService;
        this.categoryService = categoryService;
    }

    @GetMapping("/home")
    public ApiResponse<ContentDtos.HomeResponse> home() {
        return ApiResponse.ok(contentService.getHomeData());
    }

    @GetMapping("/categories")
    public ApiResponse<List<ContentDtos.CategoryResponse>> categories() {
        return ApiResponse.ok(categoryService.getEnabledCategories());
    }

    @GetMapping("/contents")
    public ApiResponse<PageResponse<ContentDtos.ContentSummary>> contents(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size
    ) {
        return ApiResponse.ok(contentService.getPublicContents(keyword, categoryId, page, size));
    }

    @GetMapping("/contents/{id}")
    public ApiResponse<ContentDtos.ContentDetail> contentDetail(@PathVariable Long id) {
        return ApiResponse.ok(contentService.getPublicContentDetail(id));
    }
}

