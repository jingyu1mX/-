<template>
  <el-container class="merchant-layout">
    <el-aside width="220px" class="aside">
      <div class="brand">
        <span class="icon">⛺</span>
        <span class="title">商户工作台</span>
      </div>
      <el-menu
        :default-active="route.path"
        router
        background-color="transparent"
        text-color="#6B7A66"
        active-text-color="#5B8C5A"
      >
        <el-menu-item index="/merchant/home"><el-icon><DataAnalysis /></el-icon>Dashboard</el-menu-item>
        <el-menu-item index="/merchant/camps"><el-icon><OfficeBuilding /></el-icon>我的营地</el-menu-item>
        <el-menu-item index="/merchant/orders"><el-icon><Tickets /></el-icon>我的订单</el-menu-item>
        <el-menu-item index="/merchant/comments"><el-icon><ChatDotRound /></el-icon>评论管理</el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header" height="56px">
        <div class="breadcrumb">{{ route.meta.title || '商户工作台' }}</div>
        <div class="user-area">
          <span class="name">{{ userStore.name || userStore.username }}</span>
          <el-button link type="primary" @click="goFront">浏览前台</el-button>
          <el-button link type="danger" @click="logout">退出登录</el-button>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { DataAnalysis, OfficeBuilding, Tickets, ChatDotRound } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

function goFront() {
  router.push('/')
}

function logout() {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.merchant-layout { height: 100vh; }
.aside {
  background: linear-gradient(180deg, #2F3E2E 0%, #4C7C93 100%);
  color: #fff;
  display: flex;
  flex-direction: column;
}
.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 20px 24px 16px;
  font-size: 18px;
  font-weight: 700;
  color: #fff;
  border-bottom: 1px solid rgba(255,255,255,0.15);
}
.brand .icon { font-size: 26px; }
.aside :deep(.el-menu) { border-right: none; flex: 1; }
.aside :deep(.el-menu-item) {
  color: rgba(255,255,255,0.8);
  margin: 6px 12px;
  border-radius: 8px;
}
.aside :deep(.el-menu-item:hover) { background: rgba(255,255,255,0.12); color: #fff; }
.aside :deep(.el-menu-item.is-active) {
  background: rgba(255,255,255,0.2);
  color: #fff;
  font-weight: 600;
}

.header {
  background: #fff;
  border-bottom: 1px solid #EFF4ED;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
}
.breadcrumb { color: #2F3E2E; font-size: 16px; font-weight: 600; }
.user-area { display: flex; gap: 14px; align-items: center; color: #6B7A66; font-size: 14px; }
.user-area .name { padding-right: 10px; border-right: 1px solid #EFF4ED; }
.main { background: #F5F7F3; padding: 24px; overflow-y: auto; }
</style>
