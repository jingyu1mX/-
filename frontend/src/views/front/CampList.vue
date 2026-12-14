<template>
  <div class="camp-list container">
    <!-- 顶部搜索 -->
    <div class="search-bar">
      <el-input
        v-model="keyword"
        placeholder="搜索营地名称 / 地址"
        clearable
        size="large"
        class="search-input"
        @keyup.enter="loadList"
      >
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-button type="primary" size="large" @click="loadList">搜索</el-button>
    </div>

    <div class="body">
      <!-- 左侧筛选 -->
      <aside class="side">
        <div class="side-block">
          <h4>营地分类</h4>
          <ul class="cat-list">
            <li :class="{ active: categoryId === null }" @click="selectCategory(null)">
              <span class="cat-dot" style="background: #EFF4ED; color: #5B8C5A">🏕</span>全部营地
            </li>
            <li
              v-for="c in categories"
              :key="c.id"
              :class="{ active: categoryId === c.id }"
              @click="selectCategory(c.id)"
            >
              <span class="cat-dot" :style="catStyle(c.id)">{{ catIcon(c.id) }}</span>{{ c.name }}
            </li>
          </ul>
        </div>

        <div class="side-block">
          <h4>所在地区</h4>
          <div class="region-tags">
            <span :class="['tag', region === '' ? 'on' : '']" @click="selectRegion('')">全部</span>
            <span
              v-for="r in regions"
              :key="r"
              :class="['tag', region === r ? 'on' : '']"
              @click="selectRegion(r)"
            >{{ r }}</span>
          </div>
        </div>
      </aside>

      <!-- 右侧列表 -->
      <section class="result" v-loading="loading">
        <div class="result-head">
          <span>共 <b>{{ total }}</b> 个营地</span>
          <span class="muted">按热度排序</span>
        </div>

        <div v-if="list.length === 0 && !loading" class="empty">
          <div class="empty-icon">🏕</div>
          <p>暂无符合条件的营地</p>
        </div>

        <div class="grid">
          <div v-for="c in list" :key="c.id" class="card" @click="goDetail(c.id)">
            <div class="cover-wrap">
              <img :src="c.coverImage" class="cover" />
              <span v-if="c.categoryName" class="cat-badge">{{ c.categoryName }}</span>
            </div>
            <div class="info">
              <h3>{{ c.name }}</h3>
              <p class="region"><el-icon><Location /></el-icon>{{ c.region }} · {{ c.address }}</p>
              <div class="rating">
                <el-rate :model-value="Number(c.avgRating) || 0" disabled size="small" />
                <span class="score">{{ Number(c.avgRating) ? Number(c.avgRating).toFixed(1) : '暂无' }}</span>
                <span class="muted">{{ c.commentCount || 0 }} 条评论</span>
                <span class="muted">❤ {{ c.favoriteCount || 0 }}</span>
              </div>
              <div class="card-foot">
                <div class="price">¥{{ c.price }}<span>/晚</span></div>
                <el-button type="primary" round size="small">查看详情</el-button>
              </div>
            </div>
          </div>
        </div>

        <div class="pager" v-if="total > pageSize">
          <el-pagination
            background
            layout="prev, pager, next"
            :total="total"
            :page-size="pageSize"
            v-model:current-page="page"
            @current-change="loadList"
          />
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getCampList, getRegions, getCategories } from '../../api/camp'

const route = useRoute()
const router = useRouter()
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = 9
const loading = ref(false)
const keyword = ref('')
const region = ref('')
const categoryId = ref(route.query.categoryId ? Number(route.query.categoryId) : null)
const regions = ref([])
const categories = ref([])

const catBgs = [
  { bg: '#EFF4ED', color: '#5B8C5A', icon: '⛺' },
  { bg: '#EAF1F5', color: '#4C7C93', icon: '🏞' },
  { bg: '#F7F5F0', color: '#B08D4F', icon: '🌲' },
  { bg: '#F2D9A8', color: '#B08D4F', icon: '🔥' },
  { bg: '#E2EBDC', color: '#7FA87A', icon: '🌿' }
]
function catStyle(id) {
  const c = catBgs[(id - 1) % catBgs.length]
  return { backgroundColor: c.bg, color: c.color }
}
function catIcon(id) {
  return catBgs[(id - 1) % catBgs.length].icon
}

