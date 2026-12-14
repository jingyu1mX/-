<template>
  <div class="notice-mgr">
    <h2 class="page-title">公告管理</h2>
    <div class="toolbar">
      <el-select v-model="type" placeholder="类型" clearable style="width: 140px" @change="loadList">
        <el-option label="公告" value="公告" /><el-option label="须知" value="须知" />
      </el-select>
      <el-button type="primary" @click="openDialog()">新增</el-button>
    </div>
    <el-table :data="list" v-loading="loading" border>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="title" label="标题" />
      <el-table-column prop="type" label="类型" width="90" />
      <el-table-column prop="createTime" label="创建时间" width="160">
        <template #default="{ row }">{{ row.createTime ? row.createTime.substring(0, 16) : '' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" plain @click="del(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑' : '新增'" width="640px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="类型"><el-radio-group v-model="form.type"><el-radio label="公告" /><el-radio label="须知" /></el-radio-group></el-form-item>
        <el-form-item label="内容"><el-input v-model="form.content" type="textarea" :rows="8" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible = false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminNotice } from '../../api/admin'

const list = ref([])
const type = ref('')
const loading = ref(false)
const dialogVisible = ref(false)
const form = ref({})

async function loadList() {
  loading.value = true
  try {
    const res = await adminNotice.list(type.value)
    list.value = res.data || []
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  form.value = row ? { ...row } : { type: '公告' }
  dialogVisible.value = true
}

async function save() {
  if (form.value.id) await adminNotice.update(form.value)
  else await adminNotice.add(form.value)
  ElMessage.success('保存成功')
  dialogVisible.value = false
  loadList()
}

async function del(id) {
  await ElMessageBox.confirm('确认删除？', '提示', { type: 'warning' })
  await adminNotice.delete(id)
  ElMessage.success('删除成功')
  loadList()
}

onMounted(loadList)
</script>

<style scoped>
.page-title { margin: 0 0 20px; color: #2F3E2E; font-size: 22px; font-weight: 700; }
.toolbar { display: flex; gap: 12px; margin-bottom: 16px; }
</style>
