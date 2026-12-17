# 汕尾优选 · 系统测试报告

**项目名称**：基于 Spring Boot 的汕尾地区特色农产品推广系统  
**测试日期**：2026-12-17  
**测试结论**：全部计划测试通过，无遗留阻塞性缺陷。

## 1. 测试概述

本报告记录系统在前后端联调完成后，围绕毕业设计「系统测试要求」以及主要业务流程开展的接口测试、数据一致性测试和界面端到端测试。

毕业设计要求中的两项测试重点：

1. **数据一致性测试**：验证商家发布产品后，用户端能否及时刷新展示；
2. **接口测试**：使用 Postman 测试商品查询接口返回的 JSON 数据格式是否正确。

本次测试对上述两项均做了自动化验证，并额外覆盖了登录鉴权、采购意向、评价、留言、地址、反馈、店铺公告、数据统计及管理端内容管理等流程。

## 2. 测试环境

| 项目 | 版本 / 配置 |
| --- | --- |
| 操作系统 | Windows（Administrator，本地开发环境） |
| JDK | Eclipse Temurin 17.0.21.1 |
| 构建工具 | Maven 3.9.9 |
| 框架 | Spring Boot 3.3.5 / MyBatis-Plus 3.5.7 |
| 数据库 | MySQL 8.0.44（127.0.0.1:3306，shanwei_agri） |
| 前端 | Vue 3.5.47、Vite 6.4.6、Element Plus 2.14.9、ECharts 5.6.0 |
| 浏览器（E2E） | Playwright Chromium Headless Shell 160.0.8195.19 |
| 接口测试 | Node.js 24.13.0 原生 `fetch` 脚本；Newman 6.2.3 运行 Postman v2.1 集合 |
| 页面测试 | Playwright 1.66.0（Chromium） |
| 后端地址 / 前端地址 | `http://127.0.0.1:8080` / `http://127.0.0.1:5173`（Vite 代理 `/api`、`/uploads`） |

测试前数据库使用 `sql/schema.sql` 与 `sql/data.sql` 重新初始化，保证结果基于同一份演示数据。

## 3. 测试范围与需求对照

### 3.1 功能需求覆盖

