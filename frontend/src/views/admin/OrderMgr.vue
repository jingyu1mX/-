<template>
  <div class="order-mgr">
    <h2 class="page-title">订单管理</h2>
    <div class="toolbar">
      <el-input v-model="keyword" placeholder="搜索订单号/用户/营地" clearable style="width: 260px" @keyup.enter="loadList" />
      <el-select v-model="status" placeholder="状态" clearable style="width: 140px" @change="loadList">
        <el-option label="待支付" value="待支付" /><el-option label="已预约" value="已预约" />
        <el-option label="已完成" value="已完成" /><el-option label="已取消" value="已取消" />
      </el-select>
      <el-button type="primary" @click="loadList">查询</el-button>
    </div>
    <el-table :data="list" v-loading="loading" border>
      <el-table-column prop="orderNo" label="订单号" width="170" />
      <el-table-column prop="userName" label="用户" width="90" />
      <el-table-column prop="campName" label="营地" width="160" />
      <el-table-column prop="checkInDate" label="入住" width="110" />
      <el-table-column prop="checkOutDate" label="离店" width="110" />
      <el-table-column prop="personCount" label="人数" width="70" />
      <el-table-column prop="totalPrice" label="总价" width="90" />
      <el-table-column prop="status" label="状态" width="90">
        <template #default="{ row }"><el-tag :type="st(row.status)">{{ row.status }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="createTime" label="下单时间" width="150">
        <template #default="{ row }">{{ row.createTime ? row.createTime.substring(0, 16) : '' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-select v-model="row.status" size="small" style="width: 120px" @change="updateStatus(row.id, row.status)">
            <el-option label="待支付" value="待支付" /><el-option label="已预约" value="已预约" />
            <el-option label="已完成" value="已完成" /><el-option label="已取消" value="已取消" />
          </el-select>
        </template>
      </el-table-column>
    </el-table>
    <div class="pager"><el-pagination background layout="prev, pager, next" :total="total" :page-size="10" v-model:current-page="page" @current-change="loadList" /></div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { adminOrder } from '../../api/admin'

const list = ref([])
const total = ref(0)
const page = ref(1)
const keyword = ref('')
const status = ref('')
const loading = ref(false)

function st(s) { return { '待支付': 'warning', '已预约': 'success', '已完成': 'info', '已取消': 'danger' }[s] || '' }

async function loadList() {
  loading.value = true
  try {
    const res = await adminOrder.list({ page: page.value, pageSize: 10, status: status.value, keyword: keyword.value })
    list.value = res.data.rows || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

async function updateStatus(id, st) {
  await adminOrder.updateStatus(id, st)
  ElMessage.success('状态已更新')
}

onMounted(loadList)
</script>

<style scoped>
.page-title { margin: 0 0 20px; color: #2F3E2E; font-size: 22px; font-weight: 700; }
.toolbar { display: flex; gap: 12px; margin-bottom: 16px; }
.pager { margin-top: 20px; text-align: center; }
</style>
