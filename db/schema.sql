-- ================================================
-- AI 资讯雷达 · 数据库建表脚本（MySQL 8）
-- 说明：
--   后端 application.yml 里 ddl-auto=update，启动时会按实体自动建表；
--   本文件用于对照 ER 图手动建库，可重复执行（IF NOT EXISTS）。
--   执行方式：mysql -u root -p < db/schema.sql
-- ================================================

CREATE DATABASE IF NOT EXISTS ai_news_radar DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE ai_news_radar;

-- 1. 用户表
CREATE TABLE IF NOT EXISTS `user` (
  `id`         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username`   VARCHAR(50)  NOT NULL COMMENT '登录名（唯一）',
  `password`   VARCHAR(100) NOT NULL COMMENT 'BCrypt 密码哈希',
  `nickname`   VARCHAR(50)  DEFAULT NULL COMMENT '昵称',
  `role`       VARCHAR(20)  NOT NULL DEFAULT 'USER' COMMENT 'USER / ADMIN',
  `status`     TINYINT      NOT NULL DEFAULT 1 COMMENT '1 正常  0 禁用',
  `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 2. 资讯源表
CREATE TABLE IF NOT EXISTS `source` (
  `id`            BIGINT       NOT NULL AUTO_INCREMENT,
  `name`          VARCHAR(100) NOT NULL COMMENT '源名称',
  `kind`          VARCHAR(20)  NOT NULL COMMENT 'RSS / GITHUB_API',
  `url`           VARCHAR(500) NOT NULL COMMENT '抓取地址',
  `use_proxy`     TINYINT      NOT NULL DEFAULT 0 COMMENT '1 走代理  0 直连',
  `enabled`       TINYINT      NOT NULL DEFAULT 1 COMMENT '1 启用  0 停用',
  `last_fetch_at` DATETIME     DEFAULT NULL COMMENT '最近一次抓取时间',
  `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资讯源表';

-- 3. 资讯表
CREATE TABLE IF NOT EXISTS `article` (
  `id`             BIGINT        NOT NULL AUTO_INCREMENT,
  `source_id`      BIGINT        DEFAULT NULL COMMENT '来源 source.id',
  `title`          VARCHAR(300)  NOT NULL,
  `url`            VARCHAR(500)  NOT NULL COMMENT '原文链接（唯一，防重复抓取）',
  `summary`        VARCHAR(1000) DEFAULT NULL,
  `category`       VARCHAR(50)   DEFAULT NULL COMMENT '分类（标签）',
  `published_at`   DATETIME      DEFAULT NULL COMMENT '原文发布时间',
  `fetched_at`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '抓取时间',
  `view_count`     INT           NOT NULL DEFAULT 0,
  `ai_summary`     TEXT          DEFAULT NULL COMMENT 'AI 摘要缓存（可空）',
  `ai_summary_at`  DATETIME      DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_article_url` (`url`),
  KEY `idx_article_source` (`source_id`),
  KEY `idx_article_published` (`published_at`),
  KEY `idx_article_category` (`category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资讯表';

-- 4. 订阅表
CREATE TABLE IF NOT EXISTS `subscription` (
  `id`         BIGINT      NOT NULL AUTO_INCREMENT,
  `user_id`    BIGINT      NOT NULL,
  `keyword`    VARCHAR(50) NOT NULL COMMENT '订阅的关键词（标签）',
  `created_at` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sub_user_keyword` (`user_id`, `keyword`),
  KEY `idx_sub_keyword` (`keyword`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订阅表';

-- 5. 收藏表
CREATE TABLE IF NOT EXISTS `favorite` (
  `id`         BIGINT   NOT NULL AUTO_INCREMENT,
  `user_id`    BIGINT   NOT NULL,
  `article_id` BIGINT   NOT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_fav_user_article` (`user_id`, `article_id`),
  KEY `idx_fav_article` (`article_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';

-- 6. 抓取记录表
CREATE TABLE IF NOT EXISTS `fetch_log` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT,
  `source_id`   BIGINT      DEFAULT NULL,
  `started_at`  DATETIME    NOT NULL,
  `finished_at` DATETIME    DEFAULT NULL,
  `status`      VARCHAR(20) DEFAULT NULL COMMENT 'SUCCESS / FAILED',
  `new_count`   INT         DEFAULT 0 COMMENT '本次新增条数',
  `message`     VARCHAR(500) DEFAULT NULL COMMENT '错误信息或备注',
  PRIMARY KEY (`id`),
  KEY `idx_fetch_source` (`source_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='抓取记录表';

-- ================================================
-- v0.2 新增（热词雷达 + 规则哨兵 + 站内通知）
-- ================================================

-- 7. 热词统计表（每天每个关键词出现次数）
CREATE TABLE IF NOT EXISTS `keyword_stat` (
  `id`        BIGINT      NOT NULL AUTO_INCREMENT,
  `stat_date` DATE        NOT NULL COMMENT '统计日期',
  `keyword`   VARCHAR(50) NOT NULL COMMENT '关键词（英文统一小写）',
  `count`     INT         NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_kwstat_date_keyword` (`stat_date`, `keyword`),
  KEY `idx_kwstat_keyword` (`keyword`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='热词统计表';

-- 8. 规则哨兵表（用户自定义：条件命中 → 自动收藏 / 发通知）
CREATE TABLE IF NOT EXISTS `rule` (
  `id`            BIGINT      NOT NULL AUTO_INCREMENT,
  `user_id`       BIGINT      NOT NULL,
  `name`          VARCHAR(50) NOT NULL,
  `keyword`       VARCHAR(50) DEFAULT NULL COMMENT '条件：标题包含关键词',
  `source_id`     BIGINT      DEFAULT NULL COMMENT '条件：来源 source.id',
  `category`      VARCHAR(50) DEFAULT NULL COMMENT '条件：分类',
  `auto_favorite` TINYINT     NOT NULL DEFAULT 0 COMMENT '命中后自动收藏',
  `notify`        TINYINT     NOT NULL DEFAULT 1 COMMENT '命中后发站内通知',
  `enabled`       TINYINT     NOT NULL DEFAULT 1,
  `created_at`    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_rule_user` (`user_id`),
  KEY `idx_rule_enabled` (`enabled`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='规则哨兵';

-- 9. 站内通知表
CREATE TABLE IF NOT EXISTS `notification` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT,
  `user_id`     BIGINT       NOT NULL,
  `rule_id`     BIGINT       DEFAULT NULL,
  `article_id`  BIGINT       DEFAULT NULL,
  `content`     VARCHAR(300) DEFAULT NULL,
  `read_flag`   TINYINT      NOT NULL DEFAULT 0 COMMENT '0 未读 1 已读',
  `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_notice_user` (`user_id`, `read_flag`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='站内通知';
