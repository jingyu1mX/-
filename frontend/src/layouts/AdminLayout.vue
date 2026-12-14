<template>
  <el-container class="admin-layout">
    <el-aside width="230px" class="aside">
      <div class="logo">
        <span class="logo-icon">🏕</span>
        <span>露营管理后台</span>
      </div>
      <el-menu
        :default-active="$route.path"
        router
        background-color="#2F3E2E"
        text-color="rgba(255,255,255,0.7)"
        active-text-color="#A9BEA0"
      >
        <el-menu-item index="/admin/home"><el-icon><DataLine /></el-icon><span>数据看板</span></el-menu-item>
        <el-menu-item index="/admin/users"><el-icon><User /></el-icon><span>用户管理</span></el-menu-item>
        <el-menu-item index="/admin/merchants"><el-icon><Shop /></el-icon><span>商户审核</span></el-menu-item>
        <el-menu-item index="/admin/camps"><el-icon><Place /></el-icon><span>营地管理</span></el-menu-item>
        <el-menu-item index="/admin/orders"><el-icon><List /></el-icon><span>订单管理</span></el-menu-item>
        <el-menu-item index="/admin/comments"><el-icon><ChatDotRound /></el-icon><span>评论管理</span></el-menu-item>
        <el-menu-item index="/admin/categories"><el-icon><Menu /></el-icon><span>分类管理</span></el-menu-item>
        <el-menu-item index="/admin/regions"><el-icon><MapLocation /></el-icon><span>地区管理</span></el-menu-item>
        <el-menu-item index="/admin/notices"><el-icon><Bell /></el-icon><span>公告管理</span></el-menu-item>
        <el-menu-item index="/admin/banners"><el-icon><Picture /></el-icon><span>轮播图管理</span></el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/admin/home' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ currentTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-avatar :size="32" style="background:#5B8C5A">{{ (userStore.name || 'A').charAt(0) }}</el-avatar>
          <span class="welcome">{{ userStore.name || '管理员' }}</span>
          <el-button text @click="logout"><el-icon><SwitchButton /></el-icon>退出</el-button>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const titleMap = {
  '/admin/home': '数据看板', '/admin/users': '用户管理', '/admin/merchants': '商户审核',
  '/admin/camps': '营地管理', '/admin/orders': '订单管理', '/admin/comments': '评论管理',
  '/admin/categories': '分类管理', '/admin/regions': '地区管理', '/admin/notices': '公告管理',
  '/admin/banners': '轮播图管理', '/admin/stats': '数据统计'
}
const currentTitle = computed(() => titleMap[route.path] || '管理后台')

function logout() {
  userStore.logout()
  ElMessage.success('已退出登录')
  router.push('/admin/login')
}
</script>

<style scoped>
.admin-layout { height: 100vh; }
.aside { background: #2F3E2E !important; box-shadow: 2px 0 12px rgba(0,0,0,0.1); overflow-y: auto; }
.aside .logo {
  height: 60px; display: flex; align-items: center; justify-content: center;
  gap: 8px; color: #fff; font-size: 17px; font-weight: 700;
  border-bottom: 1px solid rgba(255,255,255,0.1);
}
.logo-icon { font-size: 22px; }
.aside :deep(.el-menu) { border-right: none; }
.aside :deep(.el-menu-item) {
  height: 46px; line-height: 46px; margin: 2px 8px; border-radius: 6px;
}
.aside :deep(.el-menu-item:hover) { background: #3C4C39 !important; color: #fff !important; }
.aside :deep(.el-menu-item.is-active) {
  background: rgba(91,140,90,0.25) !important; color: #A9BEA0 !important;
}

.header {
  display: flex; align-items: center; justify-content: space-between;
  background: #fff; border-bottom: 1px solid #EFF4ED;
  padding: 0 24px; height: 60px;
}
.header-right { display: flex; align-items: center; gap: 12px; }
.welcome { color: #2F3E2E; font-size: 14px; }

.main { background: #F7F5F0; padding: 20px; }
</style>
