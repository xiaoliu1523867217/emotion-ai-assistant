import { createRouter, createWebHistory } from 'vue-router'
import BackendLayout from '@/components/BackendLayout.vue'
import AuthLayout from '@/components/AuthLayout.vue'
import FrontendLayout from '@/components/FrontendLayout.vue'


//路由配置
const backendRoutes = [
    {
        path: '/back',
        redirect: '/back/dashboard',
        component: BackendLayout,
        children: [
            {
                path: 'dashboard',
                component: () => import('@/views/dashboard.vue'),
                meta: {
                    title: '数据分析',
                    icon:'PieChart'
                }
            },
            {
                path: 'knowledge',
                component: () => import('@/views/knowledge.vue'),
                meta: {
                    title: '知识文章',
                    icon:'ChatLineSquare'
                }
            },
            {
                path: 'consultations',
                component: () => import('@/views/consultations.vue'),
                meta: {
                    title: '咨询记录',
                    icon:'Message'
                }
            },
            {
                path: 'emotional',
                component: () => import('@/views/emotional.vue'),
                meta: {
                    title: '情感日志',
                    icon:'User'
                }
            },
            {
                path: 'audit',
                component: () => import('@/views/auditLogs.vue'),
                meta: {
                    title: '审计日志',
                    icon: 'Document'
                }
            }
        ]
    },
    {
        path:'/auth',
        component: AuthLayout,
        children: [
            {
                path: 'login',
                component: () => import('@/views/login.vue'),
                meta: {
                    title: '登录', 
                }
            },
            {
                path: 'register',
                component: () => import('@/views/register.vue'),
                meta: {
                    title: '注册', 
                }
            }
        ]
    }
]

const frontendRoutes = [
    {
        path: '/',
        component: FrontendLayout,
        children: [
            {
                path: '',
                component: () => import('@/views/home.vue'),
            },
            {
                path: 'consultation',
                component: () => import('@/views/consultation.vue'),
            },
            {
                path: 'emotion-diary',
                component: () => import('@/views/emotionDiary.vue'),    
            },
            {
                path: 'frontend-knowledge',
                component: () => import('@/views/frontendKnowledge.vue'),
            },
            {
                path: 'privacy',
                component: () => import('@/views/privacy.vue'),
            },
        ]
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes: [...backendRoutes, ...frontendRoutes]
})

// 需要登录才能访问的前台页面
// 这些前台页面调用的后端接口都要求登录，路由守卫与后端保持一致
const FRONT_AUTH_PATHS = ['/consultation', '/emotion-diary', '/frontend-knowledge']

// 路由前置守卫
router.beforeEach((to, from, next) => {
    const token = localStorage.getItem('token')
    // 当前用户是否登录
    if (token) {
        let userInfo = null
        try {
            userInfo = JSON.parse(localStorage.getItem('userInfo'))
        } catch (e) {
            userInfo = null
        }
        // 如果是后台用户
        if (userInfo?.userType == 2) {
            if (to.path.startsWith('/back')) {
                next()
            } else {
                next('/back/dashboard')
            }
        } else if (userInfo?.userType == 1) {
            // 用户端账号只能访问前台页面
            if (to.path.startsWith('/back') || to.path.startsWith('/auth')) {
                next('/')
            } else {
                next()
            }
        } else {
            if (to.path.startsWith('/back')) {
                // 如果是访问后台页面，那么跳转登录页
                next('/auth/login')
            } else {
                next()
            }
        }
    } else {
        // 未登录：后台页面及需要登录的前台页面跳登录页，并记录原目标地址
        const needAuth = to.path.startsWith('/back')
            || FRONT_AUTH_PATHS.some(path => to.path === path || to.path.startsWith(path + '/'))
        if (needAuth) {
            next({ path: '/auth/login', query: { redirect: to.fullPath } })
        } else {
            next()
        }
    }
})


export default router
