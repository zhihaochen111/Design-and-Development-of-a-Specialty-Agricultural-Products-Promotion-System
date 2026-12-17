# 汕尾优选 · 汕尾地区特色农产品推广系统

> 毕业设计题目：**基于 Spring Boot 的汕尾地区特色农产品推广系统设计与实现**

一个面向汕尾地区的特色农产品线上展示与推广平台：消费者可以逛好物、看溯源、提交采购意向、评价晒单；农户可以发布农产品、处理订单、回复留言与查看经营数据；管理员可以审核资质与内容、管理轮播图和资讯，并在数据大屏上查看平台运营情况。

系统采用前后端分离架构，前端基于 Vue 3 实现了**响应式布局**，同一套代码同时适配**电脑浏览器**与**手机浏览器**（桌面端 + 移动端）。

<p align="center">
  <img src="docs/screenshots/30-admin-dashboard-viewport.png" alt="管理端数据大屏" width="880" />
</p>

## 一、技术栈

| 层次 | 技术选型 |
| --- | --- |
| 后端 | Java 17、Spring Boot 3.3.5、MyBatis-Plus 3.5.7、Spring MVC、Bean Validation |
| 数据库 | MySQL 8.0（utf8mb4，15 张表） |
| 身份认证 | JWT（jjwt 0.12）+ 自定义拦截器 + 角色注解，密码使用 BCrypt 加密存储 |
| 接口文档 | Springdoc OpenAPI（Swagger UI）、Postman / Newman 接口测试集合 |
| 前端 | Vue 3.5、Vue Router 4、Pinia、Element Plus 2.9、Axios、ECharts 5、Vite 6 |
| 测试 | Node.js 接口流程测试脚本、Newman、Playwright（Chromium）界面 E2E 测试 |

## 二、功能一览

### 1. 用户端（消费者）

- **农产品浏览**：首页轮播图、按分类（水产 / 水果 / 农产品）筛选、关键字搜索、销量 / 价格 / 最新 / 综合排序。
- **产品详情**：图文详情、多图轮播、价格、产地、库存、支持**收藏**与**点赞**。
- **采购意向与订单**：选择收货地址、填写联系人/电话，提交采购意向生成订单；可取消待确认订单、确认收货完成订单、查看全部状态（待确认、已接单、已完成、已拒绝、已取消）。
- **互动评价**：对已完成订单进行 **1—5 星 + 文字 + 图片**评价；评价经管理员审核后在商品页展示，商家可回复。
- **个人中心**：管理收货地址、修改头像/昵称/手机号/邮箱、修改密码、查看我的收藏。
- **溯源信息查看**：在商品详情页「生长溯源」板块查看产地、生长环境、施肥记录、灌溉水源、病虫害防治、采收时间、质量检测报告与溯源相册。
- **咨询留言**：在商品详情页向商家发起在线咨询，在「我的留言」查看商家回复。
- **新闻资讯**：浏览助农新闻与农业科普文章，支持分类筛选、关键字搜索与阅读计数。
- **我的评价管理**：查看自己发布过的全部历史评价、审核状态、商家文字回复。
- **农户入驻**：消费者可在个人中心提交入驻申请，查看审核进度与驳回原因，通过后进入商家中心。
- **意见反馈**：提交意见反馈并查看平台回复。

### 2. 商家客户端（入驻农户）

- **数据统计**：店铺浏览量、订单成交量、成交金额、在售商品等指标；ECharts 折线图展示近 7 日 / 近 30 日店铺浏览量、订单成交量趋势。
- **商品管理**：发布农产品（多图上传、封面、图文详情、价格、单位、产地、库存、上架状态）；商品列表管理、编辑、**上下架**、**修改库存**、删除（有订单的商品不可删，只可下架）。
- **订单处理**：查看采购意向、查看买家联系电话与收货信息、**接单**或**拒绝**（填写拒绝原因）、标记订单完成；接单自动扣减库存并累计销量。
- **溯源信息管理**：发布 / 编辑商品时一并录入、维护产地、生长环境、施肥记录、灌溉、病虫害防治、采收时间、质检报告与溯源相册。
- **留言中心**：查看并回复用户的在线咨询留言；查看买家评价并进行文字回复。
- **店铺公告**：发布、编辑、删除促销公告、放假通知、发货安排等。
- **店铺设置**：维护店铺 Logo、主理人头像、店铺简介、联系方式，修改登录密码。

