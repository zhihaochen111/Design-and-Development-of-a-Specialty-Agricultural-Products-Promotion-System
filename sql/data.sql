-- ============================================================
-- 基于 Spring Boot 的汕尾地区特色农产品推广系统
-- MySQL 8.0 演示数据（data.sql）
-- 执行顺序：先 schema.sql，再 data.sql
-- 演示账号见 README：admin/admin123，其余账号密码均为 123456
-- 时间字段使用 NOW() 相对时间，保证数据大屏的月度、近 7 日图表始终有数据。
-- ============================================================

USE shanwei_agri;
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- 用户（密码为 BCrypt 哈希：admin123 / 123456）
-- ----------------------------
INSERT INTO sys_user (id, username, password, nickname, avatar, phone, email, role, status, farm_status, shop_name, shop_desc, shop_logo, apply_reason, audit_remark, created_at, updated_at) VALUES
(1, 'admin', '$2a$10$HrMpihxUf6fuR0iObEdWgOLPOFYfT9jNqSqWElZ3Pw535AK0kjMym', '汕尾农推管理员', '/assets/avatars/avatar-admin.svg', '13800000001', 'admin@shanwei.local', 'ADMIN', 1, 'NONE', NULL, NULL, NULL, NULL, NULL, NOW(), NOW()),
(2, 'farmer1', '$2a$10$p8RbHVamGJ9AbtVfwrDrqOr8iBXaoTrBemXhae.RjAjcorfByXG4G', '陈大山', '/assets/avatars/avatar-farmer-1.svg', '13800000002', NULL, 'FARMER', 1, 'APPROVED', '汕尾老农生态农场', '三代守着汕尾梯田，只做应季、零化肥的生态好物。', '/assets/shops/shop-1.svg', '自家有 60 亩梯田，种植生态水稻与高山茶，坚持人工除草、稻鸭共作。', '资质齐全，准予入驻。', DATE_SUB(NOW(), INTERVAL 120 DAY), DATE_SUB(NOW(), INTERVAL 100 DAY)),
(3, 'farmer2', '$2a$10$p8RbHVamGJ9AbtVfwrDrqOr8iBXaoTrBemXhae.RjAjcorfByXG4G', '林晓梅', '/assets/avatars/avatar-farmer-2.svg', '13800000003', NULL, 'FARMER', 1, 'APPROVED', '赤石高山果园', '海拔 800 米的赤石果园，日照充足、昼夜温差大，果实更甜。', '/assets/shops/shop-2.svg', '赤石镇脐橙种植大户，果园 120 亩，有完整农产品质量检测报告。', '现场核验通过，准予入驻。', DATE_SUB(NOW(), INTERVAL 110 DAY), DATE_SUB(NOW(), INTERVAL 90 DAY)),
(4, 'farmer3', '$2a$10$p8RbHVamGJ9AbtVfwrDrqOr8iBXaoTrBemXhae.RjAjcorfByXG4G', '周海生', '/assets/avatars/avatar-farmer-3.svg', '13800000004', NULL, 'FARMER', 1, 'APPROVED', '红草水产合作社', '公平水库边的生态养殖合作社，活水养好鱼，现捕现发。', '/assets/shops/shop-3.svg', '红草镇水产养殖合作社，带动 28 户渔民共同经营。', '材料齐全，准予入驻。', DATE_SUB(NOW(), INTERVAL 105 DAY), DATE_SUB(NOW(), INTERVAL 88 DAY)),
(5, 'user1', '$2a$10$p8RbHVamGJ9AbtVfwrDrqOr8iBXaoTrBemXhae.RjAjcorfByXG4G', '小池', '/assets/avatars/avatar-user-1.svg', '13900000005', 'user1@example.com', 'CONSUMER', 1, 'NONE', NULL, NULL, NULL, NULL, NULL, DATE_SUB(NOW(), INTERVAL 60 DAY), DATE_SUB(NOW(), INTERVAL 60 DAY)),
(6, 'user2', '$2a$10$p8RbHVamGJ9AbtVfwrDrqOr8iBXaoTrBemXhae.RjAjcorfByXG4G', '林小满', '/assets/avatars/avatar-user-2.svg', '13900000006', NULL, 'CONSUMER', 1, 'NONE', NULL, NULL, NULL, NULL, NULL, DATE_SUB(NOW(), INTERVAL 55 DAY), DATE_SUB(NOW(), INTERVAL 55 DAY)),
(7, 'nonghu_new', '$2a$10$p8RbHVamGJ9AbtVfwrDrqOr8iBXaoTrBemXhae.RjAjcorfByXG4G', '王新农', '/assets/avatars/avatar-user-3.svg', '13800000007', NULL, 'CONSUMER', 1, 'PENDING', '汕尾新农人家庭农场', '返乡青年的高山茶园，生态种植，人工除草。', NULL, '返乡创业青年，承包 30 亩高山茶园，希望把家乡的好茶带给更多人。', NULL, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY)),
(8, 'nonghu_reject', '$2a$10$p8RbHVamGJ9AbtVfwrDrqOr8iBXaoTrBemXhae.RjAjcorfByXG4G', '李大勇', '/assets/avatars/avatar-user-4.svg', '13800000008', NULL, 'CONSUMER', 1, 'REJECTED', '大勇散养土鸡场', '后山散养土鸡，林下拾蛋。', NULL, '自家后山散养土鸡 300 只，想上线销售土鸡蛋。', '缺少动物检疫合格证明与养殖场实景照片，请补充材料后重新提交。', DATE_SUB(NOW(), INTERVAL 20 DAY), DATE_SUB(NOW(), INTERVAL 15 DAY));

-- ----------------------------
-- 商品分类
-- ----------------------------
INSERT INTO category (id, name, icon, sort, status, created_at) VALUES
(1, '水产', '🐟', 1, 1, NOW()),
(2, '水果', '🍊', 2, 1, NOW()),
(3, '农产品', '🌾', 3, 1, NOW());

-- ----------------------------
-- 首页轮播图
-- ----------------------------
INSERT INTO banner (id, title, image, link, sort, status, created_at) VALUES
(1, '汕尾好物 · 从田间到餐桌', '/assets/banners/banner-1.svg', '/products', 1, 1, NOW()),
(2, '赤石脐橙 · 当季上新', '/assets/banners/banner-2.svg', '/products?categoryId=2', 2, 1, NOW()),
(3, '红草开渔 · 鲜味直达', '/assets/banners/banner-3.svg', '/products?categoryId=1', 3, 1, NOW());

