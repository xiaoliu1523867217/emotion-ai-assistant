import service from '@/utils/request'

// 注册
export function register(data) {
    return service.post('/user/add', data)
}

// 创建新会话
export function startSession(data) {
    return service.post('/psychological-chat/session/start', data)
}

// 分页查询当前用户的会话列表
export function getSessionList(params) {
    return service.get('/psychological-chat/sessions/page', { params })
}

// 获取会话详情（消息列表）
export function getSessionDetail(sessionId) {
    return service.get(`/psychological-chat/session/${sessionId}`)
}

// 删除会话
export function deleteSession(sessionId) {
    return service.delete(`/psychological-chat/session/${sessionId}`)
}

// 查询今日情绪日记
export function getTodayDiary() {
    return service.get('/emotion-diary/today')
}

// 提交今日情绪日记
export function saveDiary(data) {
    return service.post('/emotion-diary', data)
}

// 当前用户的历史情绪日记分页
export function getMyDiaries(params) {
    return service.get('/emotion-diary/page', { params })
}

// 导出当前用户的全部个人数据
export function exportMyData() {
    return service.get('/user/me/export')
}

// 注销当前账号（需要密码和确认文字）
export function deleteMyAccount(data) {
    return service.delete('/user/me', { data })
}
