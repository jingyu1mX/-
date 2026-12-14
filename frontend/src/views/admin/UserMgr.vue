<template>
  <div class="user-mgr">
    <h2 class="page-title">用户管理</h2>

    <div class="toolbar">
      <el-input v-model="keyword" placeholder="搜索账号/姓名/电话" clearable style="width: 260px" @keyup.enter="loadList" />
      <el-select v-model="status" placeholder="状态" clearable style="width: 140px" @change="loadList">
        <el-option label="正常" :value="1" />
        <el-option label="已封号" :value="0" />
      </el-select>
      <el-button type="primary" @click="loadList">查询</el-button>
      <el-button type="success" plain @click="openDialog(null)">新增用户</el-button>
    </div>

    <el-table :data="list" v-loading="loading" border>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="username" label="账号" width="140" />
      <el-table-column prop="name" label="姓名" width="110" />
      <el-table-column prop="gender" label="性别" width="80" />
      <el-table-column prop="phone" label="电话" width="140" />
      <el-table-column prop="email" label="邮箱" width="180" show-overflow-tooltip />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag v-if="row.status === 1" type="success" effect="light">正常</el-tag>
          <el-tag v-else type="danger" effect="light" round>已封号</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="注册时间" width="160">
        <template #default="{ row }">{{ row.createTime ? row.createTime.substring(0, 16).replace('T', ' ') : '' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="320" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" size="small" link @click="openDialog(row)">编辑</el-button>
          <el-button
            :type="row.status === 1 ? 'warning' : 'success'"
            size="small"
            link
            @click="toggleStatus(row)"
          >{{ row.status === 1 ? '封号' : '解封' }}</el-button>
          <el-button type="info" size="small" link @click="handleReset(row)">重置密码</el-button>
          <el-button type="danger" size="small" link @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pager">
      <el-pagination background layout="prev, pager, next" :total="total" :page-size="10" v-model:current-page="page" @current-change="loadList" />
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="editing ? '编辑用户' : '新增用户'" width="520px" destroy-on-close>
      <el-form :model="form" :rules="formRules" ref="formRef" label-width="88px">
        <el-form-item label="账号" prop="username">
          <el-input v-model="form.username" :disabled="!!editing" placeholder="登录账号" />
        </el-form-item>
        <el-form-item v-if="!editing" label="初始密码" prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="至少 6 位" />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" placeholder="真实姓名" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="form.gender">
            <el-radio value="男">男</el-radio>
            <el-radio value="女">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="电话" prop="phone">
          <el-input v-model="form.phone" placeholder="手机号" maxlength="11" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="选填" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitForm">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminUser } from '../../api/admin'

const list = ref([])
const total = ref(0)
const page = ref(1)
const keyword = ref('')
const status = ref(null)
const loading = ref(false)

const dialogVisible = ref(false)
const submitting = ref(false)
const editing = ref(null)
const formRef = ref(null)

const emptyForm = () => ({
  id: null,
  username: '',
  password: '',
  name: '',
  gender: '男',
  phone: '',
  email: ''
})
const form = reactive(emptyForm())

const formRules = {
  username: [{ required: true, message: '请填写账号', trigger: 'blur' }],
  password: [{ required: true, min: 6, message: '至少 6 位', trigger: 'blur' }],
  name: [{ required: true, message: '请填写姓名', trigger: 'blur' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  phone: [{ pattern: /^$|^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }]
}

async function loadList() {
  loading.value = true
  try {
    const res = await adminUser.list({ page: page.value, pageSize: 10, keyword: keyword.value, status: status.value })
    list.value = res.data.rows || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  editing.value = row ? row : null
  if (row) {
    Object.assign(form, {
      id: row.id,
      username: row.username,
      password: '',
      name: row.name || '',
      gender: row.gender || '男',
      phone: row.phone || '',
      email: row.email || ''
    })
  } else {
    Object.assign(form, emptyForm())
  }
  dialogVisible.value = true
  formRef.value?.clearValidate()
}

async function submitForm() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const payload = {
      id: form.id,
      username: form.username,
      name: form.name,
      gender: form.gender,
      phone: form.phone,
      email: form.email
    }
    if (!editing.value) payload.password = form.password
    if (editing.value) {
      await adminUser.update(payload)
      ElMessage.success('已更新')
    } else {
      await adminUser.add(payload)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadList()
  } finally {
    submitting.value = false
  }
}

async function toggleStatus(row) {
  const action = row.status === 1 ? '封号' : '解封'
  await ElMessageBox.confirm(`确认${action}「${row.username}」吗？`, '提示', { type: 'warning' })
  if (row.status === 1) await adminUser.ban(row.id)
  else await adminUser.unban(row.id)
  ElMessage.success('操作成功')
  loadList()
}

async function handleReset(row) {
  const { value } = await ElMessageBox.prompt(
    `为「${row.username}」重置密码`,
    '重置密码',
    { inputPattern: /^.{6,}$/, inputErrorMessage: '密码至少 6 位', inputPlaceholder: '请输入新密码（至少 6 位）' }
  )
  await adminUser.resetPassword(row.id, value)
  ElMessage.success('密码已重置')
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确认删除用户「${row.username}」吗？该操作不可恢复。`, '提示', {
    type: 'warning',
    confirmButtonText: '删除',
    confirmButtonClass: 'el-button--danger'
  })
  await adminUser.delete(row.id)
  ElMessage.success('已删除')
  loadList()
}

onMounted(loadList)
</script>

<style scoped>
.page-title { margin: 0 0 20px; color: #2F3E2E; font-size: 22px; font-weight: 700; }
.toolbar { display: flex; gap: 12px; margin-bottom: 16px; }
.pager { margin-top: 20px; text-align: center; }
</style>
