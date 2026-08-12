-- ============================================================
-- 岗位与能力图谱平台 - 知识图谱与数据采集模块表
-- 版本: v3.9.1
-- 描述: 岗位数据采集、数据源管理、趋势信号分析、图谱映射
-- ============================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================
-- 1. 采集的原始/清洗岗位数据表 job_position
-- ============================================================

DROP TABLE IF EXISTS job_position;
CREATE TABLE job_position (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '岗位ID',
  code varchar(64) DEFAULT NULL COMMENT '岗位编码',
  name varchar(200) NOT NULL COMMENT '岗位名称',
  company_name varchar(200) DEFAULT NULL COMMENT '企业名称',
  location varchar(200) DEFAULT NULL COMMENT '工作地点',
  category varchar(100) DEFAULT NULL COMMENT '岗位类别',
  category_code varchar(64) DEFAULT NULL COMMENT '岗位类别编码',
  industry varchar(200) DEFAULT NULL COMMENT '所属行业',
  education varchar(100) DEFAULT NULL COMMENT '学历要求',
  experience varchar(100) DEFAULT NULL COMMENT '工作经验要求',
  salary varchar(100) DEFAULT NULL COMMENT '薪资范围文本',
  salary_min int DEFAULT NULL COMMENT '薪资下限 (K/月)',
  salary_max int DEFAULT NULL COMMENT '薪资上限 (K/月)',
  salary_avg int DEFAULT NULL COMMENT '计算后的平均薪资',
  job_description text COMMENT '岗位描述 (JD)',
  job_responsibilities text COMMENT '岗位职责(JSON)',
  job_requirements text COMMENT '任职要求(JSON)',
  raw_skills text COMMENT '原始技能文本(直接从JD提取, 未归一化)',
  normalized_skills text COMMENT '技能标签 (JSON数组, 归一化后技能集合)',
  publish_date date DEFAULT NULL COMMENT '发布日期',
  original_url varchar(1024) DEFAULT NULL COMMENT '原始招聘页面URL',
  neo4j_id varchar(64) DEFAULT NULL COMMENT 'Neo4j中对应节点ID',
  is_synced_to_neo4j tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否同步至Neo4j: 0否 1是',
  is_duplicate tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否重复: 0否 1是',
  raw_crawl_id varchar(100) DEFAULT NULL COMMENT '原始抓取任务ID',
  create_time datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  data_source varchar(100) DEFAULT 'internal' COMMENT '来源数据源标识',
  PRIMARY KEY (id),
  KEY idx_position_name (name),
  KEY idx_position_category (category),
  KEY idx_position_company (company_name),
  KEY idx_position_location (location),
  KEY idx_position_salary_avg (salary_avg),
  KEY idx_position_publish (publish_date DESC),
  KEY idx_position_synced (is_synced_to_neo4j),
  KEY idx_position_source (data_source),
  KEY idx_position_create (create_time DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='招聘岗位数据(采集清洗后)';

-- ============================================================
-- 2. 数据采集数据源配置表 job_data_source
-- ============================================================

DROP TABLE IF EXISTS job_data_source;
CREATE TABLE job_data_source (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '数据源ID',
  name varchar(200) NOT NULL COMMENT '数据源名称',
  source_key varchar(100) NOT NULL COMMENT '数据源唯一标识: boss/zhaopin/lagou/liepin/manual/excel/api_xxx',
  source_type varchar(50) NOT NULL COMMENT '数据源类型: website网站爬虫/excel_excel导入/api第三方API/manual手工录入',
  config_json longtext COMMENT '数据源配置参数(JSON: 爬取URL/API地址/认证Token/分页参数等)',
  adapter_class varchar(500) DEFAULT NULL COMMENT '数据适配器实现类全限定名',
  is_enabled tinyint(1) NOT NULL DEFAULT 1 COMMENT '是否启用: 0否 1是',
  priority int NOT NULL DEFAULT 100 COMMENT '优先级: 数字越小越高',
  total_fetched int NOT NULL DEFAULT 0 COMMENT '累计抓取总数',
  last_fetch_time datetime DEFAULT NULL COMMENT '最后一次抓取时间',
  last_fetch_count int DEFAULT NULL COMMENT '最后一次抓取数量',
  last_status varchar(32) DEFAULT NULL COMMENT '最后一次执行状态: success/failed/partial',
  last_message varchar(1000) DEFAULT NULL COMMENT '最后一次执行消息(错误原因/统计信息)',
  description varchar(1000) DEFAULT NULL COMMENT '数据源描述',
  create_by varchar(64) DEFAULT NULL COMMENT '创建人',
  create_time datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_by varchar(64) DEFAULT NULL COMMENT '更新人',
  update_time datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_job_data_source_key (source_key),
  KEY idx_job_data_source_type (source_type),
  KEY idx_job_data_source_enabled (is_enabled)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='数据采集-数据源配置表';

-- ============================================================
-- 3. 岗位趋势信号表 job_trend_signal
-- ============================================================

DROP TABLE IF EXISTS job_trend_signal;
CREATE TABLE job_trend_signal (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  signal_code varchar(64) NOT NULL COMMENT '信号编码: 如 job_count_week/salary_avg_month',
  signal_name varchar(200) NOT NULL COMMENT '信号名称: 如 本周新增岗位数/月均薪资趋势',
  signal_type varchar(50) NOT NULL COMMENT '信号类型: count数量/average均值/rank排名/ratio比例',
  scope_type varchar(50) NOT NULL COMMENT '统计维度类型: position岗位/category类别/city城市/industry行业/skill技能/company企业',
  scope_key varchar(200) NOT NULL COMMENT '统计维度键值: 如 Java/北京/互联网',
  scope_display varchar(300) DEFAULT NULL COMMENT '统计维度显示名',
  dimension varchar(50) NOT NULL COMMENT '时间维度: day/week/month/quarter/year',
  period_key varchar(32) NOT NULL COMMENT '时间周期键值: 如 2024-01-15 / 2024-W03 / 2024-Q1',
  start_date date DEFAULT NULL COMMENT '统计起始日期',
  end_date date DEFAULT NULL COMMENT '统计结束日期',
  metric_value decimal(18,4) NOT NULL COMMENT '指标数值',
  unit varchar(32) DEFAULT NULL COMMENT '单位: 个/K/%/元',
  sample_count int DEFAULT NULL COMMENT '样本量(样本条数)',
  change_rate decimal(12,4) DEFAULT NULL COMMENT '环比变化率(%, 相对上一周期)',
  change_direction varchar(16) DEFAULT NULL COMMENT '变化方向: up上升/down下降/flat持平',
  rank_no int DEFAULT NULL COMMENT '同期排名(越小越高)',
  description varchar(1000) DEFAULT NULL COMMENT '信号说明',
  tags_json longtext COMMENT '标签(JSON数组, 如 上升/热门/新兴)',
  data_source varchar(100) DEFAULT 'internal' COMMENT '数据来源标识',
  generated_at datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '统计生成时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_trend_signal_key (signal_code, scope_type, scope_key, dimension, period_key),
  KEY idx_trend_signal_scope (scope_type, scope_key),
  KEY idx_trend_signal_period (dimension, period_key),
  KEY idx_trend_signal_type (signal_type),
  KEY idx_trend_signal_generated (generated_at DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='岗位趋势信号统计表';

-- ============================================================
-- 4. (可选) 图谱映射关系表 graph_mapping
-- 用于缓存 MySQL <-> Neo4j 节点/关系映射
-- ============================================================

DROP TABLE IF EXISTS graph_mapping;
CREATE TABLE graph_mapping (
  id bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  mysql_table varchar(64) NOT NULL COMMENT 'MySQL表名',
  mysql_id bigint NOT NULL COMMENT 'MySQL记录ID',
  neo4j_label varchar(64) NOT NULL COMMENT 'Neo4j节点标签/关系类型',
  neo4j_id varchar(64) NOT NULL COMMENT 'Neo4j节点/关系ID',
  synced_at datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '同步时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_graph_mapping (mysql_table, mysql_id, neo4j_label),
  KEY idx_graph_neo4j (neo4j_label, neo4j_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='图谱映射关系(MySQL<->Neo4j)';

SET FOREIGN_KEY_CHECKS = 1;
