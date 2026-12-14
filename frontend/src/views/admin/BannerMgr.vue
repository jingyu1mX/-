<template>
  <div class="banner-mgr">
    <h2 class="page-title">轮播图管理</h2>
    <div class="toolbar"><el-button type="primary" @click="openDialog()">新增轮播图</el-button></div>
    <el-table :data="list" v-loading="loading" border>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column label="图片" width="140">
        <template #default="{ row }"><img :src="row.image" style="width: 120px; height: 60px; object-fit: cover" /></template>
      </el-table-column>
      <el-table-column prop="title" label="标题" />
      <el-table-column prop="link" label="链接" width="160" />
      <el-table-column prop="sort" label="排序" width="80" />
      <el-table-column prop="status" label="状态" width="90">
        <template #default="{ row }"><el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag></template>
      </el-table-column>
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" plain @click="del(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑' : '新增'" width="560px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="图片">
          <el-upload :http-request="uploadImg" :show-file-list="false" action=""><el-button>上传图片</el-button></el-upload>
          <el-input v-model="form.image" placeholder="图片URL" style="margin-top: 8px" />
        </el-form-item>
        <el-form-item label="链接"><el-input v-model="form.link" placeholder="如：/camp/list" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
        <el-form-item label="状态"><el-radio-group v-model="form.status"><el-radio :label="1">启用</el-radio><el-radio :label="0">禁用</el-radio></el-radio-group></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible = false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminBanner } from '../../api/admin'

const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const form = ref({})

async function loadList() {
  loading.value = true
  try {
    const res = await adminBanner.list()
    list.value = res.data || []
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  form.value = row ? { ...row } : { status: 1, sort: 0 }
  dialogVisible.value = true
}

async function uploadImg({ file }) {
  const fd = new FormData()
  fd.append('file', file)
  const res = await adminBanner.upload(fd)
  form.value.image = res.data.url
  ElMessage.success('上传成功')
}

async function save() {
  if (form.value.id) await adminBanner.update(form.value)
  else await adminBanner.add(form.value)
  ElMessage.success('保存成功')
  dialogVisible.value = false
  loadList()
}

async function del(id) {
  await ElMessageBox.confirm('确认删除？', '提示', { type: 'warning' })
  await adminBanner.delete(id)
  ElMessage.success('删除成功')
  loadList()
}

onMounted(loadList)
</script>

<style scoped>
.page-title { margin: 0 0 20px; color: #2F3E2E; font-size: 22px; font-weight: 700; }
.toolbar { margin-bottom: 16px; }
</style>
