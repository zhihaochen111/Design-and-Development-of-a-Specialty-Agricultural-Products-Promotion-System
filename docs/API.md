# 汕尾优选 · 接口文档

## 1. 基本约定

- **Base URL**：`http://localhost:8080/api`
- **在线文档**：`http://localhost:8080/swagger-ui.html`（Springdoc OpenAPI）
- **数据格式**：请求体与响应体均为 `application/json; charset=utf-8`；图片上传为 `multipart/form-data`
- **认证方式**：登录后获得 JWT，在请求头中携带：

  ```
  Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
  ```

  Token 默认有效期 168 小时。前端登录后存储于 `localStorage`，由 Axios 拦截器自动携带。

### 1.1 统一响应格式

```json
{
  "code": 0,
  "message": "success",
  "data": {}
}
```

| code | 含义 |
| --- | --- |
| `0` | 成功 |
| `400` | 参数校验失败或业务校验失败（如库存不足、用户名已存在、重复评价等） |
| `401` | 未登录或 Token 失效 |
| `403` | 当前角色无权访问，或账号已被封禁 |
| `404` | 资源不存在（商品、订单、评价、资讯等） |
| `405` | 不支持的请求方法 |
| `500` | 服务器内部错误 |

> 业务异常统一在 HTTP 200 的响应体中返回对应 `code`，前端根据 `code` 处理；未捕获异常由全局异常处理器返回 `code=500`。

### 1.2 分页响应结构

```json
{
  "list": [],
  "total": 15,
  "page": 1,
  "size": 3,
  "pages": 5
}
```

分页请求通用参数：`page`（默认 1）、`size`（默认 10 或 12，最大 50/100 不等，由接口限制）。

### 1.3 角色

| 值 | 含义 |
| --- | --- |
| `CONSUMER` | 消费者（普通用户） |
| `FARMER` | 入驻农户（商家客户端） |
| `ADMIN` | 平台管理员 |

部分接口需要特定角色，未登录返回 `401`，角色不符返回 `403`。

## 2. 认证与个人资料

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| POST | `/auth/login` | 公开 | 登录，返回 `token`、`expireHours`、`user` |
| POST | `/auth/register` | 公开 | 注册消费者；`role` 传 `FARMER` 时同时提交农户入驻申请（需 `shopName`、`applyReason`） |
| GET | `/auth/me` | 登录 | 获取当前用户信息 |
| PUT | `/auth/me` | 登录 | 修改昵称、手机号、邮箱、头像；农户还可修改 `shopDesc`、`shopLogo` |
| PUT | `/auth/password` | 登录 | 修改密码：`oldPassword`、`newPassword` |
| POST | `/auth/farmer-apply` | 消费者 | 提交/重新提交农户入驻申请：`shopName`、`shopDesc`、`applyReason`、`phone` |
| POST | `/upload` | 登录 | 上传图片（`file` 表单字段），返回 `{ url, name, size }`；单张不超过 10MB，支持 jpg/jpeg/png/gif/webp/svg/bmp |

登录请求示例：

```json
{ "username": "farmer1", "password": "123456" }
```

登录响应 `data` 示例：

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "expireHours": 168,
  "user": {
    "id": 2,
    "username": "farmer1",
    "nickname": "陈大山",
    "avatar": "/assets/avatars/avatar-farmer-1.svg",
    "role": "FARMER",
    "status": 1,
    "farmStatus": "APPROVED",
    "shopName": "汕尾老农生态农场"
  }
}
```

> 响应中的用户对象不包含 `password` 字段（`@JsonIgnore`）。

## 3. 用户端公开接口

### 3.1 首页与公共数据

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/home` | 首页聚合：`banners`、`categories`、`hotProducts`、`newProducts`、`news`、`stats`、`farmers` |
| GET | `/categories` | 启用的分类列表（按 sort 升序） |
| GET | `/banners` | 展示中的轮播图 |
| GET | `/news` | 资讯分页：`page`、`size`、`category`（助农新闻/农业科普）、`keyword` |
| GET | `/news/{id}` | 资讯详情（阅读量 +1）；草稿或不存在返回 404 |
| GET | `/shops/{id}` | 农户店铺主页：`farmer`、`notices`、`products`、`productCount`、`totalSales` |

