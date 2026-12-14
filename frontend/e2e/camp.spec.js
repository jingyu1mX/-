import { test, expect } from '@playwright/test'

const API = 'http://localhost:8080/api'
const RUN = Date.now().toString().slice(-7)
const USER = {
  username: 'pw_e2e_user',
  password: '123456',
  name: 'Playwright用户',
  gender: '男',
  phone: '13900000002'
}
const RUN_USER = { ...USER, username: `pw_${RUN}` }
const ADMIN = { username: 'admin', password: 'admin123' }

let consoleErrors = []

test.beforeEach(async ({ page }) => {
  consoleErrors = []
  page.on('console', (msg) => {
    if (msg.type() === 'error') consoleErrors.push(msg.text())
  })
  page.on('pageerror', (err) => consoleErrors.push(`pageerror: ${err.message}`))
})

test.afterEach(async () => {
  const real = consoleErrors.filter(
    (t) => !/favicon|ResizeObserver|vscode|Failed to load resource: the server responded with a status of 404/i.test(t)
  )
  expect(real, `控制台出现错误:\n${real.join('\n')}`).toEqual([])
})

/** 通过接口登录并把登录态写入 localStorage（页面导航前注入） */
async function loginAs(page, request, account, role) {
  // 幂等注册：已存在时接口会返回“该账号已存在”，忽略即可
  await request.post(`${API}/auth/register`, { data: account })
  const res = await request.post(`${API}/auth/login`, {
    data: { username: account.username, password: account.password, role }
  })
  const body = await res.json()
  expect(body.code, '登录接口应成功').toBe(200)
  const info = body.data
  await page.addInitScript((d) => {
    localStorage.setItem('token', d.token)
    localStorage.setItem('role', d.role)
    localStorage.setItem('userId', d.userId)
    localStorage.setItem('username', d.username)
    localStorage.setItem('name', d.name ?? '')
  }, info)
  return info
}

/* ---------------- 前台：游客浏览 ---------------- */

test('首页：主视觉、分类与热榜正常渲染', async ({ page }) => {
  await page.goto('/')
  await expect(page.locator('.hero-title')).toContainText('逃离喧嚣')
  await expect(page.locator('.hero-stats .stat-item')).toHaveCount(4)
  await expect.poll(() => page.locator('.category-card').count()).toBeGreaterThanOrEqual(3)
  await expect(page.getByRole('link', { name: '营地列表' })).toBeVisible()
})

test('营地列表：筛选侧栏、搜索与地区筛选生效', async ({ page }) => {
  await page.goto('/camp/list')
  await expect(page.locator('.side')).toContainText('营地分类')
  await expect(page.locator('.side')).toContainText('所在地区')
  await expect.poll(() => page.locator('.card').count()).toBeGreaterThanOrEqual(3)

  await page.fill('input[placeholder="搜索营地名称 / 地址"]', '森林')
  await page.getByRole('button', { name: '搜索' }).click()
  await expect.poll(() => page.locator('.card').count()).toBeGreaterThanOrEqual(1)
  await expect(page.locator('.card').first()).toContainText('森林')

  await page.fill('input[placeholder="搜索营地名称 / 地址"]', '')
  await page.getByRole('button', { name: '搜索' }).click()
  await page.locator('.region-tags .tag', { hasText: '浙江' }).click()
  await expect.poll(() => page.locator('.card').count()).toBeGreaterThanOrEqual(1)
  await expect(page.locator('.card').first()).toContainText('浙江')
})

test('营地详情：统计、预约面板与评论区分块存在', async ({ page }) => {
  await page.goto('/camp/detail/3')
  await expect(page.locator('h1')).toContainText('松林秘境森林营地')
  await expect(page.locator('.stat-row')).toContainText('条评论')
  await expect(page.locator('.book-card')).toContainText('在线预约')
  await expect(page.locator('.comment-section')).toBeVisible()
  await expect(page.locator('.comment-section')).toContainText('用户评价')
})

test('营地详情：未登录点击收藏会跳转登录页', async ({ page }) => {
  await page.goto('/camp/detail/3')
  await page.getByRole('button', { name: /收藏营地/ }).click()
  await expect(page).toHaveURL(/\/login/)
})

