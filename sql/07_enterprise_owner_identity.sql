-- 企业岗位/人才归属稳定化迁移
-- 目的：使用 sys_user.user_id 作为企业归属，不再依赖可变的 user_name/create_by。
-- 执行顺序：在 01~06 初始化脚本之后执行；本脚本可重复执行。

SET NAMES utf8mb4;

SET @db_name = DATABASE();

SET @sql = IF(
  EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_schema = @db_name AND table_name = 'ent_job'
      AND column_name = 'enterprise_user_id'
  ),
  'SELECT 1',
  'ALTER TABLE ent_job ADD COLUMN enterprise_user_id bigint DEFAULT NULL COMMENT ''所属企业账号用户ID (关联sys_user.user_id)'' AFTER is_optimized'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
  EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_schema = @db_name AND table_name = 'ent_candidate'
      AND column_name = 'enterprise_user_id'
  ),
  'SELECT 1',
  'ALTER TABLE ent_candidate ADD COLUMN enterprise_user_id bigint DEFAULT NULL COMMENT ''所属企业账号用户ID (关联sys_user.user_id)'' AFTER candidate_user_id'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
  EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_schema = @db_name AND table_name = 'ent_job_optimize_version'
      AND column_name = 'enterprise_user_id'
  ),
  'SELECT 1',
  'ALTER TABLE ent_job_optimize_version ADD COLUMN enterprise_user_id bigint DEFAULT NULL COMMENT ''所属企业账号用户ID (关联sys_user.user_id)'' AFTER sources'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 优先从岗位创建者回填岗位归属。create_by 仅在本次历史数据迁移中使用。
UPDATE ent_job j
JOIN sys_user u
  ON u.del_flag = '0'
 AND (u.user_name = j.create_by
      OR u.phonenumber = j.create_by
      OR u.nick_name = j.create_by)
SET j.enterprise_user_id = u.user_id
WHERE j.enterprise_user_id IS NULL;

-- 投递记录优先继承其对应岗位的企业归属。
UPDATE ent_candidate c
JOIN ent_job j ON j.id = c.apply_job_id
SET c.enterprise_user_id = j.enterprise_user_id
WHERE c.enterprise_user_id IS NULL
  AND j.enterprise_user_id IS NOT NULL;

-- 无岗位关联的历史企业人才，再尝试从创建者回填。
UPDATE ent_candidate c
JOIN sys_user u
  ON u.del_flag = '0'
 AND (u.user_name = c.create_by
      OR u.phonenumber = c.create_by
      OR u.nick_name = c.create_by)
SET c.enterprise_user_id = u.user_id
WHERE c.enterprise_user_id IS NULL;

-- 优化版本可由岗位反查归属；无关联岗位时再从创建者回填。
UPDATE ent_job_optimize_version v
JOIN ent_job j ON j.id = v.job_id
SET v.enterprise_user_id = j.enterprise_user_id
WHERE v.enterprise_user_id IS NULL
  AND j.enterprise_user_id IS NOT NULL;

UPDATE ent_job_optimize_version v
JOIN sys_user u
  ON u.del_flag = '0'
 AND (u.user_name = v.create_by
      OR u.phonenumber = v.create_by
      OR u.nick_name = v.create_by)
SET v.enterprise_user_id = u.user_id
WHERE v.enterprise_user_id IS NULL;

-- 索引不存在时补充索引，便于企业账号查询。
SET @sql = IF(
  EXISTS (
    SELECT 1 FROM information_schema.statistics
    WHERE table_schema = @db_name AND table_name = 'ent_job'
      AND index_name = 'idx_ent_job_enterprise_user'
  ),
  'SELECT 1',
  'CREATE INDEX idx_ent_job_enterprise_user ON ent_job (enterprise_user_id)'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
  EXISTS (
    SELECT 1 FROM information_schema.statistics
    WHERE table_schema = @db_name AND table_name = 'ent_candidate'
      AND index_name = 'idx_ent_candidate_enterprise_user'
  ),
  'SELECT 1',
  'CREATE INDEX idx_ent_candidate_enterprise_user ON ent_candidate (enterprise_user_id)'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
