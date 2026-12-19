<template>
    <div class="emotion-diary">
        <!-- 顶部横幅 -->
        <div class="page-banner">
            <div class="banner-inner">
                <svg class="heart-icon" viewBox="0 0 24 24" fill="#fff">
                    <path d="M12 21s-7.5-4.7-9.6-9A5.6 5.6 0 0 1 12 5.4 5.6 5.6 0 0 1 21.6 12c-2.1 4.3-9.6 9-9.6 9z" />
                </svg>
                <h1 class="banner-title">情绪日记</h1>
            </div>
        </div>

        <div class="diary-content">
            <!-- 今日情绪评分 -->
            <div class="diary-card">
                <h2 class="card-title">今日情绪评分</h2>
                <p class="card-subtitle">您今天的整体情绪状态如何？(1-10分)</p>
                <el-rate
                    v-model="diaryForm.moodScore"
                    :max="10"
                    :colors="['#b8bfc9', '#b8bfc9', '#b8bfc9']"
                />
            </div>

            <!-- 主要情绪 -->
            <div class="diary-card">
                <h2 class="card-title">主要情绪</h2>
                <div class="emotion-grid">
                    <div
                        class="emotion-option"
                        :class="{ active: diaryForm.emotion === item.name }"
                        v-for="item in emotions"
                        :key="item.name"
                        @click="diaryForm.emotion = item.name"
                    >
                        <svg class="emotion-face" viewBox="0 0 48 48">
                            <circle cx="24" cy="24" r="20" :stroke="item.color" stroke-width="2.5" fill="none" />
                            <template v-if="item.tiredEyes">
                                <line x1="13" y1="20" x2="21" y2="20" :stroke="item.color" stroke-width="2.5" stroke-linecap="round" />
                                <line x1="27" y1="20" x2="35" y2="20" :stroke="item.color" stroke-width="2.5" stroke-linecap="round" />
                            </template>
                            <template v-else>
                                <circle cx="17" cy="20" r="2" :fill="item.color" />
                                <circle cx="31" cy="20" r="2" :fill="item.color" />
                            </template>
                            <ellipse
                                v-if="item.mouth === 'circle'"
                                cx="24" cy="32" rx="3.5" ry="4.5"
                                :stroke="item.color" stroke-width="2.5" fill="none"
                            />
                            <path
                                v-else
                                :d="item.mouth"
                                :stroke="item.color" stroke-width="2.5"
                                fill="none" stroke-linecap="round"
                            />
                        </svg>
                        <span class="emotion-name">{{ item.name }}</span>
                    </div>
                </div>
            </div>

            <!-- 详细记录 -->
            <div class="diary-card">
                <h2 class="card-title">详细记录</h2>

                <div class="form-block">
                    <p class="form-label">情绪触发因素</p>
                    <el-input
                        v-model="diaryForm.emotionTriggers"
                        type="textarea"
                        :rows="3"
                        maxlength="1000"
                        show-word-limit
                        resize="none"
                        placeholder="今天什么事情影响了您的情绪？"
                    />
                </div>

                <div class="form-block">
                    <p class="form-label">今日感想</p>
                    <el-input
                        v-model="diaryForm.diaryContent"
                        type="textarea"
                        :rows="4"
                        maxlength="2000"
                        show-word-limit
                        resize="none"
                        placeholder="写下您今天的想法、感受或发生的有趣事情..."
                    />
                </div>

                <div class="form-row">
                    <div class="form-col">
                        <p class="form-label">睡眠质量</p>
                        <el-select v-model="diaryForm.sleepQuality" placeholder="请选择" style="width: 100%;">
                            <el-option label="很差" value="1" />
                            <el-option label="较差" value="2" />
                            <el-option label="一般" value="3" />
                            <el-option label="较好" value="4" />
                            <el-option label="很好" value="5" />
                        </el-select>
                    </div>
                    <div class="form-col">
                        <p class="form-label">压力水平</p>
                        <el-select v-model="diaryForm.stressLevel" placeholder="请选择" style="width: 100%;">
                            <el-option label="很低" value="1" />
                            <el-option label="较低" value="2" />
                            <el-option label="一般" value="3" />
                            <el-option label="较高" value="4" />
                            <el-option label="很高" value="5" />
                        </el-select>
                    </div>
                </div>

                <div class="form-actions">
                    <el-button @click="handleReset">重置</el-button>
                    <el-button type="primary" :loading="submitting" @click="handleSubmit">提交记录</el-button>
                </div>
            </div>

            <!-- AI 情绪分析（来自后端 aiEmotionAnalysis） -->
            <div class="diary-card">
                <h2 class="card-title">AI 情绪分析</h2>
                <p class="ai-disclaimer">以下内容由 AI 生成，仅供自我觉察参考，不构成医疗诊断，也不能替代专业帮助。</p>
                <CrisisNotice v-if="hasAiData" :level="aiData.riskLevel" />
                <template v-if="hasAiData">
                    <div class="ai-summary">
                        <div class="ai-summary-item">
                            <span class="ai-label">主要情绪</span>
                            <el-tag type="info" effect="light">{{ aiData.primaryEmotion || '-' }}</el-tag>
                        </div>
                        <div class="ai-summary-item">
                            <span class="ai-label">风险等级</span>
                            <el-tag :type="getRiskTagType(aiData.riskLevel)" effect="dark">
                                {{ getRiskText(aiData.riskLevel) }}
                            </el-tag>
                        </div>
                        <div class="ai-score">
                            <span class="ai-label">情绪强度</span>
                            <el-progress :percentage="emotionScorePercent" :color="getScoreColor(emotionScorePercent)" />
                        </div>
                    </div>
                    <div class="ai-block">
                        <p class="ai-block-title">专业建议</p>
                        <p class="ai-block-text">{{ aiData.professionalAdvice || '暂无建议' }}</p>
                    </div>
                    <div class="ai-block" v-if="aiData.riskDescription">
                        <p class="ai-block-title">风险说明</p>
                        <p class="ai-block-text">{{ aiData.riskDescription }}</p>
                    </div>
                    <div class="ai-block" v-if="suggestionList.length">
                        <p class="ai-block-title">改善建议</p>
                        <ul class="ai-suggestions">
                            <li v-for="(item, index) in suggestionList" :key="index">{{ item }}</li>
                        </ul>
                    </div>
                    <p class="ai-time">分析时间：{{ formatAnalyzeTime(aiData.analyzeTime) }}</p>
                </template>
                <el-empty v-else :image-size="60" description="提交今日日记后，AI 会为你生成情绪分析" />
            </div>

            <!-- 历史记录 -->
            <div class="diary-card">
                <h2 class="card-title">历史记录</h2>
                <div v-if="historyList.length" class="history-list">
                    <div class="history-item" v-for="item in historyList" :key="item.id">
                        <div class="history-head">
                            <span class="history-date">{{ item.diaryDate }}</span>
                            <el-tag size="small" :type="getMoodTagType(item.moodScore)">{{ item.dominantEmotion || '-' }}</el-tag>
                            <span class="history-score">情绪评分：{{ item.moodScore }}/10</span>
                        </div>
                        <p v-if="item.emotionTriggers" class="history-line">触发因素：{{ item.emotionTriggers }}</p>
                        <p class="history-line">{{ item.diaryContent || '（无今日感想）' }}</p>
                    </div>
                </div>
                <el-empty v-else :image-size="60" description="暂无历史记录" />
            </div>
        </div>
    </div>
