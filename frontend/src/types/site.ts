export interface ApiEnvelope<T> {
  success: boolean;
  message?: string;
  data: T;
}

export type UserRole = 'USER' | 'ADMIN';
export type UserStatus = 'ACTIVE' | 'BLOCKED';
export type Visibility = 'PUBLIC' | 'PRIVATE' | 'DRAFT';
export type CommentStatus = 'APPROVED' | 'HIDDEN';
export type MediaType = 'IMAGE' | 'VIDEO';

export interface Category {
  id: number;
  name: string;
  description?: string;
  sortOrder?: number;
  enabled?: boolean;
}

export interface Tag {
  id?: number;
  name: string;
}

export interface UserProfile {
  id: number;
  username: string;
  nickname: string;
  avatarUrl?: string;
  bio?: string;
  role: UserRole;
  status?: UserStatus;
  createdAt?: string;
}

export interface AuthPayload {
  token: string;
  user: UserProfile;
}

export interface MediaFile {
  id: number;
  url: string;
  type: MediaType;
  fileName?: string;
  originalName?: string;
  fileSize?: number;
  createdAt?: string;
}

export interface ContentAuthor {
  id?: number;
  nickname?: string;
}

export interface ContentListItem {
  id: number;
  title: string;
  summary?: string;
  plainText?: string;
  htmlContent?: string;
  coverImage?: string;
  visibility: Visibility;
  visibilityLabel?: string;
  createdAt?: string;
  publishedAt?: string;
  updatedAt?: string;
  viewCount?: number;
  likeCount?: number;
  favoriteCount?: number;
  commentCount?: number;
  authorId?: number;
  authorNickname?: string;
  author?: ContentAuthor;
  category?: Category | null;
  tags?: Array<Tag | string>;
  liked?: boolean;
  favorited?: boolean;
  mediaFiles?: MediaFile[];
}

export interface CommentItem {
  id: number;
  body: string;
  createdAt?: string;
  authorId?: number;
  authorNickname: string;
  replyToNickname?: string;
  parentId?: number | null;
  status?: CommentStatus;
  replies?: CommentItem[];
  contentId?: number;
  contentTitle?: string;
}

export interface ContentDetail extends ContentListItem {
  htmlContent: string;
  comments: CommentItem[];
  mediaFiles: MediaFile[];
  liked: boolean;
  favorited: boolean;
}

export interface HomeStats {
  contentCount: number;
  commentCount: number;
  categoryCount: number;
}

export interface HomeData {
  owner: UserProfile | null;
  stats: HomeStats | null;
  categories: Category[];
  latest: ContentListItem[];
  featured: ContentListItem[];
}

export interface PaginationResult<T> {
  items: T[];
  total: number;
  page?: number;
  size?: number;
}

export interface ProfilePayload {
  nickname: string;
  avatarUrl?: string;
  bio?: string;
}

export interface ContentPayload {
  title: string;
  summary?: string;
  htmlContent: string;
  coverImage?: string;
  categoryId?: number | '' | null;
  visibility: Visibility;
  mediaIds?: number[];
  tagNames?: string[];
}

export interface CommentPayload {
  contentId: number;
  parentId?: number;
  body: string;
}

export interface CategoryPayload {
  name: string;
  description?: string;
  sortOrder?: number;
  enabled: boolean;
}

export interface AdminDashboardData {
  userCount: number;
  contentCount: number;
  commentCount: number;
  categoryCount: number;
}

export interface ContentFilters {
  keyword?: string;
  categoryId?: number | string;
  visibility?: Visibility;
  page?: number;
  size?: number;
}

export interface UserFilters {
  keyword?: string;
  role?: UserRole | '';
  status?: UserStatus | '';
  page?: number;
  size?: number;
}

export interface CommentFilters {
  keyword?: string;
  status?: CommentStatus | '';
  page?: number;
  size?: number;
}

export interface CategoryFilters {
  keyword?: string;
  enabled?: boolean;
  page?: number;
  size?: number;
}
