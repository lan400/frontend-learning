package com.xiaoshen.site.service;

import com.xiaoshen.site.dto.AdminDtos;
import com.xiaoshen.site.dto.ContentDtos;
import com.xiaoshen.site.dto.PageResponse;
import com.xiaoshen.site.entity.Category;
import com.xiaoshen.site.entity.Content;
import com.xiaoshen.site.exception.AppException;
import com.xiaoshen.site.repository.CategoryRepository;
import com.xiaoshen.site.repository.ContentRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ContentRepository contentRepository;
    private final DtoMapperService dtoMapperService;

    public CategoryService(CategoryRepository categoryRepository,
                           ContentRepository contentRepository,
                           DtoMapperService dtoMapperService) {
        this.categoryRepository = categoryRepository;
        this.contentRepository = contentRepository;
        this.dtoMapperService = dtoMapperService;
    }

    @Transactional(readOnly = true)
    public List<ContentDtos.CategoryResponse> getEnabledCategories() {
        return categoryRepository.findByEnabledTrueOrderBySortOrderAscIdDesc()
                .stream()
                .map(dtoMapperService::toCategoryResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ContentDtos.CategoryResponse> getAllCategories() {
        return categoryRepository.findAllByOrderBySortOrderAscIdDesc()
                .stream()
                .map(dtoMapperService::toCategoryResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PageResponse<ContentDtos.CategoryResponse> getAdminCategories(String keyword, Boolean enabled, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Order.asc("sortOrder"), Sort.Order.desc("id")));
        Page<Category> categoryPage = categoryRepository.findAll(buildCategorySpecification(keyword, enabled), pageable);
        return new PageResponse<>(
                categoryPage.getContent().stream().map(dtoMapperService::toCategoryResponse).toList(),
                categoryPage.getTotalElements(),
                page,
                size
        );
    }

    @Transactional(readOnly = true)
    public Category requireCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "分类不存在"));
    }

    @Transactional
    public ContentDtos.CategoryResponse createCategory(AdminDtos.CategoryRequest request) {
        categoryRepository.findByName(request.name().trim()).ifPresent(existing -> {
            throw new AppException(HttpStatus.BAD_REQUEST, "分类名已存在");
        });
        Category category = new Category();
        applyRequest(category, request);
        return dtoMapperService.toCategoryResponse(categoryRepository.save(category));
    }

    @Transactional
    public ContentDtos.CategoryResponse updateCategory(Long id, AdminDtos.CategoryRequest request) {
        Category category = requireCategory(id);
        categoryRepository.findByName(request.name().trim())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new AppException(HttpStatus.BAD_REQUEST, "分类名已存在");
                });
        applyRequest(category, request);
        return dtoMapperService.toCategoryResponse(categoryRepository.save(category));
    }

    @Transactional
    public void deleteCategory(Long id) {
        Category category = requireCategory(id);
        List<Content> contents = contentRepository.findByCategoryId(id);
        contents.forEach(content -> content.setCategory(null));
        contentRepository.saveAll(contents);
        categoryRepository.delete(category);
    }

    private void applyRequest(Category category, AdminDtos.CategoryRequest request) {
        category.setName(request.name().trim());
        category.setDescription(blankToNull(request.description()));
        category.setSortOrder(request.sortOrder());
        category.setEnabled(request.enabled());
    }

    private Specification<Category> buildCategorySpecification(String keyword, Boolean enabled) {
        return (root, query, builder) -> {
            List<Predicate> predicates = new java.util.ArrayList<>();

            if (keyword != null && !keyword.isBlank()) {
                String likeText = "%" + keyword.trim() + "%";
                predicates.add(builder.or(
                        builder.like(root.get("name"), likeText),
                        builder.like(root.get("description"), likeText)
                ));
            }

            if (enabled != null) {
                predicates.add(builder.equal(root.get("enabled"), enabled));
            }

            return builder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
