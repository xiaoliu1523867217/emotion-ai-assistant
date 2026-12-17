<template>
    <div class="auth-layout">
        <div class="left-section">
            <div class="content">
                <h2 class="title">心理AI助手</h2>
                <p class="text">每个深夜，每个焦虑的时刻，我们都在这里。不必独自承受，让心与心的连接温暖您的每一天</p>
                <div class="robot">
                    <svg class="robot-svg" viewBox="0 0 120 120" xmlns="http://www.w3.org/2000/svg">
                        <line x1="60" y1="20" x2="60" y2="34" stroke="#fff" stroke-width="4" stroke-linecap="round" />
                        <circle cx="60" cy="15" r="5" stroke="#fff" stroke-width="4" fill="none" />
                        <rect x="28" y="34" width="64" height="50" rx="16" stroke="#fff" stroke-width="4" fill="none" />
                        <rect x="16" y="48" width="8" height="18" rx="4" stroke="#fff" stroke-width="4" fill="none" />
                        <rect x="96" y="48" width="8" height="18" rx="4" stroke="#fff" stroke-width="4" fill="none" />
                        <circle cx="46" cy="58" r="6" stroke="#fff" stroke-width="4" fill="none" />
                        <circle cx="74" cy="58" r="6" stroke="#fff" stroke-width="4" fill="none" />
                    </svg>
                </div>
            </div>
        </div>
        <div class="right-section">
            <router-view></router-view>
        </div>
    </div>
</template>

<script setup>
</script>

<style lang="scss" scoped>
.auth-layout {
    display: flex;
    /* 用 min-height 而不是 height：内容比屏幕高时容器会跟着长高，
       否则滚动到下面就露出 body 的灰底，出现一条空白 */
    min-height: 100vh;
}

.left-section {
    width: 50%;
    background: linear-gradient(135deg, #5a9b8a 0%, #4a8a7a 100%);
    display: flex;
    align-items: center;
    justify-content: center;

    .content {
        text-align: center;
        color: #fff;

        .title {
            font-size: 32px;
            font-weight: bold;
            margin-bottom: 16px;
        }

        .text {
            font-size: 14px;
            line-height: 1.8;
            opacity: 0.9;
            max-width: 360px;
            margin: 0 auto 30px;
        }

        .robot {
            display: flex;
            justify-content: center;
            align-items: center;
            width: 140px;
            height: 140px;
            margin: 0 auto;
            border-radius: 50%;
            border: 2px solid rgba(255, 255, 255, 0.35);
            background: rgba(255, 255, 255, 0.08);
            .robot-svg {
                width: 80px;
                height: 80px;
            }
        }
    }
}

.right-section {
    width: 50%;
    background: #fff;
    display: flex;
    align-items: center;
    justify-content: center;
    /* 留出上下左右的空隙，卡片不会贴边；box-sizing 保证 padding 不撑破 50% 宽度 */
    padding: 40px 24px;
    box-sizing: border-box;
}
</style>
