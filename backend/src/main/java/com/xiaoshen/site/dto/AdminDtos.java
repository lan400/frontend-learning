package com.xiaoshen.site.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public final class AdminDtos {

    private AdminDtos() {
    }

    public record DashboardStats(
            long userCount,
            long contentCount,
            long commentCount,
            long recentPublishCount
    ) {
    }

    public record DashboardResponse(
            DashboardStats stats,
            List<ContentDtos.ContentSummary> recentContents,
            List<CommentDtos.CommentAdminResponse> recentComments
    ) {
    }

    public record StatusUpdateRequest(@NotBlank(message = "状态不能为空") String status) {
    }

    public record RoleUpdateRequest(@NotBlank(message = "角色不能为空") String role) {
    }

    public record CategoryRequest(
            @NotBlank(message = "分类名不能为空")
            @Size(max = 50, message = "分类名最多 50 个字符")
            String name,
            @Size(max = 200, message = "描述最多 200 个字符")
            String description,
            @NotNull(message = "排序值不能为空")
            Integer sortOrder,
            @NotNull(message = "状态不能为空")
            Boolean enabled
    ) {
    }
}
