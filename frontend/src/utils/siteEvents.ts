import type { ContentListItem } from '@/types/site';

const SITE_EVENT_NAME = 'xiaoshen:site-event';

export interface SiteEventDetail {
  type: string;
  actorId?: number | null;
  action?: string;
  content?: ContentListItem | null;
}

export function emitSiteEvent(detail: SiteEventDetail) {
  if (typeof window === 'undefined') {
    return;
  }

  window.dispatchEvent(new CustomEvent<SiteEventDetail>(SITE_EVENT_NAME, { detail }));
}

export function subscribeSiteEvent(handler: (detail: SiteEventDetail) => void) {
  if (typeof window === 'undefined') {
    return () => {};
  }

  const listener = (event: Event) => {
    handler((event as CustomEvent<SiteEventDetail>).detail);
  };

  window.addEventListener(SITE_EVENT_NAME, listener);
  return () => window.removeEventListener(SITE_EVENT_NAME, listener);
}

export function toContentSnapshot(content: ContentListItem | null | undefined) {
  if (!content) {
    return null;
  }

  return {
    id: content.id,
    title: content.title,
    summary: content.summary,
    plainText: content.plainText,
    coverImage: content.coverImage,
    visibility: content.visibility,
    visibilityLabel: content.visibilityLabel,
    createdAt: content.createdAt,
    publishedAt: content.publishedAt,
    viewCount: content.viewCount,
    likeCount: content.likeCount ?? 0,
    favoriteCount: content.favoriteCount ?? 0,
    commentCount: content.commentCount ?? 0,
    authorId: content.authorId,
    authorNickname: content.authorNickname,
    category: content.category,
    tags: content.tags ?? [],
    liked: content.liked,
    favorited: content.favorited,
  } satisfies ContentListItem;
}

export function patchContentItem(target: ContentListItem, snapshot: ContentListItem | null) {
  if (!target || !snapshot || target.id !== snapshot.id) {
    return;
  }

  Object.assign(target, {
    title: snapshot.title ?? target.title,
    summary: snapshot.summary ?? target.summary,
    plainText: snapshot.plainText ?? target.plainText,
    coverImage: snapshot.coverImage ?? target.coverImage,
    visibility: snapshot.visibility ?? target.visibility,
    visibilityLabel: snapshot.visibilityLabel ?? target.visibilityLabel,
    createdAt: snapshot.createdAt ?? target.createdAt,
    publishedAt: snapshot.publishedAt ?? target.publishedAt,
    viewCount: snapshot.viewCount ?? target.viewCount,
    likeCount: snapshot.likeCount ?? target.likeCount,
    favoriteCount: snapshot.favoriteCount ?? target.favoriteCount,
    commentCount: snapshot.commentCount ?? target.commentCount,
    authorId: snapshot.authorId ?? target.authorId,
    authorNickname: snapshot.authorNickname ?? target.authorNickname,
    category: snapshot.category ?? target.category,
    tags: snapshot.tags ?? target.tags,
  });

  if (typeof snapshot.liked === 'boolean') {
    target.liked = snapshot.liked;
  }

  if (typeof snapshot.favorited === 'boolean') {
    target.favorited = snapshot.favorited;
  }
}

export function patchContentList(items: ContentListItem[], snapshot: ContentListItem | null) {
  items.forEach((item) => patchContentItem(item, snapshot));
}
