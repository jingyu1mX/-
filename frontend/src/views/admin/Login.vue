<template>
  <div class="admin-login">
    <div class="box">
      <div class="brand">
        <span class="brand-icon">🏕</span>
        <h1>露营管理后台</h1>
        <p>请使用管理员账号登录</p>
      </div>
      <el-form :model="form" label-width="0">
        <el-form-item><el-input v-model="form.username" placeholder="管理员账号" size="large" /></el-form-item>
        <el-form-item><el-input v-model="form.password" type="password" placeholder="密码" size="large" show-password /></el-form-item>
        <el-button type="primary" size="large" style="width: 100%" @click="handleLogin" :loading="loading">登录</el-button>
      </el-form>
      <div class="tip">默认账号 admin / admin123</div>
      <router-link to="/login" class="back">返回用户登录</router-link>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '../../api/auth'
import { useUserStore } from '../../stores/user'

const router = useRouter()
const userStore = useUserStore()
const form = ref({ username: '', password: '' })
const loading = ref(false)

async function handleLogin() {
  if (!form.value.username || !form.value.password) {
    ElMessage.warning('请填写账号密码')
    return
  }
  loading.value = true
  try {
    const res = await login({ ...form.value, role: 'admin' })
    userStore.setLoginInfo(res.data)
    ElMessage.success('登录成功')
    router.push('/admin/home')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.admin-login { min-height: 100vh; display: flex; align-items: center; justify-content: center; background: linear-gradient(135deg, #2F3E2E 0%, #3C4C39 60%, #4C7C93 100%); }
.box { background: #fff; padding: 40px; border-radius: 16px; width: 380px; box-shadow: 0 16px 48px rgba(0,0,0,0.3); }
.brand { text-align: center; margin-bottom: 28px; }
.brand-icon { font-size: 32px; }
.brand h1 { margin: 8px 0 6px; color: #2F3E2E; font-size: 20px; }
.brand p { margin: 0; color: #9AA899; font-size: 13px; }
.tip { text-align: center; color: #9AA899; font-size: 13px; margin-top: 12px; }
.back { display: block; text-align: center; margin-top: 12px; color: #5B8C5A; font-size: 14px; }
</style>