### 3. 管理员端

- **用户管理**：查看全部账号，按角色 / 状态 / 关键字筛选，对普通用户与农户进行**封禁 / 解封**（被封禁账号无法登录）。
- **农户资质审核**：查看入驻申请（申请理由、店铺简介等），**通过**或**驳回**并填写审核意见，通过后用户角色升级为入驻农户。
- **内容管理**：农产品信息**审核**（通过 / 驳回、填写审核意见）、**分类管理**、**轮播图管理**、**资讯管理**（发布、编辑、删除、草稿）。
- **互动管理**：**审核用户评价**（通过 / 驳回）、**处理用户意见反馈**并回复。
- **数据大屏**：ECharts **农产品分类占比饼图** + **月度订单量趋势折线图**，以及消费者数、农户数、商品数、订单数、成交金额、待办审核等指标；待办项可一键跳转。

## 三、界面预览

| 用户端首页（电脑端） | 商品详情（电脑端） |
| --- | --- |
| ![首页](docs/screenshots/01-home-viewport.png) | ![商品详情](docs/screenshots/03-product-detail.png) |

| 商家端数据统计 | 管理端数据大屏 |
| --- | --- |
| ![商家端数据统计](docs/screenshots/20-farmer-dashboard.png) | ![管理端数据大屏](docs/screenshots/30-admin-dashboard-viewport.png) |

| 移动端首页 | 移动端商品详情 | 移动端订单 |
| --- | --- | --- |
| <img src="docs/screenshots/40-mobile-home.png" width="240" alt="移动端首页" /> | <img src="docs/screenshots/42-mobile-detail.png" width="240" alt="移动端商品详情" /> | <img src="docs/screenshots/43-mobile-orders.png" width="240" alt="移动端订单" /> |

更多页面截图（包含用户端、商家端、管理端、移动端及数据一致性 E2E 测试过程）见 [docs/screenshots/README.md](docs/screenshots/README.md)。

## 四、演示账号

所有账号均在 `sql/data.sql` 中初始化，密码使用 BCrypt 存储；登录页提供演示账号一键填充。

| 角色 | 用户名 | 密码 | 说明 |
| --- | --- | --- | --- |
| 平台管理员 | `admin` | `admin123` | 进入管理后台，拥有全部管理权限 |
| 入驻农户 | `farmer1` | `123456` | 汕尾老农生态农场（陈大山） |
| 入驻农户 | `farmer2` | `123456` | 赤石高山果园（林晓梅） |
| 入驻农户 | `farmer3` | `123456` | 红草水产合作社（周海生） |
| 消费者 | `user1` | `123456` | 小池，演示数据较多（订单、收藏、留言、评价等） |
| 消费者 | `user2` | `123456` | 林小满 |
| 待审核农户 | `nonghu_new` | `123456` | 王新农，入驻申请待管理员审核 |
| 被驳回农户 | `nonghu_reject` | `123456` | 李大勇，可查看驳回原因并重新提交申请 |

> 演示数据共 8 个账号、3 个分类、18 款农产品（15 款在售、1 款待审核、1 款已下架、1 款审核驳回）、20 笔采购意向订单、10 条评价、6 条留言、6 篇资讯、6 条店铺公告、3 张轮播图、360 条近 30 天浏览日志。

## 五、快速开始

### 1. 环境要求

- JDK 17（已使用 Temurin 17.0.21 验证）
- Maven 3.9+（已使用 Maven 3.9.9 验证）
- MySQL 8.0（已使用 MySQL 8.0.44 验证）
- Node.js 18+（已使用 Node 24.13 验证）与 npm

### 2. 初始化数据库

先创建数据库与表（`schema.sql` 会创建 `shanwei_agri` 数据库并重建所有表）：