test('公告页与注册跳转流程正常', async ({ page }) => {
  await page.goto('/notice')
  await expect(page.locator('h2')).toContainText('平台公告与露营须知')
  await expect.poll(() => page.locator('.item').count()).toBeGreaterThanOrEqual(1)

  await page.goto('/register')
  await page.fill('input[placeholder="设置登录账号"]', RUN_USER.username)
  await page.fill('input[placeholder="设置密码"]', RUN_USER.password)
  await page.fill('input[placeholder="真实姓名"]', RUN_USER.name)
  await page.fill('input[placeholder="联系电话"]', RUN_USER.phone)
  await page.getByRole('button', { name: '注册', exact: true }).click()
  await expect(page).toHaveURL(/\/login/)

  // 注册完成后用同一账号走 UI 登录，验证账号可用
  await page.fill('input[placeholder="请输入账号"]', RUN_USER.username)
  await page.fill('input[placeholder="请输入密码"]', RUN_USER.password)
  await page.getByRole('button', { name: '登录', exact: true }).click()
  await expect(page).not.toHaveURL(/\/login/)
})

/* ---------------- 前台：登录用户功能 ---------------- */

test('用户登录后可收藏营地并在我的收藏中取消', async ({ page, request }) => {
  const info = await loginAs(page, request, USER, 'user')
  // 幂等：清理上次运行可能残留的收藏状态
  const auth = { Authorization: `Bearer ${info.token}` }
  const checkRes = await request.get(`${API}/user/favorite/check`, { params: { campId: 3 }, headers: auth })
  const checked = await checkRes.json()
  if (checked.data && checked.data.favorite) {
    await request.post(`${API}/user/favorite/toggle`, { data: { campId: 3 }, headers: auth })
  }

  await page.goto('/camp/detail/3')
  await page.getByRole('button', { name: /收藏营地/ }).click()
  await expect(page.getByRole('button', { name: /已收藏/ })).toBeVisible()

  await page.goto('/my/favorites')
  await expect(page.locator('.card').first()).toContainText('松林秘境森林营地')
  await page.getByRole('button', { name: '取消收藏' }).first().click()
  await page.getByRole('button', { name: '确定' }).click()
  await expect(page.locator('.empty')).toBeVisible()
})

test('用户可发表评分评论并实时出现在列表', async ({ page, request }) => {
  const content = `Playwright 自动化评价 ${RUN}`
  await loginAs(page, request, USER, 'user')
  await page.goto('/camp/detail/3')
  await page.fill('textarea[placeholder^="分享你的露营体验"]', content)
  await page.getByRole('button', { name: '发表评价' }).click()
  await expect(page.locator('.comment-list')).toContainText(content)
})

test('用户可完成下单并跳转到我的预约', async ({ page, request }) => {
  await loginAs(page, request, USER, 'user')
  await page.goto('/camp/detail/3')
  const checkIn = page.locator('input[placeholder="选择入住日期"]')
  const checkOut = page.locator('input[placeholder="选择离店日期"]')
  await checkIn.fill('2026-12-10')
  await checkIn.press('Enter')
  await checkOut.fill('2026-12-12')
  await checkOut.press('Enter')
  await page.fill('input[placeholder="联系人姓名"]', '自动化测试')
  await page.fill('input[placeholder="联系电话"]', '13900000002')
  await page.getByRole('button', { name: '立即预约' }).click()
  await page.getByRole('button', { name: '确定' }).click()
  await expect(page).toHaveURL(/\/my\/orders/)
  await expect(page.locator('.order-card').first()).toBeVisible()
})

