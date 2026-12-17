<template>
  <div class="dashboard-container">
     <el-row :gutter="20" class="stat-row">
        <el-col :span="6">
            <el-card v-if="overview">
                <div class="card-content">
                    <div class="avatar users">
                        <el-image style="width: 40px; height: 40px;" :src="iconUrl1" fit="contain" />
                    </div>
                    <div class="info">
                        <p class="title">总用户数</p>
                        <p class="number">{{ overview.totalUsers ?? '-' }}</p>
                        <p class="subtitle-title">活跃用户: {{ overview.activeUsers ?? '-' }}</p>
                    </div>
                    <div class="text">用户数</div>
                </div>
            </el-card>
        </el-col>
        <el-col :span="6">
            <el-card v-if="overview">
                <div class="card-content">
                    <div class="avatar like">
                        <el-image style="width: 40px; height: 40px;" :src="iconUrl2" fit="contain" />
                    </div>
                    <div class="info">
                        <p class="title">情绪日志</p>
                        <p class="number">{{ overview.totalDiaries ?? '-' }}</p>
                        <p class="subtitle-title">今日新增: {{ overview.todayNewDiaries ?? '-' }}</p>
                    </div>
                    <div class="text">日志</div>
                </div>
            </el-card>
        </el-col>
        <el-col :span="6">
            <el-card v-if="overview">
                <div class="card-content">
                    <div class="avatar comments">
                        <el-image style="width: 40px; height: 40px;" :src="iconUrl3" fit="contain" />
                    </div>
                    <div class="info">
                        <p class="title">咨询会话</p>
                        <p class="number">{{ overview.totalSessions ?? '-' }}</p>
                        <p class="subtitle-title">今日新增: {{ overview.todayNewSessions ?? '-' }}</p>
                    </div>
                    <div class="text">会话</div>
                </div>
            </el-card>
        </el-col>
        <el-col :span="6">
            <el-card v-if="overview">
                <div class="card-content">
                    <div class="avatar smile">
                        <el-image style="width: 40px; height: 40px;" :src="iconUrl4" fit="contain" />
                    </div>
                    <div class="info">
                        <p class="title">平均情绪</p>
                        <p class="number">{{ overview.avgMoodScore ?? '-' }}/10</p>
                        <p class="subtitle-title">情绪健康指数</p>
                    </div>
                    <div class="text">情绪</div>
                </div>
            </el-card>
        </el-col>
     </el-row>
     <el-row :gutter="20" style="margin-top: 20px;">
        <el-col :span="12">
            <el-card style="width: 100%;">
                <template #header>
                    <div class="card-header">
                        情绪趋势分析
                    </div>
                </template>
                <div class="chart-content">
                    <div ref="emotionChartRef" style="height: 100%;height: 300px;"></div>
                </div>
            </el-card>
        </el-col>
        <el-col :span="12">
            <el-card style="width: 100%;">
                <div class="consult-stats">
                    <div class="stat-item">
                        <p class="label">总会话数</p>
                        <p class="value">{{ consultStats.totalSessions ?? '-' }}</p>
                    </div>
                    <div class="stat-item">
                        <p class="label">平均时长</p>
                        <p class="value">{{ consultStats.avgDuration ?? '-' }}分钟</p>
                    </div>
                    <div class="stat-item">
                        <p class="label">活跃用户</p>
                        <p class="value">{{ consultStats.activeUsers ?? '-' }}</p>
                    </div>
                </div>
                <div class="chart-content">
                    <div ref="consultChartRef" style="height: 300px;"></div>
                </div>
            </el-card>
        </el-col>
     </el-row>
     <el-row :gutter="20" style="margin-top: 20px;">
        <el-col :span="24">
            <el-card style="width: 100%;">
                <template #header>
                    <div class="card-header">
                        用户活跃趋势
                    </div>
                </template>
                <div class="chart-content">
                    <div ref="activityChartRef" style="height: 300px;"></div>
                </div>
            </el-card>
        </el-col>
     </el-row>
  </div>
</template>

<script setup>
import { getAnalyticsOverview } from '@/api/admin'
import { onMounted, onUnmounted, ref } from 'vue'
import * as echarts from 'echarts'

// 用 import 引入图片，Vite 会自动解析路径并打包
// 原来的 new URL('@/assets/...', import.meta.url) 里的 @ 别名不会被解析，图片会 404
import iconUrl1 from '@/assets/images/users.png'
import iconUrl2 from '@/assets/images/like.png'
import iconUrl3 from '@/assets/images/comments.png'
import iconUrl4 from '@/assets/images/smile.png'

const aiData = ref({})

// 咨询统计
const consultStats = ref({})