```bash
mysql -u root -p < sql/schema.sql
```

为后端创建专用账号（默认配置使用 `shanwei / Shanwei@2026`）：

```sql
CREATE USER IF NOT EXISTS 'shanwei'@'localhost' IDENTIFIED BY 'Shanwei@2026';
GRANT ALL PRIVILEGES ON shanwei_agri.* TO 'shanwei'@'localhost';
FLUSH PRIVILEGES;
```

再导入演示数据：

```bash
mysql -u shanwei -p shanwei_agri < sql/data.sql
```

也可以不创建专用账号，通过环境变量把数据库账号改成本机账号，例如：

```powershell
$env:DB_USERNAME="root"; $env:DB_PASSWORD="你的root密码"
```

`backend/src/main/resources/application.yml` 支持以下环境变量：

| 变量 | 默认值 | 说明 |
| --- | --- | --- |
| `DB_HOST` / `DB_PORT` / `DB_NAME` | `localhost` / `3306` / `shanwei_agri` | 数据库地址与库名 |
| `DB_USERNAME` / `DB_PASSWORD` | `shanwei` / `Shanwei@2026` | 数据库账号密码（生产环境请修改） |
| `JWT_SECRET` | 内置演示密钥 | JWT 签名密钥（生产环境务必更换为 32 位以上随机串） |
| `UPLOAD_DIR` | `./uploads` | 图片上传目录（相对于后端启动目录） |

### 3. 运行完整系统（单端口，推荐用于演示）

先构建前端，再打包后端；`backend` 的 Maven 打包过程会把 `frontend/dist` 一并打进 Jar：

```bash
cd frontend
npm run build
cd ../backend
mvn -DskipTests clean package
java -jar target/shanwei-agri-backend.jar
```

等待日志出现 `Started AgriApplication` 后访问 `http://localhost:8080` —— **前端页面、后端接口、上传图片均由该 Jar 在同一端口提供**，无需再启动 Vite 或配置 Nginx。Swagger 接口文档：`http://localhost:8080/swagger-ui.html`。

手机连接同一局域网后访问 `http://电脑IP:8080` 即可。U 盘里的 `release/shanwei-agri-backend.jar` 是已经构建好的同款成品（内置前端），只要 Java 17 + MySQL 即可运行；建议把 Jar 复制到电脑本地磁盘后再运行，避免 U 盘随机读写慢导致卡顿。

> **遇到 U 盘里运行很卡、数据库导入、手机访问等问题，请看 [docs/使用说明书.md](docs/使用说明书.md)。**

### 4. 开发模式（前后端分离，可选）

如果需要修改前端源码并热更新调试：

```bash
cd frontend
npm install
npm run dev
```

浏览器打开 `http://localhost:5173`，Vite 会把 `/api`、`/uploads` 代理到 `http://127.0.0.1:8080`；手机访问 `http://电脑IP:5173`。修改后端后另开终端执行 `cd backend && mvn spring-boot:run`（8080）。

也可以执行 `npm run build` 后使用 `npm run preview` 在 4173 端口预览前端（同样代理到 8080）；生产环境也可将 `frontend/dist` 交给 Nginx，并把 `/api`、`/uploads` 反向代理到 8080。

## 六、项目结构