async function loadList() {
  loading.value = true
  try {
    const res = await getCampList({
      page: page.value,
      pageSize,
      keyword: keyword.value,
      region: region.value,
      categoryId: categoryId.value
    })
    list.value = res.data.rows || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function selectCategory(id) {
  categoryId.value = id
  page.value = 1
  loadList()
}
function selectRegion(r) {
  region.value = r
  page.value = 1
  loadList()
}
function goDetail(id) {
  router.push(`/camp/detail/${id}`)
}

onMounted(async () => {
  const [r, c] = await Promise.all([getRegions(), getCategories()])
  regions.value = r.data || []
  categories.value = c.data || []
  loadList()
})
</script>

<style scoped>
.camp-list { padding: 28px 20px 60px; }

.search-bar { display: flex; gap: 12px; max-width: 680px; margin: 0 auto 28px; }
.search-input { flex: 1; }

.body { display: flex; gap: 24px; align-items: flex-start; }

/* 左侧筛选 */
.side { width: 240px; flex-shrink: 0; position: sticky; top: 84px; }
.side-block { background: #fff; border-radius: 12px; padding: 18px; margin-bottom: 16px; border: 1px solid #EFF4ED; }
.side-block h4 { margin: 0 0 14px; color: #2F3E2E; font-size: 15px; font-weight: 700; }
.cat-list { list-style: none; margin: 0; padding: 0; }
.cat-list li {
  display: flex; align-items: center; gap: 10px;
  padding: 8px 10px; border-radius: 8px; cursor: pointer;
  color: #4A5446; font-size: 14px; transition: all .2s;
}
.cat-list li:hover { background: #F7F5F0; }
.cat-list li.active { background: #EFF4ED; color: #5B8C5A; font-weight: 600; }
.cat-dot { width: 28px; height: 28px; border-radius: 8px; display: flex; align-items: center; justify-content: center; font-size: 15px; }
.region-tags { display: flex; flex-wrap: wrap; gap: 8px; }
.region-tags .tag {
  padding: 4px 12px; border-radius: 14px; font-size: 13px; cursor: pointer;
  background: #F7F5F0; color: #6B7A66; transition: all .2s;
}
.region-tags .tag:hover { background: #EFF4ED; color: #5B8C5A; }
.region-tags .tag.on { background: #5B8C5A; color: #fff; }

/* 右侧列表 */
.result { flex: 1; min-width: 0; }
.result-head { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; color: #6B7A66; font-size: 14px; }
.result-head b { color: #5B8C5A; }
.muted { color: #9AA899; font-size: 13px; }

.grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 20px; }
.card {
  background: #fff; border-radius: 14px; overflow: hidden; cursor: pointer;
  transition: all .3s; border: 1px solid #EFF4ED;
  box-shadow: 0 2px 10px rgba(47,62,46,0.06);
}
.card:hover { transform: translateY(-4px); box-shadow: 0 10px 26px rgba(91,140,90,0.16); }
.cover-wrap { position: relative; }
.cover { width: 100%; height: 190px; object-fit: cover; display: block; }
.cat-badge {
  position: absolute; left: 12px; top: 12px;
  background: rgba(47,62,46,0.75); color: #fff;
  padding: 3px 10px; border-radius: 12px; font-size: 12px;
}
.info { padding: 16px; }
.info h3 { margin: 0 0 8px; color: #2F3E2E; font-size: 17px; font-weight: 700; }
.region { display: flex; align-items: center; gap: 4px; color: #6B7A66; font-size: 13px; margin: 0 0 10px; }
.rating { display: flex; align-items: center; gap: 8px; margin-bottom: 12px; }
.score { color: #B08D4F; font-weight: 700; font-size: 14px; }
.card-foot { display: flex; align-items: center; justify-content: space-between; }
.price { color: #C0563F; font-size: 22px; font-weight: 800; }
.price span { font-size: 12px; color: #9AA899; font-weight: 400; }

.empty { text-align: center; padding: 80px 0; color: #9AA899; }
.empty-icon { font-size: 44px; margin-bottom: 12px; }
.pager { margin-top: 32px; text-align: center; }

@media (max-width: 1100px) {
  .grid { grid-template-columns: repeat(2, 1fr); }
  .side { width: 200px; }
}
@media (max-width: 820px) {
  .body { flex-direction: column; }
  .side { position: static; width: 100%; display: flex; gap: 12px; }
  .side-block { flex: 1; }
  .grid { grid-template-columns: 1fr; }
}
</style>
