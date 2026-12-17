<template>
  <el-aside :width="isCollapse ? '64px' : '264px'" class="el-aside">
    <el-menu
      :collapse="isCollapse"
      :collapse-transition="false"
      :default-active="route.path"
      router
      class="el-menu-vertical-demo menu-style"
    >
      <div class="brand">
        <el-image style="width: 50px; height: 50px;margin-right: 12px;" :src="iconUrl" alt="logo" />
        <div v-if="!isCollapse" class="info-card">
          <h1 class="brand-title">心理健康助手</h1>
          <p class="brand-subtitle">管理后台</p>
        </div>
      </div>
      <el-menu-item
        v-for="item in menuItems"
        :key="item.path"
        :index="item.path"
      >
        <el-icon><component :is="item.icon" /></el-icon>
        <span>{{ item.title }}</span>
      </el-menu-item>
    </el-menu>
  </el-aside>
</template>

<script setup>
import { useRouter, useRoute } from 'vue-router'
import { useAdminStore } from '@/stores/admin'
import { computed } from 'vue'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

import robotImg from '@/assets/images/机器人.png'

const router = useRouter()
const route = useRoute()
const iconUrl = robotImg
const isCollapse = computed(() => useAdminStore().isCollapse)

// 从路由配置生成后台菜单，index 使用完整路由路径
const menuItems = computed(() => {
  const backRoute = router.options.routes.find(item => item.path === '/back')
  return (backRoute?.children || []).map(child => ({
    path: `/back/${child.path}`,
    title: child.meta?.title || '',
    icon: ElementPlusIconsVue[child.meta?.icon] || ElementPlusIconsVue.Menu
  }))
})
</script>

<style lang="scss" scoped>
.el-aside {
  background-color: #fff;
  border-right: 1px solid #e4e7ed;
  height: 100vh;
  overflow-y: auto;
}

.el-menu {
  border-right: none;
  height: 100%;
}

.menu-style {
  height: 100%;
}

.brand {
  display: flex;
  align-items: center;
  padding: 20px 16px;
  gap: 12px;
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 8px;

  h1 {
    font-size: 16px;
    font-weight: 600;
    color: #303133;
    margin: 0;
    line-height: 1.4;
  }

  p {
    font-size: 12px;
    color: #909399;
    margin: 2px 0 0;
  }
}
</style>