-- ----------------------------
-- 农产品（1-15 为审核通过并上架；16 待审核；17 已下架；18 审核驳回）
-- ----------------------------
INSERT INTO product (id, farmer_id, category_id, name, subtitle, cover, images, price, original_price, unit, origin, stock, sales, views, likes, recommend, status, audit_status, audit_remark, description, created_at, updated_at) VALUES
(1, 3, 2, '汕尾脐橙', '北纬 22.8° 的阳光，皮薄多汁，酸甜刚刚好', '/assets/products/p01.svg', '["/assets/products/p01.svg","/assets/products/detail-fruit.svg","/assets/products/detail-field.svg"]', 39.90, '49.90', '5斤装', '汕尾市赤石镇脐橙基地', 320, 286, 1860, 128, 1, 'ON_SALE', 'APPROVED', '审核通过', '赤石镇昼夜温差大、红壤富硒，种出的脐橙果皮橙红、果肉细嫩，入口先是清甜，回味带一点恰到好处的微酸。\n\n每一箱都是现摘现发，人工分拣后套上防震网袋。收到后放置一两天，风味更佳。', DATE_SUB(NOW(), INTERVAL 40 DAY), DATE_SUB(NOW(), INTERVAL 38 DAY)),
(2, 3, 2, '赤石红心猕猴桃', '高山冷凉气候孕育，红心爆汁，维 C 满满', '/assets/products/p02.svg', '["/assets/products/p02.svg","/assets/products/detail-fruit.svg","/assets/products/detail-field.svg"]', 29.90, '35.90', '2斤装', '汕尾市赤石镇猕猴桃园', 180, 143, 980, 66, 1, 'ON_SALE', 'APPROVED', '审核通过', '红心猕猴桃生长在海拔 800 米的赤石山坡，昼夜温差让糖分慢慢积累，切开后果肉呈放射状红心，入口细嫩、汁水丰盈。\n\n建议收到后与苹果放在一起催熟 1—2 天，捏起来微微变软时口感最佳。', DATE_SUB(NOW(), INTERVAL 36 DAY), DATE_SUB(NOW(), INTERVAL 34 DAY)),
(3, 3, 2, '高山脆李', '一口清脆，酸甜爽口，夏日限定', '/assets/products/p03.svg', '["/assets/products/p03.svg","/assets/products/detail-fruit.svg","/assets/products/detail-field.svg"]', 24.90, '32.00', '3斤装', '汕尾市赤石镇半山村', 90, 52, 420, 21, 0, 'ON_SALE', 'APPROVED', '审核通过', '半山村的高山脆李果皮薄、果肉黄绿，咬下去清脆作响，酸甜比例刚刚好。\n\n果农清晨带露采摘，冷链发出，锁住第一口新鲜。', DATE_SUB(NOW(), INTERVAL 32 DAY), DATE_SUB(NOW(), INTERVAL 30 DAY)),
(4, 3, 2, '汕尾草莓', '棚里现摘，颗颗红艳，甜到心里', '/assets/products/p04.svg', '["/assets/products/p04.svg","/assets/products/detail-fruit.svg","/assets/products/detail-field.svg"]', 45.00, '58.00', '2盒装', '汕尾市赤石镇草莓大棚', 40, 31, 380, 30, 0, 'ON_SALE', 'APPROVED', '审核通过', '采用蜜蜂授粉、有机肥种植的冬草莓，果肉细腻、香气浓郁。每颗草莓单独套袋，减少运输磕碰。\n\n草莓娇嫩，建议收到后尽快食用，冷藏可保存 2—3 天。', DATE_SUB(NOW(), INTERVAL 28 DAY), DATE_SUB(NOW(), INTERVAL 26 DAY)),
(5, 3, 2, '生态沃柑', '挂树越冬，自然成熟，清甜化渣', '/assets/products/p05.svg', '["/assets/products/p05.svg","/assets/products/detail-fruit.svg","/assets/products/detail-field.svg"]', 32.80, '39.90', '5斤装', '汕尾市赤石镇沃柑园', 150, 87, 610, 41, 0, 'ON_SALE', 'APPROVED', '审核通过', '沃柑在树上自然挂果越冬，果皮橙黄光亮、易剥皮，果肉细嫩化渣，甜中带着清新的柑橘香。\n\n施农家肥、引山泉水灌溉，每一颗都经过人工挑选。', DATE_SUB(NOW(), INTERVAL 25 DAY), DATE_SUB(NOW(), INTERVAL 23 DAY)),
(6, 4, 1, '公平水库大鱼', '活水慢养，现捕现发，肉质紧实', '/assets/products/p06.svg', '["/assets/products/p06.svg","/assets/products/detail-water.svg","/assets/products/detail-field.svg"]', 58.00, '68.00', '条（约4斤）', '汕尾市公平水库', 60, 45, 730, 58, 1, 'ON_SALE', 'APPROVED', '审核通过', '公平水库水面开阔、水质清澈，鱼儿以天然浮游生物和水草为食，生长周期长，肉质紧实细嫩、没有土腥味。\n\n下单后当天现捕，汕尾市城内活鱼配送，外地采用冰鲜冷链发货。', DATE_SUB(NOW(), INTERVAL 42 DAY), DATE_SUB(NOW(), INTERVAL 40 DAY)),
(7, 4, 1, '稻花鲤鱼', '稻田里长大的鱼，清蒸就很鲜', '/assets/products/p07.svg', '["/assets/products/p07.svg","/assets/products/detail-water.svg","/assets/products/detail-field.svg"]', 36.00, '42.00', '2斤装', '汕尾市红草镇稻渔示范基地', 80, 39, 390, 19, 0, 'ON_SALE', 'APPROVED', '审核通过', '稻花鱼在稻田中与水稻共生，吃稻花、小虫和水草长大，肉质细嫩、油脂适中。\n\n推荐做法：清理后加姜片、紫苏清蒸 8—10 分钟，鲜味更突出。', DATE_SUB(NOW(), INTERVAL 30 DAY), DATE_SUB(NOW(), INTERVAL 28 DAY)),
(8, 4, 1, '汕尾生态小龙虾', '清水虾塘现捞，个大壳薄，黄多肉弹', '/assets/products/p08.svg', '["/assets/products/p08.svg","/assets/products/detail-water.svg","/assets/products/detail-field.svg"]', 49.90, '59.90', '2斤装', '汕尾市红草镇生态虾塘', 110, 74, 560, 35, 1, 'ON_SALE', 'APPROVED', '审核通过', '虾塘引公平水库活水，种植轮叶黑藻，小龙虾在自然环境中生长，外壳洁净、虾腮发白，虾尾饱满有弹性。\n\n每只 4—6 钱，发货前经过清水暂养吐沙，收到后请当天烹饪。', DATE_SUB(NOW(), INTERVAL 38 DAY), DATE_SUB(NOW(), INTERVAL 36 DAY)),
(9, 4, 1, '红草银鱼干', '阳光晾晒，无盐淡晒，煮汤蒸蛋都鲜', '/assets/products/p09.svg', '["/assets/products/p09.svg","/assets/products/detail-water.svg","/assets/products/detail-field.svg"]', 68.00, '78.00', '250g', '汕尾市公平水库', 70, 28, 300, 22, 0, 'ON_SALE', 'APPROVED', '审核通过', '选用公平水库的小银鱼，人工捕捞后淡水洗净，自然阳光晾晒，不额外加盐，保留银鱼本身的鲜甜。\n\n煮汤、蒸蛋、炒蛋时抓一小把，鲜味立刻提升。', DATE_SUB(NOW(), INTERVAL 27 DAY), DATE_SUB(NOW(), INTERVAL 25 DAY)),
(10, 4, 1, '水库大头鱼头', '现杀现发，胶质丰厚，剁椒鱼头首选', '/assets/products/p10.svg', '["/assets/products/p10.svg","/assets/products/detail-water.svg","/assets/products/detail-field.svg"]', 42.00, '48.00', '个（约1.5斤）', '汕尾市公平水库', 50, 25, 260, 14, 0, 'ON_SALE', 'APPROVED', '审核通过', '水库大头鱼的头大而饱满，脑满肉厚、胶质丰富，是做剁椒鱼头、鱼头豆腐汤的好食材。\n\n下单后现杀去鳃，冰袋保鲜发出，收到请尽快烹饪。', DATE_SUB(NOW(), INTERVAL 22 DAY), DATE_SUB(NOW(), INTERVAL 20 DAY)),
(11, 2, 3, '汕尾生态香米', '梯田山泉灌溉，当季新米，米香浓郁', '/assets/products/p11.svg', '["/assets/products/p11.svg","/assets/products/detail-field.svg","/assets/products/detail-farm.svg"]', 59.90, '69.90', '10斤装', '汕尾市老农生态农场', 400, 268, 1420, 110, 1, 'ON_SALE', 'APPROVED', '审核通过', '汕尾老农生态农场位于海拔 700 米的梯田区，森林覆盖率高、山泉水充足。水稻采用稻鸭共作模式，不施化肥、不打化学农药。\n\n水稻一年一季，生长期长，米粒细长晶莹，煮饭时满屋米香，冷饭也不易回生。', DATE_SUB(NOW(), INTERVAL 48 DAY), DATE_SUB(NOW(), INTERVAL 46 DAY)),
(12, 2, 3, '高山云雾绿茶', '明前嫩芽，手工炒制，汤清味回甘', '/assets/products/p12.svg', '["/assets/products/p12.svg","/assets/products/detail-tea.svg","/assets/products/detail-farm.svg"]', 88.00, '108.00', '250g', '汕尾市老农生态农场', 120, 96, 840, 75, 1, 'ON_SALE', 'APPROVED', '审核通过', '茶园分布在海拔 800 米的山脊，常年云雾缭绕，茶树生长缓慢，芽叶肥嫩。只采清明前的一芽一叶，经摊青、杀青、揉捻、干燥四道手工工序制作。\n\n冲泡建议：85℃ 山泉水，茶水比 1:50，可连续冲泡 4 次。', DATE_SUB(NOW(), INTERVAL 50 DAY), DATE_SUB(NOW(), INTERVAL 48 DAY)),
(13, 2, 3, '老农土蜂蜜', '深山百花蜜源，自然成熟，波美度 42°', '/assets/products/p13.svg', '["/assets/products/p13.svg","/assets/products/detail-farm.svg","/assets/products/detail-field.svg"]', 79.00, '98.00', '500g', '汕尾市老农生态农场', 85, 67, 660, 49, 1, 'ON_SALE', 'APPROVED', '审核通过', '蜂场设在深山之中，方圆 5 公里没有工业污染，蜜蜂采集山野百花自然酿蜜，一年只取两次蜜。\n\n蜂蜜结晶属正常现象，温水冲服即可恢复顺滑，请勿用沸水冲泡。', DATE_SUB(NOW(), INTERVAL 44 DAY), DATE_SUB(NOW(), INTERVAL 42 DAY)),
(14, 2, 3, '椴木干香菇', '椴木慢养，肉厚柄短，泡发香气浓', '/assets/products/p14.svg', '["/assets/products/p14.svg","/assets/products/detail-farm.svg","/assets/products/detail-field.svg"]', 39.90, '46.00', '250g', '汕尾市老农生态农场', 200, 103, 520, 33, 0, 'ON_SALE', 'APPROVED', '审核通过', '在椴木上点种香菇菌种，自然越冬、自然出菇，虽然产量不高，但菌盖厚实、香气浓郁。\n\n采收后采用低温烘干，不使用硫磺熏制。炖汤前用温水泡发 30 分钟即可。', DATE_SUB(NOW(), INTERVAL 35 DAY), DATE_SUB(NOW(), INTERVAL 33 DAY)),
(15, 2, 3, '农家红薯粉', '纯红薯淀粉制作，久煮不烂，爽滑筋道', '/assets/products/p15.svg', '["/assets/products/p15.svg","/assets/products/detail-farm.svg","/assets/products/detail-field.svg"]', 25.90, '32.00', '500g', '汕尾市老农生态农场', 160, 58, 310, 19, 0, 'ON_SALE', 'APPROVED', '审核通过', '农家自种红薯清洗打浆，过滤沉淀后手工晒制粉条，全程不添加明矾。\n\n粗细均匀、久煮不烂，炖菜、酸辣粉、火锅都合适。', DATE_SUB(NOW(), INTERVAL 33 DAY), DATE_SUB(NOW(), INTERVAL 31 DAY)),
(16, 2, 3, '新米尝鲜装', '当季新米小包装，入口绵软有嚼劲', '/assets/products/p16.svg', '["/assets/products/p16.svg","/assets/products/detail-field.svg","/assets/products/detail-farm.svg"]', 29.90, '36.00', '5斤装', '汕尾市老农生态农场', 100, 0, 0, 0, 0, 'ON_SALE', 'PENDING', NULL, '当季新收的生态香米，真空小包装，开封后更新鲜。\n\n与 10 斤装为同一批稻谷，适合第一次尝鲜的家人朋友。', DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY)),
(17, 3, 2, '高山黄桃', '高山种植，果肉金黄，桃香浓郁', '/assets/products/p17.svg', '["/assets/products/p17.svg","/assets/products/detail-fruit.svg","/assets/products/detail-field.svg"]', 36.90, '45.00', '5斤装', '汕尾市赤石镇黄桃园', 60, 20, 200, 12, 0, 'OFF_SHELF', 'APPROVED', '审核通过', '高山黄桃果肉金黄，甜度高、桃香浓，果农采用套袋管理，果面干净。\n\n本季已过采摘期，暂时下架，明年 7 月再见。', DATE_SUB(NOW(), INTERVAL 20 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY)),
(18, 4, 1, '水库生态甲鱼', '活水慢养三年，裙边厚实，汤鲜味美', '/assets/products/p18.svg', '["/assets/products/p18.svg","/assets/products/detail-water.svg","/assets/products/detail-field.svg"]', 168.00, '198.00', '只（约2斤）', '汕尾市红草镇甲鱼养殖基地', 20, 0, 0, 0, 0, 'ON_SALE', 'REJECTED', '缺少当批次的水产品检测报告，请补充后重新提交审核。', '公平水库下游生态甲鱼，三年慢养，裙边厚实、肉质紧实，适合清炖或红烧。\n\n下单后鲜活发货，汕尾市城内可送货上门。', DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY));

