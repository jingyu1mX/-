<template>
  <div class="home">
    <!-- ====== Banner 主视觉（露营风深色底） ====== -->
    <section class="camp-hero">
      <div class="hero-inner">
        <div class="hero-content">
          <span class="hero-badge">🏕 限时特惠</span>
          <h1 class="hero-title">
            逃离喧嚣，<br/>
            回归<span class="text-green">自然</span>的怀抱
          </h1>
          <p class="hero-desc">精选全国 200+ 精品露营地，星空帐篷、篝火烧烤、山野徒步，开启你的治愈之旅</p>
          <div class="hero-actions">
            <button class="btn btn-primary" @click="$router.push('/camp/list')">立即预订</button>
            <button class="btn btn-outline" @click="scrollTo('category-section')">浏览分类</button>
          </div>
        </div>

        <!-- 数据指标 -->
        <div class="hero-stats">
          <div class="stat-item"><strong>200+</strong><span>精选营地</span></div>
          <div class="stat-item"><strong>50k+</strong><span>满意旅客</span></div>
          <div class="stat-item"><strong>98%</strong><span>好评率</span></div>
          <div class="stat-item"><strong>24/7</strong><span>贴心服务</span></div>
        </div>
      </div>
    </section>

    <div class="container">
      <!-- ====== 分类快捷入口 ====== -->
      <section id="category-section" class="block">
        <div class="block-head">
          <h2>精选露营类型</h2>
          <span class="head-sub">找到最适合你的露营方式</span>
        </div>
        <div class="category-grid">
          <div v-for="c in categories" :key="c.id" class="category-card" @click="goCategory(c.id)">
            <div class="category-icon" :style="{ background: categoryBg(c.id) }">
              <span>{{ c.icon || '🏕' }}</span>
            </div>
            <div class="category-name">{{ c.name }}</div>
          </div>
        </div>
      </section>

      <!-- ====== 轮播图（Banner） ====== -->
      <section class="block banner-block">
        <el-carousel height="320px" indicator-position="outside">
          <el-carousel-item v-for="b in banners" :key="b.id">
            <div class="banner-item" @click="goCampList">
              <img :src="b.image" class="banner-img" />
              <div class="banner-overlay">
                <h3>{{ b.title }}</h3>
              </div>
            </div>
          </el-carousel-item>
        </el-carousel>
      </section>

      <!-- ====== 平台公告 ====== -->
      <section class="block">
        <div class="block-head">
          <h2>📢 平台公告</h2>
          <router-link to="/notice" class="more">更多 ></router-link>
        </div>
        <el-card class="camp-card" shadow="never">
          <ul class="notice-list">
            <li v-for="n in notices" :key="n.id" @click="$router.push('/notice')">
              <span class="notice-dot" />
              <span class="notice-title">{{ n.title }}</span>
              <span class="notice-time">{{ formatDate(n.createTime) }}</span>
            </li>
          </ul>
        </el-card>
      </section>

      <!-- ====== 热门营地推荐 ====== -->
      <section class="block">
        <div class="block-head">
          <h2>🔥 热门营地推荐</h2>
          <router-link to="/camp/list" class="more">查看全部 ></router-link>
        </div>
        <div class="camp-grid">
          <div v-for="c in hotCamps" :key="c.id" class="camp-card camp-card-new" @click="goDetail(c.id)">
            <div class="camp-cover-wrap">
              <img :src="c.coverImage" class="camp-cover" />
              <span class="camp-tag">{{ c.categoryName }}</span>
            </div>
            <div class="camp-info">
              <h3 class="camp-name">{{ c.name }}</h3>
              <p class="camp-meta">
                <el-icon><Location /></el-icon>{{ c.region }}
                <template v-if="c.avgRating">· ⭐ {{ c.avgRating }}</template>
              </p>
              <div class="camp-footer">
                <div class="camp-price">¥<strong>{{ c.price }}</strong><span>/晚</span></div>
                <div class="camp-meta-sm">
                  <template v-if="c.favoriteCount">💚 {{ c.favoriteCount }}</template>
                  <template v-if="c.views">👁 {{ c.views }}</template>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Location } from '@element-plus/icons-vue'
