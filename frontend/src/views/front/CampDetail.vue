<template>
  <div class="camp-detail" v-loading="loading">
    <template v-if="camp">
      <div class="container">
        <!-- 多图展示 -->
        <el-carousel height="440px" class="cover-carousel">
          <el-carousel-item v-for="(img, i) in images" :key="i">
            <img :src="img" class="cover-img" />
          </el-carousel-item>
        </el-carousel>

        <div class="detail-body">
          <div class="left">
            <!-- 标题区 -->
            <div class="title-row">
              <div>
                <h1>{{ camp.name }}</h1>
                <p class="meta">
                  <el-icon><Location /></el-icon>{{ camp.region }} · {{ camp.categoryName }} · {{ camp.address }}
                </p>
                <div class="stat-row">
                  <span class="score-box">★ {{ Number(camp.avgRating) ? Number(camp.avgRating).toFixed(1) : '暂无评分' }}</span>
                  <span class="stat"><el-icon><ChatDotRound /></el-icon>{{ camp.commentCount || 0 }} 条评论</span>
                  <span class="stat"><el-icon><Star /></el-icon>{{ camp.favoriteCount || 0 }} 人收藏</span>
                  <span class="stat"><el-icon><View /></el-icon>{{ camp.views || 0 }} 次浏览</span>
                </div>
              </div>
              <div class="title-actions">
                <div class="price-tag">¥{{ camp.price }}<span>/晚</span></div>
                <el-button :type="isFav ? 'warning' : 'primary'" round @click="handleFavorite">
                  <el-icon><StarFilled v-if="isFav" /><Star v-else /></el-icon>
                  {{ isFav ? '已收藏' : '收藏营地' }}
                </el-button>
              </div>
            </div>

            <el-divider />
            <h3>营地介绍</h3>
            <p class="content">{{ camp.intro }}</p>

            <h3>配套设施</h3>
            <div class="facilities">
              <span v-for="(f, i) in facilities" :key="i" class="facility">✓ {{ f }}</span>
            </div>

            <h3>注意事项</h3>
            <p class="content">{{ camp.notices }}</p>

            <h3>价格说明</h3>
            <p class="content">{{ camp.priceDesc }}</p>

            <!-- 营地物资租借 -->
            <h3>营地物资租借</h3>
            <div v-if="items.length" class="rental-grid">
              <div v-for="it in items" :key="it.id" class="rental-card">
                <img v-if="it.image" :src="it.image" class="rental-img" />
                <div v-else class="rental-img rental-img-ph">🎒</div>
                <div class="rental-info">
                  <div class="rental-name">{{ it.name }}</div>
                  <div class="rental-desc">{{ it.description }}</div>
                  <div class="rental-foot">
                    <span class="rental-price">¥{{ it.price }}<i>/天</i></span>
                    <span class="rental-stock">库存 {{ it.stock }}</span>
                  </div>
                  <el-input-number v-model="itemQty[it.id]" :min="0" :max="it.stock" size="small" style="width: 100%" />
                </div>
              </div>
            </div>
            <p v-else class="rental-empty">该营地暂未提供可租借物品</p>

            <!-- 地图 -->
            <h3>营地位置</h3>
            <div id="bmap" class="bmap"></div>
          </div>

          <!-- 预约面板 -->
          <div class="right">
            <el-card shadow="never" class="book-card">
              <h3>在线预约</h3>
              <el-radio-group v-model="rentMode" size="small" class="mode-switch">
                <el-radio-button label="camp">营地 + 物品</el-radio-button>
                <el-radio-button label="item">仅租物品</el-radio-button>
              </el-radio-group>
              <p class="mode-tip">{{ rentMode === 'item' ? '只租装备不住宿，按天计费' : '住宿与装备一起预订' }}</p>
              <el-form :model="form" label-position="top" style="margin-top: 12px">
                <el-form-item :label="rentMode === 'item' ? '取用日期' : '入住日期'">
                  <el-date-picker
                    v-model="form.checkInDate"
                    type="date"
                    value-format="YYYY-MM-DD"
                    :placeholder="rentMode === 'item' ? '选择取用日期' : '选择入住日期'"
                    :disabled-date="disabledPast"
                    style="width: 100%"
                  />
                </el-form-item>
                <el-form-item :label="rentMode === 'item' ? '归还日期' : '离店日期'">
                  <el-date-picker
                    v-model="form.checkOutDate"
                    type="date"
                    value-format="YYYY-MM-DD"
                    :placeholder="rentMode === 'item' ? '选择归还日期' : '选择离店日期'"
                    :disabled-date="disabledCheckout"
                    style="width: 100%"
                  />
                </el-form-item>
                <el-form-item v-if="rentMode === 'camp'" label="人数">
                  <el-input-number v-model="form.personCount" :min="1" :max="20" style="width: 100%" />
                </el-form-item>
                <el-form-item label="联系人">
                  <el-input v-model="form.contactName" placeholder="联系人姓名" />
                </el-form-item>
                <el-form-item label="电话">
                  <el-input v-model="form.contactPhone" placeholder="联系电话" />
                </el-form-item>
                <el-form-item label="备注">
                  <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="选填" />
                </el-form-item>
                <div class="fee-row" v-if="rentMode === 'camp' && campFee > 0">
                  <span>营位费 × {{ daysCount }} 天 × {{ form.personCount }} 人</span>
                  <span>¥{{ campFee }}</span>
                </div>
                <div class="fee-row" v-if="rentalTotal > 0">
                  <span>物资租借 × {{ daysCount }} 天</span>
                  <span>¥{{ rentalTotal }}</span>
                </div>
                <div class="total-row">
                  <span>预计总价</span>
                  <b>¥{{ totalPrice }}</b>
                </div>
                <el-button type="primary" size="large" style="width: 100%" @click="submitOrder">
                  {{ rentMode === 'item' ? '立即租借' : '立即预约' }}
                </el-button>
              </el-form>
            </el-card>
          </div>
        </div>

        <!-- 评论区 -->
        <div class="comment-section">
          <div class="comment-head">
            <h3>用户评价 <span class="count">({{ comments.length }})</span></h3>
            <div class="avg-box" v-if="comments.length">
              <span class="avg-num">{{ (comments.reduce((s, c) => s + (c.rating || 0), 0) / comments.length).toFixed(1) }}</span>
              <el-rate :model-value="comments.reduce((s, c) => s + (c.rating || 0), 0) / comments.length" disabled size="small" />
            </div>
          </div>

          <!-- 发表评论 -->
          <div class="publish-box">
            <template v-if="userStore.token && userStore.role === 'user'">
              <div class="publish-rate">
                <span>我的评分</span>
                <el-rate v-model="newComment.rating" :max="5" />
              </div>
              <el-input
                v-model="newComment.content"
                type="textarea"
                :rows="3"
                maxlength="200"
                show-word-limit
                placeholder="分享你的露营体验，帮助更多露营爱好者…"
              />
              <div class="publish-foot">
                <el-button type="primary" round :loading="publishing" @click="submitComment">发表评价</el-button>
              </div>
            </template>
            <div v-else class="login-tip">
              登录后即可发表评价
              <el-button text type="primary" @click="router.push('/login')">去登录</el-button>
            </div>
          </div>

          <!-- 评论列表 -->
          <div class="comment-list">
            <div v-if="comments.length === 0" class="empty-comment">还没有评价，来做第一个分享的人吧 ☕</div>
            <div v-for="c in comments" :key="c.id" class="comment-item">
              <el-avatar :size="40" :src="c.userAvatar" style="background: #5B8C5A">
                {{ (c.userName || '匿').charAt(0) }}
              </el-avatar>
              <div class="comment-main">
                <div class="comment-top">
                  <span class="comment-user">{{ c.userName }}</span>
                  <el-rate :model-value="c.rating" disabled size="small" />
                  <span class="comment-time">{{ formatTime(c.createTime) }}</span>
                </div>
                <p class="comment-content">{{ c.content }}</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'