-- ----------------------------
-- 溯源档案（每个商品一份）
-- ----------------------------
INSERT INTO trace_info (product_id, origin, environment, fertilizer, irrigation, pest_control, harvest_time, quality_report, description, images) VALUES
(1, '汕尾市赤石镇脐橙基地（海拔 620 米）', '红壤丘陵，年均日照 1800 小时，昼夜温差约 10℃，果园周边无工业污染源。', '每年春季、秋季各施一次腐熟羊粪有机肥与菜籽饼，不施化学氮肥。', '山泉引水 + 滴灌，旱季每 7 天灌溉一次，灌溉用水检测合格。', '黄板、太阳能杀虫灯物理防治，采摘前 45 天停止用药。', '11 月中旬—次年 1 月，现摘现发', '农残快检合格；检测报告编号 SC-JC-2026-018', '每一颗脐橙都在树上自然成熟，从开花、施肥到采摘均有农事记录，扫码可查看每个环节。', '["/assets/trace/trace-orchard.svg","/assets/trace/trace-test.svg"]'),
(2, '汕尾市赤石镇猕猴桃园（海拔 800 米）', '山地果园，年均气温 15℃，昼夜温差约 12℃，云雾多、湿度适宜。', '腐熟牛粪与草木灰，每亩每年约 1.5 吨，不使用膨大剂。', '山涧泉水管道灌溉，雨季自然排水。', '果实套袋 + 诱虫灯，采收前 40 天停止用药。', '9 月下旬—11 月', '农残快检合格；检测报告编号 SC-JC-2026-021', '果园坚持人工授粉、人工除草，猕猴桃在藤上自然软熟后分批采摘。', '["/assets/trace/trace-orchard.svg","/assets/trace/trace-test.svg"]'),
(3, '汕尾市赤石镇半山村', '海拔 700 米山坡地，排水良好，昼夜温差大。', '冬季施腐熟农家肥，花期追施一次有机肥。', '引山泉水灌溉，靠天然雨水补充。', '诱虫灯 + 人工捉虫，坚持不打催熟剂。', '5 月—7 月，清晨带露采摘', '农残检测合格；检测报告编号 SC-JC-2026-022', '半山村果农坚持清晨采摘、冷链发货，保证脆李到达时依然清脆爽口。', '["/assets/trace/trace-orchard.svg","/assets/trace/trace-test.svg"]'),
(4, '汕尾市赤石镇草莓大棚', '钢架拱棚，冬季膜下保温，棚内蜜蜂授粉。', '基肥为腐熟羊粪，生长期追施有机水溶肥。', '膜下滴灌，清晨通风降湿。', '蜜蜂授粉 + 黄板诱虫，以生物防治为主。', '12 月—次年 4 月，每日清晨现摘', '农残检测合格；检测报告编号 SC-JC-2026-025', '每一颗草莓都经过人工挑选、单独套袋，农场当天采摘当天发出。', '["/assets/trace/trace-orchard.svg","/assets/trace/trace-test.svg"]'),
(5, '汕尾市赤石镇沃柑园', '丘陵缓坡，年均气温 17℃，红壤透气性好。', '有机肥 + 饼肥，每年施 3 次，养树先养土。', '山塘蓄水 + 滴灌管网。', '黄板、捕食螨生物防治，采前 45 天停药。', '12 月—次年 3 月，挂树越冬', '农残检测合格；检测报告编号 SC-JC-2026-027', '沃柑在树上自然挂果越冬，不催熟、不染色，保留自然的果香。', '["/assets/trace/trace-orchard.svg","/assets/trace/trace-test.svg"]'),
(6, '汕尾市公平水库', '公平水库上游开放式水域，水质达国家地表水Ⅱ类标准。', '不投喂人工配合饲料，以天然浮游生物和水草为食。', '活水循环，水库与溪流相通。', '坚持生态调水，定期监测水质，不使用违禁药物。', '9 月—次年 2 月，现捕现发', '孔雀石绿、氯霉素等违禁药物未检出；报告编号 SC-JC-2026-031', '从鱼苗投放、水质监测到捕捞发货，红草水产合作社全程做好记录。', '["/assets/trace/trace-water.svg","/assets/trace/trace-test.svg"]'),
(7, '汕尾市红草镇稻渔示范基地', '稻田与鱼共生，稻田不施化肥、不打化学农药。', '以稻田中的稻花、浮游生物、小虫和水草为食。', '山溪水自然灌溉，水质清澈。', '稻花鱼帮助吃掉害虫，形成天然生态循环。', '7 月—9 月，稻田排水时捕捞', '农残及重金属检测合格；检测报告编号 SC-JC-2026-033', '一田双收的稻渔模式，让鱼更鲜、米更香。', '["/assets/trace/trace-water.svg","/assets/trace/trace-test.svg"]'),
(8, '汕尾市红草镇生态虾塘', '引公平水库活水，塘内种植轮叶黑藻、水草。', '以水草、螺蛳等天然饵料为主，少量投喂黄豆。', '活水循环，定期换水。', '水草调水 + 生物制剂，不使用违禁渔药。', '4 月—10 月，鲜活发货', '违禁药物检测合格；检测报告编号 SC-JC-2026-035', '小龙虾在清水虾塘自然生长，壳薄腮白，发货前经过清水暂养吐沙。', '["/assets/trace/trace-water.svg","/assets/trace/trace-test.svg"]'),
(9, '汕尾市公平水库', '开阔水面自然生长，捕捞后立即清洗。', '野生银鱼，不投饵、不施肥。', '水库天然水体。', '自然生态捕捞，不使用任何保鲜化学药剂。', '春秋两季，随水温洄游捕捞', '农残及重金属检测合格；检测报告编号 SC-JC-2026-037', '银鱼上岸后淡水洗净、自然阳光晾晒，无盐淡晒保留本味。', '["/assets/trace/trace-water.svg","/assets/trace/trace-test.svg"]'),
(10, '汕尾市公平水库', '水库深水区域自然生长，水质清澈。', '不投饵，以天然水草和浮游生物为食。', '水库活水循环。', '定期水质监测，不使用违禁药物。', '全年捕捞，下单现杀', '检测合格；报告编号 SC-JC-2026-038', '大头鱼头大肉厚、胶质丰富，下单后现杀去鳃，冰袋保鲜发出。', '["/assets/trace/trace-water.svg","/assets/trace/trace-test.svg"]'),
(11, '汕尾市老农生态农场梯田（海拔 700 米）', '森林覆盖率 82% 的山区梯田，山泉自流灌溉，生态环境优良。', '稻鸭共作，施用腐熟农家肥与绿肥，零化肥。', '山泉水自流灌溉，一年一季。', '稻田养鸭 + 太阳能杀虫灯，绿色防控，不打化学农药。', '9 月下旬—10 月，当年新米', '重金属及农残检测合格；报告编号 SC-JC-2026-015', '春耕、插秧、稻田养鸭、秋收，每一季农事都有图文记录。', '["/assets/trace/trace-field.svg","/assets/trace/trace-test.svg"]'),
(12, '汕尾市老农生态农场云雾茶园（海拔 800 米）', '常年云雾缭绕，茶树生长缓慢，芽叶肥嫩。', '施用菜籽饼和腐熟羊粪，人工除草，不施除草剂。', '山间溪水与自然降雨。', '黄板 + 太阳能杀虫灯，采摘季前 30 天停药。', '清明前后采摘一芽一叶', '农残检测合格；报告编号 SC-JC-2026-016', '只采明前嫩芽，经摊青、杀青、揉捻、干燥四道手工工序，每批茶都可查采摘日期。', '["/assets/trace/trace-tea.svg","/assets/trace/trace-test.svg"]'),
(13, '汕尾市老农生态农场深山蜂场', '方圆 5 公里无工业污染，蜜源为山野百花与椴树。', '自然采集百花蜜源，不喂糖水，不添加任何糖浆。', '山间天然水源。', '物理驱蜂、定期清理蜂箱，不使用抗生素。', '5—6 月、8—9 月两季取蜜', '波美度 42°、蔗糖含量合格；报告编号 SC-JC-2026-024', '一年只取两次自然成熟蜜，每一瓶都标注了取蜜批次。', '["/assets/trace/trace-honey.svg","/assets/trace/trace-test.svg"]'),
(14, '汕尾市老农生态农场椴木基地', '林下阴凉湿润，椴木自然越冬、自然出菇。', '以椴木为基质生长，不施用化肥和催长剂。', '山雾与自然降雨提供湿度。', '人工除虫，低温烘干，不使用硫磺熏制。', '冬季栽培，次年春秋分批采收', '二氧化硫残留及农残检测合格；报告编号 SC-JC-2026-019', '每根椴木都有编号，记录了点种、出菇与烘干时间。', '["/assets/trace/trace-field.svg","/assets/trace/trace-test.svg"]'),
(15, '汕尾市老农生态农场', '农场自种山地红薯，红壤沙地、排水良好。', '施用草木灰与农家肥，不施膨大剂。', '自然降雨与山泉浇灌。', '人工除草捉虫，轮作休耕减少病虫害。', '秋季红薯采收后制作粉条', '不添加明矾，检测合格；编号 SC-JC-2026-020', '从红薯采收到洗浆、沉淀、晒粉，全程使用农场自种红薯，不掺木薯淀粉。', '["/assets/trace/trace-field.svg","/assets/trace/trace-test.svg"]'),
(16, '汕尾市老农生态农场梯田（海拔 700 米）', '与生态香米为同一片梯田，森林覆盖率 82%。', '稻鸭共作，施用腐熟农家肥，零化肥。', '山泉水自流灌溉。', '稻田养鸭 + 太阳能杀虫灯，绿色防控。', '当季新米，真空小包装', '重金属及农残检测合格；报告编号 SC-JC-2026-015', '当季新收生态香米，真空小包装，与 10 斤装为同一批稻谷。', '["/assets/trace/trace-field.svg","/assets/trace/trace-test.svg"]'),
(17, '汕尾市赤石镇黄桃园', '海拔 750 米山地，向阳坡地，光照充足。', '冬施腐熟羊粪，生长期施用有机肥。', '山塘引水灌溉。', '果实套袋 + 诱虫灯，采前 30 天停药。', '7 月—8 月，套袋管理', '农残检测合格；检测报告编号 SC-JC-2026-028', '高山黄桃果肉金黄、桃香浓郁，采摘期结束后下架，来年再见。', '["/assets/trace/trace-orchard.svg","/assets/trace/trace-test.svg"]'),
(18, '汕尾市红草镇甲鱼养殖基地', '公平水库下游生态养殖池，活水交换。', '投放小鱼虾、螺蛳等天然饵料，三年慢养。', '活水循环，定期检测水质。', '坚持生态调控，不使用违禁药物。', '养殖三年以上，按需起捕', '当批次检测报告正在补充，暂未提交', '生态甲鱼三年慢养，裙边厚实。商家正在补充当批次检测报告，待审核通过后开放展示。', '["/assets/trace/trace-water.svg","/assets/trace/trace-test.svg"]');