test('用户可在下单时租借营地物品并计入订单', async ({ page, request }) => {
  await loginAs(page, request, USER, 'user')
  await page.goto('/camp/detail/3')
  // 营地 3 有 4 件可租借物品
  await expect.poll(() => page.locator('.rental-card').count()).toBe(4)

  const checkIn = page.locator('input[placeholder="选择入住日期"]')
  const checkOut = page.locator('input[placeholder="选择离店日期"]')
  await checkIn.fill('2026-12-10')
  await checkIn.press('Enter')
  await checkOut.fill('2026-12-12')
  await checkOut.press('Enter')

  // 租借第一件物品 2 件
  const qtyInput = page.locator('.rental-card').first().locator('input')
  await qtyInput.fill('2')
  await qtyInput.press('Enter')
  await expect(page.locator('.book-card')).toContainText('物资租借')

  await page.fill('input[placeholder="联系人姓名"]', '自动化测试')
  await page.fill('input[placeholder="联系电话"]', '13900000002')
  await page.getByRole('button', { name: '立即预约' }).click()
  await page.getByRole('button', { name: '确定' }).click()
  await expect(page).toHaveURL(/\/my\/orders/)
  await expect(page.locator('.order-card').first()).toContainText('租借物品')
})

test('用户可仅租物品而不预订住宿', async ({ page, request }) => {
  await loginAs(page, request, USER, 'user')
  await page.goto('/camp/detail/3')
  await expect.poll(() => page.locator('.rental-card').count()).toBe(4)

  // 切到仅租物品模式：人数字段隐藏
  await page.locator('.mode-switch').getByText('仅租物品').click()
  await expect(page.locator('.book-card')).not.toContainText('人数')

  const checkIn = page.locator('input[placeholder="选择取用日期"]')
  const checkOut = page.locator('input[placeholder="选择归还日期"]')
  await checkIn.fill('2026-12-10')
  await checkIn.press('Enter')
  await checkOut.fill('2026-12-12')
  await checkOut.press('Enter')

  const qtyInput = page.locator('.rental-card').first().locator('input')
  await qtyInput.fill('2')
  await qtyInput.press('Enter')

  // 只计物资租借，不计营位费：45 * 2 件 * 2 天 = 180
  await expect(page.locator('.book-card')).toContainText('物资租借')
  await expect(page.locator('.book-card')).not.toContainText('营位费')
  await expect(page.locator('.total-row b')).toContainText('180.00')

  await page.fill('input[placeholder="联系人姓名"]', '自动化测试')
  await page.fill('input[placeholder="联系电话"]', '13900000002')
  await page.getByRole('button', { name: '立即租借' }).click()
  await page.getByRole('button', { name: '确定' }).click()
  await expect(page).toHaveURL(/\/my\/orders/)
  const first = page.locator('.order-card').first()
  await expect(first).toContainText('仅租物品')
  await expect(first).toContainText('租期')
  await expect(first).toContainText('租借物品')
})

test('过去日期无法预约或租借', async ({ page, request }) => {
  await loginAs(page, request, USER, 'user')
  await page.goto('/camp/detail/3')

  // 切到仅租物品，填入过去日期
  await page.locator('.mode-switch').getByText('仅租物品').click()
  const checkIn = page.locator('input[placeholder="选择取用日期"]')
  const checkOut = page.locator('input[placeholder="选择归还日期"]')
  await checkIn.fill('2025-01-01')
  await checkIn.press('Enter')
  await checkOut.fill('2025-01-03')
  await checkOut.press('Enter')

  // 选择器禁选过去日期，输入不会写入表单
  await expect(checkIn).not.toHaveValue('2025-01-01')

  const qtyInput = page.locator('.rental-card').first().locator('input')
  await qtyInput.fill('1')
  await qtyInput.press('Enter')

  await page.fill('input[placeholder="联系人姓名"]', '自动化测试')
  await page.fill('input[placeholder="联系电话"]', '13900000002')
  await page.getByRole('button', { name: '立即租借' }).click()

  // 表单为空被前端拦截，停留在当前页
  await expect(page.locator('.el-message')).toContainText('请选择取用与归还日期')
  await expect(page).toHaveURL(/\/camp\/detail\/3/)

  // 后端独立兜底：即使绕过前端直接提交过去日期，也会被拒绝
  const info = await request.post(`${API}/auth/login`, {
    data: { username: USER.username, password: USER.password, role: 'user' }
  })
  const token = (await info.json()).data.token
  const res = await request.post(`${API}/order`, {
    headers: { Authorization: `Bearer ${token}` },
    data: {
      campId: 3, checkInDate: '2025-01-01', checkOutDate: '2025-01-03', personCount: 1,
      contactName: '自动化测试', contactPhone: '13900000002',
      orderType: '物品租借', items: [{ itemId: 9, quantity: 1 }]
    }
  })
  const body = await res.json()
  expect(body.code).not.toBe(200)
  expect(body.message).toContain('不能早于今天')
})

