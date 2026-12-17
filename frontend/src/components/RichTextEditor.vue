<template>
    <div class="rich-text-editor">
        <!-- 富文本编辑器 -->
        <div class="editor-container">
            <WangToolbar
                :editor="editorRef"
                :defaultConfig="toolbarConfig"
                mode="default"
                class="editor-toolbar"
            />
            <WangEditor
                v-model="content"
                :defaultConfig="editorConfig"
                mode="default"
                class="wang-editor"
                :style="{ height: props.minHeight }"
                @onCreated="handleEditorCreated"
                @onChange="handleEditorChange"
                @onDestroyed="handleEditorDestroyed"
            />
        </div>
    </div>
</template>

<script setup>
import '@wangeditor/editor/dist/css/style.css'
import { onBeforeUnmount, shallowRef, computed } from 'vue'
// Vue 3 版本的组件名为 Editor / Toolbar，这里重命名避免和 HTML 标签混淆
import { Editor as WangEditor, Toolbar as WangToolbar } from '@wangeditor/editor-for-vue'

const props = defineProps({
    modelValue: {
        type: String,
        default: ''
    },
    // 占位提示文案
    placeholder: {
        type: String,
        default: '请输入内容...'
    },
    // 最大字符数
    maxCharCount: {
        type: Number,
        default: 5000
    },
    // 编辑区最小高度
    minHeight: {
        type: String,
        default: '400px'
    }
})

const emit = defineEmits(['update:modelValue', 'change', 'created'])

// 编辑器实例，必须用 shallowRef，避免深度代理导致编辑器异常
const editorRef = shallowRef()

// 工具栏配置：只保留常用菜单，和老师的效果一致
const toolbarConfig = {
    toolbarKeys: [
        // 文本样式
        'bold', 'italic', 'underline', 'color', 'bgColor',
        // 引用、链接、撤销、重做
        'blockquote', 'insertLink', 'undo', 'redo',
        // 字号、字体
        'fontSize', 'fontFamily',
        // 标题
        'header1', 'header2', 'header3',
        // 列表
        'numberedList', 'bulletedList'
    ]
}

// 编辑器配置
const editorConfig = {
    placeholder: props.placeholder,
    maxLength: props.maxCharCount
}

// v-model 双向绑定
const content = computed({
    get() {
        return props.modelValue
    },
    set(val) {
        emit('update:modelValue', val)
    }
})

// 编辑器创建完成
const handleEditorCreated = (editor) => {
    editorRef.value = editor
    emit('created', editor)
}

// 内容变化
const handleEditorChange = (editor) => {
    emit('change', editor.getHtml())
}

// 编辑器销毁完成
const handleEditorDestroyed = () => {
    editorRef.value = null
}

// 组件销毁时手动销毁编辑器，非常重要，否则会内存泄漏
onBeforeUnmount(() => {
    const editor = editorRef.value
    if (editor) {
        editor.destroy()
    }
})
</script>

<style lang="scss" scoped>
.rich-text-editor {
    width: 100%;
    border: 1px solid #dcdfe6;
    border-radius: 4px;
    overflow: hidden;

    .editor-toolbar {
        border-bottom: 1px solid #e4e7ed;
    }

    // 工具栏浅灰背景，和老师的效果一致
    :deep(.w-e-toolbar) {
        background-color: #f5f7fa;
    }

    .wang-editor {
        overflow-y: hidden;
    }
}
</style>