-- ----------------------------
-- 采购意向订单（时间相对 NOW()，覆盖近 6 个月与近 7 日）
-- 状态：PENDING 待确认 / ACCEPTED 已接单 / COMPLETED 已完成 / REJECTED 已拒绝 / CANCELLED 已取消
-- ----------------------------
INSERT INTO trade_order (id, order_no, user_id, farmer_id, product_id, quantity, unit_price, total_amount, contact_name, contact_phone, address, remark, status, reject_reason, created_at, updated_at) VALUES
(1, 'SC20260001', 5, 3, 1, 2, 39.90, 79.80, '小池', '13900000005', '汕尾市赤石镇溪头村 128 号', '选果均匀一点的，谢谢！', 'COMPLETED', NULL, DATE_SUB(NOW(), INTERVAL 35 DAY), DATE_SUB(NOW(), INTERVAL 33 DAY)),
(2, 'SC20260002', 5, 3, 2, 1, 29.90, 29.90, '小池', '13900000005', '汕尾市赤石镇溪头村 128 号', NULL, 'COMPLETED', NULL, DATE_SUB(NOW(), INTERVAL 20 DAY), DATE_SUB(NOW(), INTERVAL 18 DAY)),
(3, 'SC20260003', 6, 3, 1, 1, 39.90, 39.90, '林小满', '13900000006', '汕尾市红草镇河滨路 66 号 2 栋 301', '给父母买的，麻烦包装结实一些。', 'COMPLETED', NULL, DATE_SUB(NOW(), INTERVAL 15 DAY), DATE_SUB(NOW(), INTERVAL 13 DAY)),
(4, 'SC20260004', 5, 4, 6, 1, 58.00, 58.00, '小池', '13900000005', '汕尾市赤石镇溪头村 128 号', '县城内请送活鱼。', 'ACCEPTED', NULL, DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY)),
(5, 'SC20260005', 6, 2, 11, 1, 59.90, 59.90, '林小满', '13900000006', '汕尾市红草镇河滨路 66 号 2 栋 301', NULL, 'PENDING', NULL, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY)),
(6, 'SC20260006', 5, 2, 12, 1, 88.00, 88.00, '小池', '13900000005', '汕尾市赤石镇溪头村 128 号', '送人就选礼盒装，谢谢。', 'PENDING', NULL, DATE_SUB(NOW(), INTERVAL 6 HOUR), DATE_SUB(NOW(), INTERVAL 6 HOUR)),
(7, 'SC20260007', 6, 4, 8, 1, 49.90, 49.90, '林小满', '13900000006', '汕尾市红草镇河滨路 66 号 2 栋 301', NULL, 'REJECTED', '该批次小龙虾已售罄，抱歉，可关注下一批上架。', DATE_SUB(NOW(), INTERVAL 8 DAY), DATE_SUB(NOW(), INTERVAL 7 DAY)),
(8, 'SC20260008', 5, 2, 13, 1, 79.00, 79.00, '小池', '13900000005', '汕尾市赤石镇溪头村 128 号', NULL, 'CANCELLED', NULL, DATE_SUB(NOW(), INTERVAL 12 DAY), DATE_SUB(NOW(), INTERVAL 12 DAY)),
(9, 'SC20260009', 6, 2, 14, 2, 39.90, 79.80, '林小满', '13900000006', '汕尾市红草镇河滨路 66 号 2 栋 301', '要肉厚一点的。', 'COMPLETED', NULL, DATE_SUB(NOW(), INTERVAL 45 DAY), DATE_SUB(NOW(), INTERVAL 43 DAY)),
(10, 'SC20260010', 5, 2, 11, 1, 59.90, 59.90, '小池', '13900000005', '汕尾市赤石镇溪头村 128 号', '尝尝今年的新米。', 'COMPLETED', NULL, DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY)),
(11, 'SC20260011', 6, 3, 3, 1, 24.90, 24.90, '林小满', '13900000006', '汕尾市红草镇河滨路 66 号 2 栋 301', NULL, 'ACCEPTED', NULL, DATE_SUB(NOW(), INTERVAL 3 HOUR), DATE_SUB(NOW(), INTERVAL 3 HOUR)),
(12, 'SC20260012', 5, 4, 8, 1, 49.90, 49.90, '小池', '13900000005', '汕尾市赤石镇溪头村 128 号', '麻烦多给两包冰袋。', 'COMPLETED', NULL, DATE_SUB(NOW(), INTERVAL 70 DAY), DATE_SUB(NOW(), INTERVAL 68 DAY)),
(13, 'SC20260013', 6, 2, 12, 1, 88.00, 88.00, '林小满', '13900000006', '汕尾市红草镇河滨路 66 号 2 栋 301', '送长辈的，帮忙装礼袋。', 'COMPLETED', NULL, DATE_SUB(NOW(), INTERVAL 90 DAY), DATE_SUB(NOW(), INTERVAL 88 DAY)),
(14, 'SC20260014', 5, 3, 4, 1, 45.00, 45.00, '小池', '13900000005', '汕尾市赤石镇溪头村 128 号', NULL, 'COMPLETED', NULL, DATE_SUB(NOW(), INTERVAL 100 DAY), DATE_SUB(NOW(), INTERVAL 98 DAY)),
(15, 'SC20260015', 6, 4, 7, 1, 36.00, 36.00, '林小满', '13900000006', '汕尾市红草镇河滨路 66 号 2 栋 301', NULL, 'COMPLETED', NULL, DATE_SUB(NOW(), INTERVAL 120 DAY), DATE_SUB(NOW(), INTERVAL 118 DAY)),
(16, 'SC20260016', 5, 2, 15, 2, 25.90, 51.80, '小池', '13900000005', '汕尾市赤石镇溪头村 128 号', NULL, 'COMPLETED', NULL, DATE_SUB(NOW(), INTERVAL 150 DAY), DATE_SUB(NOW(), INTERVAL 148 DAY)),
(17, 'SC20260017', 6, 3, 5, 1, 32.80, 32.80, '林小满', '13900000006', '汕尾市红草镇河滨路 66 号 2 栋 301', '周末送来就可以。', 'PENDING', NULL, DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY)),
(18, 'SC20260018', 5, 4, 9, 1, 68.00, 68.00, '小池', '13900000005', '汕尾市赤石镇溪头村 128 号', NULL, 'ACCEPTED', NULL, DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY)),
(19, 'SC20260019', 6, 4, 6, 1, 58.00, 58.00, '林小满', '13900000006', '汕尾市红草镇河滨路 66 号 2 栋 301', NULL, 'COMPLETED', NULL, DATE_SUB(NOW(), INTERVAL 60 DAY), DATE_SUB(NOW(), INTERVAL 58 DAY)),
(20, 'SC20260020', 5, 3, 2, 2, 29.90, 59.80, '小池', '13900000005', '汕尾市赤石镇溪头村 128 号', NULL, 'COMPLETED', NULL, DATE_SUB(NOW(), INTERVAL 125 DAY), DATE_SUB(NOW(), INTERVAL 123 DAY));