| 需求模块 | 功能点 | 实现位置 | 验证方式与结果 |
| --- | --- | --- | --- |
| 用户端 | 分类 / 关键字 / 轮播图浏览 | `PublicController`、`ProductController`、`Home.vue`、`ProductList.vue` | 接口测试 + 页面截图（首页、商品列表） |
| 用户端 | 商品详情、收藏、点赞 | `ProductController`、`ProductDetail.vue` | API 流程测试通过；页面截图 |
| 用户端 | 对购买过的农产品图文评价 | `ReviewController`、`OrdersPanel.vue` | API 流程测试：完成订单 → 评价 → 审核 → 可见 → 商家回复 |
| 用户端 | 采购意向订单、状态查看 | `OrderController`、`OrdersPanel.vue` | API 流程测试；页面截图 |
| 用户端 | 收货地址 / 个人信息 / 我的收藏 | `AddressController`、`AuthController`、`FavoriteController`、`UserCenterLayout.vue` | API 流程测试；页面截图 |
| 用户端 | 溯源信息查看 | `ProductController#trace`、`ProductDetail.vue` | API 断言产地/环境/施肥/质检；页面截图 |
| 用户端 | 咨询留言、我的留言 | `MessageController`、`MessagesPanel.vue` | API 流程测试（提问 → 回复 → 我的留言可见） |
| 用户端 | 资讯浏览 | `PublicController`、`NewsList.vue`、`NewsDetail.vue` | API + 页面截图 |
| 用户端 | 我的评价管理（含商家回复） | `ReviewController#my`、`ReviewsPanel.vue` | API 流程测试通过 |
| 商家端 | 商品发布（多图）、上下架、库存修改 | `FarmerProductController`、`ProductForm.vue`、`ImageUpload.vue` | API + UI E2E（真实上传封面 SVG、填写表单、发布） |
| 商家端 | 订单处理（接单/拒绝）、联系客户 | `FarmerOrderController`、`Orders.vue` | API 流程测试；页面截图（电话 `tel:` 链接） |
| 商家端 | 浏览量 / 订单成交量 ECharts 折线图 | `FarmerStatsController`、`Dashboard.vue` | API 断言 + 页面截图 |
| 商家端 | 溯源信息录入 / 维护 | `ProductService#saveTrace`、`ProductForm.vue` | API 发布时写入溯源并回读；UI E2E 填写溯源字段 |
| 商家端 | 留言中心（咨询 + 评价回复） | `FarmerMessageController`、`FarmerReviewController`、`Messages.vue` | API 流程测试 + 页面截图 |
| 商家端 | 店铺公告 | `FarmerNoticeController`、`Notices.vue` | API 流程测试；页面截图 |
| 管理员端 | 用户管理（封禁/解封） | `AdminController#changeUserStatus`、`Users.vue` | API 流程测试：封禁后登录 403、解封后可登录 |
| 管理员端 | 农户资质审核 | `AdminController#auditFarmer`、`Farmers.vue` | 接口存在/鉴权 + 页面截图；演示数据含待审核申请 |
| 管理员端 | 商品审核 | `AdminController#auditProduct`、`Products.vue` | API + UI E2E（管理员审核后用户端可见） |
| 管理员端 | 分类 / 轮播图 / 资讯管理 | `AdminController`、`Categories.vue`、`Banners.vue`、`News.vue` | API 流程测试（增删改查）+ 页面截图 |
| 管理员端 | 评价审核、意见反馈处理 | `AdminController`、`Reviews.vue`、`Feedbacks.vue` | API 流程测试 + 页面截图 |
| 管理员端 | 数据大屏（分类饼图、月度订单折线图） | `AdminController#stats`、`admin/Dashboard.vue` | API 数据结构断言 + 页面截图 |

### 3.2 系统测试要求对照

| 毕业设计要求 | 本次测试做法 | 结果 |
| --- | --- | --- |
| 数据一致性测试：验证商家发布产品后，用户端能否及时刷新展示 | ① 接口层：商家发布 → 待审核时用户端不可见 → 管理员审核通过 → 用户端查询可见 → 修改库存 → 用户端读取最新库存 → 下架不可见 → 重新上架恢复可见；② UI 层：商家在页面真实填写并上传封面发布商品 → 管理员审核 → 消费者在搜索页刷新即可看到新卡片，名称/价格/库存一致 | 通过（API 13 项、UI E2E 13 项均通过） |
| 接口测试：使用 Postman 测试商品查询接口返回的 JSON 数据格式是否正确 | 在 Postman v2.1 测试集合中对 `GET /api/products`、搜索/筛选/详情/溯源/评价等接口编写断言，并使用 Newman 实际运行 | 通过（27 个请求、49 个断言全部通过） |

## 4. 测试方法与工具

1. **Postman 接口测试集合**：`docs/shanwei-agri.postman_collection.json`，由 `scripts/gen-postman.mjs` 生成，可在 Postman 中导入，也可用 Newman 命令行运行。
2. **Node.js 接口流程测试**：`scripts/api-flow-test.mjs`，使用 Node 18+ 原生 `fetch`，不依赖额外 npm 包；自动串联登录、发布、审核、下单、接单、完成、评价、审核、回复、留言、地址、反馈、公告、统计与内容管理等完整业务流程，共 100 项断言。
3. **Playwright 界面 E2E 测试**：使用 Playwright 驱动 Chromium，模拟商家在表单中填写商品信息、上传封面图片并发布，管理员审核，消费者刷新页面查看商品；同时收集浏览器控制台错误与失败请求。
4. **页面走查与截图**：使用 Playwright 以 1440×950（桌面）和 390×844（移动端）视口遍历 40+ 个路由，保存截图并收集控制台错误/警告。
5. **构建验证**：`mvn -DskipTests package` 与 `npm run build` 均成功。

