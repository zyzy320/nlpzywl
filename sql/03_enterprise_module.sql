-- ============================================================
-- 岗位与能力图谱平台 - 企业模块表
-- 版本: v3.9.1
-- 描述: 企业岗位管理、AI优化版本、人才库、候选人面试评价
-- ============================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================
-- 1. 企业岗位表 ent_job
-- 岗位智能优化模块的「可优化岗位」数据源
-- ============================================================

DROP TABLE IF EXISTS ent_job;
CREATE TABLE ent_job (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '岗位ID',
  job_code varchar(100) DEFAULT NULL COMMENT '岗位编码(标准库ID)',
  name varchar(200) NOT NULL COMMENT '岗位名称',
  version varchar(50) DEFAULT '1.0' COMMENT '当前版本号',
  intro text COMMENT '岗位简介',
  responsibilities text COMMENT '岗位职责(JSON数组字符串)',
  requirements text COMMENT '任职要求(JSON数组字符串)',
  required_skills text COMMENT '必备技能(JSON数组字符串)',
  preferred_skills text COMMENT '加分技能(JSON数组字符串)',
  status char(1) NOT NULL DEFAULT '0' COMMENT '记录状态: 0正常 1停用',
  publish_status varchar(20) NOT NULL DEFAULT 'draft' COMMENT '发布状态: draft草稿/published已发布/closed已关闭',
  is_optimized tinyint NOT NULL DEFAULT 0 COMMENT '是否经岗位智能优化: 0否 1是',
  enterprise_user_id bigint DEFAULT NULL COMMENT '所属企业账号用户ID (关联sys_user.user_id)',
  create_by varchar(64) DEFAULT '' COMMENT '创建者',
  create_time datetime DEFAULT NULL COMMENT '创建时间',
  update_by varchar(64) DEFAULT '' COMMENT '更新者',
  update_time datetime DEFAULT NULL COMMENT '更新时间',
  remark varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (id),
  KEY idx_ent_job_name (name),
  KEY idx_ent_job_status (status, publish_status),
  KEY idx_ent_job_optimized (is_optimized),
  KEY idx_ent_job_enterprise_user (enterprise_user_id),
  KEY idx_ent_job_create_time (create_time DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='企业岗位(可优化岗位库)';

-- ============================================================
-- 2. 岗位优化版本表 ent_job_optimize_version
-- 保存每一次 AI 优化（或规则兜底生成）的结果
-- ============================================================

DROP TABLE IF EXISTS ent_job_optimize_version;
CREATE TABLE ent_job_optimize_version (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '版本ID',
  job_id bigint DEFAULT NULL COMMENT '原岗位ID (新建模式为空, 关联ent_job.id)',
  job_name varchar(200) NOT NULL COMMENT '优化后岗位名称',
  mode varchar(20) NOT NULL DEFAULT 'existing' COMMENT '优化模式: existing已有岗位优化/new新建岗位',
  publish_status varchar(20) NOT NULL DEFAULT 'draft' COMMENT '发布状态: draft草稿/published已发布',
  requirement text COMMENT '业务需求描述(用户输入)',
  origin_content longtext COMMENT '原岗位内容(JSON完整快照)',
  optimized_content longtext NOT NULL COMMENT '优化后内容(JSON: intro/responsibilities/requirements/skills等)',
  sources text COMMENT '参考来源(JSON数组字符串)',
  enterprise_user_id bigint DEFAULT NULL COMMENT '所属企业账号用户ID (关联sys_user.user_id)',
  create_by varchar(64) DEFAULT '' COMMENT '创建者/操作人',
  create_time datetime DEFAULT NULL COMMENT '创建时间(优化时间)',
  update_by varchar(64) DEFAULT '' COMMENT '更新者',
  update_time datetime DEFAULT NULL COMMENT '更新时间',
  remark varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (id),
  KEY idx_ent_job_ver_job (job_id),
  KEY idx_ent_job_ver_mode (mode),
  KEY idx_ent_job_ver_create (create_time DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='岗位智能优化版本历史';

-- ============================================================
-- 3. 企业人才库 / 候选人主表 ent_candidate
-- 企业端-人才管理模块的主表
-- ============================================================

DROP TABLE IF EXISTS ent_candidate;
CREATE TABLE ent_candidate (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '候选人ID',
  candidate_code varchar(50) DEFAULT NULL COMMENT '候选人编码 (如: cand-001)',
  name varchar(50) NOT NULL COMMENT '姓名',
  phone varchar(30) DEFAULT NULL COMMENT '电话',
  email varchar(100) DEFAULT NULL COMMENT '邮箱',
  education varchar(50) DEFAULT NULL COMMENT '学历: 大专/本科/硕士/博士',
  experience varchar(50) DEFAULT NULL COMMENT '工作经验: 应届生/1-3年/3-5年/5-10年/10年以上',
  location varchar(100) DEFAULT NULL COMMENT '所在地',
  expected_salary varchar(50) DEFAULT NULL COMMENT '期望薪资',
  current_title varchar(100) DEFAULT NULL COMMENT '当前职位',
  apply_job varchar(200) DEFAULT NULL COMMENT '应聘岗位名 (冗余便于列表展示)',
  apply_job_id bigint DEFAULT NULL COMMENT '应聘岗位ID (关联ent_job.id)',
  parse_status varchar(20) NOT NULL DEFAULT 'success' COMMENT '简历解析状态: success成功/failed失败/parsing解析中',
  match_score int DEFAULT NULL COMMENT '综合匹配分 0-100',
  skill_coverage int DEFAULT NULL COMMENT '技能覆盖率 %',
  gaps text COMMENT '差距技能(JSON数组字符串)',
  stage varchar(30) NOT NULL DEFAULT 'screening' COMMENT '招聘阶段: screening初筛/interview面试/candidate已入职/rejected已拒绝/offered已发offer',
  conclusion varchar(30) DEFAULT 'pending' COMMENT '推荐结论: strong强烈推荐/recommend推荐/pending待定/reject拒绝',
  resume_path varchar(500) DEFAULT NULL COMMENT '简历文件访问路径(旧字段, 兼容用)',
  resume_name varchar(255) DEFAULT NULL COMMENT '简历文件名(下载时显示)',
  candidate_user_id bigint DEFAULT NULL COMMENT '关联的求职者用户ID (关联sys_user.user_id, 可空)',
  enterprise_user_id bigint DEFAULT NULL COMMENT '所属企业账号用户ID (关联sys_user.user_id)',
  candidate_resume_id bigint DEFAULT NULL COMMENT '关联的求职者简历版本ID (关联candidate_resume.id, 可空)',
  resume_object_key varchar(255) DEFAULT NULL COMMENT 'MinIO 中的简历对象名',
  resume_source varchar(20) NOT NULL DEFAULT 'enterprise' COMMENT '简历来源: candidate求职者投递/enterprise企业录入/legacy历史数据',
  profile_json longtext COMMENT '候选人基础信息(JSON完整缓存)',
  diagnosis_json longtext COMMENT '诊断详情(JSON缓存, 避免重复计算)',
  status char(1) NOT NULL DEFAULT '0' COMMENT '记录状态: 0正常 1停用',
  create_by varchar(64) DEFAULT '' COMMENT '创建者',
  create_time datetime DEFAULT NULL COMMENT '创建时间/入库时间',
  update_by varchar(64) DEFAULT '' COMMENT '更新者',
  update_time datetime DEFAULT NULL COMMENT '更新时间',
  remark varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (id),
  UNIQUE KEY uk_ent_candidate_code (candidate_code),
  KEY idx_ent_candidate_apply_job (apply_job_id),
  KEY idx_ent_candidate_stage (stage),
  KEY idx_ent_candidate_conclusion (conclusion),
  KEY idx_ent_candidate_match_score (match_score DESC),
  KEY idx_ent_candidate_user (candidate_user_id),
  KEY idx_ent_candidate_enterprise_user (enterprise_user_id),
  KEY idx_ent_candidate_name (name),
  KEY idx_ent_candidate_phone (phone),
  KEY idx_ent_candidate_create (create_time DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='企业人才库候选人';

-- ============================================================
-- 4. 候选人面试官评价/备注表 ent_candidate_remark
-- ============================================================

DROP TABLE IF EXISTS ent_candidate_remark;
CREATE TABLE ent_candidate_remark (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '评价ID',
  candidate_id bigint NOT NULL COMMENT '候选人ID (关联ent_candidate.id)',
  author varchar(64) NOT NULL COMMENT '评价人/操作人用户名',
  content text NOT NULL COMMENT '评价内容/备注',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  KEY idx_remark_candidate (candidate_id, create_time DESC),
  KEY idx_remark_author (author)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='候选人面试评价/流转备注';

SET FOREIGN_KEY_CHECKS = 1;
