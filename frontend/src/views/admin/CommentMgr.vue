<template>
  <div class="comment-mgr">
    <h2 class="page-title">评论管理</h2>

    <div class="toolbar">
      <el-select v-model="status" placeholder="审核状态" clearable style="width: 140px" @change="search">
        <el-option label="待审核" :value="0" />
        <el-option label="已通过" :value="1" />
        <el-option label="已隐藏" :value="2" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
    </div>

    <el-table :data="list" v-loading="loading" border>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="campName" label="所属营地" min-width="160" show-overflow-tooltip />
      <el-table-column prop="userName" label="评论用户" width="120" />
      <el-table-column label="评分" width="150">
        <template #default="{ row }"><el-rate :model-value="row.rating" disabled size="small" /></template>
      </el-table-column>
      <el-table-column prop="content" label="评论内容" min-width="240" show-overflow-tooltip />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)" effect="light">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="评论时间" width="160">
        <template #default="{ row }">{{ row.createTime ? row.createTime.substring(0, 16).replace('T', ' ') : '' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button v-if="row.status !== 1" type="success" size="small" @click="audit(row, 1)">通过</el-button>
          <el-button v-if="row.status !== 2" type="warning" size="small" plain @click="audit(row, 2)">隐藏</el-button>
          <el-button type="danger" size="small" plain @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pager">
      <el-pagination background layout="prev, pager, next" :total="total" :page-size="10" v-model:current-page="page" @current-change="loadList" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminCommentList, auditComment, deleteComment } from '../../api/comment'

const list = ref([])
const total = ref(0)
const page = ref(1)
const status = ref(null)
const loading = ref(false)

function statusText(s) {
  return s === 0 ? '待审核' : s === 1 ? '已通过' : '已隐藏'
}
function statusType(s) {
  return s === 0 ? 'warning' : s === 1 ? 'success' : 'info'
}

async function loadList() {
  loading.value = true
  try {
    const res = await adminCommentList({ page: page.value, pageSize: 10, status: status.value })
    list.value = (res.data && res.data.rows) || []
    total.value = (res.data && res.data.total) || 0
  } finally {
    loading.value = false
  }
}

function search() {
  page.value = 1
  loadList()
}

async function audit(row, st) {
  await auditComment(row.id, st)
  ElMessage.success('操作成功')
  loadList()
}

async function remove(row) {
  await ElMessageBox.confirm('确定删除这条评论吗？删除后营地的评论数会同步减少。', '提示', { type: 'warning' })
  await deleteComment(row.id)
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
