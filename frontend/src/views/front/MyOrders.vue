<template>
  <div class="my-orders container">
    <div class="page-head">
      <h2>我的预约</h2>
      <p>查看与管理系统内的全部露营订单</p>
    </div>
    <el-tabs v-model="activeStatus" @tab-change="loadOrders">
      <el-tab-pane label="全部" name="" />
      <el-tab-pane label="待支付" name="待支付" />
      <el-tab-pane label="已预约" name="已预约" />
      <el-tab-pane label="已完成" name="已完成" />
      <el-tab-pane label="已取消" name="已取消" />
    </el-tabs>

    <div v-loading="loading">
      <div v-if="list.length === 0 && !loading" class="empty">暂无订单记录</div>
      <div v-for="o in list" :key="o.id" class="order-card">
        <img :src="o.campCoverImage" class="cover" />
        <div class="info">
          <h3>
            {{ o.campName }}
            <el-tag size="small" :type="statusType(o.status)">{{ o.status }}</el-tag>
            <el-tag v-if="o.orderType === '物品租借'" size="small" type="warning" effect="plain">仅租物品</el-tag>
          </h3>
          <p>订单号：{{ o.orderNo }}</p>
          <p v-if="o.orderType === '物品租借'">租期：{{ o.checkInDate }} 至 {{ o.checkOutDate }} | 联系人：{{ o.contactName }}</p>
          <p v-else>入住：{{ o.checkInDate }} 至 {{ o.checkOutDate }} | {{ o.personCount }}人 | 联系人：{{ o.contactName }}</p>
          <p v-if="o.items && o.items.length" class="rental-line">
            租借物品：{{ o.items.map(i => i.itemName + ' × ' + i.quantity).join('、') }}
            <span class="rental-fee">（物资 ¥{{ o.itemTotal }}）</span>
          </p>
          <div class="price">¥{{ o.totalPrice }}</div>
        </div>
        <div class="actions">
          <el-button v-if="o.status === '待支付'" type="primary" size="small" @click="pay(o.id)">去支付</el-button>
          <el-button v-if="o.status === '待支付' || o.status === '已预约'" type="danger" size="small" plain @click="cancel(o.id)">取消</el-button>
        </div>
      </div>
      <div class="pager">
        <el-pagination background layout="prev, pager, next" :total="total" :page-size="10" v-model:current-page="page" @current-change="loadOrders" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyOrders, payOrder, cancelOrder } from '../../api/order'

const route = useRoute()
const list = ref([])
const total = ref(0)
const page = ref(1)
const activeStatus = ref(route.query.status || '')
const loading = ref(false)

function statusType(s) {
  return { '待支付': 'warning', '已预约': 'success', '已完成': 'info', '已取消': 'danger' }[s] || ''
}

async function loadOrders() {
  loading.value = true
  try {
    const res = await getMyOrders({ page: page.value, pageSize: 10, status: activeStatus.value })
    list.value = res.data.rows || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

async function pay(id) {
  await ElMessageBox.confirm('确认模拟支付该订单？', '提示', { type: 'warning' })
  await payOrder(id)
  ElMessage.success('支付成功，订单已预约')
  loadOrders()
}

async function cancel(id) {
  await ElMessageBox.confirm('确认取消该订单？', '提示', { type: 'warning' })
  await cancelOrder(id)
  ElMessage.success('订单已取消')
  loadOrders()
}

onMounted(loadOrders)
</script>

<style scoped>
.my-orders { padding: 32px 20px 60px; }
.page-head { text-align: center; margin-bottom: 12px; }
.page-head h2 { margin: 0 0 8px; color: #2F3E2E; font-size: 24px; font-weight: 800; }
.page-head p { margin: 0; color: #9AA899; font-size: 13px; }
.empty { text-align: center; padding: 60px; color: #9AA899; }
.order-card { display: flex; gap: 16px; background: #fff; border-radius: 14px; padding: 16px; margin-bottom: 16px; border: 1px solid #EFF4ED; box-shadow: 0 2px 10px rgba(47,62,46,0.06); transition: all .25s; }
.order-card:hover { box-shadow: 0 8px 24px rgba(91,140,90,0.14); }
.cover { width: 140px; height: 100px; object-fit: cover; border-radius: 10px; }
.info { flex: 1; }
.info h3 { margin: 0 0 8px; display: flex; align-items: center; gap: 8px; color: #2F3E2E; font-size: 16px; }
.info p { color: #6B7A66; font-size: 14px; line-height: 1.8; margin: 0; }
.info .rental-line { color: #5B8C5A; font-size: 13px; }
.info .rental-fee { color: #9AA899; }
.price { color: #C0563F; font-size: 20px; font-weight: 800; margin-top: 6px; }
.actions { display: flex; flex-direction: column; gap: 8px; justify-content: center; }
.pager { margin-top: 24px; text-align: center; }
</style>
