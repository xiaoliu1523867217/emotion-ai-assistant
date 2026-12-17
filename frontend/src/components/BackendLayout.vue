<template>
  <div class="backend-layout">
    <el-container class="main-container">
      <Sidebar />
      <el-container>
        <el-header class="layout-header">
          <Navbar />
        </el-header>
        <el-main class="main-content">
          <router-view class="content-container"></router-view>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import Sidebar from './Sidebar.vue'
import Navbar from './Navbar.vue'
</script>

<style lang="scss" scoped>
.backend-layout {
  height: 100vh;
  .el-header {
    height: 74px !important;
  }
  .main-container {
    height: 100%;
  }
  .main-container .el-container {
    height: 100%;
  }
  .main-content {
    padding: 15px;
    background-color: #f5f7fa;
  }
  .layout-header {
    padding: 0;
    height: 74px;   
    line-height: normal;
  }
}
</style>
