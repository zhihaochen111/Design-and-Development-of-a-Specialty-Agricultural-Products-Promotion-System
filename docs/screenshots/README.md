# 界面截图索引

本目录共 49 张截图，均由 Playwright 驱动 Chromium 在运行中的系统上实际截取：

- 电脑端视口：**1440×950**（部分页面为整页长图）
- 移动端视口：**390×844**
- 截图时间：2026-12-17，数据库为 `sql/data.sql` 初始演示数据

## 一、用户端 · 电脑端

| 文件 | 页面说明 |
| --- | --- |
| `01-home-viewport.png` | 首页首屏：品牌导航、轮播图、平台数据、分类入口 |
| `01-home.png` | 首页整页长图：推荐好物、溯源介绍、入驻农户、助农资讯 |
| `02-products.png` | 商品列表：分类筛选、排序、关键字搜索、分页 |
| `03-product-detail.png` | 商品详情首屏：图片画廊、价格、库存、产地、收藏/点赞、提交采购意向、咨询商家 |
| `03-product-detail-full.png` | 商品详情整页：图文详情、生长溯源档案、买家评价、店铺信息与公告 |
| `05-shop.png` | 农户店铺主页：店铺资料、店铺公告、本店好物 |
| `06-news.png` | 助农资讯列表（按分类筛选、搜索） |
| `07-news-detail.png` | 资讯详情页 |
| `08-login.png` | 登录页（演示账号一键填充） |
| `09-register.png` | 注册页（消费者注册 / 农户入驻申请） |

## 二、个人中心（消费者）

| 文件 | 页面说明 |
| --- | --- |
| `10-user-orders.png` | 我的订单：状态标签、订单卡片、取消 / 确认完成操作 |
| `11-user-favorites.png` | 我的收藏（支持取消收藏） |
| `12-user-messages.png` | 我的留言与商家回复 |
| `13-user-reviews.png` | 我的评价管理：审核状态与商家文字回复 |
| `14-user-addresses.png` | 收货地址管理 |
| `15-user-profile.png` | 个人信息与修改密码 |
| `16-user-feedback.png` | 意见反馈与平台回复记录 |
| `17-user-apply.png` | 农户入驻申请表单 |

## 三、商家端 · 电脑端

| 文件 | 页面说明 |
| --- | --- |
| `20-farmer-dashboard.png` | 数据统计：浏览量/订单成交量/成交金额指标、近 7 日趋势折线图、待办事项与快捷操作 |
| `21-farmer-products.png` | 商品管理列表：上下架开关、审核状态、改库存、编辑、删除 |
| `22-farmer-product-form.png` | 发布农产品：基本信息、图片上传、图文详情、生长溯源档案表单 |
| `23-farmer-orders.png` | 订单处理：买家联系方式、收货地址、接单 / 拒绝操作 |
| `24-farmer-messages.png` | 留言中心 · 在线咨询留言及回复 |
| `24b-farmer-reviews.png` | 留言中心 · 买家评价及文字回复 |
| `25-farmer-notices.png` | 店铺公告管理 |
| `26-farmer-settings.png` | 店铺设置：Logo/头像/简介/联系方式与密码修改 |

## 四、管理员端 · 电脑端

| 文件 | 页面说明 |
| --- | --- |
| `30-admin-dashboard-viewport.png` | 数据大屏首屏：平台指标、农产品分类占比饼图、月度订单量趋势折线图、待办审核、快捷入口 |
| `30-admin-dashboard.png` | 数据大屏整页长图 |
| `31-admin-users.png` | 用户管理（筛选、封禁 / 解封） |
| `32-admin-farmers.png` | 农户资质审核（申请理由、店铺信息、通过 / 驳回） |
| `33-admin-products.png` | 商品审核（待审核 / 审核通过 / 审核驳回、审核意见） |
| `34-admin-categories.png` | 分类管理 |
| `35-admin-banners.png` | 轮播图管理 |
| `36-admin-news.png` | 资讯管理 |
| `37-admin-reviews.png` | 评价审核 |
| `38-admin-feedbacks.png` | 意见反馈处理 |

## 五、移动端 · 390×844

| 文件 | 页面说明 |
| --- | --- |
| `40-mobile-home.png` | 移动端首页整页：品牌头部与搜索、轮播、分类、推荐好物、溯源、农户、资讯、底部 Tab 导航 |
| `41-mobile-products.png` | 移动端商品列表 |
| `42-mobile-detail.png` | 移动端商品详情 |
| `43-mobile-orders.png` | 移动端我的订单 |
| `44-mobile-favorites.png` | 移动端我的收藏 |
| `45-mobile-addresses.png` | 移动端收货地址 |
| `46-mobile-login.png` | 移动端登录页 |
| `47-mobile-farmer-dashboard.png` | 移动端商家数据统计（抽屉菜单、统计卡片） |
| `48-mobile-farmer-products.png` | 移动端商家商品管理（可横向滚动表格） |

## 六、数据一致性 E2E 过程截图

| 文件 | 步骤说明 |
| --- | --- |
| `50-e2e-publish-form.png` | 商家在发布表单中填写商品信息并上传本地封面图片 |
| `51-e2e-farmer-products-pending.png` | 发布后商家商品列表出现新商品，状态为「待审核」 |
| `52-e2e-consumer-before-audit.png` | 审核前消费者搜索该商品，无结果 |
| `53-e2e-consumer-after-audit.png` | 管理员审核通过后，消费者刷新页面即可看到该商品（名称、价格、库存一致） |

更详细的步骤与断言见 [TEST-REPORT.md](../TEST-REPORT.md) 与 [ui-e2e-result.json](../test-results/ui-e2e-result.json)。