import { getCampDetail, getCampItems } from '../../api/camp'
import { createOrder } from '../../api/order'
import { toggleFavorite, checkFavorite } from '../../api/favorite'
import { listComments, publishComment } from '../../api/comment'
import { useUserStore } from '../../stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const camp = ref(null)
const loading = ref(true)
const isFav = ref(false)
const comments = ref([])
const publishing = ref(false)
const newComment = ref({ rating: 5, content: '' })
const items = ref([])
const itemQty = ref({})
/** camp = 营地+物品，item = 仅租物品 */
const rentMode = ref('camp')

const form = ref({ checkInDate: '', checkOutDate: '', personCount: 1, contactName: '', contactPhone: '', remark: '' })

const images = computed(() => {
  if (!camp.value) return []
  const arr = []
  if (camp.value.coverImage) arr.push(camp.value.coverImage)
  if (camp.value.images) arr.push(...camp.value.images.split(',').filter(Boolean))
  return arr.length ? arr : ['/images/camp1.jpg']
})

const facilities = computed(() => camp.value && camp.value.facilities ? camp.value.facilities.split(/[，,]/).filter(Boolean) : [])

const totalPrice = computed(() => {
  const itemPart = rentalTotal.value
  const campPart = rentMode.value === 'item' ? 0 : campFee.value
  return (campPart + itemPart).toFixed(2)
})