import { getBannerList, getNoticeList, getCategories, getHotCamps } from '../../api/camp'

const router = useRouter()
const banners = ref([])
const notices = ref([])
const categories = ref([])
const hotCamps = ref([])

const categoryBgs = [
  { bg: '#EFF4ED', color: '#5B8C5A' },
  { bg: '#EAF1F5', color: '#4C7C93' },
  { bg: '#F7F5F0', color: '#B08D4F' },
  { bg: '#F2D9A8', color: '#B08D4F' },
  { bg: '#E2EBDC', color: '#7FA87A' }
]
function categoryBg(id) {
  const c = categoryBgs[(id - 1) % categoryBgs.length]
  return { backgroundColor: c.bg, color: c.color }
}

function formatDate(t) { return t ? t.substring(0, 10) : '' }
function scrollTo(id) { document.getElementById(id)?.scrollIntoView({ behavior: 'smooth' }) }
function goCampList() { router.push('/camp/list') }
function goDetail(id) { router.push(`/camp/detail/${id}`) }
function goCategory(id) { router.push(`/camp/list?categoryId=${id}`) }

onMounted(async () => {
  try {
    const [b, n, c, h] = await Promise.all([
      getBannerList(),
      getNoticeList('公告'),
      getCategories(),
      getHotCamps(6)
    ])
    banners.value = b.data || []
    notices.value = (n.data || []).slice(0, 5)
    categories.value = c.data || []
    hotCamps.value = h.data || []
  } catch (e) {
    console.error('首页加载失败', e)
  }
})
</script>

<style scoped>
.container { max-width: 1280px; margin: 0 auto; padding: 0 20px; }
.block { margin: 48px 0; }
.block-head { display: flex; align-items: baseline; gap: 12px; margin-bottom: 20px; }
.block-head h2 { color: var(--camp-text-primary); font-size: 22px; font-weight: 700; margin: 0; }
.head-sub { color: var(--camp-text-secondary); font-size: 14px; }
.more { color: var(--el-color-primary); font-size: 14px; margin-left: auto; }

