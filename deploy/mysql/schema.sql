CREATE DATABASE IF NOT EXISTS xiaoshen_site
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE xiaoshen_site;

CREATE TABLE IF NOT EXISTS users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  created_at DATETIME(6) NULL,
  updated_at DATETIME(6) NULL,
  username VARCHAR(32) NOT NULL UNIQUE,
  nickname VARCHAR(32) NOT NULL,
  password VARCHAR(120) NOT NULL,
  avatar_url VARCHAR(255) NULL,
  bio VARCHAR(500) NULL,
  role VARCHAR(16) NOT NULL,
  status VARCHAR(16) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS categories (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  created_at DATETIME(6) NULL,
  updated_at DATETIME(6) NULL,
  name VARCHAR(50) NOT NULL UNIQUE,
  description VARCHAR(200) NULL,
  sort_order INT NOT NULL DEFAULT 0,
  enabled BIT(1) NOT NULL DEFAULT b'1'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS tags (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  created_at DATETIME(6) NULL,
  updated_at DATETIME(6) NULL,
  name VARCHAR(50) NOT NULL UNIQUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS contents (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  created_at DATETIME(6) NULL,
  updated_at DATETIME(6) NULL,
  title VARCHAR(120) NOT NULL,
  summary VARCHAR(300) NULL,
  cover_image VARCHAR(255) NULL,
  html_content LONGTEXT NOT NULL,
  plain_text LONGTEXT NOT NULL,
  visibility VARCHAR(16) NOT NULL,
  author_id BIGINT NOT NULL,
  category_id BIGINT NULL,
  view_count BIGINT NOT NULL DEFAULT 0,
  like_count BIGINT NOT NULL DEFAULT 0,
  favorite_count BIGINT NOT NULL DEFAULT 0,
  comment_count BIGINT NOT NULL DEFAULT 0,
  published_at DATETIME(6) NULL,
  CONSTRAINT fk_contents_author FOREIGN KEY (author_id) REFERENCES users(id),
  CONSTRAINT fk_contents_category FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL,
  INDEX idx_contents_visibility_published (visibility, published_at),
  INDEX idx_contents_author (author_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS content_tags (
  content_id BIGINT NOT NULL,
  tag_id BIGINT NOT NULL,
  PRIMARY KEY (content_id, tag_id),
  CONSTRAINT fk_content_tags_content FOREIGN KEY (content_id) REFERENCES contents(id) ON DELETE CASCADE,
  CONSTRAINT fk_content_tags_tag FOREIGN KEY (tag_id) REFERENCES tags(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS media_files (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  created_at DATETIME(6) NULL,
  updated_at DATETIME(6) NULL,
  file_name VARCHAR(255) NOT NULL,
  original_name VARCHAR(255) NOT NULL,
  url VARCHAR(255) NOT NULL,
  type VARCHAR(16) NOT NULL,
  file_size BIGINT NOT NULL,
  owner_id BIGINT NOT NULL,
  content_id BIGINT NULL,
  CONSTRAINT fk_media_owner FOREIGN KEY (owner_id) REFERENCES users(id),
  CONSTRAINT fk_media_content FOREIGN KEY (content_id) REFERENCES contents(id) ON DELETE SET NULL,
  INDEX idx_media_content (content_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS comments (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  created_at DATETIME(6) NULL,
  updated_at DATETIME(6) NULL,
  content_id BIGINT NOT NULL,
  author_id BIGINT NOT NULL,
  parent_id BIGINT NULL,
  body VARCHAR(1000) NOT NULL,
  status VARCHAR(16) NOT NULL,
  CONSTRAINT fk_comments_content FOREIGN KEY (content_id) REFERENCES contents(id) ON DELETE CASCADE,
  CONSTRAINT fk_comments_author FOREIGN KEY (author_id) REFERENCES users(id),
  CONSTRAINT fk_comments_parent FOREIGN KEY (parent_id) REFERENCES comments(id) ON DELETE CASCADE,
  INDEX idx_comments_content_status (content_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS likes (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  created_at DATETIME(6) NULL,
  updated_at DATETIME(6) NULL,
  user_id BIGINT NOT NULL,
  content_id BIGINT NOT NULL,
  UNIQUE KEY uk_likes_user_content (user_id, content_id),
  CONSTRAINT fk_likes_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  CONSTRAINT fk_likes_content FOREIGN KEY (content_id) REFERENCES contents(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS favorites (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  created_at DATETIME(6) NULL,
  updated_at DATETIME(6) NULL,
  user_id BIGINT NOT NULL,
  content_id BIGINT NOT NULL,
  UNIQUE KEY uk_favorites_user_content (user_id, content_id),
  CONSTRAINT fk_favorites_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  CONSTRAINT fk_favorites_content FOREIGN KEY (content_id) REFERENCES contents(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS admin_logs (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  created_at DATETIME(6) NULL,
  updated_at DATETIME(6) NULL,
  operator_id BIGINT NOT NULL,
  action VARCHAR(80) NOT NULL,
  target_type VARCHAR(40) NOT NULL,
  target_id BIGINT NOT NULL,
  detail VARCHAR(500) NULL,
  CONSTRAINT fk_admin_logs_operator FOREIGN KEY (operator_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
