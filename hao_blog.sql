/*
 Navicat Premium Dump SQL

 Source Server         : localhost
 Source Server Type    : MySQL
 Source Server Version : 80033 (8.0.33)
 Source Host           : localhost:3306
 Source Schema         : hao_blog

 Target Server Type    : MySQL
 Target Server Version : 80033 (8.0.33)
 File Encoding         : 65001

 Date: 09/04/2026 00:46:49
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for article
-- ----------------------------
DROP TABLE IF EXISTS `article`;
CREATE TABLE `article`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '文章ID',
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '文章标题',
  `summary` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '摘要',
  `content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '内容',
  `coverImage` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '封面图',
  `categoryId` bigint NULL DEFAULT NULL COMMENT '分类ID',
  `tags` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '文章标签，存储JSON数组：[\"Java\",\"SpringBoot\",\"MySQL\"]',
  `userId` bigint NOT NULL COMMENT '作者ID',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '0草稿 1已发布 2下架 3待审核',
  `isTop` tinyint NOT NULL DEFAULT 0 COMMENT '是否置顶',
  `isHot` tinyint NOT NULL DEFAULT 0 COMMENT '是否热门',
  `isComment` tinyint NOT NULL DEFAULT 1 COMMENT '是否开启评论：0关闭 1开启',
  `isEncrypt` tinyint NOT NULL DEFAULT 0 COMMENT '是否加密：0不加密 1加密',
  `encryptPwd` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '加密密码',
  `seoTitle` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'SEO标题',
  `seoKeywords` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'SEO关键词',
  `seoDescription` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'SEO描述',
  `viewCount` int NOT NULL DEFAULT 0 COMMENT '浏览量',
  `likeCount` int NOT NULL DEFAULT 0 COMMENT '点赞数',
  `commentCount` int NOT NULL DEFAULT 0 COMMENT '评论数',
  `publishTime` datetime NULL DEFAULT NULL COMMENT '发布时间',
  `createTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updateTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `isDelete` tinyint NOT NULL DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_userId`(`userId` ASC) USING BTREE,
  INDEX `idx_categoryId`(`categoryId` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_publishTime`(`publishTime` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2041256487197884419 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '文章表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for blog_comment
-- ----------------------------
DROP TABLE IF EXISTS `blog_comment`;
CREATE TABLE `blog_comment`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `articleId` bigint NOT NULL COMMENT '文章ID',
  `userId` bigint NOT NULL COMMENT '评论用户ID',
  `replyUserId` bigint NULL DEFAULT NULL COMMENT '回复的用户ID（null表示评论文章）',
  `parentId` bigint NULL DEFAULT NULL COMMENT '父评论ID（null表示顶级评论）',
  `content` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '评论内容',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态 0-正常 1-待审核',
  `likeCount` int NULL DEFAULT 0 COMMENT '点赞数',
  `isDeleted` tinyint NOT NULL DEFAULT 0 COMMENT '软删除 0-未删除 1-已删除',
  `createTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updateTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_articleId`(`articleId` ASC) USING BTREE,
  INDEX `idx_userId`(`userId` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2041793923934089219 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '文章评论表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for blog_comment_like
-- ----------------------------
DROP TABLE IF EXISTS `blog_comment_like`;
CREATE TABLE `blog_comment_like`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `comment_id` bigint NOT NULL COMMENT '评论ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_comment_user`(`comment_id` ASC, `user_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2041609068680077314 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for blogimages
-- ----------------------------
DROP TABLE IF EXISTS `blogimages`;
CREATE TABLE `blogimages`  (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `imageName` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '原始文件名',
  `saveName` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '存储文件名（唯一）',
  `filePath` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '文件相对路径',
  `fileUrl` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '完整访问URL',
  `fileSize` bigint NOT NULL DEFAULT 0 COMMENT '文件大小（字节）',
  `fileType` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT 'MIME类型',
  `fileExt` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '文件后缀 jpg/png/webp',
  `width` int UNSIGNED NULL DEFAULT 0 COMMENT '图片宽度',
  `height` int UNSIGNED NULL DEFAULT 0 COMMENT '图片高度',
  `thumbPath` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '缩略图路径',
  `sourceType` tinyint NOT NULL DEFAULT 1 COMMENT '来源 1文章配图 2封面 3头像 4其他',
  `sourceId` bigint NULL DEFAULT 0 COMMENT '关联ID（文章ID/用户ID）',
  `sort` int NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态 1正常 0禁用 2已删除',
  `createTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
  `updateTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idxSourceTypeId`(`sourceType` ASC, `sourceId` ASC) USING BTREE,
  INDEX `idxStatus`(`status` ASC) USING BTREE,
  INDEX `idxCreateTime`(`createTime` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2041238981901062146 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '博客图片资源表（驼峰）' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for postcomments
-- ----------------------------
DROP TABLE IF EXISTS `postcomments`;
CREATE TABLE `postcomments`  (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT,
  `postId` bigint UNSIGNED NOT NULL COMMENT '说说ID',
  `userId` bigint UNSIGNED NOT NULL COMMENT '评论者ID',
  `replyId` bigint UNSIGNED NULL DEFAULT 0 COMMENT '回复的评论ID（0=一级评论）',
  `content` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '评论内容',
  `isDeleted` tinyint NULL DEFAULT 0 COMMENT '是否删除',
  `createdAt` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_postId`(`postId` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2041792774661238787 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '说说评论表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for postlikes
-- ----------------------------
DROP TABLE IF EXISTS `postlikes`;
CREATE TABLE `postlikes`  (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT,
  `postId` bigint UNSIGNED NOT NULL COMMENT '说说ID',
  `userId` bigint UNSIGNED NOT NULL COMMENT '点赞用户ID',
  `createdAt` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `idx_postId_userId`(`postId` ASC, `userId` ASC) USING BTREE,
  INDEX `idx_userId`(`userId` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2041498947723509763 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '说说点赞表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for sysconfig
-- ----------------------------
DROP TABLE IF EXISTS `sysconfig`;
CREATE TABLE `sysconfig`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '配置ID',
  `configKey` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '配置键',
  `configValue` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '配置值',
  `configName` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '配置名称',
  `configType` tinyint NULL DEFAULT 1 COMMENT '1字符串 2数字 3富文本 4图片',
  `sort` int NULL DEFAULT 0 COMMENT '排序',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  `createTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updateTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_configKey`(`configKey` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 21 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统配置表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `userAccount` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '账号',
  `userPassword` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码',
  `userName` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '用户昵称',
  `userAvatar` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '用户头像',
  `userProfile` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '用户简介',
  `userRole` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'user' COMMENT '用户角色：user/VIP/admin',
  `shareCode` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '分享码',
  `inviteUser` bigint NULL DEFAULT NULL COMMENT '邀请用户 id',
  `editTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '编辑时间',
  `createTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updateTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `isDelete` tinyint NOT NULL DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_userAccount`(`userAccount` ASC) USING BTREE,
  INDEX `idx_userName`(`userName` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2041624184704233475 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for user_like
-- ----------------------------
DROP TABLE IF EXISTS `user_like`;
CREATE TABLE `user_like`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `article_id` bigint NOT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2041218444902535171 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for userposts
-- ----------------------------
DROP TABLE IF EXISTS `userposts`;
CREATE TABLE `userposts`  (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '说说唯一ID',
  `userId` bigint UNSIGNED NOT NULL COMMENT '发布者用户ID',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '文字内容',
  `imageList` json NULL COMMENT '图片/视频列表',
  `postType` tinyint NOT NULL DEFAULT 1 COMMENT '类型：1=图文 2=视频 3=分享',
  `tags` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '标签，序列化json',
  `mood` tinyint NULL DEFAULT 0 COMMENT '心情：0=无 1=开心 2=难过 3=激动 4=平静 5=失落 6=治愈',
  `privacy` tinyint NOT NULL DEFAULT 1 COMMENT '权限：1=公开 2=仅自己',
  `isTop` tinyint NOT NULL DEFAULT 0 COMMENT '是否置顶',
  `isDeleted` tinyint NOT NULL DEFAULT 0 COMMENT '是否删除',
  `likeCount` int UNSIGNED NOT NULL DEFAULT 0 COMMENT '点赞数',
  `commentCount` int UNSIGNED NOT NULL DEFAULT 0 COMMENT '评论数',
  `shareCount` int UNSIGNED NOT NULL DEFAULT 0 COMMENT '分享数',
  `createdAt` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  `updatedAt` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_userId`(`userId` ASC) USING BTREE,
  INDEX `idx_isTop`(`isTop` ASC) USING BTREE,
  INDEX `idx_createdAt`(`createdAt` ASC) USING BTREE,
  INDEX `idx_tags`(`tags` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2041626680499662850 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户说说表' ROW_FORMAT = DYNAMIC;

SET FOREIGN_KEY_CHECKS = 1;
