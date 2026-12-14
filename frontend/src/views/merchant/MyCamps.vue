<template>
  <div>
    <h2 class="page-title">我的营地</h2>

    <div class="toolbar">
      <el-input v-model="keyword" placeholder="搜索营地名称" clearable style="width: 240px" @keyup.enter="loadList" />
      <el-select v-model="status" placeholder="状态" clearable style="width: 120px" @change="loadList">
        <el-option label="上架中" :value="1" />
        <el-option label="已下架" :value="0" />
      </el-select>
      <el-button type="primary" @click="openDialog(null)">＋ 新增营地</el-button>
    </div>

    <el-table :data="list" v-loading="loading" border stripe>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="封面" width="100">
        <template #default="{ row }">
          <el-image v-if="row.coverImage" :src="row.coverImage" style="width: 80px; height: 50px; border-radius: 4px" fit="cover" />
          <span v-else style="color:#9AA899">无</span>
        </template>
      </el-table-column>
      <el-table-column prop="name" label="营地名称" min-width="180" />
      <el-table-column prop="region" label="地区" width="100" />
      <el-table-column prop="price" label="价格/晚" width="100">
        <template #default="{ row }">¥{{ row.price }}</template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag v-if="row.status === 1" type="success" effect="light">上架</el-tag>
          <el-tag v-else type="info" effect="light">下架</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="280" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="openDialog(row)">编辑</el-button>
          <el-button type="success" link size="small" @click="openItemDialog(row)">物品</el-button>
          <el-button
            :type="row.status === 1 ? 'warning' : 'success'"
            link size="small"
            @click="toggleStatus(row)"
          >{{ row.status === 1 ? '下架' : '上架' }}</el-button>
          <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pager">
      <el-pagination background layout="prev, pager, next" :total="total" :page-size="10" v-model:current-page="page" @current-change="loadList" />
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="editing ? '编辑营地' : '新增营地'" width="720px" destroy-on-close>
      <el-form :model="form" :rules="formRules" ref="formRef" label-width="110px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="营地名称" prop="name"><el-input v-model="form.name" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分类" prop="categoryId">
              <el-select v-model="form.categoryId" style="width: 100%" placeholder="选择分类">
                <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="所在省份" prop="region"><el-input v-model="form.region" placeholder="如：江西" /></el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="价格/晚" prop="price"><el-input-number v-model="form.price" :min="0" :precision="2" :step="50" style="width:100%" /></el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="状态">
              <el-switch v-model="form._online" active-text="上架" inactive-text="下架" @change="v => form.status = v ? 1 : 0" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="详细地址"><el-input v-model="form.address" /></el-form-item>
        <el-form-item label="封面图 URL"><el-input v-model="form.coverImage" placeholder="图片链接，可上传到 uploads 目录" /></el-form-item>
        <el-form-item label="纬度 / 经度">
          <el-input-group>
            <el-input v-model="form.latitude" placeholder="纬度" style="width:50%" />
            <el-input v-model="form.longitude" placeholder="经度" style="width:50%" />
          </el-input-group>
        </el-form-item>
        <el-form-item label="营地介绍"><el-input v-model="form.intro" type="textarea" :rows="3" maxlength="500" show-word-limit /></el-form-item>
        <el-form-item label="配套设施"><el-input v-model="form.facilities" placeholder="如：淋浴间、停车场、烧烤区" /></el-form-item>
        <el-form-item label="预订须知"><el-input v-model="form.notices" type="textarea" :rows="2" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitForm">保存</el-button>
      </template>
    </el-dialog>

    <!-- 租借物品管理 -->
    <el-dialog v-model="itemDialogVisible" :title="`「${itemCampName}」租借物品`" width="760px" destroy-on-close>
      <div style="margin-bottom: 12px">
        <el-button type="primary" size="small" @click="openItemForm(null)">＋ 新增物品</el-button>
      </div>
      <el-table :data="itemList" v-loading="itemLoading" border stripe size="small">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="name" label="物品名称" min-width="120" />
        <el-table-column prop="description" label="说明" min-width="180" show-overflow-tooltip />
        <el-table-column label="租金/天" width="100">
          <template #default="{ row }">¥{{ row.price }}</template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="70" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="success" effect="light" size="small">上架</el-tag>
            <el-tag v-else type="info" effect="light" size="small">下架</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="130">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openItemForm(row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="handleDeleteItem(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <p v-if="itemList.length === 0 && !itemLoading" class="item-empty">该营地还没有可租借物品，点击「新增物品」添加</p>
    </el-dialog>

    <!-- 物品新增/编辑 -->
    <el-dialog v-model="itemFormVisible" :title="editingItem ? '编辑物品' : '新增物品'" width="520px" append-to-body destroy-on-close>
      <el-form :model="itemForm" label-width="90px">
        <el-form-item label="物品名称">
          <el-input v-model="itemForm.name" placeholder="如：双人帐篷" />
        </el-form-item>
        <el-form-item label="物品说明">
          <el-input v-model="itemForm.description" type="textarea" :rows="2" placeholder="规格、包含配件等" />
        </el-form-item>
        <el-form-item label="图片 URL">
          <el-input v-model="itemForm.image" placeholder="选填" />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="租金/天">
              <el-input-number v-model="itemForm.price" :min="0" :precision="2" :step="5" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="库存">
              <el-input-number v-model="itemForm.stock" :min="0" :step="1" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="状态">
              <el-switch v-model="itemForm.status" :active-value="1" :inactive-value="0" active-text="上架" inactive-text="下架" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="itemFormVisible = false">取消</el-button>
        <el-button type="primary" :loading="itemSubmitting" @click="submitItem">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { merchantCamp, merchantCampItem } from '../../api/merchant'
import { getCategories } from '../../api/camp'

const list = ref([])
const total = ref(0)
const page = ref(1)
const keyword = ref('')
const status = ref(null)
const loading = ref(false)
const categories = ref([])

const dialogVisible = ref(false)
const submitting = ref(false)
const editing = ref(null)
const formRef = ref(null)

const emptyForm = () => ({
  id: null, name: '', categoryId: null, region: '', address: '',
  price: 100, coverImage: '', images: '', intro: '', facilities: '',
  notices: '', longitude: null, latitude: null, _online: true, status: 1
})
const form = reactive(emptyForm())

const formRules = {
  name: [{ required: true, message: '请填写营地名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  region: [{ required: true, message: '请填写所在省份', trigger: 'blur' }],
  price: [{ required: true, message: '请填写价格', trigger: 'blur' }]
}

async function loadList() {
  loading.value = true
  try {
    const res = await merchantCamp.list({ page: page.value, pageSize: 10, status: status.value })
    list.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

async function loadCategories() {
  try { categories.value = (await getCategories()).data || [] } catch {}
}

function openDialog(row) {
  editing.value = row ? row : null
  if (row) {
    Object.assign(form, {
      ...row,
      _online: row.status === 1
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
    const payload = { ...form }
    delete payload._online
    if (editing.value) {
      await merchantCamp.update(payload)
      ElMessage.success('已更新')
    } else {
      await merchantCamp.add(payload)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadList()
  } finally {
    submitting.value = false
  }
}

async function toggleStatus(row) {
  await ElMessageBox.confirm(`确认${row.status === 1 ? '下架' : '上架'}「${row.name}」吗？`, '提示')
  await merchantCamp.toggleStatus(row.id, row.status === 1 ? 0 : 1)
  ElMessage.success('操作成功')
  loadList()
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确认删除「${row.name}」吗？`, '提示', { type: 'warning' })
  await merchantCamp.delete(row.id)
  ElMessage.success('已删除')
  loadList()
}

/* ---------- 租借物品管理 ---------- */
const itemDialogVisible = ref(false)
const itemCampId = ref(null)
const itemCampName = ref('')
const itemList = ref([])
const itemLoading = ref(false)
const itemFormVisible = ref(false)
const itemSubmitting = ref(false)
const editingItem = ref(null)
const itemForm = reactive({ name: '', description: '', image: '', price: 10, stock: 10, status: 1 })

async function openItemDialog(row) {
  itemCampId.value = row.id
  itemCampName.value = row.name
  itemDialogVisible.value = true
  await loadItems()
}

async function loadItems() {
  itemLoading.value = true
  try {
    const res = await merchantCampItem.list(itemCampId.value)
    itemList.value = res.data || []
  } finally {
    itemLoading.value = false
  }
}

function openItemForm(row) {
  editingItem.value = row || null
  Object.assign(itemForm, row ? {
    name: row.name, description: row.description || '', image: row.image || '',
    price: Number(row.price), stock: row.stock, status: row.status
  } : { name: '', description: '', image: '', price: 10, stock: 10, status: 1 })
  itemFormVisible.value = true
}

async function submitItem() {
  if (!itemForm.name.trim()) { ElMessage.warning('请填写物品名称'); return }
  itemSubmitting.value = true
  try {
    const payload = { ...itemForm }
    if (editingItem.value) {
      await merchantCampItem.update(itemCampId.value, editingItem.value.id, payload)
      ElMessage.success('已更新')
    } else {
      await merchantCampItem.add(itemCampId.value, payload)
      ElMessage.success('新增成功')
    }
    itemFormVisible.value = false
    await loadItems()
  } finally {
    itemSubmitting.value = false
  }
}

async function handleDeleteItem(row) {
  await ElMessageBox.confirm(`确认删除物品「${row.name}」吗？`, '提示', { type: 'warning' })
  await merchantCampItem.delete(itemCampId.value, row.id)
  ElMessage.success('已删除')
  await loadItems()
}

onMounted(() => { loadList(); loadCategories() })
</script>

<style scoped>
.page-title { margin: 0 0 20px; color: #2F3E2E; font-size: 22px; font-weight: 700; }
.toolbar { display: flex; gap: 12px; margin-bottom: 16px; align-items: center; }
.pager { margin-top: 20px; text-align: center; }
.item-empty { text-align: center; color: #9AA899; font-size: 13px; padding: 12px 0; }
</style>
