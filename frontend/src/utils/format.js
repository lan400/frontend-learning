import dayjs from 'dayjs';

export function formatDate(value, format = 'YYYY-MM-DD HH:mm') {
  if (!value) {
    return '--';
  }
  return dayjs(value).format(format);
}

export function joinTags(tags = []) {
  return tags.map((item) => item.name || item).join(' / ');
}

export function mediaUrl(path) {
  if (!path) {
    return '';
  }
  if (path.startsWith('http')) {
    return path;
  }
  return path;
}

export function truncateText(text = '', length = 110) {
  if (!text) {
    return '';
  }
  return text.length > length ? `${text.slice(0, length)}...` : text;
}

export function formatFileSize(size) {
  if (size == null || Number.isNaN(Number(size))) {
    return '--';
  }

  const value = Number(size);
  if (value < 1024) {
    return `${value} B`;
  }
  if (value < 1024 * 1024) {
    return `${(value / 1024).toFixed(1)} KB`;
  }
  return `${(value / (1024 * 1024)).toFixed(1)} MB`;
}
