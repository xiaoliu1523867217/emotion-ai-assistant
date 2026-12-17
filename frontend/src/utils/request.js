import axios from 'axios'
import { ElMessage } from 'element-plus'

const service = axios.create({
    baseURL: '/api',
    // 上传图片等接口耗时较长，5 秒过于严格
    timeout: 15000,
})

// token 失效时清理登录态并携带 redirect 跳转登录页
const clearAuthAndRedirect = () => {
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    if (!window.location.pathname.startsWith('/auth')) {
        const redirect = encodeURIComponent(window.location.pathname + window.location.search)
        window.location.href = `/auth/login?redirect=${redirect}`
    }
}

// 业务 code 中表示登录态失效的取值（后端 HTTP 401 也会走 error 分支）
const AUTH_EXPIRED_CODES = ['401', 'A0230', 'A0231', 'A0232', 'A0233', 'A0301']

service.interceptors.request.use(
    (config) => {
        const token = localStorage.getItem('token')
        if (token) {
            config.headers['token'] = token
        }
        return config
    },
    (error) => {
        return Promise.reject(error)
    }
)

// 响应拦截器
service.interceptors.response.use(
    (response) => {
        const { data } = response
        if (String(data.code) === '200') {
            return data.data
        }
        // 参数校验错误时具体提示在 data 字段里；其余情况取 msg
        const detail = typeof data.data === 'string' ? data.data : ''
        const msg = detail || data.msg || '请求失败'
        if (AUTH_EXPIRED_CODES.includes(String(data.code))) {
            clearAuthAndRedirect()
        }
        ElMessage.error(msg)
        return Promise.reject(msg)
    },
    (error) => {
        const status = error.response?.status
        const msg = error.response?.data?.msg || (status ? `请求失败（${status}）` : '网络请求失败')
        if (status === 401) {
            ElMessage.error(msg)
            clearAuthAndRedirect()
        } else {
            ElMessage.error(msg)
        }
        return Promise.reject(msg)
    }
)

export default service
