-- 为 competition_register 表新增 user_id 字段，并初始化示例数据

ALTER TABLE `competition_register`
ADD COLUMN `user_id` bigint NULL DEFAULT NULL COMMENT '报名人用户ID（sys_user表）'
AFTER `team_name`;

-- 如有需要，可以根据实际情况更新已有数据的 user_id
-- 下面只是示例，把现有记录的 user_id 置为 1
UPDATE `competition_register` SET `user_id` = 1 WHERE `register_id` = 1;

-- 校验
SELECT register_id, competition_id, team_id, team_name, user_id, register_time
FROM `competition_register`
ORDER BY register_id;

