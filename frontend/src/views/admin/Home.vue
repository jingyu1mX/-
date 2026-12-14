<template>
  <div class="dashboard">
    <h2 class="page-title">数据看板 Dashboard</h2>

    <!-- ====== 4 大统计卡 ====== -->
    <div class="stat-grid">
      <div class="stat-card stat-green">
        <div class="stat-icon"><el-icon :size="28"><ShoppingCart /></el-icon></div>
        <div class="stat-content">
          <div class="stat-label">今日订单</div>
          <div class="stat-value">{{ overview.todayOrders || 0 }}</div>
        </div>
      </div>
      <div class="stat-card stat-orange">
        <div class="stat-icon"><el-icon :size="28"><Money /></el-icon></div>
        <div class="stat-content">
          <div class="stat-label">今日营收</div>
          <div class="stat-value">¥{{ overview.todayRevenue || 0 }}</div>
        </div>
      </div>
      <div class="stat-card stat-blue">
        <div class="stat-icon"><el-icon :size="28"><User /></el-icon></div>
        <div class="stat-content">
          <div class="stat-label">总用户数</div>
          <div class="stat-value">{{ overview.totalUsers || 0 }}</div>
        </div>
      </div>
      <div class="stat-card stat-wood">
        <div class="stat-icon"><el-icon :size="28"><House /></el-icon></div>
        <div class="stat-content">
          <div class="stat-label">总营地数</div>
          <div class="stat-value">{{ overview.totalCamps || 0 }}</div>
        </div>
      </div>
    </div>

    <!-- ====== 图表区 ====== -->
    <div class="chart-row">
      <el-card class="chart-card" shadow="never">
        <template #header>
          <div class="card-head"><span>📈 近 7 天订单 & 营收趋势</span></div>
        </template>
        <div ref="dailyRef" class="chart-box"></div>
      </el-card>
      <el-card class="chart-card" shadow="never">
        <template #header>
          <div class="card-head"><span>🏕 热门营地 Top 5</span></div>
        </template>
        <div ref="hotRef" class="chart-box"></div>
      </el-card>
    </div>

    <!-- ====== 待办事项 ====== -->
    <div class="todo-row">
      <el-card class="todo-card" shadow="never">
        <template #header><div class="card-head"><span>⏳ 待办事项</span></div></template>
        <div class="todo-list">
          <div class="todo-item" @click="$router.push('/admin/merchants')">
            <div class="todo-icon todo-icon-warn">📋</div>
            <div class="todo-info">
              <div class="todo-title">商户入驻审核</div>
              <div class="todo-sub">有待审核的入驻申请</div>
            </div>
            <el-badge :value="todos.pendingMerchantApplies || 0" :hidden="!todos.pendingMerchantApplies" class="todo-badge" />
          </div>
          <div class="todo-item" @click="$router.push('/admin/comments')">
            <div class="todo-icon todo-icon-info">💬</div>
            <div class="todo-info">
              <div class="todo-title">评论审核</div>
              <div class="todo-sub">有待审核的用户评论</div>
            </div>
            <el-badge :value="todos.pendingComments || 0" :hidden="!todos.pendingComments" class="todo-badge" />
          </div>
          <div class="todo-item" @click="$router.push('/admin/orders')">
            <div class="todo-icon todo-icon-danger">📦</div>
            <div class="todo-info">
              <div class="todo-title">待处理订单</div>
              <div class="todo-sub">有待支付的订单</div>
            </div>
            <el-badge :value="todos.pendingOrders || 0" :hidden="!todos.pendingOrders" class="todo-badge" />
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import { ShoppingCart, Money, User, House } from '@element-plus/icons-vue'
import { getOverview, getDaily, getHotCamps, getTodos } from '../../api/stats'

const overview = reactive({})
const todos = reactive({})
const dailyRef = ref(null)
const hotRef = ref(null)
let dailyChart, hotChart

async function loadAll() {
  try {
    const [o, d, h, t] = await Promise.all([
      getOverview(),
      getDaily(7),
      getHotCamps(5),
      getTodos()
    ])
    Object.assign(overview, o.data || {})
    Object.assign(todos, t.data || {})
    await nextTick()
    renderDaily(d.data || [])
    renderHot(h.data || [])
  } catch (e) {
    console.error('Dashboard 加载失败', e)
  }
}

