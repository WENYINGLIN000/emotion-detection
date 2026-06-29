/**
 * 应用配置 - 根据环境自动切换 API 地址
 * 开发环境：通过 Vite proxy 转发，使用相对路径
 * 生产环境：使用环境变量中的完整 URL
 */

// Spring Boot 后端 API 地址
export const API_BASE_URL = import.meta.env.VITE_API_DOMAIN || '';

// Flask AI 服务地址（用于视频流、摄像头、WebSocket）
export const FLASK_URL = import.meta.env.VITE_FLASK_URL || 'http://localhost:5000';

// 文件上传地址
export const UPLOAD_URL = API_BASE_URL
  ? `${API_BASE_URL}/files/upload`
  : '/api/files/upload';

// 文件夹上传地址
export const UPLOAD_FOLDER_URL = API_BASE_URL
  ? `${API_BASE_URL}/files/uploadFolder`
  : '/api/files/uploadFolder';