```text
shanwei-agri/
├── backend/                         # Spring Boot 后端（Maven 项目）
│   ├── pom.xml
│   ├── src/main/java/com/shanwei/agri/
│   │   ├── AgriApplication.java
│   │   ├── common/                  # Result、分页、异常、JWT、用户上下文、角色注解
│   │   ├── config/                  # 拦截器、CORS、上传资源映射、MyBatis-Plus、Jackson
│   │   ├── controller/              # 认证/商品/订单/评价/留言/公告/资讯/管理端等接口
│   │   ├── dto/Requests.java        # 请求体与校验规则
│   │   ├── entity/                  # 15 个数据库实体
│   │   ├── mapper/                  # MyBatis-Plus Mapper
│   │   └── service/ProductService.java  # 商品详情/分页卡片/溯源保存/店铺主页
│   └── src/main/resources/application.yml
├── frontend/                        # Vue 3 前端（Vite 项目）
│   ├── public/assets/               # 本地 SVG 素材（产品图、轮播、头像、溯源图等）
│   ├── src/
│   │   ├── api/http.js              # Axios 实例与统一响应/401 处理
│   │   ├── stores/user.js           # Pinia 用户状态
│   │   ├── router/index.js          # 路由与角色权限守卫
│   │   ├── layouts/                 # PublicLayout / ConsoleLayout / UserCenterLayout
│   │   ├── views/public/            # 首页、商品列表/详情、店铺、资讯、登录、注册
│   │   ├── views/consumer/          # 我的订单、收藏、留言、评价、地址、资料、反馈、入驻
│   │   ├── views/farmer/            # 数据统计、商品管理/发布、订单、留言、公告、设置
│   │   ├── views/admin/             # 数据大屏、用户、农户审核、商品审核、分类、轮播、资讯、评价、反馈
│   │   └── components/              # ProductCard、ImageUpload、ChartBox 等
│   └── vite.config.js
├── sql/
│   ├── schema.sql                   # MySQL 8.0 建库建表脚本
│   └── data.sql                     # 演示数据（账号、商品、溯源、订单、评价、资讯、浏览日志等）
├── scripts/
│   ├── gen-assets.mjs               # 生成本地 SVG 素材（可重复执行）
│   ├── gen-postman.mjs              # 生成 Postman 测试集合
│   └── api-flow-test.mjs            # Node.js 后端接口流程自动化测试（100 项断言）
├── docs/
│   ├── API.md                       # 接口文档
│   ├── TEST-REPORT.md               # 系统测试报告
│   ├── 使用说明书.md / .docx / .pdf  # 电脑端/移动端使用说明、U 盘卡顿解决办法
│   ├── shanwei-agri.postman_collection.json  # Postman / Newman 测试集合
│   ├── test-results/                # 接口测试、Postman、E2E 的原始结果
│   └── screenshots/                 # 电脑端 / 移动端页面截图与 E2E 过程截图
└── README.md
```

## 七、数据库设计

数据库共 15 张表，均使用 InnoDB 引擎、utf8mb4 字符集，主要外键与索引在 `sql/schema.sql` 中定义：

| 表名 | 说明 |
| --- | --- |
| `sys_user` | 用户表（消费者 / 农户 / 管理员共用，含店铺信息、农户资质状态） |
| `category` | 农产品分类 |
| `banner` | 首页轮播图 |
| `product` | 农产品（价格、库存、销量、审核状态、上下架状态等） |
| `trace_info` | 农产品溯源档案（与商品一对一） |
| `favorite` | 收藏（用户 + 商品唯一） |
| `product_like` | 点赞（用户 + 商品唯一） |
| `view_log` | 商品浏览日志（商家浏览量趋势数据来源） |
| `trade_order` | 采购意向订单（状态、收货信息、拒绝原因等） |
| `review` | 商品评价（评分、图文、审核状态、商家回复，一单一评） |
| `consult_message` | 在线咨询留言（咨询内容与商家回复） |
| `notice` | 店铺公告 |
| `news` | 新闻资讯（助农新闻 / 农业科普） |
| `feedback` | 意见反馈（平台回复） |
| `address` | 收货地址 |

```mermaid
erDiagram
    sys_user ||--o{ product : "发布"
    category ||--o{ product : "分类"
    product ||--o| trace_info : "溯源"
    sys_user ||--o{ favorite : "收藏"
    product ||--o{ favorite : "被收藏"
    sys_user ||--o{ product_like : "点赞"
    product ||--o{ product_like : "被点赞"
    product ||--o{ view_log : "浏览记录"
    sys_user ||--o{ trade_order : "买家/卖家"
    product ||--o{ trade_order : "采购商品"
    trade_order ||--o| review : "评价"
    product ||--o{ review : "被评价"
    sys_user ||--o{ consult_message : "咨询/回复"
    product ||--o{ consult_message : "咨询商品"
    sys_user ||--o{ notice : "店铺公告"
    sys_user ||--o{ feedback : "意见反馈"
    sys_user ||--o{ address : "收货地址"
```

