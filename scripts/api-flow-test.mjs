/**
 * 山池优选 · 后端接口自动化测试（Node.js 18+，无需安装依赖）
 *
 * 运行前：后端已启动（默认 http://127.0.0.1:8080），数据库为 schema.sql + data.sql 初始化后的演示数据。
 * 运行：node scripts/api-flow-test.mjs
 * 说明：测试会写入数据（商品、订单、评价等），建议在独立的演示数据库上执行；测试后会尽量删除自己创建的商品。
 *      如需恢复初始演示数据，重新执行 sql/schema.sql 与 sql/data.sql 即可。
 */
import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const BASE = process.env.API_BASE || 'http://127.0.0.1:8080/api'
const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..')
const results = []
let passed = 0
let failed = 0
let section = ''

function startSection(title) {
  section = title
  console.log(`\n===== ${title} =====`)
}

function check(name, condition, detail = '') {
  const ok = !!condition
  if (ok) passed++
  else failed++
  results.push({ section, name, passed: ok, detail })
  console.log(`${ok ? 'PASS' : 'FAIL'}  ${name}${detail ? '  [' + detail + ']' : ''}`)
  return ok
}

async function api(method, pathname, { token, body } = {}) {
  const headers = {}
  if (token) headers.Authorization = `Bearer ${token}`
  if (body !== undefined) headers['Content-Type'] = 'application/json'
  const response = await fetch(BASE + pathname, {
    method,
    headers,
    body: body === undefined ? undefined : JSON.stringify(body),
  })
  let json = null
  const text = await response.text()
  try {
    json = JSON.parse(text)
  } catch (e) {
    json = { parseError: e.message, raw: text.slice(0, 300) }
  }
  return { http: response.status, json }
}

async function login(username, password) {
  const r = await api('POST', '/auth/login', { body: { username, password } })
  if (r.json?.code !== 0) throw new Error(`登录失败 ${username}: ${JSON.stringify(r.json)}`)
  return r.json.data.token
}

function isType(value, type) {
  if (type === 'array') return Array.isArray(value)
  if (type === 'number') return typeof value === 'number' && Number.isFinite(value)
  if (type === 'integer') return Number.isInteger(value)
  return typeof value === type
}

