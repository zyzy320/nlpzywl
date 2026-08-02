-- ============================================================
-- 岗位与能力图谱平台 - 系统扩展表
-- 版本: v3.9.1
-- 描述: 学院专业管理、用户能力画像等扩展表
-- ============================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================
-- 1. 学院表 sys_college
-- ============================================================

DROP TABLE IF EXISTS sys_college;
CREATE TABLE sys_college (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '学院ID',
  name varchar(100) NOT NULL COMMENT '学院名称',
  college_code varchar(50) DEFAULT NULL COMMENT '学院编码',
  dean varchar(50) DEFAULT NULL COMMENT '院长/负责人',
  description varchar(500) DEFAULT NULL COMMENT '学院简介',
  sort_order int NOT NULL DEFAULT 0 COMMENT '排序号',
  status char(1) NOT NULL DEFAULT '0' COMMENT '状态: 0正常 1停用',
  create_by varchar(64) DEFAULT '' COMMENT '创建者',
  create_time datetime DEFAULT NULL COMMENT '创建时间',
  update_by varchar(64) DEFAULT '' COMMENT '更新者',
  update_time datetime DEFAULT NULL COMMENT '更新时间',
  remark varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (id),
  UNIQUE KEY uk_sys_college_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='学院表';

-- ============================================================
-- 2. 专业表 sys_major
-- ============================================================

DROP TABLE IF EXISTS sys_major;
CREATE TABLE sys_major (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '专业ID',
  college_id bigint NOT NULL COMMENT '所属学院ID (关联sys_college.id)',
  name varchar(100) NOT NULL COMMENT '专业名称',
  major_code varchar(50) DEFAULT NULL COMMENT '专业编码',
  degree varchar(50) DEFAULT NULL COMMENT '学位类型: 学士/硕士/博士',
  duration int DEFAULT NULL COMMENT '学制(年)',
  description varchar(500) DEFAULT NULL COMMENT '专业简介',
  sort_order int NOT NULL DEFAULT 0 COMMENT '排序号',
  status char(1) NOT NULL DEFAULT '0' COMMENT '状态: 0正常 1停用',
  create_by varchar(64) DEFAULT '' COMMENT '创建者',
  create_time datetime DEFAULT NULL COMMENT '创建时间',
  update_by varchar(64) DEFAULT '' COMMENT '更新者',
  update_time datetime DEFAULT NULL COMMENT '更新时间',
  remark varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (id),
  UNIQUE KEY uk_sys_major_college_name (college_id, name),
  KEY idx_major_college (college_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='专业表';

-- ============================================================
-- 3. 用户能力画像缓存表 user_profile_optimize
-- 用户优化模块：用户画像、目标岗位、AI对话缓存
-- ============================================================

DROP TABLE IF EXISTS user_profile_optimize;
CREATE TABLE user_profile_optimize (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  user_id bigint NOT NULL COMMENT '用户ID (关联sys_user.user_id)',
  profile_snapshot longtext COMMENT '用户画像快照(JSON: 基础信息/技能矩阵/经历等)',
  target_positions text COMMENT '目标岗位(JSON数组字符串)',
  target_positions_json longtext COMMENT '完整目标岗位信息(JSON数组)',
  gap_analysis_json longtext COMMENT '差距分析结果(JSON)',
  optimization_record_json longtext COMMENT '优化记录(JSON数组, 历史对话与优化结果)',
  neo4j_synced tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否同步至Neo4j: 0否 1是',
  last_conversation_id varchar(100) DEFAULT NULL COMMENT '最后一次对话会话ID',
  created_at datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_profile_user_id (user_id),
  KEY idx_user_profile_synced (neo4j_synced)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户能力画像与优化缓存';

-- ============================================================
-- 4. 代码生成业务表 gen_table (若依代码生成器)
-- ============================================================

DROP TABLE IF EXISTS gen_table;
CREATE TABLE gen_table (
  table_id bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  table_name varchar(200) DEFAULT '' COMMENT '表名称',
  table_comment varchar(500) DEFAULT '' COMMENT '表描述',
  sub_table_name varchar(64) DEFAULT NULL COMMENT '关联子表的表名',
  sub_table_fk_name varchar(64) DEFAULT NULL COMMENT '子表关联的外键名',
  class_name varchar(100) DEFAULT '' COMMENT '实体类名称',
  tpl_category varchar(200) DEFAULT 'crud' COMMENT '使用的模板（crud单表操作 tree树表操作 sub主子表操作）',
  tpl_web_type varchar(30) DEFAULT '' COMMENT '前端类型（element-ui模版 element-plus模版）',
  package_name varchar(100) DEFAULT NULL COMMENT '生成包路径',
  module_name varchar(30) DEFAULT NULL COMMENT '生成模块名',
  business_name varchar(30) DEFAULT NULL COMMENT '生成业务名',
  function_name varchar(50) DEFAULT NULL COMMENT '生成功能名',
  function_author varchar(50) DEFAULT NULL COMMENT '生成作者',
  gen_type char(1) DEFAULT '0' COMMENT '生成代码方式（0zip压缩包 1自定义路径）',
  gen_path varchar(200) DEFAULT '/' COMMENT '生成路径（不填默认项目路径）',
  options varchar(1000) DEFAULT NULL COMMENT '其它生成选项',
  create_by varchar(64) DEFAULT '' COMMENT '创建者',
  create_time datetime DEFAULT NULL COMMENT '创建时间',
  update_by varchar(64) DEFAULT '' COMMENT '更新者',
  update_time datetime DEFAULT NULL COMMENT '更新时间',
  remark varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (table_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='代码生成业务表';

-- ============================================================
-- 5. 代码生成业务表字段 gen_table_column
-- ============================================================

DROP TABLE IF EXISTS gen_table_column;
CREATE TABLE gen_table_column (
  column_id bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  table_id bigint NOT NULL COMMENT '归属表编号',
  column_name varchar(200) DEFAULT NULL COMMENT '列名称',
  column_comment varchar(500) DEFAULT NULL COMMENT '列描述',
  column_type varchar(100) DEFAULT NULL COMMENT '列类型',
  java_type varchar(500) DEFAULT NULL COMMENT 'JAVA类型',
  java_field varchar(200) DEFAULT NULL COMMENT 'JAVA字段名',
  is_pk char(1) DEFAULT NULL COMMENT '是否主键（1是）',
  is_increment char(1) DEFAULT NULL COMMENT '是否自增（1是）',
  is_required char(1) DEFAULT NULL COMMENT '是否必填（1是）',
  is_insert char(1) DEFAULT NULL COMMENT '是否为插入字段（1是）',
  is_edit char(1) DEFAULT NULL COMMENT '是否编辑字段（1是）',
  is_list char(1) DEFAULT NULL COMMENT '是否列表字段（1是）',
  is_query char(1) DEFAULT NULL COMMENT '是否查询字段（1是）',
  query_type varchar(200) DEFAULT 'EQ' COMMENT '查询方式（等于、不等于、大于、小于、范围、模糊查询）',
  html_type varchar(200) DEFAULT NULL COMMENT '显示类型（文本框、文本域、下拉框、复选框、单选框、日期控件）',
  dict_type varchar(200) DEFAULT '' COMMENT '字典类型',
  sort int DEFAULT NULL COMMENT '排序',
  create_by varchar(64) DEFAULT '' COMMENT '创建者',
  create_time datetime DEFAULT NULL COMMENT '创建时间',
  update_by varchar(64) DEFAULT '' COMMENT '更新者',
  update_time datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (column_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='代码生成业务表字段';

SET FOREIGN_KEY_CHECKS = 1;