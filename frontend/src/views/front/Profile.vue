<template>
  <div class="profile-page container">
    <div class="page-head">
      <h2>个人中心</h2>
      <p>管理你的账号资料与登录密码</p>
    </div>
    <el-card>
      <el-tabs v-model="activeTab">
        <el-tab-pane label="个人资料" name="info">
          <el-form :model="form" label-width="80px" style="max-width: 500px">
            <el-form-item label="账号"><el-input v-model="form.username" disabled /></el-form-item>
            <el-form-item label="姓名"><el-input v-model="form.name" /></el-form-item>
            <el-form-item label="性别">
              <el-radio-group v-model="form.gender"><el-radio value="男">男</el-radio><el-radio value="女">女</el-radio></el-radio-group>
            </el-form-item>
            <el-form-item label="电话"><el-input v-model="form.phone" /></el-form-item>
            <el-form-item label="头像">
              <el-input v-model="form.avatar" placeholder="头像URL（选填）" />
            </el-form-item>
            <el-button type="primary" @click="saveInfo">保存</el-button>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="修改密码" name="pwd">
          <el-form :model="pwdForm" label-width="100px" style="max-width: 500px">
            <el-form-item label="原密码"><el-input v-model="pwdForm.oldPassword" type="password" show-password /></el-form-item>
            <el-form-item label="新密码"><el-input v-model="pwdForm.newPassword" type="password" show-password /></el-form-item>
            <el-button type="primary" @click="savePwd">修改密码</el-button>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getProfile, updateProfile, updatePassword } from '../../api/user'

const activeTab = ref('info')
const form = ref({ username: '', name: '', gender: '男', phone: '', avatar: '' })
const pwdForm = ref({ oldPassword: '', newPassword: '' })

async function loadProfile() {
  const res = await getProfile()
  form.value = { ...res.data }
}

async function saveInfo() {
  await updateProfile(form.value)
  ElMessage.success('资料已更新')
  loadProfile()
}

async function savePwd() {
  if (!pwdForm.value.oldPassword || !pwdForm.value.newPassword) {
    ElMessage.warning('请填写完整')
    return
  }
  await updatePassword(pwdForm.value)
  ElMessage.success('密码已修改')
  pwdForm.value = { oldPassword: '', newPassword: '' }
}

onMounted(loadProfile)
</script>

<style scoped>
.profile-page { padding: 32px 20px 60px; }
.page-head { text-align: center; margin-bottom: 20px; }
.page-head h2 { margin: 0 0 8px; color: #2F3E2E; font-size: 24px; font-weight: 800; }
.page-head p { margin: 0; color: #9AA899; font-size: 13px; }
.profile-page :deep(.el-card) { border-radius: 14px; border-color: #EFF4ED; }
</style>
