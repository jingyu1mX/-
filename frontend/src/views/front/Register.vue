<template>
  <div class="register-page">
    <div class="register-box">
      <div class="brand">
        <span class="brand-icon">🌲</span>
        <h1>加入露营社区</h1>
        <p>注册账号，预订你的下一次户外之旅</p>
      </div>
      <el-form :model="form" label-width="80px">
        <el-form-item label="账号">
          <el-input v-model="form.username" placeholder="设置登录账号" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" placeholder="设置密码" show-password />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="form.name" placeholder="真实姓名" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender">
            <el-radio value="男">男</el-radio>
            <el-radio value="女">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="form.phone" placeholder="联系电话" />
        </el-form-item>
        <el-button type="primary" style="width: 100%" @click="handleRegister" :loading="loading">注册</el-button>
      </el-form>
      <div class="links">
        <router-link to="/login">已有账号？去登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { register } from '../../api/auth'

const router = useRouter()
const form = ref({ username: '', password: '', name: '', gender: '男', phone: '' })
const loading = ref(false)

async function handleRegister() {
  if (!form.value.username || !form.value.password) {
    ElMessage.warning('账号密码不能为空')
    return
  }
  loading.value = true
  try {
    await register(form.value)
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-page { min-height: 100vh; display: flex; align-items: center; justify-content: center; background: linear-gradient(135deg, #2F3E2E 0%, #4C7C93 55%, #5B8C5A 100%); }
.register-box { background: #fff; padding: 40px; border-radius: 16px; width: 460px; box-shadow: 0 16px 48px rgba(0,0,0,0.25); }
.brand { text-align: center; margin-bottom: 28px; }
.brand-icon { font-size: 34px; }
.brand h1 { margin: 10px 0 6px; color: #2F3E2E; font-size: 22px; }
.brand p { margin: 0; color: #9AA899; font-size: 13px; }
.links { text-align: center; margin-top: 16px; font-size: 14px; }
.links a { color: #5B8C5A; }
.links a:hover { color: #7FA87A; }
</style>
