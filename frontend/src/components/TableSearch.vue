<template>
    <el-form ref="ruleFormRef" :model="formData">
        <el-row :gutter="24">
            <template v-for="item in formItemAttrs" :key="item.prop">
                <el-col v-bind="item.col">
                    <el-form-item :label="item.label" :prop="item.prop">
                        <!-- v-model="formData[item.prop]" 把用户的输入实时写进这个对象 -->
                        <component v-model="formData[item.prop]" :is="isComp(item.comp)" :placeholder="item.placeholder">
                            <template v-if="item.comp === 'select'">
                                <el-option label="全部" value="" />
                                <el-option
                                    v-for="opt in item.options || []"
                                    :label="opt.label"
                                    :value="opt.value"
                                    :key="opt.value"
                                />
                            </template>
                        </component>
                    </el-form-item>
                </el-col>
            </template>
        </el-row>
        <el-row>
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="handleReset(ruleFormRef)">重置</el-button>
        </el-row>
    </el-form>
</template>

<script setup>
import { ref, reactive, computed, watch } from 'vue'

const ruleFormRef = ref(null)
// 表单数据
const formData = reactive({})

const props = defineProps({
    formItem: {
        type: Array,
        default: () => [],
    },
})

const isComp = (comp) => {
    return {
        input: 'elInput',
        select: 'elSelect',
    }[comp]
}

// 不要在这里修改 props，改成生成新对象
const formItemAttrs = computed(() =>
    props.formItem.map((item) => ({
        ...item,
        col: item.col || { xs: 24, sm: 12, md: 6, lg: 6, xl: 6 },
    }))
)

// 关键：提前把每个字段初始化为空字符串，
// 否则 el-select 的 v-model 拿到的是 undefined，渲染/更新时会报错
watch(
    () => props.formItem,
    (list) => {
        list.forEach((item) => {
            if (!(item.prop in formData)) {
                formData[item.prop] = ''
            }
        })
    },
    { immediate: true, deep: true }
)

const emit = defineEmits(['search', 'reset'])

// 查询数据
const handleSearch = () => {
    emit('search', formData)
}

// 重置表单
const handleReset = (formEl) => {
    if (!formEl) return
    formEl.resetFields()
    // resetFields 只还原到初始值，这里手动清空，保证“全部”生效
    Object.keys(formData).forEach((key) => {
        formData[key] = ''
    })
    emit('search', formData)
}
</script>
