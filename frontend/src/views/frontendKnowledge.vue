<template>
    <div class="frontend-knowledge">
        <!-- 顶部横幅 -->
        <div class="page-banner">
            <div class="banner-inner">
                <svg class="book-icon" viewBox="0 0 24 24" fill="#fff">
                    <path d="M4 3h6a3 3 0 0 1 3 3v14a2.5 2.5 0 0 0-2.5-2.5H4V3zm16 0h-6a3 3 0 0 0-3 3v14a2.5 2.5 0 0 1 2.5-2.5H20V3z" />
                </svg>
                <h1 class="banner-title">心理健康知识库</h1>
            </div>
        </div>

        <div class="knowledge-content">
            <!-- 左侧推荐阅读 -->
            <div class="side-card">
                <p class="side-title">推荐阅读</p>
                <div class="side-item" v-for="(item, index) in recommendList" :key="index" @click="openDetail(item.id)">
                    <p class="side-item-title">{{ item.title }}</p>
                    <p class="side-item-count">📊 阅读量：{{ item.readCount }}</p>
                </div>
            </div>

            <!-- 右侧文章列表 -->
            <div class="article-list">
                <div class="article-card" v-for="article in articleList" :key="article.id">
                    <div class="article-cover">
                        <img :src="article.coverImage || defaultCover" alt="文章封面" class="cover-img" />
                    </div>
                    <div class="article-info">
                        <div class="article-title-row">
                            <h3 class="article-title" @click="openDetail(article.id)">{{ article.title }}</h3>
                            <span class="article-tag">{{ article.category }}</span>
                        </div>
                        <p class="article-meta">
                            <el-icon><User /></el-icon>
                            <span>{{ article.author }}</span>
                        </p>
                        <p class="article-meta">
                            <el-icon><Calendar /></el-icon>
                            <span>{{ article.publishDate }}</span>
                        </p>
                        <p class="article-meta">
                            <el-icon><View /></el-icon>
                            <span>观看人数：{{ article.viewCount }}</span>
                        </p>
                    </div>
                </div>

                <div class="pagination-wrapper">
                    <el-pagination
                        v-model:current-page="pagination.currentPage"
                        v-model:page-size="pagination.pageSize"
                        :page-sizes="[5, 10, 20]"
                        :total="pagination.total"
                        layout="total, sizes, prev, pager, next, jumper"
                        @current-change="handlePageChange"
                        @size-change="handleSizeChange"
                    />
                </div>
            </div>
        </div>

        <!-- 文章详情弹窗 -->
        <el-dialog
            v-model="detailVisible"
            :title="detailArticle.title || '文章详情'"
            width="760px"
            top="6vh"
            class="article-detail-dialog"
        >
            <div v-loading="detailLoading" class="article-detail">
                <template v-if="detailArticle.id">
                    <div class="detail-meta">
                        <span>分类：{{ categoryMap[detailArticle.categoryId] || '-' }}</span>
                        <span>作者：{{ detailArticle.authorName || '-' }}</span>
                        <span>发布时间：{{ (detailArticle.updatedAt || detailArticle.createdAt || '').slice(0, 10) }}</span>
                        <span>阅读量：{{ detailArticle.readCount ?? 0 }}</span>
                    </div>
                    <p v-if="detailArticle.summary" class="detail-summary">{{ detailArticle.summary }}</p>
                    <img :src="detailArticle.coverImage || defaultCover" class="detail-cover" alt="封面图片" />
                    <div class="detail-content" v-html="detailArticle.content"></div>
                </template>
                <el-empty v-else :image-size="60" description="暂无文章内容" />
            </div>
            <template #footer>
                <el-button @click="detailVisible = false">关闭</el-button>
            </template>
        </el-dialog>
    </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { User, Calendar, View } from '@element-plus/icons-vue'
import { categoryTree, articlePage, getArticleDetail } from '@/api/admin'
import defaultCover from '@/assets/images/book.png'

// 文章列表
const articleList = ref([])
// 分类名称映射
const categoryMap = reactive({})

const pagination = reactive({
    currentPage: 1,
    pageSize: 10,
    total: 0
})

// 加载分类（把 categoryId 转成分类名称）
const loadCategories = async () => {
    try {
        const data = await categoryTree()
        data.forEach(item => {
            categoryMap[item.categoryId] = item.categoryName
        })
    } catch (e) {
        // 错误提示已在请求拦截器中统一处理
    }
}

// 加载已发布的文章
const loadArticles = async () => {
    try {
        const res = await articlePage({
            currentPage: pagination.currentPage,
            pageSize: pagination.pageSize,
            status: '1'
        })
        const records = res?.records || []
        pagination.total = res?.total || 0
        articleList.value = records.map(item => ({
            id: item.id,
            title: item.title,
            category: categoryMap[item.categoryId] || '-',
            author: item.authorName || '-',
            publishDate: (item.updatedAt || item.createdAt || '').slice(0, 10),
            viewCount: item.readCount ?? 0,
            coverImage: item.coverImage || ''
        }))
    } catch (e) {
        articleList.value = []
        pagination.total = 0
    }
}

const handlePageChange = (page) => {
    pagination.currentPage = page
    loadArticles()
}

const handleSizeChange = (size) => {
    pagination.pageSize = size
    pagination.currentPage = 1
    loadArticles()
}