## 八、接口与测试

- 接口说明：[docs/API.md](docs/API.md)；在线调试：`http://localhost:8080/swagger-ui.html`。
- Postman / Newman 测试集合：[docs/shanwei-agri.postman_collection.json](docs/shanwei-agri.postman_collection.json)。
- 系统测试报告：[docs/TEST-REPORT.md](docs/TEST-REPORT.md)。

测试结果摘要（2026-12-17 实测）：

| 测试 | 结果 |
| --- | --- |
| Node.js 接口流程自动化测试 `scripts/api-flow-test.mjs` | **100 / 100 项通过** |
| Postman 集合（Newman 运行） | **27 个请求、49 个断言全部通过** |
| 商家发布 → 管理员审核 → 消费者刷新可见（Playwright UI E2E） | **13 / 13 项通过，0 控制台错误** |
| 前端生产构建 `npm run build` | 成功 |

复现接口测试：

```bash
# 后端启动、数据库为演示数据后执行
node scripts/api-flow-test.mjs

# 生成并运行 Postman 集合（任选其一）
node scripts/gen-postman.mjs
npx newman run docs/shanwei-agri.postman_collection.json
```

> 提示：接口流程测试会写入订单、评价、留言等测试数据（测试商品会自行删除）。测试完成后可重新执行 `sql/schema.sql` 与 `sql/data.sql` 恢复初始演示数据。

## 九、设计说明与亮点

1. **统一的响应与异常处理**：所有接口返回 `{ code, message, data }`，业务错误统一由 `GlobalExceptionHandler` 处理；前端 Axios 拦截器统一处理错误提示与 401 跳转。
2. **清晰的角色权限体系**：JWT 中携带用户 id，拦截器每次请求从数据库读取最新用户信息；`@RequireRole` 注解 + 角色拦截器保护商家端和管理端接口，消费者、农户、管理员的接口权限相互隔离。
3. **内容审核与数据一致性**：农户新发布或修改商品进入 `PENDING` 待审核，管理员审核通过后用户端刷新即可看到；库存、上下架状态修改实时生效，不重新触发审核；接单时事务内扣减库存、累计销量，保证数据一致。
4. **闭环的采购意向流程**：提交意向 → 商家接单/拒绝 → 商家或买家完成 → 买家图文评价 → 管理员审核 → 商家回复，评价与订单一对一，只能对已完成订单评价。
5. **本地化视觉素材**：所有产品图、轮播图、资讯图、头像等均为 `scripts/gen-assets.mjs` 生成的本地 SVG，无外网图片依赖，离线环境也能完整展示。
6. **响应式布局**：公共端在手机端提供底部 Tab 导航与折叠搜索；个人中心改为横向滑动标签；商家端 / 管理端侧边栏在移动端收起为抽屉；数据大屏、图表、表格在小屏下自适应。
7. **数据统计**：商家端按日聚合 `view_log` 浏览记录与已接单 / 已完成订单，支持近 7 日 / 近 30 日切换；管理端使用递归查询聚合近 6 个月月度订单量与分类占比。

## 十、说明与展望

- 本系统按毕业设计需求实现的是**采购意向**流程，不包含真实在线支付、真实物流对接与短信通知；订单金额为意向金额，由商家与消费者线下确认交易。
- 图片上传采用本地文件目录存储（`backend/uploads`），适合单机部署；如需上线可替换为对象存储（OSS / MinIO）。
- 系统演示数据中的农户、农场、商品、活动与资讯均为毕业设计场景示例，不代表真实主体；页面中的汕尾市、海丰县赤石镇、红草镇、公平水库等地名参考汕尾市实际行政区划。
- 后续可扩展：订单物流跟踪、优惠券与促销、销量排行榜、消息推送、农产品分级与标签、更多数据大屏指标等。

---

如果这个项目对你有帮助，欢迎在 GitHub 点一个 Star。祝毕业顺利、汕尾好物大卖！