</template>

<script setup>
import { reactive, ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getTodayDiary, saveDiary, getMyDiaries } from '@/api/frontend'
import CrisisNotice from '@/components/CrisisNotice.vue'

// 主要情绪选项
const emotions = [
    { name: '开心', color: '#e8c13a', mouth: 'M15 27 Q24 36 33 27' },
    { name: '平静', color: '#4a90d9', mouth: 'M16 30 L32 30' },
    { name: '焦虑', color: '#d9534f', mouth: 'M15 33 Q24 25 33 33' },
    { name: '悲伤', color: '#6c727c', mouth: 'M15 33 Q24 25 33 33' },
    { name: '兴奋', color: '#67b23f', mouth: 'M13 26 Q24 39 35 26' },
    { name: '疲惫', color: '#5a6acf', mouth: 'M16 31 L32 31', tiredEyes: true },
    { name: '惊讶', color: '#e8873a', mouth: 'circle' },
    { name: '困惑', color: '#4b4f56', mouth: 'M16 32 Q20 28 24 32 T32 29' }
]

// 情绪日记表单
const diaryForm = reactive({
    moodScore: 0,
    emotion: '',
    emotionTriggers: '',
    diaryContent: '',
    sleepQuality: '',
    stressLevel: ''
})

const handleReset = () => {
    diaryForm.moodScore = 0
    diaryForm.emotion = ''
    diaryForm.emotionTriggers = ''
    diaryForm.diaryContent = ''
    diaryForm.sleepQuality = ''
    diaryForm.stressLevel = ''
}

