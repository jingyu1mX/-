<template>
  <div class="front-layout">
    <header class="header">
      <div class="container header-inner">
        <div class="logo" @click="router.push('/')">
          <span class="logo-icon">⛺</span>
          <span class="logo-text">露营地预约平台</span>
        </div>
        <nav class="nav">
          <router-link to="/">首页</router-link>
          <router-link to="/camp/list">营地列表</router-link>
          <router-link to="/notice">公告须知</router-link>
          <a @click="goMerchantApply">商户入驻</a>
          <template v-if="userStore.token && userStore.role === 'user'">
            <el-dropdown @command="handleCommand">
              <span class="user-name">
                <el-icon><UserFilled /></el-icon>
                {{ userStore.name || userStore.username }} ▾
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="favorites">💚 我的收藏</el-dropdown-item>
                  <el-dropdown-item command="orders">📋 我的预约</el-dropdown-item>
                  <el-dropdown-item command="profile">👤 个人中心</el-dropdown-item>
                  <el-dropdown-item command="merchant-apply">🏕 商户入驻</el-dropdown-item>
                  <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else-if="userStore.role === 'admin'">
            <router-link to="/admin/home" class="login-btn">后台管理</router-link>
          </template>
          <template v-else>
            <router-link to="/login" class="login-btn">登录</router-link>
            <router-link to="/register" class="register-btn">免费注册</router-link>
          </template>
        </nav>
      </div>
    </header>
    <main class="main">
      <router-view />
    </main>
    <footer class="footer">
      <div class="container footer-inner">
        <div class="footer-col">
          <h4>🏕 露营地预约平台</h4>
          <p>发现美好营地，开启治愈之旅</p>
        </div>
        <div class="footer-col">
          <h4>快速导航</h4>
          <a @click="router.push('/camp/list')">营地列表</a>
          <a @click="router.push('/notice')">平台公告</a>
          <a @click="goMerchantApply">商户入驻</a>
        </div>
        <div class="footer-col">
          <h4>联系我们</h4>
          <p>📞 400-888-8888</p>
          <p>📧 camp@example.com</p>
        </div>
        <div class="footer-col">
          <h4>关注我们</h4>
          <div class="social">
            <span>🌿</span><span>🏕</span><span>🌲</span>
          </div>
        </div>
      </div>
      <div class="footer-bottom">
        <p>© 2026 露营地在线预约管理系统 · 毕业设计项目</p>
      </div>
    </footer>

    <!-- 智能客服悬浮球 -->
    <AiChatWidget />
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'
import AiChatWidget from '../components/AiChatWidget.vue'

const router = useRouter()
const userStore = useUserStore()

function goMerchantApply() {
  if (!userStore.token) {
    router.push('/login')
  } else {
    router.push('/merchant-apply')
  }
}

function handleCommand(cmd) {
  if (cmd === 'favorites') router.push('/my/favorites')
  else if (cmd === 'orders') router.push('/my/orders')
  else if (cmd === 'profile') router.push('/profile')
  else if (cmd === 'merchant-apply') router.push('/merchant-apply')
  else if (cmd === 'logout') {
    userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/')
  }
}
</script>

<style scoped>
.front-layout { display: flex; flex-direction: column; min-height: 100vh; }
.container { max-width: 1280px; margin: 0 auto; padding: 0 20px; }

/* 头部 */
.header {
  background: rgba(255,255,255,0.95); backdrop-filter: blur(8px);
  box-shadow: 0 1px 12px rgba(47,62,46,0.08);
  position: sticky; top: 0; z-index: 100;
}
.header-inner { display: flex; align-items: center; justify-content: space-between; height: 64px; }
.logo { display: flex; align-items: center; gap: 8px; cursor: pointer; font-size: 20px; font-weight: 700; color: #2F3E2E; }
.logo-icon { font-size: 26px; }
.nav { display: flex; align-items: center; gap: 24px; }
.nav a { color: #2F3E2E; font-size: 15px; transition: color .2s; cursor: pointer; text-decoration: none; }
.nav a:hover, .nav a.router-link-active { color: #5B8C5A; }
.nav .login-btn { color: #5B8C5A !important; border: 1px solid #5B8C5A; padding: 6px 18px; border-radius: 20px; }
.nav .register-btn { background: #5B8C5A; color: #fff !important; padding: 6px 20px; border-radius: 20px; }
.nav .register-btn:hover { background: #7FA87A !important; }
.user-name { color: #5B8C5A; cursor: pointer; font-size: 15px; display: flex; align-items: center; gap: 4px; }

/* Footer */
.footer { background: #2F3E2E; color: rgba(255,255,255,0.7); padding: 48px 0 24px; margin-top: 0; }
.footer-inner { display: grid; grid-template-columns: repeat(4, 1fr); gap: 40px; margin-bottom: 32px; }
.footer-col h4 { color: #fff; font-size: 15px; margin: 0 0 14px; }
.footer-col a, .footer-col p { display: block; color: rgba(255,255,255,0.6); font-size: 13px; margin-bottom: 8px; cursor: pointer; }
.footer-col a:hover { color: #A9BEA0; }
.social { display: flex; gap: 12px; font-size: 22px; }
.footer-bottom { border-top: 1px solid rgba(255,255,255,0.1); padding-top: 20px; text-align: center; font-size: 13px; color: rgba(255,255,255,0.4); }

@media (max-width: 900px) { .footer-inner { grid-template-columns: repeat(2, 1fr); } }
</style>
