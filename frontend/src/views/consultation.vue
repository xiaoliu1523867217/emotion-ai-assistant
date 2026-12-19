<template>
    <div class="consultation-container">
        <!-- 左侧侧边栏 -->
        <div class="sidebar">
            <div class="card assistant-card">
                <div class="assistant-avatar">
                    <el-icon :size="26" color="#fff"><ChatDotRound /></el-icon>
                </div>
                <h3 class="assistant-name">情绪AI助手</h3>
                <div class="online-status">
                    <span class="status-dot"></span>
                    在线服务中
                </div>
            </div>

            <div class="card mood-card">
                <p class="card-title">情绪花园</p>
                <div class="mood-body">
                    <el-progress
                        type="circle"
                        :percentage="moodCard.percentage"
                        :width="104"
                        :stroke-width="12"
                        color="#d9d5f0"
                    >
                        <template #default>
                            <div class="mood-center">
                                <span class="mood-label">{{ moodCard.label }}</span>
                                <span class="mood-score">{{ moodCard.score }}</span>
                            </div>
                        </template>
                    </el-progress>
                    <div class="mood-info">
                        <p class="mood-caption">今天感觉</p>
                        <p class="mood-value">{{ moodCard.feeling }}</p>
                        <p class="mood-tag"><span class="tag-dot"></span>{{ moodCard.dominantEmotion }} · {{ moodCard.stressLabel }}</p>
                    </div>
                </div>
                <div class="mood-tip">
                    <div class="tip-icon">
                        <el-icon :size="18" color="#f0a02e"><Orange /></el-icon>
                    </div>
                    <div>
                        <p class="tip-title">给你的小建议</p>
                        <p class="tip-text">{{ moodCard.tip }}</p>
                    </div>
                </div>
            </div>

            <div class="card history-card">
                <p class="card-title">会话历史</p>
                <div class="history-list">
                    <div
                        class="history-item"
                        v-for="(session, index) in sessionList"
                        :key="index"
                        @click="handleSessionClick(session)"
                    >
                        <div class="history-head">
                            <p class="history-name">{{ session.sessionTitle }}</p>
                            <el-icon class="delete-icon" @click.stop="handleDeleteSession(session.id)">
                                <Delete />
                            </el-icon>
                        </div>
                        <p class="history-time">{{ session.createAt }}</p>
                        <p class="history-preview">{{ session.lastMessage }}</p>
                        <p class="history-meta">💬 {{ session.messageCount || 0 }} · ⏱ {{ session.duration || 0 }}分钟</p>
                    </div>
                </div>
            </div>
        </div>

        <!-- 右侧聊天区域 -->
        <div class="chat-main">
            <div class="chat-header">
                <div class="header-left">
                    <div class="chat-avatar">
                        <el-icon :size="22" color="#f0a02e"><ChatDotRound /></el-icon>
                    </div>
                    <div class="header-info">
                        <p class="chat-title">情绪AI助手</p>
                        <p class="chat-subtitle">您的贴心心理健康助手</p>
                    </div>
                </div>
                <el-button class="new-session-btn" circle @click="createNewFrontendSession" title="新建会话">
                    <el-icon color="#f0a02e" :size="18"><Plus /></el-icon>
                </el-button>
            </div>

            <div class="chat-messages" ref="messagesRef">
                <div
                    class="message-item"
                    :class="msg.senderType === 1 ? 'user-message' : 'ai-message'"
                    v-for="(msg, index) in message"
                    :key="index"
                >
                    <div class="message-avatar" v-if="msg.senderType === 2">
                        <el-icon :size="16" color="#fff"><ChatDotRound /></el-icon>
                    </div>
                    <div class="message-content">
                        <div class="message-bubble">
                            <p>{{ msg.content }}</p>
                        </div>
                        <div class="message-time">{{ formatTime(msg.createAt) }}</div>
                    </div>
                    <div class="message-avatar user-avatar" v-if="msg.senderType === 1">
                        <el-icon :size="16" color="#fff"><User /></el-icon>
                    </div>
                </div>
                <div class="message-item ai-message" v-if="isAiTyping && message.length === 0">
                    <div class="message-avatar">
                        <el-icon :size="16" color="#fff"><ChatDotRound /></el-icon>
                    </div>
                    <div class="message-content">
                        <div class="message-bubble typing">AI助手正在输入中...</div>
                    </div>
                </div>
            </div>

            <div class="chat-input">
                <div class="input-wrapper">
                    <el-input
                        v-model="userMessage"
                        type="textarea"
                        :rows="3"
                        resize="none"
                        maxlength="2000"
                        placeholder="请输入您想要分享的内容..."
                        @keydown.enter.exact.prevent="handleEnter"
                    />
                    <el-button
                        :disabled="!userMessage.trim() || userMessage.length > 2000"
                        type="primary"
                        class="send-btn"
                        @click="sendMessage"
                    >
                        <el-icon :size="18" color="#fff"><Promotion /></el-icon>
                    </el-button>
                </div>
                <div class="input-footer">
                    <span>按Enter发送，Shift+Enter换行</span>
                    <span>{{ userMessage.length }}/2000</span>
                </div>
                <p class="chat-safety-note">
                    AI 可能出错，不能替代专业诊断或紧急救助。如有立即危险，请拨打
                    <a href="tel:110">110</a> 或 <a href="tel:120">120</a>；也可拨打全国统一心理援助热线
                    <a :href="'tel:' + CRISIS_HOTLINE">{{ CRISIS_HOTLINE }}</a>。
                </p>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { startSession, getSessionList, deleteSession, getSessionDetail, getTodayDiary } from '@/api/frontend'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ChatDotRound, Delete, Promotion, Plus, User, Orange } from '@element-plus/icons-vue'
