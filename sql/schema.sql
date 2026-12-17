-- ============================================================
-- 基于 Spring Boot 的汕尾地区特色农产品推广系统
-- MySQL 8.0 数据库结构（schema.sql）
-- 说明：执行本脚本会重建所有业务表，请先备份已有数据。
-- ============================================================

CREATE DATABASE IF NOT EXISTS shanwei_agri
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE shanwei_agri;
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS address;
DROP TABLE IF EXISTS feedback;
DROP TABLE IF EXISTS news;
DROP TABLE IF EXISTS notice;
DROP TABLE IF EXISTS consult_message;
DROP TABLE IF EXISTS review;
DROP TABLE IF EXISTS trade_order;
DROP TABLE IF EXISTS view_log;
DROP TABLE IF EXISTS product_like;
DROP TABLE IF EXISTS favorite;
DROP TABLE IF EXISTS trace_info;
DROP TABLE IF EXISTS product;
DROP TABLE IF EXISTS banner;
DROP TABLE IF EXISTS category;
DROP TABLE IF EXISTS sys_user;

-- ----------------------------
-- 用户表：消费者 / 农户 / 管理员共用，admin 账号由种子数据初始化
-- ----------------------------
CREATE TABLE sys_user (
  id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  username      VARCHAR(50)  NOT NULL COMMENT '登录用户名',
  password      VARCHAR(100) NOT NULL COMMENT 'BCrypt 密码哈希',
  nickname      VARCHAR(50)  NOT NULL COMMENT '昵称',
  avatar        VARCHAR(255) DEFAULT NULL COMMENT '头像地址',
  phone         VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
  email         VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  role          VARCHAR(20)  NOT NULL DEFAULT 'CONSUMER' COMMENT '角色：CONSUMER/FARMER/ADMIN',
  status        TINYINT      NOT NULL DEFAULT 1 COMMENT '账号状态：1 正常，0 封禁',
  farm_status   VARCHAR(20)  NOT NULL DEFAULT 'NONE' COMMENT '农户资质：NONE/PENDING/APPROVED/REJECTED',
  shop_name     VARCHAR(100) DEFAULT NULL COMMENT '店铺名称',
  shop_desc     VARCHAR(500) DEFAULT NULL COMMENT '店铺简介',
  shop_logo     VARCHAR(255) DEFAULT NULL COMMENT '店铺 Logo',
  apply_reason  VARCHAR(500) DEFAULT NULL COMMENT '入驻申请理由',
  audit_remark  VARCHAR(500) DEFAULT NULL COMMENT '资质审核备注',
  created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_username (username),
  KEY idx_role (role),
  KEY idx_farm_status (farm_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ----------------------------
-- 农产品分类
-- ----------------------------
CREATE TABLE category (
  id         BIGINT      NOT NULL AUTO_INCREMENT,
  name       VARCHAR(50) NOT NULL COMMENT '分类名称',
  icon       VARCHAR(50) DEFAULT NULL COMMENT '分类图标',
  sort       INT         NOT NULL DEFAULT 0 COMMENT '排序（越小越靠前）',
  status     TINYINT     NOT NULL DEFAULT 1 COMMENT '状态：1 启用，0 停用',
  created_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_category_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='农产品分类表';

-- ----------------------------
-- 首页轮播图
-- ----------------------------
CREATE TABLE banner (
  id         BIGINT       NOT NULL AUTO_INCREMENT,
  title      VARCHAR(100) NOT NULL COMMENT '标题',
  image      VARCHAR(255) NOT NULL COMMENT '图片地址',
  link       VARCHAR(255) DEFAULT NULL COMMENT '跳转地址',
  sort       INT          NOT NULL DEFAULT 0 COMMENT '排序',
  status     TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1 展示，0 隐藏',
  created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='轮播图表';

-- ----------------------------
-- 农产品
-- ----------------------------
CREATE TABLE product (
  id             BIGINT        NOT NULL AUTO_INCREMENT,
  farmer_id      BIGINT        NOT NULL COMMENT '所属农户',
  category_id    BIGINT        NOT NULL COMMENT '所属分类',
  name           VARCHAR(100)  NOT NULL COMMENT '商品名称',
  subtitle       VARCHAR(200)  DEFAULT NULL COMMENT '卖点副标题',
  cover          VARCHAR(255)  DEFAULT NULL COMMENT '封面图',
  images         JSON          DEFAULT NULL COMMENT '轮播图地址数组',
  price          DECIMAL(10,2) NOT NULL COMMENT '单价',
  original_price VARCHAR(20)   DEFAULT NULL COMMENT '划线价（展示用）',
  unit           VARCHAR(30)   NOT NULL COMMENT '计价单位',
  origin         VARCHAR(100)  DEFAULT NULL COMMENT '产地',
  stock          INT           NOT NULL DEFAULT 0 COMMENT '库存',
  sales          INT           NOT NULL DEFAULT 0 COMMENT '累计销量',
  views          INT           NOT NULL DEFAULT 0 COMMENT '浏览量',
  likes          INT           NOT NULL DEFAULT 0 COMMENT '点赞数',
  recommend      TINYINT       NOT NULL DEFAULT 0 COMMENT '是否首页推荐：1 是，0 否',
  status         VARCHAR(20)   NOT NULL DEFAULT 'ON_SALE' COMMENT 'ON_SALE 上架 / OFF_SHELF 下架',
  audit_status   VARCHAR(20)   NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/APPROVED/REJECTED',
  audit_remark   VARCHAR(500)  DEFAULT NULL COMMENT '审核备注',
  description    TEXT          COMMENT '图文详情（纯文本，支持换行）',
  created_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_product_farmer (farmer_id),
  KEY idx_product_category (category_id),
  KEY idx_product_status (audit_status, status),
  CONSTRAINT fk_product_farmer FOREIGN KEY (farmer_id) REFERENCES sys_user (id),
  CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES category (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='农产品表';

-- ----------------------------
-- 农产品溯源档案（与商品一对一）
-- ----------------------------
CREATE TABLE trace_info (
  id             BIGINT       NOT NULL AUTO_INCREMENT,
  product_id     BIGINT       NOT NULL COMMENT '关联商品',
  origin         VARCHAR(200) DEFAULT NULL COMMENT '产地',
  environment    VARCHAR(500) DEFAULT NULL COMMENT '生长环境',
  fertilizer     VARCHAR(500) DEFAULT NULL COMMENT '施肥记录',
  irrigation     VARCHAR(500) DEFAULT NULL COMMENT '灌溉/水源',
  pest_control   VARCHAR(500) DEFAULT NULL COMMENT '病虫害防治',
  harvest_time   VARCHAR(100) DEFAULT NULL COMMENT '采收/上市时间',
  quality_report VARCHAR(500) DEFAULT NULL COMMENT '质检报告',
  description    VARCHAR(1000) DEFAULT NULL COMMENT '溯源说明',
  images         JSON         DEFAULT NULL COMMENT '溯源相册',
  created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_trace_product (product_id),
  CONSTRAINT fk_trace_product FOREIGN KEY (product_id) REFERENCES product (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='农产品溯源档案表';

-- ----------------------------
-- 收藏 / 点赞
-- ----------------------------
CREATE TABLE favorite (
  id         BIGINT   NOT NULL AUTO_INCREMENT,
  user_id    BIGINT   NOT NULL,
  product_id BIGINT   NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_favorite (user_id, product_id),
  KEY idx_favorite_product (product_id),
  CONSTRAINT fk_favorite_user FOREIGN KEY (user_id) REFERENCES sys_user (id) ON DELETE CASCADE,
  CONSTRAINT fk_favorite_product FOREIGN KEY (product_id) REFERENCES product (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品收藏表';

CREATE TABLE product_like (
  id         BIGINT   NOT NULL AUTO_INCREMENT,
  user_id    BIGINT   NOT NULL,
  product_id BIGINT   NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_like (user_id, product_id),
  KEY idx_like_product (product_id),
  CONSTRAINT fk_like_user FOREIGN KEY (user_id) REFERENCES sys_user (id) ON DELETE CASCADE,
  CONSTRAINT fk_like_product FOREIGN KEY (product_id) REFERENCES product (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品点赞表';

-- ----------------------------
-- 商品浏览日志：商家数据统计的浏览量来源
-- ----------------------------
CREATE TABLE view_log (
  id         BIGINT   NOT NULL AUTO_INCREMENT,
  product_id BIGINT   NOT NULL,
  farmer_id  BIGINT   NOT NULL,
  user_id    BIGINT   DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_view_farmer_time (farmer_id, created_at),
  KEY idx_view_product (product_id),
  CONSTRAINT fk_view_product FOREIGN KEY (product_id) REFERENCES product (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品浏览日志表';

-- ----------------------------
-- 采购意向订单
-- ----------------------------
CREATE TABLE trade_order (
  id             BIGINT        NOT NULL AUTO_INCREMENT,
  order_no       VARCHAR(40)   NOT NULL COMMENT '订单编号',
  user_id        BIGINT        NOT NULL COMMENT '买家',
  farmer_id      BIGINT        NOT NULL COMMENT '卖家（农户）',
  product_id     BIGINT        NOT NULL COMMENT '商品',
  quantity       INT           NOT NULL COMMENT '采购数量',
  unit_price     DECIMAL(10,2) NOT NULL COMMENT '下单时单价',
  total_amount   DECIMAL(10,2) NOT NULL COMMENT '订单金额',
  contact_name   VARCHAR(50)   NOT NULL COMMENT '联系人',
  contact_phone  VARCHAR(20)   NOT NULL COMMENT '联系电话',
  address        VARCHAR(255)  NOT NULL COMMENT '收货地址',
  remark         VARCHAR(500)  DEFAULT NULL COMMENT '买家备注',
  status         VARCHAR(20)   NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/ACCEPTED/COMPLETED/REJECTED/CANCELLED',
  reject_reason  VARCHAR(255)  DEFAULT NULL COMMENT '商家拒绝原因',
  created_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_order_no (order_no),
  KEY idx_order_user (user_id),
  KEY idx_order_farmer (farmer_id),
  KEY idx_order_product (product_id),
  KEY idx_order_time (created_at),
  CONSTRAINT fk_order_user FOREIGN KEY (user_id) REFERENCES sys_user (id),
  CONSTRAINT fk_order_farmer FOREIGN KEY (farmer_id) REFERENCES sys_user (id),
  CONSTRAINT fk_order_product FOREIGN KEY (product_id) REFERENCES product (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='采购意向订单表';

-- ----------------------------
-- 商品评价（图文 + 商家回复 + 审核）
-- ----------------------------
CREATE TABLE review (
  id          BIGINT       NOT NULL AUTO_INCREMENT,
  order_id    BIGINT       NOT NULL COMMENT '关联订单（一单一评）',
  product_id  BIGINT       NOT NULL,
  user_id     BIGINT       NOT NULL,
  farmer_id   BIGINT       NOT NULL,
  rating      TINYINT      NOT NULL DEFAULT 5 COMMENT '1-5 星',
  content     VARCHAR(1000) NOT NULL COMMENT '评价内容',
  images      JSON         DEFAULT NULL COMMENT '评价图片数组',
  status      VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/APPROVED/REJECTED',
  reply       VARCHAR(1000) DEFAULT NULL COMMENT '商家文字回复',
  reply_at    DATETIME     DEFAULT NULL,
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_review_order (order_id),
  KEY idx_review_product (product_id, status),
  KEY idx_review_farmer (farmer_id),
  CONSTRAINT fk_review_order FOREIGN KEY (order_id) REFERENCES trade_order (id),
  CONSTRAINT fk_review_product FOREIGN KEY (product_id) REFERENCES product (id),
  CONSTRAINT fk_review_user FOREIGN KEY (user_id) REFERENCES sys_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品评价表';

-- ----------------------------
-- 在线咨询留言
-- ----------------------------
CREATE TABLE consult_message (
  id         BIGINT       NOT NULL AUTO_INCREMENT,
  product_id BIGINT       NOT NULL,
  user_id    BIGINT       NOT NULL,
  farmer_id  BIGINT       NOT NULL,
  content    VARCHAR(500) NOT NULL COMMENT '咨询内容',
  reply      VARCHAR(1000) DEFAULT NULL COMMENT '商家回复',
  reply_at   DATETIME     DEFAULT NULL,
  status     VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/REPLIED',
  created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_message_farmer (farmer_id, created_at),
  KEY idx_message_user (user_id),
  CONSTRAINT fk_message_product FOREIGN KEY (product_id) REFERENCES product (id) ON DELETE CASCADE,
  CONSTRAINT fk_message_user FOREIGN KEY (user_id) REFERENCES sys_user (id) ON DELETE CASCADE,
  CONSTRAINT fk_message_farmer FOREIGN KEY (farmer_id) REFERENCES sys_user (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='在线咨询留言表';

-- ----------------------------
-- 店铺公告
-- ----------------------------
CREATE TABLE notice (
  id         BIGINT       NOT NULL AUTO_INCREMENT,
  farmer_id  BIGINT       NOT NULL,
  title      VARCHAR(100) NOT NULL,
  content    TEXT         NOT NULL,
  created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_notice_farmer (farmer_id),
  CONSTRAINT fk_notice_farmer FOREIGN KEY (farmer_id) REFERENCES sys_user (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='店铺公告表';

-- ----------------------------
-- 新闻资讯
-- ----------------------------
CREATE TABLE news (
  id         BIGINT       NOT NULL AUTO_INCREMENT,
  title      VARCHAR(150) NOT NULL,
  category   VARCHAR(20)  NOT NULL COMMENT '助农新闻 / 农业科普',
  cover      VARCHAR(255) DEFAULT NULL,
  summary    VARCHAR(500) DEFAULT NULL,
  content    LONGTEXT     NOT NULL COMMENT '正文（纯文本，段落以空行分隔）',
  author     VARCHAR(50)  DEFAULT NULL,
  views      INT          NOT NULL DEFAULT 0,
  status     TINYINT      NOT NULL DEFAULT 1 COMMENT '1 已发布，0 草稿',
  created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_news_category (category),
  KEY idx_news_time (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='新闻资讯表';

-- ----------------------------
-- 意见反馈
-- ----------------------------
CREATE TABLE feedback (
  id         BIGINT       NOT NULL AUTO_INCREMENT,
  user_id    BIGINT       NOT NULL,
  content    VARCHAR(1000) NOT NULL,
  contact    VARCHAR(100) DEFAULT NULL,
  status     VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/HANDLED',
  reply      VARCHAR(1000) DEFAULT NULL,
  created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  handled_at DATETIME     DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_feedback_user (user_id),
  CONSTRAINT fk_feedback_user FOREIGN KEY (user_id) REFERENCES sys_user (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户意见反馈表';

-- ----------------------------
-- 收货地址
-- ----------------------------
CREATE TABLE address (
  id         BIGINT       NOT NULL AUTO_INCREMENT,
  user_id    BIGINT       NOT NULL,
  recipient  VARCHAR(50)  NOT NULL COMMENT '收货人',
  phone      VARCHAR(20)  NOT NULL,
  region     VARCHAR(100) NOT NULL COMMENT '省/市/区县',
  detail     VARCHAR(255) NOT NULL COMMENT '详细地址',
  is_default TINYINT      NOT NULL DEFAULT 0 COMMENT '1 默认地址',
  created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_address_user (user_id),
  CONSTRAINT fk_address_user FOREIGN KEY (user_id) REFERENCES sys_user (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收货地址表';

SET FOREIGN_KEY_CHECKS = 1;
