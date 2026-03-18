export const IMAGE_MAX_SIZE = 10 * 1024 * 1024;
export const VIDEO_MAX_SIZE = 50 * 1024 * 1024;

export function validateUploadFile(file, type = 'IMAGE') {
  if (!file) {
    return '请选择要上传的文件';
  }

  const mediaType = String(type || 'IMAGE').toUpperCase();
  const contentType = file.type || '';

  if (mediaType === 'VIDEO') {
    if (!contentType.startsWith('video/')) {
      return '只允许上传视频文件';
    }
    if (file.size > VIDEO_MAX_SIZE) {
      return '视频大小不能超过 50MB';
    }
    return '';
  }

  if (!contentType.startsWith('image/')) {
    return '只允许上传图片文件';
  }
  if (file.size > IMAGE_MAX_SIZE) {
    return '图片大小不能超过 10MB';
  }

  return '';
}