async function main() {
  const suffix = String(Date.now()).slice(-6)
  const testProductName = `山池测试脆柿${suffix}`

  /* ---------------- 1. 登录与权限 ---------------- */
  startSection('1. 登录认证与角色权限')
  const anonymous = await api('GET', '/farmer/stats/overview')
  check('未登录访问农户统计接口返回 401', anonymous.json?.code === 401, `code=${anonymous.json?.code}`)

  const adminToken = await login('admin', 'admin123')
  const farmer1Token = await login('farmer1', '123456')
  const farmer2Token = await login('farmer2', '123456')
  const farmer3Token = await login('farmer3', '123456')
  const user1Token = await login('user1', '123456')
  const user2Token = await login('user2', '123456')
  check('管理员登录成功', typeof adminToken === 'string' && adminToken.length > 20)
  check('农户登录成功', typeof farmer1Token === 'string' && farmer1Token.length > 20)
  check('消费者登录成功', typeof user1Token === 'string' && user1Token.length > 20)

  const me = await api('GET', '/auth/me', { token: user1Token })
  check('消费者 /auth/me 返回 CONSUMER 角色', me.json?.code === 0 && me.json.data.role === 'CONSUMER')
  check('/auth/me 响应不包含密码字段', me.json?.data && !('password' in me.json.data))
  const forbidden = await api('GET', '/farmer/stats/overview', { token: user1Token })
  check('消费者访问农户接口被拒绝（403）', forbidden.json?.code === 403, `code=${forbidden.json?.code}`)
  const forbiddenAdmin = await api('GET', '/admin/stats', { token: farmer1Token })
  check('农户访问管理员接口被拒绝（403）', forbiddenAdmin.json?.code === 403, `code=${forbiddenAdmin.json?.code}`)
  const wrongPwd = await api('POST', '/auth/login', { body: { username: 'user1', password: 'wrong-password' } })
  check('错误密码登录失败', wrongPwd.json?.code === 400 && wrongPwd.json?.data == null)

  /* ---------------- 2. 商品查询接口 JSON 格式 ---------------- */
  startSection('2. 商品查询接口 JSON 格式（Postman 接口测试重点）')
  const listRes = await api('GET', '/products?page=1&size=3')
  const list = listRes.json?.data
  check('HTTP 200 且业务 code=0', listRes.http === 200 && listRes.json?.code === 0)
  check('返回统一结构 { code, message, data }', listRes.json?.message === 'success' && 'data' in listRes.json)
  check('分页结构包含 list/total/page/size/pages', list && isType(list.list, 'array') && isType(list.total, 'number') && list.page === 1 && list.size === 3 && isType(list.pages, 'number'))
  check('默认查询返回 3 条商品', list?.list?.length === 3)
  check('审核通过且上架的商品共 15 款', list?.total === 15, `total=${list?.total}`)
  const requiredFields = {
    id: 'number',
    name: 'string',
    subtitle: 'string',
    cover: 'string',
    images: 'array',
    price: 'number',
    unit: 'string',
    origin: 'string',
    stock: 'number',
    sales: 'number',
    views: 'number',
    likes: 'number',
    categoryName: 'string',
    shopName: 'string',
    auditStatus: 'string',
    status: 'string',
  }
  let fieldsOk = true
  let fieldsDetail = ''
  if (list?.list?.length) {
    for (const [key, type] of Object.entries(requiredFields)) {
      if (!isType(list.list[0][key], type)) {
        fieldsOk = false
        fieldsDetail += `${key} 期望 ${type} 实际 ${typeof list.list[0][key]}; `
      }
    }
  } else {
    fieldsOk = false
    fieldsDetail = 'list 为空'
  }
  check('商品对象字段齐全且类型正确（16 个字段）', fieldsOk, fieldsDetail)
  check('列表仅包含审核通过+已上架商品', list?.list?.every((p) => p.auditStatus === 'APPROVED' && p.status === 'ON_SALE'))
  check('价格为数值而非字符串', list?.list?.every((p) => typeof p.price === 'number'))
  check('images 为数组', list?.list?.every((p) => Array.isArray(p.images)))

  const searchRes = await api('GET', `/products?keyword=${encodeURIComponent('脐橙')}`)
  check('关键字搜索「脐橙」可命中', searchRes.json?.code === 0 && searchRes.json.data.total >= 1 && searchRes.json.data.list.some((p) => p.name.includes('脐橙')))

  const catRes = await api('GET', '/products?categoryId=1&sort=priceAsc&size=20')
  const catList = catRes.json?.data?.list || []
  check('分类筛选 categoryId=1 全部为水产', catList.length > 0 && catList.every((p) => p.categoryName === '水产'))
  const prices = catList.map((p) => p.price)
  check('价格升序排序有效', prices.every((v, i) => i === 0 || prices[i - 1] <= v), prices.join(', '))

  const detailRes = await api('GET', '/products/1')
  const detail = detailRes.json?.data
  check('商品详情返回产品、店铺、溯源、评价统计', detailRes.json?.code === 0 && detail?.id === 1 && detail?.farmer?.shopName && detail?.trace?.origin && isType(detail?.reviewCount, 'number') && isType(detail?.avgRating, 'number'))
  check('商品详情溯源字段完整（产地/环境/施肥/质检）', !!detail?.trace?.environment && !!detail?.trace?.fertilizer && !!detail?.trace?.qualityReport)
  check('详情中的农户信息不包含密码', detail?.farmer && !('password' in detail.farmer))

  const traceRes = await api('GET', '/products/1/trace')
  check('溯源查看接口返回档案', traceRes.json?.code === 0 && traceRes.json.data.productId === 1 && !!traceRes.json.data.origin && !!traceRes.json.data.fertilizer)

  const reviewRes = await api('GET', '/products/1/reviews?page=1&size=10')
  check('商品评价接口只返回审核通过的评价', reviewRes.json?.code === 0 && reviewRes.json.data.list.length > 0 && reviewRes.json.data.list.every((r) => r.status === 'APPROVED'))

  /* ---------------- 3. 数据一致性：商家发布 -> 管理员审核 -> 用户端展示 ---------------- */
  startSection('3. 数据一致性测试：商家发布产品 -> 审核 -> 用户端刷新可见')
  const newProduct = {
    categoryId: 2,
    name: testProductName,
    subtitle: '自动化一致性测试商品，当季现摘',
    cover: '/assets/products/p01.svg',
    images: ['/assets/products/p01.svg', '/assets/products/detail-fruit.svg'],
    price: 19.9,
    originalPrice: '25.90',
    unit: '2斤装',
    origin: '山池县云岭镇测试果园',
    stock: 66,
    description: '这是接口自动化测试发布的商品，用于验证商家发布后用户端能否及时看到。',
    status: 'ON_SALE',
    trace: {
      origin: '山池县云岭镇测试果园',
      environment: '测试用溯源环境记录',
      fertilizer: '测试用施肥记录：腐熟农家肥',
      irrigation: '山泉水灌溉',
      pestControl: '物理防治',
      harvestTime: '当季现摘',
      qualityReport: '测试检测报告编号 SC-TEST-001',
      description: '自动化测试写入的溯源档案',
      images: ['/assets/trace/trace-orchard.svg'],
    },
  }
  const createRes = await api('POST', '/farmer/products', { token: farmer1Token, body: newProduct })
  const created = createRes.json?.data
  const newId = created?.id
  check('商家发布商品成功返回新商品', createRes.json?.code === 0 && typeof newId === 'number', `id=${newId}`)
  check('新商品默认进入待审核（PENDING）', created?.auditStatus === 'PENDING')
  check('新商品溯源档案随商品一并保存', created?.trace?.fertilizer === '测试用施肥记录：腐熟农家肥' && created?.trace?.environment === '测试用溯源环境记录')

  let publicBefore = await api('GET', `/products?keyword=${encodeURIComponent(testProductName)}`)
  check('待审核期间用户端搜索不到该商品（total=0）', publicBefore.json?.data?.total === 0, `total=${publicBefore.json?.data?.total}`)
  let directBefore = await api('GET', `/products/${newId}`)
  check('待审核商品用户端直接访问详情被拒绝（404）', directBefore.json?.code === 404)

  const auditRes = await api('PUT', `/admin/products/${newId}/audit`, {
    token: adminToken,
    body: { status: 'APPROVED', remark: '一致性测试：审核通过' },
  })
  check('管理员审核通过', auditRes.json?.code === 0 && auditRes.json.data.auditStatus === 'APPROVED')

  let publicAfter = await api('GET', `/products?keyword=${encodeURIComponent(testProductName)}`)
  const hit = publicAfter.json?.data?.list?.[0]
  check('审核通过后用户端刷新即可搜索到该商品', publicAfter.json?.data?.total === 1 && hit?.id === newId, `total=${publicAfter.json?.data?.total}`)
  check('用户端展示的商品名称/价格/分类/主图与发布一致', hit?.name === testProductName && hit?.price === 19.9 && hit?.categoryName === '水果' && hit?.cover === '/assets/products/p01.svg')
  check('用户端展示的库存与发布一致（66）', hit?.stock === 66)

  const stockRes = await api('PUT', `/farmer/products/${newId}/stock`, { token: farmer1Token, body: { stock: 77 } })
  check('商家修改库存成功', stockRes.json?.code === 0 && stockRes.json.data.stock === 77)
  const afterStock = await api('GET', `/products/${newId}`)
  check('商家改库存后用户端刷新看到最新库存 77', afterStock.json?.data?.stock === 77)

  await api('PUT', `/farmer/products/${newId}/status`, { token: farmer1Token, body: { status: 'OFF_SHELF' } })
  const afterOff = await api('GET', `/products?keyword=${encodeURIComponent(testProductName)}`)
  check('商家下架后用户端立即不可见', afterOff.json?.data?.total === 0)
  await api('PUT', `/farmer/products/${newId}/status`, { token: farmer1Token, body: { status: 'ON_SALE' } })
  const afterOn = await api('GET', `/products?keyword=${encodeURIComponent(testProductName)}`)
  check('商家重新上架后用户端恢复可见', afterOn.json?.data?.total === 1)

  /* ---------------- 4. 采购意向 -> 接单 -> 完成 -> 评价 -> 审核 -> 回复 ---------------- */
  startSection('4. 采购意向业务闭环（消费者/农户/管理员）')
  const product5Before = await api('GET', '/products/5')
  const stockBefore = product5Before.json?.data?.stock
  const salesBefore = product5Before.json?.data?.sales
  const orderRes = await api('POST', '/orders', {
    token: user1Token,
    body: {
      productId: 5,
      quantity: 2,
      contactName: '小池',
      contactPhone: '13900000005',
      address: '山池县云岭镇溪头村 128 号',
      remark: '自动化测试采购意向',
    },
  })
  const order = orderRes.json?.data
  const orderId = order?.id
  check('消费者提交采购意向成功生成订单', orderRes.json?.code === 0 && typeof orderId === 'number', `id=${orderId}`)
  check('意向订单状态为待确认（PENDING）', order?.status === 'PENDING')
  check('订单金额=单价×数量（32.80×2=65.60）', Math.abs(order?.totalAmount - 65.6) < 0.001, `total=${order?.totalAmount}`)
  check('订单带出商品与店铺信息', !!order?.productName && !!order?.shopName)

  const wrongFarmerAccept = await api('PUT', `/farmer/orders/${orderId}/accept`, { token: farmer1Token })
  check('非本店农户不能接单（404）', wrongFarmerAccept.json?.code === 404)

  const acceptRes = await api('PUT', `/farmer/orders/${orderId}/accept`, { token: farmer2Token })
  check('所属农户接单成功', acceptRes.json?.code === 0)
  const afterAccept = await api('GET', `/products/5`)
  check('接单后自动扣减库存（150 -> 148）', stockBefore === 150 && afterAccept.json?.data?.stock === 148, `stock=${afterAccept.json?.data?.stock}`)
  check('接单后累计销量增加 2（87 -> 89）', salesBefore === 87 && afterAccept.json?.data?.sales === 89)

  const completeRes = await api('PUT', `/orders/${orderId}/complete`, { token: user1Token })
  check('买家确认完成订单', completeRes.json?.code === 0)
  const orderAfter = await api('GET', `/orders/${orderId}`, { token: user1Token })
  check('订单状态更新为已完成（COMPLETED）', orderAfter.json?.data?.status === 'COMPLETED')

  const reviewContent = '自动化测试评价：沃柑清甜多汁，包装完好。'
  const reviewCreate = await api('POST', `/orders/${orderId}/review`, {
    token: user1Token,
    body: { rating: 5, content: reviewContent, images: ['/assets/reviews/review-1.svg'] },
  })
  const review = reviewCreate.json?.data
  const reviewId = review?.id
  check('已完成订单可提交图文评价，进入待审核', reviewCreate.json?.code === 0 && review?.status === 'PENDING' && review?.rating === 5, `id=${reviewId}`)
  const duplicateReview = await api('POST', `/orders/${orderId}/review`, { token: user1Token, body: { rating: 4, content: '重复评价' } })
  check('同一订单不能重复评价', duplicateReview.json?.code === 400)

  const reviewsBefore = await api('GET', '/products/5/reviews?size=50')
  const idsBefore = (reviewsBefore.json?.data?.list || []).map((r) => r.id)
  check('待审核评价不会出现在用户端', !idsBefore.includes(reviewId))

  const reviewAudit = await api('PUT', `/admin/reviews/${reviewId}/audit`, { token: adminToken, body: { status: 'APPROVED' } })
  check('管理员审核通过评价', reviewAudit.json?.code === 0 && reviewAudit.json.data.status === 'APPROVED')
  const reviewsAfter = await api('GET', '/products/5/reviews?size=50')
  const visible = (reviewsAfter.json?.data?.list || []).find((r) => r.id === reviewId)
  check('审核通过后评价在商品详情评价区可见', !!visible && visible.content === reviewContent && !!visible.userNickname)
  check('评价返回图片数组与用户信息', Array.isArray(visible?.images) && visible.images.length === 1)

  const replyRes = await api('PUT', `/farmer/reviews/${reviewId}/reply`, { token: farmer2Token, body: { reply: '感谢您的认可，欢迎再次品尝山池沃柑！' } })
  check('商家回复买家评价成功', replyRes.json?.code === 0 && replyRes.json.data.reply.includes('感谢您的认可'))
  const myReviews = await api('GET', '/reviews/my?size=50', { token: user1Token })
  const mine = (myReviews.json?.data?.list || []).find((r) => r.id === reviewId)
  check('我的评价中可看到商家文字回复', mine?.reply === '感谢您的认可，欢迎再次品尝山池沃柑！')

  /* ---------------- 5. 拒绝 / 取消 / 留言 / 反馈 / 地址 ---------------- */
  startSection('5. 其它互动功能')
  const order2 = await api('POST', '/orders', {
    token: user2Token,
    body: { productId: 3, quantity: 1, contactName: '林小满', contactPhone: '13900000006', address: '山池县清溪镇河滨路 66 号' },
  })
  const order2Id = order2.json?.data?.id
  check('消费者可再次提交采购意向', order2.json?.code === 0 && !!order2Id)
  const rejectRes = await api('PUT', `/farmer/orders/${order2Id}/reject`, { token: farmer2Token, body: { reason: '自动化测试：当前批次已售罄' } })
  check('农户可拒绝采购意向', rejectRes.json?.code === 0)
  const rejected = await api('GET', `/orders/${order2Id}`, { token: user2Token })
  check('拒绝后状态为 REJECTED 且带拒绝原因', rejected.json?.data?.status === 'REJECTED' && rejected.json?.data?.rejectReason?.includes('售罄'))
  const stock3 = await api('GET', '/products/3')
  check('拒绝订单不会扣减库存（仍为 90）', stock3.json?.data?.stock === 90)

  const order3 = await api('POST', '/orders', {
    token: user1Token,
    body: { productId: 12, quantity: 1, contactName: '小池', contactPhone: '13900000005', address: '山池县云岭镇溪头村 128 号' },
  })
  const order3Id = order3.json?.data?.id
  const cancelRes = await api('PUT', `/orders/${order3Id}/cancel`, { token: user1Token })
  check('买家可取消待确认的采购意向', cancelRes.json?.code === 0)
  const cancelled = await api('GET', `/orders/${order3Id}`, { token: user1Token })
  check('取消后订单状态为 CANCELLED', cancelled.json?.data?.status === 'CANCELLED')

  const msgCreate = await api('POST', '/products/6/messages', { token: user1Token, body: { content: '自动化测试咨询：水库鱼可以帮忙处理干净再发货吗？' } })
  const msgId = msgCreate.json?.data?.id
  check('消费者可针对商品发起在线咨询留言', msgCreate.json?.code === 0 && msgCreate.json?.data?.status === 'PENDING')
  const msgReply = await api('PUT', `/farmer/messages/${msgId}/reply`, { token: farmer3Token, body: { reply: '您好，可以免费代为处理干净，下单时备注即可。' } })
  check('农户可回复在线咨询留言', msgReply.json?.code === 0 && msgReply.json.data.status === 'REPLIED')
  const myMsgs = await api('GET', '/messages/my?size=50', { token: user1Token })
  const myMsg = (myMsgs.json?.data?.list || []).find((m) => m.id === msgId)
  check('我的留言可看到商家回复', myMsg?.reply?.includes('免费代为处理干净'))

  const addrRes = await api('POST', '/addresses', {
    token: user1Token,
    body: { recipient: '自动化测试收货人', phone: '13900000005', region: '山池县 云岭镇', detail: '测试路 1 号', isDefault: 0 },
  })
  const addrId = addrRes.json?.data?.id
  check('新增收货地址成功', addrRes.json?.code === 0 && !!addrId)
  await api('PUT', `/addresses/${addrId}/default`, { token: user1Token })
  const addrList = await api('GET', '/addresses', { token: user1Token })
  check('设为默认地址生效', addrList.json?.data?.find((a) => a.id === addrId)?.isDefault === 1)
  const addrDel = await api('DELETE', `/addresses/${addrId}`, { token: user1Token })
  check('删除收货地址成功', addrDel.json?.code === 0)

  const feedbackRes = await api('POST', '/feedback', { token: user1Token, body: { content: '自动化测试反馈：希望平台越来越好。', contact: '13900000005' } })
  const feedbackId = feedbackRes.json?.data?.id
  check('消费者提交意见反馈成功', feedbackRes.json?.code === 0 && !!feedbackId)
  const handleRes = await api('PUT', `/admin/feedbacks/${feedbackId}/handle`, { token: adminToken, body: { reply: '感谢您的反馈，我们会继续努力！' } })
  check('管理员回复意见反馈成功', handleRes.json?.code === 0 && handleRes.json.data.status === 'HANDLED')
  const myFeedback = await api('GET', '/feedback/my', { token: user1Token })
  check('我的反馈中可看到平台回复', myFeedback.json?.data?.find((f) => f.id === feedbackId)?.reply?.includes('继续努力'))

  const noticeRes = await api('POST', '/farmer/notices', { token: farmer1Token, body: { title: `自动化测试公告${suffix}`, content: '这是一条用于验证店铺公告增删改查的测试公告。' } })
  const noticeId = noticeRes.json?.data?.id
  check('农户可发布店铺公告', noticeRes.json?.code === 0 && !!noticeId)
  const shopRes = await api('GET', '/shops/2')
  check('店铺主页公开显示新公告', shopRes.json?.data?.notices?.some((n) => n.id === noticeId))
  const noticeDel = await api('DELETE', `/farmer/notices/${noticeId}`, { token: farmer1Token })
  check('农户可删除店铺公告', noticeDel.json?.code === 0)

  /* ---------------- 6. 管理端统计 ---------------- */
  startSection('6. 管理端数据统计')
  const statsRes = await api('GET', '/admin/stats', { token: adminToken })
  const stats = statsRes.json?.data
  check('管理员数据大屏接口返回 overview/categoryPie/monthlyOrders', statsRes.json?.code === 0 && stats?.overview && Array.isArray(stats?.categoryPie) && Array.isArray(stats?.monthlyOrders))
  check('分类占比饼图数据非空且包含 name/value', stats?.categoryPie?.length >= 3 && stats.categoryPie.every((i) => typeof i.name === 'string' && typeof i.value === 'number'))
  check('月度订单趋势返回近 6 个月数据', stats?.monthlyOrders?.length === 6 && stats.monthlyOrders.every((i) => typeof i.month === 'string' && typeof i.orders === 'number'))
  const userCount = stats?.overview?.userCount
  check('平台统计指标为数值（消费者/农户/商品/订单）', typeof userCount === 'number' && typeof stats.overview.farmerCount === 'number' && typeof stats.overview.productCount === 'number' && typeof stats.overview.orderCount === 'number')

  /* ---------------- 7. 清理：删除测试商品 ---------------- */
  startSection('7. 测试收尾')
  const delProduct = await api('DELETE', `/farmer/products/${newId}`, { token: farmer1Token })
  check('商家可删除无订单的测试商品', delProduct.json?.code === 0)
  const afterDel = await api('GET', `/products/${newId}`)
  check('删除后商品不再可访问（404）', afterDel.json?.code === 404)

  /* ---------------- 8. 管理端内容管理与其它互动 ---------------- */
  startSection('8. 管理端内容管理、封禁解封与点赞收藏')
  const banRes = await api('PUT', '/admin/users/6/status', { token: adminToken, body: { status: 0 } })
  check('管理员可封禁普通用户', banRes.json?.code === 0 && banRes.json.data.status === 0)
  const bannedLogin = await api('POST', '/auth/login', { body: { username: 'user2', password: '123456' } })
  check('被封禁用户无法登录（403）', bannedLogin.json?.code === 403, `code=${bannedLogin.json?.code}`)
  const unbanRes = await api('PUT', '/admin/users/6/status', { token: adminToken, body: { status: 1 } })
  check('管理员可解封用户', unbanRes.json?.code === 0 && unbanRes.json.data.status === 1)
  const unbannedLogin = await api('POST', '/auth/login', { body: { username: 'user2', password: '123456' } })
  check('解封后用户可以正常登录', unbannedLogin.json?.code === 0)

  const likedBefore = await api('GET', '/products/2')
  const like1 = await api('POST', '/products/2/like', { token: user1Token })
  check('消费者可点赞商品', like1.json?.code === 0 && typeof like1.json.data.liked === 'boolean')
  const like2 = await api('POST', '/products/2/like', { token: user1Token })
  check('再次点赞可取消，点赞数恢复', like2.json?.code === 0 && like2.json.data.liked === !like1.json.data.liked && like2.json.data.likes === likedBefore.json.data.likes)
  const fav1 = await api('POST', '/products/2/favorite', { token: user1Token })
  check('消费者可收藏商品', fav1.json?.code === 0 && typeof fav1.json.data.favorited === 'boolean')
  const fav2 = await api('POST', '/products/2/favorite', { token: user1Token })
  check('再次收藏可取消收藏', fav2.json?.code === 0 && fav2.json.data.favorited === !fav1.json.data.favorited)

  const catCreate = await api('POST', '/admin/categories', { token: adminToken, body: { name: `接口测试分类${suffix}`, icon: '🧪', sort: 9, status: 1 } })
  const catId = catCreate.json?.data?.id
  check('管理员可新增分类', catCreate.json?.code === 0 && !!catId)
  const catUpdate = await api('PUT', `/admin/categories/${catId}`, { token: adminToken, body: { name: `接口测试分类${suffix}改`, icon: '🧪', sort: 8, status: 0 } })
  check('管理员可编辑分类', catUpdate.json?.code === 0 && catUpdate.json.data.name === `接口测试分类${suffix}改` && catUpdate.json.data.status === 0)
  const catDel = await api('DELETE', `/admin/categories/${catId}`, { token: adminToken })
  check('管理员可删除空分类', catDel.json?.code === 0)

  const bannerCreate = await api('POST', '/admin/banners', { token: adminToken, body: { title: `接口测试轮播${suffix}`, image: '/assets/banners/banner-1.svg', link: '/products', sort: 9, status: 1 } })
  const bannerId = bannerCreate.json?.data?.id
  check('管理员可新增轮播图', bannerCreate.json?.code === 0 && !!bannerId)
  const bannerUpdate = await api('PUT', `/admin/banners/${bannerId}`, { token: adminToken, body: { title: `接口测试轮播${suffix}改`, image: '/assets/banners/banner-2.svg', link: '/news', sort: 8, status: 0 } })
  check('管理员可编辑轮播图', bannerUpdate.json?.code === 0 && bannerUpdate.json.data.status === 0)
  const bannerDel = await api('DELETE', `/admin/banners/${bannerId}`, { token: adminToken })
  check('管理员可删除轮播图', bannerDel.json?.code === 0)

  const newsCreate = await api('POST', '/admin/news', { token: adminToken, body: { title: `接口测试资讯${suffix}`, category: '农业科普', cover: '/assets/news/news-1.svg', summary: '接口测试摘要', content: '第一段测试正文。\n\n第二段测试正文。', author: '测试', status: 1 } })
  const newsId = newsCreate.json?.data?.id
  check('管理员可新增资讯', newsCreate.json?.code === 0 && !!newsId)
  const newsPublic = await api('GET', `/news/${newsId}`)
  check('新增资讯可被用户端查看', newsPublic.json?.code === 0 && newsPublic.json.data.title === `接口测试资讯${suffix}`)
  const newsUpdate = await api('PUT', `/admin/news/${newsId}`, { token: adminToken, body: { title: `接口测试资讯${suffix}改`, category: '助农新闻', cover: '/assets/news/news-2.svg', summary: '修改后的摘要', content: '修改后的正文。', author: '测试', status: 1 } })
  check('管理员可编辑资讯', newsUpdate.json?.code === 0 && newsUpdate.json.data.title === `接口测试资讯${suffix}改` && newsUpdate.json.data.category === '助农新闻')
  const newsDel = await api('DELETE', `/admin/news/${newsId}`, { token: adminToken })
  check('管理员可删除资讯', newsDel.json?.code === 0)
  const newsAfterDel = await api('GET', `/news/${newsId}`)
  check('删除后资讯不再可访问（404）', newsAfterDel.json?.code === 404)

  const summary = { time: new Date().toISOString(), base: BASE, total: passed + failed, passed, failed, results }
  const outDir = path.join(root, 'docs', 'test-results')
  fs.mkdirSync(outDir, { recursive: true })
  fs.writeFileSync(path.join(outDir, 'api-flow-result.json'), JSON.stringify(summary, null, 2), 'utf8')

  console.log(`\n==============================`)
  console.log(`接口流程测试完成：共 ${passed + failed} 项，通过 ${passed} 项，失败 ${failed} 项`)
  console.log(`结果已写入 docs/test-results/api-flow-result.json`)
  console.log(`==============================`)
  if (failed > 0) process.exitCode = 1
}

main().catch((e) => {
  console.error('测试脚本异常：', e)
  process.exit(1)
})
