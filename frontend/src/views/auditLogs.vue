<template>
    <div class="content-card">
        <PageHead title="审计日志" />
        <p class="audit-tip">记录管理员查看个人数据、修改或删除内容等敏感操作，仅供追溯，不在界面提供修改或删除。</p>
        <el-table :data="tableData" v-loading="loading" style="width: 100%">
            <el-table-column prop="createdAt" label="时间" width="180" />
            <el-table-column prop="operatorUsername" label="管理员" width="130" />
            <el-table-column label="操作" width="210">
                <template #default="scope">{{ actionText(scope.row.action) }}</template>
            </el-table-column>
            <el-table-column prop="targetType" label="对象类型" width="180" show-overflow-tooltip />
            <el-table-column prop="targetId" label="对象 ID" width="130" show-overflow-tooltip />
            <el-table-column prop="detail" label="说明 / 筛选条件" min-width="200" show-overflow-tooltip />
        </el-table>
        <el-pagination
            class="audit-pagination"
            layout="total, prev, pager, next"
            :total="total"
            :page-size="pageSize"
            :current-page="currentPage"
            @current-change="handlePageChange"
        />
    </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import PageHead from '@/components/PageHead.vue'
import { getAuditLogs } from '@/api/admin'

const actionLabels = {
    VIEW_EMOTION_DIARIES: '查看情感日志列表',
    DELETE_EMOTION_DIARY: '删除情感日志',
    VIEW_CONSULTATION_SESSIONS: '查看咨询会话列表',
    VIEW_CONSULTATION_MESSAGES: '查看咨询会话消息',
    CREATE_ARTICLE: '新建知识文章',
    UPDATE_ARTICLE: '编辑知识文章',
    CHANGE_ARTICLE_STATUS: '发布 / 下线文章',
    DELETE_ARTICLE: '删除知识文章',
    UPLOAD_IMAGE: '上传图片'
}

const actionText = (action) => actionLabels[action] || action || '-'
const tableData = ref([])
const total = ref(0)
const pageSize = ref(20)
const currentPage = ref(1)
const loading = ref(false)

const load = async () => {
    loading.value = true
    try {
        const res = await getAuditLogs({ currentPage: currentPage.value, pageSize: pageSize.value })
        tableData.value = res?.records || []
        total.value = res?.total || 0
    } catch (e) {
        tableData.value = []
        total.value = 0
    } finally {
        loading.value = false
    }
}

const handlePageChange = (page) => {
    currentPage.value = page
    load()
}

onMounted(load)
</script>

<style lang="scss" scoped>
.content-card {
    background: #fff;
    border-radius: 4px;
    padding: 15px;
}
.audit-tip {
    margin: 0 0 14px;
    color: #909399;
    font-size: 13px;
    line-height: 1.7;
}
.audit-pagination {
    margin-top: 22px;
}
</style>