### 3.2 商品查询（接口测试重点）

`GET /products`

| 参数 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| `page` | int | 否 | 页码，默认 1 |
| `size` | int | 否 | 每页数量，默认 12，最大 100 |
| `categoryId` | long | 否 | 分类 id（1 水产、2 水果、3 农产品） |
| `keyword` | string | 否 | 关键字，模糊匹配商品名称、副标题、产地 |
| `sort` | string | 否 | `recommend`（默认，推荐优先）、`hot`（销量优先）、`new`（最新）、`priceAsc`、`priceDesc` |
| `farmerId` | long | 否 | 按农户筛选 |

**查询规则**：只返回 `auditStatus = APPROVED` 且 `status = ON_SALE` 的商品。

响应示例（`GET /api/products?page=1&size=3`，节选）：

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "list": [
      {
        "id": 1,
        "farmerId": 3,
        "categoryId": 2,
        "name": "汕尾脐橙",
        "subtitle": "北纬 22.8° 的阳光，皮薄多汁，酸甜刚刚好",
        "cover": "/assets/products/p01.svg",
        "images": [
          "/assets/products/p01.svg",
          "/assets/products/detail-fruit.svg",
          "/assets/products/detail-field.svg"
        ],
        "price": 39.90,
        "originalPrice": "49.90",
        "unit": "5斤装",
        "origin": "汕尾市赤石镇脐橙基地",
        "stock": 320,
        "sales": 286,
        "views": 1860,
        "likes": 128,
        "recommend": 1,
        "status": "ON_SALE",
        "auditStatus": "APPROVED",
        "auditRemark": "审核通过",
        "description": "赤石镇昼夜温差大……",
        "createdAt": "2026-11-07 16:14:15",
        "updatedAt": "2026-11-09 16:14:15",
        "categoryName": "水果",
        "farmerName": "林晓梅",
        "shopName": "赤石高山果园",
        "shopLogo": "/assets/shops/shop-2.svg"
      }
    ],
    "total": 15,
    "page": 1,
    "size": 3,
    "pages": 5
  }
}
```

字段类型说明：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `id` / `farmerId` / `categoryId` | number | 主键 |
| `name` / `subtitle` / `cover` / `unit` / `origin` | string | 商品名称、卖点、封面、单位、产地 |
| `images` | string[] | 轮播图地址数组 |
| `price` | number | 现价（保留 2 位小数） |
| `originalPrice` | string \| null | 划线价（仅展示用） |
| `stock` / `sales` / `views` / `likes` / `recommend` | number | 库存、销量、浏览量、点赞数、是否推荐 |
| `status` | string | `ON_SALE` / `OFF_SHELF` |
| `auditStatus` | string | `PENDING` / `APPROVED` / `REJECTED` |
| `categoryName` / `farmerName` / `shopName` / `shopLogo` | string | 列表/详情附加的展示字段 |

### 3.3 商品详情、评价、溯源与互动

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| GET | `/products/{id}` | 公开（农户主人/管理员可预览未上架商品） | 商品详情：商品字段 + `categoryName`、`farmer`、`trace`、`liked`、`favorited`、`reviewCount`、`avgRating`、`notices`；每次访问累加浏览量并写入 `view_log` |
| GET | `/products/{id}/reviews` | 公开 | 商品评价分页，只返回 `APPROVED` 评价，附加 `userNickname`、`userAvatar` |
| GET | `/products/{id}/trace` | 公开 | 溯源档案（无档案时 `data` 为 null） |
| POST | `/products/{id}/like` | 消费者 | 点赞 / 取消点赞（同一接口切换），返回 `{ liked, likes }` |
| POST | `/products/{id}/favorite` | 消费者 | 收藏 / 取消收藏，返回 `{ favorited }` |
| POST | `/products/{id}/messages` | 消费者 | 对商品发起在线咨询，请求体 `{ content }`（≤500 字） |

商品详情 `data` 示例（节选）：

```json
{
  "id": 1,
  "name": "汕尾脐橙",
  "categoryName": "水果",
  "farmer": {
    "id": 3,
    "nickname": "林晓梅",
    "shopName": "赤石高山果园",
    "shopDesc": "海拔 800 米的赤石果园……",
    "shopLogo": "/assets/shops/shop-2.svg"
  },
  "trace": {
    "productId": 1,
    "origin": "汕尾市赤石镇脐橙基地（海拔 620 米）",
    "environment": "红壤丘陵，年均日照 1800 小时……",
    "fertilizer": "每年春季、秋季各施一次腐熟羊粪有机肥与菜籽饼……",
    "irrigation": "山泉引水 + 滴灌……",
    "pestControl": "黄板、太阳能杀虫灯物理防治……",
    "harvestTime": "11 月中旬—次年 1 月，现摘现发",
    "qualityReport": "农残快检合格；检测报告编号 SC-JC-2026-018",
    "images": ["/assets/trace/trace-orchard.svg", "/assets/trace/trace-test.svg"]
  },
  "liked": true,
  "favorited": true,
  "reviewCount": 2,
  "avgRating": 5.0,
  "notices": []
}
```

## 4. 消费者接口（`CONSUMER`）

### 4.1 采购意向订单

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/orders` | 提交采购意向，生成 `PENDING` 订单 |
| GET | `/orders` | 我的订单分页：`page`、`size`、`status`；返回商品/店铺附加字段、`reviewId`、`reviewStatus` |
| GET | `/orders/{id}` | 订单详情（仅本人） |
| PUT | `/orders/{id}/cancel` | 取消待确认订单（仅 `PENDING` 可取消） |
| PUT | `/orders/{id}/complete` | 确认完成订单（仅 `ACCEPTED` 可确认） |
| POST | `/orders/{orderId}/review` | 对已完成订单提交评价（一单一评，进入待审核） |

