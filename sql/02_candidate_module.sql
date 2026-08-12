-- ============================================================
-- 岗位与能力图谱平台 - 候选人模块表
-- 版本: v3.9.1
-- 描述: 简历管理、人岗匹配、学习成长计划、学习资源缓存
-- ============================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================
-- 1. 求职者结构化简历表 candidate_resume
-- ============================================================

DROP TABLE IF EXISTS candidate_resume;
CREATE TABLE candidate_resume (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '简历ID',
  user_id bigint NOT NULL COMMENT '求职者用户ID (关联sys_user.user_id)',
  resume_name varchar(100) NOT NULL COMMENT '简历名称',
  resume_type varchar(20) NOT NULL DEFAULT 'generated' COMMENT '简历类型：generated自动生成/uploaded上传解析',
  real_name varchar(50) DEFAULT NULL COMMENT '姓名',
  phone varchar(30) DEFAULT NULL COMMENT '联系电话',
  email varchar(100) DEFAULT NULL COMMENT '电子邮箱',
  city varchar(80) DEFAULT NULL COMMENT '所在城市',
  photo_url varchar(500) DEFAULT NULL COMMENT '个人照片访问地址',
  photo_object_key varchar(255) DEFAULT NULL COMMENT '个人照片MinIO对象名',
  resume_file_url varchar(500) DEFAULT NULL COMMENT '简历文件访问地址',
  resume_object_key varchar(255) DEFAULT NULL COMMENT '简历文件MinIO对象名',
  original_file_name varchar(255) DEFAULT NULL COMMENT '上传原始文件名',
  target_positions text COMMENT '目标岗位(JSON数组字符串)',
  education varchar(50) DEFAULT NULL COMMENT '最高学历',
  education_experience text COMMENT '详细教育经历',
  work_years decimal(4,1) DEFAULT NULL COMMENT '工作/项目年限(年)',
  skills text COMMENT '技能(JSON数组字符串)',
  work_experience text COMMENT '工作经历',
  project_experience text COMMENT '项目经历',
  certificates text COMMENT '证书(JSON数组字符串)',
  professional_summary text COMMENT '个人简介/职业总结',
  is_default tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否默认简历: 0否 1是',
  created_at datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_candidate_resume_user_name (user_id, resume_name),
  KEY idx_candidate_resume_user_default (user_id, is_default)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='求职者结构化简历';

-- ============================================================
-- 2. 人岗匹配记录表 candidate_job_match
-- ============================================================

DROP TABLE IF EXISTS candidate_job_match;
CREATE TABLE candidate_job_match (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '匹配记录ID',
  user_id bigint NOT NULL COMMENT '求职者用户ID (关联sys_user.user_id)',
  resume_id bigint NOT NULL COMMENT '使用的简历ID (关联candidate_resume.id)',
  job_id bigint NOT NULL COMMENT '匹配的新兴岗位聚类ID (关联emerging_job_cluster.id；接口兼容名jobId)',
  composite_score int DEFAULT NULL COMMENT '综合匹配分 (0-100)',
  dimension_scores text COMMENT '各维度得分(JSON: 技能/学历/经验/城市等)',
  matched_skills text COMMENT '已匹配技能(JSON数组字符串)',
  missing_skills text COMMENT '缺失技能(JSON数组字符串)',
  algorithm_version varchar(50) DEFAULT NULL COMMENT '匹配算法版本号',
  matched_at datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '匹配时间',
  PRIMARY KEY (id),
  KEY idx_match_user_time (user_id, matched_at DESC),
  KEY idx_match_resume (resume_id),
  KEY idx_match_job (job_id),
  KEY idx_match_score (composite_score DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='人岗智能匹配记录';

-- ============================================================
-- 3. 学习计划表 candidate_learning_plan
-- ============================================================

DROP TABLE IF EXISTS candidate_learning_plan;
CREATE TABLE candidate_learning_plan (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '学习计划ID',
  user_id bigint NOT NULL COMMENT '求职者用户ID (关联sys_user.user_id)',
  match_id bigint DEFAULT NULL COMMENT '关联的匹配记录ID (关联candidate_job_match.id)',
  title varchar(200) NOT NULL COMMENT '学习计划标题',
  total_weeks int DEFAULT NULL COMMENT '总周数',
  status varchar(20) NOT NULL DEFAULT 'not_started' COMMENT '计划状态: not_started未开始/in_progress进行中/completed已完成/paused已暂停',
  started_at datetime DEFAULT NULL COMMENT '开始时间',
  completed_at datetime DEFAULT NULL COMMENT '完成时间',
  PRIMARY KEY (id),
  KEY idx_plan_user (user_id),
  KEY idx_plan_match (match_id),
  KEY idx_plan_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='能力提升学习计划';

-- ============================================================
-- 4. 学习计划明细项表 candidate_learning_plan_item
-- ============================================================

DROP TABLE IF EXISTS candidate_learning_plan_item;
CREATE TABLE candidate_learning_plan_item (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '学习项ID',
  plan_id bigint NOT NULL COMMENT '所属学习计划ID (关联candidate_learning_plan.id)',
  stage_no int DEFAULT NULL COMMENT '阶段编号 (1,2,3...)',
  stage_name varchar(100) DEFAULT NULL COMMENT '阶段名称 (基础/进阶/实战等)',
  week_no int DEFAULT NULL COMMENT '第几周',
  task_name varchar(200) NOT NULL COMMENT '任务/学习项名称',
  description text COMMENT '详细描述',
  resource_type varchar(50) DEFAULT NULL COMMENT '资源类型: video视频/article文章/course课程/book书籍/project项目',
  resource_keyword varchar(200) DEFAULT NULL COMMENT '搜索关键词 (用于关联B站等)',
  resource_title varchar(500) DEFAULT NULL COMMENT '资源标题',
  resource_url varchar(500) DEFAULT NULL COMMENT '资源访问URL',
  resource_cover varchar(500) DEFAULT NULL COMMENT '资源封面图URL',
  resource_source varchar(50) DEFAULT NULL COMMENT '资源来源: bilibili/imooc/csdn等',
  estimated_hours decimal(6,2) DEFAULT NULL COMMENT '预计学习时长(小时)',
  sort_order int NOT NULL DEFAULT 0 COMMENT '排序号 (同周内顺序)',
  status varchar(20) NOT NULL DEFAULT 'not_started' COMMENT '状态: not_started未开始/in_progress进行中/completed已完成/skipped已跳过',
  progress int NOT NULL DEFAULT 0 COMMENT '进度百分比 (0-100)',
  completed_at datetime DEFAULT NULL COMMENT '完成时间',
  PRIMARY KEY (id),
  KEY idx_item_plan (plan_id),
  KEY idx_item_plan_stage (plan_id, stage_no, sort_order),
  KEY idx_item_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='学习计划明细项';

-- ============================================================
-- 5. 外部学习资源缓存表 learning_resource_cache
-- ============================================================

DROP TABLE IF EXISTS learning_resource_cache;
CREATE TABLE learning_resource_cache (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  keyword varchar(200) NOT NULL COMMENT '搜索关键词 (唯一键)',
  resource_title varchar(500) DEFAULT NULL COMMENT '资源标题',
  resource_url varchar(500) DEFAULT NULL COMMENT '资源访问URL',
  resource_cover varchar(500) DEFAULT NULL COMMENT '资源封面图URL',
  resource_bvid varchar(50) DEFAULT NULL COMMENT 'B站视频BV号 (如: BV1xx411c7mD)',
  resource_author varchar(200) DEFAULT NULL COMMENT '作者/UP主名称',
  resource_source varchar(50) DEFAULT 'bilibili' COMMENT '资源来源: bilibili/imooc等',
  fetched_at datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '抓取/缓存时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_learning_resource_keyword (keyword),
  KEY idx_learning_resource_source (resource_source),
  KEY idx_learning_resource_fetched (fetched_at DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='外部学习资源缓存(B站等)';

SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================
-- 示例数据: 演示用简历数据(需要先有候选人用户)
-- ============================================================
-- 插入前先查询候选人角色的用户
-- SET @demo_candidate_user_id = (
--   SELECT u.user_id
--   FROM sys_user u
--   JOIN sys_user_role ur ON ur.user_id = u.user_id
--   JOIN sys_role r ON r.role_id = ur.role_id
--   WHERE u.del_flag = '0' AND r.role_key IN ('candidate', 'student')
--   LIMIT 1
-- );
