<template>
    <div class="content-card" style="background: #fff; border-radius: 4px; padding: 15px;">
        <PageHead title="知识文章">
            <template #buttons>
                <el-button type="primary" @click="handleAdd">新增</el-button>
            </template> 
        </PageHead>
        <TableSearch :formItem="formItem" @search="handleSearch" />
        <el-table
            :data="tableData"
            style="width: 100%;"
        >
            <el-table-column width="200" label="文章标题">
                <template #default="scope">
                    <div style="display: flex; align-items: center;">
                        <el-icon><time /></el-icon>
                        <span>{{scope.row.title}}</span>
                    </div>
                </template>
            </el-table-column>
            <el-table-column label="封面" width="120" align="center">
                <template #default="scope">
                    <el-image
                        v-if="scope.row.coverImage"
                        :src="scope.row.coverImage"
                        style="width: 80px; height: 50px; border-radius: 4px;"
                        fit="cover"
                    />
                    <span v-else>-</span>
                </template>
            </el-table-column>
            <el-table-column  label="分类" width="200" >
                <template #default="scope">
                    <div style="display: flex; align-items: center;">
                        <el-icon><time /></el-icon>
                        <span>{{categoryMap[scope.row.categoryId]}}</span>
                    </div>
                </template>
            </el-table-column>
            <el-table-column  prop="authorName" label="作者" width="150" align="center" />
            <el-table-column  prop="readCount" label="阅读量" width="150" align="center" />
            <el-table-column  prop="updatedAt" label="发布时间" width="150" align="center" />
            <el-table-column label="操作" width="240" align="center">
                <template #default="scope">
                    <el-button text type="primary" @click="handleEdit(scope.row)">编辑</el-button>
                    <el-button v-if="scope.row.status === '0' || scope.row.status === '2'" text type="success" @click="handlePublish(scope.row)">发布</el-button>
                    <el-button v-if="scope.row.status === '1'" text type="warning" @click="handleUnpublish(scope.row)">下线</el-button>
                    <el-button text type="danger" @click="handleDelete(scope.row)">删除</el-button>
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
        <ArticleDialog v-model="dialogVisible" :article="currentArticle" :categories="categories" @success="handleSuccess"/>
    </div>
</template>

<script setup>
import PageHead from '@/components/PageHead.vue'
import TableSearch from '@/components/TableSearch.vue'
import { onMounted, ref, reactive } from 'vue' 
import { categoryTree, articlePage, getArticleDetail } from '@/api/admin' 
import ArticleDialog from '@/components/ArticleDialog.vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { changeArticleStatus, deleteArticle } from '@/api/admin'

//新增和编辑文章
const dialogVisible = ref(false)
const currentArticle = ref(null)
const handleAdd = () => {
    currentArticle.value = null
    dialogVisible.value = true
}

const handleSuccess = () => {
    dialogVisible.value = false
    currentArticle.value = null
    // 不传参刷新当前页，保留用户已选的筛选条件
    handleSearch()
}
const handleEdit = (row) => {
    if (!row.id) return
    getArticleDetail(row.id).then(res => {
        currentArticle.value = res
        dialogVisible.value = true
    })
}
// 发布文章
const handlePublish = (row) => {
    ElMessageBox.confirm('确认发布文章吗？', '提示', {
        confirmButtonText: '确定发布',
        cancelButtonText: '取消',
        type: 'info'
    }).then(() => {
        changeArticleStatus(row.id, { status: '1' }).then(() => {
            ElMessage.success('发布成功')
            handleSearch({})
        }).catch(err => {
            ElMessage.error(err || '发布失败')
        })
    }).catch(() => {})
}
// 下线文章
const handleUnpublish = (row) => {
    ElMessageBox.confirm('确认下线文章吗？', '提示', {
        confirmButtonText: '确定下线',
        cancelButtonText: '取消',
        type: 'warning'
    }).then(() => {
        changeArticleStatus(row.id, { status: '2' }).then(() => {
            ElMessage.success('下线成功')
            handleSearch({})
        }).catch(err => {
            ElMessage.error(err || '下线失败')
        })
    }).catch(() => {})
}
// 删除文章
const handleDelete = (row) => {
    ElMessageBox.confirm('确认删除文章吗？', '提示', {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'danger'
    }).then(() => {
        deleteArticle(row.id).then(() => {
            ElMessage.success('删除成功')
            handleSearch({})
        }).catch(err => {
            ElMessage.error(err || '删除失败')
        })
    }).catch(() => {})
}

// 分类列表
const categories = ref([])
// 分类映射
const categoryMap = reactive({})
// 分页参数
const pagination = reactive({
    currentPage: 1,
    pageSize: 10,
    total: 0
})
// 分页列表
const tableData = ref([])
// 上一次的筛选条件，翻页时要带上，否则翻页会把筛选结果丢掉
const lastQuery = ref({})

// 分页改变：只改页码，不要重新传 {} 把筛选条件冲掉
const handleChange = (page) => {
    if (page === pagination.currentPage) return
    pagination.currentPage = page
    handleSearch()
}



onMounted(async() => {
    try {
        const data = await categoryTree()
        categories.value = data.map(item => {
            categoryMap[item.categoryId] = item.categoryName
            return {
                label: item.categoryName,
                value: item.categoryId
            }
        })
        // formItem 是 reactive 数组，替换 options 会触发 TableSearch 重新渲染下拉选项
        formItem[1].options = categories.value
    } catch (e) {
        // 分类加载失败不阻塞文章列表加载
    }
    handleSearch({})
})

const handleSearch = async (formData) => {
    // 传了表单 = 新的一次查询，回到第 1 页；没传 = 翻页/刷新，沿用上次条件
    if (formData) {
        lastQuery.value = Object.fromEntries(
            Object.entries({ ...formData }).filter(([, value]) => value !== '' && value != null)
        )
        pagination.currentPage = 1
    }

    const params = {
        ...pagination,
        ...lastQuery.value
    }

    const {records, total} = await articlePage(params)
    tableData.value = records
    pagination.total = total
}   

const formItem = reactive([
    {
        label: '文章标题',
        prop: 'title',
        comp: 'input',
        placeholder: '请输入文章标题'
    },
    {
        label: '分类',
        prop: 'categoryId',
        comp: 'select',
        placeholder: '请选择分类',
        // 分类选项在 onMounted 中从后端加载后填充
        options: []
    },
    {
        label: '状态',
        prop: 'status',
        placeholder: '请选择状态',
        comp: 'select',
        options: [
            { label: '草稿', value: '0' },
            { label: '已发布', value: '1' },
            { label: '已下线', value: '2' }
        ]
    }
])

</script>

<style lang="scss" scoped>
.content-card {
    background: #fff;
    border-radius: 4px;
    padding: 15px;
}
</style>