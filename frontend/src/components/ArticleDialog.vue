<template>  
    <el-dialog
        :title="isEdit ? '编辑文章' : '新增文章'"
        v-model="dialogVisible"
        width="50%"
        @close="handleClose"
    >
    <el-form :model="formData" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="文章标题" prop="title">
            <el-input v-model="formData.title" placeholder="请输入文章标题" maxlength="200" show-word-limit clearable></el-input>
        </el-form-item>
        <el-form-item label="所属分类" prop="categoryId">
            <el-select v-model="formData.categoryId" placeholder="请选择所属分类" >
                <el-option v-for="item in props.categories" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
        </el-form-item>
        <el-form-item label="文章摘要" prop="summary">
            <el-input v-model="formData.summary" type="textarea" :rows="4" placeholder="请输入文章摘要（可选）" maxlength="1000" show-word-limit clearable></el-input>
        </el-form-item>
        <el-form-item label="标签" prop="tags">
            <el-select v-model="formData.tagArray" placeholder="请输入或选择标签" multiple filterable allow-create style="width: 100%;">
                <el-option v-for="tag in commonTags" :key="tag" :label="tag" :value="tag" />  
            </el-select>  
        </el-form-item>
        <el-form-item label="封面图片">
            <div class="cover-upload">
                <el-upload
                    class="avatar-uploader"
                    action="#"
                    :before-upload="beforeUpload"
                    :http-request="handleUploadRequest"
                    accept="image/jpeg,image/png,image/gif,image/webp"
                >
                    <div v-if="!imgUrl" class="cover-placeholder">
                        <p>点击上传封面</p>
                    </div>
                    <img v-else :src="imgUrl" alt="封面图片" />
                </el-upload>
                <div v-if="imgUrl" class="cover-remove">
                    <el-button type="danger" size="small" @click="handleRemove">移除封面</el-button>
                </div>
            </div>
        </el-form-item>
        <el-form-item label="文章内容" prop="content">
            <RichTextEditor 
            v-model="formData.content" 
            placeholder="请输入文章内容..."
            :maxCharCount="5000"
            @change="handleContentChange"
            @created="handleEditorCreated"
            min-height="400px"
            />
        </el-form-item>
    </el-form>
    <div v-if="btnPreview">
        <h3>内容预览</h3> 
        <div v-html="formData.content"></div>
    </div>
    <template #footer>
        <el-button @click="btnPreview = !btnPreview">{{ btnPreview ? '返回编辑' : '预览效果' }}</el-button>
        <el-button @click="handleClose">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="loading">{{ isEdit ? '更新' : '创建' }}文章</el-button>
    </template>
    </el-dialog>
</template> 
<script setup>
import { ref, reactive, computed, nextTick, watch } from 'vue'  
import { ElMessage } from 'element-plus'  
import { uploadFile, createArticle, updateArticle } from '@/api/admin'   
import { filebaseUrl } from '@/config/index'  
import RichTextEditor from '@/components/RichTextEditor.vue'


const btnPreview = ref(false)
// 业务 id：新增时生成，封面上传和创建文章共用同一个
const businessId = ref('')

const handleRemove = () => {
    imgUrl.value = ''
    formData.coverImage = ''
}

const handleContentChange = (data) => {
    formData.content = data
}
const editorInstance = ref(null)
const handleEditorCreated = (editor) => {
    editorInstance.value = editor
    if (formData.content && editor) {
        nextTick(() => {
            editor.setHtml(formData.content)
        })
    }
}

const props =  defineProps({
    modelValue: {   
        type: Boolean,
        default: false
    },
    categories: {
        type: Array,
        default: () => []
    },
    article: {
        type: Object,
        default:  null
    }
})

const isEdit = computed(() => !!props.article?.id)

const handleClose = () => {
    dialogVisible.value = false
    // 关闭时重置表单和封面预览
    formRef.value?.resetFields()
    imgUrl.value = ''
    formData.content = ''
    formData.tagArray = []
}

const emit = defineEmits(['update:modelValue', 'success'])

const dialogVisible = computed({
    get() {
        return props.modelValue
    },
    set(val) {
        emit('update:modelValue', val)
    }
})