/* Hero Banner */
.camp-hero {
  background: linear-gradient(135deg, #2F3E2E 0%, #4C7C93 50%, #5B8C5A 100%);
  padding: 72px 0 80px;
  position: relative;
  overflow: hidden;
}
.camp-hero::before {
  content: '';
  position: absolute; inset: 0;
  background-image:
    radial-gradient(circle at 20% 30%, rgba(255,255,255,0.08) 0%, transparent 40%),
    radial-gradient(circle at 80% 70%, rgba(255,255,255,0.05) 0%, transparent 40%);
  pointer-events: none;
}
.hero-inner {
  max-width: 1280px; margin: 0 auto; padding: 0 20px;
  position: relative; z-index: 1;
}
.hero-badge {
  display: inline-block; background: rgba(176,141,79,0.9); color: #fff;
  padding: 6px 16px; border-radius: 20px; font-size: 13px; margin-bottom: 20px;
}
.hero-title {
  color: #fff; font-size: 44px; font-weight: 800; line-height: 1.2; margin: 0 0 16px;
  text-shadow: 0 2px 20px rgba(0,0,0,0.2);
}
.hero-title .text-green { color: #A9BEA0; }
.hero-desc { color: rgba(255,255,255,0.85); font-size: 16px; line-height: 1.7; max-width: 520px; margin: 0 0 28px; }
.hero-actions { display: flex; gap: 16px; }
.btn { padding: 12px 28px; border-radius: 24px; font-size: 15px; font-weight: 600; cursor: pointer; border: none; transition: all .3s; }
.btn-primary { background: #fff; color: #2F3E2E; }
.btn-primary:hover { background: #A9BEA0; color: #fff; }
.btn-outline { background: transparent; color: #fff; border: 2px solid rgba(255,255,255,0.6); }
.btn-outline:hover { background: rgba(255,255,255,0.15); }
.hero-stats {
  display: flex; gap: 40px; margin-top: 48px; padding-top: 24px;
  border-top: 1px solid rgba(255,255,255,0.2);
}
.stat-item { display: flex; flex-direction: column; }
.stat-item strong { color: #fff; font-size: 28px; font-weight: 700; }
.stat-item span { color: rgba(255,255,255,0.7); font-size: 13px; margin-top: 4px; }

/* 分类 */
.category-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(160px, 1fr)); gap: 20px; }
.category-card {
  background: #fff; border-radius: 12px; padding: 28px 20px; text-align: center;
  cursor: pointer; transition: all .3s; box-shadow: 0 2px 12px rgba(47,62,46,0.06);
  border: 1px solid #EFF4ED;
}
.category-card:hover { transform: translateY(-4px); box-shadow: 0 8px 24px rgba(91,140,90,0.15); border-color: #9BBE94; }
.category-icon {
  width: 64px; height: 64px; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  margin: 0 auto 12px; font-size: 28px;
}
.category-name { color: var(--camp-text-primary); font-weight: 600; font-size: 15px; }

/* 轮播 */
.banner-block .banner-item { position: relative; border-radius: 12px; overflow: hidden; height: 320px; }
.banner-img { width: 100%; height: 100%; object-fit: cover; cursor: pointer; }
.banner-overlay {
  position: absolute; bottom: 0; left: 0; right: 0; padding: 20px;
  background: linear-gradient(transparent, rgba(0,0,0,0.6));
  color: #fff;
}

/* 公告 */
.notice-list { list-style: none; margin: 0; padding: 0; }
.notice-list li { display: flex; align-items: center; padding: 12px 0; border-bottom: 1px dashed #EFF4ED; cursor: pointer; gap: 10px; }
.notice-list li:last-child { border: none; }
.notice-list li:hover .notice-title { color: var(--el-color-primary); }
.notice-dot { width: 6px; height: 6px; border-radius: 50%; background: #5B8C5A; flex-shrink: 0; }
.notice-title { flex: 1; color: var(--camp-text-primary); font-size: 14px; }
.notice-time { color: var(--camp-text-muted); font-size: 13px; }

/* 营地卡片 */
.camp-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); gap: 24px; }
.camp-card-new {
  background: #fff; border-radius: 12px; overflow: hidden; cursor: pointer;
  transition: all .3s; box-shadow: 0 2px 12px rgba(47,62,46,0.06);
  border: 1px solid #EFF4ED;
}
.camp-card-new:hover { transform: translateY(-6px); box-shadow: 0 12px 32px rgba(91,140,90,0.18); border-color: #9BBE94; }
.camp-cover-wrap { position: relative; }
.camp-cover { width: 100%; height: 200px; object-fit: cover; }
.camp-tag {
  position: absolute; top: 12px; left: 12px;
  background: rgba(47,62,46,0.85); color: #A9BEA0;
  padding: 4px 12px; border-radius: 12px; font-size: 12px;
}
.camp-info { padding: 16px 18px 18px; }
.camp-name { margin: 0 0 8px; color: var(--camp-text-primary); font-size: 16px; font-weight: 700; }
.camp-meta { color: var(--camp-text-secondary); font-size: 13px; display: flex; align-items: center; gap: 4px; margin: 0 0 12px; }
.camp-footer { display: flex; justify-content: space-between; align-items: center; }
.camp-price { color: #C0563F; font-size: 14px; }
.camp-price strong { font-size: 22px; font-weight: 700; }
.camp-price span { font-size: 12px; color: var(--camp-text-muted); }
.camp-meta-sm { color: var(--camp-text-muted); font-size: 12px; display: flex; gap: 10px; }
</style>