## 5. 测试结果汇总

| 序号 | 测试内容 | 用例 / 断言规模 | 通过 | 失败 | 结果文件 |
| --- | --- | --- | --- | --- | --- |
| 1 | 登录认证与角色权限 | 9 项 | 9 | 0 | `docs/test-results/api-flow-result.json` |
| 2 | 商品查询接口 JSON 格式 | 17 项 | 17 | 0 | 同上 |
| 3 | 数据一致性：商家发布 → 审核 → 用户端可见 | 13 项 | 13 | 0 | 同上 |
| 4 | 采购意向业务闭环 | 18 项 | 18 | 0 | 同上 |
| 5 | 其它互动功能（拒绝/取消/留言/地址/反馈/公告） | 18 项 | 18 | 0 | 同上 |
| 6 | 管理端数据统计 | 4 项 | 4 | 0 | 同上 |
| 7 | 测试收尾（清理测试商品、404 校验） | 2 项 | 2 | 0 | 同上 |
| 8 | 管理端内容管理、封禁解封、点赞收藏 | 19 项 | 19 | 0 | 同上 |
| 9 | Postman / Newman 集合 | 27 请求、49 断言 | 49 | 0 | `docs/test-results/postman-newman-summary.json`、`postman-newman-cli.txt` |
| 10 | 数据一致性 UI E2E（Playwright） | 13 项 | 13 | 0 | `docs/test-results/ui-e2e-result.json` |
| 11 | 页面走查（桌面 + 移动端） | 49 张页面截图、全路由遍历 | 通过 | 0 | `docs/screenshots/` |
| 12 | 前后端构建 | Maven package / Vite build | 通过 | 0 | 命令输出 |
| 13 | 单端口 Jar 部署验证（前端 + 接口同端口 8080） | 桌面 + 移动端冒烟检查 | 通过 | 0 | 本轮实测（见 6.5 节） |

> 说明：`docs/test-results/postman-newman-summary.json` 为脱敏后的摘要，不含登录 Token 或密码；原始 Newman JSON 报告在本地生成后未提交到仓库。

## 6. 重点测试记录

### 6.1 商品查询接口 JSON 格式测试（Postman / Newman）

测试请求：

```
GET http://127.0.0.1:8080/api/products?page=1&size=3
```