创建订单请求体：

```json
{
  "productId": 5,
  "quantity": 2,
  "contactName": "小池",
  "contactPhone": "13900000005",
  "address": "汕尾市赤石镇溪头村 128 号",
  "remark": "周末送达即可"
}
```

创建订单响应 `data` 示例（节选）：

```json
{
  "id": 21,
  "orderNo": "SC202612171612345678",
  "userId": 5,
  "farmerId": 3,
  "productId": 5,
  "quantity": 2,
  "unitPrice": 32.80,
  "totalAmount": 65.60,
  "contactName": "小池",
  "contactPhone": "13900000005",
  "address": "汕尾市赤石镇溪头村 128 号",
  "status": "PENDING",
  "createdAt": "2026-12-17 16:12:34",
  "productName": "生态沃柑",
  "productCover": "/assets/products/p05.svg",
  "unit": "5斤装",
  "shopName": "赤石高山果园",
  "farmerName": "林晓梅",
  "farmerPhone": "13800000003",
  "reviewId": null,
  "reviewStatus": null
}
```

订单状态：`PENDING` 待确认、`ACCEPTED` 已接单、`COMPLETED` 已完成、`REJECTED` 已拒绝、`CANCELLED` 已取消。

提交评价请求体：

```json
{
  "rating": 5,
  "content": "沃柑清甜多汁，包装完好。",
  "images": ["/assets/reviews/review-1.svg"]
}
```

### 4.2 我的收藏 / 我的评价 / 我的留言

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/favorites` | 我的收藏分页（`page`、`size`），返回商品卡片字段 + `favoritedAt` |
| DELETE | `/favorites/{productId}` | 取消收藏 |
| GET | `/reviews/my` | 我的评价分页（含待审核/已通过/已驳回评价、商家回复） |
| GET | `/messages/my` | 我的留言分页，含商品信息、商家信息、回复、状态 |

### 4.3 收货地址 / 意见反馈 / 个人中心概览

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/addresses` | 我的收货地址（默认地址优先） |
| POST | `/addresses` | 新增地址：`recipient`、`phone`、`region`、`detail`、`isDefault` |
| PUT | `/addresses/{id}` | 编辑地址 |
| PUT | `/addresses/{id}/default` | 设为默认地址 |
| DELETE | `/addresses/{id}` | 删除地址（删除默认地址后自动选择剩余地址为默认） |
| POST | `/feedback` | 提交意见反馈：`content`（≤1000 字）、`contact`（选填） |
| GET | `/feedback/my` | 我的反馈及平台回复 |
| GET | `/user/summary` | 个人中心概览：订单数/各状态、收藏、留言、评价、地址数量 |