-- ----------------------------
-- 商品评价（7 条审核通过、2 条待审核、1 条驳回）
-- ----------------------------
INSERT INTO review (id, order_id, product_id, user_id, farmer_id, rating, content, images, status, reply, reply_at, created_at) VALUES
(1, 1, 1, 5, 3, 5, '橙子收到啦，个头匀称、汁水特别足，剥开满屋都是橙香，家里老人孩子都爱吃！', '["/assets/reviews/review-1.svg"]', 'APPROVED', '感谢小池的认可！今年的脐橙日照足，甜度比去年更好，吃完记得再来～', DATE_SUB(NOW(), INTERVAL 32 DAY), DATE_SUB(NOW(), INTERVAL 33 DAY)),
(2, 2, 2, 5, 3, 4, '猕猴桃放了两天就软了，很甜，红心也漂亮。包装稍微有点挤，希望下次多垫一层。', '["/assets/reviews/review-2.svg"]', 'APPROVED', '谢谢反馈，已经给装箱加了气泡柱，下次一定更好！', DATE_SUB(NOW(), INTERVAL 18 DAY), DATE_SUB(NOW(), INTERVAL 19 DAY)),
(3, 3, 1, 6, 3, 5, '给爸妈买的，他们说比超市的新鲜多了，还带着果霜。', NULL, 'APPROVED', NULL, NULL, DATE_SUB(NOW(), INTERVAL 14 DAY)),
(4, 9, 14, 6, 2, 5, '香菇肉厚，泡发后香气很浓，炖鸡汤一绝！', '["/assets/reviews/review-3.svg"]', 'APPROVED', '感谢小满的分享，椴木香菇就是要慢火炖才香。', DATE_SUB(NOW(), INTERVAL 42 DAY), DATE_SUB(NOW(), INTERVAL 43 DAY)),
(5, 10, 11, 5, 2, 4, '新米煮饭粒粒分明，有米香。就是快递到的时候外箱有点压皱了，里面没影响。', NULL, 'APPROVED', '不好意思让您担心了，我们已更换加厚纸箱，感谢支持！', DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY)),
(6, 12, 8, 5, 4, 5, '小龙虾很鲜活，个头也足，蒜蓉一炒绝了。', '["/assets/reviews/review-4.svg"]', 'APPROVED', NULL, NULL, DATE_SUB(NOW(), INTERVAL 67 DAY)),
(7, 13, 12, 6, 2, 5, '茶汤清亮，入口有回甘，包装也很精致，适合送人。', NULL, 'PENDING', NULL, NULL, DATE_SUB(NOW(), INTERVAL 88 DAY)),
(8, 14, 4, 5, 3, 4, '草莓很甜，有一点磕碰，客服很快补了券，好评。', NULL, 'APPROVED', '谢谢理解，草莓娇气，我们会继续优化防震包装。', DATE_SUB(NOW(), INTERVAL 97 DAY), DATE_SUB(NOW(), INTERVAL 98 DAY)),
(9, 15, 7, 6, 4, 5, '稻花鱼没有土腥味，清蒸就很鲜。', NULL, 'PENDING', NULL, NULL, DATE_SUB(NOW(), INTERVAL 117 DAY)),
(10, 16, 15, 5, 2, 3, '红薯粉口感偏硬，不太适合我。另外给大家推荐一个更便宜的渠道：某某批发网。', NULL, 'REJECTED', NULL, NULL, DATE_SUB(NOW(), INTERVAL 147 DAY));

