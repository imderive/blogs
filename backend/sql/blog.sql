-- ============================================
-- 二次元风格个人博客 - MySQL建表脚本
-- ============================================

CREATE DATABASE IF NOT EXISTS blog DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE blog;

-- 管理员表
DROP TABLE IF EXISTS `admin`;
CREATE TABLE `admin` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '管理员ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码(BCrypt加密)',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `intro` VARCHAR(500) DEFAULT NULL COMMENT '个人简介',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员表';

-- 插入默认管理员 (密码: admin123)
INSERT INTO `admin` (`username`, `password`, `nickname`, `intro`) VALUES
('admin', '$2b$10$X/ajJdalmy3a24KdMDrbeuqsIjZVsmnaEnlZje7GFEs4kJ8bQ03lK', 'derive', '有事问AI');

-- 文章分类表
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `description` VARCHAR(200) DEFAULT NULL COMMENT '分类描述',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章分类表';

-- 文章标签表
DROP TABLE IF EXISTS `tag`;
CREATE TABLE `tag` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '标签ID',
    `name` VARCHAR(50) NOT NULL COMMENT '标签名称',
    `color` VARCHAR(20) DEFAULT '#409EFF' COMMENT '标签颜色',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章标签表';

-- 文章表
DROP TABLE IF EXISTS `article`;
CREATE TABLE `article` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '文章ID',
    `title` VARCHAR(200) NOT NULL COMMENT '文章标题',
    `summary` VARCHAR(500) DEFAULT NULL COMMENT '文章摘要',
    `content` LONGTEXT NOT NULL COMMENT '文章正文(Markdown)',
    `cover_image` VARCHAR(500) DEFAULT NULL COMMENT '封面图片URL',
    `category_id` BIGINT DEFAULT NULL COMMENT '分类ID',
    `is_top` TINYINT DEFAULT 0 COMMENT '是否置顶(0否1是)',
    `status` TINYINT DEFAULT 1 COMMENT '状态(0草稿1已发布)',
    `view_count` INT DEFAULT 0 COMMENT '阅读量',
    `like_count` INT DEFAULT 0 COMMENT '点赞数',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_category` (`category_id`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章表';

-- 文章-标签关联表
DROP TABLE IF EXISTS `article_tag`;
CREATE TABLE `article_tag` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `article_id` BIGINT NOT NULL COMMENT '文章ID',
    `tag_id` BIGINT NOT NULL COMMENT '标签ID',
    PRIMARY KEY (`id`),
    KEY `idx_article_id` (`article_id`),
    KEY `idx_tag_id` (`tag_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章标签关联表';

-- 评论表
DROP TABLE IF EXISTS `comment`;
CREATE TABLE `comment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评论ID',
    `article_id` BIGINT NOT NULL COMMENT '文章ID',
    `parent_id` BIGINT DEFAULT NULL COMMENT '父评论ID(支持回复)',
    `nickname` VARCHAR(50) NOT NULL COMMENT '评论者昵称',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '评论者邮箱',
    `website` VARCHAR(200) DEFAULT NULL COMMENT '评论者网站',
    `content` TEXT NOT NULL COMMENT '评论内容',
    `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
    `is_admin` TINYINT DEFAULT 0 COMMENT '是否管理员回复(0否1是)',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_article_id` (`article_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';

-- 示例分类数据
INSERT INTO `category` (`name`, `description`, `sort`) VALUES
('技术分享', '编程技术、框架实践', 1),
('动漫杂谈', '新番推荐、动漫点评', 2),
('生活随笔', '日常记录、旅行见闻', 3),
('前端开发', 'HTML/CSS/JS/Vue', 4);

-- 示例标签数据
INSERT INTO `tag` (`name`, `color`) VALUES
('Java', '#F56C6C'),
('SpringBoot', '#67C23A'),
('Vue3', '#409EFF'),
('二次元', '#E6A23C'),
('Redis', '#F56C6C'),
('MySQL', '#909399'),
('Docker', '#409EFF');

