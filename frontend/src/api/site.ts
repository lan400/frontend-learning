import apiClient from './client';
import type {
  AdminDashboardData,
  AuthPayload,
  Category,
  CategoryFilters,
  CategoryPayload,
  CommentFilters,
  CommentItem,
  CommentPayload,
  ContentDetail,
  ContentFilters,
  ContentListItem,
  ContentPayload,
  HomeData,
  MediaFile,
  PaginationResult,
  ProfilePayload,
  UserFilters,
  UserProfile,
  UserRole,
  UserStatus,
  Visibility,
} from '@/types/site';

export function getHomeData() {
  return apiClient.get<HomeData>('/public/home');
}

export function getCategories() {
  return apiClient.get<Category[]>('/public/categories');
}

export function getPublicContents(params?: ContentFilters) {
  return apiClient.get<PaginationResult<ContentListItem>>('/public/contents', { params });
}

export function getContentDetail(id: number | string) {
  return apiClient.get<ContentDetail>(`/public/contents/${id}`);
}

export function getProfile() {
  return apiClient.get<UserProfile>('/user/profile');
}

export function updateProfile(payload: ProfilePayload) {
  return apiClient.put<UserProfile, ProfilePayload>('/user/profile', payload);
}

export function getMyContents(params?: ContentFilters) {
  return apiClient.get<PaginationResult<ContentListItem>>('/user/contents', { params });
}

export function getMyContent(id: number | string) {
  return apiClient.get<ContentDetail>(`/user/contents/${id}`);
}

export function createContent(payload: ContentPayload) {
  return apiClient.post<ContentDetail, ContentPayload>('/user/contents', payload);
}

export function updateContent(id: number | string, payload: ContentPayload) {
  return apiClient.put<ContentDetail, ContentPayload>(`/user/contents/${id}`, payload);
}

export function updateMyContentVisibility(id: number | string, visibility: Visibility) {
  return apiClient.put<ContentDetail, { visibility: Visibility }>(
    `/user/contents/${id}/visibility`,
    { visibility },
  );
}

export function deleteMyContent(id: number | string) {
  return apiClient.delete<null>(`/user/contents/${id}`);
}

export function getMyFavorites() {
  return apiClient.get<ContentListItem[]>('/user/favorites');
}

export function getMyComments() {
  return apiClient.get<CommentItem[]>('/user/comments');
}

export function createComment(payload: CommentPayload) {
  return apiClient.post<CommentItem, CommentPayload>('/comments', payload);
}

export function deleteComment(id: number | string) {
  return apiClient.delete<null>(`/comments/${id}`);
}

export function likeContent(id: number | string) {
  return apiClient.post<null>(`/interactions/contents/${id}/like`);
}

export function unlikeContent(id: number | string) {
  return apiClient.delete<null>(`/interactions/contents/${id}/like`);
}

export function favoriteContent(id: number | string) {
  return apiClient.post<null>(`/interactions/contents/${id}/favorite`);
}

export function unfavoriteContent(id: number | string) {
  return apiClient.delete<null>(`/interactions/contents/${id}/favorite`);
}

export function uploadMedia(formData: FormData) {
  return apiClient.post<MediaFile, FormData>('/media/upload', formData, {
    headers: {
      'Content-Type': 'multipart/form-data',
    },
  });
}

export function deleteMedia(id: number | string) {
  return apiClient.delete<null>(`/media/${id}`);
}

export function getAdminDashboard() {
  return apiClient.get<AdminDashboardData>('/admin/dashboard');
}

export function getAdminUsers(params?: UserFilters) {
  return apiClient.get<PaginationResult<UserProfile>>('/admin/users', { params });
}

export function updateAdminUserStatus(id: number | string, status: UserStatus) {
  return apiClient.put<UserProfile, { status: UserStatus }>(`/admin/users/${id}/status`, {
    status,
  });
}

export function updateAdminUserRole(id: number | string, role: UserRole) {
  return apiClient.put<UserProfile, { role: UserRole }>(`/admin/users/${id}/role`, {
    role,
  });
}

export function getAdminContents(params?: ContentFilters) {
  return apiClient.get<PaginationResult<ContentListItem>>('/admin/contents', { params });
}

export function deleteAdminContent(id: number | string) {
  return apiClient.delete<null>(`/admin/contents/${id}`);
}

export function getAdminComments(params?: CommentFilters) {
  return apiClient.get<PaginationResult<CommentItem>>('/admin/comments', { params });
}

export function updateAdminCommentStatus(id: number | string, status: 'APPROVED' | 'HIDDEN') {
  return apiClient.put<CommentItem, { status: 'APPROVED' | 'HIDDEN' }>(
    `/admin/comments/${id}/status`,
    { status },
  );
}

export function deleteAdminComment(id: number | string) {
  return apiClient.delete<null>(`/admin/comments/${id}`);
}

export function getAdminCategories(params?: CategoryFilters) {
  return apiClient.get<PaginationResult<Category>>('/admin/categories', { params });
}

export function createAdminCategory(payload: CategoryPayload) {
  return apiClient.post<Category, CategoryPayload>('/admin/categories', payload);
}

export function updateAdminCategory(id: number | string, payload: CategoryPayload) {
  return apiClient.put<Category, CategoryPayload>(`/admin/categories/${id}`, payload);
}

export function deleteAdminCategory(id: number | string) {
  return apiClient.delete<null>(`/admin/categories/${id}`);
}

export function login(payload: { username: string; password: string }) {
  return apiClient.post<AuthPayload, { username: string; password: string }>('/auth/login', payload);
}

export function register(payload: { username: string; nickname: string; password: string }) {
  return apiClient.post<AuthPayload, { username: string; nickname: string; password: string }>(
    '/auth/register',
    payload,
  );
}

export function fetchMe() {
  return apiClient.get<UserProfile>('/auth/me');
}
