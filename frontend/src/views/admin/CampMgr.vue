<template>
  <div class="camp-mgr">
    <h2 class="page-title">营地管理</h2>
    <div class="toolbar"><el-button type="primary" @click="openDialog()">新增营地</el-button></div>
    <el-table :data="list" v-loading="loading" border>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="name" label="营地名称" width="180" />
      <el-table-column prop="categoryName" label="分类" width="110" />
      <el-table-column prop="region" label="地区" width="90" />
      <el-table-column prop="price" label="价格/晚" width="100" />
      <el-table-column prop="views" label="浏览量" width="90" />
      <el-table-column prop="status" label="状态" width="90">
        <template #default="{ row }"><el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '上架' : '下架' }}</el-tag></template>
      </el-table-column>
      <el-table-column label="操作" width="240" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button v-if="row.status === 1" size="small" type="warning" plain @click="toggle(row.id, 0)">下架</el-button>
          <el-button v-else size="small" type="success" plain @click="toggle(row.id, 1)">上架</el-button>
          <el-button size="small" type="danger" plain @click="del(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑营地' : '新增营地'" width="680px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="营地名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="分类">
          <el-select v-model="form.categoryId" placeholder="选择分类" style="width: 100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="地区"><el-input v-model="form.region" placeholder="如：北京" /></el-form-item>
        <el-form-item label="详细地址"><el-input v-model="form.address" /></el-form-item>
        <el-form-item label="经度"><el-input v-model="form.longitude" /></el-form-item>
        <el-form-item label="纬度"><el-input v-model="form.latitude" /></el-form-item>
        <el-form-item label="价格/晚"><el-input-number v-model="form.price" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="封面图">
          <el-upload :http-request="uploadCover" :show-file-list="false" action="">
            <el-button>上传图片</el-button>
          </el-upload>
          <el-input v-model="form.coverImage" placeholder="图片URL" style="margin-top: 8px" />
        </el-form-item>
        <el-form-item label="多图URL">
          <el-input v-model="form.images" type="textarea" :rows="2" placeholder="多张图片URL，英文逗号分隔" />
        </el-form-item>
        <el-form-item label="营地介绍"><el-input v-model="form.intro" type="textarea" :rows="3" /></el-form-item>
        <el-form-item label="配套设施"><el-input v-model="form.facilities" placeholder="逗号分隔，如：停车场,卫生间,WiFi" /></el-form-item>
        <el-form-item label="注意事项"><el-input v-model="form.notices" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="价格说明"><el-input v-model="form.priceDesc" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status"><el-radio :value="1">上架</el-radio><el-radio :value="0">下架</el-radio></el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminCamp } from '../../api/admin'
import { getCategories } from '../../api/camp'

const list = ref([])
const categories = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const form = ref({})

async function loadList() {
  loading.value = true
  try {
    const res = await adminCamp.list()
    list.value = res.data || []
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  form.value = row ? { ...row } : { status: 1, price: 0 }
  dialogVisible.value = true
}

async function uploadCover({ file }) {
  const fd = new FormData()
  fd.append('file', file)
  const res = await adminCamp.upload(fd)
  form.value.coverImage = res.data.url
  ElMessage.success('上传成功')
}

async function save() {
  if (form.value.id) {
    await adminCamp.update(form.value)
  } else {
    await adminCamp.add(form.value)
  }
  ElMessage.success('保存成功')
  dialogVisible.value = false
  loadList()
}

async function toggle(id, st) {
  await adminCamp.updateStatus(id, st)
  ElMessage.success('操作成功')
  loadList()
}

async function del(id) {
  await ElMessageBox.confirm('确认删除该营地？', '提示', { type: 'warning' })
  await adminCamp.delete(id)
  ElMessage.success('删除成功')
  loadList()
}

onMounted(async () => {
  const c = await getCategories()
  categories.value = c.data
  loadList()
})
</script>

<style scoped>
.page-title { margin: 0 0 20px; color: #2F3E2E; font-size: 22px; font-weight: 700; }
.toolbar { margin-bottom: 16px; }
</style>
