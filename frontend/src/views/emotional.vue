<template>
    <div class="content-card" style="background: #fff; border-radius: 4px; padding: 15px;">
        <PageHead title="情感日志" />
        <TableSearch :formItem="formItem" @search="handleSearch" />
        <el-table
            :data="tableData"
            style="width: 100%"
        >
            <el-table-column prop="userId" label="ID" width="70" />
            <el-table-column label="会话ID" width="140">
                <template #default="scope">
                    <div class="user-info">
                        <el-avatar :size="32">
                            <el-icon><user /></el-icon>
                        </el-avatar>
                        <span class="user-name">{{ scope.row.nickname || '-' }}</span>
                    </div>
                </template>
            </el-table-column>
            <el-table-column prop="diaryDate" label="记录日期" width="120" />
            <el-table-column label="情绪评分" width="230">
                <template #default="scope">
                    <el-rate :model-value="Number(scope.row.moodScore) || 0" :max="10" size="small" disabled />
                </template>
            </el-table-column>
            <el-table-column label="生活指标" width="140">
                <template #default="scope">
                    <div>
                        <p>睡眠：{{ scope.row.sleepQuality ?? '-' }} / 5</p>
                        <p>压力：{{ scope.row.stressLevel ?? '-' }} / 5</p>
                    </div>
                </template>
            </el-table-column>
            <el-table-column prop="emotionTriggers" label="情绪触发因素" width="140" show-overflow-tooltip />
            <el-table-column prop="diaryContent" label="日记内容" width="220" show-overflow-tooltip />
            <el-table-column label="操作" width="160" align="center">
                <template #default="scope">
                    <el-button @click="viewSessionDetail(scope.row)" text type="primary">详情</el-button>
                    <el-button @click="handleDelete(scope.row)" text type="danger">删除</el-button>
                </template>
            </el-table-column>
        </el-table>
        <el-pagination
            style="margin-top: 25px;"
            layout="prev, pager, next"
            :total="pagination.total"
            :page-size="pagination.pageSize"
            :current-page="pagination.currentPage"
            @current-change="handleChange"
        />
        <el-dialog
            v-model="detailDialogVisible"
            title="情绪日志详情"
            width="800px"
            top="6vh"
            class="detail-dialog"
        >
            <div v-if="currentDetail">
                <div class="detail-section">
                    <h4>用户信息</h4>
                    <el-descriptions :column="2" border>
                        <el-descriptions-item label="用户名">{{ currentDetail.username || '-' }}</el-descriptions-item>
                        <el-descriptions-item label="昵称">{{ currentDetail.nickname || '-' }}</el-descriptions-item>
                        <el-descriptions-item label="用户ID">{{ currentDetail.userId ?? '-' }}</el-descriptions-item>
                        <el-descriptions-item label="记录日期">{{ currentDetail.diaryDate || '-' }}</el-descriptions-item>
                    </el-descriptions>
                </div>
                <div class="detail-section">
                    <h4>情绪状态</h4>
                    <el-descriptions :column="2" border>
                        <el-descriptions-item label="情绪评分">
                            <el-rate :model-value="Number(currentDetail.moodScore) || 0" :max="10" size="small" disabled />
                        </el-descriptions-item>
                        <el-descriptions-item label="主要情绪">
                            <el-tag :type="getEmotionalType(currentDetail.dominantEmotion)">
                                {{ currentDetail.dominantEmotion || '-' }}
                            </el-tag>
                        </el-descriptions-item>
                        <el-descriptions-item label="睡眠质量">{{ currentDetail.sleepQuality ?? '-' }}/5</el-descriptions-item>
                        <el-descriptions-item label="压力水平">{{ currentDetail.stressLevel ?? '-' }}/5</el-descriptions-item>
                    </el-descriptions>
                </div>
                <div class="detail-section">
                    <h4>日记内容</h4>
                    <el-descriptions :column="1" border>
                        <el-descriptions-item label="情绪触发因素">{{ currentDetail.emotionTriggers || '无' }}</el-descriptions-item>
                        <el-descriptions-item label="日记内容">{{ currentDetail.diaryContent || '无' }}</el-descriptions-item>
                    </el-descriptions>
                </div>
                <div class="detail-section">
                    <h4>AI情绪分析结果</h4>
                    <template v-if="hasAiData">
                        <el-descriptions :column="2" border>
                            <el-descriptions-item label="主要情绪">
                                <el-tag :type="getAiEmotionalType(aiData.primaryEmotion)">
                                    {{ aiData.primaryEmotion || '-' }}
                                </el-tag>
                            </el-descriptions-item>
                            <el-descriptions-item label="情绪强度">
                                <div class="score-line">
                                    <el-progress
                                        :percentage="scorePercent"
                                        :color="getEmotionScoreColor(scorePercent)"
                                        :stroke-width="8"
                                        :show-text="false"
                                        style="flex: 1;"
                                    />
                                    <span class="score-text">{{ scorePercent }}%</span>
                                </div>
                            </el-descriptions-item>
                            <el-descriptions-item label="风险等级">
                                <el-tag :type="getRiskLevelTagType(aiData.riskLevel)">
                                    {{ getRiskLevelText(aiData.riskLevel) }}
                                </el-tag>
                            </el-descriptions-item>
                            <el-descriptions-item label="情绪性质">
                                <el-tag :type="getEmotionNatureTagType(aiData.emotionType)">
                                    {{ aiData.emotionType || '-' }}
                                </el-tag>
                            </el-descriptions-item>
                        </el-descriptions>
                    </template>
                    <el-empty v-else :image-size="60" description="暂无 AI 分析结果" />
                </div>

                <template v-if="hasAiData">
                    <div class="detail-section">
                        <h4>专业建议</h4>
                        <div class="text-panel">{{ aiData.professionalAdvice || aiData.suggestion || '无' }}</div>
                    </div>
                    <div class="detail-section">
                        <h4>风险描述</h4>
                        <div class="text-panel">{{ aiData.riskDescription || '无' }}</div>
                    </div>
                    <div class="detail-section">
                        <h4>改善建议</h4>
                        <div class="text-panel">
                            <ul v-if="suggestionList.length" class="advice-list">
                                <li v-for="(item, index) in suggestionList" :key="index">{{ item }}</li>
                            </ul>
                            <span v-else>无</span>
                        </div>
                    </div>
                    <p class="analyze-time">分析时间：{{ formatTime(aiData.analyzeTime) }}</p>
                </template>

                <div class="detail-section">
                    <h4>时间信息</h4>
                    <el-descriptions :column="2" border>
                        <el-descriptions-item label="创建时间">
                            {{ formatTime(aiData.createdAt || currentDetail.createTime) }}
                        </el-descriptions-item>
                        <el-descriptions-item label="更新时间">
                            {{ formatTime(aiData.updatedAt || currentDetail.updateTime) }}
                        </el-descriptions-item>
                    </el-descriptions>
                </div>
            </div>
            <template #footer>
                <el-button @click="detailDialogVisible = false">关闭</el-button>
            </template>
        </el-dialog>
    </div>
