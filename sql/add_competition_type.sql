-- ============================================
-- 添加竞赛类型字段迁移脚本
-- 使用说明：如果数据库已经存在，执行此脚本来添加新字段
-- ============================================

-- 1. 添加 competition_type 字段
ALTER TABLE `competition` 
ADD COLUMN `competition_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '竞赛类型（算法设计、软件开发、创新创业等）' 
AFTER `description`;

-- 2. 更新现有数据的竞赛类型
UPDATE `competition` SET `competition_type` = '创新创业' WHERE `competition_id` = 1;
UPDATE `competition` SET `competition_type` = '算法设计' WHERE `competition_id` = 2;
UPDATE `competition` SET `competition_type` = '算法设计' WHERE `competition_id` = 3;
UPDATE `competition` SET `competition_type` = '算法设计' WHERE `competition_id` = 4;
UPDATE `competition` SET `competition_type` = '算法设计' WHERE `competition_id` = 5;
UPDATE `competition` SET `competition_type` = '软件开发' WHERE `competition_id` = 6;
UPDATE `competition` SET `competition_type` = '软件开发' WHERE `competition_id` = 7;
UPDATE `competition` SET `competition_type` = '软件开发' WHERE `competition_id` = 8;
UPDATE `competition` SET `competition_type` = '算法设计' WHERE `competition_id` = 9;
UPDATE `competition` SET `competition_type` = '算法设计' WHERE `competition_id` = 10;
UPDATE `competition` SET `competition_type` = '软件开发' WHERE `competition_id` = 11;
UPDATE `competition` SET `competition_type` = '软件开发' WHERE `competition_id` = 12;
UPDATE `competition` SET `competition_type` = '创新创业' WHERE `competition_id` = 13;
UPDATE `competition` SET `competition_type` = '软件开发' WHERE `competition_id` = 14;
UPDATE `competition` SET `competition_type` = '创新创业' WHERE `competition_id` = 15;
UPDATE `competition` SET `competition_type` = '创新创业' WHERE `competition_id` = 16;

-- 3. 验证更新结果
SELECT competition_id, competition_name, competition_type FROM `competition` ORDER BY competition_id;