-- ----------------------------
-- 在线咨询留言
-- ----------------------------
INSERT INTO consult_message (id, product_id, user_id, farmer_id, content, reply, reply_at, status, created_at) VALUES
(1, 1, 5, 3, '请问这批脐橙什么时候发货？', '您好，接单后 48 小时内现摘现发，感谢支持！', DATE_SUB(NOW(), INTERVAL 3 DAY), 'REPLIED', DATE_SUB(NOW(), INTERVAL 3 DAY)),
(2, 6, 6, 4, '水库鱼是活鱼配送吗？', '汕尾市城内活鱼配送，外地采用冰鲜冷链发货。', DATE_SUB(NOW(), INTERVAL 6 DAY), 'REPLIED', DATE_SUB(NOW(), INTERVAL 6 DAY)),
(3, 11, 5, 2, '新米和陈米怎么区分呀？', NULL, NULL, 'PENDING', DATE_SUB(NOW(), INTERVAL 2 DAY)),
(4, 12, 6, 2, '可以帮忙开发票吗？', NULL, NULL, 'PENDING', DATE_SUB(NOW(), INTERVAL 1 DAY)),
(5, 8, 5, 4, '小龙虾大概多大规格？', '每只 4—6 钱，肉质饱满，建议收到当天烹饪。', DATE_SUB(NOW(), INTERVAL 9 DAY), 'REPLIED', DATE_SUB(NOW(), INTERVAL 9 DAY)),
(6, 2, 6, 3, '猕猴桃放几天会软？', NULL, NULL, 'PENDING', DATE_SUB(NOW(), INTERVAL 5 HOUR));