// 情绪趋势分析图表
let emotionChart = null
const emotionChartRef = ref(null)
// 咨询活动统计图表
let consultChart = null
const consultChartRef = ref(null)
// 用户活跃趋势图表
let activityChart = null
const activityChartRef = ref(null)

// 初始化图表
const initCharts = () => {
    initEmotionChart()
    initConsultChart()
    initActivityChart()
}


// 初始化情绪趋势分析图表
const initEmotionChart = () => {
    if (!emotionChartRef.value) {
        return
    }
    if(emotionChart) {
        emotionChart.dispose()
    }
    emotionChart = echarts.init(emotionChartRef.value)  

    const TrendData = aiData.value.emotionTrend || []

    // 配置项
    const option = {

        title: {
            text: '情绪趋势分析',
            textStyle: {
                fontSize: 16,   
                color: '#2d3436',
                fontWeight: '600'
            },
            left: 'center',
            top: 2
        },
        tooltip: {
            trigger: 'axis',
            borderColor: '#fab1a0',
            borderWidth: 1,
            textStyle: {
                color: '#2d3436'
            },
            axisPointer: {
                type: 'line'
            }
        },
        legend: {
            data: ['平均情绪评分','记录数量'],
            top: 40
        },
        grid: {
            top: 60,
            bottom: '2%',
            left: '3%',
            right: '3%'
        },
        xAxis: {
            type: 'category',
            data: TrendData.map(item => item.date),
            axisLine: {
                lineStyle: {
                    color: '#2d3436'
                }
            }
        },
        yAxis: [{
            type: 'value',
            name: '情绪评分',
            position: 'left',
            axisLine: {
                lineStyle: {
                    color: '#2d3436'
                }
            }
        },{
            type: 'value',
            name: '记录数量',
            position: 'right',
            axisLine: {
                lineStyle: {
                    color: '#2d3436'
                }
            }
        }],
        series: [{
            name: '平均情绪评分',
            type: 'line',
            data: TrendData.map(item => item.avgMoodScore),
            smooth: true,
            lineStyle: {
                width: 3,
                color: '#faebaf',
            },
            itemStyle: {
                color: '#faebaf',
            }
        },{
            name: '记录数量',
            type: 'line',
            data: TrendData.map(item => item.recordCount),
            smooth: true,
            lineStyle: {
                width: 3,
                color: '#eeb5a3',
            },
            itemStyle: {
                color: '#eeb5a3',
            }
        }]

    }
    emotionChart.setOption(option)
    
}

// 咨询活动统计（柱状图）
const initConsultChart = () => {
    if (!consultChartRef.value) {
        return
    }
    if (consultChart) {
        consultChart.dispose()
    }
    consultChart = echarts.init(consultChartRef.value)

    const trend = consultStats.value.dailyTrend || []

    const option = {
        title: {
            text: '咨询活动统计',
            textStyle: {
                fontSize: 14,
                color: '#2d3436',
                fontWeight: '600'
            },
            left: 'center',
            top: 0
        },
        tooltip: {
            trigger: 'axis',
            axisPointer: {
                type: 'shadow'
            }
        },
        legend: {
            data: ['会话数量', '参与用户数'],
            top: 25
        },
        grid: {
            top: 60,
            bottom: '2%',
            left: '3%',
            right: '3%'
        },
        xAxis: {
            type: 'category',
            data: trend.map(item => item.date),
            axisLine: {
                lineStyle: {
                    color: '#2d3436'
                }
            }
        },
        yAxis: {
            type: 'value',
            axisLine: {
                lineStyle: {
                    color: '#2d3436'
                }
            }
        },
        series: [{
            name: '会话数量',
            type: 'bar',
            data: trend.map(item => item.sessionCount),
            barWidth: 6,
            itemStyle: {
                color: '#4a90e2'
            }
        }, {
            name: '参与用户数',
            type: 'bar',
            data: trend.map(item => item.userCount),
            barWidth: 6,
            itemStyle: {
                color: '#f5b041'
            }
        }]
    }
    consultChart.setOption(option)
}

