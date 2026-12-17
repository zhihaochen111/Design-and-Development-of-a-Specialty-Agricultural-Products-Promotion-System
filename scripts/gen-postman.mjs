/**
 * 生成可供 Postman / Newman 直接运行的接口测试集合。
 * 运行：node scripts/gen-postman.mjs
 * 输出：docs/shanwei-agri.postman_collection.json
 */
import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..')

function req(name, method, urlPath, { token, body, tests = [], prerequest } = {}) {
  const header = []
  if (token) header.push({ key: 'Authorization', value: `Bearer {{${token}}}`, type: 'text' })
  if (body !== undefined) header.push({ key: 'Content-Type', value: 'application/json', type: 'text' })
  const request = {
    method,
    header,
    url: {
      raw: `{{baseUrl}}${urlPath}`,
      host: ['{{baseUrl}}'],
      path: urlPath.split('/').filter(Boolean).map((p) => decodeURIComponent(p)),
    },
  }
  if (body !== undefined) {
    request.body = { mode: 'raw', raw: JSON.stringify(body, null, 2), options: { raw: { language: 'json' } } }
  }
  const item = { name, request }
  if (prerequest?.length) {
    if (!Array.isArray(item.event)) item.event = []
    item.event.push({ listen: 'prerequest', script: { type: 'text/javascript', exec: prerequest } })
  }
  if (tests?.length) {
    if (!Array.isArray(item.event)) item.event = []
    item.event.push({ listen: 'test', script: { type: 'text/javascript', exec: tests } })
  }
  return item
}

const loginTest = (varName, role) =>
  [
    'pm.test("HTTP 200", () => pm.response.to.have.status(200));',
    'const j = pm.response.json();',
    'pm.test("业务 code = 0", () => pm.expect(j.code).to.eql(0));',
    'pm.test("返回 token 且用户角色正确", () => { pm.expect(j.data.token).to.be.a("string"); pm.expect(j.data.token.length).to.be.above(20); pm.expect(j.data.user.role).to.eql("' + role + '"); });',
    'pm.test("返回用户不包含密码字段", () => { pm.expect(j.data.user).to.not.have.property("password"); });',
    `pm.collectionVariables.set("${varName}", j.data.token);`
  ]

const listTest = [
  'pm.test("HTTP 200", () => pm.response.to.have.status(200));',
  'const j = pm.response.json();',
  'pm.test("统一响应体 code=0、message=success、含 data", () => { pm.expect(j.code).to.eql(0); pm.expect(j.message).to.eql("success"); pm.expect(j).to.have.property("data"); });',
  'const d = j.data;',
  'pm.test("分页结构完整（list/total/page/size/pages）", () => { pm.expect(d.list).to.be.an("array"); pm.expect(d.total).to.be.a("number"); pm.expect(d.page).to.eql(1); pm.expect(d.size).to.eql(3); pm.expect(d.pages).to.be.a("number"); });',
  'pm.test("分页返回 3 条、共 15 款在售商品", () => { pm.expect(d.list).to.have.lengthOf(3); pm.expect(d.total).to.eql(15); });',
  'pm.test("商品字段齐全且类型正确", () => { const p = d.list[0]; const types = { id: "number", name: "string", subtitle: "string", cover: "string", price: "number", unit: "string", origin: "string", stock: "number", sales: "number", views: "number", likes: "number", categoryName: "string", shopName: "string", auditStatus: "string", status: "string" }; Object.entries(types).forEach(([k, t]) => pm.expect(typeof p[k], k).to.eql(t)); pm.expect(p.images).to.be.an("array"); });',
  'pm.test("仅展示审核通过且上架的商品", () => { d.list.forEach(p => { pm.expect(p.auditStatus).to.eql("APPROVED"); pm.expect(p.status).to.eql("ON_SALE"); }); });',
  'pm.collectionVariables.set("sampleProductId", d.list[0].id);'
]

