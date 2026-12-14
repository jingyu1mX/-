<template>
  <div>
    <h2 class="page-title">我的订单</h2>

    <div class="toolbar">
      <el-select v-model="status" placeholder="状态" clearable style="width: 140px" @change="loadList">
        <el-option label="待支付" value="待支付" />
        <el-option label="已预约" value="已预约" />
        <el-option label="已完成" value="已完成" />
        <el-option label="已取消" value="已取消" />
      </el-select>
      <el-button type="primary" @click="loadList">刷新</el-button>
    </div>

    <el-table :data="list" v-loading="loading" border stripe>
      <el-table-column prop="orderNo" label="订单号" width="210" />
      <el-table-column prop="campName" label="营地" min-width="160" />
      <el-table-column label="下单用户" width="140">
        <template #default="{ row }">{{ row.userName || '-' }}</template>
      </el-table-column>
      <el-table-column prop="contactName" label="联系人" width="100" />
      <el-table-column prop="contactPhone" label="联系电话" width="140" />
      <el-table-column label="类型" width="100">
        <template #default="{ row }">
          <el-tag v-if="row.orderType === '物品租借'" type="warning" effect="plain" size="small">仅租物品</el-tag>
          <el-tag v-else type="success" effect="plain" size="small">营地预约</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="入住/租期" width="190">
        <template #default="{ row }">{{ row.checkInDate }} ~ {{ row.checkOutDate }}</template>
      </el-table-column>
      <el-table-column prop="personCount" label="人数" width="70" />
      <el-table-column label="租借物品" min-width="180">
        <template #default="{ row }">
          <span v-if="row.items && row.items.length">
            {{ row.items.map(i => i.itemName + '×' + i.quantity).join('、') }}
          </span>
          <span v-else style="color:#9AA899">-</span>
        </template>
      </el-table-column>
      <el-table-column label="总价" width="100">
        <template #default="{ row }">¥{{ row.totalPrice }}</template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)" effect="light" round>{{ row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="下单时间" width="160">
        <template #default="{ row }">{{ row.createTime?.substring(0, 16).replace('T', ' ') }}</template>
      </el-table-column>
    </el-table>

    <div class="pager">
      <el-pagination background layout="prev, pager, next" :total="total" :page-size="10" v-model:current-page="page" @current-change="loadList" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { merchantOrder } from '../../api/merchant'

const list = ref([])
const total = ref(0)
const page = ref(1)
const status = ref('')
const loading = ref(false)

function statusType(s) {
  return { '待支付': 'warning', '已预约': 'success', '已完成': 'info', '已取消': 'danger' }[s] || ''
}

async function loadList() {
  loading.value = true
  try {
    const res = await merchantOrder.list({ page: page.value, pageSize: 10, status: status.value || undefined })
    list.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

onMounted(loadList)
</script>

<style scoped>
.page-title { margin: 0 0 20px; color: #2F3E2E; font-size: 22px; font-weight: 700; }
.toolbar { display: flex; gap: 12px; margin-bottom: 16px; align-items: center; }
.pager { margin-top: 20px; text-align: center; }
</style>
