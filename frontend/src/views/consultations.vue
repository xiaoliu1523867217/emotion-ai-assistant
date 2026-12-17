<template>
    <div class="content-card" style="background: #fff; border-radius: 4px; padding: 15px;">
       <PageHead title="咨询记录" />
       <el-table
            :data="tableData"   
            style="width: 100%"
        >
            <el-table-column  label="用户信息" width="200" >
                <template #default="scope">
                    <div class="user-info">
                        <el-avatar :size="40">
                            <el-icon><user /></el-icon>
                        </el-avatar>
                        <div>
                            <div class="user-name">{{scope.row.userNickname}}</div>
                            <div class="user-time">{{scope.row.createdAt}}</div>
                        </div>
                    </div>
                </template>
            </el-table-column>
            <el-table-column  label="情绪日志"  >
                <template #default="scope">
                    <div class="session-title">{{scope.row.sessionTitle}}</div>
                    <div class="session-preview">{{scope.row.lastMessageContent}}</div>
                </template>
            </el-table-column>
            <el-table-column  prop="messageCount" label="消息数" width="100" align="center" />
            <el-table-column  prop="lastMessageTime" label="时间" width="180" align="center" />
            <el-table-column  label="操作" width="100" align="center" >
                <template #default="scope">
                    <el-button type="primary" text @click="viewSessionDetail(scope.row)">查看详情</el-button>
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
            v-model="showDetailDialog"
            title="咨询会话详情"
            width="70%"
            :close-on-click-modal="false"
        >
            <div class="session-detail">
                <div class="detail-header">
                    <div class="detail-row">
                        <span class="detail-label">用户:</span>
                        <span class="detail-value">{{ sessionDetail.userNickname }}</span>
                    </div>
                    <div class="detail-row">
                        <span class="detail-label">开始时间:</span>
                        <span class="detail-value">{{ sessionDetail.createdAt }}</span>
                    </div>
                    <div class="detail-row">
                        <span class="detail-label">消息数:</span>
                        <span class="detail-value">{{ sessionDetail.messageCount }}</span>
                    </div>
                </div>
                <div class="message-container">
                    <h4 class="message-title">对话记录</h4>
                    <div class="message-list" v-loading="loadingMessages">
                        <div v-for="message in sessionMessages" :key="message.id" class="message-item" :class="message.senderType === 1 ? 'user-message' : 'ai-message'">
                            <div class="message-header">
                                <span class="sender">{{ message.senderType === 1 ? '用户' : 'AI助手' }}</span>
                                <span class="time">{{ message.createdAt }}</span>
                            </div>
                            <div class="message-content">{{ message.content }}</div>
                        </div>
                    </div>
                </div>
            </div>
            <template #footer>
                <el-button @click="showDetailDialog = false">关闭</el-button>
            </template>
        </el-dialog>
    </div>
</template>

<script setup>
import { getConsultationPage, getSessionDetail } from '@/api/admin'
import { onMounted, ref, reactive } from 'vue' 
import PageHead from '@/components/PageHead.vue'


const tableData = ref([])

const pagination = reactive({
    total: 0,
    pageSize: 10,
    currentPage: 1
})
// 查看会话详情
const sessionDetail = ref({})
const sessionMessages = ref([])
const loadingMessages = ref(false)



const viewSessionDetail = (row) => {
    loadingMessages.value = true
    getSessionDetail(row.id).then(res => {
        loadingMessages.value = false
        sessionMessages.value = res
        sessionDetail.value = row
        showDetailDialog.value = true
    })
    
}

const handleChange = (page) => {
    pagination.currentPage = page
    handleSearch()
}

const handleSearch = () => {
    getConsultationPage(pagination).then(res => {
        const {records,total} = res
        tableData.value = records 
        pagination.total = total 
    })
}


// 会话详情弹窗
const showDetailDialog = ref(false)

onMounted(() => {
    handleSearch()
})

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
        color: #303133;
    }
    .user-time {
        font-size: 12px;
        color: #909399;
    }
}
.session-title {
    font-size: 14px;
    color: #303133;
    margin-bottom: 4px;
}
.session-preview {
    font-size: 12px;
    color: #909399;
    overflow: hidden;
    white-space: nowrap;
    text-overflow: ellipsis;
}
.session-detail {
    padding: 0 10px;
}
.detail-header {
    margin-bottom: 20px;
}
.detail-row {
    display: flex;
    align-items: center;
    margin-bottom: 8px;
    font-size: 14px;
    .detail-label {
        width: 70px;
        color: #606266;
    }
    .detail-value {
        color: #303133;
    }
}
.message-title {
    font-size: 15px;
    color: #303133;
    margin-bottom: 10px;
}
.message-list {
    height: 360px;
    overflow-y: auto;
    border: 1px solid #ebeef5;
    border-radius: 4px;
    padding: 12px;
}
.message-item {
    padding: 10px 12px;
    border-radius: 6px;
    margin-bottom: 12px;
    &:last-child {
        margin-bottom: 0;
    }
    &.user-message {
        background: #ecf5ff;
    }
    &.ai-message {
        background: #f0f9eb;
    }
    .message-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 6px;
        font-size: 12px;
        color: #909399;
        .sender {
            font-weight: 600;
            color: #606266;
        }
    }
    .message-content {
        font-size: 14px;
        color: #303133;
        line-height: 1.7;
        white-space: pre-wrap;
        word-break: break-word;
    }
}
</style>