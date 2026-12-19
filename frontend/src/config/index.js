// 开发环境：走 Vite 代理（见 vite.config.js），与 /api 一样用相对路径即可
// 生产环境：默认同源（Nginx 同时托管前端与 /uploads），可用 VITE_FILE_BASE_URL 覆盖为独立后端域名
export const filebaseUrl = import.meta.env.VITE_FILE_BASE_URL || ''