// 文章详情弹窗
const detailVisible = ref(false)
const detailLoading = ref(false)
const detailArticle = ref({})

const openDetail = async (id) => {
    detailVisible.value = true
    detailLoading.value = true
    detailArticle.value = {}
    try {
        // countView=true：后端阅读量 +1，并返回最新阅读量
        const data = await getArticleDetail(id, { countView: true })
        detailArticle.value = data || {}
        if (data?.readCount != null) {
            const article = articleList.value.find(item => item.id === id)
            if (article) article.viewCount = data.readCount
            const recommend = recommendList.value.find(item => item.id === id)
            if (recommend) recommend.readCount = data.readCount
        }
    } catch (e) {
        detailArticle.value = {}
    } finally {
        detailLoading.value = false
    }
}

// 推荐阅读：全站已发布文章按阅读量取前 5
const recommendList = ref([])

const loadRecommend = async () => {
    try {
        const res = await articlePage({
            currentPage: 1,
            pageSize: 5,
            status: '1',
            sort: 'readCount'
        })
        recommendList.value = (res?.records || []).map(item => ({
            id: item.id,
            title: item.title,
            readCount: item.readCount ?? 0
        }))
    } catch (e) {
        recommendList.value = []
    }
}

onMounted(async () => {
    await loadCategories()
    await Promise.all([loadArticles(), loadRecommend()])
})
</script>

<style lang="scss" scoped>
.frontend-knowledge {
    background: #f5f7fa;
    min-height: calc(100vh - 64px - 52px);
    padding-bottom: 40px;
}
.page-banner {
    height: 84px;
    background: linear-gradient(90deg, #e0a04a 0%, #c98a86 45%, #9b6ad6 100%);
    .banner-inner {
        max-width: 1080px;
        height: 100%;
        margin: 0 auto;
        padding: 0 24px;
        display: flex;
        align-items: center;
        gap: 12px;
        .book-icon {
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
.knowledge-content {
    max-width: 1080px;
    margin: 0 auto;
    padding: 24px;
    display: flex;
    gap: 20px;
    align-items: flex-start;
}
.side-card {
    width: 220px;
    flex-shrink: 0;
    background: #fff;
    border-radius: 8px;
    padding: 18px 16px;
    box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
    .side-title {
        font-size: 14px;
        font-weight: 600;
        color: #303133;
        margin: 0 0 14px;
    }
    .side-item {
        padding: 10px 0;
        border-bottom: 1px dashed #f0f2f5;
        cursor: pointer;
        &:last-child {
            border-bottom: none;
        }
        .side-item-title {
            font-size: 13px;
            color: #303133;
            margin: 0 0 4px;
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
            &:hover {
                color: #409eff;
            }
        }
        .side-item-count {
            font-size: 12px;
            color: #909399;
            margin: 0;
        }
    }
}
.article-list {
    flex: 1;
    min-width: 0;
}
.article-card {
    display: flex;
    gap: 18px;
    background: #fff;
    border-radius: 8px;
    padding: 14px;
    margin-bottom: 16px;
    box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
    .article-cover {
        width: 130px;
        height: 80px;
        border-radius: 6px;
        flex-shrink: 0;
        overflow: hidden;
        background: #f7f0d8;
        display: flex;
        align-items: center;
        justify-content: center;
        .cover-img {
            width: 100%;
            height: 100%;
            object-fit: cover;
            display: block;
        }
    }
    .article-info {
        flex: 1;
        min-width: 0;
        .article-title-row {
            display: flex;
            align-items: center;
            gap: 10px;
            margin-bottom: 8px;
            .article-title {
                font-size: 16px;
                font-weight: 600;
                color: #303133;
                margin: 0;
                cursor: pointer;
                &:hover {
                    color: #409eff;
                }
            }
            .article-tag {
                font-size: 12px;
                color: #409eff;
                background: #ecf5ff;
                border-radius: 4px;
                padding: 2px 8px;
                flex-shrink: 0;
            }
        }
        .article-meta {
            display: flex;
            align-items: center;
            gap: 6px;
            font-size: 13px;
            color: #606266;
            margin: 0 0 6px;
            .el-icon {
                color: #303133;
            }
        }
    }
}
.pagination-wrapper {
    display: flex;
    justify-content: flex-end;
    margin-top: 20px;
}
.article-detail {
    min-height: 120px;
    .detail-meta {
        display: flex;
        flex-wrap: wrap;
        gap: 10px 24px;
        font-size: 13px;
        color: #909399;
        padding-bottom: 12px;
        border-bottom: 1px solid #ebeef5;
        margin-bottom: 14px;
    }
    .detail-summary {
        font-size: 14px;
        color: #606266;
        background: #f7f8fa;
        border-radius: 6px;
        padding: 10px 12px;
        margin: 0 0 14px;
        line-height: 1.7;
    }
    .detail-cover {
        display: block;
        max-width: 100%;
        max-height: 260px;
        border-radius: 6px;
        margin-bottom: 14px;
        object-fit: cover;
    }
    .detail-content {
        font-size: 14px;
        color: #303133;
        line-height: 1.8;
        word-break: break-word;
        :deep(img) {
            max-width: 100%;
        }
    }
}
</style>