</template>

<script setup>
import PageHead from '@/components/PageHead.vue'
import TableSearch from '@/components/TableSearch.vue'
import { ref, onMounted, reactive, computed } from 'vue'
import { getEmotionalPage, deleteEmotional } from '@/api/admin'
import { ElMessageBox, ElMessage } from 'element-plus'

// ==================== 情绪 → 标签颜色 ====================
// 统一一张表，日记里的情绪和 AI 分析的情绪都用它
const emotionTagMap = {
    // 正向
    '快乐': 'success',
    '喜悦': 'success',
    '愉悦': 'success',
    '满足': 'success',
    '温暖': 'success',
    '期待': 'success',
    '平静': 'success',
    // 需要留意
    '兴奋': 'warning',
    '焦虑': 'warning',
    '烦躁': 'warning',
    '压力': 'warning',
    '疲惫': 'warning',
    // 负向
    '愤怒': 'danger',
    '恐惧': 'danger',
    '悲伤': 'info',
    '低落': 'info',
    '沮丧': 'info',
    '中性': 'info',
}

const getEmotionalType = (emotion) => emotionTagMap[emotion] || 'info'

// 注意：必须有 emotion 参数，否则函数内部拿不到值
const getAiEmotionalType = (emotion) => emotionTagMap[emotion] || 'info'

