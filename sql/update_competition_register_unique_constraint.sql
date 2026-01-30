-- ============================================
-- 修改 competition_register 表的唯一约束
-- 从 (competition_id, team_id) 改为 (competition_id, user_id)
-- 使用说明：如果数据库已经存在，执行此脚本来修改唯一约束
-- ============================================

-- 1. 删除旧的唯一约束
ALTER TABLE `competition_register` 
DROP INDEX `competition_id`;

-- 2. 添加新的唯一约束 (competition_id, user_id)
ALTER TABLE `competition_register` 
ADD UNIQUE INDEX `competition_user`(`competition_id`, `user_id`) COMMENT '联合唯一约束：竞赛ID和用户ID（每个用户在一个竞赛中只能报名一次）';

-- 3. 添加 user_id 索引（如果还没有）
ALTER TABLE `competition_register` 
ADD INDEX `user_id`(`user_id`);

-- 4. 验证修改结果
SHOW INDEX FROM `competition_register` WHERE Key_name = 'competition_user';