## 5. 商家接口（`FARMER`）

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/farmer/stats/overview` | 店铺概览：浏览量、订单成交量、成交金额、在售商品、待处理订单、待回复留言/评价、待审核商品等 |
| GET | `/farmer/stats/trend?days=7` | 近 N 日（1—30）趋势：`dates`、`labels`、`views`、`orders` 数组 |
| GET | `/farmer/products` | 我的商品分页/筛选：`page`、`size`、`keyword`、`status`、`auditStatus` |
| POST | `/farmer/products` | 发布农产品（默认 `auditStatus=PENDING`） |
| GET | `/farmer/products/{id}` | 编辑时读取商品 + 溯源档案 |
| PUT | `/farmer/products/{id}` | 修改商品并重新进入待审核 |
| PUT | `/farmer/products/{id}/status` | 上架/下架：`{ "status": "ON_SALE" \| "OFF_SHELF" }` |
| PUT | `/farmer/products/{id}/stock` | 修改库存：`{ "stock": 77 }`（不影响审核状态） |
| DELETE | `/farmer/products/{id}` | 删除商品（有订单时返回 400，只能下架） |
| GET | `/farmer/orders` | 我收到的采购意向：`page`、`size`、`status`、`keyword` |
| PUT | `/farmer/orders/{id}/accept` | 接单：事务内扣减库存、累计销量，状态改为 `ACCEPTED` |
| PUT | `/farmer/orders/{id}/reject` | 拒绝：`{ "reason": "拒绝原因" }`，不扣库存 |
| PUT | `/farmer/orders/{id}/complete` | 标记订单完成（`ACCEPTED` → `COMPLETED`） |
| GET | `/farmer/messages` | 在线咨询列表：`status`（PENDING/REPLIED）、`keyword` |
| PUT | `/farmer/messages/{id}/reply` | 回复咨询：`{ "reply": "..." }`，状态改为 `REPLIED` |
| GET | `/farmer/reviews` | 买家评价列表：`status`、`replied`（`0` 未回复 / `1` 已回复） |
| PUT | `/farmer/reviews/{id}/reply` | 回复买家评价：`{ "reply": "..." }` |
| GET | `/farmer/notices` | 我的店铺公告 |
| POST | `/farmer/notices` | 发布公告：`title`、`content` |
| PUT | `/farmer/notices/{id}` | 编辑公告 |
| DELETE | `/farmer/notices/{id}` | 删除公告 |

发布 / 编辑商品请求体示例：

```json
{
  "categoryId": 2,
  "name": "汕尾脆柿",
  "subtitle": "高山种植，脆甜可口",
  "cover": "/uploads/202612/xxxx.svg",
  "images": ["/uploads/202612/xxxx.svg", "/assets/products/detail-fruit.svg"],
  "price": 19.9,
  "originalPrice": "25.90",
  "unit": "2斤装",
  "origin": "汕尾市赤石镇",
  "stock": 66,
  "description": "图文详情，可换行分段。",
  "status": "ON_SALE",
  "trace": {
    "origin": "汕尾市赤石镇测试果园",
    "environment": "红壤丘陵，山泉灌溉",
    "fertilizer": "腐熟羊粪有机肥，每年 2 次",
    "irrigation": "山泉水灌溉",
    "pestControl": "黄板 + 杀虫灯物理防治",
    "harvestTime": "11 月—次年 1 月",
    "qualityReport": "农残快检合格；SC-JC-2026-018",
    "description": "溯源说明",
    "images": ["/assets/trace/trace-orchard.svg"]
  }
}
```

## 6. 管理员接口（`ADMIN`）

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/admin/stats` | 数据大屏：`overview`、`categoryPie`（`[{name,value}]`）、`monthlyOrders`（近 6 个月 `[{month,label,orders,amount}]`）、`serverTime` |
| GET | `/admin/users` | 用户分页：`role`、`status`（1/0）、`keyword` |
| PUT | `/admin/users/{id}/status` | 封禁/解封：`{ "status": 0 \| 1 }`（仅普通用户与农户，管理员不可操作） |
| GET | `/admin/farmers` | 农户入驻申请分页：`farmStatus`（PENDING/APPROVED/REJECTED/空）、`keyword` |
| PUT | `/admin/farmers/{id}/audit` | 审核入驻：`{ "status": "APPROVED" \| "REJECTED", "remark": "审核意见" }` |
| GET | `/admin/products` | 全部商品分页：`auditStatus`、`keyword`、`categoryId` |
| PUT | `/admin/products/{id}/audit` | 审核商品：`{ "status": "APPROVED" \| "REJECTED", "remark": "审核意见" }` |
| GET | `/admin/reviews` | 评价分页：`status` |
| PUT | `/admin/reviews/{id}/audit` | 审核评价：`{ "status": "APPROVED" \| "REJECTED" }` |
| GET | `/admin/feedbacks` | 反馈分页：`status`（PENDING/HANDLED） |
| PUT | `/admin/feedbacks/{id}/handle` | 回复反馈：`{ "reply": "..." }`，状态改为 `HANDLED` |
| GET | `/admin/categories` | 全部分类（含停用） |
| POST | `/admin/categories` | 新增分类：`name`、`icon`、`sort`、`status` |
| PUT | `/admin/categories/{id}` | 编辑分类 |
| DELETE | `/admin/categories/{id}` | 删除分类（分类下有商品时返回 400） |
| GET | `/admin/banners` | 全部轮播图 |
| POST | `/admin/banners` | 新增轮播图：`title`、`image`、`link`、`sort`、`status` |
| PUT | `/admin/banners/{id}` | 编辑轮播图 |
| DELETE | `/admin/banners/{id}` | 删除轮播图 |
| GET | `/admin/news` | 全部资讯分页（含草稿）：`keyword`、`category` |
| POST | `/admin/news` | 发布资讯：`title`、`category`、`cover`、`summary`、`content`、`author`、`status` |
| PUT | `/admin/news/{id}` | 编辑资讯 |
| DELETE | `/admin/news/{id}` | 删除资讯 |