const getRiskLevelTagType = (riskLevel) => {
    const riskTypesMap = {
        '0': 'success',
        '1': 'info',
        '2': 'warning',
        '3': 'danger',
    }
    return riskTypesMap[String(riskLevel)] || 'info'
}

const getRiskLevelText = (riskLevel) => {
    const riskTypesMap = {
        '0': '正常',
        '1': '关注',
        '2': '预警',
        '3': '危机',
    }
    return riskTypesMap[String(riskLevel)] || '-'
}

// 情绪强度 → 进度条颜色（0-100 分制，越高越需要关注）
const getEmotionScoreColor = (score) => {
    const s = Number(score) || 0
    if (s >= 80) return '#f56c6c'
    if (s >= 60) return '#e6a23c'
    if (s >= 40) return '#909399'
    return '#67c23a'
}

// 情绪性质 → 标签颜色
const getEmotionNatureTagType = (type) => {
    const natureTypesMap = {
        '正常情绪': 'success',
        '正向情绪': 'success',
        '积极情绪': 'success',
        '中性情绪': 'info',
        '负向情绪': 'warning',
        '消极情绪': 'warning',
        '高风险情绪': 'danger',
    }
    return natureTypesMap[type] || 'info'
}

// 时间格式化：兼容 13 位毫秒 / 10 位秒级时间戳 / 已格式化的字符串
const formatTime = (val) => {
    if (val === null || val === undefined || val === '') return '-'
    if (typeof val === 'number' || /^\d+$/.test(String(val))) {
        let n = Number(val)
        if (n < 1e11) n *= 1000
        const d = new Date(n)
        if (Number.isNaN(d.getTime())) return String(val)
        const p = (x) => String(x).padStart(2, '0')
        return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())} ${p(d.getHours())}:${p(d.getMinutes())}:${p(d.getSeconds())}`
    }
    return String(val)
}

// ==================== 筛选条件 ====================
// 情绪评分是 1-10 分制（与前台情绪日记 el-rate :max="10" 保持一致）
const formItem = [
    { comp: 'input', label: '用户ID', prop: 'userId', placeholder: '请输入用户ID' },
    {
        comp: 'select',
        label: '情绪评分',
        prop: 'moodScoreRange',
        placeholder: '请选择评分范围',
        options: [
            { label: '低分(1-3分)', value: '1-3' },
            { label: '中分(4-6分)', value: '4-6' },
            { label: '较高(7-8分)', value: '7-8' },
            { label: '高分(9-10分)', value: '9-10' },
        ],
    },
]

// ==================== 列表 ====================
const tableData = ref([])

const pagination = reactive({
    currentPage: 1,
    pageSize: 10,
    total: 0,
})

const queryForm = ref({})

const handleSearch = async (formData) => {
    if (formData) {
        queryForm.value = Object.fromEntries(
            Object.entries({ ...formData }).filter(([, value]) => value !== '' && value != null)
        )
        pagination.currentPage = 1
    }

    const { currentPage, pageSize } = pagination
    try {
        const res = await getEmotionalPage({
            currentPage,
            pageSize,
            ...queryForm.value,
        })
        tableData.value = res?.records ?? []
        pagination.total = res?.total ?? 0
    } catch (e) {
        console.error('获取情感日志失败：', e)
        tableData.value = []
        pagination.total = 0
    }
}

onMounted(() => {
    handleSearch({})
})

const handleChange = (page) => {
    if (page === pagination.currentPage) return
    pagination.currentPage = page
    handleSearch()
}

// ==================== 详情弹窗 ====================
const detailDialogVisible = ref(false)
// 初始必须是 null，否则弹窗还没打开就会渲染空数据
const currentDetail = ref(null)
const aiData = ref({})

const hasAiData = computed(() => Object.keys(aiData.value || {}).length > 0)

// 情绪强度百分比，限制在 0-100，防止后端给超范围的值
const scorePercent = computed(() => {
    const n = Number(aiData.value?.emotionScore)
    if (!Number.isFinite(n)) return 0
    return Math.min(100, Math.max(0, Math.round(n)))
})

// 改善建议：后端可能返回数组，也可能返回分号/换行分隔的字符串
const suggestionList = computed(() => {
    const s = aiData.value?.suggestions ?? aiData.value?.suggestion
    if (!s) return []
    if (Array.isArray(s)) return s.filter(Boolean)
    return String(s)
        .split(/[;；\n]/)
        .map((t) => t.trim())
        .filter(Boolean)
})

const viewSessionDetail = (row) => {
    currentDetail.value = row
    aiData.value = {}

    // 后端返回的可能是 JSON 字符串，解析失败不能让整个弹窗挂掉
    if (row?.aiEmotionAnalysis) {
        try {
            aiData.value = JSON.parse(row.aiEmotionAnalysis) || {}
        } catch (e) {
            console.warn('aiEmotionAnalysis 解析失败：', row.aiEmotionAnalysis)
            aiData.value = {}
        }
    }

    detailDialogVisible.value = true
}

// ==================== 删除 ====================
const handleDelete = (row) => {
    // 用记录本身的信息拼提示语，字段缺失时也不会出现 undefined
    const who = row.nickname ? `${row.nickname} ` : ''
    const when = row.diaryDate ? `（${row.diaryDate}）` : ''
    ElMessageBox.confirm(
        `确定要删除 ${who}这条情绪日志${when}吗？删除后不可恢复。`,
        '删除确认',
        {
            confirmButtonText: '确定删除',
            cancelButtonText: '取消',
            type: 'warning',
        }
    )
        .then(async () => {
            try {
                await deleteEmotional(row.id)
                ElMessage.success('删除成功')
                // 当前页只剩这一条时，删完回退一页，避免停在空页
                if (tableData.value.length === 1 && pagination.currentPage > 1) {
                    pagination.currentPage -= 1
                }
                handleSearch()
            } catch (e) {
                ElMessage.error(e || '删除失败')
            }
        })
        .catch(() => {})
}
</script>

<style lang="scss" scoped>
.content-card {
    background: #fff;
    border-radius: 4px;
    padding: 15px;
}
.user-info {
    display: flex;
    align-items: center;
    gap: 10px;
    .user-name {
        font-size: 14px;
        color: #606266;
    }
}
.detail-section {
    margin-bottom: 20px;
    h4 {
        margin: 0 0 10px;
        font-size: 14px;
        color: #303133;
    }
}
.text-panel {
    border: 1px solid #e4e7ed;
    border-radius: 4px;
    background: #fafafa;
    padding: 10px 12px;
    font-size: 13px;
    line-height: 1.7;
    color: #606266;
    min-height: 38px;
    box-sizing: border-box;
    white-space: pre-wrap;
    word-break: break-word;
}
.advice-list {
    margin: 0;
    padding-left: 18px;
    li {
        line-height: 1.9;
    }
}
.analyze-time {
    margin: 0 0 20px;
    font-size: 12px;
    color: #909399;
}
.score-line {
    display: flex;
    align-items: center;
    gap: 10px;
    .score-text {
        font-size: 12px;
        color: #606266;
        min-width: 38px;
        text-align: right;
        flex: none;
    }
}
</style>

<style lang="scss">
/* 弹窗内容较长，让 body 内部滚动，保证底部「关闭」按钮始终可见 */
.detail-dialog .el-dialog__body {
    max-height: 66vh;
    overflow-y: auto;
    padding-top: 10px;
}
</style>
