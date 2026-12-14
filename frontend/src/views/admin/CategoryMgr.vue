<template>
  <div class="category-mgr">
    <div class="head">
      <h2 class="page-title">分类管理</h2>
      <el-button type="primary" @click="openDialog()">新增分类</el-button>
    </div>

    <el-table :data="list" v-loading="loading" border>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="name" label="分类名称" min-width="180" />
      <el-table-column prop="icon" label="图标" width="120">
        <template #default="{ row }"><span class="icon-cell">{{ row.icon || '🏕' }}</span></template>
      </el-table-column>
      <el-table-column prop="sort" label="排序值" width="100" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" size="small" plain @click="openDialog(row)">编辑</el-button>
          <el-button type="danger" size="small" plain @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑分类' : '新增分类'" width="420px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="分类名称">
          <el-input v-model="form.name" placeholder="如：森林营地" />
        </el-form-item>
        <el-form-item label="图标">
          <el-input v-model="form.icon" placeholder="emoji 或图标名，如 🌲" />
        </el-form-item>
        <el-form-item label="排序值">
          <el-input-number v-model="form.sort" :min="0" :max="999" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminCategory } from '../../api/admin'

const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const saving = ref(false)
const form = reactive({ id: null, name: '', icon: '', sort: 0 })

async function loadList() {
  loading.value = true
  try {
    const res = await adminCategory.list()
    list.value = res.data || []
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  if (row) {
    Object.assign(form, { id: row.id, name: row.name, icon: row.icon, sort: row.sort })
  } else {
    Object.assign(form, { id: null, name: '', icon: '', sort: 0 })
  }
  dialogVisible.value = true
}

async function save() {
  if (!form.name.trim()) {
    ElMessage.warning('请填写分类名称')
    return
  }
  saving.value = true
  try {
    if (form.id) {
      await adminCategory.update({ id: form.id, name: form.name, icon: form.icon, sort: form.sort })
    } else {
      await adminCategory.add({ name: form.name, icon: form.icon, sort: form.sort })
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadList()
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除分类「${row.name}」吗？`, '提示', { type: 'warning' })
  await adminCategory.delete(row.id)
  ElMessage.success('已删除')
  loadList()
}

onMounted(loadList)
</script>

<style scoped>
.head { display: flex; align-items: center; justify-content: space-between; margin-bottom: 20px; }
.page-title { margin: 0; color: #2F3E2E; font-size: 22px; font-weight: 700; }
.icon-cell { font-size: 18px; }
</style>