import { fetchEventSource } from '@microsoft/fetch-event-source'
import { CRISIS_HOTLINE } from '@/config/safety'

// 与后端 ConsultationStreamDTO 的长度限制保持一致
const MAX_MESSAGE_LENGTH = 2000
const greeting = '您好！我是情绪AI助手，您的AI心理健康助手。很高兴陪伴您，为您提供温暖的心理支持。请告诉我，今天您感觉怎么样？有什么想要分享的吗？'

// 情绪花园卡片（来自今日情绪日记，没有记录时显示默认值）
const moodCard = ref({
    percentage: 50,
    label: '中性',
    score: 50,
    feeling: '很不错',
    dominantEmotion: '平静',
    stressLabel: '一般',
    tip: '情绪状态平稳'
})

const stressLabelMap = { 1: '很低', 2: '较低', 3: '一般', 4: '较高', 5: '很高' }

const loadTodayMood = async () => {
    try {
        const diary = await getTodayDiary()
        if (!diary || !diary.moodScore) return
        const score = Number(diary.moodScore)
        const percentage = Math.min(100, Math.max(0, score * 10))
        let label = '中性'
        if (score >= 8) label = '愉悦'
        else if (score >= 6) label = '平静'
        else if (score < 4) label = '低落'
        let feeling = '还不错'
        if (score >= 8) feeling = '很棒'
        else if (score >= 6) feeling = '很不错'
        else if (score < 4) feeling = '有点低落'
        let tip = '情绪状态平稳'
        if (score >= 7) tip = '情绪状态不错，继续保持'
        else if (score < 4) tip = '最近压力有点大，多给自己一些关心'
        else if (score < 6) tip = '情绪有些起伏，记得照顾好自己'
        // 优先展示后端 AI 生成的专业建议（后端存的是 JSON 字符串）
        if (diary.aiEmotionAnalysis) {
            try {
                const analysis = JSON.parse(diary.aiEmotionAnalysis)
                if (analysis?.professionalAdvice) tip = analysis.professionalAdvice
            } catch (e) {
                // 解析失败时保留根据评分生成的默认建议
            }
        }
        moodCard.value = {
            percentage,
            label,
            score: percentage,
            feeling,
            dominantEmotion: diary.dominantEmotion || '平静',
            stressLabel: stressLabelMap[diary.stressLevel] || '一般',
            tip
        }
    } catch (e) {
        // 未登录或查询失败时保持默认值
    }
}

// 定义一个当前会话对象
const currentSession = ref(null)

