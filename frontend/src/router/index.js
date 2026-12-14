import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  // ============ 前台用户端 ============
  {
    path: '/',
    component: () => import('../layouts/FrontLayout.vue'),
    children: [
      { path: '', name: 'Home', component: () => import('../views/front/Home.vue') },
      { path: 'camp/list', name: 'CampList', component: () => import('../views/front/CampList.vue') },
      { path: 'camp/detail/:id', name: 'CampDetail', component: () => import('../views/front/CampDetail.vue') },
      { path: 'notice', name: 'Notice', component: () => import('../views/front/Notice.vue') },
      { path: 'merchant-apply', name: 'MerchantApply', component: () => import('../views/front/MerchantApply.vue'), meta: { requiresAuth: true } },
      { path: 'my/favorites', name: 'MyFavorites', component: () => import('../views/front/MyFavorites.vue'), meta: { requiresAuth: true } },
      { path: 'my/orders', name: 'MyOrders', component: () => import('../views/front/MyOrders.vue'), meta: { requiresAuth: true } },
      { path: 'profile', name: 'Profile', component: () => import('../views/front/Profile.vue'), meta: { requiresAuth: true } }
    ]
  },
  { path: '/login', name: 'Login', component: () => import('../views/front/Login.vue') },
  { path: '/register', name: 'Register', component: () => import('../views/front/Register.vue') },

  // ============ 商户工作台 ============
  { path: '/merchant/login', redirect: '/login' },
  {
    path: '/merchant',
    component: () => import('../layouts/MerchantLayout.vue'),
    meta: { requiresAuth: true, role: 'merchant' },
    children: [
      { path: '', redirect: '/merchant/home' },
      { path: 'home', name: 'MerchantHome', component: () => import('../views/merchant/Dashboard.vue') },
      { path: 'camps', name: 'MerchantCamps', component: () => import('../views/merchant/MyCamps.vue') },
      { path: 'orders', name: 'MerchantOrders', component: () => import('../views/merchant/MyOrders.vue') },
      { path: 'comments', name: 'MerchantComments', component: () => import('../views/merchant/CommentMgr.vue') }
    ]
  },

  // ============ 后台管理端 ============
  { path: '/admin/login', name: 'AdminLogin', component: () => import('../views/admin/Login.vue') },
  {
    path: '/admin',
    component: () => import('../layouts/AdminLayout.vue'),
    meta: { requiresAuth: true, role: 'admin' },
    children: [
      { path: '', redirect: '/admin/home' },
      { path: 'home', name: 'AdminHome', component: () => import('../views/admin/Home.vue') },
      { path: 'users', name: 'UserMgr', component: () => import('../views/admin/UserMgr.vue') },
      { path: 'camps', name: 'CampMgr', component: () => import('../views/admin/CampMgr.vue') },
      { path: 'orders', name: 'OrderMgr', component: () => import('../views/admin/OrderMgr.vue') },
      { path: 'comments', name: 'CommentMgr', component: () => import('../views/admin/CommentMgr.vue') },
      { path: 'merchants', name: 'MerchantApplyMgr', component: () => import('../views/admin/MerchantApplyMgr.vue') },
      { path: 'categories', name: 'CategoryMgr', component: () => import('../views/admin/CategoryMgr.vue') },
      { path: 'regions', name: 'RegionMgr', component: () => import('../views/admin/RegionMgr.vue') },
      { path: 'notices', name: 'NoticeMgr', component: () => import('../views/admin/NoticeMgr.vue') },
      { path: 'banners', name: 'BannerMgr', component: () => import('../views/admin/BannerMgr.vue') },
      { path: 'stats', name: 'StatsMgr', component: () => import('../views/admin/StatsMgr.vue') }
    ]
  },

  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() { return { top: 0 } }
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const role = localStorage.getItem('role')
  if (to.meta.requiresAuth) {
    if (!token) {
      next(role === 'admin' ? '/admin/login' : '/login')
      return
    }
    if (to.meta.role && to.meta.role !== role) {
      next(role === 'admin' ? '/admin/home' : '/')
      return
    }
  }
  next()
})

export default router