## 7. 状态与错误示例

业务校验失败示例（HTTP 200）：

```json
{ "code": 400, "message": "库存不足，当前仅剩 40 5斤装", "data": null }
```

未登录 / 角色不足示例：

```json
{ "code": 401, "message": "请先登录后再操作", "data": null }
```

```json
{ "code": 403, "message": "当前账号无权访问该功能", "data": null }
```

常见业务规则：

- 只有 `COMPLETED` 订单可以评价，且一个订单只能评价一次；评价提交后为 `PENDING`，管理员审核通过后才在商品页公开。
- 商家接单时如库存不足返回 400；拒绝订单不扣库存；取消订单只在 `PENDING` 状态允许；确认完成只在 `ACCEPTED` 状态允许。
- 商品新发布或被编辑后 `auditStatus` 回到 `PENDING`；仅修改库存、上下架状态不重置审核状态。
- 农户入驻申请被驳回后可在个人中心重新提交；审核通过后 `role` 变为 `FARMER`，即可访问 `/api/farmer/**`。
- 被封禁（`status=0`）的账号登录返回 403，已有 Token 的后续请求也会被拦截返回 403。

## 8. Postman 接口测试集合

仓库提供可直接导入 Postman 或使用 Newman 运行的测试集合：

`docs/shanwei-agri.postman_collection.json`

集合包含 5 个文件夹、27 个请求、49 个断言，覆盖：

1. 登录、角色与权限（管理员 / 农户 / 消费者、未登录 401、越权 403）；
2. 商品查询接口 JSON 格式（分页结构、字段类型、仅返回审核通过且上架商品、关键字、分类、排序、详情、溯源、评价）；
3. 数据一致性（商家发布 → 待审核不可见 → 管理员通过 → 用户端刷新可见 → 修改库存同步 → 删除后 404）；
4. 采购意向流程（提交 → 查询 → 取消 → 状态校验）；
5. 数据统计（农户概览与趋势、管理员数据大屏）。

运行：

```bash
npx newman run docs/shanwei-agri.postman_collection.json
```