const formData = reactive({
    "title": '',
    "content": '',
    "coverImage": '',
    "categoryId": '',    
    "summary": '',
    "tags": '',
    "tagArray": [],
    "id": ''
})

const rules = reactive({
    "title": [
        { required: true, message: '请输入文章标题', trigger: 'blur' },
        { min: 2, max: 200, message: '文章标题长度必须在2到200个字符之间', trigger: 'blur' }
    ],
    "categoryId": [
        { required: true, message: '请选择所属分类', trigger: 'change' }
    ],
    "content": [
        { required: true, message: '请输入文章内容', trigger: 'blur' },
        { min: 2, max: 5000, message: '文章内容最多5000个字符', trigger: 'blur' }
    ],
})
 
const imgUrl = ref('')
const commonTags = [
    '情绪管理','焦虑','抑郁','压力','睡眠',
    '冥想','正念','放松','心理健康','自我成长',
    '人际关系','工作压力','学习方法','生活技巧'
]
const ALLOWED_IMAGE_TYPES = ['image/jpeg', 'image/png', 'image/gif', 'image/webp']

const beforeUpload = (file) => {
    const isImage = ALLOWED_IMAGE_TYPES.includes(file.type)
    const isLt5MB = file.size / 1024 / 1024 < 5

    if (!isImage) {
        ElMessage.error('请上传 JPG/PNG/GIF/WEBP 格式的图片')
        return false
    }
    if (!isLt5MB) {
        ElMessage.error('图片大小不能超过5MB')
        return false
    }
    return true
}

const handleUploadRequest = async ({ file }) => {
    const fileRes = await uploadFile(file, { 
        businessId: businessId.value
    })
    // 上传成功后显示封面预览：后端返回相对 filePath，需拼接文件服务地址
    const coverUrl = fileRes.fileUrl || filebaseUrl + fileRes.filePath
    imgUrl.value = coverUrl
    formData.coverImage = coverUrl
}

const formRef = ref()
const loading = ref(false)
const handleSubmit = () => {
    formRef.value.validate(async (valid) => {
        // 校验不通过直接返回，不发请求
        if (!valid) return

        loading.value = true

        const submitData = {
            ...formData,
            tags: formData.tagArray.join(',')
        }
        delete submitData.tagArray

        if (!isEdit.value) {
            submitData.id = businessId.value
            createArticle(submitData).then((res) => {
                loading.value = false
                ElMessage.success('创建文章成功')
                emit('success')
                handleClose()
            })
        } else {
            updateArticle(props.article.id, submitData).then((res) => {
                loading.value = false
                ElMessage.success('更新文章成功')
                emit('success')
                handleClose()
            })
        }
    })
}

// 弹窗打开时回显数据（编辑）或清空（新增）
watch(
    () => props.modelValue,
    (visible) => {
        if (!visible) return

        if (props.article) {
            businessId.value = String(props.article.id)
            Object.assign(formData, {
                id: props.article.id,
                title: props.article.title || '',
                categoryId: props.article.categoryId ?? '',
                summary: props.article.summary || '',
                coverImage: props.article.coverImage || '',
                content: props.article.content || '',
                tags: props.article.tags || '',
                tagArray: props.article.tagArray
                    || (props.article.tags ? props.article.tags.split(',') : [])
            })
            imgUrl.value = props.article.coverImage || ''
            // 富文本回显
            nextTick(() => {
                editorInstance.value?.setHtml(formData.content || '')
            })
        } else {
            // 新增：每次打开生成新的业务 id，封面上传和创建文章共用
            businessId.value = crypto.randomUUID()
            formRef.value?.resetFields()
            Object.assign(formData, {
                title: '', content: '', coverImage: '', categoryId: '',
                summary: '', tags: '', tagArray: [], id: ''
            })
            imgUrl.value = ''
            nextTick(() => {
                editorInstance.value?.clear()
            })
        }
    }
)
</script>
<style lang="scss" scoped>
.cover-placeholder {
    width: 200px;
    height: 120px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    color: #8b949e;
    background: #f6f8fa;
}
.avatar-uploader img {
    width: 200px;
    height: 120px;
    object-fit: cover;
    display: block;
}
.cover-image {
    width: 200px;
    height: 120px;
    display: block;
}
</style>