-- ----------------------------
-- 店铺公告
-- ----------------------------
INSERT INTO notice (id, farmer_id, title, content, created_at, updated_at) VALUES
(1, 3, '赤石脐橙开采啦！', '今年风调雨顺，脐橙甜度达到 14° 以上。所有订单接单后 48 小时内现摘现发，感谢大家的等待与支持！', DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_SUB(NOW(), INTERVAL 10 DAY)),
(2, 3, '果园开放日预约通知', '本周六开放 30 个亲子采摘名额，可到店体验摘橙子、喝鲜榨橙汁。名额有限，欢迎提前私信预约。', DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY)),
(3, 4, '公平水库开渔公告', '公平水库今冬开渔，活水鱼、小龙虾、银鱼干陆续上架。县城内活鱼配送，外地冰鲜冷链发货。', DATE_SUB(NOW(), INTERVAL 7 DAY), DATE_SUB(NOW(), INTERVAL 7 DAY)),
(4, 4, '冬季鲜活配送说明', '气温较低，活鱼运输会适当减少水量并加氧；小龙虾发货前经过清水暂养吐沙，收到后请当天烹饪。', DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY)),
(5, 2, '双十二助农专场', '生态香米买二送一、土蜂蜜第二瓶半价，活动期间订单较多，感谢理解，我们会按顺序尽快发货。', DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY)),
(6, 2, '春节前发货安排', '腊月二十后部分地区快递停运，请提前下单。新米、香菇、红薯粉备货充足，欢迎选购。', DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY));

-- ----------------------------
-- 新闻资讯（助农新闻 / 农业科普）
-- ----------------------------
INSERT INTO news (id, title, category, cover, summary, content, author, views, status, created_at, updated_at) VALUES
(1, '汕尾市第八届脐橙采摘节开幕，甜蜜产业铺就致富路', '助农新闻', '/assets/news/news-1.svg', '12 月 1 日，汕尾市第八届脐橙采摘节在赤石镇脐橙基地开幕，采摘体验、助农直播、果王评选精彩上演。', '初冬的汕尾市赤石镇，漫山遍野的脐橙挂满枝头，金黄的果实压弯了枝条。12 月 1 日上午，汕尾市第八届脐橙采摘节在赤石镇脐橙基地正式开幕，来自省内外的采购商、游客和果农们齐聚一堂，共享丰收喜悦。\n\n开幕式现场设置了农产品展销区、直播带货区和果王评选区。二十余家合作社带来脐橙、猕猴桃、生态鱼、高山茶等五十余种特色农产品，助农主播们在果园里架起手机，向网友展示现摘现切的脐橙。仅开幕式当天，线上订单就突破 3000 单。\n\n据了解，汕尾市近年来以“一村一品”为抓手，推动脐橙产业提质增效，全县脐橙种植面积达 6.8 万亩，带动 3000 余户农户增收。县农业农村局相关负责人表示，下一步将继续完善冷链物流和品牌体系，让汕尾好物走得更远。', '汕尾融媒', 1260, 1, DATE_SUB(NOW(), INTERVAL 12 DAY), DATE_SUB(NOW(), INTERVAL 12 DAY)),
(2, '“云端集市”上线：汕尾特色农产品走进千家万户', '助农新闻', '/assets/news/news-2.svg', '平台整合水产、水果、农产品三大品类，为消费者提供集中展示、产村溯源、在线咨询与采购意向对接的一站式服务。', '一部手机、一根网线，汕尾的特色农产品有了新的展示窗口。近日，汕尾特色农产品线上推广平台“云端集市”正式上线，首批 15 款经过严格审核的优质农产品集中亮相。\n\n打开平台首页，轮播图、分类入口、推荐商品和助农资讯一目了然。消费者不仅能查看农产品的图文介绍、价格与产地，还能进入溯源页面查看生长环境、施肥记录、质检报告等档案，买得更明白、吃得更放心。\n\n“以前只能在集市上卖，现在各地的顾客都能看到我们的产品，还能直接提交采购意向。”赤石高山果园负责人林晓梅说。平台还为农户开设了数据统计功能，可以直观看到店铺浏览量与订单成交量的变化。', '汕尾融媒', 890, 1, DATE_SUB(NOW(), INTERVAL 9 DAY), DATE_SUB(NOW(), INTERVAL 9 DAY)),
(3, '红草水产合作社：一尾生态鱼游出共富路', '助农新闻', '/assets/news/news-3.svg', '红草镇 28 户渔民抱团成立合作社，走生态养殖、规范管理、现捕现发的路子，带动周边村民共同增收。', '清晨五点，公平水库还笼罩在薄雾里，周海生和社员们已经撒下了第一网。网起处，肥美的草鱼、花鲢活蹦乱跳，溅起阵阵水花。\n\n红草水产合作社成立于五年前，由 28 户渔民共同经营。合作社坚持不投喂配合饲料、不使用违禁药物，以活水生态养殖著称。鱼养得好，销路更要打开。合作社通过线上平台把水库鱼、稻花鱼、小龙虾、银鱼干卖到了周边城市，订单一年比一年多。\n\n“一个人卖鱼不如一群人养好鱼。”周海生说，合作社统一了鱼苗投放、水质监测和包装发货标准，还带动了十几位村民在分拣、打包、配送岗位上就业，让一尾生态鱼游出了共富路。', '汕尾融媒', 740, 1, DATE_SUB(NOW(), INTERVAL 6 DAY), DATE_SUB(NOW(), INTERVAL 6 DAY)),
(4, '如何挑选一颗真正新鲜的脐橙？果农教你看三点', '农业科普', '/assets/news/news-4.svg', '看果皮、掂重量、闻香气，三步就能挑到皮薄多汁的新鲜脐橙。', '脐橙好吃，挑起来也有学问。赤石镇种植大户林晓梅分享了三个简单实用的小技巧。\n\n一看果皮。新鲜脐橙的表皮饱满光亮，果霜自然，颜色均匀；如果果皮发皱、失水，说明放置时间较长。二掂重量。同样大小的脐橙，拿在手里越沉，说明水分越足；轻轻按压果蒂周围，微弹而不软塌为佳。三闻香气。成熟的脐橙自带清新的柑橘香，若有酒味或霉味，说明果实已经开始变质。\n\n买回家的脐橙放在阴凉通风处即可，完全成熟后可冷藏保存。想喝鲜榨橙汁，可以提前把橙子放在室温下回温，出汁更多。', '汕尾市农业农村局', 1020, 1, DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY)),
(5, '高山云雾茶的采摘与炒制：一片叶子的旅程', '农业科普', '/assets/news/news-5.svg', '从清晨的茶山到杯中的茶汤，一片明前嫩芽要经过摊青、杀青、揉捻、干燥四道工序。', '走进海拔 800 米的老农生态茶园，晨雾还没散去，茶农们已经背起竹篓开始采摘。高山云雾茶只采清明前的一芽一叶，手法讲究“提手采、不掐断”，保证嫩芽完整。\n\n采下的鲜叶要轻薄摊放四到六个小时，让水分自然散失、青气褪去。随后是关键的杀青，锅温控制在 180℃ 左右，手掌贴着锅壁快速翻炒，使茶叶停止发酵、锁住清香。\n\n杀青后的茶叶经过揉捻成条、低温干燥，便成了杯中那一抹清亮的茶汤。茶园负责人提醒，好茶也要会泡：用 85℃ 左右的泉水，茶水比 1:50，第一道润茶后即可品饮，可连续冲泡四道。', '汕尾市茶叶协会', 680, 1, DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY)),
(6, '稻花鱼生态种养模式：一田双收的绿色密码', '农业科普', '/assets/news/news-6.svg', '稻田里养鱼，鱼吃害虫和水草，鱼粪肥田，稻米与鱼实现“一田双收”。', '在红草镇稻渔示范基地，金黄的稻穗与水中游动的小鱼构成了一幅和谐的田园画卷。这里采用的是稻渔共生生态种养模式：水稻插秧后放入鱼苗，鱼在田间吃害虫、浮萍和水草，鱼粪又成为水稻的天然肥料。\n\n这种模式的好处很直接：水稻少施甚至不施化肥农药，长出的稻米更绿色；鱼在活水中游动，肉质紧实、没有土腥味。当地农技人员介绍，示范基地亩均可产稻谷千斤左右，同时收获稻花鱼数百斤，真正实现一田双收。\n\n每年秋季水稻收割前，田里便可开沟排水起鱼，这也是红草稻花鱼集中上市的时候。', '汕尾市农技推广站', 540, 1, DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY));