// 定义对话消息
const message = ref([])

const userMessage = ref('')
const isAiTyping = ref(false)
const messagesRef = ref(null)

// 会话列表
const sessionList = ref([])
// 当前进行中的流式请求控制器（切换会话/新建会话/组件卸载时用于中断）
let activeController = null

const scrollToBottom = () => {
    nextTick(() => {
        if (messagesRef.value) {
            messagesRef.value.scrollTop = messagesRef.value.scrollHeight
        }
    })
}

const formatTime = (createAt) => {
    if (!createAt) {
        return '刚刚'
    }
    const d = new Date(createAt)
    if (isNaN(d.getTime())) {
        return '刚刚'
    }
    return `${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
}

// 中断进行中的流式请求（切换会话/新建会话/组件卸载时调用）
const abortActiveStream = () => {
    if (activeController) {
        activeController.abort()
        activeController = null
    }
    isAiTyping.value = false
}

// 回车发送：中文输入法组合输入状态下的回车不触发发送
const handleEnter = (e) => {
    if (e.isComposing || e.keyCode === 229) return
    sendMessage()
}

// 新建会话
const createNewFrontendSession = () => {
    abortActiveStream()
    // 创建一个新的会话对象
    const newSession = {
        sessionId: `temp_${Date.now()}`,
        status: 'TEMP',
        sessionTitle: '新对话'
    }
    currentSession.value = newSession
    message.value = [
        {
            id: `ai_${Date.now()}`,
            senderType: 2,
            content: greeting,
            createAt: new Date().toISOString()
        }
    ]
    scrollToBottom()
}

// 发送消息
const sendMessage = () => {
    if (isAiTyping.value) {
        ElMessage.error('AI助手正在输入中，请稍后')
        return
    }
    const userMsg = userMessage.value.trim()
    if (!userMsg) return
    if (userMsg.length > MAX_MESSAGE_LENGTH) {
        ElMessage.warning(`消息内容最多${MAX_MESSAGE_LENGTH}个字符`)
        return
    }
    // 没有当前会话时先初始化一个临时会话
    if (!currentSession.value) {
        createNewFrontendSession()
    }
    userMessage.value = ''
    // 如果没有会话或者是临时会话，就需要创建一个新的会话
    if (currentSession.value.status === 'TEMP') {
        startNewSession(userMsg)
    } else {
        // 添加对话
        message.value.push({
            id: Date.now(),
            senderType: 1,
            content: userMsg,
            createAt: new Date().toISOString()
        })
        // 开始流式对话
        startAiResponse(currentSession.value.sessionId, userMsg)
    }
}

const startNewSession = (userMsg) => {
    // 构建会话参数
    const sessionParams = {
        initialMessage: userMsg
    }
    if (currentSession.value.sessionTitle === '新对话') {
        sessionParams.sessionTitle = `情绪AI助手 - ${new Date().toLocaleString()}`
    } else {
        sessionParams.sessionTitle = currentSession.value.sessionTitle
    }
    // 调用后端接口：创建新会话
    startSession(sessionParams).then(res => {
        // 将响应数据保存为当前会话
        const sessionData = {
            sessionId: res.sessionId,
            status: res.status,
            sessionTitle: sessionParams.sessionTitle
        }
        // 如果当前是临时会话，更新数据
        if (currentSession.value && currentSession.value.status === 'TEMP') {
            // 更新为正式会话
            Object.assign(currentSession.value, sessionData)
        } else {
            // 否则，创建一个新的会话
            currentSession.value = sessionData
        }
        // 更新会话列表
        getSessionPage()
        // 添加对话
        message.value.push({
            id: Date.now(),
            senderType: 1,
            content: userMsg,
            createAt: new Date().toISOString()
        })
        scrollToBottom()
        // 开始流式对话
        startAiResponse(currentSession.value.sessionId, userMsg)
    }).catch(() => {
        // 创建会话失败：恢复输入内容，方便用户重试
        userMessage.value = userMsg
    })
}

const startAiResponse = (sessionId, userMsg) => {
    // 调用AI流式接口
    if (isAiTyping.value) {
        ElMessage.error('AI助手正在输入中，请稍后')
        return
    }
    isAiTyping.value = true
    const aiMessage = {
        id: `ai_${Date.now()}_${Math.random().toString(36).substring(2, 9)}`,
        senderType: 2,
        content: '',
        createAt: new Date().toISOString()
    }
    message.value.push(aiMessage)
    scrollToBottom()
    // 调用流式接口
    getStreamResponse(sessionId, userMsg, aiMessage).then(() => {
        scrollToBottom()
        // AI 回复结束后刷新会话列表，更新最后一条消息和消息数
        getSessionPage()
    }).catch(() => {
        // 错误已在 getStreamResponse 中处理
    }).finally(() => {
        isAiTyping.value = false
    })
}

// 调用流式接口
const getStreamResponse = (sessionId, userMsg, aiMessage) => {
    return new Promise((resolve, reject) => {
        const ctrl = new AbortController() // 用来中断fetch请求
        activeController = ctrl
        let finished = false
        // 幂等收尾：resolve/reject 只会生效一次
        const finish = (err) => {
            if (finished) return
            finished = true
            if (activeController === ctrl) activeController = null
            if (err) reject(err)
            else resolve()
        }
        fetchEventSource('/api/psychological-chat/stream', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Token': localStorage.getItem('token') || '',
                'Accept': 'text/event-stream'
            },
            body: JSON.stringify({
                sessionId,
                userMessage: userMsg
            }),
            signal: ctrl.signal,
            // 切换浏览器标签页时保持流式连接
            openWhenHidden: true,
            onopen: async (response) => {
                const contentType = response.headers.get('Content-Type') || ''
                if (response.ok && contentType.includes('text/event-stream')) {
                    return
                }
                // 非 SSE 响应（如 401/参数错误 JSON）：解析错误信息并终止，不进入 SSE 解析
                let msg = '服务器返回非流式数据'
                try {
                    const body = await response.json()
                    msg = body.msg || msg
                } catch (e) {
                    // 忽略响应体解析失败
                }
                throw new Error(msg)
            },
            onmessage: (event) => {
                const raw = (event.data || '').trim()
                if (!raw) {
                    return
                }
                if (event.event === 'done') {
                    finish()
                    ctrl.abort()
                    return
                }
                let payload
                try {
                    payload = JSON.parse(raw)
                } catch (e) {
                    // 非 JSON 数据直接忽略，避免中断整个流
                    return
                }
                const ok = String(payload.code) === '200'
                if (ok && payload.data && payload.data.content) {
                    aiMessage.content += payload.data.content
                    scrollToBottom()
                } else if (!ok) {
                    // 错误信息的展示（后端返回字段为 msg）
                    const msg = payload.msg || 'AI回复失败'
                    appendErrorTip(aiMessage, msg)
                    finish(new Error(msg))
                    ctrl.abort()
                }
            },
            onerror: (err) => {
                const msg = (err && err.message) || 'AI回复失败'
                appendErrorTip(aiMessage, msg)
                finish(err instanceof Error ? err : new Error(msg))
                // 抛出后 fetchEventSource 会停止自动重试
                throw err
            },
            onclose: () => {
                finish()
            }
        }).catch((err) => finish(err))
    })
}

// 错误提示：已经输出了部分内容时保留内容，仅在末尾追加中断提示
const appendErrorTip = (aiMessage, msg) => {
    if (!aiMessage.content) {
        aiMessage.content = 'AI回复失败，请重试'
    } else if (!aiMessage.content.includes('（回复中断')) {
        aiMessage.content += '\n\n（回复中断，请重试）'
    }
    ElMessage.error(msg || 'AI回复失败，请重试')
}

// 获取会话列表
const getSessionPage = () => {
    getSessionList({
        pageNum: 1,
        pageSize: 10
    }).then(res => {
        sessionList.value = res.records || []
    }).catch(() => {})
}

// 获取会话详情
const handleSessionClick = (session) => {
    // 切换会话前先中断正在进行的流式回复
    abortActiveStream()
    // 更新当前会话对象数据
    currentSession.value = {
        sessionId: 'session_' + session.id,
        status: 'ACTIVE',
        sessionTitle: session.sessionTitle
    }
    // 点击会话，获取会话信息
    getSessionDetail(session.id).then(res => {
        message.value = res
        scrollToBottom()
    }).catch(() => {})
}

const handleDeleteSession = (sessionId) => {
    ElMessageBox.confirm('确定删除这个会话吗？删除后聊天记录不可恢复。', '提示', {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning'
    }).then(() => {
        deleteSession(sessionId).then(() => {
            ElMessage.success('删除成功')
            if (currentSession.value?.sessionId === 'session_' + sessionId) {
                createNewFrontendSession()
            }
            getSessionPage()
        }).catch(() => {})
    }).catch(() => {})
}

onMounted(() => {
    // 初始化时创建一个新会话
    createNewFrontendSession()
    // 获取会话列表
    getSessionPage()
    // 回显今日情绪（情绪花园卡片）
    loadTodayMood()
})

onBeforeUnmount(() => {
    // 离开页面时中断未完成的流式请求
    abortActiveStream()
})
</script>

<style lang="scss" scoped>
.consultation-container {
    display: flex;
    gap: 20px;
    max-width: 1200px;
    margin: 0 auto;
    padding: 24px 20px;
    background: #f7f8fa;
    min-height: calc(100vh - 64px - 52px);
    box-sizing: border-box;
}
.card {
    background: #fff;
    border-radius: 14px;
    padding: 22px 18px;
    margin-bottom: 18px;
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.04);
}
.card-title {
    font-size: 15px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 16px;
}
.sidebar {
    width: 250px;
    flex-shrink: 0;
    .assistant-card {
        text-align: center;
        .assistant-avatar {
            width: 56px;
            height: 56px;
            margin: 0 auto 12px;
            border-radius: 50%;
            background: linear-gradient(135deg, #f7b733, #f0a02e);
            display: flex;
            align-items: center;
            justify-content: center;
        }
        .assistant-name {
            font-size: 15px;
            font-weight: 600;
            color: #303133;
            margin-bottom: 6px;
        }
        .online-status {
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 6px;
            font-size: 12px;
            color: #67c23a;
            .status-dot {
                width: 6px;
                height: 6px;
                border-radius: 50%;
                background: #67c23a;
            }
        }
    }
    .mood-card {
        .mood-body {
            display: flex;
            align-items: center;
            gap: 16px;
            margin-bottom: 16px;
            .mood-center {
                display: flex;
                flex-direction: column;
                align-items: center;
                .mood-label {
                    font-size: 13px;
                    color: #7a6fb0;
                }
                .mood-score {
                    font-size: 16px;
                    font-weight: 600;
                    color: #7a6fb0;
                }
            }
            .mood-info {
                .mood-caption {
                    font-size: 12px;
                    color: #909399;
                }
                .mood-value {
                    font-size: 15px;
                    font-weight: 600;
                    color: #303133;
                    margin: 4px 0;
                }
                .mood-tag {
                    display: flex;
                    align-items: center;
                    gap: 5px;
                    font-size: 12px;
                    color: #909399;
                    .tag-dot {
                        width: 6px;
                        height: 6px;
                        border-radius: 50%;
                        background: #c8c4e8;
                    }
                }
            }
        }
        .mood-tip {
            display: flex;
            align-items: center;
            gap: 10px;
            background: #fafafa;
            border-radius: 10px;
            padding: 10px 12px;
            .tip-icon {
                width: 28px;
                height: 28px;
                border-radius: 50%;
                background: #fdf1dc;
                display: flex;
                align-items: center;
                justify-content: center;
                flex-shrink: 0;
            }
            .tip-title {
                font-size: 13px;
                font-weight: 600;
                color: #303133;
            }
            .tip-text {
                font-size: 12px;
                color: #909399;
                margin-top: 2px;
            }
        }
    }
    .history-card {
        .history-list {
            /* 只露出两条记录，其余向下滚动查看 */
            max-height: 290px;
            overflow-y: auto;
            padding-right: 4px;
        }
        .history-item {
            padding: 10px 8px;
            margin-bottom: 8px;
            border-radius: 10px;
            transition: background 0.2s;
            &:hover {
                background: #f4f2fd;
            }
            .history-head {
                display: flex;
                align-items: center;
                justify-content: space-between;
                .history-name {
                    font-size: 13px;
                    font-weight: 600;
                    color: #303133;
                }
                .delete-icon {
                    color: #f56c6c;
                    cursor: pointer;
                    flex-shrink: 0;
                    transition: color 0.2s;
                    &:hover {
                        color: #f23c3c;
                    }
                }
            }
            .history-time {
                font-size: 12px;
                color: #b0b3ba;
                margin: 4px 0;
            }
            .history-preview {
                font-size: 12px;
                color: #606266;
                line-height: 1.6;
                overflow: hidden;
                text-overflow: ellipsis;
                white-space: nowrap;
            }
            .history-meta {
                font-size: 12px;
                color: #b0b3ba;
                margin-top: 6px;
            }
        }
    }
}
.chat-main {
    flex: 1;
    display: flex;
    flex-direction: column;
    background: #fff;
    border-radius: 16px;
    overflow: hidden;
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.04);
    min-height: calc(100vh - 64px - 52px - 48px);
    .chat-header {
        display: flex;
        align-items: center;
        justify-content: space-between;
        padding: 16px 22px;
        background: linear-gradient(135deg, #f7b733, #f0a02e);
        .header-left {
            display: flex;
            align-items: center;
            gap: 12px;
            .chat-avatar {
                width: 42px;
                height: 42px;
                border-radius: 50%;
                background: #fff;
                display: flex;
                align-items: center;
                justify-content: center;
            }
            .header-info {
                .chat-title {
                    font-size: 15px;
                    font-weight: 600;
                    color: #fff;
                }
                .chat-subtitle {
                    font-size: 12px;
                    color: rgba(255, 255, 255, 0.85);
                    margin-top: 2px;
                }
            }
        }
        .new-session-btn {
            border: none;
            background: #fff;
        }
    }
    .chat-messages {
        flex: 1;
        overflow-y: auto;
        padding: 24px;
        background: #fff;
        .message-item {
            display: flex;
            gap: 10px;
            margin-bottom: 20px;
            &.user-message {
                justify-content: flex-end;
                .message-bubble {
                    background: #fdf1dc;
                }
                .message-time {
                    text-align: right;
                }
            }
            .message-avatar {
                width: 30px;
                height: 30px;
                border-radius: 50%;
                background: linear-gradient(135deg, #f7b733, #f0a02e);
                display: flex;
                align-items: center;
                justify-content: center;
                flex-shrink: 0;
            }
            .user-avatar {
                background: #a0cfff;
            }
            .message-content {
                max-width: 70%;
                .message-bubble {
                    background: #f7f7f7;
                    border-radius: 10px;
                    padding: 12px 16px;
                    font-size: 14px;
                    color: #303133;
                    line-height: 1.7;
                    white-space: pre-wrap;
                    word-break: break-word;
                    &.typing {
                        color: #909399;
                    }
                }
                .message-time {
                    font-size: 12px;
                    color: #b0b3ba;
                    margin-top: 6px;
                }
            }
        }
    }
    .chat-input {
        padding: 12px 20px 16px;
        border-top: 1px solid #f0f0f0;
        .input-wrapper {
            position: relative;
            :deep(.el-textarea__inner) {
                border-radius: 10px;
                padding: 12px 60px 12px 14px;
            }
            .send-btn {
                position: absolute;
                right: 10px;
                bottom: 10px;
                width: 38px;
                height: 38px;
                border-radius: 10px;
                border: none;
                background: linear-gradient(135deg, #f7b733, #f0a02e);
            }
        }
        .input-footer {
            display: flex;
            justify-content: space-between;
            font-size: 12px;
            color: #b0b3ba;
            margin-top: 8px;
        }
        .chat-safety-note {
            margin: 8px 0 0;
            font-size: 12px;
            line-height: 1.6;
            color: #909399;
            text-align: center;
            a {
                color: #606266;
                text-decoration: underline;
                font-weight: 600;
            }
        }
    }
}
</style>
