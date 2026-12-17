<template>
    <div class="home-container">
        <div class="hero">
            <div class="hero-text">
                <h1 class="hero-title">一次温暖的对话</h1>
                <h2 class="hero-subtitle">化孤独为慰藉</h2>
                <p class="hero-desc">每个深夜，每个焦虑的时刻，我们都在这里。不必独自承受，让心与心的连接温暖您的每一天</p>
                <div class="hero-actions">
                    <el-button class="btn-solid" @click="router.push('/consultation')">开始倾诉，获得陪伴</el-button>
                    <el-button class="btn-ghost" @click="router.push('/emotion-diary')">记录心情，释放情感</el-button>
                </div>
            </div>
            <div class="hero-avatar">
                <svg class="robot-svg" viewBox="0 0 120 120" xmlns="http://www.w3.org/2000/svg">
                    <line x1="60" y1="16" x2="60" y2="32" stroke="#fff" stroke-width="5" stroke-linecap="round" />
                    <circle cx="60" cy="12" r="6" fill="#fff" />
                    <rect x="22" y="46" width="8" height="22" rx="4" fill="#fff" />
                    <rect x="90" y="46" width="8" height="22" rx="4" fill="#fff" />
                    <rect x="30" y="32" width="60" height="52" rx="16" fill="#fff" />
                    <circle cx="48" cy="58" r="7" fill="#6b9a87" />
                    <circle cx="72" cy="58" r="7" fill="#6b9a87" />
                </svg>
            </div>
        </div>
    </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()
</script>

<style lang="scss" scoped>
.home-container {
    min-height: calc(100vh - 64px - 52px);
    background: linear-gradient(135deg, #7fa896 0%, #5e8d7c 100%);
    display: flex;
    align-items: center;
    justify-content: center;
}
.hero {
    width: 100%;
    max-width: 1100px;
    padding: 0 40px;
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 60px;
    .hero-text {
        max-width: 520px;
        .hero-title {
            font-size: 34px;
            font-weight: 700;
            color: #ffffff;
            margin-bottom: 12px;
        }
        .hero-subtitle {
            font-size: 40px;
            font-weight: 700;
            color: #f5d36a;
            margin-bottom: 24px;
        }
        .hero-desc {
            font-size: 14px;
            line-height: 1.8;
            color: rgba(255, 255, 255, 0.9);
            margin-bottom: 36px;
        }
        .hero-actions {
            display: flex;
            gap: 16px;
            .btn-solid {
                background: #ffffff;
                border-color: #ffffff;
                color: #2f4f45;
                height: 40px;
                padding: 0 22px;
            }
            .btn-ghost {
                background: transparent;
                border: 1px solid rgba(255, 255, 255, 0.8);
                color: #ffffff;
                height: 40px;
                padding: 0 22px;
                &:hover {
                    background: rgba(255, 255, 255, 0.12);
                    border-color: #ffffff;
                    color: #ffffff;
                }
            }
        }
    }
    .hero-avatar {
        width: 320px;
        height: 320px;
        border-radius: 50%;
        border: 2px solid rgba(255, 255, 255, 0.4);
        background: rgba(255, 255, 255, 0.08);
        display: flex;
        align-items: center;
        justify-content: center;
        flex-shrink: 0;
        .robot-svg {
            width: 150px;
            height: 150px;
        }
    }
}
</style>