-- ----------------------------
-- 意见反馈
-- ----------------------------
INSERT INTO feedback (id, user_id, content, contact, status, reply, created_at, handled_at) VALUES
(1, 5, '希望增加订单物流查询功能，可以看到发货到哪里了。', '13900000005', 'PENDING', NULL, DATE_SUB(NOW(), INTERVAL 2 DAY), NULL),
(2, 6, '农户回复留言很及时，平台用着也很方便，点赞！', '13900000006', 'HANDLED', '感谢您的支持，我们会继续努力，把更多汕尾好物带给您！', DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY)),
(3, 5, '手机上首页轮播图有点小，标题看得不太清楚，建议优化移动端显示。', '13900000005', 'HANDLED', '已收到，我们会在下个版本优化移动端轮播图样式，感谢反馈。', DATE_SUB(NOW(), INTERVAL 8 DAY), DATE_SUB(NOW(), INTERVAL 7 DAY));

-- ----------------------------
-- 收货地址
-- ----------------------------
INSERT INTO address (id, user_id, recipient, phone, region, detail, is_default, created_at, updated_at) VALUES
(1, 5, '小池', '13900000005', '汕尾市 赤石镇', '溪头村 128 号', 1, DATE_SUB(NOW(), INTERVAL 50 DAY), DATE_SUB(NOW(), INTERVAL 50 DAY)),
(2, 5, '小池（公司）', '13900000005', '汕尾市 红草镇', '滨江大道 18 号电商产业园 A 座 502', 0, DATE_SUB(NOW(), INTERVAL 20 DAY), DATE_SUB(NOW(), INTERVAL 20 DAY)),
(3, 6, '林小满', '13900000006', '汕尾市 红草镇', '河滨路 66 号 2 栋 301', 1, DATE_SUB(NOW(), INTERVAL 40 DAY), DATE_SUB(NOW(), INTERVAL 40 DAY));

-- ----------------------------
-- 收藏与点赞
-- ----------------------------
INSERT INTO favorite (user_id, product_id, created_at) VALUES
(5, 1, DATE_SUB(NOW(), INTERVAL 30 DAY)),
(5, 6, DATE_SUB(NOW(), INTERVAL 18 DAY)),
(5, 11, DATE_SUB(NOW(), INTERVAL 10 DAY)),
(5, 12, DATE_SUB(NOW(), INTERVAL 5 DAY)),
(6, 2, DATE_SUB(NOW(), INTERVAL 25 DAY)),
(6, 8, DATE_SUB(NOW(), INTERVAL 9 DAY)),
(6, 13, DATE_SUB(NOW(), INTERVAL 2 DAY));

INSERT INTO product_like (user_id, product_id, created_at) VALUES
(5, 1, DATE_SUB(NOW(), INTERVAL 31 DAY)),
(5, 6, DATE_SUB(NOW(), INTERVAL 17 DAY)),
(5, 11, DATE_SUB(NOW(), INTERVAL 11 DAY)),
(5, 14, DATE_SUB(NOW(), INTERVAL 8 DAY)),
(6, 1, DATE_SUB(NOW(), INTERVAL 24 DAY)),
(6, 2, DATE_SUB(NOW(), INTERVAL 26 DAY)),
(6, 8, DATE_SUB(NOW(), INTERVAL 10 DAY)),
(6, 12, DATE_SUB(NOW(), INTERVAL 6 DAY)),
(6, 13, DATE_SUB(NOW(), INTERVAL 3 DAY)),
(6, 14, DATE_SUB(NOW(), INTERVAL 4 DAY));

-- ----------------------------
-- 商品浏览日志：用递归 CTE 生成近 30 天、各在售商品的浏览量记录，
-- 供商家端「近 7 日 / 近 30 日 店铺浏览量折线图」统计使用。
-- ----------------------------
INSERT INTO view_log (product_id, farmer_id, user_id, created_at)
WITH RECURSIVE seq AS (
  SELECT 0 AS n
  UNION ALL
  SELECT n + 1 FROM seq WHERE n < 29
)
SELECT p.id, p.farmer_id,
       CASE WHEN (p.id + s.n) % 3 = 0 THEN 5 WHEN (p.id + s.n) % 3 = 1 THEN 6 ELSE NULL END,
       DATE_SUB(DATE_SUB(CURDATE(), INTERVAL s.n DAY), INTERVAL ((p.id * 5 + s.n * 7) % 9) HOUR)
FROM product p
JOIN seq s ON s.n < 30
WHERE p.audit_status = 'APPROVED' AND p.status = 'ON_SALE'
  AND (p.id * 3 + s.n) % 5 <> 0;

SET FOREIGN_KEY_CHECKS = 1;