// 用户活跃趋势（多折线图）
const initActivityChart = () => {
    if (!activityChartRef.value) {
        return
    }
    if (activityChart) {
        activityChart.dispose()
    }
    activityChart = echarts.init(activityChartRef.value)

    const trend = aiData.value.userActivity?.dailyTrend || []

    const option = {
        title: {
            text: '用户活跃趋势',
            textStyle: {
                fontSize: 16,
                color: '#2d3436',
                fontWeight: '600'
            },
            left: 'center',
            top: 2
        },
        tooltip: {
            trigger: 'axis'
        },
        legend: {
            data: ['活跃用户', '新增用户', '日记用户', '咨询用户'],
            top: 40
        },
        grid: {
            top: 70,
            bottom: '2%',
            left: '3%',
            right: '3%'
        },
        xAxis: {
            type: 'category',
            data: trend.map(item => item.date),
            axisLine: {
                lineStyle: {
                    color: '#2d3436'
                }
            }
        },
        yAxis: {
            type: 'value',
            axisLine: {
                lineStyle: {
                    color: '#2d3436'
                }
            }
        },
        series: [{
            name: '活跃用户',
            type: 'line',
            smooth: true,
            data: trend.map(item => item.activeUsers),
            lineStyle: { width: 2, color: '#5b9bd5' },
            itemStyle: { color: '#5b9bd5' },
            areaStyle: { color: 'rgba(91, 155, 213, 0.15)' }
        }, {
            name: '新增用户',
            type: 'line',
            smooth: true,
            data: trend.map(item => item.newUsers),
            lineStyle: { width: 2, color: '#f7c873' },
            itemStyle: { color: '#f7c873' },
            areaStyle: { color: 'rgba(247, 200, 115, 0.15)' }
        }, {
            name: '日记用户',
            type: 'line',
            smooth: true,
            data: trend.map(item => item.diaryUsers),
            lineStyle: { width: 2, color: '#6fbf73' },
            itemStyle: { color: '#6fbf73' },
            areaStyle: { color: 'rgba(111, 191, 115, 0.15)' }
        }, {
            name: '咨询用户',
            type: 'line',
            smooth: true,
            data: trend.map(item => item.consultationUsers),
            lineStyle: { width: 2, color: '#e88a7a' },
            itemStyle: { color: '#e88a7a' },
            areaStyle: { color: 'rgba(232, 138, 122, 0.15)' }
        }]
    }
    activityChart.setOption(option)
}


// 单独存一份 overview，模板里用 v-if="overview" 判断，数据没回来时不渲染也不会报错
const overview = ref(null)

// 窗口尺寸变化时让所有图表自适应，避免 canvas 撑出卡片出现滚动条、图表被裁切
const handleResize = () => {
    [emotionChart, consultChart, activityChart].forEach(chart => chart && chart.resize())
}

onMounted(async () => {
    try {
        const res = await getAnalyticsOverview()
        aiData.value = res || {}
        consultStats.value = res?.consultationStats ?? {}
        overview.value = res?.systemOverview ?? null
        initCharts()
    } catch (e) {
        console.error('获取概览统计失败：', e)
        overview.value = null
        initCharts()
    }
    window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
    window.removeEventListener('resize', handleResize)
    ;[emotionChart, consultChart, activityChart].forEach(chart => chart && chart.dispose())
})
</script>

<style lang="scss" scoped>
.dashboard-container {
    .el-card {
        border-radius: 6px;
        border: none;
    }
    /* 四张统计卡片自动等高：col 变成 flex，卡片撑满 */
    .stat-row .el-col {
        display: flex;
    }
    .stat-row .el-card {
        flex: 1;
    }
}
/* 图表容器：必须给固定高度，否则空 div 高度为 0，整张卡片会被压成一条 */
.chart-content {
    height: 300px;
    overflow: hidden;
}
.consult-stats {
    display: flex;
    justify-content: space-around;
    padding: 5px 0 10px;
    .stat-item {
        text-align: center;
        .label {
            margin: 0 0 4px;
            font-size: 13px;
            color: #909399;
        }
        .value {
            margin: 0;
            font-size: 18px;
            font-weight: 600;
            color: #303133;
        }
    }
}
.card-content {
    display: flex;
    align-items: center;
    gap: 12px;
    .avatar {
        width: 48px;
        height: 48px;
        border-radius: 8px;
        display: flex;
        align-items: center;
        justify-content: center;
        flex: none;
        background: #f2f6fc;
        &.users {
            background: #ecf5ff;
        }
        &.like {
            background: #f0f9eb;
        }
        &.comments {
            background: #fdf6ec;
        }
        &.smile {
            background: #fef0f0;
        }
    }
    .info {
        flex: 1;
        min-width: 0;
        .title {
            margin: 0;
            font-size: 13px;
            color: #909399;
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
        }
        .number {
            margin: 2px 0;
            font-size: 22px;
            font-weight: 500;
            color: #303133;
            line-height: 1.3;
            white-space: nowrap;
        }
        .subtitle-title {
            margin: 0;
            font-size: 12px;
            color: #c0c4cc;
            line-height: 1.4;
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
        }
    }
    .text {
        flex: none;
        font-size: 12px;
        color: #c0c4cc;
    }
}
</style>
