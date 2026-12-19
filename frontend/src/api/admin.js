import service from '@/utils/request'

export function login(data) {
    return service.post('/user/login', data)
}

// 分类列表
export function categoryTree() {
    return service.get('/knowledge/category/tree')
}

// 文章分页
export function articlePage(params) {
    return service.get('/knowledge/article/page', { params })
}

// 封面上传
export function uploadFile(file, businessInfo) {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('businessType', 'ARTICLE')
    formData.append('businessId', businessInfo.businessId)
    formData.append('businessField', 'cover')
    return service.post('/file/upload', formData, {
        headers: {
            'Content-Type': 'multipart/form-data',
        },
    })
}

// 新增文章
export function createArticle(data) {
    return service.post('/knowledge/article', data)
}

// 文章详情（countView=true 时后端阅读量 +1）
export function getArticleDetail(id, params) {
    return service.get(`/knowledge/article/${id}`, { params })
}

// 更新文章
export function updateArticle(id, data) {
    return service.put(`/knowledge/article/${id}`, data)
}

// 更新文章状态 发布/下线
export function changeArticleStatus(id, data) {
    return service.put(`/knowledge/article/${id}/status`, data)
}

// 删除文章
export function deleteArticle(id) {
    return service.delete(`/knowledge/article/${id}`)
}

// 后台：咨询会话分页
export function getConsultationPage(params) {
    return service.get('/psychological-chat/session', { params })
}

// 后台：会话消息详情
export function getSessionDetail(sessionId) {
    return service.get(`/psychological-chat/session/${sessionId}/messages`)
}

// 后台：情感日志分页
export function getEmotionalPage(params) {
    return service.get('/emotion-diary/admin/page', { params })
}

// 后台：删除情感日志
export function deleteEmotional(id) {
    return service.delete(`/emotion-diary/admin/${id}`)
}

// 后台：数据分析概览
export function getAnalyticsOverview() {
    return service.get('/data-analytics/overview')
}

// 退出登录
export function logout() {
    return service.post('/user/logout')
}

// 后台：管理员操作审计日志（只读）
export function getAuditLogs(params) {
    return service.get('/admin/audit-logs', { params })
}
