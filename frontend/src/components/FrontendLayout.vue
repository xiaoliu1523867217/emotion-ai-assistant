<template>
    <div class="frontend-layout">
        <div class="navbar-container">
            <div class="navbar-inner">
                <div class="brand-section">
                    <el-image style="width: 32px; height: 32px;" :src="iconUrl" alt="logo" class="logo-image" />
                    <p class="brand-name">心理健康AI助手</p>
                </div>
                <div class="nav-section">
                    <router-link to="/" class="nav-link">首页</router-link>
                    <router-link to="/consultation" class="nav-link" v-if="isLoggedIn">AI咨询</router-link>
                    <router-link to="/emotion-diary" class="nav-link" v-if="isLoggedIn">情绪日记</router-link>
                    <router-link to="/frontend-knowledge" class="nav-link" v-if="isLoggedIn">知识库</router-link>
                    <router-link to="/privacy" class="nav-link">隐私与数据</router-link>
                    <el-button class="logout-btn" v-if="isLoggedIn" @click="handleLogout">退出登录</el-button>
                    <template v-else>
                        <router-link to="/auth/login" class="nav-link">登录</router-link>
                        <router-link to="/auth/register">
                            <el-button type="primary" size="small">注册</el-button>
                        </router-link>
                    </template>
                </div>
            </div>
        </div>
        <div class="main-content">
            <router-view></router-view>
        </div>
        <div class="footer-container">
            <div class="footer-bottom">
                <p>&copy; 2026 心理健康AI助手. All rights reserved.</p>
                <p class="safety-note">AI 不能替代专业诊断或急救。如有立即危险请拨打 110 或 120；全国统一心理援助热线 12356。</p>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { logout } from '@/api/admin'

// 图片必须通过 import 引入，new URL('@/...') 不会被 Vite 解析
import iconUrl from '@/assets/images/机器人.png'

const router = useRouter()

const isLoggedIn = ref(false)


onMounted(() => {
    isLoggedIn.value = localStorage.getItem('token') !== null
})

const handleLogout = () => {
    ElMessageBox.confirm('确定退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
    }).then(() => {
        logout().then(() => {
            localStorage.removeItem('token')
            localStorage.removeItem('userInfo')
            isLoggedIn.value = false
            router.push('/')
        }).catch(() => {})
    }).catch(() => {})
}
</script>

<style lang="scss" scoped>
.frontend-layout {
    min-height: 100vh;
    background: #fff;
    display: flex;
    flex-direction: column;
}
.navbar-container {
    height: 64px;
    background: #fff;
    box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
    position: relative;
    z-index: 10;
    display: flex;
    justify-content: center;
    .navbar-inner {
        width: 100%;
        max-width: 1200px;
        padding: 0 24px;
        display: flex;
        align-items: center;
        justify-content: space-between;
    }
    .brand-section {
        display: flex;
        align-items: center;
        gap: 10px;
        .brand-name {
            font-size: 18px;
            font-weight: 600;
            color: #303133;
            margin: 0;
        }
    }
    .nav-section {
        display: flex;
        align-items: center;
        gap: 28px;
        .nav-link {
            font-size: 14px;
            color: #303133;
            text-decoration: none;
            &:hover,
            &.router-link-active {
                color: #409eff;
            }
        }
    }
}
.main-content {
    flex: 1;
}
.footer-container {
    background: #1f2a37;
    color: rgba(255, 255, 255, 0.75);
    .footer-bottom {
        min-height: 52px;
        padding: 10px 16px;
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        gap: 4px;
        text-align: center;
        font-size: 13px;
        p {
            margin: 0;
        }
        .safety-note {
            font-size: 12px;
            color: rgba(255, 255, 255, 0.6);
        }
    }
}
</style>