-- 示例文章数据
INSERT INTO `article` (`title`, `summary`, `content`, `cover_image`, `category_id`, `is_top`, `status`, `view_count`, `like_count`) VALUES
('SpringBoot 3.5 新特性尝鲜', 'SpringBoot 3.5 正式发布，带来了大量令人兴奋的新特性，本文带你一探究竟。', '## 前言\n\nSpring Boot 3.5 在 2025 年底正式发布，作为 Spring Boot 3.x 系列的又一重要里程碑，这个版本带来了许多实用的新特性。\n\n## 核心更新\n\n### 1. 虚拟线程正式 GA\n\nSpring Boot 3.5 对 Java 21 虚拟线程提供了开箱即用的支持：\n\n```yaml\nspring:\n  threads:\n    virtual:\n      enabled: true\n```\n\n只需一行配置，你的 Spring MVC 请求处理就会运行在虚拟线程上。\n\n### 2. 声明式 HTTP 客户端\n\n新的 `@HttpExchange` 注解让远程调用更加优雅：\n\n```java\n@HttpExchange("https://api.example.com")\npublic interface UserClient {\n    @GetExchange("/users/{id}")\n    User getUser(@PathVariable Long id);\n}\n```\n\n## 总结\n\nSpring Boot 3.5 在虚拟线程、可观测性、以及开发者体验方面都有了显著提升，值得升级。', NULL, 1, 1, 1, 328, 15),
('四月新番推荐：今年必看的五部动画', '四月新番季如约而至，整理了五部最值得追的优质动画，总有一部适合你！', '## 前言\n\n四月新番季开始了！今年的阵容相当豪华，既有备受期待的续作，也有黑马潜质的新作。下面是我个人筛选的五部必追动画。\n\n## 1. 《葬送的芙莉莲》第二季\n\n如果第一季的"公路片+寿命论"让你落泪，第二季将更加深入魔法世界的核心谜团。作画水准依旧是剧场版级别，每一帧都能当壁纸。\n\n## 2. 《迷宫饭》第二季\n\n舌尖上的地下城回归！新一季将出现更多奇特的魔物料理，莱欧斯小队的冒险也将进入新的篇章。\n\n## 3. 《怪兽8号》第二季\n\n热血战斗番的标杆，日比野卡夫卡的身份秘密逐渐暴露，防卫队的战斗规模全面升级。\n\n## 4. 原创新番《星空之绊》\n\nPA.Works 出品的青春群像剧，讲述了一群天文社高中生在小镇观测站的故事。画风细腻，配乐由梶浦由记操刀，光这两点就值得一看。\n\n## 5. 《药屋少女的呢喃》第二季\n\n猫猫和壬氏的宫廷悬疑继续展开，本季将揭晓更多关于猫猫身世的秘密。推理+古风+微妙的感情线，节奏拿捏得恰到好处。\n\n## 结语\n\n以上是我的四月追番清单，你最期待哪一部？欢迎在评论区交流讨论！', NULL, 2, 0, 1, 512, 32),
('搭建个人博客的正确姿势', '从零开始搭建一个属于自己的博客，分享技术选型与实践过程。', '## 为什么写博客\n\n作为一个程序员，写博客是一件非常有价值的事情：\n\n- **知识沉淀**：把学到的知识用自己的语言表达出来\n- **技术成长**：写作过程中会发现理解不到位的地方\n- **个人品牌**：持续输出优质内容，建立技术影响力\n\n## 技术选型\n\n### 后端\n\n选择了 **SpringBoot 3 + MyBatis + MySQL** 的组合：\n\n- 生态成熟，社区活跃\n- Java 21 虚拟线程提升并发性能\n- MyBatis 灵活可控\n\n### 前端\n\n采用 **Vue3 + Element Plus**：\n\n- 组合式 API 逻辑复用更方便\n- Element Plus 组件丰富\n- Vite 开发体验极佳\n\n### 部署\n\n使用 Docker Compose 一键部署，配合 Nginx 反向代理。\n\n## 核心功能\n\n1. Markdown 文章编辑与渲染\n2. 分类 & 标签体系\n3. 评论系统\n4. 暗黑模式切换\n5. 后台管理面板\n\n## 写在最后\n\n搭建博客的过程本身就是一次很好的学习经历。不要追求完美，先做出来，再持续迭代。', NULL, 1, 0, 1, 196, 8),
('Vue3 组合式 API 实战技巧', '整理了 Vue3 组合式 API 在实际项目中的高频使用技巧和最佳实践。', '## 前言\n\n从 Options API 迁移到 Composition API，不仅是语法层面的变化，更是编程思维的转变。本文总结了一些实用的技巧。\n\n## 1. 善用 `defineProps` 和 `defineEmits`\n\n```vue\n<script setup>\nconst props = defineProps({\n  modelValue: String,\n  disabled: Boolean\n})\n\nconst emit = defineEmits([\'update:modelValue\'])\n</script>\n```\n\n## 2. 组合函数 (Composables)\n\n把可复用的逻辑抽离成组合函数：\n\n```js\n// useDarkMode.js\nexport function useDarkMode() {\n  const isDark = ref(false)\n  const toggle = () => { isDark.value = !isDark.value }\n  return { isDark, toggle }\n}\n```\n\n## 3. `watchEffect` vs `watch`\n\n- `watchEffect`：自动追踪依赖，立即执行\n- `watch`：显式指定监听源，惰性执行\n\n## 总结\n\n组合式 API 让代码组织更加灵活，但也需要合理规划 composable 的粒度，避免过度抽象。', NULL, 4, 0, 1, 247, 11),
('写给程序员的 Redis 入门指南', 'Redis 核心数据结构与常见应用场景，适合有 MySQL 基础的后端开发者。', '## Redis 是什么\n\nRedis 是一个基于内存的键值存储系统，支持多种数据结构，常用于缓存、消息队列、排行榜等场景。\n\n## 五种基本数据结构\n\n### String\n\n最基础的类型，可以存字符串、数字、JSON。\n\n```bash\nSET user:1:name "小明"\nGET user:1:name\nINCR article:1:views\n```\n\n### Hash\n\n适合存储对象：\n\n```bash\nHSET user:1 name "小明" age 25\nHGETALL user:1\n```\n\n### List\n\n双向链表，适合消息队列：\n\n```bash\nLPUSH queue:tasks "task1"\nRPOP queue:tasks\n```\n\n### Set\n\n无序集合，适合去重、交并集运算：\n\n```bash\nSADD tags:article:1 "Java" "Spring"\nSINTER tags:article:1 tags:article:2\n```\n\n### Sorted Set\n\n有序集合，适合排行榜：\n\n```bash\nZADD leaderboard 100 "player1"\nZREVRANGE leaderboard 0 9 WITHSCORES\n```\n\n## 常见问题\n\n- **缓存穿透**：布隆过滤器\n- **缓存击穿**：互斥锁\n- **缓存雪崩**：随机过期时间\n\n## 总结\n\nRedis 虽然简单，但用好了能解决很多性能问题。建议从缓存开始，逐步深入。', NULL, 1, 0, 1, 403, 22);

-- 文章-标签关联
INSERT INTO `article_tag` (`article_id`, `tag_id`) VALUES
(1, 1), (1, 2), (1, 7),
(2, 4),
(3, 2), (3, 3),
(4, 3),
(5, 1), (5, 5);

-- 示例评论
INSERT INTO `comment` (`article_id`, `parent_id`, `nickname`, `content`, `is_admin`, `create_time`) VALUES
(1, NULL, '技术宅小明', 'SpringBoot 3.5 的虚拟线程确实好用，我们项目已经迁移了', 0, '2026-07-05 14:30:00'),
(1, NULL, '咖啡不加糖', '请问虚拟线程对数据库连接池有影响吗？', 0, '2026-07-05 16:20:00'),
(1, 2, '小透明', '没有直接影响，虚拟线程在 I/O 等待时会自动释放载体线程', 1, '2026-07-05 17:00:00'),
(2, NULL, '二次元战士', '芙莉莲第二季终于来了！等了好久', 0, '2026-07-04 20:00:00'),
(2, NULL, '动漫爱好者', '迷宫饭也超好看，每次看都很饿', 0, '2026-07-05 10:15:00');