实际响应顶层结构：

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "list": [],
    "total": 15,
    "page": 1,
    "size": 3,
    "pages": 5
  }
}
```

Postman 测试脚本中对 JSON 格式的主要断言（均通过）：

- HTTP 状态码 200；业务 `code = 0`；`message = "success"`；
- `data` 包含 `list / total / page / size / pages`，`list` 为数组，`page=1`、`size=3`、`total=15`、`pages=5`；
- 单条商品字段类型：
  - `id`、`price`、`stock`、`sales`、`views`、`likes`、`recommend` 为 number；
  - `name`、`subtitle`、`cover`、`unit`、`origin`、`categoryName`、`shopName`、`auditStatus`、`status` 为 string；
  - `images` 为 array；
  - `price` 为数值类型而非字符串；
- 列表内每条记录均满足 `auditStatus = APPROVED`、`status = ON_SALE`；
- 关键字搜索「脐橙」：`total ≥ 1` 且结果名称包含「脐橙」；
- 分类筛选 `categoryId=1&sort=priceAsc`：全部为「水产」，价格序列 `36, 42, 49.9, 58, 68` 单调递增；
- 商品详情：`data.id` 与列表首个商品一致，包含 `farmer.shopName`、`trace.origin`、`trace.fertilizer`、`reviewCount`（number）、`avgRating`（number），且 `farmer` 对象不包含 `password`；
- 溯源接口：返回产地、生长环境、施肥记录与质量检测报告字段；
- 商品评价列表：仅返回 `status = APPROVED` 的评价。

Newman 运行统计：

| 指标 | 数量 |
| --- | --- |
| iterations | 1 |
| requests | 27 |
| test-scripts | 27 |
| prerequest-scripts | 1 |
| assertions | 49（失败 0） |
| 平均响应时间 | 约 19 ms |

截图与文件：

- 测试集合：`docs/shanwei-agri.postman_collection.json`
- 脱敏结果：`docs/test-results/postman-newman-summary.json`
- CLI 输出：`docs/test-results/postman-newman-cli.txt`

### 6.2 数据一致性测试

#### （1）接口层验证

以演示数据中 `farmer1` 账号发布测试商品「汕尾测试脆柿」为例（完整断言见 `docs/test-results/api-flow-result.json` 第 3 节）：

1. 商家调用 `POST /farmer/products` 发布商品（价格 19.9、库存 66、状态 `ON_SALE`，并填写溯源档案）→ 返回 `auditStatus = PENDING`；
2. 用户端调用 `GET /products?keyword=汕尾测试脆柿...` → `total = 0`，直接访问详情返回 404 —— **未审核商品不会提前展示**；
3. 管理员调用 `PUT /admin/products/{id}/audit`，`status = APPROVED`；
4. 用户端再次查询 → `total = 1`，返回的商品 id、名称、价格 19.9、分类「水果」、封面图与商家发布一致，库存 66；
5. 商家调用 `PUT /farmer/products/{id}/stock` 修改库存为 77 → 用户端刷新详情显示库存 77；
6. 商家下架（`OFF_SHELF`）→ 用户端搜索 `total = 0`；重新上架（`ON_SALE`）→ 搜索 `total = 1`；
7. 测试结束删除测试商品 → 用户端详情返回 404。

#### （2）界面端到端验证（Playwright）

真实浏览器操作路径：

1. **商家端**：在登录页以 `farmer1` 登录 → 进入「发布农产品」表单 → 选择分类「水果」→ 填写名称、卖点、价格 29.9、单位、产地、库存 88、图文详情、部分溯源字段 → 通过页面封面上传控件上传本地 SVG 文件（`POST /api/upload` 返回 200）→ 点击「发布农产品」→ 自动跳转商品管理列表，新商品显示为「待审核」；
2. **审核前**：管理端接口按待审核状态查到该商品；用户端接口查询 `total = 0`；消费者在浏览器搜索页（登录状态 `user1`）看不到该商品；
3. **管理员审核**：调用 `PUT /admin/products/{id}/audit`，`status = APPROVED` 成功；
4. **用户端刷新**：消费者端执行浏览器页面刷新（`reload`）后，页面立即出现该商品卡片，名称为 `E2E测试脆柿…`，价格 `¥29.90 /2斤装`，库存 88，与商家发布填写内容一致；
5. **清理**：删除测试商品后用户端搜索 `total = 0`。

E2E 结果：**13 项检查全部通过，浏览器控制台错误 0 条**。

流程截图：

| 步骤 | 截图 |
| --- | --- |
| 商家在页面填写并上传封面 | [50-e2e-publish-form.png](screenshots/50-e2e-publish-form.png) |
| 商品管理列表显示「待审核」 | [51-e2e-farmer-products-pending.png](screenshots/51-e2e-farmer-products-pending.png) |
| 审核前消费者搜索不到该商品 | [52-e2e-consumer-before-audit.png](screenshots/52-e2e-consumer-before-audit.png) |
| 审核通过后消费者刷新即可看到 | [53-e2e-consumer-after-audit.png](screenshots/53-e2e-consumer-after-audit.png) |

### 6.3 Node.js 接口流程测试（100 项断言）

`scripts/api-flow-test.mjs` 共运行 100 项断言，全部通过，分为 8 个部分：

| 部分 | 断言数 | 结果 | 主要内容 |
| --- | --- | --- | --- |
| 1. 登录认证与角色权限 | 9 | 通过 | 三种角色登录、`/auth/me`、不含密码、未登录 401、越权 403、错误密码 |
| 2. 商品查询接口 JSON 格式 | 17 | 通过 | 分页结构、字段类型、价格数值、数组类型、仅展示审核通过+上架、搜索、分类、排序、详情、溯源、评价 |
| 3. 数据一致性 | 13 | 通过 | 发布 → 待审核不可见 → 审核 → 用户端可见 → 改库存 → 下架/上架 → 删除 |
| 4. 采购意向业务闭环 | 18 | 通过 | 下单金额、非本店不可接单、接单扣库存与加销量、确认完成、评价、防重复评价、审核、商家回复、我的评价 |
| 5. 其它互动功能 | 18 | 通过 | 拒绝（不扣库存）、取消、咨询留言及回复、地址增删改与默认、意见反馈与平台回复、店铺公告 |
| 6. 管理端数据统计 | 4 | 通过 | 大屏结构、分类饼图数据、近 6 个月趋势、数值类型 |
| 7. 测试收尾 | 2 | 通过 | 删除无订单测试商品、删除后 404 |
| 8. 管理端内容管理与其它 | 19 | 通过 | 封禁/解封用户、点赞/取消、收藏/取消、分类/轮播图/资讯增删改查 |
| **合计** | **100** | **100 通过 / 0 失败** | |

原始结果：

- `docs/test-results/api-flow-result.json`（结构化结果，含每项名称、所属部分、是否通过与详情）
- `docs/test-results/api-flow-cli.txt`（命令行输出）

### 6.4 页面走查与响应式验证

使用 Playwright Chromium 分别以桌面视口（1440×950）和移动视口（390×844）遍历页面：

- 桌面视口：用户端首页、商品列表、商品详情、店铺、资讯列表/详情、登录/注册、个人中心订单/收藏/留言/评价/地址/资料/反馈/入驻申请，商家端数据统计/商品管理/发布表单/订单/留言中心（咨询与评价）/公告/设置，管理员端数据大屏/用户/农户审核/商品审核/分类/轮播图/资讯/评价审核/意见反馈。
- 移动视口：首页、商品列表、商品详情、我的订单、我的收藏、收货地址、登录页、商家端数据统计与商品管理。
- 走查结果：**控制台错误 0 条、Vue 警告 0 条**；共保存 49 张页面截图，见 `docs/screenshots/`。
- 构建验证：`mvn -B -q -DskipTests package` 成功生成可执行 Jar；`npm run build` 成功生成 `frontend/dist`。

### 6.5 单端口 Jar 部署验证

为方便答辩演示与从电脑本地磁盘运行，最终版本将前端 `dist` 一并打入后端 Jar（Spring Boot 托管静态资源，history 路由回退到 `index.html`）。2026-12-17 把该 Jar 复制到本地磁盘后单独启动（不启动 Vite），使用 Playwright 访问 `http://127.0.0.1:8080` 验证：

