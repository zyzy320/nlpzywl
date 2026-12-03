-- ============================================================
-- 企业端人岗匹配测评历史
-- 保存“匹配上方解析结果”的批次摘要与逐条匹配明细
-- ============================================================

SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS evaluation_job_match_history (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '匹配历史ID',
  history_code varchar(40) NOT NULL COMMENT '匹配批次编码',
  resume_task_id bigint NOT NULL COMMENT '来源简历解析任务ID',
  jd_task_id bigint NOT NULL COMMENT '来源JD解析任务ID',
  algorithm_version varchar(50) NOT NULL COMMENT '匹配算法版本',
  threshold_value int NOT NULL COMMENT '匹配判定阈值(0-100)',
  total_count int NOT NULL DEFAULT 0 COMMENT '匹配简历数',
  resume_count int NOT NULL DEFAULT 0 COMMENT '来源简历数',
  job_count int NOT NULL DEFAULT 0 COMMENT '来源岗位数',
  matched_count int NOT NULL DEFAULT 0 COMMENT '达到阈值数量',
  average_score decimal(6,2) NOT NULL DEFAULT 0.00 COMMENT '平均技能匹配分',
  match_rate decimal(8,6) NOT NULL DEFAULT 0.000000 COMMENT '达到阈值比例(0-1)',
  create_by varchar(64) NOT NULL DEFAULT '' COMMENT '企业端操作人',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '测评时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_job_match_history_code (history_code),
  KEY idx_job_match_history_user_time (create_by, create_time DESC),
  KEY idx_job_match_history_source (resume_task_id, jd_task_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='企业端人岗匹配测评历史';

CREATE TABLE IF NOT EXISTS evaluation_job_match_detail (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '匹配明细ID',
  history_id bigint NOT NULL COMMENT '匹配历史ID',
  sample_id varchar(64) NOT NULL COMMENT '本批次样本ID',
  dataset_split varchar(32) DEFAULT 'latest_parse' COMMENT '数据分组',
  resume_name varchar(255) DEFAULT NULL COMMENT '简历名称',
  resume_target_position varchar(255) DEFAULT NULL COMMENT '简历求职岗位',
  job_title varchar(255) DEFAULT NULL COMMENT '匹配JD岗位',
  skill_match_score int NOT NULL DEFAULT 0 COMMENT '技能匹配分',
  role_match_score int NOT NULL DEFAULT 0 COMMENT '岗位名称匹配分',
  predicted_match tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否达到判定阈值',
  matched_skill_count int NOT NULL DEFAULT 0 COMMENT '已匹配技能数',
  required_skill_count int NOT NULL DEFAULT 0 COMMENT 'JD要求技能数',
  match_reason varchar(1000) DEFAULT NULL COMMENT '技能匹配说明',
  role_match_reason varchar(500) DEFAULT NULL COMMENT '岗位匹配说明',
  resume_skills longtext COMMENT '简历技能JSON',
  required_skills longtext COMMENT 'JD技能JSON',
  matched_skills longtext COMMENT '已匹配技能JSON',
  missing_skills longtext COMMENT '缺失技能JSON',
  job_description longtext COMMENT 'JD内容快照',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_job_match_detail_sample (history_id, sample_id),
  KEY idx_job_match_detail_history_score (history_id, skill_match_score DESC),
  CONSTRAINT fk_job_match_detail_history FOREIGN KEY (history_id)
    REFERENCES evaluation_job_match_history (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='企业端人岗匹配测评明细';