test('登录页申请入驻：未登录先提示，登录后跳转入驻申请', async ({ page, request }) => {
  await request.post(`${API}/auth/register`, { data: USER })
  await page.goto('/login')
  await page.getByText('申请入驻').click()
  await expect(page.locator('.el-message')).toContainText('请先登录')
  await expect(page).toHaveURL(/\/login/)

  await page.fill('input[placeholder="请输入账号"]', USER.username)
  await page.fill('input[placeholder="请输入密码"]', USER.password)
  await page.getByRole('button', { name: '登录', exact: true }).click()
  await expect(page).toHaveURL(/\/merchant-apply/)
  await expect(page.locator('.page-title, h2, h1').first()).toBeVisible()
})

test('用户可提交商户入驻申请并看到申请记录', async ({ page, request }) => {
  const info = await loginAs(page, request, USER, 'user')
  const campName = `自动化测试营地${RUN}`
  const auth = { Authorization: `Bearer ${info.token}` }
  const submitRes = await request.post(`${API}/user/merchant-apply/submit`, {
    headers: auth,
    data: {
      campName,
      contactName: '自动化测试',
      contactPhone: '13900000002',
      province: '广东省',
      city: '深圳市',
      district: '南山区',
      address: '科技园南区 12 栋 301',
      reason: 'Playwright E2E 测试'
    }
  })
  const submitBody = await submitRes.json()
  expect(submitBody.code).toBe(200)

  await page.goto('/merchant-apply')
  // 登录态由 loginAs 注入，页面会自动显示"我的申请记录"
  await expect.poll(() => page.locator('.apply-name').first().textContent()).toContain(campName)
})

test('个人中心与我的预约页可正常打开', async ({ page, request }) => {
  await loginAs(page, request, USER, 'user')
  await page.goto('/profile')
  await expect(page.locator('h2')).toContainText('个人中心')
  await page.goto('/my/orders')
  await expect(page.locator('h2')).toContainText('我的预约')
})

/* ---------------- 后台管理 ---------------- */

test('管理员登录后进入 Dashboard 且统计卡与菜单齐全', async ({ page, request }) => {
  await loginAs(page, request, ADMIN, 'admin')
  await page.goto('/admin/home')
  await expect(page).toHaveURL(/\/admin\/home/)
  for (const label of ['今日订单', '今日营收', '总用户数', '总营地数']) {
    await expect(page.getByText(label, { exact: false }).first()).toBeVisible()
  }
  await expect(page.locator('body')).toContainText('商户审核')
  await expect(page.locator('body')).toContainText('评论管理')
})

test('后台管理页：用户/营地/订单/公告/轮播图均可加载', async ({ page, request }) => {
  await loginAs(page, request, ADMIN, 'admin')
  const pages = [
    ['/admin/users', '用户管理'],
    ['/admin/camps', '营地管理'],
    ['/admin/orders', '订单管理'],
    ['/admin/notices', '公告管理'],
    ['/admin/banners', '轮播图管理']
  ]
  for (const [url, title] of pages) {
    await page.goto(url)
    await expect(page.locator('.page-title')).toContainText(title)
    await expect(page.locator('.el-table')).toBeVisible()
  }
})