const submitting = ref(false)

// 后端 ai_emotion_analysis 是 JSON 字符串，解析失败时按无数据分析处理
const aiData = ref({})
const hasAiData = computed(() => Object.keys(aiData.value || {}).length > 0)
const emotionScorePercent = computed(() => {
    const n = Number(aiData.value?.emotionScore)
    return Number.isFinite(n) ? Math.min(100, Math.max(0, Math.round(n))) : 0
})
const suggestionList = computed(() => {
    const value = aiData.value?.suggestions
    if (Array.isArray(value)) return value.filter(Boolean)
    if (typeof value === 'string') {
        return value.split(/[;；\n]/).map((item) => item.trim()).filter(Boolean)
    }
    return []
})

const parseAiData = (raw) => {
    if (!raw) return {}
    if (typeof raw === 'object') return raw
    try {
        return JSON.parse(raw) || {}
    } catch (e) {
        console.warn('aiEmotionAnalysis 解析失败：', raw)
        return {}
    }
}

const riskMap = { '0': '正常', '1': '关注', '2': '预警', '3': '危机' }
const riskTagMap = { '0': 'success', '1': 'info', '2': 'warning', '3': 'danger' }
const getRiskText = (level) => riskMap[String(level)] || '-'
const getRiskTagType = (level) => riskTagMap[String(level)] || 'info'
const getScoreColor = (score) => (score >= 80 ? '#f56c6c' : score >= 60 ? '#e6a23c' : '#67c23a')
const formatAnalyzeTime = (value) => {
    if (value == null || value === '') return '-'
    const n = Number(value)
    if (!Number.isFinite(n)) return String(value)
    const date = new Date(n < 1e11 ? n * 1000 : n)
    if (Number.isNaN(date.getTime())) return String(value)
    const pad = (x) => String(x).padStart(2, '0')
    return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}`
}

// 回填日记数据（今日已有记录时用于回显）
const fillForm = (diary) => {
    if (!diary) return
    diaryForm.moodScore = diary.moodScore || 0
    diaryForm.emotion = diary.dominantEmotion || ''
    diaryForm.emotionTriggers = diary.emotionTriggers || ''
    diaryForm.diaryContent = diary.diaryContent || ''
    diaryForm.sleepQuality = diary.sleepQuality != null ? String(diary.sleepQuality) : ''
    diaryForm.stressLevel = diary.stressLevel != null ? String(diary.stressLevel) : ''
    aiData.value = parseAiData(diary.aiEmotionAnalysis)
}

// 历史记录列表
const historyList = ref([])

const getMoodTagType = (score) => {
    const n = Number(score) || 0
    if (n >= 7) return 'success'
    if (n >= 4) return 'info'
    return 'warning'
}

const loadHistory = async () => {
    try {
        const res = await getMyDiaries({ currentPage: 1, pageSize: 10 })
        historyList.value = res?.records || []
    } catch (e) {
        historyList.value = []
    }
}

const loadTodayDiary = async () => {
    try {
        const diary = await getTodayDiary()
        if (diary) fillForm(diary)
    } catch (e) {
        // 错误提示已在请求拦截器中统一处理
    }
}

const handleSubmit = async () => {
    if (submitting.value) return
    if (diaryForm.moodScore === 0) {
        ElMessage.warning('请先选择今日情绪评分')
        return
    }
    if (!diaryForm.emotion) {
        ElMessage.warning('请选择主要情绪')
        return
    }
    submitting.value = true
    try {
        const saved = await saveDiary({
            moodScore: diaryForm.moodScore,
            dominantEmotion: diaryForm.emotion,
            emotionTriggers: diaryForm.emotionTriggers,
            diaryContent: diaryForm.diaryContent,
            sleepQuality: diaryForm.sleepQuality ? Number(diaryForm.sleepQuality) : null,
            stressLevel: diaryForm.stressLevel ? Number(diaryForm.stressLevel) : null
        })
        ElMessage.success('记录成功')
        if (saved) fillForm(saved)
        loadHistory()
    } catch (e) {
        // 错误提示已在请求拦截器中统一处理
    } finally {
        submitting.value = false
    }
}

onMounted(() => {
    loadTodayDiary()
    loadHistory()
})
</script>

<style lang="scss" scoped>
.emotion-diary {
    background: #f5f7fa;
    min-height: calc(100vh - 64px - 52px);
    padding-bottom: 40px;
}
.page-banner {
    height: 84px;
    background: linear-gradient(90deg, #8bc34a 0%, #d7c33a 55%, #eda33f 100%);
    .banner-inner {
        max-width: 900px;
        height: 100%;
        margin: 0 auto;
        padding: 0 24px;
        display: flex;
        align-items: center;
        gap: 12px;
        .heart-icon {
            width: 30px;
            height: 30px;
        }
        .banner-title {
            font-size: 24px;
            font-weight: 600;
            color: #fff;
            margin: 0;
        }
    }
}
.diary-content {
    max-width: 900px;
    margin: 0 auto;
    padding: 24px;
}
.diary-card {
    background: #fff;
    border-radius: 8px;
    padding: 26px 28px;
    margin-bottom: 20px;
    box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
    .card-title {
        font-size: 18px;
        font-weight: 600;
        color: #303133;
        margin: 0 0 8px;
    }
    .card-subtitle {
        font-size: 13px;
        color: #909399;
        margin: 0 0 14px;
    }
}
.emotion-grid {
    margin-top: 18px;
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 14px;
    .emotion-option {
        height: 108px;
        border: 1px solid #e4e7ed;
        border-radius: 8px;
        background: #fff;
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        gap: 10px;
        cursor: pointer;
        transition: all 0.2s;
        &:hover {
            border-color: #a9c9f5;
        }
        &.active {
            border-color: #409eff;
            background: #ecf5ff;
        }
        .emotion-face {
            width: 40px;
            height: 40px;
        }
        .emotion-name {
            font-size: 13px;
            color: #606266;
        }
    }
}
.form-block {
    margin-bottom: 20px;
    .form-label {
        font-size: 14px;
        color: #303133;
        margin: 0 0 10px;
    }
}
.form-row {
    display: flex;
    gap: 20px;
    margin-bottom: 24px;
    .form-col {
        flex: 1;
        .form-label {
            font-size: 14px;
            color: #303133;
            margin: 0 0 10px;
        }
    }
}
.form-actions {
    display: flex;
    gap: 12px;
}
.ai-disclaimer {
    margin: 0 0 12px;
    font-size: 13px;
    color: #909399;
    line-height: 1.7;
}
.ai-summary {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 24px;
    padding: 4px 0 16px;
    .ai-summary-item,
    .ai-score {
        display: flex;
        align-items: center;
        gap: 10px;
    }
    .ai-score {
        flex: 1;
        min-width: 180px;
        :deep(.el-progress) {
            flex: 1;
        }
    }
}
.ai-label {
    font-size: 13px;
    color: #909399;
    white-space: nowrap;
}
.ai-block {
    margin-top: 14px;
    .ai-block-title {
        font-size: 14px;
        font-weight: 600;
        color: #303133;
        margin: 0 0 6px;
    }
    .ai-block-text {
        font-size: 13px;
        line-height: 1.7;
        color: #606266;
        margin: 0;
    }
}
.ai-suggestions {
    margin: 0;
    padding-left: 18px;
    li {
        font-size: 13px;
        line-height: 1.9;
        color: #606266;
    }
}
.ai-time {
    margin: 16px 0 0;
    font-size: 12px;
    color: #b0b3ba;
    text-align: right;
}
.history-list {
    margin-top: 8px;
    .history-item {
        padding: 12px 0;
        border-bottom: 1px dashed #ebeef5;
        &:last-child {
            border-bottom: none;
        }
        .history-head {
            display: flex;
            align-items: center;
            gap: 10px;
            margin-bottom: 6px;
            .history-date {
                font-size: 14px;
                font-weight: 600;
                color: #303133;
            }
            .history-score {
                font-size: 13px;
                color: #909399;
            }
        }
        .history-line {
            font-size: 13px;
            color: #606266;
            line-height: 1.7;
            margin: 0 0 4px;
            word-break: break-word;
        }
    }
}
</style>
