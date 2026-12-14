<template>
  <div class="region-mgr">
    <div class="head">
      <h2 class="page-title">地区管理</h2>
      <el-button type="primary" @click="openDialog()">新增地区</el-button>
    </div>

    <el-table :data="list" v-loading="loading" border>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="name" label="地区名称" min-width="180" />
      <el-table-column label="上级地区" min-width="160">
        <template #default="{ row }">{{ parentName(row.parentId) }}</template>
      </el-table-column>
      <el-table-column prop="sort" label="排序值" width="100" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" size="small" plain @click="openDialog(row)">编辑</el-button>
          <el-button type="danger" size="small" plain @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑地区' : '新增地区'" width="420px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="地区名称">
          <el-input v-model="form.name" placeholder="如：浙江杭州" />
        </el-form-item>
        <el-form-item label="上级地区">
          <el-select v-model="form.parentId" placeholder="顶级地区" clearable style="width: 100%">
            <el-option
              v-for="r in list.filter(r => !form.id || r.id !== form.id)"
              :key="r.id"
              :label="r.name"
              :value="r.id"
            />
          </el-select>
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
import { adminRegionList, addRegion, updateRegion, deleteRegion } from '../../api/region'

const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const saving = ref(false)
const form = reactive({ id: null, name: '', parentId: null, sort: 0 })

function parentName(pid) {
  if (!pid) return '顶级地区'
  const p = list.value.find(r => r.id === pid)
  return p ? p.name : '-'
}

async function loadList() {
  loading.value = true
  try {
    const res = await adminRegionList()
    list.value = res.data || []
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  if (row) {
    Object.assign(form, { id: row.id, name: row.name, parentId: row.parentId || null, sort: row.sort || 0 })
  } else {
    Object.assign(form, { id: null, name: '', parentId: null, sort: 0 })
  }
  dialogVisible.value = true
}

async function save() {
  if (!form.name.trim()) {
    ElMessage.warning('请填写地区名称')
    return
  }
  saving.value = true
  try {
    const payload = { id: form.id, name: form.name, parentId: form.parentId, sort: form.sort }
    if (form.id) await updateRegion(payload)
    else await addRegion({ name: form.name, parentId: form.parentId, sort: form.sort })
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadList()
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除地区「${row.name}」吗？`, '提示', { type: 'warning' })
  await deleteRegion(row.id)
  ElMessage.success('已删除')
  loadList()
}

onMounted(loadList)
</script>

<style scoped>
.head { display: flex; align-items: center; justify-content: space-between; margin-bottom: 20px; }
.page-title { margin: 0; color: #2F3E2E; font-size: 22px; font-weight: 700; }
</style>