test('后台管理页：评论/商户/分类/地区/统计均可加载', async ({ page, request }) => {
  await loginAs(page, request, ADMIN, 'admin')
  await page.goto('/admin/comments')
  await expect(page.locator('.page-title')).toContainText('评论管理')
  await expect.poll(() => page.locator('.el-table__row').count()).toBeGreaterThanOrEqual(1)

  await page.goto('/admin/merchants')
  await expect(page.locator('.page-title')).toContainText('商户入驻审核')
  await expect(page.locator('.stat-row .stat-card')).toHaveCount(3)

  await page.goto('/admin/categories')
  await expect(page.locator('.page-title')).toContainText('分类管理')
  await expect.poll(() => page.locator('.el-table__row').count()).toBeGreaterThanOrEqual(1)

  await page.goto('/admin/regions')
  await expect(page.locator('.page-title')).toContainText('地区管理')
  await expect.poll(() => page.locator('.el-table__row').count()).toBeGreaterThanOrEqual(1)

  await page.goto('/admin/stats')
  await expect(page.locator('.page-title')).toContainText('数据统计')
  await expect.poll(() => page.locator('canvas').count()).toBeGreaterThanOrEqual(2)
})

/* ---------------- 商户工作台（新增功能回归） ---------------- */

const MERCHANT_USER = {
  username: `pw_merchant_${RUN}`,
  password: '123456',
  name: 'Playwright商户',
  gender: '男',
  phone: '13900000099'
}

test('商户入驻完整链路：注册→申请→管理员审核→user.role 升级为 merchant', async ({ request }) => {
  // 1. 注册普通用户
  await request.post(`${API}/auth/register`, { data: MERCHANT_USER })
  const regLogin = await request.post(`${API}/auth/login`, {
    data: { username: MERCHANT_USER.username, password: MERCHANT_USER.password, role: 'user' }
  }).then(r => r.json())
  expect(regLogin.code).toBe(200)
  const userId = regLogin.data.userId
  const userToken = regLogin.data.token

  // 2. 提交商户入驻申请
  const submit = await request.post(`${API}/user/merchant-apply/submit`, {
    data: {
      campName: 'Playwright 测试营地',
      contactName: MERCHANT_USER.name,
      contactPhone: MERCHANT_USER.phone,
      province: '广东省',
      city: '深圳市',
      district: '南山区',
      address: '科技园 Playwright 路 1 号'
    },
    headers: { Authorization: `Bearer ${userToken}` }
  }).then(r => r.json())
  expect(submit.code).toBe(200)

  // 3. 管理员审核通过
  const adminLogin = await request.post(`${API}/auth/login`, {
    data: { username: 'admin', password: 'admin123', role: 'admin' }
  }).then(r => r.json())
  const adminToken = adminLogin.data.token
  const applyList = await request.get(`${API}/admin/merchant-apply/list?keyword=Playwright`, {
    headers: { Authorization: `Bearer ${adminToken}` }
  }).then(r => r.json())
  const myApply = applyList.data.records.find(a => a.userId === userId)
  expect(myApply, '申请列表里应该有刚提交的那一条').toBeTruthy()

  const approve = await request.post(`${API}/admin/merchant-apply/approve/${myApply.id}`, {
    headers: { Authorization: `Bearer ${adminToken}` }
  }).then(r => r.json())
  expect(approve.code).toBe(200)

  // 4. 用 admin 查 user 详情，role 必须变成 merchant
  const userDetail = await request.get(`${API}/admin/user/list?keyword=${MERCHANT_USER.username}`, {
    headers: { Authorization: `Bearer ${adminToken}` }
  }).then(r => r.json())
  const role = userDetail.data.rows[0].role
  expect(role, '审核通过后 user.role 应自动升级为 merchant').toBe('merchant')

  // 5. 以 merchant 身份登录成功 → token role=merchant
  const merchLogin = await request.post(`${API}/auth/login`, {
    data: { username: MERCHANT_USER.username, password: MERCHANT_USER.password, role: 'merchant' }
  }).then(r => r.json())
  expect(merchLogin.code).toBe(200)
  expect(merchLogin.data.role).toBe('merchant')

  // 6. 普通 user 身份现在应该被拒绝（该账号 role 已是 merchant，不能再用 user 身份）
  const userLoginDenied = await request.post(`${API}/auth/login`, {
    data: { username: MERCHANT_USER.username, password: MERCHANT_USER.password, role: 'user' }
  }).then(r => r.json())
  expect(userLoginDenied.code).toBe(500)
  expect(userLoginDenied.message).toContain('不支持以')
})

