<template>
    <div class="page-head">
        <p class="page-title">{{ props.title }}</p>
        <div class="action-btn">
            <slot name="buttons"></slot>
        </div>
    </div>
</template>

<script setup>

const props = defineProps({
    title: { 
        type: String,
        default: '页面'
    }
})
</script>

<style lang="scss" scoped>
.page-head {
    margin-bottom: 20px;
    height: 64px;
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 15px;
    .page-title {
        font-size: 24px;
        color: #303133;
    }
}
</style>