function renderDaily(data) {
  if (!dailyRef.value) return
  dailyChart?.dispose()
  dailyChart = echarts.init(dailyRef.value)
  dailyChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['订单数', '营收(元)'], textStyle: { color: '#2F3E2E' } },
    grid: { left: 50, right: 50, top: 40, bottom: 30 },
    xAxis: { type: 'category', data: data.map(d => d.date), axisLine: { lineStyle: { color: '#C5D9BE' } } },
    yAxis: [
      { type: 'value', name: '订单数', axisLine: { show: false }, splitLine: { lineStyle: { color: '#EFF4ED' } } },
      { type: 'value', name: '营收(元)', axisLine: { show: false }, splitLine: { show: false } }
    ],
    series: [
      { name: '订单数', type: 'line', smooth: true, areaStyle: { opacity: 0.2 }, data: data.map(d => d.orderCount), itemStyle: { color: '#5B8C5A' }, lineStyle: { width: 3 } },
      { name: '营收(元)', type: 'bar', yAxisIndex: 1, data: data.map(d => d.revenue), itemStyle: { color: '#B08D4F', borderRadius: [4,4,0,0] } }
    ]
  })
}

function renderHot(data) {
  if (!hotRef.value) return
  hotChart?.dispose()
  hotChart = echarts.init(hotRef.value)
  hotChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 100, right: 40, top: 20, bottom: 30 },
    xAxis: { type: 'value', splitLine: { lineStyle: { color: '#EFF4ED' } } },
    yAxis: { type: 'category', data: data.map(d => d.campName).reverse(), axisLine: { lineStyle: { color: '#C5D9BE' } } },
    series: [{
      name: '预约数', type: 'bar', data: data.map(d => d.orderCount).reverse(),
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: '#9BBE94' },
          { offset: 1, color: '#5B8C5A' }
        ]),
        borderRadius: [0,4,4,0]
      },
      barWidth: 18
    }]
  })
}

function resize() { dailyChart?.resize(); hotChart?.resize() }

onMounted(() => { loadAll(); window.addEventListener('resize', resize) })
onBeforeUnmount(() => {
  window.removeEventListener('resize', resize)
  dailyChart?.dispose(); hotChart?.dispose()
})
</script>

<style scoped>
.page-title { margin: 0 0 24px; color: #2F3E2E; font-size: 22px; font-weight: 700; }

/* 统计卡 */
.stat-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 20px; margin-bottom: 24px; }
.stat-card {
  background: #fff; border-radius: 12px; padding: 20px 24px;
  display: flex; align-items: center; gap: 16px;
  box-shadow: 0 2px 12px rgba(47,62,46,0.06); border: 1px solid #EFF4ED;
  transition: all .3s;
}
.stat-card:hover { transform: translateY(-2px); box-shadow: 0 6px 20px rgba(91,140,90,0.12); }
.stat-icon {
  width: 56px; height: 56px; border-radius: 12px;
  display: flex; align-items: center; justify-content: center;
  color: #fff;
}
.stat-green .stat-icon { background: linear-gradient(135deg, #5B8C5A, #7FA87A); }
.stat-orange .stat-icon { background: linear-gradient(135deg, #B08D4F, #F2D9A8); }
.stat-blue .stat-icon { background: linear-gradient(135deg, #4C7C93, #8EA8B8); }
.stat-wood .stat-icon { background: linear-gradient(135deg, #2F3E2E, #5B8C5A); }
.stat-label { color: #6B7A66; font-size: 13px; margin-bottom: 6px; }
.stat-value { color: #2F3E2E; font-size: 28px; font-weight: 800; }

/* 图表 */
.chart-row { display: grid; grid-template-columns: 1.5fr 1fr; gap: 20px; margin-bottom: 24px; }
.chart-card { border-radius: 12px; border: 1px solid #EFF4ED; }
.card-head { font-weight: 600; color: #2F3E2E; font-size: 15px; }
.chart-box { height: 320px; }

/* 待办 */
.todo-card { border-radius: 12px; border: 1px solid #EFF4ED; }
.todo-list { display: grid; grid-template-columns: repeat(3, 1fr); gap: 16px; }
.todo-item {
  display: flex; align-items: center; gap: 12px; padding: 16px;
  background: #F7F5F0; border-radius: 10px; cursor: pointer; transition: all .2s;
  border: 1px solid transparent;
}
.todo-item:hover { background: #EFF4ED; border-color: #9BBE94; }
.todo-icon { width: 40px; height: 40px; border-radius: 8px; display: flex; align-items: center; justify-content: center; font-size: 20px; }
.todo-icon-warn { background: #F2D9A8; }
.todo-icon-info { background: #EAF1F5; }
.todo-icon-danger { background: #E8D4CE; }
.todo-info { flex: 1; }
.todo-title { color: #2F3E2E; font-weight: 600; font-size: 14px; margin-bottom: 2px; }
.todo-sub { color: #6B7A66; font-size: 12px; }
.todo-badge :deep(.el-badge__content) { background: #C0563F; }

@media (max-width: 1200px) {
  .stat-grid { grid-template-columns: repeat(2, 1fr); }
  .chart-row { grid-template-columns: 1fr; }
  .todo-list { grid-template-columns: 1fr; }
}
</style>
