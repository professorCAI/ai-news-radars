-- ================================================
-- AI 资讯雷达 · 初始数据（可选）
-- 前置：已执行 db/schema.sql（或后端启动自动建表）
-- 注意：source 表没有唯一约束，本脚本只跑一次，重复执行会插入重复源。
-- 管理员账号不用插：后端首次启动时会自动创建 admin / admin123（见 DataInitializer）。
-- ================================================
USE ai_news_radar;

-- 默认资讯源：6 个国内 RSS（直连）+ 1 个 GitHub 搜索（走代理）
-- use_proxy: 0 直连 / 1 走代理；实际地址以 M2 抓取器实测为准
INSERT INTO `source` (`name`, `kind`, `url`, `use_proxy`, `enabled`) VALUES
('少数派',            'RSS', 'https://sspai.com/feed',                                  0, 1),
('36氪',             'RSS', 'https://36kr.com/feed',                                   0, 1),
('InfoQ 中文',       'RSS', 'https://www.infoq.cn/feed',                               0, 1),
('爱范儿',            'RSS', 'https://www.ifanr.com/feed',                              0, 1),
('阮一峰的网络日志',   'RSS', 'https://www.ruanyifeng.com/blog/atom.xml',                0, 1),
('V2EX',             'RSS', 'https://www.v2ex.com/index.xml',                          0, 1),
('GitHub 热门仓库',   'GITHUB_API', 'https://api.github.com/search/repositories?q=created:>2026-12-21&sort=stars&order=desc&per_page=20', 1, 1);

-- 5 条示例资讯（M2 抓取器接入后可以删掉）
INSERT INTO `article` (`source_id`, `title`, `url`, `summary`, `category`, `published_at`, `view_count`) VALUES
(1, '【示例】少数派文章：这是一条演示数据',   'https://example.com/demo-1', '演示用摘要，用于 M2 列表页自测。', '效率', NOW(), 0),
(2, '【示例】36氪文章：这是一条演示数据',     'https://example.com/demo-2', '演示用摘要，用于 M2 列表页自测。', '科技', NOW(), 0),
(3, '【示例】InfoQ 文章：这是一条演示数据',   'https://example.com/demo-3', '演示用摘要，用于 M2 列表页自测。', 'AI',   NOW(), 0),
(5, '【示例】阮一峰博客：这是一条演示数据',   'https://example.com/demo-4', '演示用摘要，用于 M2 列表页自测。', '编程', NOW(), 0),
(7, '【示例】GitHub 热门仓库：演示数据',     'https://example.com/demo-5', '演示用摘要，用于 M2 列表页自测。', '开源', NOW(), 0);