- 首页：标题为「首页 · 汕尾优选」，品牌显示「汕尾优选」，首页渲染 8 张商品卡片；
- 直接访问 `http://127.0.0.1:8080/products/1`：正常显示「汕尾脐橙」详情（history 路由回退生效）；
- 管理员通过登录页登录后进入数据大屏：标题显示「汕尾优选 · 平台数据大屏」，页面渲染 2 个 ECharts 画布；刷新 `/admin/products` 可正常显示 8 行商品表格；
- 移动视口（390×844）：首页品牌为「汕尾优选」，底部 Tab 导航可见；
- 以上访问控制台错误 0 条，请求失败 0 条；
- 接口流程测试与 Postman 测试在本轮单端口服务上重新运行：100/100、49/49 断言全部通过。

相关文件：`backend/src/main/java/com/shanwei/agri/controller/SpaForwardController.java`、`backend/pom.xml` 中的 `copy-frontend-dist` 资源复制执行；使用说明见 `docs/使用说明书.md`。

## 7. 测试过程中发现并处理的问题

以下问题在联调 / 测试阶段被发现并已在最终代码中处理或规避：

| 问题 | 处理 |
| --- | --- |
| 新增 / 编辑商品后旧的审核备注可能残留 | 对商品 `auditRemark` 使用 MyBatis-Plus `FieldStrategy.ALWAYS` 更新策略，农户重新提交时清空审核备注 |
| 文档种子数据 `data.sql` 中溯源记录末尾多一个逗号导致 `INSERT trade_order` 语法错误 | 修正为分号，重新导入 `schema.sql + data.sql` 验证通过（360 条浏览日志等全部导入） |
| Postman 初始测试脚本将断言对象误加入 `exec`、以及数字 id 与字符串变量比较方式不当 | 修正 `scripts/gen-postman.mjs` 生成逻辑与断言类型后重新运行，49 个断言全部通过（属于测试脚本问题，非系统缺陷） |
| Playwright 使用系统自带 Edge 时出现 `locator.fill` 的驱动兼容错误 | 安装 Playwright 自带 Chromium 后 E2E 稳定通过（属于测试环境问题） |

