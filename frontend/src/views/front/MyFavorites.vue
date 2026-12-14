<template>
  <div class="favorites container">
    <div class="page-head">
      <h1>我的收藏</h1>
      <p>收藏的营地都在这里，随时回来继续你的露营计划</p>
    </div>

    <div v-loading="loading" class="content">
      <div v-if="!loading && list.length === 0" class="empty">
        <div class="empty-icon">💚</div>
        <p>还没有收藏任何营地</p>
        <el-button type="primary" round @click="router.push('/camp/list')">去逛逛营地</el-button>
      </div>

      <div class="grid">
        <div v-for="item in list" :key="item.favoriteId" class="card">
          <div class="cover-wrap" @click="goDetail(item.camp.id)">
            <img :src="item.camp.coverImage" class="cover" />
            <span class="cat-badge">{{ item.camp.categoryName }}</span>
          </div>
          <div class="info">
            <h3 @click="goDetail(item.camp.id)">{{ item.camp.name }}</h3>
            <p class="region"><el-icon><Location /></el-icon>{{ item.camp.region }} · {{ item.camp.address }}</p>
            <div class="rating">
              <el-rate :model-value="Number(item.camp.avgRating) || 0" disabled size="small" />
              <span class="muted">{{ item.camp.commentCount || 0 }} 条评论</span>
            </div>
            <div class="card-foot">
              <div class="price">¥{{ item.camp.price }}<span>/晚</span></div>
              <el-button type="danger" plain round size="small" @click="remove(item)">取消收藏</el-button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { myFavorites, toggleFavorite } from '../../api/favorite'

const router = useRouter()
const list = ref([])
const loading = ref(true)

async function load() {
  loading.value = true
  try {
    const res = await myFavorites()
    list.value = res.data || []
  } finally {
    loading.value = false
  }
}

function goDetail(id) {
  router.push(`/camp/detail/${id}`)
}

async function remove(item) {
  await ElMessageBox.confirm(`确定取消收藏「${item.camp.name}」吗？`, '提示', { type: 'warning' })
  await toggleFavorite(item.camp.id)
  list.value = list.value.filter(f => f.favoriteId !== item.favoriteId)
  ElMessage.success('已取消收藏')
}

onMounted(load)
</script>

<style scoped>
.favorites { padding: 32px 20px 60px; }
.page-head { text-align: center; margin-bottom: 28px; }
.page-head h1 { margin: 0 0 8px; color: #2F3E2E; font-size: 26px; font-weight: 800; }
.page-head p { margin: 0; color: #6B7A66; font-size: 14px; }

.empty { text-align: center; padding: 60px 0; color: #9AA899; }
.empty-icon { font-size: 48px; margin-bottom: 12px; }
.empty p { margin: 0 0 18px; }

.grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 20px; }
.card { background: #fff; border-radius: 14px; overflow: hidden; border: 1px solid #EFF4ED; box-shadow: 0 2px 10px rgba(47,62,46,0.06); transition: all .3s; }
.card:hover { transform: translateY(-4px); box-shadow: 0 10px 26px rgba(91,140,90,0.16); }
.cover-wrap { position: relative; cursor: pointer; }
.cover { width: 100%; height: 190px; object-fit: cover; display: block; }
.cat-badge { position: absolute; left: 12px; top: 12px; background: rgba(47,62,46,0.75); color: #fff; padding: 3px 10px; border-radius: 12px; font-size: 12px; }
.info { padding: 16px; }
.info h3 { margin: 0 0 8px; color: #2F3E2E; font-size: 17px; font-weight: 700; cursor: pointer; }
.info h3:hover { color: #5B8C5A; }
.region { display: flex; align-items: center; gap: 4px; color: #6B7A66; font-size: 13px; margin: 0 0 10px; }
.rating { display: flex; align-items: center; gap: 8px; margin-bottom: 12px; }
.muted { color: #9AA899; font-size: 13px; }
.card-foot { display: flex; align-items: center; justify-content: space-between; }
.price { color: #C0563F; font-size: 22px; font-weight: 800; }
.price span { font-size: 12px; color: #9AA899; font-weight: 400; }

@media (max-width: 1100px) { .grid { grid-template-columns: repeat(2, 1fr); } }
@media (max-width: 720px) { .grid { grid-template-columns: 1fr; } }
</style>
