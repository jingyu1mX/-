<template>
  <div class="login-page">
    <div class="login-box">
      <div class="brand">
        <span class="brand-icon">⛺</span>
        <h1>{{ brandTitle }}</h1>
        <p>{{ brandSub }}</p>
      </div>

      <el-tabs v-model="activeTab" class="role-tabs">
        <el-tab-pane label="露营者登录" name="user" />
        <el-tab-pane label="商户登录" name="merchant" />
      </el-tabs>

      <el-form label-width="0" @submit.prevent="handleLogin">
        <el-form-item>
          <el-input v-model="form.username" placeholder="请输入账号" size="large" prefix-icon="User" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" type="password" placeholder="请输入密码" size="large" show-password prefix-icon="Lock" />
        </el-form-item>
        <el-button type="primary" size="large" style="width: 100%" @click="handleLogin" :loading="loading">登录</el-button>
      </el-form>

      <div class="links">
        <router-link v-if="activeTab === 'user'" to="/register">没有账号？去注册</router-link>
        <span v-else />
        <div>
          <router-link to="/admin/login" style="margin-right: 12px;">管理员入口</router-link>
          <a v-if="activeTab === 'user'" href="javascript:;" @click="goApply">申请入驻</a>
          <span v-else>商户未通过审核？请耐心等待</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '../../api/auth'
import { useUserStore } from '../../stores/user'

const router = useRouter()
const userStore = useUserStore()
const activeTab = ref('user')
const form = ref({ username: '', password: '' })
const loading = ref(false)
/** 登录成功后要跳转的页面（如从登录页点「申请入驻」） */
const redirectTarget = ref('')

const brandTitle = computed(() => activeTab.value === 'merchant' ? '商户工作台' : '露营者登录')
const brandSub = computed(() => activeTab.value === 'merchant' ? '管理营地 · 处理订单 · 回复评论' : '发现美好营地，开启治愈之旅')

/** 点击「申请入驻」：已登录直接进入，未登录先提示并记住跳转目标 */
function goApply() {
  if (localStorage.getItem('token')) {
    router.push('/merchant-apply')
    return
  }
  redirectTarget.value = '/merchant-apply'
  ElMessage.info('请先登录，登录后将自动进入入驻申请')
}

async function handleLogin() {
  if (!form.value.username || !form.value.password) {
    ElMessage.warning('请填写账号密码')
    return
  }
  loading.value = true
  try {
    const res = await login({ ...form.value, role: activeTab.value })
    userStore.setLoginInfo(res.data)
    ElMessage.success('登录成功')
    if (activeTab.value === 'merchant') {
      router.push('/merchant/home')
    } else if (redirectTarget.value) {
      router.push(redirectTarget.value)
    } else {
      router.push('/')
    }
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page { min-height: 100vh; display: flex; align-items: center; justify-content: center; background: linear-gradient(135deg, #2F3E2E 0%, #4C7C93 55%, #5B8C5A 100%); }
.login-box { background: #fff; padding: 40px; border-radius: 16px; width: 420px; box-shadow: 0 16px 48px rgba(0,0,0,0.25); }
.brand { text-align: center; margin-bottom: 20px; }
.brand-icon { font-size: 34px; }
.brand h1 { margin: 10px 0 6px; color: #2F3E2E; font-size: 22px; }
.brand p { margin: 0; color: #9AA899; font-size: 13px; }
.role-tabs :deep(.el-tabs__nav-wrap::after) { height: 1px; background: #EFF4ED; }
.role-tabs :deep(.el-tabs__item.is-active) { color: #5B8C5A; font-weight: 600; }
.role-tabs { margin-bottom: 18px; }
.links { display: flex; justify-content: space-between; margin-top: 16px; font-size: 14px; color: #9AA899; }
.links a { color: #5B8C5A; text-decoration: none; }
.links a:hover { color: #7FA87A; }
</style>