## 8. 结论与遗留风险

### 8.1 结论

- 需求中的用户端九项、商家端六项、管理员端四项功能均已实现并有对应的页面与接口；
- 「数据一致性」与「Postman 接口 JSON 格式」两项系统测试要求均有自动化测试证据且全部通过；
- 后端接口流程测试 100/100、Postman 49/49 断言、界面 E2E 13/13 通过，前后端生产构建成功，桌面与移动端页面无控制台错误。

### 8.2 遗留风险与说明

- 本系统按题目要求实现采购意向流程，不涉及实际在线支付与物流；金额、库存扣减为演示级业务规则（接单后扣库存）。
- 图片上传使用本地磁盘目录，单机演示足够；生产环境建议替换为对象存储与 CDN。
- 并发接单场景目前通过事务内库存校验实现基础一致性，尚未做压测与分布式锁；高并发场景需进一步优化。
- 自动化测试依赖演示数据的初始数量（例如在售商品 15 款），若手工修改了演示数据，请先重新导入 `sql/schema.sql`、`sql/data.sql` 再运行接口流程测试。

## 9. 复现步骤

```bash
# 1) 初始化数据库（root 有权限执行 schema.sql，再导入演示数据）
mysql -u root -p < sql/schema.sql
mysql -u shanwei -p shanwei_agri < sql/data.sql

# 2) 启动后端（8080）
cd backend && mvn spring-boot:run

# 3) 启动前端（5173）
cd ../frontend && npm install && npm run dev

# 4) 运行 100 项接口流程断言
cd ..
node scripts/api-flow-test.mjs

# 5) 生成并运行 Postman 集合
node scripts/gen-postman.mjs
npx newman run docs/shanwei-agri.postman_collection.json
```

> E2E 脚本使用 Playwright；本次运行结果与截图已保存于 `docs/test-results/ui-e2e-result.json` 与 `docs/screenshots/50-*.png` ~ `53-*.png`。

## 10. 测试结果文件清单

| 文件 | 说明 |
| --- | --- |
| `docs/test-results/api-flow-result.json` | Node.js 接口流程测试结构化结果（100 项） |
| `docs/test-results/api-flow-cli.txt` | 上述测试命令行输出 |
| `docs/test-results/postman-newman-summary.json` | Newman 脱敏摘要（27 请求、49 断言） |
| `docs/test-results/postman-newman-cli.txt` | Newman 命令行输出（已去除 ANSI 颜色控制符） |
| `docs/test-results/ui-e2e-result.json` | Playwright UI E2E 结果（13 项，控制台错误 0） |
| `docs/screenshots/` | 桌面端、移动端、E2E 流程共 49 张截图 |