test('商户登录后工作台 4 个页面均可加载', async ({ page, request }) => {
  // 先确保 merchant 账号存在且有 token（尝试直接登录，不行就走注册/审核）
  let merchLogin = await request.post(`${API}/auth/login`, {
    data: { username: MERCHANT_USER.username, password: MERCHANT_USER.password, role: 'merchant' }
  }).then(r => r.json())

  if (!merchLogin || merchLogin.code !== 200) {
    // 注册
    await request.post(`${API}/auth/register`, { data: MERCHANT_USER }).catch(() => {})
    // 登录普通 user 看 userId
    const userLogin = await request.post(`${API}/auth/login`, {
      data: { username: MERCHANT_USER.username, password: MERCHANT_USER.password, role: 'user' }
    }).then(r => r.json())
    const userId = userLogin.code === 200 ? userLogin.data.userId : null
    if (userId) {
      // 提交申请
      const userToken = userLogin.data.token
      await request.post(`${API}/user/merchant-apply/submit`, {
        data: {
          campName: 'Playwright 测试营地',
          contactName: MERCHANT_USER.name,
          contactPhone: MERCHANT_USER.phone,
          province: '广东省', city: '深圳市', district: '南山区', address: '科技园 Playwright 路 1 号'
        },
        headers: { Authorization: `Bearer ${userToken}` }
      })
    }
    // admin 审核通过（幂等）
    const adminLogin = await request.post(`${API}/auth/login`, {
      data: { username: 'admin', password: 'admin123', role: 'admin' }
    }).then(r => r.json())
    const adminToken = adminLogin.data.token
    const list = await request.get(`${API}/admin/merchant-apply/list?keyword=Playwright`, {
      headers: { Authorization: `Bearer ${adminToken}` }
    }).then(r => r.json())
    let myApply = null
    if (userId) {
      myApply = list.data.records.find(a => a.userId === userId)
    } else {
      myApply = list.data.records.find(a => a.campName?.includes('Playwright'))
    }
    if (myApply && myApply.status !== 1) {
      await request.post(`${API}/admin/merchant-apply/approve/${myApply.id}`, {
        headers: { Authorization: `Bearer ${adminToken}` }
      })
    }
    merchLogin = await request.post(`${API}/auth/login`, {
      data: { username: MERCHANT_USER.username, password: MERCHANT_USER.password, role: 'merchant' }
    }).then(r => r.json())
  }
  expect(merchLogin.code, '商户账号应能登录').toBe(200)

  // 注入 localStorage 走登录态
  await page.addInitScript((d) => {
    localStorage.setItem('token', d.token)
    localStorage.setItem('role', d.role)
    localStorage.setItem('userId', d.userId)
    localStorage.setItem('username', d.username)
    localStorage.setItem('name', d.name ?? '')
  }, merchLogin.data)

  // Dashboard
  await page.goto('/merchant/home')
  await expect(page).toHaveURL(/\/merchant\/home/)
  await expect(page.locator('.page-title')).toContainText('Dashboard')
  await expect(page.locator('.stat-card')).toHaveCount(4)
  await expect(page.locator('body')).toContainText('快速操作')

  // 我的营地
  await page.goto('/merchant/camps')
  await expect(page.locator('.page-title')).toContainText('我的营地')
  await expect(page.locator('.el-table')).toBeVisible()

  // 我的订单
  await page.goto('/merchant/orders')
  await expect(page.locator('.page-title')).toContainText('我的订单')
  await expect(page.locator('.el-table')).toBeVisible()

  // 评论管理
  await page.goto('/merchant/comments')
  await expect(page.locator('.page-title')).toContainText('评论管理')
  await expect(page.locator('.el-table')).toBeVisible()
})

test('普通 user 访问 /merchant/* 被路由守卫踢回首页', async ({ page, request }) => {
  await loginAs(page, request, USER, 'user')
  // merchant 目录应该被前端守卫拦下来（已登录但身份不对 → 跳首页）
  await page.goto('/merchant/home')
  await expect(page).toHaveURL('/')
  await page.goto('/merchant/camps')
  await expect(page).toHaveURL('/')
})