const daysCount = computed(() => {
  if (!form.value.checkInDate || !form.value.checkOutDate) return 0
  const inD = new Date(form.value.checkInDate)
  const outD = new Date(form.value.checkOutDate)
  const days = Math.ceil((outD - inD) / (1000 * 60 * 60 * 24))
  return days > 0 ? days : 0
})

const campFee = computed(() => {
  if (!camp.value || daysCount.value <= 0) return 0
  return camp.value.price * daysCount.value * form.value.personCount
})

const rentalTotal = computed(() => {
  if (daysCount.value <= 0) return 0
  let sum = 0
  items.value.forEach((it) => {
    const q = Number(itemQty.value[it.id] || 0)
    if (q > 0) sum += Number(it.price) * q * daysCount.value
  })
  return sum
})

function formatTime(v) {
  if (!v) return ''
  const d = new Date(v)
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${d.getFullYear()}-${m}-${day}`
}

async function loadCamp() {
  loading.value = true
  try {
    const res = await getCampDetail(route.params.id)
    camp.value = res.data
    nextTick(initMap)
  } finally {
    loading.value = false
  }
}

async function loadComments() {
  try {
    const res = await listComments(Number(route.params.id))
    comments.value = res.data || []
  } catch (e) {
    comments.value = []
  }
}

async function loadItems() {
  try {
    const res = await getCampItems(Number(route.params.id))
    items.value = res.data || []
    const map = {}
    items.value.forEach((it) => { map[it.id] = 0 })
    itemQty.value = map
  } catch (e) {
    items.value = []
  }
}

async function loadFavState() {
  if (!userStore.token) return
  try {
    const res = await checkFavorite(Number(route.params.id))
    isFav.value = !!(res.data && res.data.favorite)
  } catch (e) {
    isFav.value = false
  }
}

async function handleFavorite() {
  if (!userStore.token) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  const res = await toggleFavorite(Number(route.params.id))
  isFav.value = !!(res.data && res.data.favorite)
  if (camp.value) {
    camp.value.favoriteCount = Math.max((camp.value.favoriteCount || 0) + (isFav.value ? 1 : -1), 0)
  }
  ElMessage.success(isFav.value ? '已加入收藏' : '已取消收藏')
}

async function submitComment() {
  if (!newComment.value.content.trim()) {
    ElMessage.warning('请填写评价内容')
    return
  }
  publishing.value = true
  try {
    await publishComment({
      campId: Number(route.params.id),
      rating: newComment.value.rating,
      content: newComment.value.content.trim()
    })
    ElMessage.success('评价发表成功')
    newComment.value = { rating: 5, content: '' }
    await loadComments()
    const res = await getCampDetail(route.params.id)
    camp.value = res.data
  } finally {
    publishing.value = false
  }
}

let mapInstance = null

// WGS84(GPS) 坐标转 GCJ-02(高德/腾讯) 坐标，保证在高德瓦片上标记位置准确
function wgs84ToGcj02(lng, lat) {
  const outOfChina = lng < 72.004 || lng > 137.8347 || lat < 0.8293 || lat > 55.8271
  if (outOfChina) return [lng, lat]
  const PI = Math.PI
  const A = 6378245.0
  const EE = 0.00669342162296594323
  const transformLat = (x, y) => {
    let r = -100 + 2 * x + 3 * y + 0.2 * y * y + 0.1 * x * y + 0.2 * Math.sqrt(Math.abs(x))
    r += (20 * Math.sin(6 * x * PI) + 20 * Math.sin(2 * x * PI)) * 2 / 3
    r += (20 * Math.sin(y * PI) + 40 * Math.sin(y / 3 * PI)) * 2 / 3
    r += (160 * Math.sin(y / 12 * PI) + 320 * Math.sin(y * PI / 30)) * 2 / 3
    return r
  }
  const transformLng = (x, y) => {
    let r = 300 + x + 2 * y + 0.1 * x * x + 0.1 * x * y + 0.1 * Math.sqrt(Math.abs(x))
    r += (20 * Math.sin(6 * x * PI) + 20 * Math.sin(2 * x * PI)) * 2 / 3
    r += (20 * Math.sin(x * PI) + 40 * Math.sin(x / 3 * PI)) * 2 / 3
    r += (150 * Math.sin(x / 12 * PI) + 300 * Math.sin(x / 30 * PI)) * 2 / 3
    return r
  }
  let dLat = transformLat(lng - 105, lat - 35)
  let dLng = transformLng(lng - 105, lat - 35)
  const radLat = lat / 180 * PI
  let magic = Math.sin(radLat)
  magic = 1 - EE * magic * magic
  const sqrtMagic = Math.sqrt(magic)
  dLat = dLat * 180 / (A * (1 - EE) / (magic * sqrtMagic) * PI)
  dLng = dLng * 180 / (A / sqrtMagic * Math.cos(radLat) * PI)
  return [lng + dLng, lat + dLat]
}

function initMap() {
  if (!camp.value || mapInstance) return
  const lng = parseFloat(camp.value.longitude)
  const lat = parseFloat(camp.value.latitude)
  if (!lng || !lat) return
  const [gLng, gLat] = wgs84ToGcj02(lng, lat)
  const map = L.map('bmap', { scrollWheelZoom: true }).setView([gLat, gLng], 13)
  mapInstance = map
  L.tileLayer('https://webrd0{s}.is.autonavi.com/appmaptile?lang=zh_cn&size=1&scale=1&style=8&x={x}&y={y}&z={z}', {
    subdomains: ['1', '2', '3', '4'],
    maxZoom: 18,
    attribution: '© 高德地图'
  }).addTo(map)
  const icon = L.divIcon({
    className: 'camp-map-marker',
    html: '<span>📍</span>',
    iconSize: [32, 32],
    iconAnchor: [16, 30],
    popupAnchor: [0, -28]
  })
  const marker = L.marker([gLat, gLng], { icon }).addTo(map)
  marker.bindPopup('<b>' + camp.value.name + '</b><br/>' + camp.value.address)
  setTimeout(() => map.invalidateSize(), 100)
}

/** 今天 0 点，用于禁选过去日期 */
function startOfToday() {
  const d = new Date()
  d.setHours(0, 0, 0, 0)
  return d
}

/** 入住/取用日期：不允许早于今天 */
function disabledPast(time) {
  return time.getTime() < startOfToday().getTime()
}

/** 离店/归还日期：必须晚于入住/取用日期 */
function disabledCheckout(time) {
  const base = form.value.checkInDate ? new Date(form.value.checkInDate) : startOfToday()
  const dayStart = new Date(base.getFullYear(), base.getMonth(), base.getDate())
  return time.getTime() <= dayStart.getTime()
}

// 入住日期变化后，若离店日期不再合法则清空
watch(() => form.value.checkInDate, (val) => {
  if (val && form.value.checkOutDate && new Date(form.value.checkOutDate) <= new Date(val)) {
    form.value.checkOutDate = ''
  }
})

async function submitOrder() {
  if (!userStore.token) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  if (!form.value.checkInDate || !form.value.checkOutDate) {
    ElMessage.warning(rentMode.value === 'item' ? '请选择取用与归还日期' : '请选择入住与离店日期')
    return
  }
  if (new Date(form.value.checkInDate) < startOfToday()) {
    ElMessage.warning('不能选择过去的日期')
    return
  }
  if (new Date(form.value.checkOutDate) <= new Date(form.value.checkInDate)) {
    ElMessage.warning(rentMode.value === 'item' ? '归还日期需晚于取用日期' : '离店日期需晚于入住日期')
    return
  }
  const rentItems = Object.entries(itemQty.value)
    .filter(([, q]) => Number(q) > 0)
    .map(([id, q]) => ({ itemId: Number(id), quantity: Number(q) }))
  if (rentMode.value === 'item' && rentItems.length === 0) {
    ElMessage.warning('请至少选择一件租借物品')
    return
  }
  if (!form.value.contactName || !form.value.contactPhone) {
    ElMessage.warning('请填写联系人与电话')
    return
  }
  await ElMessageBox.confirm(`确认下单，预计支付 ¥${totalPrice.value}？`, '提示', { type: 'warning' })
  await createOrder({
    ...form.value,
    campId: Number(route.params.id),
    orderType: rentMode.value === 'item' ? '物品租借' : '营地预约',
    items: rentItems
  })
  ElMessage.success(rentMode.value === 'item' ? '租借下单成功，请尽快完成支付' : '下单成功，请尽快完成支付')
  router.push('/my/orders?status=待支付')
}

onMounted(() => {
  loadCamp()
  loadComments()
  loadItems()
  loadFavState()
})
</script>

<style scoped>
.camp-detail { padding: 24px 0 60px; }
.cover-carousel { border-radius: 14px; overflow: hidden; }
.cover-img { width: 100%; height: 440px; object-fit: cover; }

.detail-body { display: flex; gap: 24px; margin-top: 24px; align-items: flex-start; }
.left { flex: 1; min-width: 0; }
.right { width: 360px; flex-shrink: 0; position: sticky; top: 84px; }

.title-row { display: flex; justify-content: space-between; align-items: flex-start; gap: 20px; }
.left h1 { margin: 0 0 8px; color: #2F3E2E; font-size: 28px; font-weight: 800; }
.meta { color: #6B7A66; display: flex; align-items: center; gap: 4px; font-size: 14px; margin: 0 0 12px; }
.stat-row { display: flex; align-items: center; flex-wrap: wrap; gap: 16px; }
.score-box { background: #F2D9A8; color: #B08D4F; font-weight: 700; padding: 3px 12px; border-radius: 12px; font-size: 14px; }
.stat { display: flex; align-items: center; gap: 4px; color: #6B7A66; font-size: 13px; }
.title-actions { display: flex; flex-direction: column; align-items: flex-end; gap: 10px; }
.price-tag { color: #C0563F; font-size: 30px; font-weight: 800; }
.price-tag span { font-size: 14px; color: #9AA899; font-weight: 400; }

.left h3 { margin: 24px 0 12px; color: #2F3E2E; font-size: 17px; font-weight: 700; }
.content { color: #5A6558; line-height: 1.9; white-space: pre-wrap; margin: 0; }
.facilities { display: flex; flex-wrap: wrap; gap: 8px; }
.facility { background: #EFF4ED; color: #5B8C5A; padding: 5px 14px; border-radius: 14px; font-size: 13px; }
.bmap { width: 100%; height: 320px; border-radius: 12px; overflow: hidden; z-index: 1; }

/* 物资租借 */
.rental-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(180px, 1fr)); gap: 14px; }
.rental-card { border: 1px solid #EFF4ED; border-radius: 12px; overflow: hidden; background: #fff; }
.rental-img { width: 100%; height: 110px; object-fit: cover; display: block; }
.rental-img-ph { display: flex; align-items: center; justify-content: center; font-size: 34px; background: #F4F8F3; }
.rental-info { padding: 10px 12px 12px; }
.rental-name { color: #2F3E2E; font-weight: 700; font-size: 15px; margin-bottom: 4px; }
.rental-desc { color: #8A9587; font-size: 12px; line-height: 1.6; min-height: 34px; margin-bottom: 8px; }
.rental-foot { display: flex; align-items: baseline; justify-content: space-between; margin-bottom: 8px; }
.rental-price { color: #C0563F; font-size: 18px; font-weight: 800; }
.rental-price i { font-style: normal; font-size: 12px; color: #9AA899; font-weight: 400; }
.rental-stock { color: #9AA899; font-size: 12px; }
.rental-empty { color: #9AA899; font-size: 14px; }

.book-card .fee-row { display: flex; justify-content: space-between; align-items: center; color: #6B7A66; font-size: 13px; padding: 3px 0; }

.book-card { border-radius: 14px; border: 1px solid #EFF4ED; }
.book-card h3 { margin: 0; color: #2F3E2E; font-size: 17px; }
.mode-switch { margin-top: 12px; width: 100%; }
.mode-tip { margin: 6px 0 0; color: #9AA899; font-size: 12px; }
.total-row { display: flex; justify-content: space-between; align-items: center; padding: 10px 0 14px; color: #6B7A66; font-size: 14px; }
.total-row b { color: #C0563F; font-size: 24px; }

/* 评论区 */
.comment-section { margin-top: 40px; background: #fff; border-radius: 14px; border: 1px solid #EFF4ED; padding: 24px; }
.comment-head { display: flex; align-items: center; justify-content: space-between; margin-bottom: 18px; }
.comment-head h3 { margin: 0; color: #2F3E2E; font-size: 18px; }
.comment-head .count { color: #9AA899; font-size: 14px; font-weight: 400; }
.avg-box { display: flex; align-items: center; gap: 10px; }
.avg-num { color: #B08D4F; font-size: 26px; font-weight: 800; }

.publish-box { background: #F7F5F0; border-radius: 12px; padding: 16px; margin-bottom: 24px; }
.publish-rate { display: flex; align-items: center; gap: 12px; margin-bottom: 12px; color: #6B7A66; font-size: 14px; }
.publish-foot { margin-top: 12px; text-align: right; }
.login-tip { text-align: center; color: #6B7A66; font-size: 14px; }

.comment-list { display: flex; flex-direction: column; gap: 18px; }
.empty-comment { text-align: center; color: #9AA899; padding: 32px 0; }
.comment-item { display: flex; gap: 14px; padding-bottom: 18px; border-bottom: 1px solid #F2F0EA; }
.comment-item:last-child { border-bottom: none; padding-bottom: 0; }
.comment-main { flex: 1; }
.comment-top { display: flex; align-items: center; gap: 10px; margin-bottom: 8px; flex-wrap: wrap; }
.comment-user { color: #2F3E2E; font-weight: 600; font-size: 14px; }
.comment-time { color: #9AA899; font-size: 12px; margin-left: auto; }
.comment-content { color: #5A6558; font-size: 14px; line-height: 1.8; margin: 0; }

.camp-map-marker { font-size: 28px; line-height: 32px; text-align: center; }

@media (max-width: 900px) {
  .detail-body { flex-direction: column; }
  .right { width: 100%; position: static; }
  .title-row { flex-direction: column; }
  .title-actions { align-items: flex-start; }
}
</style>