const collection = {
  info: {
    _postman_id: 'b7f0b4b0-shanwei-agri-api',
    name: '汕尾优选 · 特色农产品推广系统 API 测试',
    description:
      '基于 Spring Boot 的汕尾地区特色农产品推广系统接口测试集合。\n' +
      '使用方式：导入 Postman 或运行 `newman run docs/shanwei-agri.postman_collection.json`。\n' +
      '请先启动后端并导入 sql/schema.sql 与 sql/data.sql 演示数据；集合会自动完成登录、商品查询 JSON 格式断言、商家发布→管理员审核→用户端可见的数据一致性验证等。',
    schema: 'https://schema.getpostman.com/json/collection/v2.1.0/collection.json',
  },
  item: [
    {
      name: '01 认证与权限',
      item: [
        req('管理员登录', 'POST', '/auth/login', {
          body: { username: 'admin', password: 'admin123' },
          tests: loginTest('adminToken', 'ADMIN'),
        }),
        req('农户登录（farmer1）', 'POST', '/auth/login', {
          body: { username: 'farmer1', password: '123456' },
          tests: loginTest('farmerToken', 'FARMER'),
        }),
        req('消费者登录（user1）', 'POST', '/auth/login', {
          body: { username: 'user1', password: '123456' },
          tests: loginTest('consumerToken', 'CONSUMER'),
        }),
        req('错误密码登录应失败', 'POST', '/auth/login', {
          body: { username: 'user1', password: 'wrong-password' },
          tests: ['const j = pm.response.json();', 'pm.test("业务 code = 400", () => pm.expect(j.code).to.eql(400));', 'pm.test("不返回 token", () => pm.expect(j.data).to.be.oneOf([null, undefined]));'],
        }),
        req('未登录访问受保护接口返回 401', 'GET', '/farmer/stats/overview', {
          tests: ['const j = pm.response.json();', 'pm.test("业务 code = 401", () => pm.expect(j.code).to.eql(401));'],
        }),
        req('消费者访问商家接口返回 403', 'GET', '/farmer/stats/overview', {
          token: 'consumerToken',
          tests: ['const j = pm.response.json();', 'pm.test("业务 code = 403", () => pm.expect(j.code).to.eql(403));'],
        }),
      ],
    },
    {
      name: '02 商品查询接口测试（JSON 格式断言）',
      item: [
        req('商品列表：分页与 JSON 结构', 'GET', '/products?page=1&size=3', { tests: listTest }),
        req('商品搜索：关键字「脐橙」', 'GET', '/products?keyword=' + encodeURIComponent('脐橙'), {
          tests: [
            'const j = pm.response.json();',
            'pm.test("搜索成功且命中脐橙", () => { pm.expect(j.code).to.eql(0); pm.expect(j.data.total).to.be.at.least(1); pm.expect(j.data.list.some(p => p.name.includes("脐橙"))).to.eql(true); });',
          ],
        }),
        req('商品筛选：水产分类按价格升序', 'GET', '/products?categoryId=1&sort=priceAsc&size=20', {
          tests: [
            'const d = pm.response.json().data;',
            'pm.test("全部为水产分类", () => { pm.expect(d.list.length).to.be.above(0); d.list.forEach(p => pm.expect(p.categoryName).to.eql("水产")); });',
            'pm.test("价格升序有效", () => { const prices = d.list.map(p => p.price); pm.expect(prices).to.eql([...prices].sort((a,b) => a-b)); });',
          ],
        }),
        req('商品详情：产品/店铺/溯源/评分', 'GET', '/products/{{sampleProductId}}', {
          tests: [
            'const j = pm.response.json(); const d = j.data;',
            'pm.test("详情返回完整结构", () => { pm.expect(j.code).to.eql(0); pm.expect(d.id).to.eql(Number(pm.collectionVariables.get("sampleProductId"))); pm.expect(d.name).to.be.a("string"); pm.expect(d.price).to.be.a("number"); });',
            'pm.test("包含店铺信息与溯源档案", () => { pm.expect(d.farmer.shopName).to.be.a("string"); pm.expect(d.trace.origin).to.be.a("string").and.not.empty; pm.expect(d.trace.fertilizer).to.be.a("string").and.not.empty; });',
            'pm.test("包含评价统计（数字）", () => { pm.expect(d.reviewCount).to.be.a("number"); pm.expect(d.avgRating).to.be.a("number"); });',
            'pm.test("农户对象不暴露密码", () => pm.expect(d.farmer).to.not.have.property("password"));',
          ],
        }),
        req('商品溯源档案查询', 'GET', '/products/{{sampleProductId}}/trace', {
          tests: [
            'const j = pm.response.json();',
            'pm.test("返回产地、生长环境、施肥记录与质检报告", () => { pm.expect(j.code).to.eql(0); pm.expect(j.data.origin).to.be.a("string").and.not.empty; pm.expect(j.data.environment).to.be.a("string").and.not.empty; pm.expect(j.data.fertilizer).to.be.a("string").and.not.empty; pm.expect(j.data.qualityReport).to.be.a("string").and.not.empty; });',
          ],
        }),
        req('商品评价仅公开审核通过的内容', 'GET', '/products/{{sampleProductId}}/reviews?page=1&size=10', {
          tests: [
            'const d = pm.response.json().data;',
            'pm.test("评价列表结构正确", () => { pm.expect(d.list).to.be.an("array"); pm.expect(d.total).to.be.a("number"); });',
            'pm.test("所有公开评价均为 APPROVED", () => d.list.forEach(r => pm.expect(r.status).to.eql("APPROVED")));',
          ],
        }),
      ],
    },
    {
      name: '03 数据一致性：商家发布 → 审核 → 用户端可见',
      item: [
        req('商家发布农产品（进入待审核）', 'POST', '/farmer/products', {
          token: 'farmerToken',
          body: {
            categoryId: 2,
            name: '{{testProductName}}',
            subtitle: 'Postman 自动化测试商品',
            cover: '/assets/products/p01.svg',
            images: ['/assets/products/p01.svg'],
            price: 19.9,
            unit: '2斤装',
            origin: '汕尾市赤石镇测试果园',
            stock: 66,
            description: '用于验证商家发布商品后用户端能否及时展示。',
            status: 'ON_SALE',
            trace: {
              origin: '汕尾市赤石镇测试果园',
              environment: '测试用生长环境',
              fertilizer: '腐熟农家肥',
              irrigation: '山泉灌溉',
              pestControl: '物理防治',
              harvestTime: '当季现摘',
              qualityReport: 'SC-TEST-POSTMAN-001',
              description: 'Postman 测试溯源',
              images: [],
            },
          },
          prerequest: ['const name = "汕尾测试脆柿" + Date.now().toString().slice(-6);', 'pm.collectionVariables.set("testProductName", name);'],
          tests: [
            'const j = pm.response.json();',
            'pm.test("发布成功且默认待审核", () => { pm.expect(j.code).to.eql(0); pm.expect(j.data.id).to.be.a("number"); pm.expect(j.data.auditStatus).to.eql("PENDING"); });',
            'pm.test("溯源档案随商品保存", () => pm.expect(j.data.trace.fertilizer).to.eql("腐熟农家肥"));',
            'pm.collectionVariables.set("testProductId", j.data.id);',
          ],
        }),
        req('待审核期间用户端搜索不到', 'GET', '/products?keyword={{testProductName}}', {
          tests: ['const j = pm.response.json();', 'pm.test("用户端 total = 0", () => { pm.expect(j.code).to.eql(0); pm.expect(j.data.total).to.eql(0); });'],
        }),
        req('管理员审核通过该商品', 'PUT', '/admin/products/{{testProductId}}/audit', {
          token: 'adminToken',
          body: { status: 'APPROVED', remark: 'Postman 测试：审核通过' },
          tests: ['const j = pm.response.json();', 'pm.test("审核通过成功", () => { pm.expect(j.code).to.eql(0); pm.expect(j.data.auditStatus).to.eql("APPROVED"); });'],
        }),
        req('用户端刷新即可搜索到该商品', 'GET', '/products?keyword={{testProductName}}', {
          tests: [
            'const j = pm.response.json();',
            'pm.test("用户端可见且与发布信息一致", () => { pm.expect(j.data.total).to.eql(1); const p = j.data.list[0]; pm.expect(p.name).to.eql(pm.collectionVariables.get("testProductName")); pm.expect(p.price).to.eql(19.9); pm.expect(p.stock).to.eql(66); pm.expect(p.categoryName).to.eql("水果"); });',
          ],
        }),
        req('商家修改库存为 77', 'PUT', '/farmer/products/{{testProductId}}/stock', {
          token: 'farmerToken',
          body: { stock: 77 },
          tests: ['const j = pm.response.json();', 'pm.test("库存修改成功", () => { pm.expect(j.code).to.eql(0); pm.expect(j.data.stock).to.eql(77); });'],
        }),
        req('用户端刷新看到最新库存', 'GET', '/products/{{testProductId}}', {
          tests: ['const j = pm.response.json();', 'pm.test("用户端库存为 77，数据一致", () => { pm.expect(j.code).to.eql(0); pm.expect(j.data.stock).to.eql(77); });'],
        }),
        req('清理：删除测试商品', 'DELETE', '/farmer/products/{{testProductId}}', {
          token: 'farmerToken',
          tests: ['const j = pm.response.json();', 'pm.test("删除成功", () => pm.expect(j.code).to.eql(0));'],
        }),
        req('删除后商品详情返回 404', 'GET', '/products/{{testProductId}}', {
          tests: ['const j = pm.response.json();', 'pm.test("商品已不可访问", () => pm.expect(j.code).to.eql(404));'],
        }),
      ],
    },
    {
      name: '04 采购意向流程',
      item: [
        req('消费者提交采购意向', 'POST', '/orders', {
          token: 'consumerToken',
          body: {
            productId: 5,
            quantity: 1,
            contactName: '小池',
            contactPhone: '13900000005',
            address: '汕尾市赤石镇溪头村 128 号',
            remark: 'Postman 自动化测试采购意向',
          },
          tests: [
            'const j = pm.response.json();',
            'pm.test("生成待确认订单", () => { pm.expect(j.code).to.eql(0); pm.expect(j.data.status).to.eql("PENDING"); pm.expect(j.data.totalAmount).to.eql(32.8); });',
            'pm.collectionVariables.set("orderId", j.data.id);',
          ],
        }),
        req('查询订单详情', 'GET', '/orders/{{orderId}}', {
          token: 'consumerToken',
          tests: ['const j = pm.response.json();', 'pm.test("订单详情可查询", () => { pm.expect(j.code).to.eql(0); pm.expect(j.data.productName).to.eql("生态沃柑"); });'],
        }),
        req('消费者取消采购意向', 'PUT', '/orders/{{orderId}}/cancel', {
          token: 'consumerToken',
          tests: ['const j = pm.response.json();', 'pm.test("取消成功", () => pm.expect(j.code).to.eql(0));'],
        }),
        req('取消后状态为 CANCELLED', 'GET', '/orders/{{orderId}}', {
          token: 'consumerToken',
          tests: ['const j = pm.response.json();', 'pm.test("订单状态为 CANCELLED", () => { pm.expect(j.code).to.eql(0); pm.expect(j.data.status).to.eql("CANCELLED"); });'],
        }),
      ],
    },
    {
      name: '05 数据统计',
      item: [
        req('农户统计概览', 'GET', '/farmer/stats/overview', {
          token: 'farmerToken',
          tests: [
            'const d = pm.response.json().data;',
            'pm.test("返回浏览量、订单成交量、在售商品等统计", () => { pm.expect(d.views).to.be.a("number"); pm.expect(d.orderCount).to.be.a("number"); pm.expect(d.onSaleCount).to.be.a("number"); pm.expect(d.totalSales).to.be.a("number"); });',
          ],
        }),
        req('农户近 7 日趋势', 'GET', '/farmer/stats/trend?days=7', {
          token: 'farmerToken',
          tests: [
            'const d = pm.response.json().data;',
            'pm.test("返回 7 天 labels/views/orders 数组", () => { pm.expect(d.labels).to.have.lengthOf(7); pm.expect(d.views).to.have.lengthOf(7); pm.expect(d.orders).to.have.lengthOf(7); });',
          ],
        }),
        req('管理员数据大屏', 'GET', '/admin/stats', {
          token: 'adminToken',
          tests: [
            'const j = pm.response.json(); const d = j.data;',
            'pm.test("包含平台概览、分类占比饼图与月度订单趋势", () => { pm.expect(j.code).to.eql(0); pm.expect(d.overview).to.be.an("object"); pm.expect(d.categoryPie).to.be.an("array").and.not.empty; pm.expect(d.monthlyOrders).to.have.lengthOf(6); });',
            'pm.test("分类占比项包含 name/value", () => d.categoryPie.forEach(i => { pm.expect(i.name).to.be.a("string"); pm.expect(i.value).to.be.a("number"); }));',
          ],
        }),
      ],
    },
  ],
  variable: [
    { key: 'baseUrl', value: 'http://127.0.0.1:8080/api', type: 'string' },
    { key: 'adminToken', value: '', type: 'string' },
    { key: 'farmerToken', value: '', type: 'string' },
    { key: 'consumerToken', value: '', type: 'string' },
    { key: 'sampleProductId', value: '', type: 'string' },
    { key: 'testProductName', value: '', type: 'string' },
    { key: 'testProductId', value: '', type: 'string' },
    { key: 'orderId', value: '', type: 'string' },
  ],
}

const out = path.join(root, 'docs', 'shanwei-agri.postman_collection.json')
fs.mkdirSync(path.dirname(out), { recursive: true })
fs.writeFileSync(out, JSON.stringify(collection, null, 2), 'utf8')
console.log('Postman collection generated:', out)
