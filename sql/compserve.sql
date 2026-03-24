/*
 Navicat Premium Dump SQL

 Source Server         : compserve1
 Source Server Type    : MySQL
 Source Server Version : 80042 (8.0.42)
 Source Host           : 117.72.79.75:3306
 Source Schema         : compserve

 Target Server Type    : MySQL
 Target Server Version : 80042 (8.0.42)
 File Encoding         : 65001

 Date: 15/03/2026 13:10:22
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for QRTZ_BLOB_TRIGGERS
-- ----------------------------
DROP TABLE IF EXISTS `QRTZ_BLOB_TRIGGERS`;
CREATE TABLE `QRTZ_BLOB_TRIGGERS`  (
  `sched_name` varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '调度名称',
  `trigger_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'qrtz_triggers表trigger_name的外键',
  `trigger_group` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'qrtz_triggers表trigger_group的外键',
  `blob_data` blob NULL COMMENT '存放持久化Trigger对象',
  PRIMARY KEY (`sched_name`, `trigger_name`, `trigger_group`) USING BTREE,
  CONSTRAINT `QRTZ_BLOB_TRIGGERS_ibfk_1` FOREIGN KEY (`sched_name`, `trigger_name`, `trigger_group`) REFERENCES `QRTZ_TRIGGERS` (`sched_name`, `trigger_name`, `trigger_group`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'Blob类型的触发器表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of QRTZ_BLOB_TRIGGERS
-- ----------------------------

-- ----------------------------
-- Table structure for QRTZ_CALENDARS
-- ----------------------------
DROP TABLE IF EXISTS `QRTZ_CALENDARS`;
CREATE TABLE `QRTZ_CALENDARS`  (
  `sched_name` varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '调度名称',
  `calendar_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '日历名称',
  `calendar` blob NOT NULL COMMENT '存放持久化calendar对象',
  PRIMARY KEY (`sched_name`, `calendar_name`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '日历信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of QRTZ_CALENDARS
-- ----------------------------

-- ----------------------------
-- Table structure for QRTZ_CRON_TRIGGERS
-- ----------------------------
DROP TABLE IF EXISTS `QRTZ_CRON_TRIGGERS`;
CREATE TABLE `QRTZ_CRON_TRIGGERS`  (
  `sched_name` varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '调度名称',
  `trigger_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'qrtz_triggers表trigger_name的外键',
  `trigger_group` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'qrtz_triggers表trigger_group的外键',
  `cron_expression` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'cron表达式',
  `time_zone_id` varchar(80) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '时区',
  PRIMARY KEY (`sched_name`, `trigger_name`, `trigger_group`) USING BTREE,
  CONSTRAINT `QRTZ_CRON_TRIGGERS_ibfk_1` FOREIGN KEY (`sched_name`, `trigger_name`, `trigger_group`) REFERENCES `QRTZ_TRIGGERS` (`sched_name`, `trigger_name`, `trigger_group`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'Cron类型的触发器表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of QRTZ_CRON_TRIGGERS
-- ----------------------------

-- ----------------------------
-- Table structure for QRTZ_FIRED_TRIGGERS
-- ----------------------------
DROP TABLE IF EXISTS `QRTZ_FIRED_TRIGGERS`;
CREATE TABLE `QRTZ_FIRED_TRIGGERS`  (
  `sched_name` varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '调度名称',
  `entry_id` varchar(95) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '调度器实例id',
  `trigger_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'qrtz_triggers表trigger_name的外键',
  `trigger_group` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'qrtz_triggers表trigger_group的外键',
  `instance_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '调度器实例名',
  `fired_time` bigint NOT NULL COMMENT '触发的时间',
  `sched_time` bigint NOT NULL COMMENT '定时器制定的时间',
  `priority` int NOT NULL COMMENT '优先级',
  `state` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '状态',
  `job_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务名称',
  `job_group` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务组名',
  `is_nonconcurrent` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '是否并发',
  `requests_recovery` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '是否接受恢复执行',
  PRIMARY KEY (`sched_name`, `entry_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '已触发的触发器表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of QRTZ_FIRED_TRIGGERS
-- ----------------------------

-- ----------------------------
-- Table structure for QRTZ_JOB_DETAILS
-- ----------------------------
DROP TABLE IF EXISTS `QRTZ_JOB_DETAILS`;
CREATE TABLE `QRTZ_JOB_DETAILS`  (
  `sched_name` varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '调度名称',
  `job_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '任务名称',
  `job_group` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '任务组名',
  `description` varchar(250) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '相关介绍',
  `job_class_name` varchar(250) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '执行任务类名称',
  `is_durable` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '是否持久化',
  `is_nonconcurrent` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '是否并发',
  `is_update_data` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '是否更新数据',
  `requests_recovery` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '是否接受恢复执行',
  `job_data` blob NULL COMMENT '存放持久化job对象',
  PRIMARY KEY (`sched_name`, `job_name`, `job_group`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '任务详细信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of QRTZ_JOB_DETAILS
-- ----------------------------

-- ----------------------------
-- Table structure for QRTZ_LOCKS
-- ----------------------------
DROP TABLE IF EXISTS `QRTZ_LOCKS`;
CREATE TABLE `QRTZ_LOCKS`  (
  `sched_name` varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '调度名称',
  `lock_name` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '悲观锁名称',
  PRIMARY KEY (`sched_name`, `lock_name`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '存储的悲观锁信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of QRTZ_LOCKS
-- ----------------------------

-- ----------------------------
-- Table structure for QRTZ_PAUSED_TRIGGER_GRPS
-- ----------------------------
DROP TABLE IF EXISTS `QRTZ_PAUSED_TRIGGER_GRPS`;
CREATE TABLE `QRTZ_PAUSED_TRIGGER_GRPS`  (
  `sched_name` varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '调度名称',
  `trigger_group` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'qrtz_triggers表trigger_group的外键',
  PRIMARY KEY (`sched_name`, `trigger_group`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '暂停的触发器表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of QRTZ_PAUSED_TRIGGER_GRPS
-- ----------------------------

-- ----------------------------
-- Table structure for QRTZ_SCHEDULER_STATE
-- ----------------------------
DROP TABLE IF EXISTS `QRTZ_SCHEDULER_STATE`;
CREATE TABLE `QRTZ_SCHEDULER_STATE`  (
  `sched_name` varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '调度名称',
  `instance_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '实例名称',
  `last_checkin_time` bigint NOT NULL COMMENT '上次检查时间',
  `checkin_interval` bigint NOT NULL COMMENT '检查间隔时间',
  PRIMARY KEY (`sched_name`, `instance_name`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '调度器状态表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of QRTZ_SCHEDULER_STATE
-- ----------------------------

-- ----------------------------
-- Table structure for QRTZ_SIMPLE_TRIGGERS
-- ----------------------------
DROP TABLE IF EXISTS `QRTZ_SIMPLE_TRIGGERS`;
CREATE TABLE `QRTZ_SIMPLE_TRIGGERS`  (
  `sched_name` varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '调度名称',
  `trigger_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'qrtz_triggers表trigger_name的外键',
  `trigger_group` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'qrtz_triggers表trigger_group的外键',
  `repeat_count` bigint NOT NULL COMMENT '重复的次数统计',
  `repeat_interval` bigint NOT NULL COMMENT '重复的间隔时间',
  `times_triggered` bigint NOT NULL COMMENT '已经触发的次数',
  PRIMARY KEY (`sched_name`, `trigger_name`, `trigger_group`) USING BTREE,
  CONSTRAINT `QRTZ_SIMPLE_TRIGGERS_ibfk_1` FOREIGN KEY (`sched_name`, `trigger_name`, `trigger_group`) REFERENCES `QRTZ_TRIGGERS` (`sched_name`, `trigger_name`, `trigger_group`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '简单触发器的信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of QRTZ_SIMPLE_TRIGGERS
-- ----------------------------

-- ----------------------------
-- Table structure for QRTZ_SIMPROP_TRIGGERS
-- ----------------------------
DROP TABLE IF EXISTS `QRTZ_SIMPROP_TRIGGERS`;
CREATE TABLE `QRTZ_SIMPROP_TRIGGERS`  (
  `sched_name` varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '调度名称',
  `trigger_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'qrtz_triggers表trigger_name的外键',
  `trigger_group` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'qrtz_triggers表trigger_group的外键',
  `str_prop_1` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'String类型的trigger的第一个参数',
  `str_prop_2` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'String类型的trigger的第二个参数',
  `str_prop_3` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'String类型的trigger的第三个参数',
  `int_prop_1` int NULL DEFAULT NULL COMMENT 'int类型的trigger的第一个参数',
  `int_prop_2` int NULL DEFAULT NULL COMMENT 'int类型的trigger的第二个参数',
  `long_prop_1` bigint NULL DEFAULT NULL COMMENT 'long类型的trigger的第一个参数',
  `long_prop_2` bigint NULL DEFAULT NULL COMMENT 'long类型的trigger的第二个参数',
  `dec_prop_1` decimal(13, 4) NULL DEFAULT NULL COMMENT 'decimal类型的trigger的第一个参数',
  `dec_prop_2` decimal(13, 4) NULL DEFAULT NULL COMMENT 'decimal类型的trigger的第二个参数',
  `bool_prop_1` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'Boolean类型的trigger的第一个参数',
  `bool_prop_2` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'Boolean类型的trigger的第二个参数',
  PRIMARY KEY (`sched_name`, `trigger_name`, `trigger_group`) USING BTREE,
  CONSTRAINT `QRTZ_SIMPROP_TRIGGERS_ibfk_1` FOREIGN KEY (`sched_name`, `trigger_name`, `trigger_group`) REFERENCES `QRTZ_TRIGGERS` (`sched_name`, `trigger_name`, `trigger_group`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '同步机制的行锁表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of QRTZ_SIMPROP_TRIGGERS
-- ----------------------------

-- ----------------------------
-- Table structure for QRTZ_TRIGGERS
-- ----------------------------
DROP TABLE IF EXISTS `QRTZ_TRIGGERS`;
CREATE TABLE `QRTZ_TRIGGERS`  (
  `sched_name` varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '调度名称',
  `trigger_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '触发器的名字',
  `trigger_group` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '触发器所属组的名字',
  `job_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'qrtz_job_details表job_name的外键',
  `job_group` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'qrtz_job_details表job_group的外键',
  `description` varchar(250) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '相关介绍',
  `next_fire_time` bigint NULL DEFAULT NULL COMMENT '上一次触发时间（毫秒）',
  `prev_fire_time` bigint NULL DEFAULT NULL COMMENT '下一次触发时间（默认为-1表示不触发）',
  `priority` int NULL DEFAULT NULL COMMENT '优先级',
  `trigger_state` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '触发器状态',
  `trigger_type` varchar(8) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '触发器的类型',
  `start_time` bigint NOT NULL COMMENT '开始时间',
  `end_time` bigint NULL DEFAULT NULL COMMENT '结束时间',
  `calendar_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '日程表名称',
  `misfire_instr` smallint NULL DEFAULT NULL COMMENT '补偿执行的策略',
  `job_data` blob NULL COMMENT '存放持久化job对象',
  PRIMARY KEY (`sched_name`, `trigger_name`, `trigger_group`) USING BTREE,
  INDEX `sched_name`(`sched_name` ASC, `job_name` ASC, `job_group` ASC) USING BTREE,
  CONSTRAINT `QRTZ_TRIGGERS_ibfk_1` FOREIGN KEY (`sched_name`, `job_name`, `job_group`) REFERENCES `QRTZ_JOB_DETAILS` (`sched_name`, `job_name`, `job_group`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '触发器详细信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of QRTZ_TRIGGERS
-- ----------------------------

-- ----------------------------
-- Table structure for competition
-- ----------------------------
DROP TABLE IF EXISTS `competition`;
CREATE TABLE `competition`  (
  `competition_id` bigint NOT NULL AUTO_INCREMENT COMMENT '竞赛ID，主键',
  `competition_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '竞赛名称',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '竞赛描述',
  `competition_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '竞赛类型（算法设计、软件开发、创新创业等）',
  `register_start_time` datetime NOT NULL COMMENT '报名开始时间',
  `register_end_time` datetime NOT NULL COMMENT '报名结束时间',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '竞赛创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '竞赛更新时间',
  `competition_link` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '竞赛官方网站链接',
  `banner_image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '宣传图片路径',
  `announcement` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '通知公告',
  `learning_link` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '学习链接',
  `learning_image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '学习图片路径',
  `learning_description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '学习简介',
  `learning_count` int NOT NULL DEFAULT 0 COMMENT '学习人数',
  PRIMARY KEY (`competition_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 62 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of competition
-- ----------------------------
INSERT INTO `competition` VALUES (1, '全国大学生机器人大赛', '全国性机器人赛事，聚焦机器人技术研发与应用，涵盖机械结构设计、自动控制、人工智能等领域，培养大学生工程实践能力和创新精神', '工程设计与开发类', '2025-11-01 00:00:00', '2026-01-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (2, '中国高校计算机大赛', '面向高校大学生的计算机类赛事，包含程序设计、人工智能等多个赛道，提升计算机专业核心素养和创新实践能力，证书升学求职认可度高', '算法与程序设计类', '2026-02-01 00:00:00', '2026-02-28 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (3, '中国高校计算机大赛', '面向高校大学生的计算机类赛事，包含程序设计、人工智能等多个赛道，提升计算机专业核心素养和创新实践能力，证书升学求职认可度高', '算法与程序设计类', '2025-11-01 00:00:00', '2025-12-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (4, '中国高校计算机大赛', '面向高校大学生的计算机类赛事，包含程序设计、人工智能等多个赛道，提升计算机专业核心素养和创新实践能力，证书升学求职认可度高', '算法与程序设计类', '2026-05-01 00:00:00', '2026-06-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (5, '中国高校计算机大赛', '面向高校大学生的计算机类赛事，包含程序设计、人工智能等多个赛道，提升计算机专业核心素养和创新实践能力，证书升学求职认可度高', '算法与程序设计类', '2026-06-01 00:00:00', '2026-07-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (6, '中国高校计算机大赛', '面向高校大学生的计算机类赛事，包含程序设计、人工智能等多个赛道，提升计算机专业核心素养和创新实践能力，证书升学求职认可度高', '算法与程序设计类', '2026-08-01 00:00:00', '2026-08-31 00:00:00', '2026-02-05 22:00:00', '2026-03-02 15:01:13', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (7, '蓝桥杯项目实战赛', '蓝桥杯系列赛事，聚焦项目实战能力，考察编程开发、项目部署等综合应用能力，新手友好，适合编程入门者提升实战经验', '算法与程序设计类', '2025-12-01 00:00:00', '2026-03-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (8, '蓝桥杯个人赛', '蓝桥杯核心赛事，个人算法竞赛，覆盖多编程语言，考察算法逻辑与数据结构应用能力，是大学生编程能力提升的重要平台', '算法设计类', '2025-12-01 00:00:00', '2026-12-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (9, '中国大学生服务外包创新创业大赛', '企业命题类赛事，聚焦服务外包领域创新创业，结合企业实际需求开发项目，锻炼商业思维和软件开发能力，项目经历可写入简历', '软件设计与开发类', '2025-12-01 00:00:00', '2026-04-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (10, 'ACM-ICPC国际大学生程序设计竞赛', '算法\"奥林匹克\"，全球顶级程序设计竞赛，3人组队参赛，考察算法设计、代码实现与团队协作能力，顶尖企业认可度极高', '算法与程序设计类', '2026-03-01 00:00:00', '2026-04-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (11, '全国大学生电子设计竞赛', '全国性电子设计赛事，涵盖电子电路设计、嵌入式系统开发、智能控制等领域，培养电子工程实践能力和创新意识', '工程设计与开发类', '2026-03-01 00:00:00', '2026-05-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (12, '中国大学生计算机设计大赛', '包含多个子竞赛方向，涵盖软件应用开发、数字媒体设计、人工智能应用等，注重创新与实用结合，适合多专业背景学生', '软件设计与开发类', '2026-03-01 00:00:00', '2026-04-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (13, '中国机器人及人工智能大赛', '涵盖自动驾驶、无人机协同、智慧城市等场景，融合机器人技术与人工智能算法，考察系统设计和工程实现能力', '工程设计与开发类', '2026-03-01 00:00:00', '2026-06-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (14, '“泰迪杯”数据挖掘挑战赛', '聚焦数据挖掘与数据分析领域，运用算法解决实际问题，涵盖数据预处理、模型构建、结果可视化等环节，提升大数据专业技能', '学科专项与基础类', '2026-03-01 00:00:00', '2026-05-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (15, '“西门子杯”中国智能制造挑战赛', '面向智能制造领域，结合工业4.0技术，考察智能产线设计、工业软件应用、自动化控制能力，企业参与度高、就业导向明确', '工程设计与开发类', '2026-03-01 00:00:00', '2026-05-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (16, '全国大学生智能汽车竞赛', '覆盖自动控制、传感技术、嵌入式开发全流程，自主设计智能汽车完成指定任务，锻炼硬件开发和系统集成能力', '硬件设计与开发类', '2026-02-01 00:00:00', '2026-06-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (17, '全国大学生统计建模大赛', '聚焦统计建模与数据分析，运用统计理论和方法解决实际问题，培养统计思维和数据处理能力，适合统计学及相关专业学生', '学科专项与基础类', '2026-02-01 00:00:00', '2026-04-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (18, '“挑战杯”揭榜挂帅和人工智能+专项赛', '“挑战杯”系列专项赛事，聚焦人工智能领域技术创新与产业应用，鼓励攻克技术难题，推动科技成果转化', '综合创新与创业类', '2026-05-01 00:00:00', '2026-06-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (19, '国创赛产业命题赛道', '国家级创新创业赛事产业命题赛道，结合产业实际需求，引导大学生开展创新创业实践，促进产学研深度融合', '综合创新与创业类', '2026-03-01 00:00:00', '2026-06-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (20, '国创赛高教主赛道', '国创赛核心赛道，面向高校大学生的综合创新创业赛事，涵盖科技创新、社会服务等领域，含金量高，助力项目孵化', '综合创新与创业类', '2026-09-01 00:00:00', '2026-12-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (21, '中国高校智能机器人创意大赛', '聚焦智能机器人创意设计与研发，鼓励发挥想象力和创新力，设计具有实用价值或创意性的机器人作品，培养创新设计能力', '工程设计与开发类', '2026-03-01 00:00:00', '2026-05-31 00:00:00', '2026-02-05 22:00:00', '2026-03-13 11:47:59', 'http://www.robotcontest.cn/', 'http://tbdfy6a2v.hn-bkt.clouddn.com/e5143083cc324355b1fdb2c4d37009af.png?e=1773405974&token=FRu7SKb01CWzWI4eq-Q98qks1Mh4MQHiqwPditoB:fBZep1ggRERAyKcxd2hZB0ytEvM=', '关于组织参加2026年中国高校智能机器人创意大赛校内选拔赛的通知\n\n各学院（书院）、相关师生：\n\n为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。中国高校智能机器人创意大赛创办于2017年，已列入全国普通高校大学生竞赛排行榜，聚焦智能机器人领域前沿技术与实践应用，秉持“创意驱动创新，创新引领创业”宗旨，助力培养学生“创意-设计-实践”全链条创新能力。学校拟在全校范围内开展2026年中国高校智能机器人创意大赛校内选拔赛，发掘科创人才，搭建以赛促学、以赛促练平台。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\n\n一、组织机构\n\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在机电工程学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外机器人、人工智能、自动化、机械工程等相关专业、领域专家组成，独立负责参赛作品的评审工作。\n\n1. 主办单位\n\n校团委\n\n2. 承办单位\n\n机电工程学院\n\n二、参赛对象及要求\n\n凡在举办大赛全国总决赛当年6月1日以前正式注册的我校全日制在校普通本专科学生和研究生均可参加，经学校同意后即可报名组队参赛。\n\n三、参赛作品类型\n\n聚焦创新、协调、绿色、开放、共享五大发展理念，结合大赛“更好、更快、更强”主题，设置主题赛和专项赛两大类别（因本届大赛官方文件尚未完全发布，参考上届中国高校智能机器人创意大赛相关文件）（见附件4）。\n\nA组. 主题赛（创意设计类）：家用智能机器人——让生活更美好，聚焦家庭应用场景，涵盖家务劳动、娱乐陪伴、安全防护、家庭管家等方向，作品形式分为无实物组、自制实物模型组、模块化产品搭建组、生成式人工智能（AIGC）组，鼓励结合创意构想设计实用型家用智能机器人方案或模型。\n\nB组. 主题赛（创意竞技类）：挑战更快·魔方机器人，参照人类魔方竞速规则，设计制作双手臂魔方机器人，综合运用机械、电子、信息等知识，实现快速还原魔方目标，对机器人尺寸、重量、结构有明确规范，同一学校参赛作品技术方案不得雷同。\n\nC组. 主题赛（对抗竞技类）：挑战更强·智能机器人对抗赛，分为统一部件组和开放部件组，通过策略制定和程序设计，实现机器人自主对抗，涵盖轮式格斗、仿人格斗、视觉对抗等多个子赛项，采用小组循环赛与淘汰赛相结合的赛制。\n\nD组. 专项赛：包含基于ROS技术应用的机器人挑战赛、足式机器人挑战赛、VEX U智能机器人对抗赛、产教融合-舜宇“未来视界”创意赛四个子赛项，分别聚焦ROS框架应用、足式机器人开发、国际标准对抗、光电领域创新等方向，各子赛项有明确技术要求和任务设定。\n\n鼓励跨专业、跨学科、跨学院的合作项目，充分融合机械设计、编程、人工智能等多学科知识，提升作品创新性和实用性。\n\n四、参赛作品要求\n\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观，符合国家相关法律法规规定、政策导向及大赛规则要求。应为参赛团队真实研发或创意设计项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规及赛事规则的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届中国高校智能机器人创意大赛全国金奖、银奖的项目，不可重复报名。\n\n2. 参赛项目以团队形式参赛，主题赛（A组、B组）每队学生人数1-3人，主题赛（C组）及专项赛（D组）每队学生人数1-4人，每个项目指导教师原则上不超过2人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。参赛作品需按对应赛项要求提交相关材料（文字方案、模型视频、技术报告等），参赛设备需符合赛项尺寸、重量、技术规范，未经申报不得擅自改装硬件结构。其中，B组（魔方机器人）每个学校进入全国决赛的参赛作品不超过2项。\n\n五、评审要点\n\n突出实践导向和创意导向，在考察项目技术可行性、实用性的基础上，更加注重考察学生的创意构想能力、工程实践能力、创新思维及团队协作能力。具体包括项目的创意价值、技术创新意义、实践应用前景、团队协作水平和赛事规则契合度等方面，坚持宁缺毋滥的评审原则，确保评审公平公正。\n\n六、奖项设置\n\n1. 各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校中国高校智能机器人创意大赛校内选拔赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\n\n2. 校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围省级及以上比赛情况，设立“优秀组织奖”；对表现突出的指导教师，授予“优秀指导教师奖”。校级获奖作品将推荐参加省级区域赛，区域赛按成绩排序评选不高于24%的队伍晋级全国总决赛，全国总决赛设立一、二、三等奖及各类专项奖项，优秀作品可推荐至创新创业孵化平台。\n\n七、注意事项\n\n1. 院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\n\n2. 所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网（https://www.robotcontest.cn/）系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\n\n3. 参赛团队需严格遵守赛事规则，杜绝违规操作，如人为干预机器人运行、硬件改装未申报、恶意攻击对手设备等，违规将按规定扣分或取消参赛资格；AIGC组作品需规范使用国内AI工具，不得直接使用AI生成内容代替自主思考。\n\n八、竞赛日程安排\n\n1. 院级比赛阶段：2026年3月20日—2026年4月25日。各学院结合实际情况自行安排院内初赛，进行作品遴选，完成院级公示。\n\n2. 校级复赛作品报送阶段：2026年4月26日—4月30日。各学院于该段时间上午10:30—12:00、下午14:30—16:00之间将《2026年中国高校智能机器人创意大赛校内选拔赛作品汇总表》（附件1，加盖学院公章）、《2026年中国高校智能机器人创意大赛校内选拔赛作品》（附件2），各类别作品申报表（附件3，加盖学院公章）一式三份报竞赛执行委员会办公室。竞赛执行委员会办公室：机电工程学院XXX办公室。并将以上材料电子版提前报送至：robotcontest2026@126.com，过期未交，视为自动弃权。\n\n3. 校级复赛、决赛相关事宜另行通知。全国总决赛拟于2026年8-9月举办，具体时间地点以大赛官方通知为准；区域赛需在2026年7月20日前完成选拔并公布晋级名单。\n\n请各学院认真准备学校复赛作品申报工作，如有疑问请咨询竞赛组委会。\n\n联系人：XXX 0371-XXXXXXX\n\nXXX 0371-XXXXXXX\n\n校团委 机电工程学院\n\n2026年3月13日\n', 'https://www.bilibili.com/video/BV155EizsENy/?spm_id_from=333.337.search-card.all.click&vd_source=01da1f8a4719786297b94a8a1cd14f52', 'http://tbdfy6a2v.hn-bkt.clouddn.com/71e26c0fcffe499e97ddbe259408a471.png?e=1773406044&token=FRu7SKb01CWzWI4eq-Q98qks1Mh4MQHiqwPditoB:PF0j-x48fnBPhtNua9Fhkv19jX4=', '中国高校智能机器人创意大赛入门课程', 0);
INSERT INTO `competition` VALUES (22, '全国大学生数据统计与分析竞赛', '面向大学生的数据统计与分析赛事，考察数据收集、处理、分析及可视化能力，注重理论与实践结合，提升数据应用素养', '学科专项与基础类', '2026-04-01 00:00:00', '2026-06-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (23, '数据要素x大赛', '聚焦数据要素开发与应用，运用大数据技术解决行业实际问题，推动数据资源价值转化，适合大数据、人工智能相关专业学生', '学科专项与基础类', '2026-05-01 00:00:00', '2026-09-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (24, '百度之星程序设计大赛', '百度主办的程序设计竞赛，聚焦算法创新与工程实践，题目贴合企业实际应用场景，优秀参赛者有机会获得实习或就业机会', '算法与程序设计类', '2026-04-01 00:00:00', '2026-06-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (25, 'SODA上海开放数据创新应用大赛', '以上海开放数据为基础，运用数据挖掘、人工智能技术开展创新应用，推动数据驱动的城市治理和产业升级', '学科专项与基础类', '2026-05-01 00:00:00', '2026-08-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (26, '全国大学生软件创新大赛', '聚焦软件创新开发，鼓励设计开发具有创新性和实用性的软件产品，涵盖桌面、移动、物联网软件等方向，培养软件创新能力', '软件设计与开发类', '2026-10-01 00:00:00', '2026-12-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (27, '“中国软件杯”大学生软件设计大赛', '企业命题类软件设计赛事，聚焦软件产业热点技术，考察软件设计、开发与测试能力，项目经历受企业高度认可', '软件设计与开发类', '2026-04-01 00:00:00', '2026-07-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (28, '1024 AI开发者大赛', '聚焦人工智能技术研发与应用，涵盖自然语言处理、计算机视觉、机器学习等领域，鼓励探索AI技术边界', '学科专项与基础类', '2026-06-01 00:00:00', '2026-10-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (29, '睿抗机器人开发者大赛', '涵盖大数据赛道、工程竞技赛道，聚焦四足机器人、具身智能、工业数字孪生等技术，适合不同方向学生发展', '工程设计与开发类', '2026-02-01 00:00:00', '2026-07-31 00:00:00', '2026-02-05 22:00:00', '2026-03-13 13:25:50', 'https://www.raicom.com.cn/', 'http://tbdfy6a2v.hn-bkt.clouddn.com/62d51f66c4084c62845214499726b0cd.png?e=1773405450&token=FRu7SKb01CWzWI4eq-Q98qks1Mh4MQHiqwPditoB:cIGAP7i6dDrrjBkXLOXwfRId4mo=', '关于组织参加2026年睿抗机器人开发者大赛校内选拔赛的通知\n\n各学院（书院）、相关师生：\n\n为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。睿抗机器人开发者大赛（RAICOM）是工信部人才交流中心主办、入选全国高校学科竞赛排行榜的权威赛事，秉持“机器照护人”核心主题，聚焦机器人技术创新与实践应用，深化产教融合、科教融汇。学校拟在全校范围内开展2026年睿抗机器人开发者大赛校内选拔赛，助力提升学子科创能力与工程素养，发掘科创人才。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\n\n一、组织机构\n\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在机电工程学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外机器人、人工智能、信息技术等相关专业、领域专家组成，独立负责参赛作品的评审工作。\n\n1. 主办单位\n\n校团委\n\n2. 承办单位\n\n机电工程学院\n\n二、参赛对象及要求\n\n凡在举办大赛全国总决赛当年6月1日以前正式注册的我校全日制在校普通本专科学生和研究生均可参加。\n\n三、参赛作品类型\n\n聚焦创新、协调、绿色、开放、共享五大发展理念，结合大赛“场景驱动、能力分层、岗位衔接”设计逻辑，设置四个赛道（因本届大赛官方文件尚未发布，参考上届睿抗机器人开发者大赛相关文件）（见附件4）。\n\nA组. CAIR工程竞技赛道：围绕机器人实体交互、智能决策、工程实现等核心能力，涵盖半自动竞技、自动任务、机器人漏洞挖掘等赛项，结合ROS框架、定位导航、抓取控制等技术设计项目，考验实操能力与策略优化水平。\n\nB组. CAIA数字文化创意赛道：聚焦数字技术与文化创意融合，在工业设计、动漫广告、智能交互设计等领域，结合机器人技术设计兼具创意与实用性的项目，推动文化与科技协同发展。\n\nC组. CAIM工程创客赛道：围绕机器人硬件研发、结构设计、功能优化等方向，结合工程实践，设计具有创新性、实用性的机器人相关创客项目，强化动手能力与工程思维培养。\n\nD组. CAIP信息技术创新赛道：聚焦人工智能、大数据、OpenHarmony应用开发等领域，结合机器人技术，在编程技能、智能算法、软硬件协同等方面设计项目，推动信息技术与机器人产业深度融合。\n\n鼓励跨专业、跨学科、跨学院的合作项目。\n\n四、参赛作品要求\n\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观，符合国家相关法律法规规定、政策导向及大赛规则要求。应为参赛团队真实研发项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规及赛事规则的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届睿抗机器人开发者大赛全国金奖、银奖的项目，不可重复报名。\n\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过6人，每个项目指导教师原则上不超过2人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、技术应用价值等）。参赛设备需符合各赛项要求，未经申报不得擅自改装硬件结构。\n\n五、评审要点\n\n突出实践导向，在考察项目技术创新性与可行性的基础上，更加注重考察学生的工程实践能力、创新思维、团队协作能力及解决实际问题的能力。具体包括项目的技术创新意义、实践应用价值、发展前景、团队协作水平和赛事规则契合度等方面。\n\n六、奖项设置\n\n1. 各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校睿抗机器人开发者大赛校内选拔赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\n\n2. 校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围省级及以上比赛情况，设立“优秀组织奖”；对表现突出的指导教师，授予“优秀指导教师奖”。校级获奖作品将推荐参加省级选拔赛，省级一、二等奖获得者可晋级全国总决赛。\n\n七、注意事项\n\n1. 院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\n\n2. 所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\n\n3. 参赛团队需严格遵守赛事规则，杜绝违规操作，如人为干预机器人运行、硬件改装未申报、恶意攻击对手设备等，违规将按规定扣分或取消参赛资格。\n\n八、竞赛日程安排\n\n1. 院级比赛阶段：2026年3月15日—2026年4月20日。各学院结合实际情况自行安排院内初赛，进行作品遴选。\n\n2. 校级复赛作品报送阶段：2026年4月21日—4月25日。各学院于该段时间上午10:30—12:00、下午14:30—16:00之间将《2026年睿抗机器人开发者大赛校内选拔赛作品汇总表》（附件1，加盖学院公章）、《2026年睿抗机器人开发者大赛校内选拔赛作品》（附件2），各类别作品申报表（附件3，加盖学院公章）一式三份报竞赛执行委员会办公室。竞赛执行委员会办公室：机电工程学院XXX办公室。并将以上材料电子版提前报送至：ruikang2026@126.com，过期未交，视为自动弃权。\n\n3. 校级复赛、决赛相关事宜另行通知。全国总决赛拟于2026年8-10月举办，具体时间地点以大赛官方通知为准。\n\n请各学院认真准备学校复赛作品申报工作，如有疑问请咨询竞赛组委会。\n\n联系人：XXX 0371-XXXXXXX\n\nXXX 0371-XXXXXXX\n\n校团委 机电工程学院\n\n2026年3月13日\n', 'https://www.bilibili.com/video/BV1MD42157D3/?spm_id_from=333.337.search-card.all.click&vd_source=01da1f8a4719786297b94a8a1cd14f52', 'http://tbdfy6a2v.hn-bkt.clouddn.com/203cd4aef86d469dbbbc823958b5df9d.png?e=1773405667&token=FRu7SKb01CWzWI4eq-Q98qks1Mh4MQHiqwPditoB:h9FImlpiIRIOgb3Cks95y9eMb1k=', 'RAICOM睿抗机器人开发者大赛零基础入门教程', 0);
INSERT INTO `competition` VALUES (30, 'iCAN大学生创新创业大赛', '面向大学生的创新创业赛事，涵盖硬件创新、软件应用、社会服务等领域，鼓励技术创新与创业实践深度结合', '综合创新与创业类', '2026-06-01 00:00:00', '2026-08-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (31, 'iCAN大学生创新创业大赛', '面向大学生的创新创业赛事，涵盖硬件创新、软件应用、社会服务等领域，鼓励技术创新与创业实践深度结合', '综合创新与创业类', '2026-04-01 00:00:00', '2026-09-30 00:00:00', '2026-02-05 22:00:00', '2026-03-14 07:57:53', NULL, 'http://tbdfy6a2v.hn-bkt.clouddn.com/a6a1b1a63cc342638abbbddb33d9cedf.png?e=1773409019&token=FRu7SKb01CWzWI4eq-Q98qks1Mh4MQHiqwPditoB:fLiCcLDPD6eQ9RTIkJrhDAEjGf0=', '各学院、各团队、全体同学：\n为深入实施创新驱动发展战略，激发大学生创新精神与实践能力，推动产学研深度融合，第十九届 iCAN 大学生创新创业大赛（原中国 MEMS 传感器应用大赛）已启动报名。iCAN 大赛是教育部认可、连续多年入选《全国普通高校大学生竞赛分析报告》目录的国家级赛事。为做好我校参赛组织工作，现将有关事宜通知如下：\n一、大赛基本信息\n主办单位：iCAN 大学生创新创业大赛组委会\n大赛主题：自信、坚持、梦想\n参赛对象：全日制在校本科生、研究生（不限专业，鼓励跨学科组队）\n赛道设置：创新赛道、创业赛道、挑战赛道三大类\n报名时间：2025 年 4 月 1 日 —7 月 31 日\n报名方式：登录官网 https://www.g-ican.com/ 提交材料\n赛制：校内赛→区域赛→全国总决赛\n二、参赛要求\n团队 2–5 人，指导教师不超过 2 人，每人限报 1 队\n项目原创、无知识产权纠纷，已获国赛一、二等奖项目不得重复参赛\n创新赛道提交作品原型 + 说明书 + 演示视频；创业赛道提交商业计划书\n三、赛程安排\n校内选拔：各学院组织初选，推荐优秀项目参加校级评审\n区域赛：9–10 月，各赛区择优晋级全国赛\n全国总决赛：11 月，现场答辩与展示\n四、奖励与支持\n校级奖励：设一、二、三等奖，颁发证书与奖金，优先推荐省级、国家级竞赛\n全国奖项：总决赛设一、二、三等奖、优秀指导教师奖、优秀组织单位奖\n后续支持：优秀项目可获投融资对接、孵化入驻、国际赛事推荐等机会\n五、校内组织安排\n报名流程：团队在官网注册→提交材料→学院初审→学校推荐→区域赛\n材料提交：项目计划书、演示视频、团队简介、知识产权证明（如有）\n咨询对接：\n校内联系人：XXX，电话：XXXXXXX\n官方咨询：乔老师 13011247710，邮箱 contest@g-ican.com\n六、注意事项\n严格遵守大赛规则，诚信参赛，抄袭、侵权者取消资格并通报\n按时完成报名与材料提交，逾期视为自动放弃\n各学院做好宣传动员与初审推荐，确保项目质量\n请各单位积极组织，鼓励学生踊跃参赛，展现我校学子创新风采。\n校团委创新创业学院教务处2026 年 3 月 13 日', 'https://www.bilibili.com/video/BV1iy411e7RB/?spm_id_from=333.337.search-card.all.click', 'http://tbdfy6a2v.hn-bkt.clouddn.com/a662cc96aa1945f7834e6f4749fa9cbb.png?e=1773408884&token=FRu7SKb01CWzWI4eq-Q98qks1Mh4MQHiqwPditoB:vGVlpqW-Io_MdhPMPaKkHzHTYB4=', '快速入门大学生创新创业大赛', 3);
INSERT INTO `competition` VALUES (32, '河南省“豫你携手·创赢未来”青年科技人才创新创业大赛', '河南省面向青年科技人才的创新创业赛事，聚焦科技成果转化和产业升级，为本地创新创业项目提供展示和孵化平台', '综合创新与创业类', '2026-04-01 00:00:00', '2026-07-31 00:00:00', '2026-02-05 22:00:00', '2026-03-14 07:55:20', 'http://www.hncxcy.com:66/', 'http://tbdfy6a2v.hn-bkt.clouddn.com/e2a4d8c3070d4c578b7d7628fb3dbe0d.png?e=1773408223&token=FRu7SKb01CWzWI4eq-Q98qks1Mh4MQHiqwPditoB:bsVM2ggiIS44WFZKC6SXNLRnN4U=', '各学院（书院）、各科研团队、全体师生：\n为深入实施创新驱动发展战略，加快培育新质生产力，发掘培养青年科技人才，推动科技成果转化，省委组织部（省委人才办）、团省委、省科技厅联合举办河南省 “豫你携手・创赢未来” 青年科技人才创新创业大赛。为做好我校参赛组织工作，现将有关事宜通知如下：\n一、大赛基本信息\n主办单位：河南省委组织部（省委人才办）、共青团河南省委、河南省科学技术厅\n大赛主题：豫你携手・创赢未来\n参赛对象：年龄 45 周岁（含）以下的青年科技人才，以团队形式申报，团队人数不超过 5 人\n赛道设置：设科技创新、乡村振兴、数字经济、社会企业4 个专项赛道\n报名时间：2025 年 7 月 20 日前\n报名方式：登录大赛官网（http://www.hncxcy.com:66/）提交申请，所有项目须经各地市管理员审核推荐\n赛程安排：初赛复赛（7 月下旬 —8 月上旬）、省级决赛（8 月中下旬）\n二、参赛要求\n项目应符合国家法律法规与政策导向，具有创新性、可行性与落地潜力，严禁抄袭、盗用他人成果。\n参赛项目须为团队真实项目，涉及知识产权的需提供合法授权证明。\n已获国家级同类大赛金奖 / 特等奖项目不得重复参赛。\n三、奖励与支持\n资金资助：金奖 10 万元、银奖 5 万元、铜奖 1 万元，择优给予最高 15 万元一次性项目补助\n金融支持：金奖最高 500 万元、银奖 300 万元、铜奖 100 万元投资与授信支持\n政策倾斜：推荐入驻省级创新创业园区、优先申报人才计划、职称评定绿色通道、推荐参加国赛\n四、校内组织安排\n宣传动员：各学院广泛宣传，组织符合条件的师生、团队积极参赛。\n材料准备：参赛团队按要求完成线上报名，同步提交项目计划书、知识产权证明、团队简介等材料。\n咨询对接：校内咨询联系人：XXX，联系电话：XXXXXXX；大赛官方咨询：杨天雷、王长新，0371-65902329、0371-65905131\n五、注意事项\n严格遵守大赛规则，诚信参赛，违规者取消资格并通报。\n按时完成报名与材料提交，逾期视为自动放弃。\n各学院做好参赛项目的初审与推荐工作，确保项目质量。\n请各单位高度重视，积极动员，组织优秀项目参赛，展现我校青年科技人才创新风采。\n校团委科研处2026 年 3 月 13 日', 'https://www.bilibili.com/video/BV1xUheziEGM/?spm_id_from=333.337.search-card.all.click', 'http://tbdfy6a2v.hn-bkt.clouddn.com/d8f9279a63bf48e2992f7d014095b0ca.png?e=1773408208&token=FRu7SKb01CWzWI4eq-Q98qks1Mh4MQHiqwPditoB:WNMhTX-QZ1VNoQhQPrxOg8lmw2Q=', NULL, 1);
INSERT INTO `competition` VALUES (33, '数字媒体创新设计赛', '聚焦数字媒体设计与创新应用，涵盖影视动画、交互设计、游戏开发等方向，培养数字媒体创作与创新能力', '软件设计与开发类', '2026-06-01 00:00:00', '2026-08-31 00:00:00', '2026-02-05 22:00:00', '2026-03-14 07:57:50', NULL, NULL, NULL, 'https://www.bilibili.com/video/BV1B8pgekEKw/?spm_id_from=333.337.search-card.all.click&vd_source=01da1f8a4719786297b94a8a1cd14f52', 'http://tbdfy6a2v.hn-bkt.clouddn.com/158e54c1ba1949ca8c06375752f97070.png?e=1773408440&token=FRu7SKb01CWzWI4eq-Q98qks1Mh4MQHiqwPditoB:XuiAG9bRTWf3qEU5CYreB3ttpFo=', NULL, 2);
INSERT INTO `competition` VALUES (34, '数字媒体创新设计赛', '聚焦数字媒体设计与创新应用，涵盖影视动画、交互设计、游戏开发等方向，培养数字媒体创作与创新能力', '软件设计与开发类', '2026-08-01 00:00:00', '2026-10-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (35, '全国大学生数学建模大赛', '全国性数学建模赛事，3人组队参赛，运用数学模型解决实际问题，锻炼逻辑思维、建模能力和团队协作能力', '学科专项与基础类', '2026-07-01 00:00:00', '2026-09-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (36, 'X-GAME新能源汽车大数据竞赛', '聚焦新能源汽车大数据分析与应用，考察数据挖掘、机器学习在汽车行业的实践能力，推动新能源汽车产业技术创新', '学科专项与基础类', '2026-08-01 00:00:00', '2026-10-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (37, '大学生AI＋创新应用大赛', '面向大学生的AI创新应用赛事，鼓励将人工智能技术与行业场景结合，开发具有实用价值的AI应用产品，提升AI实践能力', '学科专项与基础类', '2026-09-01 00:00:00', '2026-11-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (38, '国际青年人工智能大赛', '国际性人工智能赛事，汇聚全球青年AI爱好者，涵盖算法创新、应用开发等赛道，促进国际AI技术交流与合作', '学科专项与基础类', '2026-05-01 00:00:00', '2026-08-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (39, '全国大学生大数据分析技术技能大赛', '聚焦大数据分析技术与技能，考察大数据处理、分析、可视化及应用能力，适合大数据相关专业学生提升职业技能', '学科专项与基础类', '2026-04-01 00:00:00', '2026-10-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (40, '全球校园人工智能算法精英大赛', '面向全球校园的人工智能算法赛事，考察算法设计与优化能力，聚焦AI前沿技术，优秀选手获行业认可和资源支持', '学科专项与基础类', '2026-06-01 00:00:00', '2026-11-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (41, '全国大学生数字媒体科技作品及创意竞赛', '聚焦数字媒体科技作品创作与创意展示，涵盖数字影视、互动媒体、虚拟现实等领域，培养数字媒体科技应用能力', '软件设计与开发类', '2026-07-01 00:00:00', '2026-09-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (42, '“创意 创新 创业”电子商务挑战赛', '聚焦电子商务领域创新创业，结合电商平台、直播带货、跨境电商等新模式，培养商业创新思维和电商运营能力', '综合创新与创业类', '2026-09-01 00:00:00', '2026-11-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (43, '一带一路暨金砖国家技能发展与技术创新大赛', '国际性技能与技术创新赛事，涵盖多个技术领域，促进一带一路及金砖国家青年技能交流与合作', '工程设计与开发类', '2026-05-01 00:00:00', '2026-10-31 00:00:00', '2026-02-05 22:00:00', '2026-03-14 07:57:48', NULL, NULL, NULL, 'https://www.bilibili.com/video/BV1UU3qzeEKJ/?spm_id_from=333.337.search-card.all.click&vd_source=01da1f8a4719786297b94a8a1cd14f52', 'http://tbdfy6a2v.hn-bkt.clouddn.com/9635fa4d8b3c42e89b2a62092a04b20b.png?e=1773408374&token=FRu7SKb01CWzWI4eq-Q98qks1Mh4MQHiqwPditoB:KT6Wm5HtsyAPVm96D3inUkSJ2wM=', NULL, 2);
INSERT INTO `competition` VALUES (44, '全国高校计算机能力挑战赛', '面向高校大学生的计算机能力竞赛，分组科学、新手友好，考察计算机基础知识和编程应用能力', '算法与程序设计类', '2026-03-01 00:00:00', '2026-04-30 00:00:00', '2026-02-05 22:00:00', '2026-03-13 13:25:41', NULL, 'http://tbdfy6a2v.hn-bkt.clouddn.com/03667d6fdf97426db94cde7c6feb2337.png?e=1773411938&token=FRu7SKb01CWzWI4eq-Q98qks1Mh4MQHiqwPditoB:JU00heWPloROy0ge1s4qmh8YQuc=', NULL, NULL, 'http://tbdfy6a2v.hn-bkt.clouddn.com/c7b9d79aa6864494b8dc09f45e82d2ab.png?e=1773411934&token=FRu7SKb01CWzWI4eq-Q98qks1Mh4MQHiqwPditoB:SKxLq_Jk3ov05LzmBaNGAbjbXLY=', NULL, 0);
INSERT INTO `competition` VALUES (45, 'LeetCode周赛', '每周定期举办的个人算法竞赛，试题库与国际同步，是日常算法能力训练和求职备战的核心平台', '算法与程序设计类', '2026-01-01 00:00:00', '2026-12-31 00:00:00', '2026-02-05 22:00:00', '2026-03-14 07:57:14', 'https://leetcode.cn/', 'http://tbdfy6a2v.hn-bkt.clouddn.com/06205cd41f364185a49531d80d8089fa.png?e=1773408564&token=FRu7SKb01CWzWI4eq-Q98qks1Mh4MQHiqwPditoB:s5edPBdBZPv9aL5E24GWxND-CUk=', '各学院（书院）、相关师生：\n为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家数字经济发展主战场，充分激发我校学子编程创新潜能，提升算法设计、逻辑思维与工程实践能力，培育发展新质生产力的青春力量。LeetCode 周赛是国内外极具影响力的编程算法赛事，学校拟开展 LeetCode 周赛校内选拔赛，以赛促学、以赛促练，选拔优秀编程人才。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动有关事宜通知如下：\n一、组织机构\n竞赛设立组委会，组委会办公室设在计算机与人工智能学院，负责竞赛统筹组织。竞赛执行委员会负责日常事务与技术保障，评审委员会依据竞赛规则独立负责成绩评定。\n主办单位：计算机与人工智能学院\n承办单位：校团委、信息工程学院\n二、参赛对象及要求\n全日制在校本专科学生、研究生均可参加，不限专业，鼓励跨专业组队。参赛学生需具备基础编程与算法能力，自觉遵守竞赛纪律。\n三、竞赛内容\n围绕 LeetCode 周赛模式，主要考察算法思维、数据结构、程序设计与代码实现能力，题型包含模拟、搜索、动态规划、贪心、数学、字符串处理等。\n四、参赛作品要求\n参赛代码必须为本人独立完成，严禁抄袭、作弊、代打，一经发现取消成绩并通报。\n以个人或团队形式参赛，每队不超过 3 人，指导教师不超过 2 人。\n按时提交代码、截图及相关信息，逾期视为自动放弃。\n五、评审要点\n重点考察编程能力、算法效率、代码规范性、解题思路与逻辑严谨性，参照 LeetCode 评分标准评定成绩。\n六、奖项设置\n校级比赛设一、二、三等奖，根据参赛人数比例评定。对组织工作突出的学院设立优秀组织奖，对指导有力的教师颁发优秀指导教师奖。优秀选手将推荐参与更高层次赛事及实训交流。\n七、注意事项\n各学院积极动员，保证学生参与覆盖面，提升竞赛氛围。\n严格遵守竞赛规则，诚信参赛，杜绝一切违规行为。\n按要求完成校内报名与信息登记，未按时提交材料不予参评。\n八、竞赛日程安排\n宣传报名阶段：2026 年 3 月 18 日 —3 月 25 日\n院级选拔阶段：2026 年 3 月 26 日 —4 月 2 日\n校级作品报送：2026 年 4 月 3 日 —4 月 5 日\n校级竞赛及评审：另行通知\n材料报送地点：计算机与人工智能学院办公室电子版材料发送至：leetcode2026@126.com\n联系人：XXX 联系电话：XXXXXXX\n校团委计算机与人工智能学院2026 年 3 月 13 日', 'https://www.bilibili.com/video/BV1xa411A76q/?spm_id_from=333.337.search-card.all.click&vd_source=01da1f8a4719786297b94a8a1cd14f52', 'http://tbdfy6a2v.hn-bkt.clouddn.com/052551f80f7f4400be9ffeff048a8f67.png?e=1773408167&token=FRu7SKb01CWzWI4eq-Q98qks1Mh4MQHiqwPditoB:S44MmFhttGEUgUDg_6yRUT3cRec=', '力扣习题练习', 1);
INSERT INTO `competition` VALUES (46, '牛客网赛', '每周/双周定期举办的算法竞赛，题目贴合求职面试场景，适合大学生提升编程能力和求职竞争力', '算法与程序设计类', '2026-01-01 00:00:00', '2026-12-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (47, '蓝桥杯-网络安全赛道', '蓝桥杯网络安全专项赛事，考察网络安全防护、渗透测试、漏洞挖掘等能力，适合网络安全方向学生发展', '学科专项与基础类', '2025-12-01 00:00:00', '2026-03-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (48, '全国大学生信息安全与对抗技术竞赛', '全国性信息安全赛事，涵盖信息安全对抗、攻防演练等内容，培养信息安全专业人才，提升网络安全防护能力', '学科专项与基础类', '2026-04-01 00:00:00', '2026-05-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (49, '御国杯网络安全大赛', '聚焦网络安全技术，选拔赛为个人赛，决赛为3人团队赛，考察网络安全实战能力和团队协作能力', '学科专项与基础类', '2026-04-01 00:00:00', '2026-05-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (50, '蓝桥杯-单片机/嵌入式开发', '蓝桥杯嵌入式开发专项赛事，考察单片机编程、嵌入式系统设计与开发能力，适合嵌入式开发方向学生', '硬件设计与开发类', '2025-12-01 00:00:00', '2026-03-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (51, '华为ICT大赛', '华为主办的ICT领域赛事，涵盖网络技术、云计算、大数据等方向，适合未来从事网络、运维等工作的学生', '工程设计与开发类', '2026-09-01 00:00:00', '2026-11-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (52, '中国国际大学生创新大赛(原互联网+)', '国家级顶级创新创业赛事，涵盖科技创新、文化创意、社会服务等领域，含金量高，助力创新创业项目成长', '综合创新与创业类', '2026-04-01 00:00:00', '2026-08-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (53, '“挑战杯”中国大学生创业计划竞赛（偶数年）', '“挑战杯”系列赛事，聚焦创业计划设计，鼓励大学生将创意转化为商业项目，校赛2-4月、省赛5-6月、国赛10月', '综合创新与创业类', '2026-02-01 00:00:00', '2026-10-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (54, '“挑战杯”全国大学生课外学术科技作品竞赛（奇数年）', '“挑战杯”系列赛事，聚焦课外学术科技作品展示，校赛2-4月、省赛5-6月、国赛10月，含金量高', '综合创新与创业类', '2025-02-01 00:00:00', '2025-10-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (55, '中国高校计算机大赛-团体程序设计天梯赛', '10人团体参赛，大二为主力，强调团队协作，证书保研优势显著，赛程含省赛/国赛（5月）', '算法与程序设计类', '2026-03-01 00:00:00', '2026-05-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (56, '电信和互联网行业职业技能竞赛', '3人团队赛，大二及以上可参赛，省赛10月、国赛11月，聚焦电信和互联网行业核心技能比拼', '工程设计与开发类', '2026-08-01 00:00:00', '2026-11-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (57, '科大讯飞AI开发者大赛(算法赛)', '个人赛/团队赛均可，大二及以上适合参赛，每年6-10月举办，聚焦AI算法创新与实践', '学科专项与基础类', '2026-06-01 00:00:00', '2026-10-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (58, 'Kaggle大数据竞赛', '个人赛/团队赛均可，大二及以上适合参赛，全年可参赛，全球顶级大数据竞赛，提升国际竞争力', '学科专项与基础类', '2026-01-01 00:00:00', '2026-12-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (59, '阿里云天池大赛(算法赛)', '个人赛/团队赛均可，大二及以上适合参赛，全年可参赛，国内顶级算法赛事，企业认可度高', '学科专项与基础类', '2026-01-01 00:00:00', '2026-12-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL, NULL, NULL, NULL, 0);
INSERT INTO `competition` VALUES (60, '中国国际大学生创新大赛', '国创赛即中国国际大学生创新大赛，以创新创业为导向，面向全国高校学生开展项目比拼与成果展示，提升实践创新与团队协作能力。', '算法与程序设计类', '2026-03-01 00:00:00', '2026-04-10 00:00:00', '2026-03-02 15:03:05', '2026-03-14 15:09:12', 'https://cy.ncss.cn/', 'http://tbdfy6a2v.hn-bkt.clouddn.com/d8bd70773ebe43819b995b55e90a20cf.png?e=1773405183&token=FRu7SKb01CWzWI4eq-Q98qks1Mh4MQHiqwPditoB:IOgLrMfVh4YsDZXQG65bJu7yKUA=', '      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\n\n一、组织机构\n\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\n\n1.主办单位\n\n校团委\n\n2.承办单位\n\n管理学院\n\n二、参赛对象及要求\n\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\n\n三、参赛作品类型\n\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\n\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\n\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\n\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\n\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\n\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\n\n鼓励跨专业、跨学科、跨学院的合作项目。\n\n四、参赛作品要求\n\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\n\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\n\n五、评审要点\n\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\n\n六、奖项设置\n\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\n\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\n\n七、注意事项\n\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\n\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\n\n八、竞赛日程安排\n\n1.院级比赛阶段：2025年11月24日—2026年3月8日。各学院结合实际情况自行安排院内初赛,进行作品遴选。\n\n2.校级复赛作品报送阶段：2026年3月9日—3月12日。各学院于该段时间上午10:30—12:00、下午14:30—16:00之间将《2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛作品汇总表》（附件1，加盖学院公章）、《2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛作品》（附件2），各类别作品申报表（附件3，加盖学院公章）一式三份报竞赛执行委员会办公室。竞赛执行委员会办公室：管理学院3556办公室。并将以上材料电子版提前报送至：huatgykc2025@126.com，过期未交，视为自动弃权。\n\n3.校级复赛、决赛相关事宜另行通知。\n\n请各学院认真准备学校复赛作品申报工作，如有疑问请咨询竞赛组委会。\n\n联系人：朱子博 0371-67756585\n\n郑媛媛 0371-67756390', 'https://www.bilibili.com/video/BV1yr42177C7/?spm_id_from=333.337.search-card.all.click', 'http://tbdfy6a2v.hn-bkt.clouddn.com/e8bfa749700a4b47a32daeec7990a20a.png?e=1773405302&token=FRu7SKb01CWzWI4eq-Q98qks1Mh4MQHiqwPditoB:hgu8JRgjA78ecvygYrdQ-AReir4=', '大学创新创业大赛近几年省国奖完整获奖案例计划书PPT', 5);

-- ----------------------------
-- Table structure for competition_copy1
-- ----------------------------
DROP TABLE IF EXISTS `competition_copy1`;
CREATE TABLE `competition_copy1`  (
  `competition_id` bigint NOT NULL AUTO_INCREMENT COMMENT '竞赛ID，主键',
  `competition_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '竞赛名称',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '竞赛描述',
  `competition_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '竞赛类型（算法设计、软件开发、创新创业等）',
  `register_start_time` datetime NOT NULL COMMENT '报名开始时间',
  `register_end_time` datetime NOT NULL COMMENT '报名结束时间',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '竞赛创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '竞赛更新时间',
  `competition_link` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '竞赛官方网站链接',
  `banner_image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '宣传图片路径',
  `announcement` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '通知公告',
  PRIMARY KEY (`competition_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 61 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of competition_copy1
-- ----------------------------
INSERT INTO `competition_copy1` VALUES (1, '全国大学生机器人大赛', '全国性机器人赛事，聚焦机器人技术研发与应用，涵盖机械结构设计、自动控制、人工智能等领域，培养大学生工程实践能力和创新精神', '工程设计与开发类', '2025-11-01 00:00:00', '2026-01-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (2, '中国高校计算机大赛', '面向高校大学生的计算机类赛事，包含程序设计、人工智能等多个赛道，提升计算机专业核心素养和创新实践能力，证书升学求职认可度高', '算法与程序设计类', '2026-02-01 00:00:00', '2026-02-28 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (3, '中国高校计算机大赛', '面向高校大学生的计算机类赛事，包含程序设计、人工智能等多个赛道，提升计算机专业核心素养和创新实践能力，证书升学求职认可度高', '算法与程序设计类', '2025-11-01 00:00:00', '2025-12-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (4, '中国高校计算机大赛', '面向高校大学生的计算机类赛事，包含程序设计、人工智能等多个赛道，提升计算机专业核心素养和创新实践能力，证书升学求职认可度高', '算法与程序设计类', '2026-05-01 00:00:00', '2026-06-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (5, '中国高校计算机大赛', '面向高校大学生的计算机类赛事，包含程序设计、人工智能等多个赛道，提升计算机专业核心素养和创新实践能力，证书升学求职认可度高', '算法与程序设计类', '2026-06-01 00:00:00', '2026-07-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (6, '中国高校计算机大赛', '面向高校大学生的计算机类赛事，包含程序设计、人工智能等多个赛道，提升计算机专业核心素养和创新实践能力，证书升学求职认可度高', '算法与程序设计类', '2026-08-01 00:00:00', '2026-08-31 00:00:00', '2026-02-05 22:00:00', '2026-03-02 15:01:13', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (7, '蓝桥杯项目实战赛', '蓝桥杯系列赛事，聚焦项目实战能力，考察编程开发、项目部署等综合应用能力，新手友好，适合编程入门者提升实战经验', '算法与程序设计类', '2025-12-01 00:00:00', '2026-03-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (8, '蓝桥杯个人赛', '蓝桥杯核心赛事，个人算法竞赛，覆盖多编程语言，考察算法逻辑与数据结构应用能力，是大学生编程能力提升的重要平台', '算法设计类', '2025-12-01 00:00:00', '2026-12-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (9, '中国大学生服务外包创新创业大赛', '企业命题类赛事，聚焦服务外包领域创新创业，结合企业实际需求开发项目，锻炼商业思维和软件开发能力，项目经历可写入简历', '软件设计与开发类', '2025-12-01 00:00:00', '2026-04-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (10, 'ACM-ICPC国际大学生程序设计竞赛', '算法\"奥林匹克\"，全球顶级程序设计竞赛，3人组队参赛，考察算法设计、代码实现与团队协作能力，顶尖企业认可度极高', '算法与程序设计类', '2026-03-01 00:00:00', '2026-04-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (11, '全国大学生电子设计竞赛', '全国性电子设计赛事，涵盖电子电路设计、嵌入式系统开发、智能控制等领域，培养电子工程实践能力和创新意识', '工程设计与开发类', '2026-03-01 00:00:00', '2026-05-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (12, '中国大学生计算机设计大赛', '包含多个子竞赛方向，涵盖软件应用开发、数字媒体设计、人工智能应用等，注重创新与实用结合，适合多专业背景学生', '软件设计与开发类', '2026-03-01 00:00:00', '2026-04-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (13, '中国机器人及人工智能大赛', '涵盖自动驾驶、无人机协同、智慧城市等场景，融合机器人技术与人工智能算法，考察系统设计和工程实现能力', '工程设计与开发类', '2026-03-01 00:00:00', '2026-06-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (14, '“泰迪杯”数据挖掘挑战赛', '聚焦数据挖掘与数据分析领域，运用算法解决实际问题，涵盖数据预处理、模型构建、结果可视化等环节，提升大数据专业技能', '学科专项与基础类', '2026-03-01 00:00:00', '2026-05-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (15, '“西门子杯”中国智能制造挑战赛', '面向智能制造领域，结合工业4.0技术，考察智能产线设计、工业软件应用、自动化控制能力，企业参与度高、就业导向明确', '工程设计与开发类', '2026-03-01 00:00:00', '2026-05-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (16, '全国大学生智能汽车竞赛', '覆盖自动控制、传感技术、嵌入式开发全流程，自主设计智能汽车完成指定任务，锻炼硬件开发和系统集成能力', '硬件设计与开发类', '2026-02-01 00:00:00', '2026-06-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (17, '全国大学生统计建模大赛', '聚焦统计建模与数据分析，运用统计理论和方法解决实际问题，培养统计思维和数据处理能力，适合统计学及相关专业学生', '学科专项与基础类', '2026-02-01 00:00:00', '2026-04-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (18, '“挑战杯”揭榜挂帅和人工智能+专项赛', '“挑战杯”系列专项赛事，聚焦人工智能领域技术创新与产业应用，鼓励攻克技术难题，推动科技成果转化', '综合创新与创业类', '2026-05-01 00:00:00', '2026-06-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (19, '国创赛产业命题赛道', '国家级创新创业赛事产业命题赛道，结合产业实际需求，引导大学生开展创新创业实践，促进产学研深度融合', '综合创新与创业类', '2026-03-01 00:00:00', '2026-06-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (20, '国创赛高教主赛道', '国创赛核心赛道，面向高校大学生的综合创新创业赛事，涵盖科技创新、社会服务等领域，含金量高，助力项目孵化', '综合创新与创业类', '2026-09-01 00:00:00', '2026-12-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (21, '中国高校智能机器人创意大赛', '聚焦智能机器人创意设计与研发，鼓励发挥想象力和创新力，设计具有实用价值或创意性的机器人作品，培养创新设计能力', '工程设计与开发类', '2026-03-01 00:00:00', '2026-05-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (22, '全国大学生数据统计与分析竞赛', '面向大学生的数据统计与分析赛事，考察数据收集、处理、分析及可视化能力，注重理论与实践结合，提升数据应用素养', '学科专项与基础类', '2026-04-01 00:00:00', '2026-06-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (23, '数据要素x大赛', '聚焦数据要素开发与应用，运用大数据技术解决行业实际问题，推动数据资源价值转化，适合大数据、人工智能相关专业学生', '学科专项与基础类', '2026-05-01 00:00:00', '2026-09-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (24, '百度之星程序设计大赛', '百度主办的程序设计竞赛，聚焦算法创新与工程实践，题目贴合企业实际应用场景，优秀参赛者有机会获得实习或就业机会', '算法与程序设计类', '2026-04-01 00:00:00', '2026-06-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (25, 'SODA上海开放数据创新应用大赛', '以上海开放数据为基础，运用数据挖掘、人工智能技术开展创新应用，推动数据驱动的城市治理和产业升级', '学科专项与基础类', '2026-05-01 00:00:00', '2026-08-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (26, '全国大学生软件创新大赛', '聚焦软件创新开发，鼓励设计开发具有创新性和实用性的软件产品，涵盖桌面、移动、物联网软件等方向，培养软件创新能力', '软件设计与开发类', '2026-10-01 00:00:00', '2026-12-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (27, '“中国软件杯”大学生软件设计大赛', '企业命题类软件设计赛事，聚焦软件产业热点技术，考察软件设计、开发与测试能力，项目经历受企业高度认可', '软件设计与开发类', '2026-04-01 00:00:00', '2026-07-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (28, '1024 AI开发者大赛', '聚焦人工智能技术研发与应用，涵盖自然语言处理、计算机视觉、机器学习等领域，鼓励探索AI技术边界', '学科专项与基础类', '2026-06-01 00:00:00', '2026-10-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (29, '睿抗机器人开发者大赛', '涵盖大数据赛道、工程竞技赛道，聚焦四足机器人、具身智能、工业数字孪生等技术，适合不同方向学生发展', '工程设计与开发类', '2026-02-01 00:00:00', '2026-07-31 00:00:00', '2026-02-05 22:00:00', '2026-03-03 12:32:12', 'https://www.baidu.com/?tn=68018901_16_pg', 'http://localhost:8080/profile/upload/2026/03/03/屏幕截图 2026-02-23 083856_20260303203210A011.png', '人工智能与大数据学院');
INSERT INTO `competition_copy1` VALUES (30, 'iCAN大学生创新创业大赛', '面向大学生的创新创业赛事，涵盖硬件创新、软件应用、社会服务等领域，鼓励技术创新与创业实践深度结合', '综合创新与创业类', '2026-06-01 00:00:00', '2026-08-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (31, 'iCAN大学生创新创业大赛', '面向大学生的创新创业赛事，涵盖硬件创新、软件应用、社会服务等领域，鼓励技术创新与创业实践深度结合', '综合创新与创业类', '2026-04-01 00:00:00', '2026-09-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (32, '河南省“豫你携手·创赢未来”青年科技人才创新创业大赛', '河南省面向青年科技人才的创新创业赛事，聚焦科技成果转化和产业升级，为本地创新创业项目提供展示和孵化平台', '综合创新与创业类', '2026-04-01 00:00:00', '2026-07-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (33, '数字媒体创新设计赛', '聚焦数字媒体设计与创新应用，涵盖影视动画、交互设计、游戏开发等方向，培养数字媒体创作与创新能力', '软件设计与开发类', '2026-06-01 00:00:00', '2026-08-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (34, '数字媒体创新设计赛', '聚焦数字媒体设计与创新应用，涵盖影视动画、交互设计、游戏开发等方向，培养数字媒体创作与创新能力', '软件设计与开发类', '2026-08-01 00:00:00', '2026-10-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (35, '全国大学生数学建模大赛', '全国性数学建模赛事，3人组队参赛，运用数学模型解决实际问题，锻炼逻辑思维、建模能力和团队协作能力', '学科专项与基础类', '2026-07-01 00:00:00', '2026-09-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (36, 'X-GAME新能源汽车大数据竞赛', '聚焦新能源汽车大数据分析与应用，考察数据挖掘、机器学习在汽车行业的实践能力，推动新能源汽车产业技术创新', '学科专项与基础类', '2026-08-01 00:00:00', '2026-10-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (37, '大学生AI＋创新应用大赛', '面向大学生的AI创新应用赛事，鼓励将人工智能技术与行业场景结合，开发具有实用价值的AI应用产品，提升AI实践能力', '学科专项与基础类', '2026-09-01 00:00:00', '2026-11-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (38, '国际青年人工智能大赛', '国际性人工智能赛事，汇聚全球青年AI爱好者，涵盖算法创新、应用开发等赛道，促进国际AI技术交流与合作', '学科专项与基础类', '2026-05-01 00:00:00', '2026-08-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (39, '全国大学生大数据分析技术技能大赛', '聚焦大数据分析技术与技能，考察大数据处理、分析、可视化及应用能力，适合大数据相关专业学生提升职业技能', '学科专项与基础类', '2026-04-01 00:00:00', '2026-10-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (40, '全球校园人工智能算法精英大赛', '面向全球校园的人工智能算法赛事，考察算法设计与优化能力，聚焦AI前沿技术，优秀选手获行业认可和资源支持', '学科专项与基础类', '2026-06-01 00:00:00', '2026-11-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (41, '全国大学生数字媒体科技作品及创意竞赛', '聚焦数字媒体科技作品创作与创意展示，涵盖数字影视、互动媒体、虚拟现实等领域，培养数字媒体科技应用能力', '软件设计与开发类', '2026-07-01 00:00:00', '2026-09-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (42, '“创意 创新 创业”电子商务挑战赛', '聚焦电子商务领域创新创业，结合电商平台、直播带货、跨境电商等新模式，培养商业创新思维和电商运营能力', '综合创新与创业类', '2026-09-01 00:00:00', '2026-11-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (43, '一带一路暨金砖国家技能发展与技术创新大赛', '国际性技能与技术创新赛事，涵盖多个技术领域，促进一带一路及金砖国家青年技能交流与合作', '工程设计与开发类', '2026-05-01 00:00:00', '2026-10-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (44, '全国高校计算机能力挑战赛', '面向高校大学生的计算机能力竞赛，分组科学、新手友好，考察计算机基础知识和编程应用能力', '算法与程序设计类', '2026-03-01 00:00:00', '2026-04-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (45, 'LeetCode周赛', '每周定期举办的个人算法竞赛，试题库与国际同步，是日常算法能力训练和求职备战的核心平台', '算法与程序设计类', '2026-01-01 00:00:00', '2026-12-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (46, '牛客网赛', '每周/双周定期举办的算法竞赛，题目贴合求职面试场景，适合大学生提升编程能力和求职竞争力', '算法与程序设计类', '2026-01-01 00:00:00', '2026-12-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (47, '蓝桥杯-网络安全赛道', '蓝桥杯网络安全专项赛事，考察网络安全防护、渗透测试、漏洞挖掘等能力，适合网络安全方向学生发展', '学科专项与基础类', '2025-12-01 00:00:00', '2026-03-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (48, '全国大学生信息安全与对抗技术竞赛', '全国性信息安全赛事，涵盖信息安全对抗、攻防演练等内容，培养信息安全专业人才，提升网络安全防护能力', '学科专项与基础类', '2026-04-01 00:00:00', '2026-05-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (49, '御国杯网络安全大赛', '聚焦网络安全技术，选拔赛为个人赛，决赛为3人团队赛，考察网络安全实战能力和团队协作能力', '学科专项与基础类', '2026-04-01 00:00:00', '2026-05-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (50, '蓝桥杯-单片机/嵌入式开发', '蓝桥杯嵌入式开发专项赛事，考察单片机编程、嵌入式系统设计与开发能力，适合嵌入式开发方向学生', '硬件设计与开发类', '2025-12-01 00:00:00', '2026-03-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (51, '华为ICT大赛', '华为主办的ICT领域赛事，涵盖网络技术、云计算、大数据等方向，适合未来从事网络、运维等工作的学生', '工程设计与开发类', '2026-09-01 00:00:00', '2026-11-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (52, '中国国际大学生创新大赛(原互联网+)', '国家级顶级创新创业赛事，涵盖科技创新、文化创意、社会服务等领域，含金量高，助力创新创业项目成长', '综合创新与创业类', '2026-04-01 00:00:00', '2026-08-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (53, '“挑战杯”中国大学生创业计划竞赛（偶数年）', '“挑战杯”系列赛事，聚焦创业计划设计，鼓励大学生将创意转化为商业项目，校赛2-4月、省赛5-6月、国赛10月', '综合创新与创业类', '2026-02-01 00:00:00', '2026-10-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (54, '“挑战杯”全国大学生课外学术科技作品竞赛（奇数年）', '“挑战杯”系列赛事，聚焦课外学术科技作品展示，校赛2-4月、省赛5-6月、国赛10月，含金量高', '综合创新与创业类', '2025-02-01 00:00:00', '2025-10-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (55, '中国高校计算机大赛-团体程序设计天梯赛', '10人团体参赛，大二为主力，强调团队协作，证书保研优势显著，赛程含省赛/国赛（5月）', '算法与程序设计类', '2026-03-01 00:00:00', '2026-05-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (56, '电信和互联网行业职业技能竞赛', '3人团队赛，大二及以上可参赛，省赛10月、国赛11月，聚焦电信和互联网行业核心技能比拼', '工程设计与开发类', '2026-08-01 00:00:00', '2026-11-30 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (57, '科大讯飞AI开发者大赛(算法赛)', '个人赛/团队赛均可，大二及以上适合参赛，每年6-10月举办，聚焦AI算法创新与实践', '学科专项与基础类', '2026-06-01 00:00:00', '2026-10-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (58, 'Kaggle大数据竞赛', '个人赛/团队赛均可，大二及以上适合参赛，全年可参赛，全球顶级大数据竞赛，提升国际竞争力', '学科专项与基础类', '2026-01-01 00:00:00', '2026-12-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (59, '阿里云天池大赛(算法赛)', '个人赛/团队赛均可，大二及以上适合参赛，全年可参赛，国内顶级算法赛事，企业认可度高', '学科专项与基础类', '2026-01-01 00:00:00', '2026-12-31 00:00:00', '2026-02-05 22:00:00', '2026-02-05 22:00:00', NULL, NULL, NULL);
INSERT INTO `competition_copy1` VALUES (60, '国创赛', '学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。', '算法与程序设计类', '2026-03-01 00:00:00', '2026-04-10 00:00:00', '2026-03-02 15:03:05', '2026-03-04 10:02:13', 'https://youth.haut.edu.cn/info/1034/59478.htm', 'http://localhost:8080/profile/upload/2026/03/04/微信图片_20260304180124_441_75_20260304180211A001.jpg', '各学院（书院）：\n\n      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\n\n一、组织机构\n\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\n\n1.主办单位\n\n校团委\n\n2.承办单位\n\n管理学院\n\n二、参赛对象及要求\n\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\n\n三、参赛作品类型\n\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\n\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\n\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\n\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\n\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\n\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\n\n鼓励跨专业、跨学科、跨学院的合作项目。\n\n四、参赛作品要求\n\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\n\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\n\n五、评审要点\n\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\n\n六、奖项设置\n\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\n\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\n\n七、注意事项\n\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\n\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\n\n八、竞赛日程安排\n\n1.院级比赛阶段：2025年11月24日—2026年3月8日。各学院结合实际情况自行安排院内初赛,进行作品遴选。\n\n2.校级复赛作品报送阶段：2026年3月9日—3月12日。各学院于该段时间上午10:30—12:00、下午14:30—16:00之间将《2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛作品汇总表》（附件1，加盖学院公章）、《2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛作品》（附件2），各类别作品申报表（附件3，加盖学院公章）一式三份报竞赛执行委员会办公室。竞赛执行委员会办公室：管理学院3556办公室。并将以上材料电子版提前报送至：huatgykc2025@126.com，过期未交，视为自动弃权。\n\n3.校级复赛、决赛相关事宜另行通知。\n\n请各学院认真准备学校复赛作品申报工作，如有疑问请咨询竞赛组委会。\n\n联系人：朱子博 0371-67756585\n\n郑媛媛 0371-67756390');

-- ----------------------------
-- Table structure for competition_participation
-- ----------------------------
DROP TABLE IF EXISTS `competition_participation`;
CREATE TABLE `competition_participation`  (
  `participation_id` bigint NOT NULL COMMENT '参赛ID（等于报名ID）',
  `ppt_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'PPT材料路径',
  `pdf_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'PDF材料路径',
  `submit_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
  `final_score` decimal(5, 2) NULL DEFAULT NULL COMMENT '最终得分',
  `participation_status` enum('未提交','已提交','已评分') CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '未提交',
  `files` json NULL COMMENT '其他附件文件列表',
  PRIMARY KEY (`participation_id`) USING BTREE,
  CONSTRAINT `competition_participation_ibfk_1` FOREIGN KEY (`participation_id`) REFERENCES `competition_register` (`register_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of competition_participation
-- ----------------------------
INSERT INTO `competition_participation` VALUES (32, '', 'http://tbdfy6a2v.hn-bkt.clouddn.com/c43e88b5ec7342f18103f42a9e8f9f02.pdf', '2026-03-11 16:28:32', NULL, '已提交', NULL);
INSERT INTO `competition_participation` VALUES (34, NULL, NULL, NULL, NULL, '未提交', NULL);
INSERT INTO `competition_participation` VALUES (37, '', 'http://tbdfy6a2v.hn-bkt.clouddn.com/c43e88b5ec7342f18103f42a9e8f9f02.pdf', '2026-03-10 16:29:02', NULL, '已提交', NULL);
INSERT INTO `competition_participation` VALUES (38, '', 'http://tbdfy6a2v.hn-bkt.clouddn.com/c43e88b5ec7342f18103f42a9e8f9f02.pdf', '2026-03-13 22:08:39', NULL, '已提交', NULL);
INSERT INTO `competition_participation` VALUES (40, NULL, NULL, NULL, NULL, '未提交', NULL);
INSERT INTO `competition_participation` VALUES (42, 'http://tbdfy6a2v.hn-bkt.clouddn.com/f8ee0741ed84425bbd42d6d7df6e6837.pptx', 'http://tbdfy6a2v.hn-bkt.clouddn.com/c4656f95305346858cc1240182a436be.doc|http://tbdfy6a2v.hn-bkt.clouddn.com/ab0e8f5df89a4c61ab4dfd2e5ef85a2a.zip', '2026-03-13 22:54:35', NULL, '已提交', NULL);
INSERT INTO `competition_participation` VALUES (43, '', '', '2026-03-12 00:11:57', NULL, '已提交', NULL);
INSERT INTO `competition_participation` VALUES (44, '', '', '2026-03-12 20:39:03', NULL, '已提交', NULL);
INSERT INTO `competition_participation` VALUES (45, NULL, NULL, NULL, NULL, '未提交', NULL);
INSERT INTO `competition_participation` VALUES (47, NULL, NULL, NULL, NULL, '未提交', NULL);
INSERT INTO `competition_participation` VALUES (48, 'http://tbdfy6a2v.hn-bkt.clouddn.com/672a16d5de444c7d8e7d48c81528b2fb.pdf', 'http://tbdfy6a2v.hn-bkt.clouddn.com/d0936b6a6b65470fb417f170506e7a74.doc|http://tbdfy6a2v.hn-bkt.clouddn.com/8033043e623645d3aafc59b95ad7c083.7z', '2026-03-12 21:03:03', NULL, '已提交', NULL);
INSERT INTO `competition_participation` VALUES (49, NULL, NULL, NULL, NULL, '未提交', NULL);
INSERT INTO `competition_participation` VALUES (50, NULL, NULL, NULL, NULL, '未提交', NULL);
INSERT INTO `competition_participation` VALUES (51, 'http://tbdfy6a2v.hn-bkt.clouddn.com/2a61501672084ad78fe99dd29176e9a2.pdf', 'http://tbdfy6a2v.hn-bkt.clouddn.com/74c44da5501c4915862c54fcb6f822df.docx', '2026-03-12 22:12:40', NULL, '已提交', NULL);
INSERT INTO `competition_participation` VALUES (52, NULL, NULL, NULL, NULL, '未提交', NULL);
INSERT INTO `competition_participation` VALUES (56, NULL, NULL, NULL, NULL, '未提交', NULL);
INSERT INTO `competition_participation` VALUES (57, NULL, NULL, NULL, NULL, '未提交', NULL);
INSERT INTO `competition_participation` VALUES (58, NULL, NULL, NULL, NULL, '未提交', NULL);
INSERT INTO `competition_participation` VALUES (59, NULL, NULL, NULL, NULL, '未提交', NULL);
INSERT INTO `competition_participation` VALUES (60, NULL, NULL, NULL, NULL, '未提交', NULL);
INSERT INTO `competition_participation` VALUES (63, NULL, NULL, NULL, NULL, '未提交', NULL);

-- ----------------------------
-- Table structure for competition_permissions
-- ----------------------------
DROP TABLE IF EXISTS `competition_permissions`;
CREATE TABLE `competition_permissions`  (
  `user_id` bigint NOT NULL COMMENT '用户ID，外键',
  `competition_id` bigint NOT NULL COMMENT '竞赛ID，外键',
  `permission_id` tinyint NOT NULL COMMENT '权限标识，0表示无评分权限，1表示有评分权限',
  PRIMARY KEY (`user_id`, `competition_id`) USING BTREE COMMENT '联合主键：用户ID和竞赛ID',
  INDEX `competition_id`(`competition_id` ASC) USING BTREE,
  CONSTRAINT `competition_permissions_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`user_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `competition_permissions_ibfk_2` FOREIGN KEY (`competition_id`) REFERENCES `competition` (`competition_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `competition_permissions_chk_1` CHECK (`permission_id` in (0,1))
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of competition_permissions
-- ----------------------------
INSERT INTO `competition_permissions` VALUES (104, 47, 1);
INSERT INTO `competition_permissions` VALUES (104, 60, 1);

-- ----------------------------
-- Table structure for competition_register
-- ----------------------------
DROP TABLE IF EXISTS `competition_register`;
CREATE TABLE `competition_register`  (
  `register_id` bigint NOT NULL AUTO_INCREMENT COMMENT '报名ID，主键',
  `competition_id` bigint NULL DEFAULT NULL COMMENT '关联竞赛ID，外键',
  `team_id` bigint NULL DEFAULT NULL COMMENT '关联队伍ID，外键',
  `team_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '队伍名称',
  `user_id` bigint NULL DEFAULT NULL COMMENT '报名人用户ID（sys_user表）',
  `register_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
  `team_members` json NULL COMMENT '队伍成员信息',
  `work_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '作品名称',
  `work_description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '作品详细描述',
  `teacher_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '指导老师姓名',
  `report_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '队伍报告文件路径/下载地址',
  PRIMARY KEY (`register_id`) USING BTREE,
  UNIQUE INDEX `competition_user`(`competition_id` ASC, `user_id` ASC) USING BTREE COMMENT '联合唯一约束：竞赛ID和用户ID（每个用户在一个竞赛中只能报名一次）',
  UNIQUE INDEX `competition_id`(`competition_id` ASC, `team_id` ASC, `user_id` ASC) USING BTREE COMMENT '联合唯一约束：竞赛ID和队伍ID',
  INDEX `team_id`(`team_id` ASC) USING BTREE,
  INDEX `user_id`(`user_id` ASC) USING BTREE,
  CONSTRAINT `competition_register_ibfk_1` FOREIGN KEY (`competition_id`) REFERENCES `competition` (`competition_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 64 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of competition_register
-- ----------------------------
INSERT INTO `competition_register` VALUES (32, 60, 26, 'test02', 121, '2026-03-03 23:52:15', '[{\"name\": \"小红\", \"role\": \"leader\", \"major\": \"人工智能\", \"status\": \"approved\", \"avatarUrl\": \"/dev-api/profile/avatar/2026/03/10/1a34e43f3f2f49f18dafcf70430af48e.jpg?__t=1773158087382\", \"studentNo\": \"20250003\", \"teacherName\": \"王\", \"teacherDetails\": \"[{\\\"name\\\":\\\"王\\\",\\\"gender\\\":\\\"女\\\",\\\"birthDate\\\":\\\"\\\",\\\"enrollYear\\\":\\\"\\\",\\\"phone\\\":\\\"\\\",\\\"email\\\":\\\"\\\",\\\"title\\\":\\\"教授\\\"}]\"}, {\"name\": \"王芳\", \"type\": \"invite\", \"major\": \"软件工程\", \"status\": \"approved\", \"avatarUrl\": \"/dev-api/profile/avatar/2026/03/03/dbb8861b85f642679b5ea5fc1fef5684.png?__t=1773158087382\", \"inviterId\": 121, \"studentNo\": \"20250004\", \"inviterName\": \"小红\", \"teacherName\": \"王\", \"teacherDetails\": \"[{\\\"name\\\":\\\"王\\\",\\\"gender\\\":\\\"女\\\",\\\"birthDate\\\":\\\"\\\",\\\"enrollYear\\\":\\\"\\\",\\\"phone\\\":\\\"\\\",\\\"email\\\":\\\"\\\",\\\"title\\\":\\\"教授\\\"}]\"}]', '智能AI助手项目', '这是一个基于大模型的智能助手，旨在提高大学生办公效率。', '张教授', NULL);
INSERT INTO `competition_register` VALUES (34, 29, 27, 'test03', 121, '2026-03-04 11:34:09', '[{\"name\": \"小红\", \"role\": \"leader\", \"major\": \"人工智能\", \"status\": \"approved\", \"avatarUrl\": \"/dev-api/profile/avatar/2026/03/10/1a34e43f3f2f49f18dafcf70430af48e.jpg?__t=1773198840169\", \"studentNo\": \"20250003\", \"teacherName\": \"王\", \"teacherPhone\": \"15896524865\", \"teacherDetails\": \"[{\\\"name\\\":\\\"王\\\",\\\"gender\\\":\\\"女\\\",\\\"birthDate\\\":\\\"2021-02-28T16:00:00.000Z\\\",\\\"enrollYear\\\":\\\"2021-12-31T16:00:00.000Z\\\",\\\"phone\\\":\\\"18652759549\\\",\\\"email\\\":\\\"3859657565@163.com\\\"}]\"}, {\"name\": \"王芳\", \"type\": \"apply\", \"major\": \"软件工程\", \"status\": \"approved\", \"avatarUrl\": \"/dev-api/profile/avatar/2026/03/03/dbb8861b85f642679b5ea5fc1fef5684.png?__t=1773198840169\", \"studentNo\": \"20250004\", \"teacherName\": \"王\", \"teacherPhone\": \"15896524865\", \"teacherDetails\": \"[{\\\"name\\\":\\\"王\\\",\\\"gender\\\":\\\"女\\\",\\\"birthDate\\\":\\\"2021-02-28T16:00:00.000Z\\\",\\\"enrollYear\\\":\\\"2021-12-31T16:00:00.000Z\\\",\\\"phone\\\":\\\"18652759549\\\",\\\"email\\\":\\\"3859657565@163.com\\\"}]\"}]', NULL, NULL, NULL, NULL);
INSERT INTO `competition_register` VALUES (37, 47, 31, 'test test', 106, '2026-03-10 16:24:59', '[{\"name\": \"xxx\", \"type\": \"invite\", \"major\": \"rj\", \"status\": \"pending\", \"inviterId\": 106, \"studentNo\": \"123456\", \"inviterName\": \"李明\", \"teacherName\": \"hhh\"}, {\"role\": \"leader\", \"status\": \"approved\", \"studentNo\": \"student\"}]', NULL, NULL, NULL, NULL);
INSERT INTO `competition_register` VALUES (38, 60, 32, '对对对', 106, '2026-03-10 16:43:05', '[{\"name\": \"李明\", \"role\": \"leader\", \"major\": \"计算机科学\", \"status\": \"approved\", \"studentNo\": \"student\", \"teacherName\": \"wang\", \"teacherDetails\": \"[{\\\"name\\\":\\\"wang\\\",\\\"gender\\\":\\\"女\\\",\\\"birthDate\\\":\\\"2026-02-28T16:00:00.000Z\\\",\\\"enrollYear\\\":\\\"\\\",\\\"phone\\\":\\\"123\\\",\\\"email\\\":\\\"123\\\",\\\"unit\\\":\\\"11\\\"}]\"}]', NULL, NULL, NULL, NULL);
INSERT INTO `competition_register` VALUES (40, 16, 22, 'test3', 124, '2026-03-11 12:49:59', '[{\"name\": \"小红\", \"role\": \"leader\", \"major\": \"人工智能\", \"status\": \"approved\", \"avatarUrl\": \"/dev-api/profile/avatar/2026/03/10/1a34e43f3f2f49f18dafcf70430af48e.jpg?__t=1773217723096\", \"studentNo\": \"20250003\", \"teacherName\": \"王\"}, {\"name\": \"王芳\", \"type\": \"invite\", \"major\": \"软件工程\", \"status\": \"approved\", \"avatarUrl\": \"/dev-api/profile/avatar/2026/03/03/dbb8861b85f642679b5ea5fc1fef5684.png?__t=1773217723096\", \"inviterId\": 121, \"studentNo\": \"20250004\", \"inviterName\": \"小红\", \"teacherName\": \"李\"}]', NULL, NULL, NULL, NULL);
INSERT INTO `competition_register` VALUES (42, 60, 42, 'mzq\'s team', 127, '2026-03-11 23:33:31', '[{\"name\": \"mzq\", \"role\": \"leader\", \"major\": \"111\", \"status\": \"approved\", \"studentNo\": \"mzq\", \"teacherName\": \"111\", \"teacherDetails\": \"[{\\\"name\\\":\\\"111\\\",\\\"gender\\\":\\\"男\\\",\\\"birthDate\\\":\\\"\\\",\\\"enrollYear\\\":\\\"\\\",\\\"phone\\\":\\\"18623717886\\\",\\\"email\\\":\\\"\\\",\\\"unit\\\":\\\"河南工业\\\",\\\"title\\\":\\\"123\\\",\\\"position\\\":\\\"123\\\"}]\"}]', NULL, NULL, NULL, NULL);
INSERT INTO `competition_register` VALUES (43, 47, 43, 'mzq\'s team', 127, '2026-03-12 00:11:49', '[{\"name\": \"mzq\", \"role\": \"leader\", \"major\": \"123\", \"status\": \"approved\", \"studentNo\": \"mzq\", \"teacherName\": \"123\"}]', NULL, NULL, NULL, NULL);
INSERT INTO `competition_register` VALUES (44, 60, 44, 'jzj1队', 128, '2026-03-12 20:27:00', '[{\"name\": \"用户49588114\", \"role\": \"leader\", \"status\": \"approved\", \"studentNo\": \"蒋真娇\", \"teacherName\": \"王弯弯\", \"teacherDetails\": \"[{\\\"name\\\":\\\"王弯弯\\\",\\\"gender\\\":\\\"女\\\",\\\"birthDate\\\":\\\"2025-12-31T16:00:00.000Z\\\",\\\"enrollYear\\\":\\\"\\\",\\\"phone\\\":\\\"15038298401\\\",\\\"email\\\":\\\"1529408479@qq.com\\\",\\\"unit\\\":\\\"河南工业大学\\\",\\\"title\\\":\\\"辅导员\\\",\\\"position\\\":\\\"辅导员\\\",\\\"politicalStatus\\\":\\\"中共党员\\\"}]\"}]', NULL, NULL, NULL, NULL);
INSERT INTO `competition_register` VALUES (45, 60, 45, 'wq对对对', 129, '2026-03-12 20:39:53', '[{\"name\": \"王倩\", \"type\": \"invite\", \"major\": \"数据科学与大数据技术专业\", \"status\": \"pending\", \"inviterId\": 129, \"studentNo\": \"241210200327\", \"inviterName\": \"用户68497283\", \"teacherName\": \"王弯弯，闫芮铵\"}, {\"name\": \"蒋真娇\", \"type\": \"invite\", \"major\": \"大数据\", \"status\": \"pending\", \"inviterId\": 129, \"studentNo\": \"2400000\", \"inviterName\": \"用户68497283\", \"teacherName\": \"王弯弯\"}, {\"role\": \"leader\", \"status\": \"approved\", \"studentNo\": \"wq\"}]', NULL, NULL, NULL, NULL);
INSERT INTO `competition_register` VALUES (47, 60, 47, 'wq队伍', 132, '2026-03-12 20:58:35', '[{\"name\": \"王倩\", \"role\": \"leader\", \"major\": \"大数据\", \"status\": \"approved\", \"avatarUrl\": \"/dev-api/profile/avatar/2026/03/12/ee75dc33d0124a4799ac56106f295e40.jpg?__t=1773322009679\", \"studentNo\": \"241210200327\", \"teacherName\": \"王弯弯、闫芮铵\", \"teacherDetails\": \"[{\\\"name\\\":\\\"王弯弯\\\",\\\"gender\\\":\\\"女\\\",\\\"birthDate\\\":\\\"\\\",\\\"enrollYear\\\":\\\"\\\",\\\"phone\\\":\\\"\\\",\\\"email\\\":\\\"\\\"},{\\\"name\\\":\\\"闫芮铵\\\",\\\"gender\\\":\\\"男\\\",\\\"birthDate\\\":\\\"\\\",\\\"enrollYear\\\":\\\"\\\",\\\"phone\\\":\\\"\\\",\\\"email\\\":\\\"\\\"}]\"}, {\"name\": \"蒋真娇\", \"type\": \"invite\", \"major\": \"人工智能\", \"status\": \"approved\", \"inviterId\": 132, \"studentNo\": \"241210200624\", \"inviterName\": \"王倩\", \"teacherName\": \"王弯弯、闫芮铵\", \"teacherDetails\": \"[{\\\"name\\\":\\\"王弯弯\\\",\\\"gender\\\":\\\"女\\\",\\\"birthDate\\\":\\\"\\\",\\\"enrollYear\\\":\\\"\\\",\\\"phone\\\":\\\"\\\",\\\"email\\\":\\\"\\\"},{\\\"name\\\":\\\"闫芮铵\\\",\\\"gender\\\":\\\"男\\\",\\\"birthDate\\\":\\\"\\\",\\\"enrollYear\\\":\\\"\\\",\\\"phone\\\":\\\"\\\",\\\"email\\\":\\\"\\\"}]\"}]', NULL, NULL, NULL, NULL);
INSERT INTO `competition_register` VALUES (48, 60, 47, 'wq队伍', 131, '2026-03-12 21:00:11', '[{\"name\": \"王倩\", \"role\": \"leader\", \"major\": \"大数据\", \"status\": \"approved\", \"avatarUrl\": \"/dev-api/profile/avatar/2026/03/12/ee75dc33d0124a4799ac56106f295e40.jpg?__t=1773322009679\", \"studentNo\": \"241210200327\", \"teacherName\": \"王弯弯、闫芮铵\", \"teacherDetails\": \"[{\\\"name\\\":\\\"王弯弯\\\",\\\"gender\\\":\\\"女\\\",\\\"birthDate\\\":\\\"\\\",\\\"enrollYear\\\":\\\"\\\",\\\"phone\\\":\\\"\\\",\\\"email\\\":\\\"\\\"},{\\\"name\\\":\\\"闫芮铵\\\",\\\"gender\\\":\\\"男\\\",\\\"birthDate\\\":\\\"\\\",\\\"enrollYear\\\":\\\"\\\",\\\"phone\\\":\\\"\\\",\\\"email\\\":\\\"\\\"}]\"}, {\"name\": \"蒋真娇\", \"type\": \"invite\", \"major\": \"人工智能\", \"status\": \"approved\", \"inviterId\": 132, \"studentNo\": \"241210200624\", \"inviterName\": \"王倩\", \"teacherName\": \"王弯弯、闫芮铵\", \"teacherDetails\": \"[{\\\"name\\\":\\\"王弯弯\\\",\\\"gender\\\":\\\"女\\\",\\\"birthDate\\\":\\\"\\\",\\\"enrollYear\\\":\\\"\\\",\\\"phone\\\":\\\"\\\",\\\"email\\\":\\\"\\\"},{\\\"name\\\":\\\"闫芮铵\\\",\\\"gender\\\":\\\"男\\\",\\\"birthDate\\\":\\\"\\\",\\\"enrollYear\\\":\\\"\\\",\\\"phone\\\":\\\"\\\",\\\"email\\\":\\\"\\\"}]\"}]', NULL, NULL, '王弯弯', NULL);
INSERT INTO `competition_register` VALUES (49, 60, 47, 'wq队伍', 133, '2026-03-12 21:08:31', '[{\"name\": \"王倩\", \"role\": \"leader\", \"major\": \"大数据\", \"status\": \"approved\", \"avatarUrl\": \"/dev-api/profile/avatar/2026/03/12/ee75dc33d0124a4799ac56106f295e40.jpg?__t=1773322009679\", \"studentNo\": \"241210200327\", \"teacherName\": \"王弯弯、闫芮铵\", \"teacherDetails\": \"[{\\\"name\\\":\\\"王弯弯\\\",\\\"gender\\\":\\\"女\\\",\\\"birthDate\\\":\\\"\\\",\\\"enrollYear\\\":\\\"\\\",\\\"phone\\\":\\\"\\\",\\\"email\\\":\\\"\\\"},{\\\"name\\\":\\\"闫芮铵\\\",\\\"gender\\\":\\\"男\\\",\\\"birthDate\\\":\\\"\\\",\\\"enrollYear\\\":\\\"\\\",\\\"phone\\\":\\\"\\\",\\\"email\\\":\\\"\\\"}]\"}, {\"name\": \"蒋真娇\", \"type\": \"invite\", \"major\": \"人工智能\", \"status\": \"approved\", \"inviterId\": 132, \"studentNo\": \"241210200624\", \"inviterName\": \"王倩\", \"teacherName\": \"王弯弯、闫芮铵\", \"teacherDetails\": \"[{\\\"name\\\":\\\"王弯弯\\\",\\\"gender\\\":\\\"女\\\",\\\"birthDate\\\":\\\"\\\",\\\"enrollYear\\\":\\\"\\\",\\\"phone\\\":\\\"\\\",\\\"email\\\":\\\"\\\"},{\\\"name\\\":\\\"闫芮铵\\\",\\\"gender\\\":\\\"男\\\",\\\"birthDate\\\":\\\"\\\",\\\"enrollYear\\\":\\\"\\\",\\\"phone\\\":\\\"\\\",\\\"email\\\":\\\"\\\"}]\"}]', NULL, NULL, '王弯弯', NULL);
INSERT INTO `competition_register` VALUES (50, 60, 50, 'Lmy1队', 134, '2026-03-12 21:08:45', '[{\"name\": \"李孟圜\", \"role\": \"leader\", \"major\": \"大数据\", \"status\": \"approved\", \"studentNo\": \"241210200625\", \"teacherName\": \"王弯弯\"}, {\"name\": \"蒋真娇\", \"type\": \"invite\", \"major\": \"人工智能\", \"status\": \"approved\", \"inviterId\": 134, \"studentNo\": \"241210200624\", \"inviterName\": \"李孟圜\"}]', NULL, NULL, '王弯弯', NULL);
INSERT INTO `competition_register` VALUES (51, 60, 51, 'tyf队', 136, '2026-03-12 21:56:26', '[{\"name\": \"唐依凡\", \"role\": \"leader\", \"major\": \"大数据专业\", \"status\": \"approved\", \"studentNo\": \"241210200830\", \"teacherName\": \"闫芮铵\", \"teacherDetails\": \"[{\\\"name\\\":\\\"闫芮铵\\\",\\\"gender\\\":\\\"男\\\",\\\"birthDate\\\":\\\"\\\",\\\"enrollYear\\\":\\\"\\\",\\\"phone\\\":\\\"18203696239\\\",\\\"email\\\":\\\"\\\",\\\"title\\\":\\\"讲师\\\"}]\"}, {\"name\": \"祝悦\", \"type\": \"invite\", \"major\": \"人工智能\", \"status\": \"approved\", \"inviterId\": 136, \"studentNo\": \"241210100332\", \"inviterName\": \"唐依凡\", \"teacherName\": \"闫芮铵\", \"teacherDetails\": \"[{\\\"name\\\":\\\"闫芮铵\\\",\\\"gender\\\":\\\"男\\\",\\\"birthDate\\\":\\\"\\\",\\\"enrollYear\\\":\\\"\\\",\\\"phone\\\":\\\"18203696239\\\",\\\"email\\\":\\\"\\\",\\\"title\\\":\\\"讲师\\\"}]\"}]', NULL, NULL, '王弯弯', NULL);
INSERT INTO `competition_register` VALUES (52, 60, 52, 'Lmy2队', 137, '2026-03-13 14:49:25', '[{\"name\": \"豆包\", \"role\": \"leader\", \"major\": \"大数据\", \"status\": \"approved\", \"studentNo\": \"241210200626\", \"teacherName\": \"王弯弯\"}, {\"type\": \"invite\", \"status\": \"pending\", \"inviterId\": 137, \"studentNo\": \"241210200627\", \"inviterName\": \"豆包\"}]', NULL, NULL, NULL, NULL);
INSERT INTO `competition_register` VALUES (56, 29, 56, '测试队伍12122211212', 106, '2026-03-13 19:05:23', '[{\"name\": \"李明\", \"role\": \"leader\", \"major\": \"计算机科学\", \"status\": \"approved\", \"studentNo\": \"student\", \"teacherName\": \"闫芮铵\", \"teacherDetails\": \"[{\\\"name\\\":\\\"闫芮铵\\\",\\\"gender\\\":\\\"男\\\",\\\"birthDate\\\":\\\"2026-01-31T16:00:00.000Z\\\",\\\"enrollYear\\\":\\\"\\\",\\\"phone\\\":\\\"18203696238\\\",\\\"email\\\":\\\"\\\",\\\"unit\\\":\\\"无\\\",\\\"title\\\":\\\"无\\\",\\\"position\\\":\\\"无\\\",\\\"politicalStatus\\\":\\\"共青团员\\\"}]\"}]', NULL, NULL, NULL, NULL);
INSERT INTO `competition_register` VALUES (57, 44, 57, '测试队伍45455', 106, '2026-03-14 10:02:21', '[{\"name\": \"李明\", \"role\": \"leader\", \"major\": \"计算机科学\", \"status\": \"approved\", \"studentNo\": \"student\", \"teacherName\": \"闫芮铵\", \"teacherDetails\": \"[{\\\"name\\\":\\\"闫芮铵\\\",\\\"gender\\\":\\\"男\\\",\\\"birthDate\\\":\\\"2026-02-28T16:00:00.000Z\\\",\\\"enrollYear\\\":\\\"\\\",\\\"phone\\\":\\\"18203696238\\\",\\\"email\\\":\\\"\\\",\\\"unit\\\":\\\"无\\\",\\\"title\\\":\\\"无\\\",\\\"position\\\":\\\"无\\\",\\\"politicalStatus\\\":\\\"中共党员\\\"}]\"}]', NULL, NULL, NULL, NULL);
INSERT INTO `competition_register` VALUES (58, 45, 58, '测试队伍', 106, '2026-03-14 10:04:45', '[{\"name\": \"闫芮铵\", \"type\": \"invite\", \"major\": \"大数据\", \"status\": \"pending\", \"inviterId\": 106, \"studentNo\": \"45454\", \"inviterName\": \"李明\", \"teacherName\": \"张建刚\"}, {\"role\": \"leader\", \"status\": \"approved\", \"studentNo\": \"student\"}]', NULL, NULL, NULL, NULL);
INSERT INTO `competition_register` VALUES (59, 45, 59, '力扣刷题', 138, '2026-03-14 19:29:22', '[{\"name\": \"用户27607174\", \"role\": \"leader\", \"status\": \"approved\", \"studentNo\": \"stu0314\", \"teacherName\": \"www\", \"teacherDetails\": \"[{\\\"name\\\":\\\"www\\\",\\\"gender\\\":\\\"女\\\",\\\"birthDate\\\":\\\"2026-01-31T16:00:00.000Z\\\",\\\"enrollYear\\\":\\\"\\\",\\\"phone\\\":\\\"12435627278\\\",\\\"email\\\":\\\"studen@example.com\\\",\\\"unit\\\":\\\"河南工业大学\\\",\\\"title\\\":\\\"教师\\\",\\\"position\\\":\\\"1\\\",\\\"politicalStatus\\\":\\\"中共党员\\\"}]\"}]', NULL, NULL, NULL, NULL);
INSERT INTO `competition_register` VALUES (60, 60, 60, '11', 138, '2026-03-14 21:25:46', '[{\"name\": \"1111\", \"type\": \"invite\", \"major\": \"11\", \"status\": \"pending\", \"inviterId\": 138, \"studentNo\": \"11\", \"inviterName\": \"用户27607174\", \"teacherName\": \"11\"}, {\"role\": \"leader\", \"status\": \"approved\", \"studentNo\": \"stu0314\"}]', NULL, NULL, NULL, NULL);
INSERT INTO `competition_register` VALUES (63, 29, 63, '999', 132, '2026-03-15 11:50:09', '[{\"name\": \"王倩\", \"role\": \"leader\", \"major\": \"大数据\", \"status\": \"approved\", \"avatarUrl\": \"/dev-api/profile/avatar/2026/03/12/ee75dc33d0124a4799ac56106f295e40.jpg?__t=1773546610104\", \"studentNo\": \"241210200327\", \"teacherName\": \"\"}]', NULL, NULL, NULL, NULL);

-- ----------------------------
-- Table structure for competition_score
-- ----------------------------
DROP TABLE IF EXISTS `competition_score`;
CREATE TABLE `competition_score`  (
  `score_id` bigint NOT NULL AUTO_INCREMENT COMMENT '评分ID，主键',
  `participation_id` bigint NULL DEFAULT NULL COMMENT '参赛ID，外键',
  `reviewer_id` bigint NULL DEFAULT NULL COMMENT '评审人ID，外键',
  `reviewer_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '评审人姓名',
  `score` decimal(5, 2) NULL DEFAULT NULL COMMENT '得分',
  `comment` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '评语',
  `score_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评分时间',
  PRIMARY KEY (`score_id`) USING BTREE,
  INDEX `participation_id`(`participation_id` ASC) USING BTREE,
  INDEX `reviewer_id`(`reviewer_id` ASC) USING BTREE,
  CONSTRAINT `competition_score_ibfk_1` FOREIGN KEY (`participation_id`) REFERENCES `competition_participation` (`participation_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `competition_score_ibfk_2` FOREIGN KEY (`reviewer_id`) REFERENCES `sys_user` (`user_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 31 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of competition_score
-- ----------------------------
INSERT INTO `competition_score` VALUES (19, 42, 104, 'teacher', 11.00, '资料详实，', '2026-03-11 23:41:34');
INSERT INTO `competition_score` VALUES (20, 32, 104, 'teacher', 100.00, '逻辑清晰，逻辑清晰，逻辑清晰，逻辑清晰，逻辑清晰，逻辑清晰，', '2026-03-12 12:41:28');
INSERT INTO `competition_score` VALUES (21, 38, 104, 'teacher', 0.00, '缺少关键数据，', '2026-03-11 23:54:16');
INSERT INTO `competition_score` VALUES (22, 37, 104, 'teacher', 100.00, '', '2026-03-12 00:21:04');
INSERT INTO `competition_score` VALUES (23, 32, 105, '专家王', 85.00, '整体架构完整，但细节还需打磨。', '2026-03-12 14:00:00');
INSERT INTO `competition_score` VALUES (24, 32, 106, '李教授', 90.50, '创新点突出，具有很高的实用价值。', '2026-03-12 15:30:00');
INSERT INTO `competition_score` VALUES (25, 38, 105, '专家王', 78.00, '方案可行，建议增加实验数据支撑。', '2026-03-12 14:15:00');
INSERT INTO `competition_score` VALUES (26, 38, 106, '李教授', 82.00, '核心算法表述清晰。', '2026-03-12 15:45:00');
INSERT INTO `competition_score` VALUES (27, 42, 105, '专家王', 95.00, '非常优秀的参赛作品，准备充分。', '2026-03-12 14:30:00');
INSERT INTO `competition_score` VALUES (28, 42, 106, '李教授', 92.00, '报告逻辑严密，现场表现优秀。', '2026-03-12 16:00:00');
INSERT INTO `competition_score` VALUES (29, 37, 105, '专家王', 65.00, '基础工作尚可，但深度不足。', '2026-03-12 14:45:00');
INSERT INTO `competition_score` VALUES (30, 37, 106, '李教授', 70.00, '需要进一步调研市场需求。', '2026-03-12 16:15:00');

-- ----------------------------
-- Table structure for competition_score2
-- ----------------------------
DROP TABLE IF EXISTS `competition_score2`;
CREATE TABLE `competition_score2`  (
  `score_id` bigint NOT NULL AUTO_INCREMENT COMMENT '评分ID',
  `register_id` bigint NOT NULL COMMENT '对应报名ID (关联competition_register)',
  `judge_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '评审老师姓名',
  `score` decimal(5, 2) NULL DEFAULT 0.00 COMMENT '评分',
  `comment` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '评审评语',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评分时间',
  PRIMARY KEY (`score_id`) USING BTREE,
  INDEX `idx_register_id`(`register_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '赛事评审得分表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of competition_score2
-- ----------------------------
INSERT INTO `competition_score2` VALUES (1, 32, '王老师', 92.00, '项目构思新颖，技术栈选型合理。', '2026-03-12 12:00:50');
INSERT INTO `competition_score2` VALUES (2, 32, '李专家', 88.50, '实用性很强，但UI界面还有优化空间。', '2026-03-12 12:00:50');

-- ----------------------------
-- Table structure for competition_works
-- ----------------------------
DROP TABLE IF EXISTS `competition_works`;
CREATE TABLE `competition_works`  (
  `work_id` bigint NOT NULL AUTO_INCREMENT COMMENT '作品ID',
  `participation_id` bigint NOT NULL COMMENT '参赛报名ID',
  `file_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '原始文件名',
  `file_path` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '文件存储路径(URL)',
  `file_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '文件类型',
  `file_size` bigint NULL DEFAULT 0 COMMENT '文件大小',
  `oss_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'qiniu' COMMENT '存储类型',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`work_id`) USING BTREE,
  INDEX `idx_participation`(`participation_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 63 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '竞赛作品表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of competition_works
-- ----------------------------
INSERT INTO `competition_works` VALUES (5, 31, 'test.pdf', 'http://tbdfy6a2v.hn-bkt.clouddn.com/c43e88b5ec7342f18103f42a9e8f9f02.pdf', 'ppt', 0, 'qiniu', '2026-03-08 00:01:19');
INSERT INTO `competition_works` VALUES (6, 31, 'test.pdf', 'http://tbdfy6a2v.hn-bkt.clouddn.com/c43e88b5ec7342f18103f42a9e8f9f02.pdf', 'pdf', 0, 'qiniu', '2026-03-08 00:01:19');
INSERT INTO `competition_works` VALUES (7, 31, 'test.pdf', 'http://tbdfy6a2v.hn-bkt.clouddn.com/c43e88b5ec7342f18103f42a9e8f9f02.pdf', 'zip', 0, 'qiniu', '2026-03-08 00:01:19');
INSERT INTO `competition_works` VALUES (8, 37, 'test.pdf', 'http://tbdfy6a2v.hn-bkt.clouddn.com/59b3735010e4464786799b15b95a3660.pdf', 'pdf', 0, 'qiniu', '2026-03-10 16:29:02');
INSERT INTO `competition_works` VALUES (36, 32, 'test.pdf', 'http://tbdfy6a2v.hn-bkt.clouddn.com/c43e88b5ec7342f18103f42a9e8f9f02.pdf', 'pdf', 0, 'qiniu', '2026-03-11 16:28:32');
INSERT INTO `competition_works` VALUES (39, 41, 'test.pdf', 'http://tbdfy6a2v.hn-bkt.clouddn.com/66bd8f8da0ac41999fa36ac58c7895c0.pdf', 'pdf', 0, 'qiniu', '2026-03-11 23:25:02');
INSERT INTO `competition_works` VALUES (44, 48, '672a16d5de444c7d8e7d48c81528b2fb.pdf', 'http://tbdfy6a2v.hn-bkt.clouddn.com/672a16d5de444c7d8e7d48c81528b2fb.pdf', 'ppt', 0, 'qiniu', '2026-03-12 21:03:03');
INSERT INTO `competition_works` VALUES (45, 48, 'd0936b6a6b65470fb417f170506e7a74.doc', 'http://tbdfy6a2v.hn-bkt.clouddn.com/d0936b6a6b65470fb417f170506e7a74.doc', 'pdf', 0, 'qiniu', '2026-03-12 21:03:03');
INSERT INTO `competition_works` VALUES (46, 48, '8033043e623645d3aafc59b95ad7c083.7z', 'http://tbdfy6a2v.hn-bkt.clouddn.com/8033043e623645d3aafc59b95ad7c083.7z', 'zip', 0, 'qiniu', '2026-03-12 21:03:03');
INSERT INTO `competition_works` VALUES (47, 51, '积分表打印.pdf', 'http://tbdfy6a2v.hn-bkt.clouddn.com/2a61501672084ad78fe99dd29176e9a2.pdf', 'ppt', 0, 'qiniu', '2026-03-12 22:12:40');
INSERT INTO `competition_works` VALUES (48, 51, '2024年“挑战杯”中国大学生创业计划竞赛章程.docx', 'http://tbdfy6a2v.hn-bkt.clouddn.com/74c44da5501c4915862c54fcb6f822df.docx', 'pdf', 0, 'qiniu', '2026-03-12 22:12:41');
INSERT INTO `competition_works` VALUES (56, 38, 'test.pdf', 'http://tbdfy6a2v.hn-bkt.clouddn.com/c43e88b5ec7342f18103f42a9e8f9f02.pdf', 'pdf', 0, 'qiniu', '2026-03-13 22:08:39');
INSERT INTO `competition_works` VALUES (60, 42, 'C语言文件操作实践与拓展.pptx', 'http://tbdfy6a2v.hn-bkt.clouddn.com/f8ee0741ed84425bbd42d6d7df6e6837.pptx', 'ppt', 0, 'qiniu', '2026-03-13 22:54:35');
INSERT INTO `competition_works` VALUES (61, 42, '附件2：河南工业大学本科生科研训练（科教融汇）项目申报书 (1).doc', 'http://tbdfy6a2v.hn-bkt.clouddn.com/c4656f95305346858cc1240182a436be.doc', 'pdf', 0, 'qiniu', '2026-03-13 22:54:35');
INSERT INTO `competition_works` VALUES (62, 42, '图库 (2).zip', 'http://tbdfy6a2v.hn-bkt.clouddn.com/ab0e8f5df89a4c61ab4dfd2e5ef85a2a.zip', 'zip', 0, 'qiniu', '2026-03-13 22:54:35');

-- ----------------------------
-- Table structure for gen_table
-- ----------------------------
DROP TABLE IF EXISTS `gen_table`;
CREATE TABLE `gen_table`  (
  `table_id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `table_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '表名称',
  `table_comment` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '表描述',
  `sub_table_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '关联子表的表名',
  `sub_table_fk_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '子表关联的外键名',
  `class_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '实体类名称',
  `tpl_category` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'crud' COMMENT '使用的模板（crud单表操作 tree树表操作）',
  `tpl_web_type` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '前端模板类型（element-ui模版 element-plus模版）',
  `package_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '生成包路径',
  `module_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '生成模块名',
  `business_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '生成业务名',
  `function_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '生成功能名',
  `function_author` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '生成功能作者',
  `gen_type` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '0' COMMENT '生成代码方式（0zip压缩包 1自定义路径）',
  `gen_path` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '/' COMMENT '生成路径（不填默认项目路径）',
  `options` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '其它生成选项',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`table_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '代码生成业务表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of gen_table
-- ----------------------------

-- ----------------------------
-- Table structure for gen_table_column
-- ----------------------------
DROP TABLE IF EXISTS `gen_table_column`;
CREATE TABLE `gen_table_column`  (
  `column_id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `table_id` bigint NULL DEFAULT NULL COMMENT '归属表编号',
  `column_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '列名称',
  `column_comment` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '列描述',
  `column_type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '列类型',
  `java_type` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'JAVA类型',
  `java_field` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'JAVA字段名',
  `is_pk` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '是否主键（1是）',
  `is_increment` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '是否自增（1是）',
  `is_required` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '是否必填（1是）',
  `is_insert` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '是否为插入字段（1是）',
  `is_edit` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '是否编辑字段（1是）',
  `is_list` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '是否列表字段（1是）',
  `is_query` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '是否查询字段（1是）',
  `query_type` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'EQ' COMMENT '查询方式（等于、不等于、大于、小于、范围）',
  `html_type` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '显示类型（文本框、文本域、下拉框、复选框、单选框、日期控件）',
  `dict_type` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '字典类型',
  `sort` int NULL DEFAULT NULL COMMENT '排序',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`column_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '代码生成业务表字段' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of gen_table_column
-- ----------------------------

-- ----------------------------
-- Table structure for mock_exam_paper
-- ----------------------------
DROP TABLE IF EXISTS `mock_exam_paper`;
CREATE TABLE `mock_exam_paper`  (
  `paper_id` bigint NOT NULL AUTO_INCREMENT COMMENT '试卷ID',
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '标题',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '描述',
  `category_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '分类编码',
  `category_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '分类名称',
  `duration` int NOT NULL COMMENT '考试时长（分钟）',
  `total_score` int NULL DEFAULT 100 COMMENT '总分',
  `level` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '难度：easy/medium/hard',
  `attend_count` int NULL DEFAULT 0 COMMENT '参与人数',
  `enabled` tinyint(1) NULL DEFAULT 1 COMMENT '是否启用：1 启用 0 禁用',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`paper_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '模拟试卷' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of mock_exam_paper
-- ----------------------------
INSERT INTO `mock_exam_paper` VALUES (1, 'Java 与算法基础模拟卷', '涵盖 Java 基础、数据结构与网络基础的综合模拟试卷', 'programming', '编程开发', 60, 40, 'easy', 0, 1, '2026-03-05 22:36:30', '2026-03-05 22:36:30');
INSERT INTO `mock_exam_paper` VALUES (2, '试卷2', '试卷2', '', '计算机基础', 60, 100, 'easy', NULL, 1, '2026-03-06 01:31:03', '2026-03-06 01:31:03');

-- ----------------------------
-- Table structure for mock_exam_paper_question
-- ----------------------------
DROP TABLE IF EXISTS `mock_exam_paper_question`;
CREATE TABLE `mock_exam_paper_question`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `paper_id` bigint NOT NULL COMMENT '试卷ID',
  `question_id` bigint NOT NULL COMMENT '题目ID',
  `sort_order` int NULL DEFAULT 0 COMMENT '排序',
  `score` int NULL DEFAULT NULL COMMENT '在试卷中的分值(为空用题目默认分值)',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_paper`(`paper_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 113 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '模拟试卷-题目关联' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of mock_exam_paper_question
-- ----------------------------
INSERT INTO `mock_exam_paper_question` VALUES (1, 1, 1, 1, 5);
INSERT INTO `mock_exam_paper_question` VALUES (2, 1, 2, 2, 5);
INSERT INTO `mock_exam_paper_question` VALUES (3, 1, 3, 3, 10);
INSERT INTO `mock_exam_paper_question` VALUES (4, 1, 4, 4, 10);
INSERT INTO `mock_exam_paper_question` VALUES (5, 1, 5, 5, 10);
INSERT INTO `mock_exam_paper_question` VALUES (110, 2, 50, 1, 10);
INSERT INTO `mock_exam_paper_question` VALUES (111, 2, 71, 2, 10);
INSERT INTO `mock_exam_paper_question` VALUES (112, 2, 70, 3, 10);

-- ----------------------------
-- Table structure for mock_exam_question
-- ----------------------------
DROP TABLE IF EXISTS `mock_exam_question`;
CREATE TABLE `mock_exam_question`  (
  `question_id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `type` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '题目类型：judge/single/multiple',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '题目内容',
  `option_a` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '选项A',
  `option_b` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '选项B',
  `option_c` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '选项C',
  `option_d` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '选项D',
  `correct_answer` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '正确答案：T/F 或 A/B/C/D 或 A,B,C',
  `score` int NULL DEFAULT 0 COMMENT '分值',
  `category` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '分类（编程、数据库等）',
  `difficulty` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '难度：easy/medium/hard',
  `enabled` tinyint(1) NULL DEFAULT 1 COMMENT '是否启用：1-启用，0-禁用',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`question_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 97 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '模拟考试题库' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of mock_exam_question
-- ----------------------------
INSERT INTO `mock_exam_question` VALUES (1, 'judge', 'Java 中 String 是不可变对象。', NULL, NULL, NULL, NULL, 'T', 5, 'programming', 'easy', 1, '2026-03-05 22:36:17', '2026-03-05 22:36:17');
INSERT INTO `mock_exam_question` VALUES (2, 'judge', '二分查找适用于有序序列。', NULL, NULL, NULL, NULL, 'T', 5, 'ds_algo', 'easy', 1, '2026-03-05 22:36:17', '2026-03-05 22:36:17');
INSERT INTO `mock_exam_question` VALUES (3, 'single', '以下哪一项不是 Java 的基本数据类型？', 'int', 'float', 'String', 'boolean', 'C', 10, 'programming', 'easy', 1, '2026-03-05 22:36:17', '2026-03-05 22:36:17');
INSERT INTO `mock_exam_question` VALUES (4, 'single', '在计算机网络中，可靠的传输层协议是：', 'UDP', 'TCP', 'IP', 'HTTP', 'B', 10, 'network', 'medium', 1, '2026-03-05 22:36:17', '2026-03-05 22:36:17');
INSERT INTO `mock_exam_question` VALUES (5, 'multiple', '下列哪些是典型的线性数据结构？', '栈', '队列', '树', '图', 'A,B', 10, 'ds_algo', 'medium', 1, '2026-03-05 22:36:17', '2026-03-05 22:36:17');
INSERT INTO `mock_exam_question` VALUES (6, 'judge', 'Java 中 String 是不可变对象。', NULL, NULL, NULL, NULL, 'T', 5, '编程开发', 'easy', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (7, 'judge', 'Java 中数组一旦创建长度不可改变。', NULL, NULL, NULL, NULL, 'T', 5, '编程开发', 'easy', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (8, 'judge', '在 Java 中，== 比较的是对象内容。', NULL, NULL, NULL, NULL, 'F', 5, '编程开发', 'easy', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (9, 'judge', '在 Java 中，接口可以多继承。', NULL, NULL, NULL, NULL, 'T', 5, '编程开发', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (10, 'judge', 'JVM 的堆内存主要用于存放对象实例。', NULL, NULL, NULL, NULL, 'T', 5, '编程开发', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (11, 'judge', '在 Java 中，基本数据类型都可以为 null。', NULL, NULL, NULL, NULL, 'F', 5, '编程开发', 'easy', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (12, 'judge', 'HashMap 在并发环境下是线程安全的。', NULL, NULL, NULL, NULL, 'F', 5, '编程开发', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (13, 'judge', 'Java 中的 finally 块一定会执行。', NULL, NULL, NULL, NULL, 'F', 5, '编程开发', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (14, 'judge', '在 Java 中，volatile 关键字可以禁止指令重排。', NULL, NULL, NULL, NULL, 'T', 5, '编程开发', 'hard', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (15, 'judge', 'Java 中的线程是由操作系统内核直接调度的。', NULL, NULL, NULL, NULL, 'T', 5, '编程开发', 'hard', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (16, 'judge', '栈是一种先进后出（FILO）的数据结构。', NULL, NULL, NULL, NULL, 'T', 5, '数据结构', 'easy', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (17, 'judge', '队列是一种先进后出（FILO）的数据结构。', NULL, NULL, NULL, NULL, 'F', 5, '数据结构', 'easy', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (18, 'judge', '二分查找适用于有序序列。', NULL, NULL, NULL, NULL, 'T', 5, '数据结构', 'easy', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (19, 'judge', '哈希表查找的平均时间复杂度接近 O(1)。', NULL, NULL, NULL, NULL, 'T', 5, '数据结构', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (20, 'judge', '快速排序在最坏情况下时间复杂度为 O(n^2)。', NULL, NULL, NULL, NULL, 'T', 5, '数据结构', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (21, 'judge', '冒泡排序的时间复杂度优于归并排序。', NULL, NULL, NULL, NULL, 'F', 5, '数据结构', 'easy', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (22, 'judge', '平衡二叉搜索树的高度为 O(log n)。', NULL, NULL, NULL, NULL, 'T', 5, '数据结构', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (23, 'judge', '拓扑排序算法适用于有向无环图。', NULL, NULL, NULL, NULL, 'T', 5, '数据结构', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (24, 'judge', 'Dijkstra 算法可以处理带负权边的最短路径问题。', NULL, NULL, NULL, NULL, 'F', 5, '数据结构', 'hard', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (25, 'judge', 'KMP 算法用于解决字符串匹配问题。', NULL, NULL, NULL, NULL, 'T', 5, '数据结构', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (26, 'judge', 'TCP 是面向连接的传输层协议。', NULL, NULL, NULL, NULL, 'T', 5, '计算机网络', 'easy', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (27, 'judge', 'UDP 提供可靠的数据传输服务。', NULL, NULL, NULL, NULL, 'F', 5, '计算机网络', 'easy', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (28, 'judge', 'HTTP 协议默认使用 80 端口。', NULL, NULL, NULL, NULL, 'T', 5, '计算机网络', 'easy', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (29, 'judge', 'HTTPS 在传输层之上增加了 TLS/SSL 安全层。', NULL, NULL, NULL, NULL, 'T', 5, '计算机网络', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (30, 'judge', '三次握手的主要目的之一是防止已失效的连接请求报文被服务端误接收。', NULL, NULL, NULL, NULL, 'T', 5, '计算机网络', 'hard', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (31, 'judge', '在 IPv4 中，地址长度为 64 位。', NULL, NULL, NULL, NULL, 'F', 5, '计算机网络', 'easy', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (32, 'judge', '路由器工作在数据链路层。', NULL, NULL, NULL, NULL, 'F', 5, '计算机网络', 'easy', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (33, 'judge', 'DNS 用于实现域名到 IP 地址的解析。', NULL, NULL, NULL, NULL, 'T', 5, '计算机网络', 'easy', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (34, 'judge', 'CDN 的主要作用是降低服务器 CPU 使用率。', NULL, NULL, NULL, NULL, 'F', 5, '计算机网络', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (35, 'judge', 'WebSocket 是在单个 TCP 连接上进行全双工通信的协议。', NULL, NULL, NULL, NULL, 'T', 5, '计算机网络', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (36, 'judge', '进程是资源分配的基本单位。', NULL, NULL, NULL, NULL, 'T', 5, '操作系统', 'easy', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (37, 'judge', '线程是 CPU 调度的基本单位。', NULL, NULL, NULL, NULL, 'T', 5, '操作系统', 'easy', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (38, 'judge', '死锁产生的必要条件之一是循环等待。', NULL, NULL, NULL, NULL, 'T', 5, '操作系统', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (39, 'judge', '分页存储管理可以有效解决外部碎片问题。', NULL, NULL, NULL, NULL, 'T', 5, '操作系统', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (40, 'judge', 'Linux 中的一切皆文件。', NULL, NULL, NULL, NULL, 'T', 5, '操作系统', 'easy', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (41, 'judge', '在数据库中，事务的四大特性被称为 ACID。', NULL, NULL, NULL, NULL, 'T', 5, '数据库', 'easy', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (42, 'judge', '数据库的可串行化调度一定是正确调度。', NULL, NULL, NULL, NULL, 'T', 5, '数据库', 'hard', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (43, 'judge', '在关系数据库中，主键允许重复但不允许为空。', NULL, NULL, NULL, NULL, 'F', 5, '数据库', 'easy', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (44, 'judge', 'B+ 树常被用作数据库索引的数据结构。', NULL, NULL, NULL, NULL, 'T', 5, '数据库', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (45, 'judge', 'SQL 语言中，DELETE 语句用于删除表结构。', NULL, NULL, NULL, NULL, 'F', 5, '数据库', 'easy', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (46, 'single', '以下哪一项不是 Java 的基本数据类型？', 'int', 'float', 'String', 'boolean', 'C', 10, '编程开发', 'easy', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (47, 'single', '在 Java 中，用于表示单精度浮点数的关键字是：', 'double', 'float', 'long', 'short', 'B', 10, '编程开发', 'easy', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (48, 'single', '下列哪个关键字用于定义类的继承？', 'extends', 'implements', 'import', 'instanceof', 'A', 10, '编程开发', 'easy', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (49, 'single', '下列哪个集合是线程安全的？', 'ArrayList', 'HashMap', 'Vector', 'HashSet', 'C', 10, '编程开发', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (50, 'single', '关于 Java 中的异常处理，说法正确的是：', 'try 只能和 finally 搭配使用', 'catch 可以单独出现', 'finally 块在某些情况下可能不执行', '一个 try 语句只能有一个 catch', 'C', 10, '编程开发', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (51, 'single', '下面哪个包中包含集合框架的主要接口和类？', 'java.io', 'java.util', 'java.net', 'java.lang', 'B', 10, '编程开发', 'easy', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (52, 'single', '关于 Java 中的垃圾回收机制，以下哪项描述是正确的？', '程序员需要手动释放内存', '垃圾回收器只能回收栈内存', '垃圾回收器主要用于回收堆内存中不再使用的对象', '垃圾回收器会立即回收所有未引用对象', 'C', 10, '编程开发', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (53, 'single', '下列哪个关键字可以用来防止方法被子类重写？', 'static', 'final', 'abstract', 'private', 'B', 10, '编程开发', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (54, 'single', '关于 Java 中的接口，说法错误的是：', '接口中可以包含常量定义', '接口中可以包含抽象方法', '接口中可以包含静态方法', '接口中可以直接定义实例字段', 'D', 10, '编程开发', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (55, 'single', '在 Java 中，关于 HashMap 的 key，以下说法正确的是：', '可以为 null，且只能有一个 null key', '不可以为 null', '可以有多个 null key', '必须实现 Comparable 接口', 'A', 10, '编程开发', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (56, 'single', '在有序数组中查找一个元素，平均时间复杂度最优的算法是：', '顺序查找', '二分查找', '哈希查找', '插值查找', 'B', 10, '数据结构', 'easy', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (57, 'single', '下面哪种数据结构最适合用来实现递归调用过程？', '队列', '栈', '链表', '哈希表', 'B', 10, '数据结构', 'easy', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (58, 'single', '快速排序在平均情况下的时间复杂度为：', 'O(n)', 'O(n log n)', 'O(n^2)', 'O(log n)', 'B', 10, '数据结构', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (59, 'single', '在图的遍历中，适合用队列实现的是：', '深度优先搜索', '广度优先搜索', '二分查找', 'Dijkstra 算法', 'B', 10, '数据结构', 'easy', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (60, 'single', '在计算机网络中，哪个协议工作在网络层？', 'TCP', 'IP', 'HTTP', 'FTP', 'B', 10, '计算机网络', 'easy', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (61, 'single', '在 TCP 协议中，用于实现拥塞控制的算法不包括：', '慢开始', '快恢复', '快重传', '轮询调度', 'D', 10, '计算机网络', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (62, 'single', '在 HTTP/1.1 中，默认使用的连接方式是：', '短连接', '长连接（Keep-Alive）', '多播连接', '广播连接', 'B', 10, '计算机网络', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (63, 'single', '关于 Cookie 和 Session，说法正确的是：', 'Cookie 存在服务器端，Session 存在浏览器端', 'Cookie 通常存储在浏览器端，Session 通常存储在服务器端', '两者都存储在数据库中', '两者都是纯前端技术', 'B', 10, '计算机网络', 'easy', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (64, 'single', '以下哪个 HTTP 状态码表示“未授权（需要登录）”？', '200', '301', '401', '500', 'C', 10, '计算机网络', 'easy', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (65, 'single', '在 DNS 解析中，下列哪种记录类型用于将域名解析为 IPv4 地址？', 'MX', 'A', 'CNAME', 'TXT', 'B', 10, '计算机网络', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (66, 'single', '下列哪种调度算法可能导致“饥饿”现象？', '先来先服务', '时间片轮转', '优先级调度', '短作业优先', 'C', 10, '操作系统', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (67, 'single', '在内存管理中，虚拟内存的主要目的是：', '提高 CPU 主频', '增加物理内存容量', '扩大可用地址空间并提高内存利用率', '减少磁盘容量', 'C', 10, '操作系统', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (68, 'single', '下列哪项不是操作系统的基本功能？', '进程管理', '内存管理', '设备管理', '编译优化', 'D', 10, '操作系统', 'easy', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (69, 'single', '关系数据库中，用于保证某一列值唯一且非空的约束是：', 'UNIQUE', 'PRIMARY KEY', 'FOREIGN KEY', 'CHECK', 'B', 10, '数据库', 'easy', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (70, 'single', 'SQL 中用于从表中查询数据的语句是：', 'INSERT', 'UPDATE', 'SELECT', 'DELETE', 'C', 10, '数据库', 'easy', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (71, 'single', '在事务的四大特性中，D 表示：', '持久性', '一致性', '隔离性', '原子性', 'A', 10, '数据库', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (72, 'single', '下列哪项是典型的 NoSQL 数据库？', 'MySQL', 'PostgreSQL', 'MongoDB', 'Oracle', 'C', 10, '数据库', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (73, 'single', '在索引结构中，B+ 树相比 B 树的一个显著特点是：', '非叶子节点也存储数据记录', '所有关键字只出现在根节点', '所有数据记录都存储在叶子节点且叶子节点之间有链表连接', '不支持范围查询', 'C', 10, '数据库', 'hard', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (74, 'single', '关于 SQL 语句执行顺序，下列哪项更接近实际执行顺序？', 'SELECT -> FROM -> WHERE', 'FROM -> WHERE -> SELECT', 'WHERE -> FROM -> SELECT', 'FROM -> SELECT -> WHERE', 'B', 10, '数据库', 'hard', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (75, 'single', '对大规模日志数据的离线分析更适合使用：', '事务型数据库', 'OLTP 系统', '数据仓库 / OLAP 系统', '键值缓存', 'C', 10, '数据库', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (76, 'multiple', '下列哪些属于面向对象的三大特性？', '封装', '继承', '多态', '重载', 'A,B,C', 10, '编程开发', 'easy', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (77, 'multiple', '下列哪些集合是线程安全的？', 'Vector', 'ArrayList', 'ConcurrentHashMap', 'HashMap', 'A,C', 10, '编程开发', 'hard', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (78, 'multiple', '下面哪些算法属于排序算法？', '冒泡排序', '快速排序', 'Dijkstra 算法', '归并排序', 'A,B,D', 10, '数据结构', 'easy', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (79, 'multiple', '下列哪些协议工作在应用层？', 'HTTP', 'FTP', 'TCP', 'IP', 'A,B', 10, '计算机网络', 'easy', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (80, 'multiple', '关于 HTTP 状态码，下列哪些描述正确？', '200 表示请求成功', '301 表示永久重定向', '404 表示未找到资源', '500 表示客户端请求错误', 'A,B,C', 10, '计算机网络', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (81, 'multiple', '下列哪些是常见的对称加密算法？', 'AES', 'RSA', 'DES', 'ECC', 'A,C', 10, '计算机网络', 'hard', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (82, 'multiple', '在操作系统中，下列哪些属于进程调度算法？', '先来先服务', '时间片轮转', '最短作业优先', 'LRU', 'A,B,C', 10, '操作系统', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (83, 'multiple', '下列哪些是常见的数据库隔离级别？', 'READ UNCOMMITTED', 'READ COMMITTED', 'REPEATABLE READ', 'WRITE COMMITTED', 'A,B,C', 10, '数据库', 'hard', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (84, 'multiple', '关于事务的四大特性 ACID，下列哪些描述正确？', 'A 表示原子性', 'C 表示一致性', 'I 表示隔离性', 'D 表示可分性', 'A,B,C', 10, '数据库', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (85, 'multiple', '在分布式系统中，下列哪些属于常见的一致性协议或组件？', 'Zookeeper', 'Raft', 'Redis 单机模式', 'Paxos', 'A,B,D', 10, '分布式系统', 'hard', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (86, 'multiple', '下面哪些做法有助于提升 Web 应用的性能？', '使用 CDN 分发静态资源', '开启 GZIP 压缩', '对数据库表不建索引', '减少 HTTP 请求次数', 'A,B,D', 10, '工程实践', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (87, 'multiple', '下列哪些是常见的代码重构手法？', '提炼函数', '内联函数', '引入参数对象', '删除所有注释', 'A,B,C', 10, '工程实践', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (88, 'multiple', '关于单元测试，下列哪些说法正确？', '可以帮助防止回归问题', '可以提高代码可维护性', '一定能发现所有 bug', '可以配合持续集成自动执行', 'A,B,D', 10, '工程实践', 'easy', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (89, 'multiple', '在 Git 工作流中，下列哪些属于合理实践？', '频繁提交小步修改', '在 main 分支上直接开发所有功能', '在 feature 分支上开发新特性', '编写有意义的提交说明', 'A,C,D', 10, '工程实践', 'easy', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (90, 'multiple', '下列哪些是常见的 RESTful API 设计实践？', '使用 HTTP 动词表示操作', '使用资源路径表示对象', '所有请求都用 POST', '合理使用状态码', 'A,B,D', 10, '工程实践', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (91, 'multiple', '关于日志打印，下列哪些做法是推荐的？', '在关键业务流程打日志', '记录必要的上下文信息', '在循环中无脑频繁打印 debug 日志', '为错误日志设置合理的级别', 'A,B,D', 10, '工程实践', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (92, 'multiple', '在前后端分离项目中，下列哪些属于前端常见优化手段？', '代码分包和按需加载', '开启浏览器缓存', '在主线程中执行大量同步计算', '使用图片懒加载', 'A,B,D', 10, '工程实践', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (93, 'multiple', '关于安全性，下列哪些做法是必要的？', '对用户输入进行校验和过滤', '在客户端保存明文密码', '使用 HTTPS 保护传输通道', '对敏感数据进行加密存储', 'A,C,D', 10, '安全', 'hard', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (94, 'multiple', '下列哪些是前端常见的状态管理方案？', '在组件中使用本地 state', '使用 Vuex/Pinia 等集中式状态管理', '使用全局变量 window.state', '使用 URL Query 保存部分状态', 'A,B,D', 10, '前端开发', 'medium', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (95, 'multiple', '在构建高可用服务时，下列哪些手段是常见的？', '熔断与降级', '限流', '单机部署，无备份', '多副本冗余部署', 'A,B,D', 10, '分布式系统', 'hard', 1, '2026-03-06 00:45:25', '2026-03-06 00:45:25');
INSERT INTO `mock_exam_question` VALUES (96, 'judge', '测试111', '', '', '', '', 'T', 5, '数据库', 'easy', 1, '2026-03-06 01:30:34', '2026-03-06 01:30:34');

-- ----------------------------
-- Table structure for mock_exam_record
-- ----------------------------
DROP TABLE IF EXISTS `mock_exam_record`;
CREATE TABLE `mock_exam_record`  (
  `record_id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `paper_id` bigint NOT NULL COMMENT '试卷ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `start_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '开始时间',
  `submit_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
  `score` int NULL DEFAULT 0 COMMENT '得分',
  `total_score` int NULL DEFAULT 0 COMMENT '总分',
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'finished' COMMENT '状态',
  `paper_title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '试卷标题快照',
  PRIMARY KEY (`record_id`) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '模拟考试记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of mock_exam_record
-- ----------------------------
INSERT INTO `mock_exam_record` VALUES (1, 1, 108, '2026-03-05 23:45:25', '2026-03-05 23:45:25', 5, 40, 'finished', 'Java 与算法基础模拟卷');
INSERT INTO `mock_exam_record` VALUES (2, 1, 108, '2026-03-05 23:47:25', '2026-03-05 23:47:25', 0, 40, 'finished', 'Java 与算法基础模拟卷');
INSERT INTO `mock_exam_record` VALUES (3, 1, 108, '2026-03-05 23:54:44', '2026-03-05 23:54:44', 10, 40, 'finished', 'Java 与算法基础模拟卷');
INSERT INTO `mock_exam_record` VALUES (4, 1, 108, '2026-03-06 00:07:20', '2026-03-06 00:07:20', 0, 40, 'finished', 'Java 与算法基础模拟卷');
INSERT INTO `mock_exam_record` VALUES (5, 1, 108, '2026-03-06 00:13:18', '2026-03-06 00:13:18', 10, 40, 'finished', 'Java 与算法基础模拟卷');
INSERT INTO `mock_exam_record` VALUES (6, 2, 108, '2026-03-06 01:44:54', '2026-03-06 01:44:54', 10, 100, 'finished', '试卷2');

-- ----------------------------
-- Table structure for mock_exam_record_question
-- ----------------------------
DROP TABLE IF EXISTS `mock_exam_record_question`;
CREATE TABLE `mock_exam_record_question`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `record_id` bigint NOT NULL COMMENT '记录ID',
  `question_id` bigint NOT NULL COMMENT '题目ID',
  `user_answer` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户答案',
  `correct_answer` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '正确答案',
  `score` int NULL DEFAULT 0 COMMENT '本题得分',
  `correct` tinyint(1) NULL DEFAULT 0 COMMENT '是否正确：1/0',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_record`(`record_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 29 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '模拟考试答题明细' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of mock_exam_record_question
-- ----------------------------
INSERT INTO `mock_exam_record_question` VALUES (1, 1, 1, 'F', 'T', 0, 0);
INSERT INTO `mock_exam_record_question` VALUES (2, 1, 2, 'T', 'T', 5, 1);
INSERT INTO `mock_exam_record_question` VALUES (3, 1, 3, 'B', 'C', 0, 0);
INSERT INTO `mock_exam_record_question` VALUES (4, 1, 4, 'C', 'B', 0, 0);
INSERT INTO `mock_exam_record_question` VALUES (5, 1, 5, '', 'A,B', 0, 0);
INSERT INTO `mock_exam_record_question` VALUES (6, 2, 1, 'F', 'T', 0, 0);
INSERT INTO `mock_exam_record_question` VALUES (7, 2, 2, 'F', 'T', 0, 0);
INSERT INTO `mock_exam_record_question` VALUES (8, 2, 3, 'A', 'C', 0, 0);
INSERT INTO `mock_exam_record_question` VALUES (9, 2, 4, 'A', 'B', 0, 0);
INSERT INTO `mock_exam_record_question` VALUES (10, 2, 5, '', 'A,B', 0, 0);
INSERT INTO `mock_exam_record_question` VALUES (11, 3, 1, 'T', 'T', 5, 1);
INSERT INTO `mock_exam_record_question` VALUES (12, 3, 2, 'T', 'T', 5, 1);
INSERT INTO `mock_exam_record_question` VALUES (13, 3, 3, 'A', 'C', 0, 0);
INSERT INTO `mock_exam_record_question` VALUES (14, 3, 4, 'A', 'B', 0, 0);
INSERT INTO `mock_exam_record_question` VALUES (15, 3, 5, '', 'A,B', 0, 0);
INSERT INTO `mock_exam_record_question` VALUES (16, 4, 1, 'F', 'T', 0, 0);
INSERT INTO `mock_exam_record_question` VALUES (17, 4, 2, 'F', 'T', 0, 0);
INSERT INTO `mock_exam_record_question` VALUES (18, 4, 3, 'B', 'C', 0, 0);
INSERT INTO `mock_exam_record_question` VALUES (19, 4, 4, 'D', 'B', 0, 0);
INSERT INTO `mock_exam_record_question` VALUES (20, 4, 5, '', 'A,B', 0, 0);
INSERT INTO `mock_exam_record_question` VALUES (21, 5, 1, 'F', 'T', 0, 0);
INSERT INTO `mock_exam_record_question` VALUES (22, 5, 2, 'F', 'T', 0, 0);
INSERT INTO `mock_exam_record_question` VALUES (23, 5, 3, 'B', 'C', 0, 0);
INSERT INTO `mock_exam_record_question` VALUES (24, 5, 4, 'B', 'B', 10, 1);
INSERT INTO `mock_exam_record_question` VALUES (25, 5, 5, '', 'A,B', 0, 0);
INSERT INTO `mock_exam_record_question` VALUES (26, 6, 50, 'D', 'C', 0, 0);
INSERT INTO `mock_exam_record_question` VALUES (27, 6, 71, 'C', 'A', 0, 0);
INSERT INTO `mock_exam_record_question` VALUES (28, 6, 70, 'C', 'C', 10, 1);

-- ----------------------------
-- Table structure for practice_record
-- ----------------------------
DROP TABLE IF EXISTS `practice_record`;
CREATE TABLE `practice_record`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `question_id` bigint NOT NULL COMMENT '题目ID',
  `type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '题目类型（judge/single/multiple/…）',
  `category` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '题目分类',
  `question_title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '题目标题（题干）',
  `user_answer` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户答案（规范化后）',
  `correct_answer` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '正确答案（规范化后）',
  `correct` tinyint(1) NULL DEFAULT NULL COMMENT '是否答对：1-正确，0-错误',
  `score` int NULL DEFAULT NULL COMMENT '得分',
  `total_score` int NULL DEFAULT NULL COMMENT '题目总分',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_time`(`user_id` ASC, `create_time` ASC) USING BTREE,
  INDEX `idx_user_question`(`user_id` ASC, `question_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '刷题训练记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of practice_record
-- ----------------------------
INSERT INTO `practice_record` VALUES (1, 108, 60, 'single', '计算机网络', NULL, 'A', 'B', 0, 0, 10, '2026-03-06 01:13:44');
INSERT INTO `practice_record` VALUES (2, 108, 64, 'single', '计算机网络', NULL, 'C', 'C', 1, 10, 10, '2026-03-06 01:13:52');
INSERT INTO `practice_record` VALUES (3, 108, 65, 'single', '计算机网络', '在 DNS 解析中，下列哪种记录类型用于将域名解析为 IPv4 地址？', 'C', 'B', 0, 0, 10, '2026-03-06 01:16:40');
INSERT INTO `practice_record` VALUES (4, 108, 63, 'single', '计算机网络', '关于 Cookie 和 Session，说法正确的是：', 'C', 'B', 0, 0, 10, '2026-03-06 01:16:45');
INSERT INTO `practice_record` VALUES (5, 108, 69, 'single', '数据库', '关系数据库中，用于保证某一列值唯一且非空的约束是：', 'B', 'B', 1, 10, 10, '2026-03-06 01:17:18');

-- ----------------------------
-- Table structure for qrtz_calendars
-- ----------------------------
DROP TABLE IF EXISTS `qrtz_calendars`;
CREATE TABLE `qrtz_calendars`  (
  `sched_name` varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '调度名称',
  `calendar_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '日历名称',
  `calendar` blob NOT NULL COMMENT '存放持久化calendar对象',
  PRIMARY KEY (`sched_name`, `calendar_name`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '日历信息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of qrtz_calendars
-- ----------------------------

-- ----------------------------
-- Table structure for qrtz_fired_triggers
-- ----------------------------
DROP TABLE IF EXISTS `qrtz_fired_triggers`;
CREATE TABLE `qrtz_fired_triggers`  (
  `sched_name` varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '调度名称',
  `entry_id` varchar(95) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '调度器实例id',
  `trigger_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'qrtz_triggers表trigger_name的外键',
  `trigger_group` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'qrtz_triggers表trigger_group的外键',
  `instance_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '调度器实例名',
  `fired_time` bigint NOT NULL COMMENT '触发的时间',
  `sched_time` bigint NOT NULL COMMENT '定时器制定的时间',
  `priority` int NOT NULL COMMENT '优先级',
  `state` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '状态',
  `job_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务名称',
  `job_group` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务组名',
  `is_nonconcurrent` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '是否并发',
  `requests_recovery` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '是否接受恢复执行',
  PRIMARY KEY (`sched_name`, `entry_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '已触发的触发器表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of qrtz_fired_triggers
-- ----------------------------

-- ----------------------------
-- Table structure for qrtz_job_details
-- ----------------------------
DROP TABLE IF EXISTS `qrtz_job_details`;
CREATE TABLE `qrtz_job_details`  (
  `sched_name` varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '调度名称',
  `job_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '任务名称',
  `job_group` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '任务组名',
  `description` varchar(250) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '相关介绍',
  `job_class_name` varchar(250) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '执行任务类名称',
  `is_durable` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '是否持久化',
  `is_nonconcurrent` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '是否并发',
  `is_update_data` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '是否更新数据',
  `requests_recovery` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '是否接受恢复执行',
  `job_data` blob NULL COMMENT '存放持久化job对象',
  PRIMARY KEY (`sched_name`, `job_name`, `job_group`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '任务详细信息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of qrtz_job_details
-- ----------------------------

-- ----------------------------
-- Table structure for qrtz_locks
-- ----------------------------
DROP TABLE IF EXISTS `qrtz_locks`;
CREATE TABLE `qrtz_locks`  (
  `sched_name` varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '调度名称',
  `lock_name` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '悲观锁名称',
  PRIMARY KEY (`sched_name`, `lock_name`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '存储的悲观锁信息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of qrtz_locks
-- ----------------------------

-- ----------------------------
-- Table structure for qrtz_paused_trigger_grps
-- ----------------------------
DROP TABLE IF EXISTS `qrtz_paused_trigger_grps`;
CREATE TABLE `qrtz_paused_trigger_grps`  (
  `sched_name` varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '调度名称',
  `trigger_group` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'qrtz_triggers表trigger_group的外键',
  PRIMARY KEY (`sched_name`, `trigger_group`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '暂停的触发器表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of qrtz_paused_trigger_grps
-- ----------------------------

-- ----------------------------
-- Table structure for qrtz_scheduler_state
-- ----------------------------
DROP TABLE IF EXISTS `qrtz_scheduler_state`;
CREATE TABLE `qrtz_scheduler_state`  (
  `sched_name` varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '调度名称',
  `instance_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '实例名称',
  `last_checkin_time` bigint NOT NULL COMMENT '上次检查时间',
  `checkin_interval` bigint NOT NULL COMMENT '检查间隔时间',
  PRIMARY KEY (`sched_name`, `instance_name`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '调度器状态表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of qrtz_scheduler_state
-- ----------------------------

-- ----------------------------
-- Table structure for sys_config
-- ----------------------------
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config`  (
  `config_id` int NOT NULL AUTO_INCREMENT COMMENT '参数主键',
  `config_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '参数名称',
  `config_key` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '参数键名',
  `config_value` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '参数键值',
  `config_type` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'N' COMMENT '系统内置（Y是 N否）',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`config_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 100 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '参数配置表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_config
-- ----------------------------
INSERT INTO `sys_config` VALUES (1, '主框架页-默认皮肤样式名称', 'sys.index.skinName', 'skin-blue', 'Y', 'admin', '2026-01-15 06:28:54', '', NULL, '蓝色 skin-blue、绿色 skin-green、紫色 skin-purple、红色 skin-red、黄色 skin-yellow');
INSERT INTO `sys_config` VALUES (2, '用户管理-账号初始密码', 'sys.user.initPassword', '123456', 'Y', 'admin', '2026-01-15 06:28:54', '', NULL, '初始化密码 123456');
INSERT INTO `sys_config` VALUES (3, '主框架页-侧边栏主题', 'sys.index.sideTheme', 'theme-dark', 'Y', 'admin', '2026-01-15 06:28:54', '', NULL, '深色主题theme-dark，浅色主题theme-light');
INSERT INTO `sys_config` VALUES (4, '账号自助-验证码开关', 'sys.account.captchaEnabled', 'true', 'Y', 'admin', '2026-01-15 06:28:54', '', NULL, '是否开启验证码功能（true开启，false关闭）');
INSERT INTO `sys_config` VALUES (5, '账号自助-是否开启用户注册功能', 'sys.account.registerUser', 'true', 'Y', 'admin', '2026-01-15 06:28:54', '', NULL, '是否开启注册用户功能（true开启，false关闭）');
INSERT INTO `sys_config` VALUES (6, '用户登录-黑名单列表', 'sys.login.blackIPList', '', 'Y', 'admin', '2026-01-15 06:28:54', '', NULL, '设置登录IP黑名单限制，多个匹配项以;分隔，支持匹配（*通配、网段）');
INSERT INTO `sys_config` VALUES (7, '用户管理-初始密码修改策略', 'sys.account.initPasswordModify', '1', 'Y', 'admin', '2026-01-15 06:28:54', '', NULL, '0：初始密码修改策略关闭，没有任何提示，1：提醒用户，如果未修改初始密码，则在登录时就会提醒修改密码对话框');
INSERT INTO `sys_config` VALUES (8, '用户管理-账号密码更新周期', 'sys.account.passwordValidateDays', '0', 'Y', 'admin', '2026-01-15 06:28:54', '', NULL, '密码更新周期（填写数字，数据初始化值为0不限制，若修改必须为大于0小于365的正整数），如果超过这个周期登录系统时，则在登录时就会提醒修改密码对话框');

-- ----------------------------
-- Table structure for sys_dept
-- ----------------------------
DROP TABLE IF EXISTS `sys_dept`;
CREATE TABLE `sys_dept`  (
  `dept_id` bigint NOT NULL AUTO_INCREMENT COMMENT '部门id',
  `parent_id` bigint NULL DEFAULT 0 COMMENT '父部门id',
  `ancestors` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '祖级列表',
  `dept_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '部门名称',
  `order_num` int NULL DEFAULT 0 COMMENT '显示顺序',
  `leader` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '负责人',
  `phone` varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系电话',
  `email` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邮箱',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '0' COMMENT '部门状态（0正常 1停用）',
  `del_flag` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`dept_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 200 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '部门表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_dept
-- ----------------------------
INSERT INTO `sys_dept` VALUES (100, 0, '0', '若依科技', 0, '若依', '15888888888', 'ry@qq.com', '0', '0', 'admin', '2026-01-15 06:28:53', '', NULL);
INSERT INTO `sys_dept` VALUES (101, 100, '0,100', '深圳总公司', 1, '若依', '15888888888', 'ry@qq.com', '0', '0', 'admin', '2026-01-15 06:28:53', '', NULL);
INSERT INTO `sys_dept` VALUES (102, 100, '0,100', '长沙分公司', 2, '若依', '15888888888', 'ry@qq.com', '0', '0', 'admin', '2026-01-15 06:28:53', '', NULL);
INSERT INTO `sys_dept` VALUES (103, 101, '0,100,101', '研发部门', 1, '若依', '15888888888', 'ry@qq.com', '0', '0', 'admin', '2026-01-15 06:28:53', '', NULL);
INSERT INTO `sys_dept` VALUES (104, 101, '0,100,101', '市场部门', 2, '若依', '15888888888', 'ry@qq.com', '0', '0', 'admin', '2026-01-15 06:28:53', '', NULL);
INSERT INTO `sys_dept` VALUES (105, 101, '0,100,101', '测试部门', 3, '若依', '15888888888', 'ry@qq.com', '0', '0', 'admin', '2026-01-15 06:28:53', '', NULL);
INSERT INTO `sys_dept` VALUES (106, 101, '0,100,101', '财务部门', 4, '若依', '15888888888', 'ry@qq.com', '0', '0', 'admin', '2026-01-15 06:28:53', '', NULL);
INSERT INTO `sys_dept` VALUES (107, 101, '0,100,101', '运维部门', 5, '若依', '15888888888', 'ry@qq.com', '0', '0', 'admin', '2026-01-15 06:28:53', '', NULL);
INSERT INTO `sys_dept` VALUES (108, 102, '0,100,102', '市场部门', 1, '若依', '15888888888', 'ry@qq.com', '0', '0', 'admin', '2026-01-15 06:28:53', '', NULL);
INSERT INTO `sys_dept` VALUES (109, 102, '0,100,102', '财务部门', 2, '若依', '15888888888', 'ry@qq.com', '0', '0', 'admin', '2026-01-15 06:28:53', '', NULL);

-- ----------------------------
-- Table structure for sys_dict_data
-- ----------------------------
DROP TABLE IF EXISTS `sys_dict_data`;
CREATE TABLE `sys_dict_data`  (
  `dict_code` bigint NOT NULL AUTO_INCREMENT COMMENT '字典编码',
  `dict_sort` int NULL DEFAULT 0 COMMENT '字典排序',
  `dict_label` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '字典标签',
  `dict_value` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '字典键值',
  `dict_type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '字典类型',
  `css_class` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '样式属性（其他样式扩展）',
  `list_class` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '表格回显样式',
  `is_default` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'N' COMMENT '是否默认（Y是 N否）',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '0' COMMENT '状态（0正常 1停用）',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`dict_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 100 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '字典数据表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_dict_data
-- ----------------------------
INSERT INTO `sys_dict_data` VALUES (1, 1, '男', '0', 'sys_user_sex', '', '', 'Y', '0', 'admin', '2026-01-15 06:28:54', '', NULL, '性别男');
INSERT INTO `sys_dict_data` VALUES (2, 2, '女', '1', 'sys_user_sex', '', '', 'N', '0', 'admin', '2026-01-15 06:28:54', '', NULL, '性别女');
INSERT INTO `sys_dict_data` VALUES (3, 3, '未知', '2', 'sys_user_sex', '', '', 'N', '0', 'admin', '2026-01-15 06:28:54', '', NULL, '性别未知');
INSERT INTO `sys_dict_data` VALUES (4, 1, '显示', '0', 'sys_show_hide', '', 'primary', 'Y', '0', 'admin', '2026-01-15 06:28:54', '', NULL, '显示菜单');
INSERT INTO `sys_dict_data` VALUES (5, 2, '隐藏', '1', 'sys_show_hide', '', 'danger', 'N', '0', 'admin', '2026-01-15 06:28:54', '', NULL, '隐藏菜单');
INSERT INTO `sys_dict_data` VALUES (6, 1, '正常', '0', 'sys_normal_disable', '', 'primary', 'Y', '0', 'admin', '2026-01-15 06:28:54', '', NULL, '正常状态');
INSERT INTO `sys_dict_data` VALUES (7, 2, '停用', '1', 'sys_normal_disable', '', 'danger', 'N', '0', 'admin', '2026-01-15 06:28:54', '', NULL, '停用状态');
INSERT INTO `sys_dict_data` VALUES (8, 1, '正常', '0', 'sys_job_status', '', 'primary', 'Y', '0', 'admin', '2026-01-15 06:28:54', '', NULL, '正常状态');
INSERT INTO `sys_dict_data` VALUES (9, 2, '暂停', '1', 'sys_job_status', '', 'danger', 'N', '0', 'admin', '2026-01-15 06:28:54', '', NULL, '停用状态');
INSERT INTO `sys_dict_data` VALUES (10, 1, '默认', 'DEFAULT', 'sys_job_group', '', '', 'Y', '0', 'admin', '2026-01-15 06:28:54', '', NULL, '默认分组');
INSERT INTO `sys_dict_data` VALUES (11, 2, '系统', 'SYSTEM', 'sys_job_group', '', '', 'N', '0', 'admin', '2026-01-15 06:28:54', '', NULL, '系统分组');
INSERT INTO `sys_dict_data` VALUES (12, 1, '是', 'Y', 'sys_yes_no', '', 'primary', 'Y', '0', 'admin', '2026-01-15 06:28:54', '', NULL, '系统默认是');
INSERT INTO `sys_dict_data` VALUES (13, 2, '否', 'N', 'sys_yes_no', '', 'danger', 'N', '0', 'admin', '2026-01-15 06:28:54', '', NULL, '系统默认否');
INSERT INTO `sys_dict_data` VALUES (14, 1, '通知', '1', 'sys_notice_type', '', 'warning', 'Y', '0', 'admin', '2026-01-15 06:28:54', '', NULL, '通知');
INSERT INTO `sys_dict_data` VALUES (15, 2, '公告', '2', 'sys_notice_type', '', 'success', 'N', '0', 'admin', '2026-01-15 06:28:54', '', NULL, '公告');
INSERT INTO `sys_dict_data` VALUES (16, 1, '正常', '0', 'sys_notice_status', '', 'primary', 'Y', '0', 'admin', '2026-01-15 06:28:54', '', NULL, '正常状态');
INSERT INTO `sys_dict_data` VALUES (17, 2, '关闭', '1', 'sys_notice_status', '', 'danger', 'N', '0', 'admin', '2026-01-15 06:28:54', '', NULL, '关闭状态');
INSERT INTO `sys_dict_data` VALUES (18, 99, '其他', '0', 'sys_oper_type', '', 'info', 'N', '0', 'admin', '2026-01-15 06:28:54', '', NULL, '其他操作');
INSERT INTO `sys_dict_data` VALUES (19, 1, '新增', '1', 'sys_oper_type', '', 'info', 'N', '0', 'admin', '2026-01-15 06:28:54', '', NULL, '新增操作');
INSERT INTO `sys_dict_data` VALUES (20, 2, '修改', '2', 'sys_oper_type', '', 'info', 'N', '0', 'admin', '2026-01-15 06:28:54', '', NULL, '修改操作');
INSERT INTO `sys_dict_data` VALUES (21, 3, '删除', '3', 'sys_oper_type', '', 'danger', 'N', '0', 'admin', '2026-01-15 06:28:54', '', NULL, '删除操作');
INSERT INTO `sys_dict_data` VALUES (22, 4, '授权', '4', 'sys_oper_type', '', 'primary', 'N', '0', 'admin', '2026-01-15 06:28:54', '', NULL, '授权操作');
INSERT INTO `sys_dict_data` VALUES (23, 5, '导出', '5', 'sys_oper_type', '', 'warning', 'N', '0', 'admin', '2026-01-15 06:28:54', '', NULL, '导出操作');
INSERT INTO `sys_dict_data` VALUES (24, 6, '导入', '6', 'sys_oper_type', '', 'warning', 'N', '0', 'admin', '2026-01-15 06:28:54', '', NULL, '导入操作');
INSERT INTO `sys_dict_data` VALUES (25, 7, '强退', '7', 'sys_oper_type', '', 'danger', 'N', '0', 'admin', '2026-01-15 06:28:54', '', NULL, '强退操作');
INSERT INTO `sys_dict_data` VALUES (26, 8, '生成代码', '8', 'sys_oper_type', '', 'warning', 'N', '0', 'admin', '2026-01-15 06:28:54', '', NULL, '生成操作');
INSERT INTO `sys_dict_data` VALUES (27, 9, '清空数据', '9', 'sys_oper_type', '', 'danger', 'N', '0', 'admin', '2026-01-15 06:28:54', '', NULL, '清空操作');
INSERT INTO `sys_dict_data` VALUES (28, 1, '成功', '0', 'sys_common_status', '', 'primary', 'N', '0', 'admin', '2026-01-15 06:28:54', '', NULL, '正常状态');
INSERT INTO `sys_dict_data` VALUES (29, 2, '失败', '1', 'sys_common_status', '', 'danger', 'N', '0', 'admin', '2026-01-15 06:28:54', '', NULL, '停用状态');

-- ----------------------------
-- Table structure for sys_dict_type
-- ----------------------------
DROP TABLE IF EXISTS `sys_dict_type`;
CREATE TABLE `sys_dict_type`  (
  `dict_id` bigint NOT NULL AUTO_INCREMENT COMMENT '字典主键',
  `dict_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '字典名称',
  `dict_type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '字典类型',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '0' COMMENT '状态（0正常 1停用）',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`dict_id`) USING BTREE,
  UNIQUE INDEX `dict_type`(`dict_type` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 100 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '字典类型表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_dict_type
-- ----------------------------
INSERT INTO `sys_dict_type` VALUES (1, '用户性别', 'sys_user_sex', '0', 'admin', '2026-01-15 06:28:53', '', NULL, '用户性别列表');
INSERT INTO `sys_dict_type` VALUES (2, '菜单状态', 'sys_show_hide', '0', 'admin', '2026-01-15 06:28:53', '', NULL, '菜单状态列表');
INSERT INTO `sys_dict_type` VALUES (3, '系统开关', 'sys_normal_disable', '0', 'admin', '2026-01-15 06:28:53', '', NULL, '系统开关列表');
INSERT INTO `sys_dict_type` VALUES (4, '任务状态', 'sys_job_status', '0', 'admin', '2026-01-15 06:28:53', '', NULL, '任务状态列表');
INSERT INTO `sys_dict_type` VALUES (5, '任务分组', 'sys_job_group', '0', 'admin', '2026-01-15 06:28:53', '', NULL, '任务分组列表');
INSERT INTO `sys_dict_type` VALUES (6, '系统是否', 'sys_yes_no', '0', 'admin', '2026-01-15 06:28:53', '', NULL, '系统是否列表');
INSERT INTO `sys_dict_type` VALUES (7, '通知类型', 'sys_notice_type', '0', 'admin', '2026-01-15 06:28:53', '', NULL, '通知类型列表');
INSERT INTO `sys_dict_type` VALUES (8, '通知状态', 'sys_notice_status', '0', 'admin', '2026-01-15 06:28:53', '', NULL, '通知状态列表');
INSERT INTO `sys_dict_type` VALUES (9, '操作类型', 'sys_oper_type', '0', 'admin', '2026-01-15 06:28:53', '', NULL, '操作类型列表');
INSERT INTO `sys_dict_type` VALUES (10, '系统状态', 'sys_common_status', '0', 'admin', '2026-01-15 06:28:54', '', NULL, '登录状态列表');

-- ----------------------------
-- Table structure for sys_job
-- ----------------------------
DROP TABLE IF EXISTS `sys_job`;
CREATE TABLE `sys_job`  (
  `job_id` bigint NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  `job_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '任务名称',
  `job_group` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'DEFAULT' COMMENT '任务组名',
  `invoke_target` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '调用目标字符串',
  `cron_expression` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT 'cron执行表达式',
  `misfire_policy` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '3' COMMENT '计划执行错误策略（1立即执行 2执行一次 3放弃执行）',
  `concurrent` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '1' COMMENT '是否并发执行（0允许 1禁止）',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '0' COMMENT '状态（0正常 1暂停）',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '备注信息',
  PRIMARY KEY (`job_id`, `job_name`, `job_group`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 100 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '定时任务调度表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_job
-- ----------------------------
INSERT INTO `sys_job` VALUES (1, '系统默认（无参）', 'DEFAULT', 'ryTask.ryNoParams', '0/10 * * * * ?', '3', '1', '1', 'admin', '2026-01-15 06:28:54', '', NULL, '');
INSERT INTO `sys_job` VALUES (2, '系统默认（有参）', 'DEFAULT', 'ryTask.ryParams(\'ry\')', '0/15 * * * * ?', '3', '1', '1', 'admin', '2026-01-15 06:28:54', '', NULL, '');
INSERT INTO `sys_job` VALUES (3, '系统默认（多参）', 'DEFAULT', 'ryTask.ryMultipleParams(\'ry\', true, 2000L, 316.50D, 100)', '0/20 * * * * ?', '3', '1', '1', 'admin', '2026-01-15 06:28:54', '', NULL, '');

-- ----------------------------
-- Table structure for sys_job_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_job_log`;
CREATE TABLE `sys_job_log`  (
  `job_log_id` bigint NOT NULL AUTO_INCREMENT COMMENT '任务日志ID',
  `job_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '任务名称',
  `job_group` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '任务组名',
  `invoke_target` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '调用目标字符串',
  `job_message` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '日志信息',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '0' COMMENT '执行状态（0正常 1失败）',
  `exception_info` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '异常信息',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`job_log_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '定时任务调度日志表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_job_log
-- ----------------------------

-- ----------------------------
-- Table structure for sys_logininfor
-- ----------------------------
DROP TABLE IF EXISTS `sys_logininfor`;
CREATE TABLE `sys_logininfor`  (
  `info_id` bigint NOT NULL AUTO_INCREMENT COMMENT '访问ID',
  `user_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '用户账号',
  `ipaddr` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '登录IP地址',
  `login_location` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '登录地点',
  `browser` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '浏览器类型',
  `os` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '操作系统',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '0' COMMENT '登录状态（0成功 1失败）',
  `msg` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '提示消息',
  `login_time` datetime NULL DEFAULT NULL COMMENT '访问时间',
  PRIMARY KEY (`info_id`) USING BTREE,
  INDEX `idx_sys_logininfor_s`(`status` ASC) USING BTREE,
  INDEX `idx_sys_logininfor_lt`(`login_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2332 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '系统访问记录' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_logininfor
-- ----------------------------
INSERT INTO `sys_logininfor` VALUES (100, 'admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-01-15 06:35:09');
INSERT INTO `sys_logininfor` VALUES (101, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-15 09:05:13');
INSERT INTO `sys_logininfor` VALUES (102, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-15 09:44:21');
INSERT INTO `sys_logininfor` VALUES (103, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-15 09:45:33');
INSERT INTO `sys_logininfor` VALUES (104, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-15 09:45:37');
INSERT INTO `sys_logininfor` VALUES (105, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-15 10:02:55');
INSERT INTO `sys_logininfor` VALUES (106, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-16 07:18:07');
INSERT INTO `sys_logininfor` VALUES (107, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-16 07:20:48');
INSERT INTO `sys_logininfor` VALUES (108, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-16 07:21:05');
INSERT INTO `sys_logininfor` VALUES (109, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-16 07:41:03');
INSERT INTO `sys_logininfor` VALUES (110, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-16 07:42:45');
INSERT INTO `sys_logininfor` VALUES (111, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-16 07:45:00');
INSERT INTO `sys_logininfor` VALUES (112, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-16 07:45:17');
INSERT INTO `sys_logininfor` VALUES (113, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-16 07:46:07');
INSERT INTO `sys_logininfor` VALUES (114, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-16 07:46:35');
INSERT INTO `sys_logininfor` VALUES (115, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-16 08:14:47');
INSERT INTO `sys_logininfor` VALUES (116, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-16 08:17:23');
INSERT INTO `sys_logininfor` VALUES (117, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-16 08:18:11');
INSERT INTO `sys_logininfor` VALUES (118, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-16 08:24:48');
INSERT INTO `sys_logininfor` VALUES (119, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-16 08:45:33');
INSERT INTO `sys_logininfor` VALUES (120, 'mengzhiqi666', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '注册成功', '2026-01-16 08:48:31');
INSERT INTO `sys_logininfor` VALUES (121, 'aaa', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '注册成功', '2026-01-16 08:48:34');
INSERT INTO `sys_logininfor` VALUES (122, 'mengzhiqi666', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-16 08:49:55');
INSERT INTO `sys_logininfor` VALUES (123, 'mengzhiqi666', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-16 08:50:34');
INSERT INTO `sys_logininfor` VALUES (124, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-16 08:50:53');
INSERT INTO `sys_logininfor` VALUES (125, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-16 08:54:22');
INSERT INTO `sys_logininfor` VALUES (126, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-16 09:12:02');
INSERT INTO `sys_logininfor` VALUES (127, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-16 09:12:51');
INSERT INTO `sys_logininfor` VALUES (128, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '1', '验证码已失效', '2026-01-16 09:27:50');
INSERT INTO `sys_logininfor` VALUES (129, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-16 09:27:54');
INSERT INTO `sys_logininfor` VALUES (130, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '1', '验证码错误', '2026-01-17 07:48:16');
INSERT INTO `sys_logininfor` VALUES (131, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '1', '验证码错误', '2026-01-17 07:48:17');
INSERT INTO `sys_logininfor` VALUES (132, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-17 07:48:21');
INSERT INTO `sys_logininfor` VALUES (133, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-21 15:12:43');
INSERT INTO `sys_logininfor` VALUES (134, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-21 15:30:10');
INSERT INTO `sys_logininfor` VALUES (135, 'mzq666', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '1', '用户不存在/密码错误', '2026-01-21 15:30:18');
INSERT INTO `sys_logininfor` VALUES (136, 'mzq', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '1', '用户不存在/密码错误', '2026-01-21 15:30:29');
INSERT INTO `sys_logininfor` VALUES (137, 'mzq123', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '1', '用户不存在/密码错误', '2026-01-21 15:30:37');
INSERT INTO `sys_logininfor` VALUES (138, 'mzq66', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '1', '用户不存在/密码错误', '2026-01-21 15:30:52');
INSERT INTO `sys_logininfor` VALUES (139, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-21 15:31:02');
INSERT INTO `sys_logininfor` VALUES (140, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-21 15:31:29');
INSERT INTO `sys_logininfor` VALUES (141, 'mzq', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '注册成功', '2026-01-21 15:31:45');
INSERT INTO `sys_logininfor` VALUES (142, 'mzq', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-21 15:32:01');
INSERT INTO `sys_logininfor` VALUES (143, 'mzq', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-21 15:32:15');
INSERT INTO `sys_logininfor` VALUES (144, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-21 15:32:25');
INSERT INTO `sys_logininfor` VALUES (145, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-21 15:32:57');
INSERT INTO `sys_logininfor` VALUES (146, 'mzq', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '1', '验证码错误', '2026-01-21 15:33:06');
INSERT INTO `sys_logininfor` VALUES (147, 'mzq', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-21 15:33:11');
INSERT INTO `sys_logininfor` VALUES (148, 'mzq', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-21 15:33:34');
INSERT INTO `sys_logininfor` VALUES (149, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-21 15:33:44');
INSERT INTO `sys_logininfor` VALUES (150, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-21 15:36:40');
INSERT INTO `sys_logininfor` VALUES (151, 'teacher', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '注册成功', '2026-01-21 15:37:01');
INSERT INTO `sys_logininfor` VALUES (152, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-21 15:45:09');
INSERT INTO `sys_logininfor` VALUES (153, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-21 15:45:16');
INSERT INTO `sys_logininfor` VALUES (154, 'mzq', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-21 15:45:25');
INSERT INTO `sys_logininfor` VALUES (155, 'mzq', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-21 15:45:32');
INSERT INTO `sys_logininfor` VALUES (156, 'sys admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '注册成功', '2026-01-21 15:50:26');
INSERT INTO `sys_logininfor` VALUES (157, 'mzq', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-21 15:51:37');
INSERT INTO `sys_logininfor` VALUES (158, 'mzq', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-21 15:51:46');
INSERT INTO `sys_logininfor` VALUES (159, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-21 15:52:12');
INSERT INTO `sys_logininfor` VALUES (160, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-21 16:04:23');
INSERT INTO `sys_logininfor` VALUES (161, 'mzq', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-21 16:04:32');
INSERT INTO `sys_logininfor` VALUES (162, 'mzq', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-21 16:15:21');
INSERT INTO `sys_logininfor` VALUES (163, 'mzq', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '1', '验证码错误', '2026-01-21 16:15:25');
INSERT INTO `sys_logininfor` VALUES (164, 'mzq', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-21 16:15:30');
INSERT INTO `sys_logininfor` VALUES (165, 'mzq', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-21 16:16:38');
INSERT INTO `sys_logininfor` VALUES (166, 'mzq', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-21 16:16:42');
INSERT INTO `sys_logininfor` VALUES (167, 'mzq', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-21 16:21:23');
INSERT INTO `sys_logininfor` VALUES (168, 'mzq', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-21 16:21:33');
INSERT INTO `sys_logininfor` VALUES (169, 'mzq', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-21 16:22:02');
INSERT INTO `sys_logininfor` VALUES (170, 'teacher', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-21 16:22:14');
INSERT INTO `sys_logininfor` VALUES (171, 'teacher', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-21 16:22:40');
INSERT INTO `sys_logininfor` VALUES (172, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-21 16:22:50');
INSERT INTO `sys_logininfor` VALUES (173, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-21 16:23:16');
INSERT INTO `sys_logininfor` VALUES (174, 'teacher', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '1', '用户不存在/密码错误', '2026-01-21 16:23:23');
INSERT INTO `sys_logininfor` VALUES (175, 'teacher', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-21 16:23:32');
INSERT INTO `sys_logininfor` VALUES (176, 'teacher', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-21 16:24:24');
INSERT INTO `sys_logininfor` VALUES (177, 'teacher', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-21 16:24:29');
INSERT INTO `sys_logininfor` VALUES (178, 'teacher', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-21 16:25:11');
INSERT INTO `sys_logininfor` VALUES (179, 'teacher', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-21 16:25:15');
INSERT INTO `sys_logininfor` VALUES (180, 'teacher', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-21 16:25:27');
INSERT INTO `sys_logininfor` VALUES (181, 'mzq', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-21 16:25:32');
INSERT INTO `sys_logininfor` VALUES (182, 'mzq', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-21 16:38:30');
INSERT INTO `sys_logininfor` VALUES (183, 'mzq', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-21 16:38:38');
INSERT INTO `sys_logininfor` VALUES (184, 'mzq', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-21 16:39:16');
INSERT INTO `sys_logininfor` VALUES (185, 'teacher', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-21 16:39:24');
INSERT INTO `sys_logininfor` VALUES (186, 'teacher', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-21 16:40:01');
INSERT INTO `sys_logininfor` VALUES (187, 'teacher', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-21 16:40:10');
INSERT INTO `sys_logininfor` VALUES (188, 'teacher', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-21 16:40:17');
INSERT INTO `sys_logininfor` VALUES (189, 'sys admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-21 16:40:30');
INSERT INTO `sys_logininfor` VALUES (190, 'sys admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-21 16:40:39');
INSERT INTO `sys_logininfor` VALUES (191, 'sys admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '1', '验证码已失效', '2026-01-21 16:45:42');
INSERT INTO `sys_logininfor` VALUES (192, 'sys admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-21 16:45:46');
INSERT INTO `sys_logininfor` VALUES (193, 'sys admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-21 16:46:34');
INSERT INTO `sys_logininfor` VALUES (194, 'mzq', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-21 16:47:21');
INSERT INTO `sys_logininfor` VALUES (195, 'mzq', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-21 16:48:09');
INSERT INTO `sys_logininfor` VALUES (196, 'teacher', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-21 16:48:20');
INSERT INTO `sys_logininfor` VALUES (197, 'teacher', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-21 16:49:14');
INSERT INTO `sys_logininfor` VALUES (198, 'teacher', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-21 16:49:19');
INSERT INTO `sys_logininfor` VALUES (199, 'teacher', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-21 16:49:51');
INSERT INTO `sys_logininfor` VALUES (200, 'teacher', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-21 16:49:55');
INSERT INTO `sys_logininfor` VALUES (201, 'teacher', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-21 16:50:51');
INSERT INTO `sys_logininfor` VALUES (202, 'teacher', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-21 16:51:09');
INSERT INTO `sys_logininfor` VALUES (203, 'teacher', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-21 16:52:42');
INSERT INTO `sys_logininfor` VALUES (204, 'mzq', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-21 16:52:49');
INSERT INTO `sys_logininfor` VALUES (205, 'mzq', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-21 16:53:50');
INSERT INTO `sys_logininfor` VALUES (206, 'teacher', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-21 16:54:09');
INSERT INTO `sys_logininfor` VALUES (207, 'teacher', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-21 16:55:04');
INSERT INTO `sys_logininfor` VALUES (208, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '登录成功', '2026-01-21 17:03:19');
INSERT INTO `sys_logininfor` VALUES (209, 'admin', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '退出成功', '2026-01-21 17:03:36');
INSERT INTO `sys_logininfor` VALUES (210, 'student', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '1', '用户不存在/密码错误', '2026-01-21 17:04:18');
INSERT INTO `sys_logininfor` VALUES (211, 'student', '127.0.0.1', '内网IP', 'Edge 143', 'Windows >=10', '0', '注册成功', '2026-01-21 17:04:49');
INSERT INTO `sys_logininfor` VALUES (212, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '验证码错误', '2026-01-24 10:41:16');
INSERT INTO `sys_logininfor` VALUES (213, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '验证码错误', '2026-01-24 10:41:16');
INSERT INTO `sys_logininfor` VALUES (214, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-24 10:41:17');
INSERT INTO `sys_logininfor` VALUES (215, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-24 10:41:25');
INSERT INTO `sys_logininfor` VALUES (216, 'mzq', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-24 10:41:32');
INSERT INTO `sys_logininfor` VALUES (217, 'mzq', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-24 10:42:01');
INSERT INTO `sys_logininfor` VALUES (218, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-24 10:42:09');
INSERT INTO `sys_logininfor` VALUES (219, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-24 10:42:16');
INSERT INTO `sys_logininfor` VALUES (220, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '用户不存在/密码错误', '2026-01-24 10:42:22');
INSERT INTO `sys_logininfor` VALUES (221, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-24 10:42:30');
INSERT INTO `sys_logininfor` VALUES (222, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-25 17:39:33');
INSERT INTO `sys_logininfor` VALUES (223, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-25 17:40:14');
INSERT INTO `sys_logininfor` VALUES (224, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-25 17:40:29');
INSERT INTO `sys_logininfor` VALUES (225, 'admin', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '登录成功', '2026-01-25 17:53:42');
INSERT INTO `sys_logininfor` VALUES (226, 'admin', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '退出成功', '2026-01-25 18:06:22');
INSERT INTO `sys_logininfor` VALUES (227, 'admin', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '登录成功', '2026-01-25 18:43:12');
INSERT INTO `sys_logininfor` VALUES (228, 'admin', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '退出成功', '2026-01-25 18:43:18');
INSERT INTO `sys_logininfor` VALUES (229, 'admin', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '登录成功', '2026-01-25 18:43:27');
INSERT INTO `sys_logininfor` VALUES (230, 'admin', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '退出成功', '2026-01-25 18:47:19');
INSERT INTO `sys_logininfor` VALUES (231, 'admin', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '登录成功', '2026-01-25 18:47:30');
INSERT INTO `sys_logininfor` VALUES (232, 'admin', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '退出成功', '2026-01-25 18:48:20');
INSERT INTO `sys_logininfor` VALUES (233, 'admin', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '登录成功', '2026-01-25 18:48:24');
INSERT INTO `sys_logininfor` VALUES (234, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-25 19:02:54');
INSERT INTO `sys_logininfor` VALUES (235, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 02:53:59');
INSERT INTO `sys_logininfor` VALUES (236, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 02:59:25');
INSERT INTO `sys_logininfor` VALUES (237, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 03:38:02');
INSERT INTO `sys_logininfor` VALUES (238, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 03:38:24');
INSERT INTO `sys_logininfor` VALUES (239, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 05:25:37');
INSERT INTO `sys_logininfor` VALUES (240, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 05:25:48');
INSERT INTO `sys_logininfor` VALUES (241, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 05:25:57');
INSERT INTO `sys_logininfor` VALUES (242, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 05:27:32');
INSERT INTO `sys_logininfor` VALUES (243, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '用户不存在/密码错误', '2026-01-26 05:27:36');
INSERT INTO `sys_logininfor` VALUES (244, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '用户不存在/密码错误', '2026-01-26 05:27:40');
INSERT INTO `sys_logininfor` VALUES (245, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 05:27:46');
INSERT INTO `sys_logininfor` VALUES (246, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 05:33:04');
INSERT INTO `sys_logininfor` VALUES (247, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 05:33:12');
INSERT INTO `sys_logininfor` VALUES (248, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 05:38:41');
INSERT INTO `sys_logininfor` VALUES (249, 'sys admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 05:38:52');
INSERT INTO `sys_logininfor` VALUES (250, 'sys admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 05:49:55');
INSERT INTO `sys_logininfor` VALUES (251, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 05:50:09');
INSERT INTO `sys_logininfor` VALUES (252, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 05:50:36');
INSERT INTO `sys_logininfor` VALUES (253, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 05:50:45');
INSERT INTO `sys_logininfor` VALUES (254, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 05:51:54');
INSERT INTO `sys_logininfor` VALUES (255, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 05:51:59');
INSERT INTO `sys_logininfor` VALUES (256, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 05:52:14');
INSERT INTO `sys_logininfor` VALUES (257, 'sys admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 05:52:22');
INSERT INTO `sys_logininfor` VALUES (258, 'sys admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 05:52:46');
INSERT INTO `sys_logininfor` VALUES (259, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 05:52:52');
INSERT INTO `sys_logininfor` VALUES (260, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 05:55:41');
INSERT INTO `sys_logininfor` VALUES (261, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 05:55:44');
INSERT INTO `sys_logininfor` VALUES (262, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 05:59:03');
INSERT INTO `sys_logininfor` VALUES (263, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 05:59:07');
INSERT INTO `sys_logininfor` VALUES (264, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 05:59:23');
INSERT INTO `sys_logininfor` VALUES (265, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 05:59:29');
INSERT INTO `sys_logininfor` VALUES (266, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 05:59:32');
INSERT INTO `sys_logininfor` VALUES (267, 'sys admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 05:59:46');
INSERT INTO `sys_logininfor` VALUES (268, 'sys admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 05:59:48');
INSERT INTO `sys_logininfor` VALUES (269, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 05:59:58');
INSERT INTO `sys_logininfor` VALUES (270, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:00:52');
INSERT INTO `sys_logininfor` VALUES (271, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:01:00');
INSERT INTO `sys_logininfor` VALUES (272, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:01:05');
INSERT INTO `sys_logininfor` VALUES (273, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:02:18');
INSERT INTO `sys_logininfor` VALUES (274, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:02:50');
INSERT INTO `sys_logininfor` VALUES (275, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:02:54');
INSERT INTO `sys_logininfor` VALUES (276, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:03:10');
INSERT INTO `sys_logininfor` VALUES (277, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:03:17');
INSERT INTO `sys_logininfor` VALUES (278, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:03:36');
INSERT INTO `sys_logininfor` VALUES (279, 'sys admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:03:48');
INSERT INTO `sys_logininfor` VALUES (280, 'sys admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:03:50');
INSERT INTO `sys_logininfor` VALUES (281, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '验证码错误', '2026-01-26 06:04:03');
INSERT INTO `sys_logininfor` VALUES (282, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:04:07');
INSERT INTO `sys_logininfor` VALUES (283, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:06:17');
INSERT INTO `sys_logininfor` VALUES (284, 'sys admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:06:34');
INSERT INTO `sys_logininfor` VALUES (285, 'sys admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:06:40');
INSERT INTO `sys_logininfor` VALUES (286, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:06:48');
INSERT INTO `sys_logininfor` VALUES (287, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:07:17');
INSERT INTO `sys_logininfor` VALUES (288, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '验证码错误', '2026-01-26 06:07:36');
INSERT INTO `sys_logininfor` VALUES (289, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:07:40');
INSERT INTO `sys_logininfor` VALUES (290, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:07:43');
INSERT INTO `sys_logininfor` VALUES (291, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:08:57');
INSERT INTO `sys_logininfor` VALUES (292, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:09:01');
INSERT INTO `sys_logininfor` VALUES (293, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:09:31');
INSERT INTO `sys_logininfor` VALUES (294, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:09:48');
INSERT INTO `sys_logininfor` VALUES (295, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:09:53');
INSERT INTO `sys_logininfor` VALUES (296, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:13:57');
INSERT INTO `sys_logininfor` VALUES (297, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:14:07');
INSERT INTO `sys_logininfor` VALUES (298, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:15:23');
INSERT INTO `sys_logininfor` VALUES (299, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:15:43');
INSERT INTO `sys_logininfor` VALUES (300, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:15:49');
INSERT INTO `sys_logininfor` VALUES (301, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:15:57');
INSERT INTO `sys_logininfor` VALUES (302, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:16:03');
INSERT INTO `sys_logininfor` VALUES (303, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:16:10');
INSERT INTO `sys_logininfor` VALUES (304, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:16:12');
INSERT INTO `sys_logininfor` VALUES (305, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:16:28');
INSERT INTO `sys_logininfor` VALUES (306, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:16:45');
INSERT INTO `sys_logininfor` VALUES (307, 'sys admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:16:55');
INSERT INTO `sys_logininfor` VALUES (308, 'sys admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:20:36');
INSERT INTO `sys_logininfor` VALUES (309, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:20:38');
INSERT INTO `sys_logininfor` VALUES (310, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:20:42');
INSERT INTO `sys_logininfor` VALUES (311, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:25:33');
INSERT INTO `sys_logininfor` VALUES (312, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:25:36');
INSERT INTO `sys_logininfor` VALUES (313, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:26:05');
INSERT INTO `sys_logininfor` VALUES (314, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:26:12');
INSERT INTO `sys_logininfor` VALUES (315, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:26:18');
INSERT INTO `sys_logininfor` VALUES (316, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:26:20');
INSERT INTO `sys_logininfor` VALUES (317, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:26:27');
INSERT INTO `sys_logininfor` VALUES (318, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:26:58');
INSERT INTO `sys_logininfor` VALUES (319, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:27:07');
INSERT INTO `sys_logininfor` VALUES (320, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:27:11');
INSERT INTO `sys_logininfor` VALUES (321, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:27:16');
INSERT INTO `sys_logininfor` VALUES (322, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:28:19');
INSERT INTO `sys_logininfor` VALUES (323, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:28:26');
INSERT INTO `sys_logininfor` VALUES (324, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:28:39');
INSERT INTO `sys_logininfor` VALUES (325, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:28:56');
INSERT INTO `sys_logininfor` VALUES (326, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:29:05');
INSERT INTO `sys_logininfor` VALUES (327, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:29:11');
INSERT INTO `sys_logininfor` VALUES (328, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:31:34');
INSERT INTO `sys_logininfor` VALUES (329, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '验证码已失效', '2026-01-26 06:34:00');
INSERT INTO `sys_logininfor` VALUES (330, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:34:03');
INSERT INTO `sys_logininfor` VALUES (331, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:34:07');
INSERT INTO `sys_logininfor` VALUES (332, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '验证码错误', '2026-01-26 06:34:23');
INSERT INTO `sys_logininfor` VALUES (333, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:34:26');
INSERT INTO `sys_logininfor` VALUES (334, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:34:30');
INSERT INTO `sys_logininfor` VALUES (335, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '验证码已失效', '2026-01-26 06:37:18');
INSERT INTO `sys_logininfor` VALUES (336, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:37:21');
INSERT INTO `sys_logininfor` VALUES (337, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:37:32');
INSERT INTO `sys_logininfor` VALUES (338, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '验证码错误', '2026-01-26 06:38:51');
INSERT INTO `sys_logininfor` VALUES (339, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:38:55');
INSERT INTO `sys_logininfor` VALUES (340, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:41:40');
INSERT INTO `sys_logininfor` VALUES (341, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:41:51');
INSERT INTO `sys_logininfor` VALUES (342, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:41:55');
INSERT INTO `sys_logininfor` VALUES (343, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:42:00');
INSERT INTO `sys_logininfor` VALUES (344, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:42:42');
INSERT INTO `sys_logininfor` VALUES (345, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:42:49');
INSERT INTO `sys_logininfor` VALUES (346, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:42:59');
INSERT INTO `sys_logininfor` VALUES (347, 'sys admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:43:08');
INSERT INTO `sys_logininfor` VALUES (348, 'sys admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:43:17');
INSERT INTO `sys_logininfor` VALUES (349, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:43:28');
INSERT INTO `sys_logininfor` VALUES (350, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:43:57');
INSERT INTO `sys_logininfor` VALUES (351, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '用户不存在/密码错误', '2026-01-26 06:44:06');
INSERT INTO `sys_logininfor` VALUES (352, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:44:13');
INSERT INTO `sys_logininfor` VALUES (353, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 06:50:58');
INSERT INTO `sys_logininfor` VALUES (354, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '验证码已失效', '2026-01-26 06:54:21');
INSERT INTO `sys_logininfor` VALUES (355, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 06:54:26');
INSERT INTO `sys_logininfor` VALUES (356, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 07:15:15');
INSERT INTO `sys_logininfor` VALUES (357, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '验证码错误', '2026-01-26 07:15:22');
INSERT INTO `sys_logininfor` VALUES (358, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 07:15:26');
INSERT INTO `sys_logininfor` VALUES (359, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 07:18:28');
INSERT INTO `sys_logininfor` VALUES (360, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 07:20:00');
INSERT INTO `sys_logininfor` VALUES (361, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 07:20:04');
INSERT INTO `sys_logininfor` VALUES (362, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 07:20:13');
INSERT INTO `sys_logininfor` VALUES (363, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 07:20:23');
INSERT INTO `sys_logininfor` VALUES (364, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 07:20:32');
INSERT INTO `sys_logininfor` VALUES (365, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 07:20:41');
INSERT INTO `sys_logininfor` VALUES (366, 'sys admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 07:20:51');
INSERT INTO `sys_logininfor` VALUES (367, 'sys admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 07:20:59');
INSERT INTO `sys_logininfor` VALUES (368, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 07:40:01');
INSERT INTO `sys_logininfor` VALUES (369, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 12:23:23');
INSERT INTO `sys_logininfor` VALUES (370, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-01-26 12:23:31');
INSERT INTO `sys_logininfor` VALUES (371, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '用户不存在/密码错误', '2026-01-26 12:23:46');
INSERT INTO `sys_logininfor` VALUES (372, 'admin', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '登录成功', '2026-01-26 12:40:12');
INSERT INTO `sys_logininfor` VALUES (373, 'admin', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '退出成功', '2026-01-26 12:40:37');
INSERT INTO `sys_logininfor` VALUES (374, 'student', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '登录成功', '2026-01-26 12:41:11');
INSERT INTO `sys_logininfor` VALUES (375, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 12:41:23');
INSERT INTO `sys_logininfor` VALUES (376, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-26 12:41:40');
INSERT INTO `sys_logininfor` VALUES (377, 'student', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '退出成功', '2026-01-26 13:01:15');
INSERT INTO `sys_logininfor` VALUES (378, 'student', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '登录成功', '2026-01-26 13:01:34');
INSERT INTO `sys_logininfor` VALUES (379, 'student', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-01-26 13:02:02');
INSERT INTO `sys_logininfor` VALUES (380, 'student', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '退出成功', '2026-01-26 13:02:12');
INSERT INTO `sys_logininfor` VALUES (381, 'student', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '登录成功', '2026-01-26 13:02:26');
INSERT INTO `sys_logininfor` VALUES (382, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-27 10:12:48');
INSERT INTO `sys_logininfor` VALUES (383, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '验证码错误', '2026-01-27 10:12:51');
INSERT INTO `sys_logininfor` VALUES (384, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-27 10:13:19');
INSERT INTO `sys_logininfor` VALUES (385, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-27 10:26:24');
INSERT INTO `sys_logininfor` VALUES (386, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-01-27 11:11:57');
INSERT INTO `sys_logininfor` VALUES (387, 'admin', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '0', '登录成功', '2026-01-28 21:48:12');
INSERT INTO `sys_logininfor` VALUES (388, 'admin', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '0', '退出成功', '2026-01-28 21:48:37');
INSERT INTO `sys_logininfor` VALUES (389, 'test01', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '0', '注册成功', '2026-01-28 21:48:51');
INSERT INTO `sys_logininfor` VALUES (390, 'test01', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '0', '登录成功', '2026-01-28 21:49:10');
INSERT INTO `sys_logininfor` VALUES (391, 'test01', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '0', '退出成功', '2026-01-28 22:18:31');
INSERT INTO `sys_logininfor` VALUES (392, 'st01', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '0', '注册成功', '2026-01-28 22:18:46');
INSERT INTO `sys_logininfor` VALUES (393, 'st01', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '0', '登录成功', '2026-01-28 22:19:06');
INSERT INTO `sys_logininfor` VALUES (394, 'st01', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '0', '登录成功', '2026-01-28 23:16:17');
INSERT INTO `sys_logininfor` VALUES (395, 'st01', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '0', '登录成功', '2026-01-29 00:04:40');
INSERT INTO `sys_logininfor` VALUES (396, 'st01', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '0', '登录成功', '2026-01-29 08:43:37');
INSERT INTO `sys_logininfor` VALUES (397, 'st01', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '0', '登录成功', '2026-01-29 08:54:42');
INSERT INTO `sys_logininfor` VALUES (398, 'st01', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '0', '登录成功', '2026-01-29 13:11:39');
INSERT INTO `sys_logininfor` VALUES (399, 'st01', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '0', '退出成功', '2026-01-29 13:20:13');
INSERT INTO `sys_logininfor` VALUES (400, 'st02', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '0', '注册成功', '2026-01-29 13:20:26');
INSERT INTO `sys_logininfor` VALUES (401, 'st02', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '0', '登录成功', '2026-01-29 13:20:41');
INSERT INTO `sys_logininfor` VALUES (402, 'st02', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '0', '退出成功', '2026-01-29 13:44:05');
INSERT INTO `sys_logininfor` VALUES (403, 'st01', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '1', '验证码错误', '2026-01-29 13:44:10');
INSERT INTO `sys_logininfor` VALUES (404, 'st01', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '0', '登录成功', '2026-01-29 13:44:14');
INSERT INTO `sys_logininfor` VALUES (405, 'st01', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '0', '退出成功', '2026-01-29 13:59:12');
INSERT INTO `sys_logininfor` VALUES (406, 'admin', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '0', '登录成功', '2026-01-29 13:59:21');
INSERT INTO `sys_logininfor` VALUES (407, 'admin', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '0', '退出成功', '2026-01-29 13:59:28');
INSERT INTO `sys_logininfor` VALUES (408, 'st01', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '0', '登录成功', '2026-01-29 13:59:41');
INSERT INTO `sys_logininfor` VALUES (409, 'st01', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '0', '退出成功', '2026-01-29 14:14:17');
INSERT INTO `sys_logininfor` VALUES (410, 'st02', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '0', '登录成功', '2026-01-29 14:14:21');
INSERT INTO `sys_logininfor` VALUES (411, 'st02', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '1', '验证码错误', '2026-01-29 18:32:36');
INSERT INTO `sys_logininfor` VALUES (412, 'st02', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '1', '验证码错误', '2026-01-29 18:32:40');
INSERT INTO `sys_logininfor` VALUES (413, 'st02', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '0', '登录成功', '2026-01-29 18:32:45');
INSERT INTO `sys_logininfor` VALUES (414, 'st02', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '0', '退出成功', '2026-01-29 19:05:18');
INSERT INTO `sys_logininfor` VALUES (415, 'st01', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '0', '登录成功', '2026-01-29 19:05:25');
INSERT INTO `sys_logininfor` VALUES (416, 'st01', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '0', '退出成功', '2026-01-29 19:08:27');
INSERT INTO `sys_logininfor` VALUES (417, 'st01', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '0', '登录成功', '2026-01-30 08:04:50');
INSERT INTO `sys_logininfor` VALUES (418, 'admin', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '0', '登录成功', '2026-01-31 20:05:46');
INSERT INTO `sys_logininfor` VALUES (419, 'admin', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '0', '登录成功', '2026-01-31 20:42:45');
INSERT INTO `sys_logininfor` VALUES (420, 'tc_001', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '0', '登录成功', '2026-01-31 20:58:17');
INSERT INTO `sys_logininfor` VALUES (421, 'admin', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '0', '登录成功', '2026-01-31 21:53:49');
INSERT INTO `sys_logininfor` VALUES (422, 't_01', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '1', '用户不存在/密码错误', '2026-02-01 10:01:02');
INSERT INTO `sys_logininfor` VALUES (423, 'tc_001', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '0', '登录成功', '2026-02-01 10:01:24');
INSERT INTO `sys_logininfor` VALUES (424, 'admin', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '1', '验证码已失效', '2026-02-01 10:42:45');
INSERT INTO `sys_logininfor` VALUES (425, 'admin', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '0', '登录成功', '2026-02-01 10:42:47');
INSERT INTO `sys_logininfor` VALUES (426, 'st01', '127.0.0.1', '内网IP', 'Safari 26.2', 'Mac OS >=10.15.7', '0', '登录成功', '2026-02-01 10:52:45');
INSERT INTO `sys_logininfor` VALUES (427, 'st01', '127.0.0.1', '内网IP', 'Safari 26.2', 'Mac OS >=10.15.7', '0', '退出成功', '2026-02-01 11:22:00');
INSERT INTO `sys_logininfor` VALUES (428, 'st02', '127.0.0.1', '内网IP', 'Safari 26.2', 'Mac OS >=10.15.7', '0', '登录成功', '2026-02-01 11:22:10');
INSERT INTO `sys_logininfor` VALUES (429, 'st02', '127.0.0.1', '内网IP', 'Safari 26.2', 'Mac OS >=10.15.7', '0', '退出成功', '2026-02-01 12:00:11');
INSERT INTO `sys_logininfor` VALUES (430, 'comp_admin', '127.0.0.1', '内网IP', 'Safari 26.2', 'Mac OS >=10.15.7', '0', '登录成功', '2026-02-01 12:00:17');
INSERT INTO `sys_logininfor` VALUES (431, 'tc_001', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '0', '退出成功', '2026-02-01 12:03:02');
INSERT INTO `sys_logininfor` VALUES (432, 'tc_002', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '1', '用户不存在/密码错误', '2026-02-01 12:03:26');
INSERT INTO `sys_logininfor` VALUES (433, 'tc_002', '127.0.0.1', '内网IP', 'Chrome 144', 'Mac OS >=10.15.7', '0', '登录成功', '2026-02-01 12:03:41');
INSERT INTO `sys_logininfor` VALUES (434, 'comp_admin', '127.0.0.1', '内网IP', 'Safari 26.2', 'Mac OS >=10.15.7', '0', '退出成功', '2026-02-01 12:10:27');
INSERT INTO `sys_logininfor` VALUES (435, 'st01', '127.0.0.1', '内网IP', 'Safari 26.2', 'Mac OS >=10.15.7', '0', '登录成功', '2026-02-01 12:10:36');
INSERT INTO `sys_logininfor` VALUES (436, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-01 13:38:01');
INSERT INTO `sys_logininfor` VALUES (437, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-01 13:38:44');
INSERT INTO `sys_logininfor` VALUES (438, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '用户不存在/密码错误', '2026-02-01 13:38:53');
INSERT INTO `sys_logininfor` VALUES (439, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-01 13:39:38');
INSERT INTO `sys_logininfor` VALUES (440, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-01 13:48:24');
INSERT INTO `sys_logininfor` VALUES (441, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-01 13:48:37');
INSERT INTO `sys_logininfor` VALUES (442, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-01 13:48:42');
INSERT INTO `sys_logininfor` VALUES (443, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-01 13:48:58');
INSERT INTO `sys_logininfor` VALUES (444, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-01 13:49:36');
INSERT INTO `sys_logininfor` VALUES (445, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '验证码错误', '2026-02-01 13:50:02');
INSERT INTO `sys_logininfor` VALUES (446, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-01 13:50:08');
INSERT INTO `sys_logininfor` VALUES (447, 'teacher123', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '用户不存在/密码错误', '2026-02-01 13:51:08');
INSERT INTO `sys_logininfor` VALUES (448, 'teacher123', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '验证码错误', '2026-02-01 13:51:09');
INSERT INTO `sys_logininfor` VALUES (449, 'teacher123', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '用户不存在/密码错误', '2026-02-01 13:52:17');
INSERT INTO `sys_logininfor` VALUES (450, 'teacher123', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '验证码错误', '2026-02-01 13:52:24');
INSERT INTO `sys_logininfor` VALUES (451, 'teacher123', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '验证码错误', '2026-02-01 13:52:29');
INSERT INTO `sys_logininfor` VALUES (452, 'teacher123', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '验证码错误', '2026-02-01 13:52:36');
INSERT INTO `sys_logininfor` VALUES (453, 'teacher123', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '验证码错误', '2026-02-01 13:52:42');
INSERT INTO `sys_logininfor` VALUES (454, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-01 13:52:58');
INSERT INTO `sys_logininfor` VALUES (455, 'teacher123', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '用户不存在/密码错误', '2026-02-01 13:53:03');
INSERT INTO `sys_logininfor` VALUES (456, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-01 13:53:31');
INSERT INTO `sys_logininfor` VALUES (457, 'teacher_001', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '验证码已失效', '2026-02-01 13:59:11');
INSERT INTO `sys_logininfor` VALUES (458, 'teacher_001', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-01 13:59:16');
INSERT INTO `sys_logininfor` VALUES (459, 'teacher_001', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-01 14:00:55');
INSERT INTO `sys_logininfor` VALUES (460, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '验证码错误', '2026-02-01 14:01:05');
INSERT INTO `sys_logininfor` VALUES (461, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-01 14:01:11');
INSERT INTO `sys_logininfor` VALUES (462, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-01 14:21:33');
INSERT INTO `sys_logininfor` VALUES (463, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-01 14:21:45');
INSERT INTO `sys_logininfor` VALUES (464, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-01 14:28:01');
INSERT INTO `sys_logininfor` VALUES (465, 'student01', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '用户不存在/密码错误', '2026-02-01 14:28:10');
INSERT INTO `sys_logininfor` VALUES (466, 'student0201', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '注册成功', '2026-02-01 14:28:45');
INSERT INTO `sys_logininfor` VALUES (467, 'student0201', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-01 14:29:24');
INSERT INTO `sys_logininfor` VALUES (468, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-01 14:37:34');
INSERT INTO `sys_logininfor` VALUES (469, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-01 14:38:46');
INSERT INTO `sys_logininfor` VALUES (470, 'student0201', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-01 14:39:02');
INSERT INTO `sys_logininfor` VALUES (471, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-01 16:05:38');
INSERT INTO `sys_logininfor` VALUES (472, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-01 16:13:44');
INSERT INTO `sys_logininfor` VALUES (473, 'student0201', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-01 16:14:00');
INSERT INTO `sys_logininfor` VALUES (474, 'student0201', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-01 16:30:00');
INSERT INTO `sys_logininfor` VALUES (475, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-01 16:32:24');
INSERT INTO `sys_logininfor` VALUES (476, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '验证码错误', '2026-02-01 16:32:54');
INSERT INTO `sys_logininfor` VALUES (477, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-01 16:32:58');
INSERT INTO `sys_logininfor` VALUES (478, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-01 16:34:08');
INSERT INTO `sys_logininfor` VALUES (479, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-01 16:34:16');
INSERT INTO `sys_logininfor` VALUES (480, 'sys admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-01 16:36:21');
INSERT INTO `sys_logininfor` VALUES (481, 'sys admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-01 16:40:07');
INSERT INTO `sys_logininfor` VALUES (482, 'sys admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-01 16:46:19');
INSERT INTO `sys_logininfor` VALUES (483, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '验证码已失效', '2026-02-01 18:26:48');
INSERT INTO `sys_logininfor` VALUES (484, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-01 18:26:49');
INSERT INTO `sys_logininfor` VALUES (485, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-01 19:21:35');
INSERT INTO `sys_logininfor` VALUES (486, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '验证码错误', '2026-02-01 23:27:50');
INSERT INTO `sys_logininfor` VALUES (487, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-01 23:58:30');
INSERT INTO `sys_logininfor` VALUES (488, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-02 00:01:36');
INSERT INTO `sys_logininfor` VALUES (489, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-02 00:03:42');
INSERT INTO `sys_logininfor` VALUES (490, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-02 00:03:53');
INSERT INTO `sys_logininfor` VALUES (491, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-02 00:09:42');
INSERT INTO `sys_logininfor` VALUES (492, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-02 00:09:48');
INSERT INTO `sys_logininfor` VALUES (493, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '验证码错误', '2026-02-02 00:12:28');
INSERT INTO `sys_logininfor` VALUES (494, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-02 00:12:33');
INSERT INTO `sys_logininfor` VALUES (495, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-02 00:18:49');
INSERT INTO `sys_logininfor` VALUES (496, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-02 00:35:48');
INSERT INTO `sys_logininfor` VALUES (497, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-02 00:43:58');
INSERT INTO `sys_logininfor` VALUES (498, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-02 00:58:47');
INSERT INTO `sys_logininfor` VALUES (499, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-02 01:03:15');
INSERT INTO `sys_logininfor` VALUES (500, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-02 01:06:57');
INSERT INTO `sys_logininfor` VALUES (501, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-02 01:07:02');
INSERT INTO `sys_logininfor` VALUES (502, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-02 01:08:49');
INSERT INTO `sys_logininfor` VALUES (503, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-02 01:09:04');
INSERT INTO `sys_logininfor` VALUES (504, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-02 01:10:11');
INSERT INTO `sys_logininfor` VALUES (505, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-02 01:10:39');
INSERT INTO `sys_logininfor` VALUES (506, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-02 01:11:19');
INSERT INTO `sys_logininfor` VALUES (507, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-02 01:11:31');
INSERT INTO `sys_logininfor` VALUES (508, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-02 01:12:39');
INSERT INTO `sys_logininfor` VALUES (509, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-02 01:12:54');
INSERT INTO `sys_logininfor` VALUES (510, 'admin', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '登录成功', '2026-02-02 01:33:40');
INSERT INTO `sys_logininfor` VALUES (511, 'admin', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '退出成功', '2026-02-02 01:35:35');
INSERT INTO `sys_logininfor` VALUES (512, 'student', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '1', '验证码错误', '2026-02-02 01:35:42');
INSERT INTO `sys_logininfor` VALUES (513, 'student', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '登录成功', '2026-02-02 01:35:48');
INSERT INTO `sys_logininfor` VALUES (514, 'student', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '退出成功', '2026-02-02 01:36:44');
INSERT INTO `sys_logininfor` VALUES (515, 'teacher', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '登录成功', '2026-02-02 01:37:01');
INSERT INTO `sys_logininfor` VALUES (516, 'teacher', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '退出成功', '2026-02-02 01:37:28');
INSERT INTO `sys_logininfor` VALUES (517, 'student', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '登录成功', '2026-02-02 01:37:38');
INSERT INTO `sys_logininfor` VALUES (518, 'student', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '退出成功', '2026-02-02 01:44:25');
INSERT INTO `sys_logininfor` VALUES (519, 'admin', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '登录成功', '2026-02-02 01:44:30');
INSERT INTO `sys_logininfor` VALUES (520, 'admin', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '退出成功', '2026-02-02 01:44:39');
INSERT INTO `sys_logininfor` VALUES (521, 'student', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '登录成功', '2026-02-02 01:44:46');
INSERT INTO `sys_logininfor` VALUES (522, 'student', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '退出成功', '2026-02-02 01:46:41');
INSERT INTO `sys_logininfor` VALUES (523, 'student', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '登录成功', '2026-02-02 01:48:01');
INSERT INTO `sys_logininfor` VALUES (524, 'student', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '退出成功', '2026-02-02 01:51:54');
INSERT INTO `sys_logininfor` VALUES (525, 'admin', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '登录成功', '2026-02-02 01:52:08');
INSERT INTO `sys_logininfor` VALUES (526, 'student', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '登录成功', '2026-02-02 02:13:25');
INSERT INTO `sys_logininfor` VALUES (527, 'student', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '退出成功', '2026-02-02 02:14:24');
INSERT INTO `sys_logininfor` VALUES (528, 'admin', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '登录成功', '2026-02-02 02:14:34');
INSERT INTO `sys_logininfor` VALUES (529, 'admin', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '退出成功', '2026-02-02 02:16:40');
INSERT INTO `sys_logininfor` VALUES (530, 'teacher', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '登录成功', '2026-02-02 02:16:51');
INSERT INTO `sys_logininfor` VALUES (531, 'teacher', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '退出成功', '2026-02-02 02:18:06');
INSERT INTO `sys_logininfor` VALUES (532, 'admin', '182.118.237.161', 'XX XX', 'WeChat 7.0.20.1781', 'Windows10', '0', '登录成功', '2026-02-02 09:54:47');
INSERT INTO `sys_logininfor` VALUES (533, 'admin', '113.57.110.53', 'XX XX', 'Chrome 144', 'Mac OS >=10.15.7', '0', '登录成功', '2026-02-02 09:55:14');
INSERT INTO `sys_logininfor` VALUES (534, 'admin', '182.118.237.161', 'XX XX', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-02 09:55:42');
INSERT INTO `sys_logininfor` VALUES (535, 'admin', '182.118.237.161', 'XX XX', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-02 09:57:32');
INSERT INTO `sys_logininfor` VALUES (536, 'student', '182.118.237.161', 'XX XX', 'Edge 144', 'Windows >=10', '1', '用户不存在/密码错误', '2026-02-02 09:57:49');
INSERT INTO `sys_logininfor` VALUES (537, 'student', '182.118.237.161', 'XX XX', 'Edge 144', 'Windows >=10', '1', '用户不存在/密码错误', '2026-02-02 09:57:59');
INSERT INTO `sys_logininfor` VALUES (538, 'student', '219.157.149.39', 'XX XX', 'WeChat 7.0.20.1781', 'Windows10', '1', '用户不存在/密码错误', '2026-02-02 12:03:34');
INSERT INTO `sys_logininfor` VALUES (539, 'st01', '219.157.149.39', 'XX XX', 'WeChat 7.0.20.1781', 'Windows10', '0', '登录成功', '2026-02-02 12:03:47');
INSERT INTO `sys_logininfor` VALUES (540, 'st01', '219.157.149.39', 'XX XX', 'WeChat 7.0.20.1781', 'Windows10', '0', '退出成功', '2026-02-02 12:04:04');
INSERT INTO `sys_logininfor` VALUES (541, 'tc01', '219.157.149.39', 'XX XX', 'WeChat 7.0.20.1781', 'Windows10', '1', '用户不存在/密码错误', '2026-02-02 12:04:15');
INSERT INTO `sys_logininfor` VALUES (542, 'tc01', '219.157.149.39', 'XX XX', 'WeChat 7.0.20.1781', 'Windows10', '1', '用户不存在/密码错误', '2026-02-02 12:04:20');
INSERT INTO `sys_logininfor` VALUES (543, 'teacher', '219.157.149.39', 'XX XX', 'WeChat 7.0.20.1781', 'Windows10', '0', '登录成功', '2026-02-02 12:04:27');
INSERT INTO `sys_logininfor` VALUES (544, 'teacher', '219.157.149.39', 'XX XX', 'WeChat 7.0.20.1781', 'Windows10', '0', '退出成功', '2026-02-02 12:04:31');
INSERT INTO `sys_logininfor` VALUES (545, 'admin', '219.157.149.39', 'XX XX', 'WeChat 7.0.20.1781', 'Windows10', '0', '登录成功', '2026-02-02 12:04:39');
INSERT INTO `sys_logininfor` VALUES (546, 'admin', '182.118.237.161', 'XX XX', 'WeChat 7.0.20.1781', 'Windows10', '0', '登录成功', '2026-02-02 13:11:27');
INSERT INTO `sys_logininfor` VALUES (547, 'admin', '182.118.237.161', 'XX XX', 'WeChat 7.0.20.1781', 'Windows10', '0', '退出成功', '2026-02-02 13:11:38');
INSERT INTO `sys_logininfor` VALUES (548, 'student', '182.118.237.161', 'XX XX', 'WeChat 7.0.20.1781', 'Windows10', '1', '用户不存在/密码错误', '2026-02-02 13:11:50');
INSERT INTO `sys_logininfor` VALUES (549, 'teacher', '182.118.237.161', 'XX XX', 'WeChat 7.0.20.1781', 'Windows10', '0', '登录成功', '2026-02-02 13:12:12');
INSERT INTO `sys_logininfor` VALUES (550, 'teacher', '182.118.237.161', 'XX XX', 'WeChat 7.0.20.1781', 'Windows10', '0', '退出成功', '2026-02-02 13:12:30');
INSERT INTO `sys_logininfor` VALUES (551, 'student22', '182.118.237.161', 'XX XX', 'WeChat 7.0.20.1781', 'Windows10', '0', '注册成功', '2026-02-02 13:13:04');
INSERT INTO `sys_logininfor` VALUES (552, 'student22', '182.118.237.161', 'XX XX', 'Edge 144', 'Windows >=10', '1', '验证码错误', '2026-02-02 13:13:55');
INSERT INTO `sys_logininfor` VALUES (553, 'student22', '182.118.237.161', 'XX XX', 'Edge 144', 'Windows >=10', '1', '用户不存在/密码错误', '2026-02-02 13:13:59');
INSERT INTO `sys_logininfor` VALUES (554, 'student22', '182.118.237.161', 'XX XX', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-02 13:14:08');
INSERT INTO `sys_logininfor` VALUES (555, 'student', '120.219.112.110', 'XX XX', 'WeChat 8.0.68', 'iOS 18.5', '1', '用户不存在/密码错误', '2026-02-02 13:23:29');
INSERT INTO `sys_logininfor` VALUES (556, 'student', '120.219.112.110', 'XX XX', 'WeChat 8.0.68', 'iOS 18.5', '1', '用户不存在/密码错误', '2026-02-02 13:23:52');
INSERT INTO `sys_logininfor` VALUES (557, 'admin', '171.10.185.47', 'XX XX', 'WeChat 8.0.66.2980', 'Android 15', '0', '登录成功', '2026-02-02 13:25:18');
INSERT INTO `sys_logininfor` VALUES (558, 'stu01', '120.219.112.110', 'XX XX', 'WeChat 8.0.68', 'iOS 18.5', '1', '用户不存在/密码错误', '2026-02-02 13:25:19');
INSERT INTO `sys_logininfor` VALUES (559, '20250003', '223.88.237.155', 'XX XX', 'Chrome 97.0.4692.98', 'Windows 10.0', '1', '用户不存在/密码错误', '2026-02-02 13:25:23');
INSERT INTO `sys_logininfor` VALUES (560, 'admin', '171.10.185.47', 'XX XX', 'WeChat 8.0.66.2980', 'Android 15', '0', '退出成功', '2026-02-02 13:25:23');
INSERT INTO `sys_logininfor` VALUES (561, '20250003', '223.88.237.155', 'XX XX', 'Chrome 97.0.4692.98', 'Windows 10.0', '1', '用户不存在/密码错误', '2026-02-02 13:25:28');
INSERT INTO `sys_logininfor` VALUES (562, 'st01', '120.219.112.110', 'XX XX', 'WeChat 8.0.68', 'iOS 18.5', '1', '用户不存在/密码错误', '2026-02-02 13:25:41');
INSERT INTO `sys_logininfor` VALUES (563, 'student', '171.10.185.47', 'XX XX', 'WeChat 8.0.66.2980', 'Android 15', '1', '用户不存在/密码错误', '2026-02-02 13:25:41');
INSERT INTO `sys_logininfor` VALUES (564, 'st01', '120.219.112.110', 'XX XX', 'WeChat 8.0.68', 'iOS 18.5', '0', '登录成功', '2026-02-02 13:25:51');
INSERT INTO `sys_logininfor` VALUES (565, 'student', '223.88.237.155', 'XX XX', 'Chrome 97.0.4692.98', 'Windows 10.0', '1', '用户不存在/密码错误', '2026-02-02 13:26:00');
INSERT INTO `sys_logininfor` VALUES (566, '20250003', '223.88.237.155', 'XX XX', 'Chrome 97.0.4692.98', 'Windows 10.0', '0', '注册成功', '2026-02-02 13:26:38');
INSERT INTO `sys_logininfor` VALUES (567, '20250003', '223.88.237.155', 'XX XX', 'Chrome 97.0.4692.98', 'Windows 10.0', '0', '登录成功', '2026-02-02 13:27:51');
INSERT INTO `sys_logininfor` VALUES (568, 'sys admin', '39.163.20.3', 'XX XX', 'WeChat 8.0.68', 'iOS 18.7', '0', '登录成功', '2026-02-02 13:35:12');
INSERT INTO `sys_logininfor` VALUES (569, 'sys admin', '39.163.20.3', 'XX XX', 'WeChat 8.0.68', 'iOS 18.7', '0', '退出成功', '2026-02-02 13:35:20');
INSERT INTO `sys_logininfor` VALUES (570, 'student', '39.163.20.3', 'XX XX', 'WeChat 8.0.68', 'iOS 18.7', '1', '用户不存在/密码错误', '2026-02-02 13:35:32');
INSERT INTO `sys_logininfor` VALUES (571, 'student', '39.163.20.3', 'XX XX', 'WeChat 8.0.68', 'iOS 18.7', '1', '密码输入错误5次，帐户锁定10分钟', '2026-02-02 13:35:42');
INSERT INTO `sys_logininfor` VALUES (572, 'stu-01', '171.10.185.47', 'XX XX', 'WeChat 8.0.66.2980', 'Android 15', '1', '用户不存在/密码错误', '2026-02-02 13:51:39');
INSERT INTO `sys_logininfor` VALUES (573, 'sys-admin', '171.10.185.47', 'XX XX', 'WeChat 8.0.66.2980', 'Android 15', '1', '用户不存在/密码错误', '2026-02-02 13:52:09');
INSERT INTO `sys_logininfor` VALUES (574, 'admin', '182.118.255.230', 'XX XX', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-03 02:28:37');
INSERT INTO `sys_logininfor` VALUES (575, 'admin', '182.118.255.230', 'XX XX', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-03 02:28:43');
INSERT INTO `sys_logininfor` VALUES (576, 'student', '182.118.255.230', 'XX XX', 'Edge 144', 'Windows >=10', '1', '用户不存在/密码错误', '2026-02-03 02:28:59');
INSERT INTO `sys_logininfor` VALUES (577, 'admin', '182.118.255.230', 'XX XX', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-03 03:01:33');
INSERT INTO `sys_logininfor` VALUES (578, 'admin', '182.118.255.230', 'XX XX', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-03 03:01:41');
INSERT INTO `sys_logininfor` VALUES (579, 'student', '182.118.255.230', 'XX XX', 'Edge 144', 'Windows >=10', '1', '用户不存在/密码错误', '2026-02-03 03:01:50');
INSERT INTO `sys_logininfor` VALUES (580, 'teacher', '182.118.255.230', 'XX XX', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-03 03:02:13');
INSERT INTO `sys_logininfor` VALUES (581, 'teacher', '182.118.255.230', 'XX XX', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-03 03:02:25');
INSERT INTO `sys_logininfor` VALUES (582, 'st01', '182.118.255.230', 'XX XX', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-03 03:02:34');
INSERT INTO `sys_logininfor` VALUES (583, 'admin', '182.118.255.230', 'XX XX', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-03 05:18:12');
INSERT INTO `sys_logininfor` VALUES (584, 'admin', '182.118.255.230', 'XX XX', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-03 05:18:17');
INSERT INTO `sys_logininfor` VALUES (585, 'st01', '182.118.255.230', 'XX XX', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-03 05:18:24');
INSERT INTO `sys_logininfor` VALUES (586, 'st01', '182.118.255.230', 'XX XX', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-03 06:34:38');
INSERT INTO `sys_logininfor` VALUES (587, 'admin', '106.46.40.162', 'XX XX', 'WeChat 8.0.67.3000', 'Android 16', '0', '登录成功', '2026-02-03 06:50:53');
INSERT INTO `sys_logininfor` VALUES (588, 'admin', '106.46.40.162', 'XX XX', 'WeChat 7.0.20.1781', 'Windows10', '0', '登录成功', '2026-02-03 06:51:31');
INSERT INTO `sys_logininfor` VALUES (589, 'admin', '106.46.40.162', 'XX XX', 'WeChat 7.0.20.1781', 'Windows10', '0', '退出成功', '2026-02-03 06:51:50');
INSERT INTO `sys_logininfor` VALUES (590, 'st01', '106.46.40.162', 'XX XX', 'WeChat 7.0.20.1781', 'Windows10', '0', '登录成功', '2026-02-03 06:52:05');
INSERT INTO `sys_logininfor` VALUES (591, 'st01', '182.118.255.230', 'XX XX', 'Chrome 144', 'Windows10', '0', '登录成功', '2026-02-03 06:53:29');
INSERT INTO `sys_logininfor` VALUES (592, 'admin', '106.46.40.162', 'XX XX', 'WeChat 8.0.67.3000', 'Android 16', '0', '退出成功', '2026-02-03 06:57:19');
INSERT INTO `sys_logininfor` VALUES (593, 'st01', '106.46.40.162', 'XX XX', 'WeChat 7.0.20.1781', 'Windows10', '0', '退出成功', '2026-02-03 06:57:38');
INSERT INTO `sys_logininfor` VALUES (594, 'st01', '182.118.255.230', 'XX XX', 'Chrome 144', 'Windows10', '0', '登录成功', '2026-02-03 09:05:57');
INSERT INTO `sys_logininfor` VALUES (595, 'st01', '182.118.255.230', 'XX XX', 'Chrome 144', 'Windows10', '0', '退出成功', '2026-02-03 09:06:07');
INSERT INTO `sys_logininfor` VALUES (596, 'wwwang', '182.118.255.230', 'XX XX', 'Chrome 144', 'Windows10', '0', '注册成功', '2026-02-03 09:06:22');
INSERT INTO `sys_logininfor` VALUES (597, 'wwwang', '182.118.255.230', 'XX XX', 'Chrome 144', 'Windows10', '0', '登录成功', '2026-02-03 09:06:40');
INSERT INTO `sys_logininfor` VALUES (598, 'wwwang', '182.118.255.230', 'XX XX', 'Chrome 144', 'Windows10', '0', '退出成功', '2026-02-03 09:10:06');
INSERT INTO `sys_logininfor` VALUES (599, 'admin', '182.118.255.230', 'XX XX', 'Chrome 144', 'Windows10', '0', '登录成功', '2026-02-03 09:10:13');
INSERT INTO `sys_logininfor` VALUES (600, 'admin', '182.118.255.230', 'XX XX', 'Chrome 144', 'Windows10', '0', '退出成功', '2026-02-03 09:11:28');
INSERT INTO `sys_logininfor` VALUES (601, 'teacher01', '182.118.255.230', 'XX XX', 'Chrome 144', 'Windows10', '1', '用户不存在/密码错误', '2026-02-03 09:11:40');
INSERT INTO `sys_logininfor` VALUES (602, 'admin', '182.118.255.230', 'XX XX', 'Chrome 144', 'Windows10', '1', '用户不存在/密码错误', '2026-02-03 09:11:49');
INSERT INTO `sys_logininfor` VALUES (603, 'admin', '182.118.255.230', 'XX XX', 'Chrome 144', 'Windows10', '0', '登录成功', '2026-02-03 09:12:01');
INSERT INTO `sys_logininfor` VALUES (604, 'admin', '182.118.255.230', 'XX XX', 'Chrome 144', 'Windows10', '0', '退出成功', '2026-02-03 09:12:20');
INSERT INTO `sys_logininfor` VALUES (605, 'tc_001', '182.118.255.230', 'XX XX', 'Chrome 144', 'Windows10', '1', '验证码错误', '2026-02-03 09:12:27');
INSERT INTO `sys_logininfor` VALUES (606, 'tc_001', '182.118.255.230', 'XX XX', 'Chrome 144', 'Windows10', '0', '登录成功', '2026-02-03 09:12:34');
INSERT INTO `sys_logininfor` VALUES (607, 'tc_001', '182.118.255.230', 'XX XX', 'Chrome 144', 'Windows10', '0', '退出成功', '2026-02-03 09:28:20');
INSERT INTO `sys_logininfor` VALUES (608, 'st01', '182.118.255.230', 'XX XX', 'Chrome 144', 'Windows10', '1', '用户不存在/密码错误', '2026-02-03 09:28:28');
INSERT INTO `sys_logininfor` VALUES (609, 'st01', '182.118.255.230', 'XX XX', 'Chrome 144', 'Windows10', '1', '验证码错误', '2026-02-03 09:28:32');
INSERT INTO `sys_logininfor` VALUES (610, 'st01', '182.118.255.230', 'XX XX', 'Chrome 144', 'Windows10', '0', '登录成功', '2026-02-03 09:28:35');
INSERT INTO `sys_logininfor` VALUES (611, 'st01', '182.118.255.230', 'XX XX', 'Chrome 144', 'Windows10', '0', '退出成功', '2026-02-03 09:31:03');
INSERT INTO `sys_logininfor` VALUES (612, 'wwwang', '182.118.255.230', 'XX XX', 'Chrome 144', 'Windows10', '0', '登录成功', '2026-02-03 09:31:13');
INSERT INTO `sys_logininfor` VALUES (613, 'wwwang', '182.118.255.230', 'XX XX', 'Chrome 144', 'Windows10', '0', '退出成功', '2026-02-03 09:35:49');
INSERT INTO `sys_logininfor` VALUES (614, 'admin', '182.118.255.230', 'XX XX', 'Chrome 144', 'Windows10', '1', '用户不存在/密码错误', '2026-02-03 09:36:04');
INSERT INTO `sys_logininfor` VALUES (615, 'admin', '182.118.255.230', 'XX XX', 'Chrome 144', 'Windows10', '1', '用户不存在/密码错误', '2026-02-03 09:36:11');
INSERT INTO `sys_logininfor` VALUES (616, 'admin', '182.118.255.230', 'XX XX', 'Chrome 144', 'Windows10', '1', '验证码错误', '2026-02-03 09:36:12');
INSERT INTO `sys_logininfor` VALUES (617, 'admin', '182.118.255.230', 'XX XX', 'Chrome 144', 'Windows10', '1', '验证码错误', '2026-02-03 09:36:13');
INSERT INTO `sys_logininfor` VALUES (618, 'admin', '182.118.255.230', 'XX XX', 'Chrome 144', 'Windows10', '1', '用户不存在/密码错误', '2026-02-03 09:36:22');
INSERT INTO `sys_logininfor` VALUES (619, 'admin', '182.118.255.230', 'XX XX', 'Chrome 144', 'Windows10', '1', '验证码错误', '2026-02-03 09:36:24');
INSERT INTO `sys_logininfor` VALUES (620, 'admin', '182.118.255.230', 'XX XX', 'Chrome 144', 'Windows10', '0', '登录成功', '2026-02-03 09:36:35');
INSERT INTO `sys_logininfor` VALUES (621, 'admin', '182.118.255.230', 'XX XX', 'Chrome 144', 'Windows10', '0', '退出成功', '2026-02-03 09:36:57');
INSERT INTO `sys_logininfor` VALUES (622, 'te01', '182.118.255.230', 'XX XX', 'Chrome 144', 'Windows10', '1', '用户不存在/密码错误', '2026-02-03 09:37:19');
INSERT INTO `sys_logininfor` VALUES (623, 'admin', '182.118.255.230', 'XX XX', 'Chrome 144', 'Windows10', '1', '用户不存在/密码错误', '2026-02-03 09:37:27');
INSERT INTO `sys_logininfor` VALUES (624, 'admin', '182.118.255.230', 'XX XX', 'Chrome 144', 'Windows10', '1', '验证码错误', '2026-02-03 09:37:29');
INSERT INTO `sys_logininfor` VALUES (625, 'admin', '182.118.255.230', 'XX XX', 'Chrome 144', 'Windows10', '1', '验证码错误', '2026-02-03 09:37:30');
INSERT INTO `sys_logininfor` VALUES (626, 'admin', '182.118.255.230', 'XX XX', 'Chrome 144', 'Windows10', '1', '验证码错误', '2026-02-03 09:37:30');
INSERT INTO `sys_logininfor` VALUES (627, 'admin', '182.118.255.230', 'XX XX', 'Chrome 144', 'Windows10', '1', '用户不存在/密码错误', '2026-02-03 09:37:35');
INSERT INTO `sys_logininfor` VALUES (628, 'admin', '182.118.255.230', 'XX XX', 'Chrome 144', 'Windows10', '1', '用户不存在/密码错误', '2026-02-03 09:37:47');
INSERT INTO `sys_logininfor` VALUES (629, '20250003', '223.88.237.155', 'XX XX', 'Edge 144', 'Windows >=10', '1', '验证码已失效', '2026-02-03 09:47:15');
INSERT INTO `sys_logininfor` VALUES (630, '20250003', '223.88.237.155', 'XX XX', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-03 09:47:19');
INSERT INTO `sys_logininfor` VALUES (631, '20250003', '223.88.237.155', 'XX XX', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-03 09:50:06');
INSERT INTO `sys_logininfor` VALUES (632, 'st01', '223.88.237.155', 'XX XX', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-03 09:50:18');
INSERT INTO `sys_logininfor` VALUES (633, 'st01', '223.88.237.155', 'XX XX', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-03 09:56:57');
INSERT INTO `sys_logininfor` VALUES (634, 'admin', '223.88.237.155', 'XX XX', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-03 09:57:00');
INSERT INTO `sys_logininfor` VALUES (635, 'admin', '223.88.237.155', 'XX XX', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-03 10:01:20');
INSERT INTO `sys_logininfor` VALUES (636, 'tec001', '223.88.237.155', 'XX XX', 'Edge 144', 'Windows >=10', '1', '用户不存在/密码错误', '2026-02-03 10:01:34');
INSERT INTO `sys_logininfor` VALUES (637, 'tc_01', '223.88.237.155', 'XX XX', 'Edge 144', 'Windows >=10', '1', '用户不存在/密码错误', '2026-02-03 10:01:59');
INSERT INTO `sys_logininfor` VALUES (638, 'teacher01', '223.88.237.155', 'XX XX', 'Edge 144', 'Windows >=10', '1', '用户不存在/密码错误', '2026-02-03 10:02:21');
INSERT INTO `sys_logininfor` VALUES (639, 'admin', '223.88.237.155', 'XX XX', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-03 10:02:34');
INSERT INTO `sys_logininfor` VALUES (640, 'admin', '223.88.237.155', 'XX XX', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-03 10:03:07');
INSERT INTO `sys_logininfor` VALUES (641, 'tc_001', '223.88.237.155', 'XX XX', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-03 10:03:17');
INSERT INTO `sys_logininfor` VALUES (642, 'tc_001', '223.88.237.155', 'XX XX', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-03 13:57:53');
INSERT INTO `sys_logininfor` VALUES (643, 'student', '223.88.237.155', 'XX XX', 'Edge 144', 'Windows >=10', '1', '用户不存在/密码错误', '2026-02-03 15:17:08');
INSERT INTO `sys_logininfor` VALUES (644, '20250003', '223.88.237.155', 'XX XX', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-03 15:17:19');
INSERT INTO `sys_logininfor` VALUES (645, 'admin', '106.34.28.255', 'XX XX', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-04 02:49:42');
INSERT INTO `sys_logininfor` VALUES (646, 'admin', '106.34.28.255', 'XX XX', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-04 02:49:59');
INSERT INTO `sys_logininfor` VALUES (647, 'st01', '106.34.28.255', 'XX XX', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-04 02:50:04');
INSERT INTO `sys_logininfor` VALUES (648, 'wwwang', '182.118.255.230', 'XX XX', 'Chrome 144', 'Windows10', '0', '登录成功', '2026-02-04 03:38:52');
INSERT INTO `sys_logininfor` VALUES (649, 'student', '61.54.233.106', 'XX XX', 'WeChat 7.0.20.1781', 'Windows10', '1', '用户不存在/密码错误', '2026-02-04 03:47:29');
INSERT INTO `sys_logininfor` VALUES (650, '20250003', '61.54.233.106', 'XX XX', 'WeChat 7.0.20.1781', 'Windows10', '0', '登录成功', '2026-02-04 03:47:39');
INSERT INTO `sys_logininfor` VALUES (651, 'st01', '1.196.151.224', 'XX XX', 'WeChat 8.0.65.2960', 'Android 13', '0', '登录成功', '2026-02-04 09:50:26');
INSERT INTO `sys_logininfor` VALUES (652, 'st01', '1.196.151.224', 'XX XX', 'WeChat 8.0.68.3020', 'Android 12', '0', '登录成功', '2026-02-04 09:51:50');
INSERT INTO `sys_logininfor` VALUES (653, 'st01', '1.196.151.224', 'XX XX', 'WeChat 8.0.68.3020', 'Android 12', '0', '退出成功', '2026-02-04 09:53:39');
INSERT INTO `sys_logininfor` VALUES (654, 'teacher', '1.196.151.224', 'XX XX', 'WeChat 8.0.68.3020', 'Android 12', '1', '用户不存在/密码错误', '2026-02-04 09:53:54');
INSERT INTO `sys_logininfor` VALUES (655, 'teacher', '1.196.151.224', 'XX XX', 'WeChat 8.0.68.3020', 'Android 12', '0', '登录成功', '2026-02-04 09:54:06');
INSERT INTO `sys_logininfor` VALUES (656, 'teacher', '1.196.151.224', 'XX XX', 'WeChat 8.0.68.3020', 'Android 12', '0', '退出成功', '2026-02-04 09:55:03');
INSERT INTO `sys_logininfor` VALUES (657, 'admin', '1.196.151.224', 'XX XX', 'WeChat 8.0.68.3020', 'Android 12', '0', '登录成功', '2026-02-04 09:55:12');
INSERT INTO `sys_logininfor` VALUES (658, 'admin', '1.196.151.224', 'XX XX', 'WeChat 8.0.68.3020', 'Android 12', '0', '退出成功', '2026-02-04 09:58:35');
INSERT INTO `sys_logininfor` VALUES (659, 'teacher', '1.196.151.224', 'XX XX', 'WeChat 8.0.68.3020', 'Android 12', '0', '登录成功', '2026-02-04 09:58:55');
INSERT INTO `sys_logininfor` VALUES (660, 'teacher', '1.196.151.224', 'XX XX', 'WeChat 8.0.68.3020', 'Android 12', '0', '退出成功', '2026-02-04 09:59:19');
INSERT INTO `sys_logininfor` VALUES (661, '20250002', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-04 15:00:23');
INSERT INTO `sys_logininfor` VALUES (662, '20250002', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '用户不存在/密码错误', '2026-02-04 15:00:27');
INSERT INTO `sys_logininfor` VALUES (663, '2025000', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '用户不存在/密码错误', '2026-02-04 15:00:42');
INSERT INTO `sys_logininfor` VALUES (664, '2025000', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '用户不存在/密码错误', '2026-02-04 15:01:13');
INSERT INTO `sys_logininfor` VALUES (665, '20250003', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-04 15:01:20');
INSERT INTO `sys_logininfor` VALUES (666, '20250003', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-04 15:04:07');
INSERT INTO `sys_logininfor` VALUES (667, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '验证码错误', '2026-02-04 15:04:12');
INSERT INTO `sys_logininfor` VALUES (668, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '验证码错误', '2026-02-04 15:04:15');
INSERT INTO `sys_logininfor` VALUES (669, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-04 15:04:18');
INSERT INTO `sys_logininfor` VALUES (670, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-04 15:04:40');
INSERT INTO `sys_logininfor` VALUES (671, '20250003', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '验证码错误', '2026-02-04 15:04:51');
INSERT INTO `sys_logininfor` VALUES (672, '20250003', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-04 15:04:54');
INSERT INTO `sys_logininfor` VALUES (673, '20250003', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-04 15:06:46');
INSERT INTO `sys_logininfor` VALUES (674, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-04 15:06:51');
INSERT INTO `sys_logininfor` VALUES (675, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-04 15:13:16');
INSERT INTO `sys_logininfor` VALUES (676, 'tc_0001', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '用户不存在/密码错误', '2026-02-04 15:13:32');
INSERT INTO `sys_logininfor` VALUES (677, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-04 15:15:26');
INSERT INTO `sys_logininfor` VALUES (678, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-04 15:16:13');
INSERT INTO `sys_logininfor` VALUES (679, 'tc_001', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-04 15:16:25');
INSERT INTO `sys_logininfor` VALUES (680, 'admin', '39.163.20.3', 'XX XX', 'WeChat 8.0.68', 'iOS 18.7', '0', '登录成功', '2026-02-04 15:21:17');
INSERT INTO `sys_logininfor` VALUES (681, 'admin', '39.163.20.3', 'XX XX', 'WeChat 8.0.68', 'iOS 18.7', '0', '退出成功', '2026-02-04 15:21:22');
INSERT INTO `sys_logininfor` VALUES (682, 'sys admin', '39.163.20.3', 'XX XX', 'WeChat 8.0.68', 'iOS 18.7', '0', '登录成功', '2026-02-04 15:21:39');
INSERT INTO `sys_logininfor` VALUES (683, 'sys admin', '39.163.20.3', 'XX XX', 'WeChat 8.0.68', 'iOS 18.7', '0', '退出成功', '2026-02-04 15:21:43');
INSERT INTO `sys_logininfor` VALUES (684, 'student', '39.163.20.3', 'XX XX', 'WeChat 8.0.68', 'iOS 18.7', '1', '用户不存在/密码错误', '2026-02-04 15:21:51');
INSERT INTO `sys_logininfor` VALUES (685, 'student', '39.163.20.3', 'XX XX', 'WeChat 8.0.68', 'iOS 18.7', '1', '用户不存在/密码错误', '2026-02-04 15:22:02');
INSERT INTO `sys_logininfor` VALUES (686, 'sys admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-04 15:54:16');
INSERT INTO `sys_logininfor` VALUES (687, 'sys admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-04 15:54:21');
INSERT INTO `sys_logininfor` VALUES (688, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-04 15:54:36');
INSERT INTO `sys_logininfor` VALUES (689, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-04 15:55:35');
INSERT INTO `sys_logininfor` VALUES (690, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '验证码错误', '2026-02-04 15:55:40');
INSERT INTO `sys_logininfor` VALUES (691, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '验证码错误', '2026-02-04 15:55:44');
INSERT INTO `sys_logininfor` VALUES (692, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '验证码错误', '2026-02-04 15:55:45');
INSERT INTO `sys_logininfor` VALUES (693, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '用户不存在/密码错误', '2026-02-04 15:55:48');
INSERT INTO `sys_logininfor` VALUES (694, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '用户不存在/密码错误', '2026-02-04 15:55:58');
INSERT INTO `sys_logininfor` VALUES (695, 'mzq', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '用户不存在/密码错误', '2026-02-04 15:57:08');
INSERT INTO `sys_logininfor` VALUES (696, '2025003', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '用户不存在/密码错误', '2026-02-04 15:58:05');
INSERT INTO `sys_logininfor` VALUES (697, '20250003', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-04 15:58:19');
INSERT INTO `sys_logininfor` VALUES (698, '20250003', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-04 16:00:45');
INSERT INTO `sys_logininfor` VALUES (699, '20250004', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '注册成功', '2026-02-04 16:00:58');
INSERT INTO `sys_logininfor` VALUES (700, '20250004', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-04 16:01:11');
INSERT INTO `sys_logininfor` VALUES (701, '20250004', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-04 16:01:15');
INSERT INTO `sys_logininfor` VALUES (702, '20250003', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-04 16:01:19');
INSERT INTO `sys_logininfor` VALUES (703, '20250003', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-04 16:01:33');
INSERT INTO `sys_logininfor` VALUES (704, '20250004', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '验证码错误', '2026-02-04 16:01:37');
INSERT INTO `sys_logininfor` VALUES (705, '20250004', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-04 16:01:41');
INSERT INTO `sys_logininfor` VALUES (706, '20250004', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-04 16:01:48');
INSERT INTO `sys_logininfor` VALUES (707, '20250003', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-04 16:01:54');
INSERT INTO `sys_logininfor` VALUES (708, '20250003', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-04 16:02:12');
INSERT INTO `sys_logininfor` VALUES (709, '20250004', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-04 16:02:18');
INSERT INTO `sys_logininfor` VALUES (710, '20250004', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-04 16:04:06');
INSERT INTO `sys_logininfor` VALUES (711, 'sys admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-04 16:04:21');
INSERT INTO `sys_logininfor` VALUES (712, 'sys admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-04 16:04:24');
INSERT INTO `sys_logininfor` VALUES (713, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-04 16:04:47');
INSERT INTO `sys_logininfor` VALUES (714, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-04 16:05:11');
INSERT INTO `sys_logininfor` VALUES (715, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-05 12:43:01');
INSERT INTO `sys_logininfor` VALUES (716, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-05 12:48:37');
INSERT INTO `sys_logininfor` VALUES (717, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-06 15:19:28');
INSERT INTO `sys_logininfor` VALUES (718, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-06 15:19:34');
INSERT INTO `sys_logininfor` VALUES (719, 'sys admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '用户不存在/密码错误', '2026-02-06 15:19:43');
INSERT INTO `sys_logininfor` VALUES (720, 'sys admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-06 15:19:51');
INSERT INTO `sys_logininfor` VALUES (721, 'sys admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-06 15:19:58');
INSERT INTO `sys_logininfor` VALUES (722, 'sys admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-06 15:20:26');
INSERT INTO `sys_logininfor` VALUES (723, 'sys admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-06 15:20:30');
INSERT INTO `sys_logininfor` VALUES (724, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '用户不存在/密码错误', '2026-02-06 15:20:37');
INSERT INTO `sys_logininfor` VALUES (725, 'mzq', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '用户不存在/密码错误', '2026-02-06 15:20:47');
INSERT INTO `sys_logininfor` VALUES (726, '20250004', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-06 15:21:14');
INSERT INTO `sys_logininfor` VALUES (727, '20250004', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-06 15:21:37');
INSERT INTO `sys_logininfor` VALUES (728, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-06 15:21:44');
INSERT INTO `sys_logininfor` VALUES (729, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-06 15:22:03');
INSERT INTO `sys_logininfor` VALUES (730, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-06 15:22:13');
INSERT INTO `sys_logininfor` VALUES (731, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-06 15:23:06');
INSERT INTO `sys_logininfor` VALUES (732, 'tc_001', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '验证码错误', '2026-02-06 15:23:26');
INSERT INTO `sys_logininfor` VALUES (733, 'tc_001', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-06 15:23:30');
INSERT INTO `sys_logininfor` VALUES (734, 'tc_001', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-06 15:23:43');
INSERT INTO `sys_logininfor` VALUES (735, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-06 15:23:56');
INSERT INTO `sys_logininfor` VALUES (736, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-06 15:24:41');
INSERT INTO `sys_logininfor` VALUES (737, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-06 15:24:55');
INSERT INTO `sys_logininfor` VALUES (738, '20250003', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-06 15:25:50');
INSERT INTO `sys_logininfor` VALUES (739, '20250003', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-06 15:28:15');
INSERT INTO `sys_logininfor` VALUES (740, '20250004', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-06 15:28:21');
INSERT INTO `sys_logininfor` VALUES (741, '20250004', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-06 15:29:58');
INSERT INTO `sys_logininfor` VALUES (742, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-06 15:30:09');
INSERT INTO `sys_logininfor` VALUES (743, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-06 15:31:31');
INSERT INTO `sys_logininfor` VALUES (744, '20250003', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-06 15:31:42');
INSERT INTO `sys_logininfor` VALUES (745, '20250003', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-06 16:12:10');
INSERT INTO `sys_logininfor` VALUES (746, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '验证码已失效', '2026-02-06 16:16:39');
INSERT INTO `sys_logininfor` VALUES (747, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-06 16:16:43');
INSERT INTO `sys_logininfor` VALUES (748, '20250003', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-06 16:38:32');
INSERT INTO `sys_logininfor` VALUES (749, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-06 16:38:40');
INSERT INTO `sys_logininfor` VALUES (750, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-06 16:39:46');
INSERT INTO `sys_logininfor` VALUES (751, '20250003', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-06 16:39:57');
INSERT INTO `sys_logininfor` VALUES (752, '20250003', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-06 16:42:07');
INSERT INTO `sys_logininfor` VALUES (753, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-06 16:42:17');
INSERT INTO `sys_logininfor` VALUES (754, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-06 16:42:53');
INSERT INTO `sys_logininfor` VALUES (755, '2025003', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '用户不存在/密码错误', '2026-02-06 16:42:59');
INSERT INTO `sys_logininfor` VALUES (756, '20250003', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-06 16:43:05');
INSERT INTO `sys_logininfor` VALUES (757, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-06 16:43:35');
INSERT INTO `sys_logininfor` VALUES (758, '20250003', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-06 16:43:52');
INSERT INTO `sys_logininfor` VALUES (759, 'teacher', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-06 17:02:11');
INSERT INTO `sys_logininfor` VALUES (760, '20250003', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-06 17:03:59');
INSERT INTO `sys_logininfor` VALUES (761, '20250003', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-06 17:04:10');
INSERT INTO `sys_logininfor` VALUES (762, '20250003', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-06 17:05:24');
INSERT INTO `sys_logininfor` VALUES (763, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-06 17:05:29');
INSERT INTO `sys_logininfor` VALUES (764, 'admin', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-06 17:06:11');
INSERT INTO `sys_logininfor` VALUES (765, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-06 17:06:21');
INSERT INTO `sys_logininfor` VALUES (766, 'student', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '退出成功', '2026-02-06 17:09:19');
INSERT INTO `sys_logininfor` VALUES (767, '2025003', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '1', '用户不存在/密码错误', '2026-02-06 17:09:33');
INSERT INTO `sys_logininfor` VALUES (768, '20250003', '127.0.0.1', '内网IP', 'Edge 144', 'Windows >=10', '0', '登录成功', '2026-02-06 17:09:39');
INSERT INTO `sys_logininfor` VALUES (769, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-02-24 05:41:31');
INSERT INTO `sys_logininfor` VALUES (770, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-02-24 05:48:00');
INSERT INTO `sys_logininfor` VALUES (771, 'admin', '125.47.27.188', 'XX XX', 'WeChat 8.0.69', 'iOS 18.5', '0', '登录成功', '2026-02-24 07:51:20');
INSERT INTO `sys_logininfor` VALUES (772, 'admin', '219.157.149.217', 'XX XX', 'Chrome 109', 'Windows >=10', '0', '登录成功', '2026-02-24 07:52:08');
INSERT INTO `sys_logininfor` VALUES (773, 'admin', '219.157.149.217', 'XX XX', 'Chrome 109', 'Windows >=10', '0', '退出成功', '2026-02-24 07:52:21');
INSERT INTO `sys_logininfor` VALUES (774, 'student', '219.157.149.217', 'XX XX', 'Chrome 109', 'Windows >=10', '1', '用户不存在/密码错误', '2026-02-24 07:52:36');
INSERT INTO `sys_logininfor` VALUES (775, 'student', '219.157.149.217', 'XX XX', 'Chrome 109', 'Windows >=10', '0', '登录成功', '2026-02-24 07:52:44');
INSERT INTO `sys_logininfor` VALUES (776, 'admin', '123.15.50.27', 'XX XX', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-02-24 08:01:55');
INSERT INTO `sys_logininfor` VALUES (777, 'admin', '125.47.27.188', 'XX XX', 'Chrome 128', 'Windows10', '0', '登录成功', '2026-02-24 08:01:57');
INSERT INTO `sys_logininfor` VALUES (778, 'admin', '125.47.27.188', 'XX XX', 'WeChat 7.0.20.1781', 'Windows10', '0', '登录成功', '2026-02-24 08:05:38');
INSERT INTO `sys_logininfor` VALUES (779, 'student', '123.15.50.27', 'XX XX', 'Edge 145', 'Windows >=10', '1', '用户不存在/密码错误', '2026-02-24 08:48:00');
INSERT INTO `sys_logininfor` VALUES (780, 'student', '123.15.50.27', 'XX XX', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-02-24 08:48:16');
INSERT INTO `sys_logininfor` VALUES (781, 'admin', '182.118.255.230', 'XX XX', 'WeChat 7.0.20.1781', 'Windows10', '1', '验证码错误', '2026-02-24 08:49:47');
INSERT INTO `sys_logininfor` VALUES (782, 'admin', '182.118.255.230', 'XX XX', 'WeChat 7.0.20.1781', 'Windows10', '0', '登录成功', '2026-02-24 08:49:51');
INSERT INTO `sys_logininfor` VALUES (783, 'admin', '123.15.50.27', 'XX XX', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-02-24 08:58:48');
INSERT INTO `sys_logininfor` VALUES (784, 'admin', '123.15.50.27', 'XX XX', 'Firefox 147.0', 'Mac OS >=10.15.7', '0', '登录成功', '2026-02-24 09:01:23');
INSERT INTO `sys_logininfor` VALUES (785, 'student', '125.47.27.44', 'XX XX', 'Chrome 144', 'Mac OS >=10.15.7', '0', '登录成功', '2026-02-24 09:05:27');
INSERT INTO `sys_logininfor` VALUES (786, 'student', '125.47.27.44', 'XX XX', 'Chrome 144', 'Mac OS >=10.15.7', '0', '退出成功', '2026-02-24 09:06:27');
INSERT INTO `sys_logininfor` VALUES (787, 'admin', '125.47.27.44', 'XX XX', 'Chrome 144', 'Mac OS >=10.15.7', '1', '用户不存在/密码错误', '2026-02-24 09:06:38');
INSERT INTO `sys_logininfor` VALUES (788, 'admin', '125.47.27.44', 'XX XX', 'Chrome 144', 'Mac OS >=10.15.7', '1', '用户不存在/密码错误', '2026-02-24 09:06:42');
INSERT INTO `sys_logininfor` VALUES (789, 'admin', '125.47.27.44', 'XX XX', 'Chrome 144', 'Mac OS >=10.15.7', '1', '验证码错误', '2026-02-24 09:06:44');
INSERT INTO `sys_logininfor` VALUES (790, 'sys', '125.47.27.44', 'XX XX', 'Chrome 144', 'Mac OS >=10.15.7', '1', '用户不存在/密码错误', '2026-02-24 09:07:05');
INSERT INTO `sys_logininfor` VALUES (791, 'teacher', '125.47.27.44', 'XX XX', 'Chrome 144', 'Mac OS >=10.15.7', '0', '登录成功', '2026-02-24 09:07:26');
INSERT INTO `sys_logininfor` VALUES (792, 'teacher', '125.47.27.44', 'XX XX', 'Chrome 144', 'Mac OS >=10.15.7', '0', '退出成功', '2026-02-24 09:07:46');
INSERT INTO `sys_logininfor` VALUES (793, 'tc_001', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码已失效', '2026-02-25 16:00:10');
INSERT INTO `sys_logininfor` VALUES (794, 'tc_001', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-02-25 16:00:10');
INSERT INTO `sys_logininfor` VALUES (795, 'tc_001', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-02-25 16:00:42');
INSERT INTO `sys_logininfor` VALUES (796, 'teacher_001', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '用户不存在/密码错误', '2026-02-25 16:00:57');
INSERT INTO `sys_logininfor` VALUES (797, 'teacher_001', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-02-25 16:01:23');
INSERT INTO `sys_logininfor` VALUES (798, 'teacher_001', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-02-25 16:03:00');
INSERT INTO `sys_logininfor` VALUES (799, '20250004', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-02-25 16:03:11');
INSERT INTO `sys_logininfor` VALUES (800, '20250004', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-02-25 16:04:59');
INSERT INTO `sys_logininfor` VALUES (801, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-02-25 16:05:09');
INSERT INTO `sys_logininfor` VALUES (802, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-02-25 16:05:40');
INSERT INTO `sys_logininfor` VALUES (803, '20250004', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-02-25 16:05:50');
INSERT INTO `sys_logininfor` VALUES (804, '20250004', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-02-25 16:06:26');
INSERT INTO `sys_logininfor` VALUES (805, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-02-25 16:06:39');
INSERT INTO `sys_logininfor` VALUES (806, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-02-25 16:07:26');
INSERT INTO `sys_logininfor` VALUES (807, '20250004', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-02-25 16:07:41');
INSERT INTO `sys_logininfor` VALUES (808, '20250004', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-02-25 16:08:54');
INSERT INTO `sys_logininfor` VALUES (809, '20250004', '127.0.0.1', '内网IP', 'QQ Browser 20.1.7233.400', 'Windows 10.0', '0', '登录成功', '2026-02-25 16:18:29');
INSERT INTO `sys_logininfor` VALUES (810, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码已失效', '2026-02-25 16:19:23');
INSERT INTO `sys_logininfor` VALUES (811, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-02-25 16:19:28');
INSERT INTO `sys_logininfor` VALUES (812, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-02-26 06:30:37');
INSERT INTO `sys_logininfor` VALUES (813, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-02-26 06:40:33');
INSERT INTO `sys_logininfor` VALUES (814, '20250004', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-02-26 06:40:50');
INSERT INTO `sys_logininfor` VALUES (815, '20250004', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-02-26 06:43:35');
INSERT INTO `sys_logininfor` VALUES (816, 'teacher_0001', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '用户不存在/密码错误', '2026-02-26 06:43:50');
INSERT INTO `sys_logininfor` VALUES (817, 'teacher_001', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-02-26 06:44:04');
INSERT INTO `sys_logininfor` VALUES (818, 'teacher_001', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-02-26 07:00:40');
INSERT INTO `sys_logininfor` VALUES (819, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 20.1.7233.400', 'Windows 10.0', '1', '验证码已失效', '2026-02-26 07:00:57');
INSERT INTO `sys_logininfor` VALUES (820, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 20.1.7233.400', 'Windows 10.0', '0', '登录成功', '2026-02-26 07:01:10');
INSERT INTO `sys_logininfor` VALUES (821, 'admin', '123.15.50.27', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-02-26 09:04:02');
INSERT INTO `sys_logininfor` VALUES (822, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码已失效', '2026-02-26 09:04:12');
INSERT INTO `sys_logininfor` VALUES (823, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-02-26 09:04:13');
INSERT INTO `sys_logininfor` VALUES (824, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-02-26 09:04:36');
INSERT INTO `sys_logininfor` VALUES (825, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码错误', '2026-02-26 09:04:47');
INSERT INTO `sys_logininfor` VALUES (826, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-02-26 09:05:12');
INSERT INTO `sys_logininfor` VALUES (827, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-02-26 09:05:21');
INSERT INTO `sys_logininfor` VALUES (828, 'teacher', '1.196.153.167', 'XX XX', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-02-26 09:10:27');
INSERT INTO `sys_logininfor` VALUES (829, 'teacher', '1.196.153.167', 'XX XX', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-02-26 09:52:13');
INSERT INTO `sys_logininfor` VALUES (830, 'student', '123.15.50.27', 'XX XX', 'Chrome 144', 'Windows10', '0', '登录成功', '2026-02-27 00:34:31');
INSERT INTO `sys_logininfor` VALUES (831, 'student', '123.15.50.27', 'XX XX', 'Chrome 144', 'Windows10', '0', '退出成功', '2026-02-27 00:36:52');
INSERT INTO `sys_logininfor` VALUES (832, 'admin', '123.15.50.27', 'XX XX', 'Chrome 144', 'Windows10', '0', '登录成功', '2026-02-27 00:37:09');
INSERT INTO `sys_logininfor` VALUES (833, 'admin', '123.15.50.27', 'XX XX', 'Chrome 144', 'Windows10', '0', '退出成功', '2026-02-27 00:37:54');
INSERT INTO `sys_logininfor` VALUES (834, 'teacher', '123.15.50.27', 'XX XX', 'Chrome 144', 'Windows10', '1', '用户不存在/密码错误', '2026-02-27 00:38:10');
INSERT INTO `sys_logininfor` VALUES (835, 'teacher', '123.15.50.27', 'XX XX', 'Chrome 144', 'Windows10', '0', '登录成功', '2026-02-27 00:38:22');
INSERT INTO `sys_logininfor` VALUES (836, 'teacher', '123.15.50.27', 'XX XX', 'Chrome 144', 'Windows10', '0', '退出成功', '2026-02-27 00:39:30');
INSERT INTO `sys_logininfor` VALUES (837, 'admin', '182.118.255.230', 'XX XX', 'Chrome 128', 'Windows10', '0', '登录成功', '2026-02-27 08:43:37');
INSERT INTO `sys_logininfor` VALUES (838, 'teacher', '117.160.31.26', 'XX XX', 'Chrome 132', 'Windows10', '0', '登录成功', '2026-02-27 08:46:41');
INSERT INTO `sys_logininfor` VALUES (839, '241210200830', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码错误', '2026-02-27 10:23:08');
INSERT INTO `sys_logininfor` VALUES (840, '241210200830', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '用户不存在/密码错误', '2026-02-27 10:23:08');
INSERT INTO `sys_logininfor` VALUES (841, '241210200830', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码已失效', '2026-02-27 10:23:08');
INSERT INTO `sys_logininfor` VALUES (842, '20250004', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-02-27 10:23:53');
INSERT INTO `sys_logininfor` VALUES (843, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 20.1.7233.400', 'Windows 10.0', '0', '登录成功', '2026-02-27 10:26:52');
INSERT INTO `sys_logininfor` VALUES (844, 'admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-02-28 16:49:41');
INSERT INTO `sys_logininfor` VALUES (845, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-02-28 16:51:30');
INSERT INTO `sys_logininfor` VALUES (846, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 04:52:01');
INSERT INTO `sys_logininfor` VALUES (847, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-02 04:53:51');
INSERT INTO `sys_logininfor` VALUES (848, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 04:53:59');
INSERT INTO `sys_logininfor` VALUES (849, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-02 04:55:55');
INSERT INTO `sys_logininfor` VALUES (850, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 04:56:06');
INSERT INTO `sys_logininfor` VALUES (851, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-02 04:56:14');
INSERT INTO `sys_logininfor` VALUES (852, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 04:56:18');
INSERT INTO `sys_logininfor` VALUES (853, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-02 04:56:22');
INSERT INTO `sys_logininfor` VALUES (854, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 04:56:30');
INSERT INTO `sys_logininfor` VALUES (855, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-02 04:57:05');
INSERT INTO `sys_logininfor` VALUES (856, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 04:57:15');
INSERT INTO `sys_logininfor` VALUES (857, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-02 04:57:21');
INSERT INTO `sys_logininfor` VALUES (858, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 04:58:40');
INSERT INTO `sys_logininfor` VALUES (859, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-02 04:58:46');
INSERT INTO `sys_logininfor` VALUES (860, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 04:59:22');
INSERT INTO `sys_logininfor` VALUES (861, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-02 05:02:00');
INSERT INTO `sys_logininfor` VALUES (862, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 05:02:44');
INSERT INTO `sys_logininfor` VALUES (863, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-02 05:03:28');
INSERT INTO `sys_logininfor` VALUES (864, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 05:03:37');
INSERT INTO `sys_logininfor` VALUES (865, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-02 05:04:53');
INSERT INTO `sys_logininfor` VALUES (866, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 05:05:13');
INSERT INTO `sys_logininfor` VALUES (867, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-02 05:05:51');
INSERT INTO `sys_logininfor` VALUES (868, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 05:05:59');
INSERT INTO `sys_logininfor` VALUES (869, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-02 05:07:13');
INSERT INTO `sys_logininfor` VALUES (870, 'student', '182.118.255.230', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-02 09:42:29');
INSERT INTO `sys_logininfor` VALUES (871, 'student', '182.118.255.230', 'XX XX', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-02 10:20:42');
INSERT INTO `sys_logininfor` VALUES (872, 'teacher', '182.118.255.230', 'XX XX', 'Chrome 145', 'Windows10', '1', '用户不存在/密码错误', '2026-03-02 10:20:56');
INSERT INTO `sys_logininfor` VALUES (873, 'teacher', '182.118.255.230', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-02 10:21:02');
INSERT INTO `sys_logininfor` VALUES (874, 'student', '182.118.255.230', 'XX XX', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 10:33:51');
INSERT INTO `sys_logininfor` VALUES (875, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 12:19:43');
INSERT INTO `sys_logininfor` VALUES (876, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码已失效', '2026-03-02 12:19:43');
INSERT INTO `sys_logininfor` VALUES (877, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-02 12:20:30');
INSERT INTO `sys_logininfor` VALUES (878, '20250004', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 12:20:42');
INSERT INTO `sys_logininfor` VALUES (879, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码错误', '2026-03-02 12:38:49');
INSERT INTO `sys_logininfor` VALUES (880, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 12:39:55');
INSERT INTO `sys_logininfor` VALUES (881, '20250004', '127.0.0.1', '内网IP', 'QQ Browser 20.1.7233.400', 'Windows 10.0', '0', '登录成功', '2026-03-02 12:42:27');
INSERT INTO `sys_logininfor` VALUES (882, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '用户不存在/密码错误', '2026-03-02 13:12:10');
INSERT INTO `sys_logininfor` VALUES (883, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 13:13:23');
INSERT INTO `sys_logininfor` VALUES (884, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 20.1.7233.400', 'Windows 10.0', '0', '登录成功', '2026-03-02 13:18:59');
INSERT INTO `sys_logininfor` VALUES (885, '20250004', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 13:19:36');
INSERT INTO `sys_logininfor` VALUES (886, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码错误', '2026-03-02 13:47:45');
INSERT INTO `sys_logininfor` VALUES (887, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 13:47:52');
INSERT INTO `sys_logininfor` VALUES (888, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-02 13:48:22');
INSERT INTO `sys_logininfor` VALUES (889, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '用户不存在/密码错误', '2026-03-02 13:48:49');
INSERT INTO `sys_logininfor` VALUES (890, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '用户不存在/密码错误', '2026-03-02 13:48:56');
INSERT INTO `sys_logininfor` VALUES (891, 'admin', '127.0.0.1', '内网IP', 'QQ Browser 20.1.7293.400', 'Windows 10.0', '0', '登录成功', '2026-03-02 13:50:46');
INSERT INTO `sys_logininfor` VALUES (892, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-02 14:03:42');
INSERT INTO `sys_logininfor` VALUES (893, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-02 14:30:18');
INSERT INTO `sys_logininfor` VALUES (894, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '用户不存在/密码错误', '2026-03-02 14:41:33');
INSERT INTO `sys_logininfor` VALUES (895, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '用户不存在/密码错误', '2026-03-02 14:41:37');
INSERT INTO `sys_logininfor` VALUES (896, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '用户不存在/密码错误', '2026-03-02 14:41:53');
INSERT INTO `sys_logininfor` VALUES (897, 'sys_admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '用户不存在/密码错误', '2026-03-02 14:42:34');
INSERT INTO `sys_logininfor` VALUES (898, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 14:43:02');
INSERT INTO `sys_logininfor` VALUES (899, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-02 14:44:39');
INSERT INTO `sys_logininfor` VALUES (900, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 14:44:47');
INSERT INTO `sys_logininfor` VALUES (901, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-02 14:47:20');
INSERT INTO `sys_logininfor` VALUES (902, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 14:47:33');
INSERT INTO `sys_logininfor` VALUES (903, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-02 14:51:55');
INSERT INTO `sys_logininfor` VALUES (904, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 14:52:01');
INSERT INTO `sys_logininfor` VALUES (905, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-02 14:52:59');
INSERT INTO `sys_logininfor` VALUES (906, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 14:53:09');
INSERT INTO `sys_logininfor` VALUES (907, 'admin', '127.0.0.1', '内网IP', 'QQ Browser 20.1.7293.400', 'Windows 10.0', '1', '验证码错误', '2026-03-02 15:01:44');
INSERT INTO `sys_logininfor` VALUES (908, 'admin', '127.0.0.1', '内网IP', 'QQ Browser 20.1.7293.400', 'Windows 10.0', '1', '验证码错误', '2026-03-02 15:01:45');
INSERT INTO `sys_logininfor` VALUES (909, 'admin', '127.0.0.1', '内网IP', 'QQ Browser 20.1.7293.400', 'Windows 10.0', '0', '登录成功', '2026-03-02 15:01:50');
INSERT INTO `sys_logininfor` VALUES (910, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-02 15:03:16');
INSERT INTO `sys_logininfor` VALUES (911, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 15:03:21');
INSERT INTO `sys_logininfor` VALUES (912, 'admin', '127.0.0.1', '内网IP', 'QQ Browser 20.1.7293.400', 'Windows 10.0', '0', '退出成功', '2026-03-02 15:03:28');
INSERT INTO `sys_logininfor` VALUES (913, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-02 15:03:48');
INSERT INTO `sys_logininfor` VALUES (914, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 15:03:58');
INSERT INTO `sys_logininfor` VALUES (915, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-02 15:04:22');
INSERT INTO `sys_logininfor` VALUES (916, '20250004', '127.0.0.1', '内网IP', 'QQ Browser 20.1.7293.400', 'Windows 10.0', '0', '登录成功', '2026-03-02 15:04:26');
INSERT INTO `sys_logininfor` VALUES (917, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 15:04:31');
INSERT INTO `sys_logininfor` VALUES (918, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 15:04:59');
INSERT INTO `sys_logininfor` VALUES (919, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '用户不存在/密码错误', '2026-03-02 15:05:46');
INSERT INTO `sys_logininfor` VALUES (920, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 15:05:56');
INSERT INTO `sys_logininfor` VALUES (921, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-02 15:06:36');
INSERT INTO `sys_logininfor` VALUES (922, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 15:06:41');
INSERT INTO `sys_logininfor` VALUES (923, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-02 15:08:08');
INSERT INTO `sys_logininfor` VALUES (924, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 15:08:13');
INSERT INTO `sys_logininfor` VALUES (925, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-02 15:08:46');
INSERT INTO `sys_logininfor` VALUES (926, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 15:08:50');
INSERT INTO `sys_logininfor` VALUES (927, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 15:12:03');
INSERT INTO `sys_logininfor` VALUES (928, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '1', '验证码已失效', '2026-03-02 15:15:54');
INSERT INTO `sys_logininfor` VALUES (929, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '1', '验证码错误', '2026-03-02 15:16:04');
INSERT INTO `sys_logininfor` VALUES (930, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-02 15:20:42');
INSERT INTO `sys_logininfor` VALUES (931, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 15:22:51');
INSERT INTO `sys_logininfor` VALUES (932, '20250004', '127.0.0.1', '内网IP', 'QQ Browser 20.1.7293.400', 'Windows 10.0', '1', '验证码已失效', '2026-03-02 15:23:58');
INSERT INTO `sys_logininfor` VALUES (933, '20250004', '127.0.0.1', '内网IP', 'QQ Browser 20.1.7293.400', 'Windows 10.0', '1', '验证码错误', '2026-03-02 15:23:59');
INSERT INTO `sys_logininfor` VALUES (934, '20250004', '127.0.0.1', '内网IP', 'QQ Browser 20.1.7293.400', 'Windows 10.0', '0', '登录成功', '2026-03-02 15:24:03');
INSERT INTO `sys_logininfor` VALUES (935, '20250004', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 15:52:37');
INSERT INTO `sys_logininfor` VALUES (936, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-02 16:02:23');
INSERT INTO `sys_logininfor` VALUES (937, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 16:02:28');
INSERT INTO `sys_logininfor` VALUES (938, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-02 16:03:17');
INSERT INTO `sys_logininfor` VALUES (939, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 16:03:22');
INSERT INTO `sys_logininfor` VALUES (940, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-02 16:10:38');
INSERT INTO `sys_logininfor` VALUES (941, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 16:10:44');
INSERT INTO `sys_logininfor` VALUES (942, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 16:19:16');
INSERT INTO `sys_logininfor` VALUES (943, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 16:24:21');
INSERT INTO `sys_logininfor` VALUES (944, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码已失效', '2026-03-02 16:24:21');
INSERT INTO `sys_logininfor` VALUES (945, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-02 16:25:42');
INSERT INTO `sys_logininfor` VALUES (946, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 16:25:49');
INSERT INTO `sys_logininfor` VALUES (947, '20250004', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码已失效', '2026-03-02 16:32:26');
INSERT INTO `sys_logininfor` VALUES (948, '20250004', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-02 16:32:30');
INSERT INTO `sys_logininfor` VALUES (949, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 02:54:15');
INSERT INTO `sys_logininfor` VALUES (950, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 02:55:14');
INSERT INTO `sys_logininfor` VALUES (951, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 02:55:22');
INSERT INTO `sys_logininfor` VALUES (952, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 02:58:30');
INSERT INTO `sys_logininfor` VALUES (953, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '用户不存在/密码错误', '2026-03-03 02:58:40');
INSERT INTO `sys_logininfor` VALUES (954, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 02:59:09');
INSERT INTO `sys_logininfor` VALUES (955, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 03:05:27');
INSERT INTO `sys_logininfor` VALUES (956, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 03:21:25');
INSERT INTO `sys_logininfor` VALUES (957, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 03:21:38');
INSERT INTO `sys_logininfor` VALUES (958, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 03:21:44');
INSERT INTO `sys_logininfor` VALUES (959, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 03:38:58');
INSERT INTO `sys_logininfor` VALUES (960, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 03:39:06');
INSERT INTO `sys_logininfor` VALUES (961, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 03:45:21');
INSERT INTO `sys_logininfor` VALUES (962, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 03:45:25');
INSERT INTO `sys_logininfor` VALUES (963, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 03:47:33');
INSERT INTO `sys_logininfor` VALUES (964, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 03:47:39');
INSERT INTO `sys_logininfor` VALUES (965, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 03:49:24');
INSERT INTO `sys_logininfor` VALUES (966, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 03:49:28');
INSERT INTO `sys_logininfor` VALUES (967, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 04:16:01');
INSERT INTO `sys_logininfor` VALUES (968, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 04:23:58');
INSERT INTO `sys_logininfor` VALUES (969, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 04:24:02');
INSERT INTO `sys_logininfor` VALUES (970, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 04:25:26');
INSERT INTO `sys_logininfor` VALUES (971, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 04:25:30');
INSERT INTO `sys_logininfor` VALUES (972, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 04:26:20');
INSERT INTO `sys_logininfor` VALUES (973, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 04:26:24');
INSERT INTO `sys_logininfor` VALUES (974, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 04:27:55');
INSERT INTO `sys_logininfor` VALUES (975, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 04:28:00');
INSERT INTO `sys_logininfor` VALUES (976, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 04:28:22');
INSERT INTO `sys_logininfor` VALUES (977, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 04:28:27');
INSERT INTO `sys_logininfor` VALUES (978, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码错误', '2026-03-03 04:32:59');
INSERT INTO `sys_logininfor` VALUES (979, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 04:33:01');
INSERT INTO `sys_logininfor` VALUES (980, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 04:33:21');
INSERT INTO `sys_logininfor` VALUES (981, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 04:33:26');
INSERT INTO `sys_logininfor` VALUES (982, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 04:34:14');
INSERT INTO `sys_logininfor` VALUES (983, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 04:34:19');
INSERT INTO `sys_logininfor` VALUES (984, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 04:39:52');
INSERT INTO `sys_logininfor` VALUES (985, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 04:39:57');
INSERT INTO `sys_logininfor` VALUES (986, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 04:45:06');
INSERT INTO `sys_logininfor` VALUES (987, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 04:45:14');
INSERT INTO `sys_logininfor` VALUES (988, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 04:45:18');
INSERT INTO `sys_logininfor` VALUES (989, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 04:45:37');
INSERT INTO `sys_logininfor` VALUES (990, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 04:45:42');
INSERT INTO `sys_logininfor` VALUES (991, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 04:49:21');
INSERT INTO `sys_logininfor` VALUES (992, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 04:49:25');
INSERT INTO `sys_logininfor` VALUES (993, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 04:50:15');
INSERT INTO `sys_logininfor` VALUES (994, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 04:50:21');
INSERT INTO `sys_logininfor` VALUES (995, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 05:02:25');
INSERT INTO `sys_logininfor` VALUES (996, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 05:02:30');
INSERT INTO `sys_logininfor` VALUES (997, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 05:02:47');
INSERT INTO `sys_logininfor` VALUES (998, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 05:02:52');
INSERT INTO `sys_logininfor` VALUES (999, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 05:18:42');
INSERT INTO `sys_logininfor` VALUES (1000, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 05:18:48');
INSERT INTO `sys_logininfor` VALUES (1001, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 05:19:04');
INSERT INTO `sys_logininfor` VALUES (1002, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 05:19:09');
INSERT INTO `sys_logininfor` VALUES (1003, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 05:20:25');
INSERT INTO `sys_logininfor` VALUES (1004, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 05:20:29');
INSERT INTO `sys_logininfor` VALUES (1005, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 05:21:28');
INSERT INTO `sys_logininfor` VALUES (1006, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 05:21:32');
INSERT INTO `sys_logininfor` VALUES (1007, 'admin', '171.9.219.144', 'XX XX', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 05:27:48');
INSERT INTO `sys_logininfor` VALUES (1008, 'student', '182.118.255.230', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-03 06:52:58');
INSERT INTO `sys_logininfor` VALUES (1009, 'student', '182.118.255.230', 'XX XX', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-03 06:53:16');
INSERT INTO `sys_logininfor` VALUES (1010, 'admin', '182.118.255.230', 'XX XX', 'Chrome 145', 'Windows10', '1', '用户不存在/密码错误', '2026-03-03 06:53:32');
INSERT INTO `sys_logininfor` VALUES (1011, 'sys_admin', '182.118.255.230', 'XX XX', 'Chrome 145', 'Windows10', '1', '用户不存在/密码错误', '2026-03-03 06:53:41');
INSERT INTO `sys_logininfor` VALUES (1012, 'admin', '182.118.255.230', 'XX XX', 'Chrome 145', 'Windows10', '1', '用户不存在/密码错误', '2026-03-03 06:53:52');
INSERT INTO `sys_logininfor` VALUES (1013, 'sys', '182.118.255.230', 'XX XX', 'Chrome 145', 'Windows10', '1', '用户不存在/密码错误', '2026-03-03 06:54:02');
INSERT INTO `sys_logininfor` VALUES (1014, 'sysadmin', '182.118.255.230', 'XX XX', 'Chrome 145', 'Windows10', '1', '验证码错误', '2026-03-03 06:54:44');
INSERT INTO `sys_logininfor` VALUES (1015, 'admin', '182.118.255.230', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-03 06:54:57');
INSERT INTO `sys_logininfor` VALUES (1016, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 07:03:56');
INSERT INTO `sys_logininfor` VALUES (1017, 'admin', '182.118.255.230', 'XX XX', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-03 07:06:21');
INSERT INTO `sys_logininfor` VALUES (1018, 'student', '182.118.255.230', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-03 07:06:33');
INSERT INTO `sys_logininfor` VALUES (1019, 'admin', '106.33.35.197', 'XX XX', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 08:32:50');
INSERT INTO `sys_logininfor` VALUES (1020, 'admin', '223.160.124.136', 'XX XX', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-03 08:33:49');
INSERT INTO `sys_logininfor` VALUES (1021, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码错误', '2026-03-03 08:35:56');
INSERT INTO `sys_logininfor` VALUES (1022, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 08:35:59');
INSERT INTO `sys_logininfor` VALUES (1023, '20250004', '127.0.0.1', '内网IP', 'QQ Browser 20.1.7293.400', 'Windows 10.0', '1', '验证码错误', '2026-03-03 08:36:50');
INSERT INTO `sys_logininfor` VALUES (1024, '20250004', '127.0.0.1', '内网IP', 'QQ Browser 20.1.7293.400', 'Windows 10.0', '0', '登录成功', '2026-03-03 08:36:53');
INSERT INTO `sys_logininfor` VALUES (1025, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 08:37:37');
INSERT INTO `sys_logininfor` VALUES (1026, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 08:37:46');
INSERT INTO `sys_logininfor` VALUES (1027, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 08:46:33');
INSERT INTO `sys_logininfor` VALUES (1028, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 08:47:15');
INSERT INTO `sys_logininfor` VALUES (1029, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 08:48:09');
INSERT INTO `sys_logininfor` VALUES (1030, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 08:48:15');
INSERT INTO `sys_logininfor` VALUES (1031, 'admin', '106.33.35.197', 'XX XX', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 09:11:40');
INSERT INTO `sys_logininfor` VALUES (1032, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 09:13:01');
INSERT INTO `sys_logininfor` VALUES (1033, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 09:13:06');
INSERT INTO `sys_logininfor` VALUES (1034, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 09:18:18');
INSERT INTO `sys_logininfor` VALUES (1035, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 09:18:23');
INSERT INTO `sys_logininfor` VALUES (1036, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 09:21:19');
INSERT INTO `sys_logininfor` VALUES (1037, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 09:21:23');
INSERT INTO `sys_logininfor` VALUES (1038, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 09:25:40');
INSERT INTO `sys_logininfor` VALUES (1039, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 09:25:45');
INSERT INTO `sys_logininfor` VALUES (1040, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 09:34:02');
INSERT INTO `sys_logininfor` VALUES (1041, 'admin', '106.33.35.197', 'XX XX', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 10:26:53');
INSERT INTO `sys_logininfor` VALUES (1042, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-03 10:49:49');
INSERT INTO `sys_logininfor` VALUES (1043, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 11:35:25');
INSERT INTO `sys_logininfor` VALUES (1044, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '用户不存在/密码错误', '2026-03-03 11:52:44');
INSERT INTO `sys_logininfor` VALUES (1045, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 11:52:50');
INSERT INTO `sys_logininfor` VALUES (1046, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 11:57:29');
INSERT INTO `sys_logininfor` VALUES (1047, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 11:57:34');
INSERT INTO `sys_logininfor` VALUES (1048, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 11:57:45');
INSERT INTO `sys_logininfor` VALUES (1049, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码错误', '2026-03-03 11:57:52');
INSERT INTO `sys_logininfor` VALUES (1050, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 11:57:56');
INSERT INTO `sys_logininfor` VALUES (1051, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 12:03:52');
INSERT INTO `sys_logininfor` VALUES (1052, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 12:32:38');
INSERT INTO `sys_logininfor` VALUES (1053, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 12:32:44');
INSERT INTO `sys_logininfor` VALUES (1054, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 13:16:55');
INSERT INTO `sys_logininfor` VALUES (1055, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码错误', '2026-03-03 13:16:59');
INSERT INTO `sys_logininfor` VALUES (1056, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 13:17:04');
INSERT INTO `sys_logininfor` VALUES (1057, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 13:17:19');
INSERT INTO `sys_logininfor` VALUES (1058, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 13:17:23');
INSERT INTO `sys_logininfor` VALUES (1059, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 13:21:05');
INSERT INTO `sys_logininfor` VALUES (1060, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-03 14:05:28');
INSERT INTO `sys_logininfor` VALUES (1061, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 14:23:16');
INSERT INTO `sys_logininfor` VALUES (1062, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 14:27:46');
INSERT INTO `sys_logininfor` VALUES (1063, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 14:27:53');
INSERT INTO `sys_logininfor` VALUES (1064, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 14:28:19');
INSERT INTO `sys_logininfor` VALUES (1065, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 14:28:24');
INSERT INTO `sys_logininfor` VALUES (1066, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-03 14:34:56');
INSERT INTO `sys_logininfor` VALUES (1067, 'admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-03 15:27:50');
INSERT INTO `sys_logininfor` VALUES (1068, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 15:38:11');
INSERT INTO `sys_logininfor` VALUES (1069, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 15:41:17');
INSERT INTO `sys_logininfor` VALUES (1070, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 15:41:26');
INSERT INTO `sys_logininfor` VALUES (1071, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 15:41:35');
INSERT INTO `sys_logininfor` VALUES (1072, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 15:41:45');
INSERT INTO `sys_logininfor` VALUES (1073, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-03 15:42:05');
INSERT INTO `sys_logininfor` VALUES (1074, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 15:42:47');
INSERT INTO `sys_logininfor` VALUES (1075, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 15:42:59');
INSERT INTO `sys_logininfor` VALUES (1076, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 15:44:14');
INSERT INTO `sys_logininfor` VALUES (1077, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 15:45:41');
INSERT INTO `sys_logininfor` VALUES (1078, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-03 15:47:15');
INSERT INTO `sys_logininfor` VALUES (1079, '20250004', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-03 15:47:27');
INSERT INTO `sys_logininfor` VALUES (1080, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 20.1.7293.400', 'Windows 10.0', '1', '验证码已失效', '2026-03-03 15:47:58');
INSERT INTO `sys_logininfor` VALUES (1081, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 20.1.7293.400', 'Windows 10.0', '0', '登录成功', '2026-03-03 15:48:16');
INSERT INTO `sys_logininfor` VALUES (1082, 'student', '182.118.255.230', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-04 02:27:03');
INSERT INTO `sys_logininfor` VALUES (1083, 'student', '182.118.255.230', 'XX XX', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-04 02:27:11');
INSERT INTO `sys_logininfor` VALUES (1084, 'sys admin', '182.118.255.230', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-04 02:27:47');
INSERT INTO `sys_logininfor` VALUES (1085, 'admin', '182.118.255.230', 'XX XX', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 02:28:46');
INSERT INTO `sys_logininfor` VALUES (1086, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 02:35:43');
INSERT INTO `sys_logininfor` VALUES (1087, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 02:36:43');
INSERT INTO `sys_logininfor` VALUES (1088, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码已失效', '2026-03-04 02:36:43');
INSERT INTO `sys_logininfor` VALUES (1089, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 02:36:47');
INSERT INTO `sys_logininfor` VALUES (1090, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-04 02:38:46');
INSERT INTO `sys_logininfor` VALUES (1091, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码错误', '2026-03-04 02:39:10');
INSERT INTO `sys_logininfor` VALUES (1092, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 02:39:37');
INSERT INTO `sys_logininfor` VALUES (1093, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 20.1.7293.400', 'Windows 10.0', '0', '登录成功', '2026-03-04 03:04:50');
INSERT INTO `sys_logininfor` VALUES (1094, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 20.1.7293.400', 'Windows 10.0', '0', '登录成功', '2026-03-04 03:07:24');
INSERT INTO `sys_logininfor` VALUES (1095, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 20.1.7293.400', 'Windows 10.0', '0', '登录成功', '2026-03-04 03:12:15');
INSERT INTO `sys_logininfor` VALUES (1096, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 20.1.7293.400', 'Windows 10.0', '0', '登录成功', '2026-03-04 03:20:58');
INSERT INTO `sys_logininfor` VALUES (1097, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 20.1.7293.400', 'Windows 10.0', '0', '登录成功', '2026-03-04 03:32:17');
INSERT INTO `sys_logininfor` VALUES (1098, '20250004', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码已失效', '2026-03-04 03:33:17');
INSERT INTO `sys_logininfor` VALUES (1099, '20250004', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 03:33:22');
INSERT INTO `sys_logininfor` VALUES (1100, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 04:29:19');
INSERT INTO `sys_logininfor` VALUES (1101, '20250004', '127.0.0.1', '内网IP', 'QQ Browser 20.1.7293.400', 'Windows 10.0', '0', '登录成功', '2026-03-04 04:30:39');
INSERT INTO `sys_logininfor` VALUES (1102, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 04:42:44');
INSERT INTO `sys_logininfor` VALUES (1103, 'sys admin', '125.47.27.44', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-04 07:23:21');
INSERT INTO `sys_logininfor` VALUES (1104, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 08:12:40');
INSERT INTO `sys_logininfor` VALUES (1105, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码错误', '2026-03-04 08:25:59');
INSERT INTO `sys_logininfor` VALUES (1106, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码错误', '2026-03-04 08:26:18');
INSERT INTO `sys_logininfor` VALUES (1107, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 08:26:21');
INSERT INTO `sys_logininfor` VALUES (1108, '202500066', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '用户不存在/密码错误', '2026-03-04 09:09:20');
INSERT INTO `sys_logininfor` VALUES (1109, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 09:09:21');
INSERT INTO `sys_logininfor` VALUES (1110, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 09:59:24');
INSERT INTO `sys_logininfor` VALUES (1111, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-04 10:01:49');
INSERT INTO `sys_logininfor` VALUES (1112, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 10:01:55');
INSERT INTO `sys_logininfor` VALUES (1113, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-04 10:02:18');
INSERT INTO `sys_logininfor` VALUES (1114, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 10:02:23');
INSERT INTO `sys_logininfor` VALUES (1115, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 10:05:11');
INSERT INTO `sys_logininfor` VALUES (1116, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 10:08:19');
INSERT INTO `sys_logininfor` VALUES (1117, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-04 10:08:52');
INSERT INTO `sys_logininfor` VALUES (1118, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 10:09:01');
INSERT INTO `sys_logininfor` VALUES (1119, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 10:25:25');
INSERT INTO `sys_logininfor` VALUES (1120, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-04 10:25:43');
INSERT INTO `sys_logininfor` VALUES (1121, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 10:25:50');
INSERT INTO `sys_logininfor` VALUES (1122, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-04 10:28:02');
INSERT INTO `sys_logininfor` VALUES (1123, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 10:29:43');
INSERT INTO `sys_logininfor` VALUES (1124, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-04 10:29:49');
INSERT INTO `sys_logininfor` VALUES (1125, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 10:30:04');
INSERT INTO `sys_logininfor` VALUES (1126, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-04 10:34:25');
INSERT INTO `sys_logininfor` VALUES (1127, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 10:34:30');
INSERT INTO `sys_logininfor` VALUES (1128, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-04 10:37:33');
INSERT INTO `sys_logininfor` VALUES (1129, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 10:37:45');
INSERT INTO `sys_logininfor` VALUES (1130, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-04 10:38:25');
INSERT INTO `sys_logininfor` VALUES (1131, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 10:38:31');
INSERT INTO `sys_logininfor` VALUES (1132, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-04 10:41:17');
INSERT INTO `sys_logininfor` VALUES (1133, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 10:41:30');
INSERT INTO `sys_logininfor` VALUES (1134, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-04 10:41:57');
INSERT INTO `sys_logininfor` VALUES (1135, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 10:42:01');
INSERT INTO `sys_logininfor` VALUES (1136, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-04 10:42:06');
INSERT INTO `sys_logininfor` VALUES (1137, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 10:42:19');
INSERT INTO `sys_logininfor` VALUES (1138, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-04 10:42:35');
INSERT INTO `sys_logininfor` VALUES (1139, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 10:42:39');
INSERT INTO `sys_logininfor` VALUES (1140, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 11:07:48');
INSERT INTO `sys_logininfor` VALUES (1141, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 11:25:02');
INSERT INTO `sys_logininfor` VALUES (1142, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 11:45:22');
INSERT INTO `sys_logininfor` VALUES (1143, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码已失效', '2026-03-04 11:45:22');
INSERT INTO `sys_logininfor` VALUES (1144, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 11:45:22');
INSERT INTO `sys_logininfor` VALUES (1145, 'admin', '223.104.107.226', 'XX XX', 'WeChat 7.0.20.1781', 'Windows10', '0', '登录成功', '2026-03-04 11:59:26');
INSERT INTO `sys_logininfor` VALUES (1146, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 12:14:06');
INSERT INTO `sys_logininfor` VALUES (1147, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 12:14:11');
INSERT INTO `sys_logininfor` VALUES (1148, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-04 12:29:17');
INSERT INTO `sys_logininfor` VALUES (1149, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-04 12:32:57');
INSERT INTO `sys_logininfor` VALUES (1150, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 12:33:29');
INSERT INTO `sys_logininfor` VALUES (1151, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-04 12:35:09');
INSERT INTO `sys_logininfor` VALUES (1152, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 12:35:19');
INSERT INTO `sys_logininfor` VALUES (1153, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码已失效', '2026-03-04 13:37:58');
INSERT INTO `sys_logininfor` VALUES (1154, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 13:37:58');
INSERT INTO `sys_logininfor` VALUES (1155, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-04 13:38:52');
INSERT INTO `sys_logininfor` VALUES (1156, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 13:39:09');
INSERT INTO `sys_logininfor` VALUES (1157, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-04 13:39:38');
INSERT INTO `sys_logininfor` VALUES (1158, 'teacher_001', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码已失效', '2026-03-04 13:45:33');
INSERT INTO `sys_logininfor` VALUES (1159, 'teacher_001', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 13:45:40');
INSERT INTO `sys_logininfor` VALUES (1160, 'teacher_001', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-04 13:47:14');
INSERT INTO `sys_logininfor` VALUES (1161, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 13:47:26');
INSERT INTO `sys_logininfor` VALUES (1162, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 13:56:55');
INSERT INTO `sys_logininfor` VALUES (1163, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-04 14:01:29');
INSERT INTO `sys_logininfor` VALUES (1164, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 14:01:34');
INSERT INTO `sys_logininfor` VALUES (1165, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-04 14:02:02');
INSERT INTO `sys_logininfor` VALUES (1166, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 14:02:06');
INSERT INTO `sys_logininfor` VALUES (1167, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-04 14:05:01');
INSERT INTO `sys_logininfor` VALUES (1168, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 14:05:04');
INSERT INTO `sys_logininfor` VALUES (1169, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-04 14:05:29');
INSERT INTO `sys_logininfor` VALUES (1170, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '用户不存在/密码错误', '2026-03-04 14:05:46');
INSERT INTO `sys_logininfor` VALUES (1171, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '用户不存在/密码错误', '2026-03-04 14:06:27');
INSERT INTO `sys_logininfor` VALUES (1172, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码已失效', '2026-03-04 14:08:53');
INSERT INTO `sys_logininfor` VALUES (1173, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '用户不存在/密码错误', '2026-03-04 14:08:59');
INSERT INTO `sys_logininfor` VALUES (1174, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-04 14:09:48');
INSERT INTO `sys_logininfor` VALUES (1175, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '用户不存在/密码错误', '2026-03-04 14:10:01');
INSERT INTO `sys_logininfor` VALUES (1176, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 14:10:59');
INSERT INTO `sys_logininfor` VALUES (1177, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-04 14:11:35');
INSERT INTO `sys_logininfor` VALUES (1178, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 14:11:40');
INSERT INTO `sys_logininfor` VALUES (1179, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-04 14:14:21');
INSERT INTO `sys_logininfor` VALUES (1180, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-04 14:15:06');
INSERT INTO `sys_logininfor` VALUES (1181, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 14:15:27');
INSERT INTO `sys_logininfor` VALUES (1182, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码已失效', '2026-03-04 14:20:12');
INSERT INTO `sys_logininfor` VALUES (1183, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码错误', '2026-03-04 14:20:15');
INSERT INTO `sys_logininfor` VALUES (1184, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 14:20:18');
INSERT INTO `sys_logininfor` VALUES (1185, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-04 14:23:17');
INSERT INTO `sys_logininfor` VALUES (1186, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 14:23:24');
INSERT INTO `sys_logininfor` VALUES (1187, '20250004', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码错误', '2026-03-04 14:28:32');
INSERT INTO `sys_logininfor` VALUES (1188, '20250004', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 14:28:32');
INSERT INTO `sys_logininfor` VALUES (1189, '20250004', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码错误', '2026-03-04 14:28:32');
INSERT INTO `sys_logininfor` VALUES (1190, '20250004', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-04 14:38:05');
INSERT INTO `sys_logininfor` VALUES (1191, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 14:38:09');
INSERT INTO `sys_logininfor` VALUES (1192, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-04 14:41:24');
INSERT INTO `sys_logininfor` VALUES (1193, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '用户不存在/密码错误', '2026-03-04 14:42:08');
INSERT INTO `sys_logininfor` VALUES (1194, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 14:42:19');
INSERT INTO `sys_logininfor` VALUES (1195, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-04 14:43:14');
INSERT INTO `sys_logininfor` VALUES (1196, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '用户不存在/密码错误', '2026-03-04 14:43:24');
INSERT INTO `sys_logininfor` VALUES (1197, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '用户不存在/密码错误', '2026-03-04 14:43:27');
INSERT INTO `sys_logininfor` VALUES (1198, '20250004', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 14:43:39');
INSERT INTO `sys_logininfor` VALUES (1199, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-04 14:59:24');
INSERT INTO `sys_logininfor` VALUES (1200, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-04 15:07:22');
INSERT INTO `sys_logininfor` VALUES (1201, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 15:23:56');
INSERT INTO `sys_logininfor` VALUES (1202, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-04 15:24:13');
INSERT INTO `sys_logininfor` VALUES (1203, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '用户不存在/密码错误', '2026-03-04 15:24:25');
INSERT INTO `sys_logininfor` VALUES (1204, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 15:25:00');
INSERT INTO `sys_logininfor` VALUES (1205, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '1', '用户不存在/密码错误', '2026-03-04 16:06:03');
INSERT INTO `sys_logininfor` VALUES (1206, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-04 16:06:25');
INSERT INTO `sys_logininfor` VALUES (1207, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 16:20:00');
INSERT INTO `sys_logininfor` VALUES (1208, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 16:34:42');
INSERT INTO `sys_logininfor` VALUES (1209, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-04 16:34:44');
INSERT INTO `sys_logininfor` VALUES (1210, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '1', '验证码错误', '2026-03-05 03:37:32');
INSERT INTO `sys_logininfor` VALUES (1211, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-05 03:37:34');
INSERT INTO `sys_logininfor` VALUES (1212, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-05 03:51:05');
INSERT INTO `sys_logininfor` VALUES (1213, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-05 04:47:37');
INSERT INTO `sys_logininfor` VALUES (1214, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-05 04:54:54');
INSERT INTO `sys_logininfor` VALUES (1215, 'admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-05 04:55:31');
INSERT INTO `sys_logininfor` VALUES (1216, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-05 04:59:00');
INSERT INTO `sys_logininfor` VALUES (1217, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-05 04:59:10');
INSERT INTO `sys_logininfor` VALUES (1218, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-05 05:00:19');
INSERT INTO `sys_logininfor` VALUES (1219, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-05 05:00:26');
INSERT INTO `sys_logininfor` VALUES (1220, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '退出成功', '2026-03-05 05:03:34');
INSERT INTO `sys_logininfor` VALUES (1221, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-05 05:03:38');
INSERT INTO `sys_logininfor` VALUES (1222, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '退出成功', '2026-03-05 05:04:13');
INSERT INTO `sys_logininfor` VALUES (1223, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-05 05:04:26');
INSERT INTO `sys_logininfor` VALUES (1224, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-05 05:14:13');
INSERT INTO `sys_logininfor` VALUES (1225, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-05 05:14:18');
INSERT INTO `sys_logininfor` VALUES (1226, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-05 05:15:16');
INSERT INTO `sys_logininfor` VALUES (1227, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-05 05:15:22');
INSERT INTO `sys_logininfor` VALUES (1228, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码已失效', '2026-03-05 05:24:08');
INSERT INTO `sys_logininfor` VALUES (1229, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '用户不存在/密码错误', '2026-03-05 05:24:10');
INSERT INTO `sys_logininfor` VALUES (1230, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-05 05:24:23');
INSERT INTO `sys_logininfor` VALUES (1231, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-05 05:24:47');
INSERT INTO `sys_logininfor` VALUES (1232, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-05 05:30:45');
INSERT INTO `sys_logininfor` VALUES (1233, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-05 05:30:50');
INSERT INTO `sys_logininfor` VALUES (1234, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-05 05:32:10');
INSERT INTO `sys_logininfor` VALUES (1235, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-05 05:32:18');
INSERT INTO `sys_logininfor` VALUES (1236, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-05 05:34:52');
INSERT INTO `sys_logininfor` VALUES (1237, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码错误', '2026-03-05 05:34:57');
INSERT INTO `sys_logininfor` VALUES (1238, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-05 05:35:04');
INSERT INTO `sys_logininfor` VALUES (1239, 'admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-05 05:35:20');
INSERT INTO `sys_logininfor` VALUES (1240, 'admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '退出成功', '2026-03-05 05:35:33');
INSERT INTO `sys_logininfor` VALUES (1241, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-05 05:35:46');
INSERT INTO `sys_logininfor` VALUES (1242, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码已失效', '2026-03-05 06:12:19');
INSERT INTO `sys_logininfor` VALUES (1243, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码错误', '2026-03-05 06:12:19');
INSERT INTO `sys_logininfor` VALUES (1244, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-05 06:12:22');
INSERT INTO `sys_logininfor` VALUES (1245, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-05 06:18:08');
INSERT INTO `sys_logininfor` VALUES (1246, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-05 08:14:39');
INSERT INTO `sys_logininfor` VALUES (1247, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-05 09:00:23');
INSERT INTO `sys_logininfor` VALUES (1248, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-05 09:11:09');
INSERT INTO `sys_logininfor` VALUES (1249, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-05 09:14:15');
INSERT INTO `sys_logininfor` VALUES (1250, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-05 09:19:43');
INSERT INTO `sys_logininfor` VALUES (1251, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-05 09:19:49');
INSERT INTO `sys_logininfor` VALUES (1252, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-05 09:25:01');
INSERT INTO `sys_logininfor` VALUES (1253, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-05 09:33:13');
INSERT INTO `sys_logininfor` VALUES (1254, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-05 09:55:09');
INSERT INTO `sys_logininfor` VALUES (1255, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-05 09:55:09');
INSERT INTO `sys_logininfor` VALUES (1256, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-05 09:55:09');
INSERT INTO `sys_logininfor` VALUES (1257, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '1', '验证码错误', '2026-03-05 10:13:27');
INSERT INTO `sys_logininfor` VALUES (1258, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-05 10:13:30');
INSERT INTO `sys_logininfor` VALUES (1259, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-05 10:25:02');
INSERT INTO `sys_logininfor` VALUES (1260, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-05 10:26:04');
INSERT INTO `sys_logininfor` VALUES (1261, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-05 10:37:26');
INSERT INTO `sys_logininfor` VALUES (1262, 'admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-05 10:37:48');
INSERT INTO `sys_logininfor` VALUES (1263, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-05 12:21:11');
INSERT INTO `sys_logininfor` VALUES (1264, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-05 12:23:36');
INSERT INTO `sys_logininfor` VALUES (1265, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-05 12:57:44');
INSERT INTO `sys_logininfor` VALUES (1266, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-05 12:58:25');
INSERT INTO `sys_logininfor` VALUES (1267, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-05 12:59:32');
INSERT INTO `sys_logininfor` VALUES (1268, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-05 13:05:15');
INSERT INTO `sys_logininfor` VALUES (1269, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-05 13:22:47');
INSERT INTO `sys_logininfor` VALUES (1270, 'sys damin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '1', '用户不存在/密码错误', '2026-03-05 14:47:44');
INSERT INTO `sys_logininfor` VALUES (1271, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-05 14:47:51');
INSERT INTO `sys_logininfor` VALUES (1272, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-05 14:48:32');
INSERT INTO `sys_logininfor` VALUES (1273, 'student', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-05 14:48:40');
INSERT INTO `sys_logininfor` VALUES (1274, 'student', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-05 14:49:46');
INSERT INTO `sys_logininfor` VALUES (1275, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-05 14:49:55');
INSERT INTO `sys_logininfor` VALUES (1276, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-05 15:24:42');
INSERT INTO `sys_logininfor` VALUES (1277, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-05 15:27:18');
INSERT INTO `sys_logininfor` VALUES (1278, 'teacher', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-05 15:27:53');
INSERT INTO `sys_logininfor` VALUES (1279, 'teacher', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-05 15:28:16');
INSERT INTO `sys_logininfor` VALUES (1280, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-05 15:28:37');
INSERT INTO `sys_logininfor` VALUES (1281, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-05 15:40:45');
INSERT INTO `sys_logininfor` VALUES (1282, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-05 15:51:47');
INSERT INTO `sys_logininfor` VALUES (1283, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-06 00:27:47');
INSERT INTO `sys_logininfor` VALUES (1284, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-06 00:34:27');
INSERT INTO `sys_logininfor` VALUES (1285, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-06 00:44:13');
INSERT INTO `sys_logininfor` VALUES (1286, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-06 01:17:56');
INSERT INTO `sys_logininfor` VALUES (1287, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-06 01:39:55');
INSERT INTO `sys_logininfor` VALUES (1288, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '1', '验证码错误', '2026-03-06 01:41:03');
INSERT INTO `sys_logininfor` VALUES (1289, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-06 01:41:03');
INSERT INTO `sys_logininfor` VALUES (1290, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-06 01:56:09');
INSERT INTO `sys_logininfor` VALUES (1291, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-06 01:56:45');
INSERT INTO `sys_logininfor` VALUES (1292, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-06 02:08:03');
INSERT INTO `sys_logininfor` VALUES (1293, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '1', '验证码已失效', '2026-03-06 03:37:04');
INSERT INTO `sys_logininfor` VALUES (1294, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-06 03:37:06');
INSERT INTO `sys_logininfor` VALUES (1295, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-06 05:07:16');
INSERT INTO `sys_logininfor` VALUES (1296, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-06 05:35:50');
INSERT INTO `sys_logininfor` VALUES (1297, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-06 05:36:03');
INSERT INTO `sys_logininfor` VALUES (1298, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-06 05:36:20');
INSERT INTO `sys_logininfor` VALUES (1299, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-06 05:36:31');
INSERT INTO `sys_logininfor` VALUES (1300, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-06 05:46:07');
INSERT INTO `sys_logininfor` VALUES (1301, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-06 06:04:10');
INSERT INTO `sys_logininfor` VALUES (1302, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-06 06:04:18');
INSERT INTO `sys_logininfor` VALUES (1303, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-06 06:04:22');
INSERT INTO `sys_logininfor` VALUES (1304, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-06 06:04:32');
INSERT INTO `sys_logininfor` VALUES (1305, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-06 06:05:12');
INSERT INTO `sys_logininfor` VALUES (1306, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-06 06:05:17');
INSERT INTO `sys_logininfor` VALUES (1307, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-06 06:17:13');
INSERT INTO `sys_logininfor` VALUES (1308, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-06 06:21:50');
INSERT INTO `sys_logininfor` VALUES (1309, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-06 06:22:03');
INSERT INTO `sys_logininfor` VALUES (1310, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-06 06:27:17');
INSERT INTO `sys_logininfor` VALUES (1311, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-06 06:30:18');
INSERT INTO `sys_logininfor` VALUES (1312, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-06 06:30:24');
INSERT INTO `sys_logininfor` VALUES (1313, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-06 06:33:00');
INSERT INTO `sys_logininfor` VALUES (1314, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-06 06:33:06');
INSERT INTO `sys_logininfor` VALUES (1315, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-06 06:36:46');
INSERT INTO `sys_logininfor` VALUES (1316, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-06 06:36:52');
INSERT INTO `sys_logininfor` VALUES (1317, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-06 06:39:08');
INSERT INTO `sys_logininfor` VALUES (1318, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-06 07:04:05');
INSERT INTO `sys_logininfor` VALUES (1319, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-06 13:00:36');
INSERT INTO `sys_logininfor` VALUES (1320, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-06 13:34:00');
INSERT INTO `sys_logininfor` VALUES (1321, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-06 14:59:31');
INSERT INTO `sys_logininfor` VALUES (1322, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-07 04:00:06');
INSERT INTO `sys_logininfor` VALUES (1323, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '退出成功', '2026-03-07 04:03:46');
INSERT INTO `sys_logininfor` VALUES (1324, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-07 04:04:06');
INSERT INTO `sys_logininfor` VALUES (1325, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '退出成功', '2026-03-07 04:04:55');
INSERT INTO `sys_logininfor` VALUES (1326, 'admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '1', '用户不存在/密码错误', '2026-03-07 04:05:21');
INSERT INTO `sys_logininfor` VALUES (1327, 'admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '1', '验证码错误', '2026-03-07 04:05:24');
INSERT INTO `sys_logininfor` VALUES (1328, 'admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '1', '用户不存在/密码错误', '2026-03-07 04:05:29');
INSERT INTO `sys_logininfor` VALUES (1329, 'admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-07 04:06:16');
INSERT INTO `sys_logininfor` VALUES (1330, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-07 13:59:43');
INSERT INTO `sys_logininfor` VALUES (1331, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-07 13:59:47');
INSERT INTO `sys_logininfor` VALUES (1332, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-07 13:59:57');
INSERT INTO `sys_logininfor` VALUES (1333, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-07 14:23:17');
INSERT INTO `sys_logininfor` VALUES (1334, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-07 14:44:41');
INSERT INTO `sys_logininfor` VALUES (1335, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-07 14:52:37');
INSERT INTO `sys_logininfor` VALUES (1336, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码已失效', '2026-03-07 15:01:13');
INSERT INTO `sys_logininfor` VALUES (1337, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-07 15:01:13');
INSERT INTO `sys_logininfor` VALUES (1338, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-07 15:07:37');
INSERT INTO `sys_logininfor` VALUES (1339, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-07 15:07:41');
INSERT INTO `sys_logininfor` VALUES (1340, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-07 15:15:44');
INSERT INTO `sys_logininfor` VALUES (1341, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-07 15:19:38');
INSERT INTO `sys_logininfor` VALUES (1342, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-07 15:26:21');
INSERT INTO `sys_logininfor` VALUES (1343, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-07 15:26:26');
INSERT INTO `sys_logininfor` VALUES (1344, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-07 15:30:16');
INSERT INTO `sys_logininfor` VALUES (1345, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-07 15:30:23');
INSERT INTO `sys_logininfor` VALUES (1346, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-07 15:32:10');
INSERT INTO `sys_logininfor` VALUES (1347, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-07 15:44:33');
INSERT INTO `sys_logininfor` VALUES (1348, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-07 15:51:17');
INSERT INTO `sys_logininfor` VALUES (1349, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码已失效', '2026-03-07 16:05:06');
INSERT INTO `sys_logininfor` VALUES (1350, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码错误', '2026-03-07 16:05:11');
INSERT INTO `sys_logininfor` VALUES (1351, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-07 16:05:17');
INSERT INTO `sys_logininfor` VALUES (1352, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-07 16:08:23');
INSERT INTO `sys_logininfor` VALUES (1353, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-09 05:22:14');
INSERT INTO `sys_logininfor` VALUES (1354, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-09 09:31:06');
INSERT INTO `sys_logininfor` VALUES (1355, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-09 09:59:52');
INSERT INTO `sys_logininfor` VALUES (1356, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-09 10:11:35');
INSERT INTO `sys_logininfor` VALUES (1357, 'admin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-09 10:12:02');
INSERT INTO `sys_logininfor` VALUES (1358, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-09 10:13:09');
INSERT INTO `sys_logininfor` VALUES (1359, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-09 10:13:10');
INSERT INTO `sys_logininfor` VALUES (1360, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-09 10:18:08');
INSERT INTO `sys_logininfor` VALUES (1361, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-09 10:18:16');
INSERT INTO `sys_logininfor` VALUES (1362, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-09 10:19:36');
INSERT INTO `sys_logininfor` VALUES (1363, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-09 10:20:35');
INSERT INTO `sys_logininfor` VALUES (1364, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-09 10:20:43');
INSERT INTO `sys_logininfor` VALUES (1365, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码错误', '2026-03-09 10:21:46');
INSERT INTO `sys_logininfor` VALUES (1366, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-09 10:21:46');
INSERT INTO `sys_logininfor` VALUES (1367, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码错误', '2026-03-09 10:21:46');
INSERT INTO `sys_logininfor` VALUES (1368, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-09 10:21:46');
INSERT INTO `sys_logininfor` VALUES (1369, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码已失效', '2026-03-09 10:29:12');
INSERT INTO `sys_logininfor` VALUES (1370, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-09 10:29:15');
INSERT INTO `sys_logininfor` VALUES (1371, 'admin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '1', '验证码已失效', '2026-03-09 11:06:33');
INSERT INTO `sys_logininfor` VALUES (1372, 'admin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-09 11:06:38');
INSERT INTO `sys_logininfor` VALUES (1373, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '1', '验证码已失效', '2026-03-09 11:07:46');
INSERT INTO `sys_logininfor` VALUES (1374, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-09 11:08:45');
INSERT INTO `sys_logininfor` VALUES (1375, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码错误', '2026-03-09 11:09:08');
INSERT INTO `sys_logininfor` VALUES (1376, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码错误', '2026-03-09 11:09:10');
INSERT INTO `sys_logininfor` VALUES (1377, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-09 11:09:13');
INSERT INTO `sys_logininfor` VALUES (1378, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-09 11:20:40');
INSERT INTO `sys_logininfor` VALUES (1379, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-09 11:21:38');
INSERT INTO `sys_logininfor` VALUES (1380, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-09 11:48:31');
INSERT INTO `sys_logininfor` VALUES (1381, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-09 11:48:52');
INSERT INTO `sys_logininfor` VALUES (1382, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-09 12:23:40');
INSERT INTO `sys_logininfor` VALUES (1383, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '用户不存在/密码错误', '2026-03-09 12:36:14');
INSERT INTO `sys_logininfor` VALUES (1384, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-09 12:36:21');
INSERT INTO `sys_logininfor` VALUES (1385, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-09 13:39:17');
INSERT INTO `sys_logininfor` VALUES (1386, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-09 13:44:54');
INSERT INTO `sys_logininfor` VALUES (1387, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '1', '验证码错误', '2026-03-09 13:56:13');
INSERT INTO `sys_logininfor` VALUES (1388, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-09 13:56:17');
INSERT INTO `sys_logininfor` VALUES (1389, 'admin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-09 13:57:44');
INSERT INTO `sys_logininfor` VALUES (1390, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '1', '验证码错误', '2026-03-09 14:11:41');
INSERT INTO `sys_logininfor` VALUES (1391, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-09 14:11:41');
INSERT INTO `sys_logininfor` VALUES (1392, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码错误', '2026-03-09 14:12:12');
INSERT INTO `sys_logininfor` VALUES (1393, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-09 14:12:15');
INSERT INTO `sys_logininfor` VALUES (1394, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '用户不存在/密码错误', '2026-03-09 14:14:49');
INSERT INTO `sys_logininfor` VALUES (1395, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '用户不存在/密码错误', '2026-03-09 14:14:53');
INSERT INTO `sys_logininfor` VALUES (1396, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码错误', '2026-03-09 14:14:57');
INSERT INTO `sys_logininfor` VALUES (1397, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-09 14:15:02');
INSERT INTO `sys_logininfor` VALUES (1398, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-09 15:12:49');
INSERT INTO `sys_logininfor` VALUES (1399, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-09 15:12:54');
INSERT INTO `sys_logininfor` VALUES (1400, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-09 15:13:22');
INSERT INTO `sys_logininfor` VALUES (1401, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-09 15:13:30');
INSERT INTO `sys_logininfor` VALUES (1402, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-09 15:17:16');
INSERT INTO `sys_logininfor` VALUES (1403, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-09 15:17:22');
INSERT INTO `sys_logininfor` VALUES (1404, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-09 15:17:29');
INSERT INTO `sys_logininfor` VALUES (1405, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-09 15:17:34');
INSERT INTO `sys_logininfor` VALUES (1406, 'admin', '125.47.27.44', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-10 00:33:09');
INSERT INTO `sys_logininfor` VALUES (1407, 'admin', '125.47.27.44', 'XX XX', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-10 00:33:13');
INSERT INTO `sys_logininfor` VALUES (1408, 'student', '125.47.27.44', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-10 00:33:24');
INSERT INTO `sys_logininfor` VALUES (1409, 'student', '125.47.27.44', 'XX XX', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-10 00:35:13');
INSERT INTO `sys_logininfor` VALUES (1410, 'teacher', '125.47.27.44', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-10 00:35:50');
INSERT INTO `sys_logininfor` VALUES (1411, 'teacher', '125.47.27.44', 'XX XX', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-10 00:36:01');
INSERT INTO `sys_logininfor` VALUES (1412, 'admin', '125.47.27.44', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-10 00:36:05');
INSERT INTO `sys_logininfor` VALUES (1413, 'admin', '125.47.27.44', 'XX XX', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-10 00:36:36');
INSERT INTO `sys_logininfor` VALUES (1414, 'student', '125.47.27.44', 'XX XX', 'Chrome 145', 'Windows10', '1', '验证码已失效', '2026-03-10 00:41:16');
INSERT INTO `sys_logininfor` VALUES (1415, 'student', '125.47.27.44', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-10 00:41:28');
INSERT INTO `sys_logininfor` VALUES (1416, 'student', '125.47.27.44', 'XX XX', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-10 00:47:54');
INSERT INTO `sys_logininfor` VALUES (1417, 'admin', '125.47.27.44', 'XX XX', 'Chrome 145', 'Windows10', '1', '用户不存在/密码错误', '2026-03-10 00:48:02');
INSERT INTO `sys_logininfor` VALUES (1418, 'admin', '125.47.27.44', 'XX XX', 'Chrome 145', 'Windows10', '1', '用户不存在/密码错误', '2026-03-10 00:48:08');
INSERT INTO `sys_logininfor` VALUES (1419, 'admin', '125.47.27.44', 'XX XX', 'Chrome 145', 'Windows10', '1', '用户不存在/密码错误', '2026-03-10 00:48:17');
INSERT INTO `sys_logininfor` VALUES (1420, 'admin', '125.47.27.44', 'XX XX', 'Chrome 145', 'Windows10', '1', '用户不存在/密码错误', '2026-03-10 00:48:33');
INSERT INTO `sys_logininfor` VALUES (1421, 'admin', '125.47.27.44', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-10 00:50:47');
INSERT INTO `sys_logininfor` VALUES (1422, 'admin', '125.47.27.44', 'XX XX', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-10 00:54:10');
INSERT INTO `sys_logininfor` VALUES (1423, 'teacher', '125.47.27.44', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-10 00:54:21');
INSERT INTO `sys_logininfor` VALUES (1424, 'teacher', '125.47.27.44', 'XX XX', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-10 01:06:11');
INSERT INTO `sys_logininfor` VALUES (1425, 'admin', '125.47.27.44', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-10 01:06:15');
INSERT INTO `sys_logininfor` VALUES (1426, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 02:27:22');
INSERT INTO `sys_logininfor` VALUES (1427, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-10 02:29:15');
INSERT INTO `sys_logininfor` VALUES (1428, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-10 02:32:15');
INSERT INTO `sys_logininfor` VALUES (1429, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 02:32:20');
INSERT INTO `sys_logininfor` VALUES (1430, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-10 02:39:10');
INSERT INTO `sys_logininfor` VALUES (1431, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-10 03:00:33');
INSERT INTO `sys_logininfor` VALUES (1432, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-10 03:03:31');
INSERT INTO `sys_logininfor` VALUES (1433, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-10 03:20:23');
INSERT INTO `sys_logininfor` VALUES (1434, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-10 03:31:02');
INSERT INTO `sys_logininfor` VALUES (1435, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 03:31:11');
INSERT INTO `sys_logininfor` VALUES (1436, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-10 03:33:10');
INSERT INTO `sys_logininfor` VALUES (1437, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 03:35:01');
INSERT INTO `sys_logininfor` VALUES (1438, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-10 03:36:21');
INSERT INTO `sys_logininfor` VALUES (1439, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-10 03:38:03');
INSERT INTO `sys_logininfor` VALUES (1440, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-10 03:42:09');
INSERT INTO `sys_logininfor` VALUES (1441, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-10 03:44:55');
INSERT INTO `sys_logininfor` VALUES (1442, 'admin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-10 03:45:28');
INSERT INTO `sys_logininfor` VALUES (1443, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-10 03:50:18');
INSERT INTO `sys_logininfor` VALUES (1444, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-10 03:52:23');
INSERT INTO `sys_logininfor` VALUES (1445, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码错误', '2026-03-10 03:52:29');
INSERT INTO `sys_logininfor` VALUES (1446, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 03:52:32');
INSERT INTO `sys_logininfor` VALUES (1447, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-10 03:53:11');
INSERT INTO `sys_logininfor` VALUES (1448, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-10 05:03:55');
INSERT INTO `sys_logininfor` VALUES (1449, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-10 05:32:54');
INSERT INTO `sys_logininfor` VALUES (1450, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '1', '验证码已失效', '2026-03-10 05:32:54');
INSERT INTO `sys_logininfor` VALUES (1451, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-10 05:36:20');
INSERT INTO `sys_logininfor` VALUES (1452, 'admin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-10 05:37:26');
INSERT INTO `sys_logininfor` VALUES (1453, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-10 05:44:06');
INSERT INTO `sys_logininfor` VALUES (1454, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-10 05:44:06');
INSERT INTO `sys_logininfor` VALUES (1455, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-10 05:44:06');
INSERT INTO `sys_logininfor` VALUES (1456, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '1', '验证码已失效', '2026-03-10 05:44:06');
INSERT INTO `sys_logininfor` VALUES (1457, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-10 05:51:24');
INSERT INTO `sys_logininfor` VALUES (1458, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '1', '验证码已失效', '2026-03-10 05:53:49');
INSERT INTO `sys_logininfor` VALUES (1459, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-10 05:53:51');
INSERT INTO `sys_logininfor` VALUES (1460, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-10 05:57:10');
INSERT INTO `sys_logininfor` VALUES (1461, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-10 06:00:32');
INSERT INTO `sys_logininfor` VALUES (1462, 'admin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-10 06:01:06');
INSERT INTO `sys_logininfor` VALUES (1463, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-10 06:05:44');
INSERT INTO `sys_logininfor` VALUES (1464, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 06:32:57');
INSERT INTO `sys_logininfor` VALUES (1465, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 06:35:35');
INSERT INTO `sys_logininfor` VALUES (1466, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码已失效', '2026-03-10 06:35:35');
INSERT INTO `sys_logininfor` VALUES (1467, 'admin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-10 06:51:54');
INSERT INTO `sys_logininfor` VALUES (1468, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码已失效', '2026-03-10 07:06:55');
INSERT INTO `sys_logininfor` VALUES (1469, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 07:06:55');
INSERT INTO `sys_logininfor` VALUES (1470, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-10 07:07:53');
INSERT INTO `sys_logininfor` VALUES (1471, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 07:07:58');
INSERT INTO `sys_logininfor` VALUES (1472, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-10 07:08:09');
INSERT INTO `sys_logininfor` VALUES (1473, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 07:15:00');
INSERT INTO `sys_logininfor` VALUES (1474, '20250004', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 07:33:55');
INSERT INTO `sys_logininfor` VALUES (1475, '20250004', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码已失效', '2026-03-10 07:33:55');
INSERT INTO `sys_logininfor` VALUES (1476, '20250004', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码错误', '2026-03-10 07:33:55');
INSERT INTO `sys_logininfor` VALUES (1477, 'admin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-10 07:34:05');
INSERT INTO `sys_logininfor` VALUES (1478, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-10 07:35:15');
INSERT INTO `sys_logininfor` VALUES (1479, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 07:40:22');
INSERT INTO `sys_logininfor` VALUES (1480, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-10 07:50:14');
INSERT INTO `sys_logininfor` VALUES (1481, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-10 07:55:13');
INSERT INTO `sys_logininfor` VALUES (1482, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 08:08:04');
INSERT INTO `sys_logininfor` VALUES (1483, 'admin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-10 08:11:33');
INSERT INTO `sys_logininfor` VALUES (1484, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 08:13:03');
INSERT INTO `sys_logininfor` VALUES (1485, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 08:13:09');
INSERT INTO `sys_logininfor` VALUES (1486, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-10 08:13:18');
INSERT INTO `sys_logininfor` VALUES (1487, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 08:13:32');
INSERT INTO `sys_logininfor` VALUES (1488, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-10 08:14:17');
INSERT INTO `sys_logininfor` VALUES (1489, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-10 08:14:23');
INSERT INTO `sys_logininfor` VALUES (1490, 'student', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-10 08:14:34');
INSERT INTO `sys_logininfor` VALUES (1491, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-10 08:14:49');
INSERT INTO `sys_logininfor` VALUES (1492, 'student', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-10 08:14:52');
INSERT INTO `sys_logininfor` VALUES (1493, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 08:14:58');
INSERT INTO `sys_logininfor` VALUES (1494, 'student', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-10 08:15:05');
INSERT INTO `sys_logininfor` VALUES (1495, 'admin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-10 08:15:13');
INSERT INTO `sys_logininfor` VALUES (1496, 'student', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-10 08:15:31');
INSERT INTO `sys_logininfor` VALUES (1497, 'student', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-10 08:18:01');
INSERT INTO `sys_logininfor` VALUES (1498, 'student', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-10 08:18:17');
INSERT INTO `sys_logininfor` VALUES (1499, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-10 08:18:29');
INSERT INTO `sys_logininfor` VALUES (1500, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-10 08:18:42');
INSERT INTO `sys_logininfor` VALUES (1501, 'teacher', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-10 08:18:53');
INSERT INTO `sys_logininfor` VALUES (1502, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '退出成功', '2026-03-10 08:18:53');
INSERT INTO `sys_logininfor` VALUES (1503, 'teacher', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-10 08:19:14');
INSERT INTO `sys_logininfor` VALUES (1504, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-10 08:19:30');
INSERT INTO `sys_logininfor` VALUES (1505, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-10 08:19:34');
INSERT INTO `sys_logininfor` VALUES (1506, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 08:24:02');
INSERT INTO `sys_logininfor` VALUES (1507, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-10 08:24:47');
INSERT INTO `sys_logininfor` VALUES (1508, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 08:24:55');
INSERT INTO `sys_logininfor` VALUES (1509, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-10 08:28:26');
INSERT INTO `sys_logininfor` VALUES (1510, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 08:28:36');
INSERT INTO `sys_logininfor` VALUES (1511, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 08:31:24');
INSERT INTO `sys_logininfor` VALUES (1512, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-10 08:32:20');
INSERT INTO `sys_logininfor` VALUES (1513, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 08:32:30');
INSERT INTO `sys_logininfor` VALUES (1514, 'student', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-10 08:33:20');
INSERT INTO `sys_logininfor` VALUES (1515, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-10 08:33:33');
INSERT INTO `sys_logininfor` VALUES (1516, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-10 08:33:34');
INSERT INTO `sys_logininfor` VALUES (1517, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 08:33:44');
INSERT INTO `sys_logininfor` VALUES (1518, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-10 08:36:31');
INSERT INTO `sys_logininfor` VALUES (1519, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-10 08:36:36');
INSERT INTO `sys_logininfor` VALUES (1520, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-10 08:36:46');
INSERT INTO `sys_logininfor` VALUES (1521, 'admin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '1', '用户不存在/密码错误', '2026-03-10 08:37:00');
INSERT INTO `sys_logininfor` VALUES (1522, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-10 08:37:01');
INSERT INTO `sys_logininfor` VALUES (1523, 'admin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '1', '用户不存在/密码错误', '2026-03-10 08:37:13');
INSERT INTO `sys_logininfor` VALUES (1524, 'admin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '1', '验证码错误', '2026-03-10 08:37:26');
INSERT INTO `sys_logininfor` VALUES (1525, 'admin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-10 08:37:29');
INSERT INTO `sys_logininfor` VALUES (1526, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 08:47:50');
INSERT INTO `sys_logininfor` VALUES (1527, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-10 08:48:38');
INSERT INTO `sys_logininfor` VALUES (1528, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 08:48:50');
INSERT INTO `sys_logininfor` VALUES (1529, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-10 08:50:00');
INSERT INTO `sys_logininfor` VALUES (1530, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 08:50:12');
INSERT INTO `sys_logininfor` VALUES (1531, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '退出成功', '2026-03-10 08:50:17');
INSERT INTO `sys_logininfor` VALUES (1532, 'student', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-10 08:50:29');
INSERT INTO `sys_logininfor` VALUES (1533, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 09:14:20');
INSERT INTO `sys_logininfor` VALUES (1534, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-10 09:40:42');
INSERT INTO `sys_logininfor` VALUES (1535, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 09:43:08');
INSERT INTO `sys_logininfor` VALUES (1536, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-10 09:43:14');
INSERT INTO `sys_logininfor` VALUES (1537, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 09:43:19');
INSERT INTO `sys_logininfor` VALUES (1538, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '退出成功', '2026-03-10 09:43:58');
INSERT INTO `sys_logininfor` VALUES (1539, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-10 09:44:14');
INSERT INTO `sys_logininfor` VALUES (1540, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-10 09:44:49');
INSERT INTO `sys_logininfor` VALUES (1541, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '退出成功', '2026-03-10 09:45:05');
INSERT INTO `sys_logininfor` VALUES (1542, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 09:45:05');
INSERT INTO `sys_logininfor` VALUES (1543, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-10 09:45:14');
INSERT INTO `sys_logininfor` VALUES (1544, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 09:45:23');
INSERT INTO `sys_logininfor` VALUES (1545, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-10 09:45:36');
INSERT INTO `sys_logininfor` VALUES (1546, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-10 09:47:21');
INSERT INTO `sys_logininfor` VALUES (1547, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '用户不存在/密码错误', '2026-03-10 09:47:37');
INSERT INTO `sys_logininfor` VALUES (1548, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '用户不存在/密码错误', '2026-03-10 09:47:40');
INSERT INTO `sys_logininfor` VALUES (1549, 'admin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-10 09:47:46');
INSERT INTO `sys_logininfor` VALUES (1550, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '用户不存在/密码错误', '2026-03-10 09:47:49');
INSERT INTO `sys_logininfor` VALUES (1551, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-10 09:47:55');
INSERT INTO `sys_logininfor` VALUES (1552, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 09:47:58');
INSERT INTO `sys_logininfor` VALUES (1553, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-10 09:48:18');
INSERT INTO `sys_logininfor` VALUES (1554, '20250004', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 09:48:28');
INSERT INTO `sys_logininfor` VALUES (1555, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-10 09:56:48');
INSERT INTO `sys_logininfor` VALUES (1556, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码错误', '2026-03-10 09:56:57');
INSERT INTO `sys_logininfor` VALUES (1557, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 09:57:00');
INSERT INTO `sys_logininfor` VALUES (1558, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-10 10:00:16');
INSERT INTO `sys_logininfor` VALUES (1559, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-10 10:00:47');
INSERT INTO `sys_logininfor` VALUES (1560, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-10 10:01:02');
INSERT INTO `sys_logininfor` VALUES (1561, 'student', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-10 10:01:12');
INSERT INTO `sys_logininfor` VALUES (1562, '20250004', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-10 10:16:19');
INSERT INTO `sys_logininfor` VALUES (1563, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 10:16:24');
INSERT INTO `sys_logininfor` VALUES (1564, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-10 10:21:02');
INSERT INTO `sys_logininfor` VALUES (1565, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-10 10:21:23');
INSERT INTO `sys_logininfor` VALUES (1566, 'teacher', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-10 10:21:35');
INSERT INTO `sys_logininfor` VALUES (1567, 'teacher', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-10 10:21:42');
INSERT INTO `sys_logininfor` VALUES (1568, 'student', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-10 10:21:53');
INSERT INTO `sys_logininfor` VALUES (1569, 'student', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-10 10:22:00');
INSERT INTO `sys_logininfor` VALUES (1570, 'student', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '1', '验证码已失效', '2026-03-10 10:28:06');
INSERT INTO `sys_logininfor` VALUES (1571, 'student', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-10 10:28:07');
INSERT INTO `sys_logininfor` VALUES (1572, 'student', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-10 10:28:15');
INSERT INTO `sys_logininfor` VALUES (1573, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-10 10:28:25');
INSERT INTO `sys_logininfor` VALUES (1574, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-10 10:28:43');
INSERT INTO `sys_logininfor` VALUES (1575, 'student', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-10 10:29:06');
INSERT INTO `sys_logininfor` VALUES (1576, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-10 10:29:44');
INSERT INTO `sys_logininfor` VALUES (1577, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-10 10:30:37');
INSERT INTO `sys_logininfor` VALUES (1578, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '1', '验证码错误', '2026-03-10 10:32:36');
INSERT INTO `sys_logininfor` VALUES (1579, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-10 10:32:37');
INSERT INTO `sys_logininfor` VALUES (1580, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-10 10:32:50');
INSERT INTO `sys_logininfor` VALUES (1581, 'student', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-10 10:33:00');
INSERT INTO `sys_logininfor` VALUES (1582, 'student', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-10 10:33:09');
INSERT INTO `sys_logininfor` VALUES (1583, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-10 10:38:16');
INSERT INTO `sys_logininfor` VALUES (1584, 'student', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-10 10:38:49');
INSERT INTO `sys_logininfor` VALUES (1585, 'student', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-10 10:40:50');
INSERT INTO `sys_logininfor` VALUES (1586, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-10 10:41:01');
INSERT INTO `sys_logininfor` VALUES (1587, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-10 10:50:47');
INSERT INTO `sys_logininfor` VALUES (1588, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '退出成功', '2026-03-10 10:51:16');
INSERT INTO `sys_logininfor` VALUES (1589, 'studen', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '1', '用户不存在/密码错误', '2026-03-10 10:51:27');
INSERT INTO `sys_logininfor` VALUES (1590, 'studen', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '1', '用户不存在/密码错误', '2026-03-10 10:51:31');
INSERT INTO `sys_logininfor` VALUES (1591, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-10 10:51:42');
INSERT INTO `sys_logininfor` VALUES (1592, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '退出成功', '2026-03-10 10:54:02');
INSERT INTO `sys_logininfor` VALUES (1593, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-10 10:58:56');
INSERT INTO `sys_logininfor` VALUES (1594, 'student', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-10 11:02:30');
INSERT INTO `sys_logininfor` VALUES (1595, 'student', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-10 11:02:43');
INSERT INTO `sys_logininfor` VALUES (1596, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '1', '验证码错误', '2026-03-10 11:03:03');
INSERT INTO `sys_logininfor` VALUES (1597, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-10 11:03:08');
INSERT INTO `sys_logininfor` VALUES (1598, 'sys amdin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '1', '用户不存在/密码错误', '2026-03-10 11:03:15');
INSERT INTO `sys_logininfor` VALUES (1599, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-10 11:03:25');
INSERT INTO `sys_logininfor` VALUES (1600, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-10 11:09:04');
INSERT INTO `sys_logininfor` VALUES (1601, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 11:09:22');
INSERT INTO `sys_logininfor` VALUES (1602, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-10 11:17:29');
INSERT INTO `sys_logininfor` VALUES (1603, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 11:17:50');
INSERT INTO `sys_logininfor` VALUES (1604, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-10 11:30:00');
INSERT INTO `sys_logininfor` VALUES (1605, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-10 11:33:19');
INSERT INTO `sys_logininfor` VALUES (1606, 'student', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-10 11:33:33');
INSERT INTO `sys_logininfor` VALUES (1607, 'student', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-10 11:39:23');
INSERT INTO `sys_logininfor` VALUES (1608, 'teacher', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-10 11:39:33');
INSERT INTO `sys_logininfor` VALUES (1609, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 11:39:42');
INSERT INTO `sys_logininfor` VALUES (1610, 'teacher', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-10 11:40:14');
INSERT INTO `sys_logininfor` VALUES (1611, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-10 11:40:27');
INSERT INTO `sys_logininfor` VALUES (1612, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '退出成功', '2026-03-10 11:44:50');
INSERT INTO `sys_logininfor` VALUES (1613, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '退出成功', '2026-03-10 11:44:50');
INSERT INTO `sys_logininfor` VALUES (1614, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '退出成功', '2026-03-10 11:44:50');
INSERT INTO `sys_logininfor` VALUES (1615, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-10 12:01:45');
INSERT INTO `sys_logininfor` VALUES (1616, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码错误', '2026-03-10 12:18:40');
INSERT INTO `sys_logininfor` VALUES (1617, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 12:18:41');
INSERT INTO `sys_logininfor` VALUES (1618, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 12:18:56');
INSERT INTO `sys_logininfor` VALUES (1619, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 12:22:41');
INSERT INTO `sys_logininfor` VALUES (1620, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-10 13:01:44');
INSERT INTO `sys_logininfor` VALUES (1621, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 13:01:53');
INSERT INTO `sys_logininfor` VALUES (1622, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 13:02:53');
INSERT INTO `sys_logininfor` VALUES (1623, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '1', '验证码已失效', '2026-03-10 13:19:11');
INSERT INTO `sys_logininfor` VALUES (1624, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-10 13:19:14');
INSERT INTO `sys_logininfor` VALUES (1625, 'student', '106.33.80.132', 'XX XX', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 14:09:30');
INSERT INTO `sys_logininfor` VALUES (1626, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码已失效', '2026-03-10 14:11:13');
INSERT INTO `sys_logininfor` VALUES (1627, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 14:11:13');
INSERT INTO `sys_logininfor` VALUES (1628, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 14:16:22');
INSERT INTO `sys_logininfor` VALUES (1629, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 14:18:05');
INSERT INTO `sys_logininfor` VALUES (1630, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 15:25:10');
INSERT INTO `sys_logininfor` VALUES (1631, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-10 15:25:15');
INSERT INTO `sys_logininfor` VALUES (1632, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 15:25:26');
INSERT INTO `sys_logininfor` VALUES (1633, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-10 15:54:23');
INSERT INTO `sys_logininfor` VALUES (1634, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-11 00:28:01');
INSERT INTO `sys_logininfor` VALUES (1635, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 00:29:41');
INSERT INTO `sys_logininfor` VALUES (1636, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 00:39:37');
INSERT INTO `sys_logininfor` VALUES (1637, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 00:39:43');
INSERT INTO `sys_logininfor` VALUES (1638, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-11 00:53:56');
INSERT INTO `sys_logininfor` VALUES (1639, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-11 01:08:56');
INSERT INTO `sys_logininfor` VALUES (1640, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-11 01:13:47');
INSERT INTO `sys_logininfor` VALUES (1641, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-11 01:22:49');
INSERT INTO `sys_logininfor` VALUES (1642, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-11 01:26:43');
INSERT INTO `sys_logininfor` VALUES (1643, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-11 01:30:47');
INSERT INTO `sys_logininfor` VALUES (1644, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 02:00:23');
INSERT INTO `sys_logininfor` VALUES (1645, 'admin', '106.33.242.84', 'XX XX', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 02:15:16');
INSERT INTO `sys_logininfor` VALUES (1646, 'admin', '106.33.242.84', 'XX XX', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-11 02:15:24');
INSERT INTO `sys_logininfor` VALUES (1647, 'student', '106.33.242.84', 'XX XX', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 02:15:35');
INSERT INTO `sys_logininfor` VALUES (1648, 'student', '106.33.242.84', 'XX XX', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-11 02:18:58');
INSERT INTO `sys_logininfor` VALUES (1649, 'sys admin', '106.33.242.84', 'XX XX', 'Edge 145', 'Windows >=10', '1', '用户不存在/密码错误', '2026-03-11 02:19:10');
INSERT INTO `sys_logininfor` VALUES (1650, 'sys admin', '106.33.242.84', 'XX XX', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 02:19:26');
INSERT INTO `sys_logininfor` VALUES (1651, 'sys admin', '106.33.242.84', 'XX XX', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-11 02:19:46');
INSERT INTO `sys_logininfor` VALUES (1652, 'student', '106.33.242.84', 'XX XX', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 02:19:52');
INSERT INTO `sys_logininfor` VALUES (1653, 'student', '106.33.242.84', 'XX XX', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-11 02:38:00');
INSERT INTO `sys_logininfor` VALUES (1654, 'sys admin', '106.33.242.84', 'XX XX', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 02:38:05');
INSERT INTO `sys_logininfor` VALUES (1655, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 02:39:59');
INSERT INTO `sys_logininfor` VALUES (1656, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-11 02:40:10');
INSERT INTO `sys_logininfor` VALUES (1657, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码错误', '2026-03-11 02:40:17');
INSERT INTO `sys_logininfor` VALUES (1658, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 02:40:21');
INSERT INTO `sys_logininfor` VALUES (1659, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 02:42:59');
INSERT INTO `sys_logininfor` VALUES (1660, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-11 02:43:42');
INSERT INTO `sys_logininfor` VALUES (1661, 'student', '106.33.242.84', 'XX XX', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 02:49:34');
INSERT INTO `sys_logininfor` VALUES (1662, 'student', '106.33.242.84', 'XX XX', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-11 02:49:54');
INSERT INTO `sys_logininfor` VALUES (1663, 'sys admin', '106.33.242.84', 'XX XX', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 02:50:00');
INSERT INTO `sys_logininfor` VALUES (1664, 'sys admin', '106.33.242.84', 'XX XX', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-11 02:50:53');
INSERT INTO `sys_logininfor` VALUES (1665, 'student', '106.33.242.84', 'XX XX', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 02:50:57');
INSERT INTO `sys_logininfor` VALUES (1666, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-11 02:59:08');
INSERT INTO `sys_logininfor` VALUES (1667, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '1', '验证码已失效', '2026-03-11 02:59:08');
INSERT INTO `sys_logininfor` VALUES (1668, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '退出成功', '2026-03-11 03:07:42');
INSERT INTO `sys_logininfor` VALUES (1669, 'sys admin', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-11 03:07:58');
INSERT INTO `sys_logininfor` VALUES (1670, 'student', '106.33.242.84', 'XX XX', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-11 03:09:07');
INSERT INTO `sys_logininfor` VALUES (1671, 'admin', '106.33.242.84', 'XX XX', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 03:09:14');
INSERT INTO `sys_logininfor` VALUES (1672, 'sys admin', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '退出成功', '2026-03-11 03:11:26');
INSERT INTO `sys_logininfor` VALUES (1673, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-11 03:11:41');
INSERT INTO `sys_logininfor` VALUES (1674, 'admin', '106.33.242.84', 'XX XX', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-11 03:13:55');
INSERT INTO `sys_logininfor` VALUES (1675, 'student', '106.33.242.84', 'XX XX', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 03:13:59');
INSERT INTO `sys_logininfor` VALUES (1676, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 03:18:59');
INSERT INTO `sys_logininfor` VALUES (1677, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-11 03:19:17');
INSERT INTO `sys_logininfor` VALUES (1678, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 03:19:22');
INSERT INTO `sys_logininfor` VALUES (1679, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-11 03:28:39');
INSERT INTO `sys_logininfor` VALUES (1680, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '1', '验证码错误', '2026-03-11 03:30:48');
INSERT INTO `sys_logininfor` VALUES (1681, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '1', '验证码已失效', '2026-03-11 03:32:16');
INSERT INTO `sys_logininfor` VALUES (1682, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-11 03:32:16');
INSERT INTO `sys_logininfor` VALUES (1683, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 03:40:08');
INSERT INTO `sys_logininfor` VALUES (1684, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-11 03:46:55');
INSERT INTO `sys_logininfor` VALUES (1685, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 04:05:19');
INSERT INTO `sys_logininfor` VALUES (1686, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-11 04:06:22');
INSERT INTO `sys_logininfor` VALUES (1687, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 04:06:33');
INSERT INTO `sys_logininfor` VALUES (1688, 'student', '106.33.242.84', 'XX XX', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 04:25:39');
INSERT INTO `sys_logininfor` VALUES (1689, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '退出成功', '2026-03-11 04:30:17');
INSERT INTO `sys_logininfor` VALUES (1690, 'student', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-11 04:30:38');
INSERT INTO `sys_logininfor` VALUES (1691, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 04:30:44');
INSERT INTO `sys_logininfor` VALUES (1692, 'student', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '退出成功', '2026-03-11 04:33:09');
INSERT INTO `sys_logininfor` VALUES (1693, 'teacher', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-11 04:33:23');
INSERT INTO `sys_logininfor` VALUES (1694, 'teacher', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '退出成功', '2026-03-11 04:34:49');
INSERT INTO `sys_logininfor` VALUES (1695, 'sys admin', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-11 04:35:03');
INSERT INTO `sys_logininfor` VALUES (1696, 'sys admin', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '退出成功', '2026-03-11 04:36:45');
INSERT INTO `sys_logininfor` VALUES (1697, 'teacher', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-11 04:36:57');
INSERT INTO `sys_logininfor` VALUES (1698, 'teacher', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '退出成功', '2026-03-11 04:39:51');
INSERT INTO `sys_logininfor` VALUES (1699, 'student', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '1', '验证码错误', '2026-03-11 04:40:47');
INSERT INTO `sys_logininfor` VALUES (1700, 'student', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '1', '验证码错误', '2026-03-11 04:40:55');
INSERT INTO `sys_logininfor` VALUES (1701, 'student', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-11 04:41:01');
INSERT INTO `sys_logininfor` VALUES (1702, '20250004', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 04:49:41');
INSERT INTO `sys_logininfor` VALUES (1703, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-11 05:41:38');
INSERT INTO `sys_logininfor` VALUES (1704, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '退出成功', '2026-03-11 05:41:49');
INSERT INTO `sys_logininfor` VALUES (1705, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-11 05:42:11');
INSERT INTO `sys_logininfor` VALUES (1706, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-11 08:28:16');
INSERT INTO `sys_logininfor` VALUES (1707, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-11 09:08:43');
INSERT INTO `sys_logininfor` VALUES (1708, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '1', '验证码已失效', '2026-03-11 09:16:22');
INSERT INTO `sys_logininfor` VALUES (1709, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-11 09:16:23');
INSERT INTO `sys_logininfor` VALUES (1710, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-11 09:30:11');
INSERT INTO `sys_logininfor` VALUES (1711, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-11 11:23:18');
INSERT INTO `sys_logininfor` VALUES (1712, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '退出成功', '2026-03-11 11:28:50');
INSERT INTO `sys_logininfor` VALUES (1713, 'teacher', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-11 11:29:01');
INSERT INTO `sys_logininfor` VALUES (1714, 'teacher', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '退出成功', '2026-03-11 11:31:30');
INSERT INTO `sys_logininfor` VALUES (1715, 'sys admin', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-11 11:31:39');
INSERT INTO `sys_logininfor` VALUES (1716, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-11 11:44:43');
INSERT INTO `sys_logininfor` VALUES (1717, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码已失效', '2026-03-11 11:46:48');
INSERT INTO `sys_logininfor` VALUES (1718, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 11:46:53');
INSERT INTO `sys_logininfor` VALUES (1719, 'sys admin', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-11 11:51:05');
INSERT INTO `sys_logininfor` VALUES (1720, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-11 11:53:27');
INSERT INTO `sys_logininfor` VALUES (1721, 'sys admin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '退出成功', '2026-03-11 11:56:59');
INSERT INTO `sys_logininfor` VALUES (1722, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-11 11:57:20');
INSERT INTO `sys_logininfor` VALUES (1723, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 12:01:29');
INSERT INTO `sys_logininfor` VALUES (1724, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-11 12:01:43');
INSERT INTO `sys_logininfor` VALUES (1725, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-11 12:02:13');
INSERT INTO `sys_logininfor` VALUES (1726, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 12:02:32');
INSERT INTO `sys_logininfor` VALUES (1727, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-11 12:05:59');
INSERT INTO `sys_logininfor` VALUES (1728, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 12:06:15');
INSERT INTO `sys_logininfor` VALUES (1729, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-11 12:08:46');
INSERT INTO `sys_logininfor` VALUES (1730, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-11 12:18:09');
INSERT INTO `sys_logininfor` VALUES (1731, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-11 12:21:23');
INSERT INTO `sys_logininfor` VALUES (1732, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-11 12:21:59');
INSERT INTO `sys_logininfor` VALUES (1733, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '1', '验证码已失效', '2026-03-11 12:25:17');
INSERT INTO `sys_logininfor` VALUES (1734, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-11 12:25:22');
INSERT INTO `sys_logininfor` VALUES (1735, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-11 12:35:53');
INSERT INTO `sys_logininfor` VALUES (1736, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '1', '验证码已失效', '2026-03-11 12:39:50');
INSERT INTO `sys_logininfor` VALUES (1737, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '1', '验证码错误', '2026-03-11 12:39:55');
INSERT INTO `sys_logininfor` VALUES (1738, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-11 12:40:02');
INSERT INTO `sys_logininfor` VALUES (1739, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-11 12:43:27');
INSERT INTO `sys_logininfor` VALUES (1740, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-11 12:53:22');
INSERT INTO `sys_logininfor` VALUES (1741, 'admin', '171.10.80.56', 'XX XX', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 13:06:23');
INSERT INTO `sys_logininfor` VALUES (1742, 'admin', '171.10.80.56', 'XX XX', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-11 13:06:36');
INSERT INTO `sys_logininfor` VALUES (1743, 'student', '171.10.80.56', 'XX XX', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 13:06:44');
INSERT INTO `sys_logininfor` VALUES (1744, 'student', '171.10.80.56', 'XX XX', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 13:23:07');
INSERT INTO `sys_logininfor` VALUES (1745, 'student', '171.10.80.56', 'XX XX', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 13:38:08');
INSERT INTO `sys_logininfor` VALUES (1746, 'student', '171.10.80.56', 'XX XX', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-11 13:38:22');
INSERT INTO `sys_logininfor` VALUES (1747, 'student', '171.10.80.56', 'XX XX', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 13:38:46');
INSERT INTO `sys_logininfor` VALUES (1748, 'student', '171.10.80.56', 'XX XX', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-11 13:40:46');
INSERT INTO `sys_logininfor` VALUES (1749, 'sys admin', '171.10.80.56', 'XX XX', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 13:40:54');
INSERT INTO `sys_logininfor` VALUES (1750, 'sys admin', '171.10.80.56', 'XX XX', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-11 13:41:17');
INSERT INTO `sys_logininfor` VALUES (1751, 'teacher', '171.10.80.56', 'XX XX', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 13:41:45');
INSERT INTO `sys_logininfor` VALUES (1752, 'teacher', '171.10.80.56', 'XX XX', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-11 13:43:26');
INSERT INTO `sys_logininfor` VALUES (1753, 'student', '171.10.80.56', 'XX XX', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 13:43:32');
INSERT INTO `sys_logininfor` VALUES (1754, 'student', '120.219.112.209', 'XX XX', 'WeChat 8.0.69', 'iOS 18.5', '0', '登录成功', '2026-03-11 13:45:54');
INSERT INTO `sys_logininfor` VALUES (1755, 'student', '120.219.112.209', 'XX XX', 'WeChat 8.0.69', 'iOS 18.5', '0', '退出成功', '2026-03-11 13:46:31');
INSERT INTO `sys_logininfor` VALUES (1756, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 13:57:33');
INSERT INTO `sys_logininfor` VALUES (1757, 'admin', '125.47.27.23', 'XX XX', 'WeChat 7.0.20.1781', 'Windows10', '0', '登录成功', '2026-03-11 13:59:24');
INSERT INTO `sys_logininfor` VALUES (1758, 'admin', '125.47.27.23', 'XX XX', 'WeChat 7.0.20.1781', 'Windows10', '0', '退出成功', '2026-03-11 13:59:34');
INSERT INTO `sys_logininfor` VALUES (1759, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-11 14:00:17');
INSERT INTO `sys_logininfor` VALUES (1760, 'wwwang', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', 'Expected one result (or null) to be returned by selectOne(), but found: 2', '2026-03-11 14:00:26');
INSERT INTO `sys_logininfor` VALUES (1761, 'wwwang', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', 'Expected one result (or null) to be returned by selectOne(), but found: 2', '2026-03-11 14:01:23');
INSERT INTO `sys_logininfor` VALUES (1762, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 14:01:33');
INSERT INTO `sys_logininfor` VALUES (1763, 'sys admin', '223.160.120.125', 'XX XX', 'Chrome 143', 'Windows10', '1', '用户不存在/密码错误', '2026-03-11 14:03:26');
INSERT INTO `sys_logininfor` VALUES (1764, 'sys admin', '223.160.120.125', 'XX XX', 'Chrome 143', 'Windows10', '1', '验证码错误', '2026-03-11 14:03:33');
INSERT INTO `sys_logininfor` VALUES (1765, 'sys admin', '223.160.120.125', 'XX XX', 'Chrome 143', 'Windows10', '1', '用户不存在/密码错误', '2026-03-11 14:03:37');
INSERT INTO `sys_logininfor` VALUES (1766, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-11 14:03:43');
INSERT INTO `sys_logininfor` VALUES (1767, 'sys admin', '223.160.120.125', 'XX XX', 'Chrome 143', 'Windows10', '1', '验证码错误', '2026-03-11 14:03:47');
INSERT INTO `sys_logininfor` VALUES (1768, 'sys admin', '223.160.120.125', 'XX XX', 'Chrome 143', 'Windows10', '1', '验证码错误', '2026-03-11 14:03:52');
INSERT INTO `sys_logininfor` VALUES (1769, 'wwwang', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', 'Expected one result (or null) to be returned by selectOne(), but found: 2', '2026-03-11 14:03:53');
INSERT INTO `sys_logininfor` VALUES (1770, 'wwwang', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码错误', '2026-03-11 14:03:56');
INSERT INTO `sys_logininfor` VALUES (1771, 'sys admin', '223.160.120.125', 'XX XX', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-11 14:03:57');
INSERT INTO `sys_logininfor` VALUES (1772, 'wwwang', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', 'Expected one result (or null) to be returned by selectOne(), but found: 2', '2026-03-11 14:04:11');
INSERT INTO `sys_logininfor` VALUES (1773, 'sys admin', '223.160.120.125', 'XX XX', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-11 14:04:27');
INSERT INTO `sys_logininfor` VALUES (1774, 'teacher', '223.160.120.125', 'XX XX', 'Chrome 143', 'Windows10', '1', '用户不存在/密码错误', '2026-03-11 14:04:35');
INSERT INTO `sys_logininfor` VALUES (1775, 'teacher', '223.160.120.125', 'XX XX', 'Chrome 143', 'Windows10', '1', '验证码错误', '2026-03-11 14:04:41');
INSERT INTO `sys_logininfor` VALUES (1776, 'teacher', '223.160.120.125', 'XX XX', 'Chrome 143', 'Windows10', '1', '用户不存在/密码错误', '2026-03-11 14:04:45');
INSERT INTO `sys_logininfor` VALUES (1777, 'student', '223.160.120.125', 'XX XX', 'Chrome 143', 'Windows10', '1', '用户不存在/密码错误', '2026-03-11 14:04:57');
INSERT INTO `sys_logininfor` VALUES (1778, 'student', '223.160.120.125', 'XX XX', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-11 14:05:22');
INSERT INTO `sys_logininfor` VALUES (1779, 'wwwang', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '注册成功', '2026-03-11 14:05:51');
INSERT INTO `sys_logininfor` VALUES (1780, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 14:06:16');
INSERT INTO `sys_logininfor` VALUES (1781, 'student', '120.219.112.209', 'XX XX', 'WeChat 8.0.69', 'iOS 18.5', '0', '登录成功', '2026-03-11 14:06:36');
INSERT INTO `sys_logininfor` VALUES (1782, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-11 14:07:27');
INSERT INTO `sys_logininfor` VALUES (1783, 'wwwang', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 14:07:38');
INSERT INTO `sys_logininfor` VALUES (1784, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 14:11:54');
INSERT INTO `sys_logininfor` VALUES (1785, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-11 14:13:22');
INSERT INTO `sys_logininfor` VALUES (1786, 'mzq', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '注册成功', '2026-03-11 14:13:44');
INSERT INTO `sys_logininfor` VALUES (1787, 'mzq', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 14:14:25');
INSERT INTO `sys_logininfor` VALUES (1788, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 14:18:21');
INSERT INTO `sys_logininfor` VALUES (1789, 'mzq', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-11 14:29:27');
INSERT INTO `sys_logininfor` VALUES (1790, 'mzq', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 14:29:31');
INSERT INTO `sys_logininfor` VALUES (1791, 'mzq', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-11 14:57:54');
INSERT INTO `sys_logininfor` VALUES (1792, 'mzq', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码错误', '2026-03-11 14:57:59');
INSERT INTO `sys_logininfor` VALUES (1793, 'mzq', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 14:58:05');
INSERT INTO `sys_logininfor` VALUES (1794, 'mzq', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 15:28:32');
INSERT INTO `sys_logininfor` VALUES (1795, 'mzq', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-11 15:29:29');
INSERT INTO `sys_logininfor` VALUES (1796, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 15:29:41');
INSERT INTO `sys_logininfor` VALUES (1797, 'mzq', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 15:31:05');
INSERT INTO `sys_logininfor` VALUES (1798, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 15:45:47');
INSERT INTO `sys_logininfor` VALUES (1799, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-11 15:53:54');
INSERT INTO `sys_logininfor` VALUES (1800, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 15:53:58');
INSERT INTO `sys_logininfor` VALUES (1801, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 16:02:42');
INSERT INTO `sys_logininfor` VALUES (1802, 'mzq', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码已失效', '2026-03-11 16:15:41');
INSERT INTO `sys_logininfor` VALUES (1803, 'mzq', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 16:15:45');
INSERT INTO `sys_logininfor` VALUES (1804, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-11 16:16:30');
INSERT INTO `sys_logininfor` VALUES (1805, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 16:16:35');
INSERT INTO `sys_logininfor` VALUES (1806, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-11 16:27:43');
INSERT INTO `sys_logininfor` VALUES (1807, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 16:28:52');
INSERT INTO `sys_logininfor` VALUES (1808, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-11 16:33:59');
INSERT INTO `sys_logininfor` VALUES (1809, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 16:34:02');
INSERT INTO `sys_logininfor` VALUES (1810, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-11 16:41:38');
INSERT INTO `sys_logininfor` VALUES (1811, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-11 16:46:46');
INSERT INTO `sys_logininfor` VALUES (1812, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 16:46:52');
INSERT INTO `sys_logininfor` VALUES (1813, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-11 16:48:42');
INSERT INTO `sys_logininfor` VALUES (1814, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 16:48:51');
INSERT INTO `sys_logininfor` VALUES (1815, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-11 16:56:59');
INSERT INTO `sys_logininfor` VALUES (1816, 'admin', '106.34.97.175', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-12 00:24:30');
INSERT INTO `sys_logininfor` VALUES (1817, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-12 00:39:08');
INSERT INTO `sys_logininfor` VALUES (1818, 'student', '125.47.27.44', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-12 00:41:30');
INSERT INTO `sys_logininfor` VALUES (1819, 'sys admin', '106.34.97.175', 'XX XX', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-12 00:42:11');
INSERT INTO `sys_logininfor` VALUES (1820, 'sys_admin', '219.157.149.116', 'XX XX', 'Chrome 145', 'Windows10', '1', '用户不存在/密码错误', '2026-03-12 00:42:41');
INSERT INTO `sys_logininfor` VALUES (1821, 'sys_admin', '219.157.149.116', 'XX XX', 'Chrome 145', 'Windows10', '1', '用户不存在/密码错误', '2026-03-12 00:43:08');
INSERT INTO `sys_logininfor` VALUES (1822, 'sys admin', '219.157.149.116', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-12 00:43:14');
INSERT INTO `sys_logininfor` VALUES (1823, 'sys admin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-12 00:44:19');
INSERT INTO `sys_logininfor` VALUES (1824, 'student', '125.47.27.44', 'XX XX', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-12 00:44:39');
INSERT INTO `sys_logininfor` VALUES (1825, 'teacher', '125.47.27.44', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-12 00:44:48');
INSERT INTO `sys_logininfor` VALUES (1826, 'teacher', '125.47.27.44', 'XX XX', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-12 00:45:27');
INSERT INTO `sys_logininfor` VALUES (1827, 'wwwang', '125.47.27.44', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-12 00:45:35');
INSERT INTO `sys_logininfor` VALUES (1828, 'admin', '219.157.149.116', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-12 01:10:33');
INSERT INTO `sys_logininfor` VALUES (1829, 'student', '106.33.146.132', 'XX XX', 'WeChat 8.0.69.3040', 'Android 16', '0', '登录成功', '2026-03-12 01:11:21');
INSERT INTO `sys_logininfor` VALUES (1830, 'student', '125.47.27.44', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-12 01:11:23');
INSERT INTO `sys_logininfor` VALUES (1831, 'student', '125.47.27.44', 'XX XX', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-12 01:11:48');
INSERT INTO `sys_logininfor` VALUES (1832, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-12 01:11:55');
INSERT INTO `sys_logininfor` VALUES (1833, 'teacher', '125.47.27.44', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-12 01:11:56');
INSERT INTO `sys_logininfor` VALUES (1834, 'teacher', '125.47.27.44', 'XX XX', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-12 01:12:25');
INSERT INTO `sys_logininfor` VALUES (1835, 'admin', '219.155.93.120', 'XX XX', 'WeChat 7.0.20.1781', 'Windows10', '0', '登录成功', '2026-03-12 01:12:30');
INSERT INTO `sys_logininfor` VALUES (1836, 'admin', '219.155.93.120', 'XX XX', 'WeChat 7.0.20.1781', 'Windows10', '0', '退出成功', '2026-03-12 01:12:34');
INSERT INTO `sys_logininfor` VALUES (1837, 'sys admin', '125.47.27.44', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-12 01:12:34');
INSERT INTO `sys_logininfor` VALUES (1838, 'mzq', '219.155.93.120', 'XX XX', 'WeChat 7.0.20.1781', 'Windows10', '0', '登录成功', '2026-03-12 01:12:42');
INSERT INTO `sys_logininfor` VALUES (1839, 'admin', '219.157.149.116', 'XX XX', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-12 01:14:36');
INSERT INTO `sys_logininfor` VALUES (1840, 'student', '219.157.149.116', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-12 01:14:46');
INSERT INTO `sys_logininfor` VALUES (1841, '20250003', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-12 01:18:44');
INSERT INTO `sys_logininfor` VALUES (1842, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-12 01:18:51');
INSERT INTO `sys_logininfor` VALUES (1843, 'student', '219.157.149.116', 'XX XX', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-12 01:25:44');
INSERT INTO `sys_logininfor` VALUES (1844, 'sys admin', '219.157.149.116', 'XX XX', 'Chrome 145', 'Windows10', '1', '用户不存在/密码错误', '2026-03-12 01:26:03');
INSERT INTO `sys_logininfor` VALUES (1845, 'sys admin', '219.157.149.116', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-12 01:26:10');
INSERT INTO `sys_logininfor` VALUES (1846, 'sys admin', '219.157.149.116', 'XX XX', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-12 01:28:43');
INSERT INTO `sys_logininfor` VALUES (1847, 'teacher', '219.157.149.116', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-12 01:28:52');
INSERT INTO `sys_logininfor` VALUES (1848, 'sys admin', '125.47.27.44', 'XX XX', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-12 01:34:05');
INSERT INTO `sys_logininfor` VALUES (1849, 'wwwang', '125.47.27.44', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-12 01:35:50');
INSERT INTO `sys_logininfor` VALUES (1850, 'teacher', '219.157.149.116', 'XX XX', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-12 01:36:05');
INSERT INTO `sys_logininfor` VALUES (1851, 'sysAdmin', '219.157.149.116', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-12 01:36:13');
INSERT INTO `sys_logininfor` VALUES (1852, 'wwwang', '125.47.27.44', 'XX XX', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-12 01:39:49');
INSERT INTO `sys_logininfor` VALUES (1853, 'sysAdmin', '125.47.27.44', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-12 01:39:59');
INSERT INTO `sys_logininfor` VALUES (1854, 'sysAdmin', '125.47.27.44', 'XX XX', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-12 01:43:13');
INSERT INTO `sys_logininfor` VALUES (1855, 'sysAdmin', '125.47.27.44', 'XX XX', 'Chrome 145', 'Windows10', '1', '用户不存在/密码错误', '2026-03-12 01:43:22');
INSERT INTO `sys_logininfor` VALUES (1856, 'sysAdmin', '125.47.27.44', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-12 01:43:28');
INSERT INTO `sys_logininfor` VALUES (1857, 'admin', '219.157.149.116', 'XX XX', 'Chrome 145', 'Windows10', '1', '验证码错误', '2026-03-12 02:35:10');
INSERT INTO `sys_logininfor` VALUES (1858, 'admin', '219.157.149.116', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-12 02:35:14');
INSERT INTO `sys_logininfor` VALUES (1859, 'admin', '219.157.149.116', 'XX XX', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-12 02:35:22');
INSERT INTO `sys_logininfor` VALUES (1860, 'student', '219.157.149.116', 'XX XX', 'Chrome 145', 'Windows10', '1', '用户不存在/密码错误', '2026-03-12 02:35:30');
INSERT INTO `sys_logininfor` VALUES (1861, 'student', '219.157.149.116', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-12 02:35:39');
INSERT INTO `sys_logininfor` VALUES (1862, 'student', '219.157.149.116', 'XX XX', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-12 02:43:28');
INSERT INTO `sys_logininfor` VALUES (1863, 'teacher', '219.157.149.116', 'XX XX', 'Chrome 145', 'Windows10', '1', '用户不存在/密码错误', '2026-03-12 02:43:37');
INSERT INTO `sys_logininfor` VALUES (1864, 'wwwang', '219.157.149.116', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-12 02:43:54');
INSERT INTO `sys_logininfor` VALUES (1865, 'wwwang', '219.157.149.116', 'XX XX', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-12 02:47:58');
INSERT INTO `sys_logininfor` VALUES (1866, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-12 02:58:56');
INSERT INTO `sys_logininfor` VALUES (1867, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-12 04:45:37');
INSERT INTO `sys_logininfor` VALUES (1868, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-12 05:18:44');
INSERT INTO `sys_logininfor` VALUES (1869, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-12 05:42:13');
INSERT INTO `sys_logininfor` VALUES (1870, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-12 05:44:59');
INSERT INTO `sys_logininfor` VALUES (1871, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-12 06:40:09');
INSERT INTO `sys_logininfor` VALUES (1872, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-12 06:40:41');
INSERT INTO `sys_logininfor` VALUES (1873, 'teacher', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-12 06:41:07');
INSERT INTO `sys_logininfor` VALUES (1874, 'teacher', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-12 06:41:23');
INSERT INTO `sys_logininfor` VALUES (1875, 'student', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '1', '验证码错误', '2026-03-12 06:41:34');
INSERT INTO `sys_logininfor` VALUES (1876, 'student', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-12 06:41:41');
INSERT INTO `sys_logininfor` VALUES (1877, 'student', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-12 06:42:09');
INSERT INTO `sys_logininfor` VALUES (1878, 'teacher', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-12 06:42:18');
INSERT INTO `sys_logininfor` VALUES (1879, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-12 06:42:34');
INSERT INTO `sys_logininfor` VALUES (1880, 'teacher', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-12 06:42:38');
INSERT INTO `sys_logininfor` VALUES (1881, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '1', '验证码错误', '2026-03-12 06:52:48');
INSERT INTO `sys_logininfor` VALUES (1882, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-12 06:52:52');
INSERT INTO `sys_logininfor` VALUES (1883, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-12 06:58:47');
INSERT INTO `sys_logininfor` VALUES (1884, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-12 07:04:25');
INSERT INTO `sys_logininfor` VALUES (1885, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-12 07:41:09');
INSERT INTO `sys_logininfor` VALUES (1886, 'student', '182.118.233.132', 'XX XX', 'WeChat 7.0.20.1781', 'Windows10', '0', '登录成功', '2026-03-12 07:51:54');
INSERT INTO `sys_logininfor` VALUES (1887, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-12 08:20:04');
INSERT INTO `sys_logininfor` VALUES (1888, 'sysAdmin', '171.12.71.207', 'XX XX', 'Edge 145', 'Windows >=10', '1', '验证码错误', '2026-03-12 08:28:06');
INSERT INTO `sys_logininfor` VALUES (1889, 'sysAdmin', '171.12.71.207', 'XX XX', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-12 08:28:09');
INSERT INTO `sys_logininfor` VALUES (1890, 'teacher', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-12 08:30:13');
INSERT INTO `sys_logininfor` VALUES (1891, 'teacher', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-12 08:30:51');
INSERT INTO `sys_logininfor` VALUES (1892, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-12 08:31:02');
INSERT INTO `sys_logininfor` VALUES (1893, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-12 08:36:14');
INSERT INTO `sys_logininfor` VALUES (1894, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-12 09:36:11');
INSERT INTO `sys_logininfor` VALUES (1895, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-12 09:39:51');
INSERT INTO `sys_logininfor` VALUES (1896, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-12 09:41:47');
INSERT INTO `sys_logininfor` VALUES (1897, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-12 09:48:04');
INSERT INTO `sys_logininfor` VALUES (1898, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-12 09:53:14');
INSERT INTO `sys_logininfor` VALUES (1899, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-12 09:57:49');
INSERT INTO `sys_logininfor` VALUES (1900, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-12 10:44:37');
INSERT INTO `sys_logininfor` VALUES (1901, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '1', '验证码已失效', '2026-03-12 10:47:39');
INSERT INTO `sys_logininfor` VALUES (1902, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-12 10:47:40');
INSERT INTO `sys_logininfor` VALUES (1903, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '退出成功', '2026-03-12 10:55:22');
INSERT INTO `sys_logininfor` VALUES (1904, 'teacher', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-12 10:55:36');
INSERT INTO `sys_logininfor` VALUES (1905, 'sysAdmin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-12 11:19:20');
INSERT INTO `sys_logininfor` VALUES (1906, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-12 11:19:49');
INSERT INTO `sys_logininfor` VALUES (1907, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-12 11:28:39');
INSERT INTO `sys_logininfor` VALUES (1908, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '1', '验证码错误', '2026-03-12 12:05:50');
INSERT INTO `sys_logininfor` VALUES (1909, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '1', '验证码错误', '2026-03-12 12:05:54');
INSERT INTO `sys_logininfor` VALUES (1910, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-12 12:05:57');
INSERT INTO `sys_logininfor` VALUES (1911, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-12 12:07:59');
INSERT INTO `sys_logininfor` VALUES (1912, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-12 12:08:04');
INSERT INTO `sys_logininfor` VALUES (1913, 'teacher', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-12 12:08:08');
INSERT INTO `sys_logininfor` VALUES (1914, 'teacher', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-12 12:20:51');
INSERT INTO `sys_logininfor` VALUES (1915, 'student', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-12 12:21:02');
INSERT INTO `sys_logininfor` VALUES (1916, 'student', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-12 12:21:56');
INSERT INTO `sys_logininfor` VALUES (1917, '蒋真娇', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '注册成功', '2026-03-12 12:22:20');
INSERT INTO `sys_logininfor` VALUES (1918, '蒋真娇', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-12 12:23:45');
INSERT INTO `sys_logininfor` VALUES (1919, 'wq', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '注册成功', '2026-03-12 12:24:15');
INSERT INTO `sys_logininfor` VALUES (1920, 'wq', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码已失效', '2026-03-12 12:24:24');
INSERT INTO `sys_logininfor` VALUES (1921, 'wq', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-12 12:24:28');
INSERT INTO `sys_logininfor` VALUES (1922, 'admin', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '1', '验证码已失效', '2026-03-12 12:32:02');
INSERT INTO `sys_logininfor` VALUES (1923, 'admin', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-12 12:32:12');
INSERT INTO `sys_logininfor` VALUES (1924, '祝悦', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '注册成功', '2026-03-12 12:39:37');
INSERT INTO `sys_logininfor` VALUES (1925, '祝悦', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '1', '验证码已失效', '2026-03-12 12:39:55');
INSERT INTO `sys_logininfor` VALUES (1926, '祝悦', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '1', '验证码错误', '2026-03-12 12:39:56');
INSERT INTO `sys_logininfor` VALUES (1927, '祝悦', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-12 12:40:00');
INSERT INTO `sys_logininfor` VALUES (1928, '祝悦', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '退出成功', '2026-03-12 12:43:47');
INSERT INTO `sys_logininfor` VALUES (1929, 'wq', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-12 12:44:21');
INSERT INTO `sys_logininfor` VALUES (1930, 'wq', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-12 12:44:26');
INSERT INTO `sys_logininfor` VALUES (1931, 'wq', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-12 12:44:54');
INSERT INTO `sys_logininfor` VALUES (1932, '蒋真娇', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-12 12:45:30');
INSERT INTO `sys_logininfor` VALUES (1933, '241210200327', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '用户不存在/密码错误', '2026-03-12 12:45:52');
INSERT INTO `sys_logininfor` VALUES (1934, '241210200624', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '注册成功', '2026-03-12 12:45:55');
INSERT INTO `sys_logininfor` VALUES (1935, '241210200327', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '注册成功', '2026-03-12 12:46:13');
INSERT INTO `sys_logininfor` VALUES (1936, '蒋真娇', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-12 12:46:34');
INSERT INTO `sys_logininfor` VALUES (1937, '241210200327', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-12 12:47:16');
INSERT INTO `sys_logininfor` VALUES (1938, '蒋真娇', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-12 12:47:34');
INSERT INTO `sys_logininfor` VALUES (1939, '241210200624', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-12 12:47:51');
INSERT INTO `sys_logininfor` VALUES (1940, '241210100332', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '注册成功', '2026-03-12 12:48:00');
INSERT INTO `sys_logininfor` VALUES (1941, '241210100332', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '1', '验证码已失效', '2026-03-12 12:48:08');
INSERT INTO `sys_logininfor` VALUES (1942, '241210100332', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-12 12:48:13');
INSERT INTO `sys_logininfor` VALUES (1943, '241210200624', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-12 12:55:42');
INSERT INTO `sys_logininfor` VALUES (1944, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-12 13:03:53');
INSERT INTO `sys_logininfor` VALUES (1945, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-12 13:03:56');
INSERT INTO `sys_logininfor` VALUES (1946, '241210200625', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '注册成功', '2026-03-12 13:04:23');
INSERT INTO `sys_logininfor` VALUES (1947, '241210200625', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '1', '验证码已失效', '2026-03-12 13:04:32');
INSERT INTO `sys_logininfor` VALUES (1948, '241210200625', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-12 13:04:37');
INSERT INTO `sys_logininfor` VALUES (1949, '241210200624', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-12 13:18:57');
INSERT INTO `sys_logininfor` VALUES (1950, 'teacher', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-12 13:19:06');
INSERT INTO `sys_logininfor` VALUES (1951, 'teacher', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-12 13:20:56');
INSERT INTO `sys_logininfor` VALUES (1952, '王弯弯', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '1', '用户不存在/密码错误', '2026-03-12 13:21:22');
INSERT INTO `sys_logininfor` VALUES (1953, 'admin', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-12 13:22:17');
INSERT INTO `sys_logininfor` VALUES (1954, '241210200327', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-12 13:28:24');
INSERT INTO `sys_logininfor` VALUES (1955, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-12 13:29:10');
INSERT INTO `sys_logininfor` VALUES (1956, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-12 13:30:09');
INSERT INTO `sys_logininfor` VALUES (1957, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '1', '验证码已失效', '2026-03-12 13:33:29');
INSERT INTO `sys_logininfor` VALUES (1958, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '1', '验证码错误', '2026-03-12 13:33:29');
INSERT INTO `sys_logininfor` VALUES (1959, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '1', '验证码已失效', '2026-03-12 13:33:29');
INSERT INTO `sys_logininfor` VALUES (1960, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '1', '验证码已失效', '2026-03-12 13:33:29');
INSERT INTO `sys_logininfor` VALUES (1961, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '1', '验证码已失效', '2026-03-12 13:33:29');
INSERT INTO `sys_logininfor` VALUES (1962, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-12 13:33:32');
INSERT INTO `sys_logininfor` VALUES (1963, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-12 13:34:09');
INSERT INTO `sys_logininfor` VALUES (1964, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-12 13:35:02');
INSERT INTO `sys_logininfor` VALUES (1965, 'admin', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '退出成功', '2026-03-12 13:36:00');
INSERT INTO `sys_logininfor` VALUES (1966, 'sysAdmin', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-12 13:36:20');
INSERT INTO `sys_logininfor` VALUES (1967, '241210100332', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '退出成功', '2026-03-12 13:40:20');
INSERT INTO `sys_logininfor` VALUES (1968, 'sysAdmin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-12 13:41:01');
INSERT INTO `sys_logininfor` VALUES (1969, 'sysAdmin', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '退出成功', '2026-03-12 13:43:06');
INSERT INTO `sys_logininfor` VALUES (1970, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-12 13:43:18');
INSERT INTO `sys_logininfor` VALUES (1971, 'sysAdmin', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '退出成功', '2026-03-12 13:43:19');
INSERT INTO `sys_logininfor` VALUES (1972, '241210200830', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '注册成功', '2026-03-12 13:43:47');
INSERT INTO `sys_logininfor` VALUES (1973, '241210200830', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '1', '验证码已失效', '2026-03-12 13:44:48');
INSERT INTO `sys_logininfor` VALUES (1974, '241210200830', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-12 13:44:54');
INSERT INTO `sys_logininfor` VALUES (1975, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-12 13:56:44');
INSERT INTO `sys_logininfor` VALUES (1976, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-12 13:56:49');
INSERT INTO `sys_logininfor` VALUES (1977, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码错误', '2026-03-12 13:57:05');
INSERT INTO `sys_logininfor` VALUES (1978, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '用户不存在/密码错误', '2026-03-12 13:57:11');
INSERT INTO `sys_logininfor` VALUES (1979, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-12 13:57:24');
INSERT INTO `sys_logininfor` VALUES (1980, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '退出成功', '2026-03-12 14:01:04');
INSERT INTO `sys_logininfor` VALUES (1981, '241210100332', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-12 14:01:28');
INSERT INTO `sys_logininfor` VALUES (1982, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-12 14:02:35');
INSERT INTO `sys_logininfor` VALUES (1983, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-12 14:02:40');
INSERT INTO `sys_logininfor` VALUES (1984, '241210200830', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '退出成功', '2026-03-12 14:13:09');
INSERT INTO `sys_logininfor` VALUES (1985, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-12 14:13:25');
INSERT INTO `sys_logininfor` VALUES (1986, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-12 14:29:15');
INSERT INTO `sys_logininfor` VALUES (1987, '241210200327', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-12 14:29:21');
INSERT INTO `sys_logininfor` VALUES (1988, '241210200327', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-12 14:29:33');
INSERT INTO `sys_logininfor` VALUES (1989, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-12 14:29:39');
INSERT INTO `sys_logininfor` VALUES (1990, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-12 15:47:04');
INSERT INTO `sys_logininfor` VALUES (1991, '241210100332', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-12 16:03:41');
INSERT INTO `sys_logininfor` VALUES (1992, '20250003', '182.118.239.129', 'XX XX', 'WeChat 8.0.69.3040', 'Android 16', '0', '登录成功', '2026-03-12 16:24:50');
INSERT INTO `sys_logininfor` VALUES (1993, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-13 01:32:10');
INSERT INTO `sys_logininfor` VALUES (1994, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '1', '验证码错误', '2026-03-13 01:32:10');
INSERT INTO `sys_logininfor` VALUES (1995, 'student', '106.34.149.221', 'XX XX', 'WeChat 8.0.69.3040', 'Android 16', '0', '登录成功', '2026-03-13 01:39:58');
INSERT INTO `sys_logininfor` VALUES (1996, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-13 02:32:30');
INSERT INTO `sys_logininfor` VALUES (1997, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-13 02:40:43');
INSERT INTO `sys_logininfor` VALUES (1998, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-13 02:43:11');
INSERT INTO `sys_logininfor` VALUES (1999, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-13 02:49:32');
INSERT INTO `sys_logininfor` VALUES (2000, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-13 02:59:11');
INSERT INTO `sys_logininfor` VALUES (2001, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-13 03:09:52');
INSERT INTO `sys_logininfor` VALUES (2002, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-13 03:10:44');
INSERT INTO `sys_logininfor` VALUES (2003, '241210200624', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-13 03:11:04');
INSERT INTO `sys_logininfor` VALUES (2004, '241210200624', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-13 03:12:12');
INSERT INTO `sys_logininfor` VALUES (2005, '王弯弯', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '1', '用户不存在/密码错误', '2026-03-13 03:12:23');
INSERT INTO `sys_logininfor` VALUES (2006, 'teacher', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-13 03:12:39');
INSERT INTO `sys_logininfor` VALUES (2007, 'teacher', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-13 03:13:29');
INSERT INTO `sys_logininfor` VALUES (2008, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-13 03:15:30');
INSERT INTO `sys_logininfor` VALUES (2009, 'teacher', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-13 03:31:24');
INSERT INTO `sys_logininfor` VALUES (2010, 'teacher', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-13 03:31:34');
INSERT INTO `sys_logininfor` VALUES (2011, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-13 03:31:42');
INSERT INTO `sys_logininfor` VALUES (2012, 'student', '39.144.29.77', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-13 03:55:12');
INSERT INTO `sys_logininfor` VALUES (2013, 'student', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-13 04:22:55');
INSERT INTO `sys_logininfor` VALUES (2014, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-13 04:23:54');
INSERT INTO `sys_logininfor` VALUES (2015, 'student', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-13 04:27:55');
INSERT INTO `sys_logininfor` VALUES (2016, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-13 04:28:00');
INSERT INTO `sys_logininfor` VALUES (2017, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-13 04:28:21');
INSERT INTO `sys_logininfor` VALUES (2018, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-13 04:35:09');
INSERT INTO `sys_logininfor` VALUES (2019, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-13 04:37:51');
INSERT INTO `sys_logininfor` VALUES (2020, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-13 04:44:09');
INSERT INTO `sys_logininfor` VALUES (2021, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-13 04:47:42');
INSERT INTO `sys_logininfor` VALUES (2022, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '1', '验证码已失效', '2026-03-13 04:49:09');
INSERT INTO `sys_logininfor` VALUES (2023, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-13 04:49:10');
INSERT INTO `sys_logininfor` VALUES (2024, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-13 04:50:23');
INSERT INTO `sys_logininfor` VALUES (2025, 'student', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-13 04:50:33');
INSERT INTO `sys_logininfor` VALUES (2026, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-13 04:55:23');
INSERT INTO `sys_logininfor` VALUES (2027, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-13 05:03:39');
INSERT INTO `sys_logininfor` VALUES (2028, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-13 05:03:40');
INSERT INTO `sys_logininfor` VALUES (2029, 'student', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-13 05:05:55');
INSERT INTO `sys_logininfor` VALUES (2030, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-13 05:05:59');
INSERT INTO `sys_logininfor` VALUES (2031, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-13 05:11:40');
INSERT INTO `sys_logininfor` VALUES (2032, 'teacher', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-13 05:11:49');
INSERT INTO `sys_logininfor` VALUES (2033, 'teacher', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-13 05:12:07');
INSERT INTO `sys_logininfor` VALUES (2034, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-13 05:15:29');
INSERT INTO `sys_logininfor` VALUES (2035, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '1', '验证码已失效', '2026-03-13 05:21:10');
INSERT INTO `sys_logininfor` VALUES (2036, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-13 05:21:11');
INSERT INTO `sys_logininfor` VALUES (2037, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-13 05:36:13');
INSERT INTO `sys_logininfor` VALUES (2038, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-13 06:30:12');
INSERT INTO `sys_logininfor` VALUES (2039, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-13 06:30:47');
INSERT INTO `sys_logininfor` VALUES (2040, '241210200624', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-13 06:31:15');
INSERT INTO `sys_logininfor` VALUES (2041, 'teacher', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '1', '验证码已失效', '2026-03-13 06:34:31');
INSERT INTO `sys_logininfor` VALUES (2042, 'teacher', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-13 06:34:35');
INSERT INTO `sys_logininfor` VALUES (2043, '241210200624', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-13 06:37:57');
INSERT INTO `sys_logininfor` VALUES (2044, 'admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-13 06:38:09');
INSERT INTO `sys_logininfor` VALUES (2045, 'admin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-13 06:41:27');
INSERT INTO `sys_logininfor` VALUES (2046, '15038298401', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '1', '验证码错误', '2026-03-13 06:42:07');
INSERT INTO `sys_logininfor` VALUES (2047, '15038298401', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '1', '用户不存在/密码错误', '2026-03-13 06:42:12');
INSERT INTO `sys_logininfor` VALUES (2048, '王弯弯', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '1', '用户不存在/密码错误', '2026-03-13 06:42:25');
INSERT INTO `sys_logininfor` VALUES (2049, 'wwwang', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '1', '验证码错误', '2026-03-13 06:42:37');
INSERT INTO `sys_logininfor` VALUES (2050, 'wwwang', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '1', '用户不存在/密码错误', '2026-03-13 06:42:43');
INSERT INTO `sys_logininfor` VALUES (2051, '王弯弯', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '1', '用户不存在/密码错误', '2026-03-13 06:42:53');
INSERT INTO `sys_logininfor` VALUES (2052, '王弯弯', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '1', '用户不存在/密码错误', '2026-03-13 06:43:10');
INSERT INTO `sys_logininfor` VALUES (2053, 'wwwang', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-13 06:43:22');
INSERT INTO `sys_logininfor` VALUES (2054, 'teacher', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-13 06:44:52');
INSERT INTO `sys_logininfor` VALUES (2055, '241210200626', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '注册成功', '2026-03-13 06:45:24');
INSERT INTO `sys_logininfor` VALUES (2056, '241210200626', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '1', '验证码已失效', '2026-03-13 06:45:27');
INSERT INTO `sys_logininfor` VALUES (2057, '241210200626', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-13 06:45:30');
INSERT INTO `sys_logininfor` VALUES (2058, '241210200626', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-13 06:50:49');
INSERT INTO `sys_logininfor` VALUES (2059, '241210200625', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-13 06:50:54');
INSERT INTO `sys_logininfor` VALUES (2060, 'wwwang', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-13 07:47:22');
INSERT INTO `sys_logininfor` VALUES (2061, 'wwwang', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-13 07:50:06');
INSERT INTO `sys_logininfor` VALUES (2062, 'wwwang', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-13 07:51:58');
INSERT INTO `sys_logininfor` VALUES (2063, 'wwwang', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-13 07:56:20');
INSERT INTO `sys_logininfor` VALUES (2064, 'wwwang', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-13 07:58:27');
INSERT INTO `sys_logininfor` VALUES (2065, 'wwwang', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-13 07:58:34');
INSERT INTO `sys_logininfor` VALUES (2066, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 08:16:13');
INSERT INTO `sys_logininfor` VALUES (2067, 'wwwang', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '1', '验证码错误', '2026-03-13 08:17:17');
INSERT INTO `sys_logininfor` VALUES (2068, 'wwwang', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-13 08:17:18');
INSERT INTO `sys_logininfor` VALUES (2069, 'wwwang', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-13 08:20:30');
INSERT INTO `sys_logininfor` VALUES (2070, 'wwwang', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-13 08:39:36');
INSERT INTO `sys_logininfor` VALUES (2071, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 08:48:37');
INSERT INTO `sys_logininfor` VALUES (2072, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '1', '验证码已失效', '2026-03-13 08:49:27');
INSERT INTO `sys_logininfor` VALUES (2073, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-13 08:49:28');
INSERT INTO `sys_logininfor` VALUES (2074, 'wwwang', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-13 08:52:31');
INSERT INTO `sys_logininfor` VALUES (2075, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 08:52:35');
INSERT INTO `sys_logininfor` VALUES (2076, 'teacher', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-13 08:53:31');
INSERT INTO `sys_logininfor` VALUES (2077, 'teacher', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-13 08:54:03');
INSERT INTO `sys_logininfor` VALUES (2078, 'wwwang', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-13 08:54:15');
INSERT INTO `sys_logininfor` VALUES (2079, 'wwwang', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-13 08:57:04');
INSERT INTO `sys_logininfor` VALUES (2080, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-13 09:03:45');
INSERT INTO `sys_logininfor` VALUES (2081, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-13 09:25:23');
INSERT INTO `sys_logininfor` VALUES (2082, 'wwwang', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-13 09:25:35');
INSERT INTO `sys_logininfor` VALUES (2083, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '1', '验证码已失效', '2026-03-13 09:36:44');
INSERT INTO `sys_logininfor` VALUES (2084, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '1', '验证码错误', '2026-03-13 09:36:44');
INSERT INTO `sys_logininfor` VALUES (2085, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-13 09:36:44');
INSERT INTO `sys_logininfor` VALUES (2086, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '1', '验证码错误', '2026-03-13 09:36:44');
INSERT INTO `sys_logininfor` VALUES (2087, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '1', '验证码错误', '2026-03-13 09:36:44');
INSERT INTO `sys_logininfor` VALUES (2088, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '1', '验证码错误', '2026-03-13 09:36:45');
INSERT INTO `sys_logininfor` VALUES (2089, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '退出成功', '2026-03-13 09:53:54');
INSERT INTO `sys_logininfor` VALUES (2090, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-13 09:53:56');
INSERT INTO `sys_logininfor` VALUES (2091, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-13 09:56:20');
INSERT INTO `sys_logininfor` VALUES (2092, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 09:56:25');
INSERT INTO `sys_logininfor` VALUES (2093, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-13 09:56:43');
INSERT INTO `sys_logininfor` VALUES (2094, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 09:56:48');
INSERT INTO `sys_logininfor` VALUES (2095, 'wwwang', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-13 09:59:46');
INSERT INTO `sys_logininfor` VALUES (2096, 'wwwang', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-13 09:59:57');
INSERT INTO `sys_logininfor` VALUES (2097, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-13 10:00:09');
INSERT INTO `sys_logininfor` VALUES (2098, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-13 10:01:29');
INSERT INTO `sys_logininfor` VALUES (2099, 'wwwang', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-13 10:01:41');
INSERT INTO `sys_logininfor` VALUES (2100, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-13 10:06:47');
INSERT INTO `sys_logininfor` VALUES (2101, 'sys admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '用户不存在/密码错误', '2026-03-13 10:06:53');
INSERT INTO `sys_logininfor` VALUES (2102, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 10:06:59');
INSERT INTO `sys_logininfor` VALUES (2103, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-13 10:12:01');
INSERT INTO `sys_logininfor` VALUES (2104, '241210200327', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 10:12:18');
INSERT INTO `sys_logininfor` VALUES (2105, '241210200327', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-13 10:25:21');
INSERT INTO `sys_logininfor` VALUES (2106, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 10:25:28');
INSERT INTO `sys_logininfor` VALUES (2107, 'wwwang', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-13 10:38:45');
INSERT INTO `sys_logininfor` VALUES (2108, 'wwwang', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-13 10:40:05');
INSERT INTO `sys_logininfor` VALUES (2109, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 10:43:53');
INSERT INTO `sys_logininfor` VALUES (2110, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-13 10:45:16');
INSERT INTO `sys_logininfor` VALUES (2111, '241210200327', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 10:45:23');
INSERT INTO `sys_logininfor` VALUES (2112, 'admin', '219.157.149.116', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-13 10:56:02');
INSERT INTO `sys_logininfor` VALUES (2113, 'admin', '219.157.149.116', 'XX XX', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-13 10:56:10');
INSERT INTO `sys_logininfor` VALUES (2114, 'student', '219.157.149.116', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-13 10:56:19');
INSERT INTO `sys_logininfor` VALUES (2115, 'wwwang', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-13 11:00:43');
INSERT INTO `sys_logininfor` VALUES (2116, 'student', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-13 11:00:45');
INSERT INTO `sys_logininfor` VALUES (2117, 'student', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-13 11:02:08');
INSERT INTO `sys_logininfor` VALUES (2118, 'wwwang', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-13 11:02:13');
INSERT INTO `sys_logininfor` VALUES (2119, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-13 11:02:20');
INSERT INTO `sys_logininfor` VALUES (2120, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-13 11:02:23');
INSERT INTO `sys_logininfor` VALUES (2121, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-13 11:05:05');
INSERT INTO `sys_logininfor` VALUES (2122, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-13 11:06:40');
INSERT INTO `sys_logininfor` VALUES (2123, 'student', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '1', '验证码已失效', '2026-03-13 11:08:35');
INSERT INTO `sys_logininfor` VALUES (2124, 'student', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-13 11:08:40');
INSERT INTO `sys_logininfor` VALUES (2125, '241210200327', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-13 11:11:04');
INSERT INTO `sys_logininfor` VALUES (2126, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码错误', '2026-03-13 11:11:16');
INSERT INTO `sys_logininfor` VALUES (2127, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 11:11:20');
INSERT INTO `sys_logininfor` VALUES (2128, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-13 11:11:29');
INSERT INTO `sys_logininfor` VALUES (2129, '241210200327', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码错误', '2026-03-13 11:11:34');
INSERT INTO `sys_logininfor` VALUES (2130, '241210200327', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 11:11:38');
INSERT INTO `sys_logininfor` VALUES (2131, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '退出成功', '2026-03-13 11:12:16');
INSERT INTO `sys_logininfor` VALUES (2132, 'teacher', '127.0.0.1', '内网IP', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-13 11:12:30');
INSERT INTO `sys_logininfor` VALUES (2133, '241210200327', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 11:17:02');
INSERT INTO `sys_logininfor` VALUES (2134, '241210200327', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-13 11:19:21');
INSERT INTO `sys_logininfor` VALUES (2135, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 11:19:26');
INSERT INTO `sys_logininfor` VALUES (2136, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-13 11:20:42');
INSERT INTO `sys_logininfor` VALUES (2137, '241210200327', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 11:20:47');
INSERT INTO `sys_logininfor` VALUES (2138, '241210200327', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-13 11:24:41');
INSERT INTO `sys_logininfor` VALUES (2139, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 11:24:46');
INSERT INTO `sys_logininfor` VALUES (2140, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-13 11:26:19');
INSERT INTO `sys_logininfor` VALUES (2141, '241210200327', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 11:26:24');
INSERT INTO `sys_logininfor` VALUES (2142, '241210200327', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-13 11:27:59');
INSERT INTO `sys_logininfor` VALUES (2143, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 11:28:05');
INSERT INTO `sys_logininfor` VALUES (2144, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-13 11:41:22');
INSERT INTO `sys_logininfor` VALUES (2145, '241210200327', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 11:41:26');
INSERT INTO `sys_logininfor` VALUES (2146, '241210200327', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-13 11:43:04');
INSERT INTO `sys_logininfor` VALUES (2147, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 11:43:09');
INSERT INTO `sys_logininfor` VALUES (2148, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-13 11:48:13');
INSERT INTO `sys_logininfor` VALUES (2149, '241210200327', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 11:48:19');
INSERT INTO `sys_logininfor` VALUES (2150, '241210200327', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 12:00:41');
INSERT INTO `sys_logininfor` VALUES (2151, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-13 12:06:25');
INSERT INTO `sys_logininfor` VALUES (2152, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 12:15:45');
INSERT INTO `sys_logininfor` VALUES (2153, '241210200327', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-13 12:21:38');
INSERT INTO `sys_logininfor` VALUES (2154, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 12:21:50');
INSERT INTO `sys_logininfor` VALUES (2155, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-13 12:24:04');
INSERT INTO `sys_logininfor` VALUES (2156, '241210200327', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 12:24:09');
INSERT INTO `sys_logininfor` VALUES (2157, '241210200327', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-13 12:25:21');
INSERT INTO `sys_logininfor` VALUES (2158, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 12:25:27');
INSERT INTO `sys_logininfor` VALUES (2159, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-13 12:27:25');
INSERT INTO `sys_logininfor` VALUES (2160, '241210200327', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 12:27:29');
INSERT INTO `sys_logininfor` VALUES (2161, '241210200327', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-13 12:27:56');
INSERT INTO `sys_logininfor` VALUES (2162, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 12:28:01');
INSERT INTO `sys_logininfor` VALUES (2163, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 12:30:01');
INSERT INTO `sys_logininfor` VALUES (2164, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-13 12:31:56');
INSERT INTO `sys_logininfor` VALUES (2165, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 12:32:03');
INSERT INTO `sys_logininfor` VALUES (2166, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-13 12:33:28');
INSERT INTO `sys_logininfor` VALUES (2167, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 12:33:33');
INSERT INTO `sys_logininfor` VALUES (2168, 'mzq', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 12:35:31');
INSERT INTO `sys_logininfor` VALUES (2169, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-13 12:37:45');
INSERT INTO `sys_logininfor` VALUES (2170, '241210200327', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 12:37:50');
INSERT INTO `sys_logininfor` VALUES (2171, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 12:43:30');
INSERT INTO `sys_logininfor` VALUES (2172, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-13 12:45:19');
INSERT INTO `sys_logininfor` VALUES (2173, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 12:46:56');
INSERT INTO `sys_logininfor` VALUES (2174, '241210200327', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 12:55:14');
INSERT INTO `sys_logininfor` VALUES (2175, '241210200327', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-13 12:55:41');
INSERT INTO `sys_logininfor` VALUES (2176, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 12:55:46');
INSERT INTO `sys_logininfor` VALUES (2177, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-13 12:58:58');
INSERT INTO `sys_logininfor` VALUES (2178, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 12:59:17');
INSERT INTO `sys_logininfor` VALUES (2179, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 13:00:41');
INSERT INTO `sys_logininfor` VALUES (2180, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-13 13:00:45');
INSERT INTO `sys_logininfor` VALUES (2181, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 13:00:52');
INSERT INTO `sys_logininfor` VALUES (2182, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-13 13:02:33');
INSERT INTO `sys_logininfor` VALUES (2183, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 13:02:38');
INSERT INTO `sys_logininfor` VALUES (2184, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-13 13:03:19');
INSERT INTO `sys_logininfor` VALUES (2185, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 13:03:24');
INSERT INTO `sys_logininfor` VALUES (2186, 'teacher', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-13 13:04:38');
INSERT INTO `sys_logininfor` VALUES (2187, 'teacher', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-13 13:05:32');
INSERT INTO `sys_logininfor` VALUES (2188, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-13 13:05:42');
INSERT INTO `sys_logininfor` VALUES (2189, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-13 13:05:45');
INSERT INTO `sys_logininfor` VALUES (2190, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 13:06:01');
INSERT INTO `sys_logininfor` VALUES (2191, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-13 13:06:58');
INSERT INTO `sys_logininfor` VALUES (2192, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 13:07:08');
INSERT INTO `sys_logininfor` VALUES (2193, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 13:18:39');
INSERT INTO `sys_logininfor` VALUES (2194, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 13:20:21');
INSERT INTO `sys_logininfor` VALUES (2195, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-13 13:26:39');
INSERT INTO `sys_logininfor` VALUES (2196, '241210200327', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 13:26:44');
INSERT INTO `sys_logininfor` VALUES (2197, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 13:41:13');
INSERT INTO `sys_logininfor` VALUES (2198, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-13 13:41:54');
INSERT INTO `sys_logininfor` VALUES (2199, '241210200327', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 13:41:58');
INSERT INTO `sys_logininfor` VALUES (2200, '241210200327', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-13 13:43:40');
INSERT INTO `sys_logininfor` VALUES (2201, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 13:43:53');
INSERT INTO `sys_logininfor` VALUES (2202, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 13:49:03');
INSERT INTO `sys_logininfor` VALUES (2203, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-13 13:53:32');
INSERT INTO `sys_logininfor` VALUES (2204, 'mzq', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码已失效', '2026-03-13 13:55:13');
INSERT INTO `sys_logininfor` VALUES (2205, 'mzq', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 13:55:18');
INSERT INTO `sys_logininfor` VALUES (2206, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 14:02:59');
INSERT INTO `sys_logininfor` VALUES (2207, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 14:05:37');
INSERT INTO `sys_logininfor` VALUES (2208, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 14:09:57');
INSERT INTO `sys_logininfor` VALUES (2209, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '退出成功', '2026-03-13 14:13:58');
INSERT INTO `sys_logininfor` VALUES (2210, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-13 14:14:03');
INSERT INTO `sys_logininfor` VALUES (2211, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 14:16:19');
INSERT INTO `sys_logininfor` VALUES (2212, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 14:27:24');
INSERT INTO `sys_logininfor` VALUES (2213, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 14:36:31');
INSERT INTO `sys_logininfor` VALUES (2214, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 14:40:17');
INSERT INTO `sys_logininfor` VALUES (2215, 'mzq', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 14:48:31');
INSERT INTO `sys_logininfor` VALUES (2216, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-13 15:02:46');
INSERT INTO `sys_logininfor` VALUES (2217, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-13 15:02:50');
INSERT INTO `sys_logininfor` VALUES (2218, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-13 16:13:34');
INSERT INTO `sys_logininfor` VALUES (2219, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-13 16:13:35');
INSERT INTO `sys_logininfor` VALUES (2220, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-13 17:28:33');
INSERT INTO `sys_logininfor` VALUES (2221, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-13 18:15:28');
INSERT INTO `sys_logininfor` VALUES (2222, 'student', '120.219.125.31', 'XX XX', 'Chrome 145', 'Windows10', '0', '登录成功', '2026-03-14 01:57:35');
INSERT INTO `sys_logininfor` VALUES (2223, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-14 02:05:24');
INSERT INTO `sys_logininfor` VALUES (2224, '241210200327', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-14 02:19:41');
INSERT INTO `sys_logininfor` VALUES (2225, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-14 02:21:28');
INSERT INTO `sys_logininfor` VALUES (2226, '241210200327', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-14 02:31:55');
INSERT INTO `sys_logininfor` VALUES (2227, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-14 02:31:59');
INSERT INTO `sys_logininfor` VALUES (2228, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-14 02:33:39');
INSERT INTO `sys_logininfor` VALUES (2229, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-14 02:40:30');
INSERT INTO `sys_logininfor` VALUES (2230, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-14 02:40:38');
INSERT INTO `sys_logininfor` VALUES (2231, 'teacher', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-14 02:40:48');
INSERT INTO `sys_logininfor` VALUES (2232, 'teacher', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '退出成功', '2026-03-14 02:41:45');
INSERT INTO `sys_logininfor` VALUES (2233, 'sysAdmin', '127.0.0.1', '内网IP', 'Chrome 143', 'Windows10', '0', '登录成功', '2026-03-14 02:41:57');
INSERT INTO `sys_logininfor` VALUES (2234, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-14 02:44:12');
INSERT INTO `sys_logininfor` VALUES (2235, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-14 02:44:37');
INSERT INTO `sys_logininfor` VALUES (2236, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-14 02:44:41');
INSERT INTO `sys_logininfor` VALUES (2237, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-14 02:44:51');
INSERT INTO `sys_logininfor` VALUES (2238, 'student', '127.0.0.1', '内网IP', 'Edge 146', 'Windows >=10', '0', '登录成功', '2026-03-14 02:57:59');
INSERT INTO `sys_logininfor` VALUES (2239, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-14 02:58:04');
INSERT INTO `sys_logininfor` VALUES (2240, 'admin', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-14 02:58:07');
INSERT INTO `sys_logininfor` VALUES (2241, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码错误', '2026-03-14 02:58:16');
INSERT INTO `sys_logininfor` VALUES (2242, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-14 02:58:20');
INSERT INTO `sys_logininfor` VALUES (2243, 'student', '127.0.0.1', '内网IP', 'Edge 146', 'Windows >=10', '0', '退出成功', '2026-03-14 03:01:40');
INSERT INTO `sys_logininfor` VALUES (2244, 'student', '127.0.0.1', '内网IP', 'Edge 146', 'Windows >=10', '0', '登录成功', '2026-03-14 03:01:42');
INSERT INTO `sys_logininfor` VALUES (2245, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-14 03:03:28');
INSERT INTO `sys_logininfor` VALUES (2246, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-14 03:07:49');
INSERT INTO `sys_logininfor` VALUES (2247, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-14 03:11:03');
INSERT INTO `sys_logininfor` VALUES (2248, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-14 03:14:34');
INSERT INTO `sys_logininfor` VALUES (2249, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '退出成功', '2026-03-14 03:27:51');
INSERT INTO `sys_logininfor` VALUES (2250, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-14 03:29:07');
INSERT INTO `sys_logininfor` VALUES (2251, 'student', '127.0.0.1', '内网IP', 'Edge 146', 'Windows >=10', '0', '退出成功', '2026-03-14 03:37:20');
INSERT INTO `sys_logininfor` VALUES (2252, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 146', 'Windows >=10', '0', '登录成功', '2026-03-14 03:37:25');
INSERT INTO `sys_logininfor` VALUES (2253, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 146', 'Windows >=10', '0', '退出成功', '2026-03-14 03:40:50');
INSERT INTO `sys_logininfor` VALUES (2254, '241210200327', '127.0.0.1', '内网IP', 'Edge 146', 'Windows >=10', '0', '登录成功', '2026-03-14 03:40:56');
INSERT INTO `sys_logininfor` VALUES (2255, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-14 05:33:03');
INSERT INTO `sys_logininfor` VALUES (2256, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '退出成功', '2026-03-14 05:39:10');
INSERT INTO `sys_logininfor` VALUES (2257, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-14 05:39:16');
INSERT INTO `sys_logininfor` VALUES (2258, '241210200327', '127.0.0.1', '内网IP', 'Edge 146', 'Windows >=10', '0', '登录成功', '2026-03-14 05:55:33');
INSERT INTO `sys_logininfor` VALUES (2259, '241210200327', '127.0.0.1', '内网IP', 'Edge 146', 'Windows >=10', '0', '登录成功', '2026-03-14 06:42:58');
INSERT INTO `sys_logininfor` VALUES (2260, '241210200327', '127.0.0.1', '内网IP', 'Edge 146', 'Windows >=10', '1', '用户不存在/密码错误', '2026-03-14 06:47:59');
INSERT INTO `sys_logininfor` VALUES (2261, '241210200327', '127.0.0.1', '内网IP', 'Edge 146', 'Windows >=10', '0', '登录成功', '2026-03-14 06:48:04');
INSERT INTO `sys_logininfor` VALUES (2262, '241210200327', '127.0.0.1', '内网IP', 'Edge 146', 'Windows >=10', '0', '登录成功', '2026-03-14 07:07:00');
INSERT INTO `sys_logininfor` VALUES (2263, '241210200327', '127.0.0.1', '内网IP', 'Edge 146', 'Windows >=10', '0', '登录成功', '2026-03-14 07:13:41');
INSERT INTO `sys_logininfor` VALUES (2264, '241210200327', '127.0.0.1', '内网IP', 'Edge 146', 'Windows >=10', '0', '登录成功', '2026-03-14 07:36:00');
INSERT INTO `sys_logininfor` VALUES (2265, '241210200327', '127.0.0.1', '内网IP', 'Edge 146', 'Windows >=10', '0', '登录成功', '2026-03-14 07:54:53');
INSERT INTO `sys_logininfor` VALUES (2266, '241210200327', '127.0.0.1', '内网IP', 'Edge 146', 'Windows >=10', '0', '退出成功', '2026-03-14 07:55:10');
INSERT INTO `sys_logininfor` VALUES (2267, 'student', '127.0.0.1', '内网IP', 'Edge 146', 'Windows >=10', '0', '登录成功', '2026-03-14 07:55:14');
INSERT INTO `sys_logininfor` VALUES (2268, 'student', '127.0.0.1', '内网IP', 'Edge 146', 'Windows >=10', '1', '验证码已失效', '2026-03-14 07:55:15');
INSERT INTO `sys_logininfor` VALUES (2269, 'student', '127.0.0.1', '内网IP', 'Edge 146', 'Windows >=10', '0', '退出成功', '2026-03-14 08:02:02');
INSERT INTO `sys_logininfor` VALUES (2270, '241210200327', '127.0.0.1', '内网IP', 'Edge 146', 'Windows >=10', '0', '登录成功', '2026-03-14 08:02:06');
INSERT INTO `sys_logininfor` VALUES (2271, '241210200327', '127.0.0.1', '内网IP', 'Edge 146', 'Windows >=10', '0', '登录成功', '2026-03-14 08:13:56');
INSERT INTO `sys_logininfor` VALUES (2272, '241210200327', '127.0.0.1', '内网IP', 'Edge 146', 'Windows >=10', '0', '退出成功', '2026-03-14 08:14:04');
INSERT INTO `sys_logininfor` VALUES (2273, 'sysAdmin', '127.0.0.1', '内网IP', 'Edge 146', 'Windows >=10', '0', '登录成功', '2026-03-14 08:14:08');
INSERT INTO `sys_logininfor` VALUES (2274, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-14 08:57:22');
INSERT INTO `sys_logininfor` VALUES (2275, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-14 08:57:30');
INSERT INTO `sys_logininfor` VALUES (2276, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-14 11:15:59');
INSERT INTO `sys_logininfor` VALUES (2277, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-14 11:16:47');
INSERT INTO `sys_logininfor` VALUES (2278, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-14 11:17:05');
INSERT INTO `sys_logininfor` VALUES (2279, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-14 11:18:30');
INSERT INTO `sys_logininfor` VALUES (2280, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-14 11:18:47');
INSERT INTO `sys_logininfor` VALUES (2281, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-14 11:24:10');
INSERT INTO `sys_logininfor` VALUES (2282, 'student', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-14 11:25:07');
INSERT INTO `sys_logininfor` VALUES (2283, 'stu0314', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '注册成功', '2026-03-14 11:25:32');
INSERT INTO `sys_logininfor` VALUES (2284, 'stu0314', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-14 11:25:59');
INSERT INTO `sys_logininfor` VALUES (2285, 'student', '127.0.0.1', '内网IP', 'SLBrowser 9.0.7.12231', 'Windows10', '0', '登录成功', '2026-03-14 12:20:33');
INSERT INTO `sys_logininfor` VALUES (2286, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-14 13:01:29');
INSERT INTO `sys_logininfor` VALUES (2287, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-14 13:24:26');
INSERT INTO `sys_logininfor` VALUES (2288, 'stu0314', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-14 13:24:42');
INSERT INTO `sys_logininfor` VALUES (2289, 'student', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '登录成功', '2026-03-14 14:02:41');
INSERT INTO `sys_logininfor` VALUES (2290, 'student', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '退出成功', '2026-03-14 14:09:28');
INSERT INTO `sys_logininfor` VALUES (2291, 'teacher', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '1', '验证码错误', '2026-03-14 14:09:45');
INSERT INTO `sys_logininfor` VALUES (2292, 'teacher', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '登录成功', '2026-03-14 14:09:50');
INSERT INTO `sys_logininfor` VALUES (2293, 'teacher', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '退出成功', '2026-03-14 14:10:00');
INSERT INTO `sys_logininfor` VALUES (2294, 'admin', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '登录成功', '2026-03-14 14:11:36');
INSERT INTO `sys_logininfor` VALUES (2295, 'admin', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '退出成功', '2026-03-14 14:11:44');
INSERT INTO `sys_logininfor` VALUES (2296, 'sysadmin', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '1', '用户不存在/密码错误', '2026-03-14 14:11:58');
INSERT INTO `sys_logininfor` VALUES (2297, 'sysadmin', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '1', '用户不存在/密码错误', '2026-03-14 14:12:20');
INSERT INTO `sys_logininfor` VALUES (2298, 'student', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '登录成功', '2026-03-14 14:12:31');
INSERT INTO `sys_logininfor` VALUES (2299, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-14 14:14:03');
INSERT INTO `sys_logininfor` VALUES (2300, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-14 14:15:24');
INSERT INTO `sys_logininfor` VALUES (2301, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码错误', '2026-03-14 14:20:47');
INSERT INTO `sys_logininfor` VALUES (2302, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '1', '验证码错误', '2026-03-14 14:20:47');
INSERT INTO `sys_logininfor` VALUES (2303, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-14 14:20:52');
INSERT INTO `sys_logininfor` VALUES (2304, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-14 14:25:12');
INSERT INTO `sys_logininfor` VALUES (2305, '241210200327', '127.0.0.1', '内网IP', 'Edge 146', 'Windows >=10', '0', '登录成功', '2026-03-14 14:33:59');
INSERT INTO `sys_logininfor` VALUES (2306, '241210200327', '127.0.0.1', '内网IP', 'Edge 146', 'Windows >=10', '0', '登录成功', '2026-03-14 14:35:33');
INSERT INTO `sys_logininfor` VALUES (2307, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-14 14:52:51');
INSERT INTO `sys_logininfor` VALUES (2308, 'stu0314', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-14 14:53:07');
INSERT INTO `sys_logininfor` VALUES (2309, 'student', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '登录成功', '2026-03-14 14:59:51');
INSERT INTO `sys_logininfor` VALUES (2310, 'student', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '退出成功', '2026-03-14 15:09:23');
INSERT INTO `sys_logininfor` VALUES (2311, 'stu0314', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-14 15:12:23');
INSERT INTO `sys_logininfor` VALUES (2312, 'teacher', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '1', '验证码已失效', '2026-03-14 15:12:35');
INSERT INTO `sys_logininfor` VALUES (2313, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-14 15:12:37');
INSERT INTO `sys_logininfor` VALUES (2314, 'teacher', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '登录成功', '2026-03-14 15:13:06');
INSERT INTO `sys_logininfor` VALUES (2315, 'teacher', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '退出成功', '2026-03-14 15:24:41');
INSERT INTO `sys_logininfor` VALUES (2316, 'admin', '127.0.0.1', '内网IP', 'Edge 128', 'Windows >=10', '0', '登录成功', '2026-03-14 15:24:50');
INSERT INTO `sys_logininfor` VALUES (2317, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '1', '验证码已失效', '2026-03-14 15:31:57');
INSERT INTO `sys_logininfor` VALUES (2318, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-14 15:32:01');
INSERT INTO `sys_logininfor` VALUES (2319, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-14 15:48:19');
INSERT INTO `sys_logininfor` VALUES (2320, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-14 15:48:33');
INSERT INTO `sys_logininfor` VALUES (2321, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '退出成功', '2026-03-14 15:51:17');
INSERT INTO `sys_logininfor` VALUES (2322, 'teacher', '127.0.0.1', '内网IP', 'Edge 145', 'Windows >=10', '0', '登录成功', '2026-03-14 15:51:31');
INSERT INTO `sys_logininfor` VALUES (2323, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-14 16:48:06');
INSERT INTO `sys_logininfor` VALUES (2324, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '1', '验证码已失效', '2026-03-14 16:55:21');
INSERT INTO `sys_logininfor` VALUES (2325, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-14 16:55:21');
INSERT INTO `sys_logininfor` VALUES (2326, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-14 17:37:08');
INSERT INTO `sys_logininfor` VALUES (2327, '20250003', '127.0.0.1', '内网IP', 'QQ Browser 21.0.8247.400', 'Windows10', '0', '登录成功', '2026-03-14 17:51:57');
INSERT INTO `sys_logininfor` VALUES (2328, '241210200327', '127.0.0.1', '内网IP', 'Edge 146', 'Windows >=10', '0', '登录成功', '2026-03-15 03:09:01');
INSERT INTO `sys_logininfor` VALUES (2329, '241210200327', '127.0.0.1', '内网IP', 'Edge 146', 'Windows >=10', '0', '登录成功', '2026-03-15 03:36:33');
INSERT INTO `sys_logininfor` VALUES (2330, '241210200327', '127.0.0.1', '内网IP', 'Edge 146', 'Windows >=10', '0', '登录成功', '2026-03-15 03:38:01');
INSERT INTO `sys_logininfor` VALUES (2331, '241210200327', '127.0.0.1', '内网IP', 'Edge 146', 'Windows >=10', '0', '登录成功', '2026-03-15 03:47:07');

-- ----------------------------
-- Table structure for sys_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu`  (
  `menu_id` bigint NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `menu_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '菜单名称',
  `parent_id` bigint NULL DEFAULT 0 COMMENT '父菜单ID',
  `order_num` int NULL DEFAULT 0 COMMENT '显示顺序',
  `path` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '路由地址',
  `component` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '组件路径',
  `query` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '路由参数',
  `route_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '路由名称',
  `is_frame` int NULL DEFAULT 1 COMMENT '是否为外链（0是 1否）',
  `is_cache` int NULL DEFAULT 0 COMMENT '是否缓存（0缓存 1不缓存）',
  `menu_type` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '菜单类型（M目录 C菜单 F按钮）',
  `visible` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '0' COMMENT '菜单状态（0显示 1隐藏）',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '0' COMMENT '菜单状态（0正常 1停用）',
  `perms` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '权限标识',
  `icon` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '#' COMMENT '菜单图标',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '备注',
  PRIMARY KEY (`menu_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2120 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '菜单权限表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_menu
-- ----------------------------
INSERT INTO `sys_menu` VALUES (1, '系统管理', 0, 1, 'system', NULL, '', '', 1, 0, 'M', '0', '0', '', 'system', 'admin', '2026-01-15 06:28:53', '', NULL, '系统管理目录');
INSERT INTO `sys_menu` VALUES (2, '系统监控', 0, 2, 'monitor', NULL, '', '', 1, 0, 'M', '0', '0', '', 'monitor', 'admin', '2026-01-15 06:28:53', '', NULL, '系统监控目录');
INSERT INTO `sys_menu` VALUES (3, '系统工具', 0, 3, 'tool', NULL, '', '', 1, 0, 'M', '0', '0', '', 'tool', 'admin', '2026-01-15 06:28:53', '', NULL, '系统工具目录');
INSERT INTO `sys_menu` VALUES (100, '用户管理', 1, 1, 'user', 'system/user/index', '', '', 1, 0, 'C', '0', '0', 'system:user:list', 'user', 'admin', '2026-01-15 06:28:53', '', NULL, '用户管理菜单');
INSERT INTO `sys_menu` VALUES (101, '角色管理', 1, 2, 'role', 'system/role/index', '', '', 1, 0, 'C', '0', '0', 'system:role:list', 'peoples', 'admin', '2026-01-15 06:28:53', '', NULL, '角色管理菜单');
INSERT INTO `sys_menu` VALUES (102, '菜单管理', 1, 3, 'menu', 'system/menu/index', '', '', 1, 0, 'C', '0', '0', 'system:menu:list', 'tree-table', 'admin', '2026-01-15 06:28:53', '', NULL, '菜单管理菜单');
INSERT INTO `sys_menu` VALUES (103, '部门管理', 1, 4, 'dept', 'system/dept/index', '', '', 1, 0, 'C', '0', '0', 'system:dept:list', 'tree', 'admin', '2026-01-15 06:28:53', '', NULL, '部门管理菜单');
INSERT INTO `sys_menu` VALUES (104, '岗位管理', 1, 5, 'post', 'system/post/index', '', '', 1, 0, 'C', '0', '0', 'system:post:list', 'post', 'admin', '2026-01-15 06:28:53', '', NULL, '岗位管理菜单');
INSERT INTO `sys_menu` VALUES (105, '字典管理', 1, 6, 'dict', 'system/dict/index', '', '', 1, 0, 'C', '0', '0', 'system:dict:list', 'dict', 'admin', '2026-01-15 06:28:53', '', NULL, '字典管理菜单');
INSERT INTO `sys_menu` VALUES (106, '参数设置', 1, 7, 'config', 'system/config/index', '', '', 1, 0, 'C', '0', '0', 'system:config:list', 'edit', 'admin', '2026-01-15 06:28:53', '', NULL, '参数设置菜单');
INSERT INTO `sys_menu` VALUES (107, '通知公告', 1, 8, 'notice', 'system/notice/index', '', '', 1, 0, 'C', '0', '0', 'system:notice:list', 'message', 'admin', '2026-01-15 06:28:53', '', NULL, '通知公告菜单');
INSERT INTO `sys_menu` VALUES (108, '日志管理', 1, 9, 'log', '', '', '', 1, 0, 'M', '0', '0', '', 'log', 'admin', '2026-01-15 06:28:53', '', NULL, '日志管理菜单');
INSERT INTO `sys_menu` VALUES (109, '在线用户', 2, 1, 'online', 'monitor/online/index', '', '', 1, 0, 'C', '0', '0', 'monitor:online:list', 'online', 'admin', '2026-01-15 06:28:53', '', NULL, '在线用户菜单');
INSERT INTO `sys_menu` VALUES (110, '定时任务', 2, 2, 'job', 'monitor/job/index', '', '', 1, 0, 'C', '0', '0', 'monitor:job:list', 'job', 'admin', '2026-01-15 06:28:53', '', NULL, '定时任务菜单');
INSERT INTO `sys_menu` VALUES (111, '数据监控', 2, 3, 'druid', 'monitor/druid/index', '', '', 1, 0, 'C', '0', '0', 'monitor:druid:list', 'druid', 'admin', '2026-01-15 06:28:53', '', NULL, '数据监控菜单');
INSERT INTO `sys_menu` VALUES (112, '服务监控', 2, 4, 'server', 'monitor/server/index', '', '', 1, 0, 'C', '0', '0', 'monitor:server:list', 'server', 'admin', '2026-01-15 06:28:53', '', NULL, '服务监控菜单');
INSERT INTO `sys_menu` VALUES (113, '缓存监控', 2, 5, 'cache', 'monitor/cache/index', '', '', 1, 0, 'C', '0', '0', 'monitor:cache:list', 'redis', 'admin', '2026-01-15 06:28:53', '', NULL, '缓存监控菜单');
INSERT INTO `sys_menu` VALUES (114, '缓存列表', 2, 6, 'cacheList', 'monitor/cache/list', '', '', 1, 0, 'C', '0', '0', 'monitor:cache:list', 'redis-list', 'admin', '2026-01-15 06:28:53', '', NULL, '缓存列表菜单');
INSERT INTO `sys_menu` VALUES (115, '表单构建', 3, 1, 'build', 'tool/build/index', '', '', 1, 0, 'C', '0', '0', 'tool:build:list', 'build', 'admin', '2026-01-15 06:28:53', '', NULL, '表单构建菜单');
INSERT INTO `sys_menu` VALUES (116, '代码生成', 3, 2, 'gen', 'tool/gen/index', '', '', 1, 0, 'C', '0', '0', 'tool:gen:list', 'code', 'admin', '2026-01-15 06:28:53', '', NULL, '代码生成菜单');
INSERT INTO `sys_menu` VALUES (117, '系统接口', 3, 3, 'swagger', 'tool/swagger/index', '', '', 1, 0, 'C', '0', '0', 'tool:swagger:list', 'swagger', 'admin', '2026-01-15 06:28:53', '', NULL, '系统接口菜单');
INSERT INTO `sys_menu` VALUES (500, '操作日志', 108, 1, 'operlog', 'monitor/operlog/index', '', '', 1, 0, 'C', '0', '0', 'monitor:operlog:list', 'form', 'admin', '2026-01-15 06:28:53', '', NULL, '操作日志菜单');
INSERT INTO `sys_menu` VALUES (501, '登录日志', 108, 2, 'logininfor', 'monitor/logininfor/index', '', '', 1, 0, 'C', '0', '0', 'monitor:logininfor:list', 'logininfor', 'admin', '2026-01-15 06:28:53', '', NULL, '登录日志菜单');
INSERT INTO `sys_menu` VALUES (1000, '用户查询', 100, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:query', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1001, '用户新增', 100, 2, '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:add', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1002, '用户修改', 100, 3, '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:edit', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1003, '用户删除', 100, 4, '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:remove', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1004, '用户导出', 100, 5, '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:export', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1005, '用户导入', 100, 6, '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:import', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1006, '重置密码', 100, 7, '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:resetPwd', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1007, '角色查询', 101, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'system:role:query', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1008, '角色新增', 101, 2, '', '', '', '', 1, 0, 'F', '0', '0', 'system:role:add', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1009, '角色修改', 101, 3, '', '', '', '', 1, 0, 'F', '0', '0', 'system:role:edit', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1010, '角色删除', 101, 4, '', '', '', '', 1, 0, 'F', '0', '0', 'system:role:remove', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1011, '角色导出', 101, 5, '', '', '', '', 1, 0, 'F', '0', '0', 'system:role:export', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1012, '菜单查询', 102, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'system:menu:query', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1013, '菜单新增', 102, 2, '', '', '', '', 1, 0, 'F', '0', '0', 'system:menu:add', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1014, '菜单修改', 102, 3, '', '', '', '', 1, 0, 'F', '0', '0', 'system:menu:edit', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1015, '菜单删除', 102, 4, '', '', '', '', 1, 0, 'F', '0', '0', 'system:menu:remove', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1016, '部门查询', 103, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'system:dept:query', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1017, '部门新增', 103, 2, '', '', '', '', 1, 0, 'F', '0', '0', 'system:dept:add', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1018, '部门修改', 103, 3, '', '', '', '', 1, 0, 'F', '0', '0', 'system:dept:edit', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1019, '部门删除', 103, 4, '', '', '', '', 1, 0, 'F', '0', '0', 'system:dept:remove', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1020, '岗位查询', 104, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'system:post:query', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1021, '岗位新增', 104, 2, '', '', '', '', 1, 0, 'F', '0', '0', 'system:post:add', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1022, '岗位修改', 104, 3, '', '', '', '', 1, 0, 'F', '0', '0', 'system:post:edit', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1023, '岗位删除', 104, 4, '', '', '', '', 1, 0, 'F', '0', '0', 'system:post:remove', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1024, '岗位导出', 104, 5, '', '', '', '', 1, 0, 'F', '0', '0', 'system:post:export', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1025, '字典查询', 105, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'system:dict:query', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1026, '字典新增', 105, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'system:dict:add', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1027, '字典修改', 105, 3, '#', '', '', '', 1, 0, 'F', '0', '0', 'system:dict:edit', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1028, '字典删除', 105, 4, '#', '', '', '', 1, 0, 'F', '0', '0', 'system:dict:remove', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1029, '字典导出', 105, 5, '#', '', '', '', 1, 0, 'F', '0', '0', 'system:dict:export', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1030, '参数查询', 106, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'system:config:query', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1031, '参数新增', 106, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'system:config:add', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1032, '参数修改', 106, 3, '#', '', '', '', 1, 0, 'F', '0', '0', 'system:config:edit', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1033, '参数删除', 106, 4, '#', '', '', '', 1, 0, 'F', '0', '0', 'system:config:remove', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1034, '参数导出', 106, 5, '#', '', '', '', 1, 0, 'F', '0', '0', 'system:config:export', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1035, '公告查询', 107, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'system:notice:query', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1036, '公告新增', 107, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'system:notice:add', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1037, '公告修改', 107, 3, '#', '', '', '', 1, 0, 'F', '0', '0', 'system:notice:edit', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1038, '公告删除', 107, 4, '#', '', '', '', 1, 0, 'F', '0', '0', 'system:notice:remove', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1039, '操作查询', 500, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:operlog:query', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1040, '操作删除', 500, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:operlog:remove', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1041, '日志导出', 500, 3, '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:operlog:export', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1042, '登录查询', 501, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:query', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1043, '登录删除', 501, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:remove', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1044, '日志导出', 501, 3, '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:export', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1045, '账户解锁', 501, 4, '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:unlock', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1046, '在线查询', 109, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:online:query', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1047, '批量强退', 109, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:online:batchLogout', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1048, '单条强退', 109, 3, '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:online:forceLogout', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1049, '任务查询', 110, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:query', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1050, '任务新增', 110, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:add', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1051, '任务修改', 110, 3, '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:edit', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1052, '任务删除', 110, 4, '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:remove', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1053, '状态修改', 110, 5, '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:changeStatus', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1054, '任务导出', 110, 6, '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:export', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1055, '生成查询', 116, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:query', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1056, '生成修改', 116, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:edit', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1057, '生成删除', 116, 3, '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:remove', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1058, '导入代码', 116, 4, '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:import', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1059, '预览代码', 116, 5, '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:preview', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (1060, '生成代码', 116, 6, '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:code', '#', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2000, '竞赛管理', 0, 5, 'competition', NULL, '', '', 1, 0, 'M', '0', '0', '', 'guide', 'admin', '2026-01-27 20:52:45', 'admin', '2026-01-31 21:54:25', '竞赛管理目录');
INSERT INTO `sys_menu` VALUES (2001, '用户管理', 2000, 1, 'user', NULL, '', '', 1, 0, 'M', '0', '0', '', 'user', 'admin', '2026-01-27 20:52:45', '', NULL, '用户管理目录');
INSERT INTO `sys_menu` VALUES (2002, '教师账号管理', 2001, 1, 'teacher', 'admin/user/teacher', '', '', 1, 0, 'C', '0', '0', 'admin:user:list', 'user', 'admin', '2026-01-27 20:52:45', '', NULL, '教师账号管理菜单');
INSERT INTO `sys_menu` VALUES (2003, '学生账号管理', 2001, 2, 'student', 'admin/user/student', '', '', 1, 0, 'C', '0', '0', 'admin:user:list', 'peoples', 'admin', '2026-01-27 20:52:45', '', NULL, '学生账号管理菜单');
INSERT INTO `sys_menu` VALUES (2004, '竞赛信息', 2000, 2, 'competition-info', NULL, '', '', 1, 0, 'M', '0', '0', '', 'list', 'admin', '2026-01-27 20:52:45', '', NULL, '竞赛信息目录');
INSERT INTO `sys_menu` VALUES (2005, '竞赛信息维护', 2004, 1, 'info', 'admin/competition/index', '', '', 1, 0, 'C', '0', '0', 'admin:competition:list', 'edit', 'admin', '2026-01-27 20:52:45', '', NULL, '竞赛信息维护菜单');
INSERT INTO `sys_menu` VALUES (2006, '教师赋权', 2000, 3, 'permission', NULL, '', '', 1, 0, 'M', '0', '0', '', 'redis-list', 'admin', '2026-01-27 20:52:45', 'admin', '2026-02-01 11:07:40', '教师赋权目录');
INSERT INTO `sys_menu` VALUES (2007, '赋权管理', 2006, 1, 'grant', 'admin/permission/index', '', '', 1, 0, 'C', '0', '0', 'admin:permission:list', 'check', 'admin', '2026-01-27 20:52:45', '', NULL, '赋权管理菜单');
INSERT INTO `sys_menu` VALUES (2008, '评分管理', 2000, 4, 'score', NULL, '', '', 1, 0, 'M', '0', '0', '', 'star', 'admin', '2026-01-27 20:52:45', '', NULL, '评分管理目录');
INSERT INTO `sys_menu` VALUES (2009, '评分结果', 2008, 1, 'result', 'admin/score/result', '', '', 1, 0, 'C', '0', '0', 'admin:score:list', 'document', 'admin', '2026-01-27 20:52:45', '', NULL, '评分结果菜单');
INSERT INTO `sys_menu` VALUES (2010, '竞赛排名', 2008, 2, 'ranking', 'admin/score/ranking', '', '', 1, 0, 'C', '0', '0', 'admin:score:ranking', 'trophy', 'admin', '2026-01-27 20:52:45', '', NULL, '竞赛排名菜单');
INSERT INTO `sys_menu` VALUES (2100, '教师查询', 2002, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'admin:user:query', '#', 'admin', '2026-01-27 20:52:45', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2101, '教师新增', 2002, 2, '', '', '', '', 1, 0, 'F', '0', '0', 'admin:user:add', '#', 'admin', '2026-01-27 20:52:45', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2102, '教师修改', 2002, 3, '', '', '', '', 1, 0, 'F', '0', '0', 'admin:user:edit', '#', 'admin', '2026-01-27 20:52:45', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2103, '教师删除', 2002, 4, '', '', '', '', 1, 0, 'F', '0', '0', 'admin:user:remove', '#', 'admin', '2026-01-27 20:52:45', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2104, '教师重置密码', 2002, 5, '', '', '', '', 1, 0, 'F', '0', '0', 'admin:user:resetPwd', '#', 'admin', '2026-01-27 20:52:45', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2105, '学生查询', 2003, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'admin:user:query', '#', 'admin', '2026-01-27 20:52:45', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2106, '学生修改', 2003, 2, '', '', '', '', 1, 0, 'F', '0', '0', 'admin:user:edit', '#', 'admin', '2026-01-27 20:52:45', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2107, '学生重置密码', 2003, 3, '', '', '', '', 1, 0, 'F', '0', '0', 'admin:user:resetPwd', '#', 'admin', '2026-01-27 20:52:45', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2108, '竞赛查询', 2005, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'admin:competition:query', '#', 'admin', '2026-01-27 20:52:45', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2109, '竞赛新增', 2005, 2, '', '', '', '', 1, 0, 'F', '0', '0', 'admin:competition:add', '#', 'admin', '2026-01-27 20:52:45', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2110, '竞赛修改', 2005, 3, '', '', '', '', 1, 0, 'F', '0', '0', 'admin:competition:edit', '#', 'admin', '2026-01-27 20:52:45', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2111, '竞赛删除', 2005, 4, '', '', '', '', 1, 0, 'F', '0', '0', 'admin:competition:remove', '#', 'admin', '2026-01-27 20:52:45', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2112, '赋权查询', 2007, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'admin:permission:query', '#', 'admin', '2026-01-27 20:52:45', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2113, '赋权新增', 2007, 2, '', '', '', '', 1, 0, 'F', '0', '0', 'admin:permission:add', '#', 'admin', '2026-01-27 20:52:45', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2114, '赋权删除', 2007, 3, '', '', '', '', 1, 0, 'F', '0', '0', 'admin:permission:remove', '#', 'admin', '2026-01-27 20:52:45', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2115, '评分查询', 2009, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'admin:score:query', '#', 'admin', '2026-01-27 20:52:45', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2116, '评分导出', 2009, 2, '', '', '', '', 1, 0, 'F', '0', '0', 'admin:score:export', '#', 'admin', '2026-01-27 20:52:45', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2117, '排名查询', 2010, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'admin:score:ranking', '#', 'admin', '2026-01-27 20:52:45', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2118, '排名确认', 2010, 2, '', '', '', '', 1, 0, 'F', '0', '0', 'admin:score:confirm', '#', 'admin', '2026-01-27 20:52:45', '', NULL, '');
INSERT INTO `sys_menu` VALUES (2119, '排名导出', 2010, 3, '', '', '', '', 1, 0, 'F', '0', '0', 'admin:score:export', '#', 'admin', '2026-01-27 20:52:45', '', NULL, '');

-- ----------------------------
-- Table structure for sys_notice
-- ----------------------------
DROP TABLE IF EXISTS `sys_notice`;
CREATE TABLE `sys_notice`  (
  `notice_id` int NOT NULL AUTO_INCREMENT COMMENT '公告ID',
  `notice_title` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '公告标题',
  `notice_type` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '公告类型（1通知 2公告）',
  `notice_content` longblob NULL COMMENT '公告内容',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '0' COMMENT '公告状态（0正常 1关闭）',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`notice_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '通知公告表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_notice
-- ----------------------------
INSERT INTO `sys_notice` VALUES (1, '温馨提醒：2018-07-01 若依新版本发布啦', '2', 0xE696B0E78988E69CACE58685E5AEB9, '0', 'admin', '2026-01-15 06:28:54', '', NULL, '管理员');
INSERT INTO `sys_notice` VALUES (2, '维护通知：2018-07-01 若依系统凌晨维护', '1', 0xE7BBB4E68AA4E58685E5AEB9, '0', 'admin', '2026-01-15 06:28:54', '', NULL, '管理员');

-- ----------------------------
-- Table structure for sys_oper_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_oper_log`;
CREATE TABLE `sys_oper_log`  (
  `oper_id` bigint NOT NULL AUTO_INCREMENT COMMENT '日志主键',
  `title` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '模块标题',
  `business_type` int NULL DEFAULT 0 COMMENT '业务类型（0其它 1新增 2修改 3删除）',
  `method` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '方法名称',
  `request_method` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '请求方式',
  `operator_type` int NULL DEFAULT 0 COMMENT '操作类别（0其它 1后台用户 2手机端用户）',
  `oper_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '操作人员',
  `dept_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '部门名称',
  `oper_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '请求URL',
  `oper_ip` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '主机地址',
  `oper_location` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '操作地点',
  `oper_param` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '请求参数',
  `json_result` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '返回参数',
  `status` int NULL DEFAULT 0 COMMENT '操作状态（0正常 1异常）',
  `error_msg` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '错误消息',
  `oper_time` datetime NULL DEFAULT NULL COMMENT '操作时间',
  `cost_time` bigint NULL DEFAULT 0 COMMENT '消耗时间',
  PRIMARY KEY (`oper_id`) USING BTREE,
  INDEX `idx_sys_oper_log_bt`(`business_type` ASC) USING BTREE,
  INDEX `idx_sys_oper_log_s`(`status` ASC) USING BTREE,
  INDEX `idx_sys_oper_log_ot`(`oper_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 323 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '操作日志记录' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_oper_log
-- ----------------------------
INSERT INTO `sys_oper_log` VALUES (100, '角色管理', 1, 'org.iflytek.web.controller.system.SysRoleController.add()', 'POST', 1, 'admin', '研发部门', '/system/role', '127.0.0.1', '内网IP', '{\"admin\":false,\"createBy\":\"admin\",\"deptCheckStrictly\":true,\"deptIds\":[],\"flag\":false,\"menuCheckStrictly\":true,\"menuIds\":[],\"params\":{},\"roleId\":100,\"roleKey\":\"teacher\",\"roleName\":\"教师\",\"roleSort\":0,\"status\":\"0\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-01-16 07:29:46', 328);
INSERT INTO `sys_oper_log` VALUES (101, '角色管理', 1, 'org.iflytek.web.controller.system.SysRoleController.add()', 'POST', 1, 'admin', '研发部门', '/system/role', '127.0.0.1', '内网IP', '{\"admin\":false,\"createBy\":\"admin\",\"deptCheckStrictly\":true,\"deptIds\":[],\"flag\":false,\"menuCheckStrictly\":true,\"menuIds\":[],\"params\":{},\"roleId\":101,\"roleKey\":\"student\",\"roleName\":\"学生\",\"roleSort\":0,\"status\":\"0\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-01-16 07:31:33', 290);
INSERT INTO `sys_oper_log` VALUES (102, '角色管理', 1, 'org.iflytek.web.controller.system.SysRoleController.add()', 'POST', 1, 'admin', '研发部门', '/system/role', '127.0.0.1', '内网IP', '{\"admin\":false,\"createBy\":\"admin\",\"deptCheckStrictly\":true,\"deptIds\":[],\"flag\":false,\"menuCheckStrictly\":true,\"menuIds\":[],\"params\":{},\"roleId\":102,\"roleKey\":\"sys admin\",\"roleName\":\"系统管理员\",\"roleSort\":0,\"status\":\"0\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-01-16 07:32:16', 300);
INSERT INTO `sys_oper_log` VALUES (103, '角色管理', 3, 'org.iflytek.web.controller.system.SysRoleController.remove()', 'DELETE', 1, 'admin', '研发部门', '/system/role/2', '127.0.0.1', '内网IP', '[2] ', NULL, 1, '普通角色已分配,不能删除', '2026-01-16 08:21:21', 270);
INSERT INTO `sys_oper_log` VALUES (104, '用户管理', 3, 'org.iflytek.web.controller.system.SysUserController.remove()', 'DELETE', 1, 'admin', '研发部门', '/system/user/101', '127.0.0.1', '内网IP', '[101] ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-01-16 08:51:06', 363);
INSERT INTO `sys_oper_log` VALUES (105, '用户管理', 1, 'org.iflytek.web.controller.system.SysUserController.add()', 'POST', 1, 'admin', '研发部门', '/system/user', '127.0.0.1', '内网IP', '{\"admin\":false,\"createBy\":\"admin\",\"nickName\":\"teacher\",\"params\":{},\"postIds\":[],\"roleIds\":[],\"status\":\"0\",\"userId\":102,\"userName\":\"teacher\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-01-16 08:51:56', 367);
INSERT INTO `sys_oper_log` VALUES (106, '用户管理', 2, 'org.iflytek.web.controller.system.SysUserController.edit()', 'PUT', 1, 'admin', '研发部门', '/system/user', '127.0.0.1', '内网IP', '{\"admin\":false,\"avatar\":\"\",\"createBy\":\"\",\"createTime\":\"2026-01-16 08:48:27\",\"delFlag\":\"0\",\"email\":\"\",\"loginDate\":\"2026-01-16 16:46:21\",\"loginIp\":\"127.0.0.1\",\"nickName\":\"mengzhiqi666\",\"params\":{},\"phonenumber\":\"\",\"postIds\":[],\"pwdUpdateDate\":\"2026-01-16 16:44:52\",\"roleIds\":[101],\"roles\":[],\"sex\":\"0\",\"status\":\"0\",\"updateBy\":\"admin\",\"userId\":100,\"userName\":\"mengzhiqi666\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-01-21 15:21:06', 541);
INSERT INTO `sys_oper_log` VALUES (107, '用户管理', 2, 'org.iflytek.web.controller.system.SysUserController.edit()', 'PUT', 1, 'admin', '研发部门', '/system/user', '127.0.0.1', '内网IP', '{\"admin\":false,\"avatar\":\"\",\"createBy\":\"admin\",\"createTime\":\"2026-01-16 08:51:56\",\"delFlag\":\"0\",\"email\":\"\",\"loginIp\":\"\",\"nickName\":\"teacher\",\"params\":{},\"phonenumber\":\"\",\"postIds\":[],\"roleIds\":[100],\"roles\":[],\"sex\":\"0\",\"status\":\"0\",\"updateBy\":\"admin\",\"userId\":102,\"userName\":\"teacher\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-01-21 15:21:17', 319);
INSERT INTO `sys_oper_log` VALUES (108, '用户管理', 3, 'org.iflytek.web.controller.system.SysUserController.remove()', 'DELETE', 1, 'admin', '研发部门', '/system/user/100', '127.0.0.1', '内网IP', '[100] ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-01-21 15:31:26', 227);
INSERT INTO `sys_oper_log` VALUES (109, '用户管理', 2, 'org.iflytek.web.controller.system.SysUserController.edit()', 'PUT', 1, 'admin', '研发部门', '/system/user', '127.0.0.1', '内网IP', '{\"admin\":false,\"avatar\":\"\",\"createBy\":\"\",\"createTime\":\"2026-01-21 15:31:45\",\"delFlag\":\"0\",\"email\":\"\",\"loginDate\":\"2026-01-21 23:28:23\",\"loginIp\":\"127.0.0.1\",\"nickName\":\"mzq\",\"params\":{},\"phonenumber\":\"\",\"postIds\":[],\"pwdUpdateDate\":\"2026-01-21 23:28:06\",\"roleIds\":[101],\"roles\":[],\"sex\":\"0\",\"status\":\"0\",\"updateBy\":\"admin\",\"userId\":103,\"userName\":\"mzq\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-01-21 15:32:47', 287);
INSERT INTO `sys_oper_log` VALUES (110, '用户管理', 3, 'org.iflytek.web.controller.system.SysUserController.remove()', 'DELETE', 1, 'admin', '研发部门', '/system/user/102', '127.0.0.1', '内网IP', '[102] ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-01-21 15:32:50', 210);
INSERT INTO `sys_oper_log` VALUES (111, '用户管理', 2, 'org.iflytek.web.controller.system.SysUserController.edit()', 'PUT', 1, 'admin', '研发部门', '/system/user', '127.0.0.1', '内网IP', '{\"admin\":false,\"avatar\":\"\",\"createBy\":\"\",\"createTime\":\"2026-01-21 15:50:26\",\"delFlag\":\"0\",\"email\":\"\",\"loginIp\":\"\",\"nickName\":\"sys admin\",\"params\":{},\"phonenumber\":\"\",\"postIds\":[],\"pwdUpdateDate\":\"2026-01-21 23:46:47\",\"roleIds\":[102],\"roles\":[],\"sex\":\"0\",\"status\":\"0\",\"updateBy\":\"admin\",\"userId\":105,\"userName\":\"sys admin\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-01-21 15:52:30', 317);
INSERT INTO `sys_oper_log` VALUES (112, '用户管理', 2, 'org.iflytek.web.controller.system.SysUserController.edit()', 'PUT', 1, 'admin', '研发部门', '/system/user', '127.0.0.1', '内网IP', '{\"admin\":false,\"avatar\":\"\",\"createBy\":\"\",\"createTime\":\"2026-01-21 15:37:01\",\"delFlag\":\"0\",\"email\":\"\",\"loginDate\":\"2026-01-22 00:18:35\",\"loginIp\":\"127.0.0.1\",\"nickName\":\"teacher\",\"params\":{},\"phonenumber\":\"\",\"postIds\":[],\"pwdUpdateDate\":\"2026-01-21 23:33:22\",\"roleIds\":[100],\"roles\":[],\"sex\":\"0\",\"status\":\"0\",\"updateBy\":\"admin\",\"userId\":104,\"userName\":\"teacher\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-01-21 16:23:08', 286);
INSERT INTO `sys_oper_log` VALUES (113, '用户管理', 2, 'org.iflytek.web.controller.system.SysUserController.edit()', 'PUT', 1, 'admin', '研发部门', '/system/user', '127.0.0.1', '内网IP', '{\"admin\":false,\"avatar\":\"\",\"createBy\":\"\",\"createTime\":\"2026-01-21 15:50:26\",\"delFlag\":\"0\",\"email\":\"\",\"loginIp\":\"\",\"nickName\":\"sys admin\",\"params\":{},\"phonenumber\":\"\",\"postIds\":[],\"pwdUpdateDate\":\"2026-01-21 23:46:47\",\"roleIds\":[102],\"roles\":[{\"admin\":false,\"dataScope\":\"1\",\"deptCheckStrictly\":false,\"flag\":false,\"menuCheckStrictly\":false,\"params\":{},\"roleId\":102,\"roleKey\":\"sys admin\",\"roleName\":\"系统管理员\",\"roleSort\":0,\"status\":\"0\"}],\"sex\":\"0\",\"status\":\"0\",\"updateBy\":\"admin\",\"userId\":105,\"userName\":\"sys admin\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-01-21 16:23:11', 268);
INSERT INTO `sys_oper_log` VALUES (114, '用户管理', 2, 'org.iflytek.web.controller.system.SysUserController.edit()', 'PUT', 1, 'admin', '研发部门', '/system/user', '127.0.0.1', '内网IP', '{\"admin\":false,\"avatar\":\"\",\"createBy\":\"\",\"createTime\":\"2026-01-21 15:31:45\",\"delFlag\":\"0\",\"email\":\"\",\"loginDate\":\"2026-01-22 00:17:54\",\"loginIp\":\"127.0.0.1\",\"nickName\":\"mzq\",\"params\":{},\"phonenumber\":\"\",\"postIds\":[],\"pwdUpdateDate\":\"2026-01-21 23:28:06\",\"roleIds\":[101],\"roles\":[{\"admin\":false,\"dataScope\":\"1\",\"deptCheckStrictly\":false,\"flag\":false,\"menuCheckStrictly\":false,\"params\":{},\"roleId\":101,\"roleKey\":\"student\",\"roleName\":\"学生\",\"roleSort\":0,\"status\":\"0\"}],\"sex\":\"0\",\"status\":\"0\",\"updateBy\":\"admin\",\"userId\":103,\"userName\":\"mzq\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-01-21 16:23:13', 329);
INSERT INTO `sys_oper_log` VALUES (115, '用户管理', 2, 'org.iflytek.web.controller.system.SysUserController.edit()', 'PUT', 1, 'admin', '研发部门', '/system/user', '127.0.0.1', '内网IP', '{\"admin\":false,\"avatar\":\"\",\"createBy\":\"\",\"createTime\":\"2026-01-21 17:04:47\",\"delFlag\":\"0\",\"email\":\"\",\"loginDate\":\"2026-01-24 18:37:36\",\"loginIp\":\"127.0.0.1\",\"nickName\":\"student\",\"params\":{},\"phonenumber\":\"\",\"postIds\":[],\"pwdUpdateDate\":\"2026-01-22 01:01:08\",\"roleIds\":[101],\"roles\":[],\"sex\":\"0\",\"status\":\"0\",\"updateBy\":\"admin\",\"userId\":106,\"userName\":\"student\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-01-26 05:27:21', 903);
INSERT INTO `sys_oper_log` VALUES (116, '用户管理', 3, 'org.iflytek.web.controller.system.SysUserController.remove()', 'DELETE', 1, 'admin', '研发部门', '/system/user/103', '127.0.0.1', '内网IP', '[103] ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-01-26 06:44:24', 238);
INSERT INTO `sys_oper_log` VALUES (117, '用户管理', 5, 'org.iflytek.web.controller.system.SysUserController.export()', 'POST', 1, 'admin', '研发部门', '/system/user/export', '127.0.0.1', '内网IP', '{\"pageSize\":\"10\",\"pageNum\":\"1\"}', NULL, 0, NULL, '2026-01-27 11:14:24', 1241);
INSERT INTO `sys_oper_log` VALUES (118, '字典类型', 9, 'org.iflytek.web.controller.system.SysDictTypeController.refreshCache()', 'DELETE', 1, 'admin', '研发部门', '/system/dict/type/refreshCache', '127.0.0.1', '内网IP', '', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-01-27 11:14:48', 996);
INSERT INTO `sys_oper_log` VALUES (119, '用户管理', 1, 'org.iflytek.web.controller.admin.AdminUserController.batchCreateTeachers()', 'POST', 1, 'admin', '研发部门', '/admin/user/teachers/batch', '127.0.0.1', '内网IP', '{\"accountPrefix\":\"tc_\",\"count\":2,\"nicknamePrefix\":\"教师\"} ', '{\"msg\":\"操作成功\",\"code\":200,\"data\":{\"failCount\":0,\"successCount\":2,\"accounts\":[{\"password\":\"tc_001123456\",\"nickname\":\"教师001\",\"userId\":110,\"account\":\"tc_001\"},{\"password\":\"tc_002123456\",\"nickname\":\"教师002\",\"userId\":111,\"account\":\"tc_002\"}]}}', 0, NULL, '2026-01-31 20:57:32', 364);
INSERT INTO `sys_oper_log` VALUES (120, '用户管理', 2, 'org.iflytek.web.controller.admin.AdminUserController.resetTeacherPassword()', 'PUT', 1, 'admin', '研发部门', '/admin/user/teachers/110/resetPwd', '127.0.0.1', '内网IP', '110 {} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-01-31 20:58:08', 126);
INSERT INTO `sys_oper_log` VALUES (121, '角色管理', 2, 'org.iflytek.web.controller.system.SysRoleController.edit()', 'PUT', 1, 'admin', '研发部门', '/system/role', '127.0.0.1', '内网IP', '{\"admin\":false,\"createTime\":\"2026-01-15 06:28:53\",\"dataScope\":\"2\",\"delFlag\":\"0\",\"deptCheckStrictly\":true,\"flag\":false,\"menuCheckStrictly\":true,\"menuIds\":[1,100,1000,1001,1002,1003,1004,1005,1006,101,1007,1008,1009,1010,1011,102,1012,1013,1014,1015,103,1016,1017,1018,1019,104,1020,1021,1022,1023,1024,105,1025,1026,1027,1028,1029,106,1030,1031,1032,1033,1034,107,1035,1036,1037,1038,108,500,1039,1040,1041,501,1042,1043,1044,1045,2,109,1046,1047,1048,110,1049,1050,1051,1052,1053,1054,111,112,113,114,3,115,116,1055,1056,1057,1058,1059,1060,117],\"params\":{},\"remark\":\"普通角色\",\"roleId\":2,\"roleKey\":\"common\",\"roleName\":\"普通角色\",\"roleSort\":2,\"status\":\"0\",\"updateBy\":\"admin\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-01-31 21:54:01', 46);
INSERT INTO `sys_oper_log` VALUES (122, '菜单管理', 3, 'org.iflytek.web.controller.system.SysMenuController.remove()', 'DELETE', 1, 'admin', '研发部门', '/system/menu/4', '127.0.0.1', '内网IP', '4 ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-01-31 21:54:07', 20);
INSERT INTO `sys_oper_log` VALUES (123, '菜单管理', 2, 'org.iflytek.web.controller.system.SysMenuController.edit()', 'PUT', 1, 'admin', '研发部门', '/system/menu', '127.0.0.1', '内网IP', '{\"children\":[],\"createTime\":\"2026-01-27 20:52:45\",\"icon\":\"guide\",\"isCache\":\"0\",\"isFrame\":\"1\",\"menuId\":2000,\"menuName\":\"竞赛管理\",\"menuType\":\"M\",\"orderNum\":5,\"params\":{},\"parentId\":0,\"path\":\"competition\",\"perms\":\"\",\"query\":\"\",\"routeName\":\"\",\"status\":\"0\",\"updateBy\":\"admin\",\"visible\":\"0\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-01-31 21:54:25', 23);
INSERT INTO `sys_oper_log` VALUES (124, '权限管理', 3, 'org.iflytek.web.controller.admin.AdminPermissionController.revokePermission()', 'DELETE', 1, 'admin', '研发部门', '/admin/permission/revoke/1/2', '127.0.0.1', '内网IP', '1 2 ', '{\"msg\":\"操作成功\",\"code\":200,\"data\":1}', 0, NULL, '2026-02-01 10:49:17', 22);
INSERT INTO `sys_oper_log` VALUES (125, '权限管理', 1, 'org.iflytek.web.controller.admin.AdminPermissionController.batchGrantPermission()', 'POST', 1, 'admin', '研发部门', '/admin/permission/grant', '127.0.0.1', '内网IP', '{\"competitionId\":2,\"teacherIds\":[104,110,111]} ', NULL, 1, 'class java.lang.Integer cannot be cast to class java.lang.Long (java.lang.Integer and java.lang.Long are in module java.base of loader \'bootstrap\')', '2026-02-01 10:54:00', 9);
INSERT INTO `sys_oper_log` VALUES (126, '权限管理', 1, 'org.iflytek.web.controller.admin.AdminPermissionController.batchGrantPermission()', 'POST', 1, 'admin', '研发部门', '/admin/permission/grant', '127.0.0.1', '内网IP', '{\"competitionId\":2,\"teacherIds\":[104,110,111]} ', '{\"msg\":\"操作成功\",\"code\":200,\"data\":0}', 0, NULL, '2026-02-01 10:56:00', 278);
INSERT INTO `sys_oper_log` VALUES (127, '权限管理', 1, 'org.iflytek.web.controller.admin.AdminPermissionController.batchGrantPermission()', 'POST', 1, 'admin', '研发部门', '/admin/permission/grant', '127.0.0.1', '内网IP', '{\"competitionId\":2,\"teacherIds\":[104,110,111]} ', '{\"msg\":\"操作成功\",\"code\":200,\"data\":0}', 0, NULL, '2026-02-01 10:56:34', 53);
INSERT INTO `sys_oper_log` VALUES (128, '权限管理', 1, 'org.iflytek.web.controller.admin.AdminPermissionController.batchGrantPermission()', 'POST', 1, 'admin', '研发部门', '/admin/permission/grant', '127.0.0.1', '内网IP', '{\"competitionId\":2,\"teacherIds\":[110,111]} ', '{\"msg\":\"操作成功\",\"code\":200,\"data\":2}', 0, NULL, '2026-02-01 10:59:08', 36);
INSERT INTO `sys_oper_log` VALUES (129, '菜单管理', 2, 'org.iflytek.web.controller.system.SysMenuController.edit()', 'PUT', 1, 'admin', '研发部门', '/system/menu', '127.0.0.1', '内网IP', '{\"children\":[],\"createTime\":\"2026-01-27 20:52:45\",\"icon\":\"redis-list\",\"isCache\":\"0\",\"isFrame\":\"1\",\"menuId\":2006,\"menuName\":\"教师赋权\",\"menuType\":\"M\",\"orderNum\":3,\"params\":{},\"parentId\":2000,\"path\":\"permission\",\"perms\":\"\",\"query\":\"\",\"routeName\":\"\",\"status\":\"0\",\"updateBy\":\"admin\",\"visible\":\"0\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-01 11:07:40', 23);
INSERT INTO `sys_oper_log` VALUES (130, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'admin', '研发部门', '/admin/competition', '127.0.0.1', '内网IP', '{\"competitionId\":2,\"competitionName\":\"蓝桥杯程序设计竞赛\",\"competitionType\":\"算法设计\",\"createTime\":\"2026-01-27 21:37:27\",\"description\":\"分组科学,新手友好，适合大一学生参加的算法竞赛·\",\"registerEndTime\":\"2026-03-15 23:59:59\",\"registerStartTime\":\"2026-02-01 00:00:00\",\"updateTime\":\"2026-01-28 23:58:10\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-01 11:10:17', 20);
INSERT INTO `sys_oper_log` VALUES (131, '权限管理', 1, 'org.iflytek.web.controller.admin.AdminPermissionController.batchGrantPermission()', 'POST', 1, 'admin', '研发部门', '/admin/permission/grant', '127.0.0.1', '内网IP', '{\"competitionId\":3,\"teacherIds\":[104,110,111]} ', '{\"msg\":\"操作成功\",\"code\":200,\"data\":2}', 0, NULL, '2026-02-01 11:50:37', 126);
INSERT INTO `sys_oper_log` VALUES (132, '角色管理', 2, 'org.iflytek.web.controller.system.SysRoleController.edit()', 'PUT', 1, 'admin', '研发部门', '/system/role', '127.0.0.1', '内网IP', '{\"admin\":false,\"createTime\":\"2026-01-16 07:32:15\",\"dataScope\":\"1\",\"delFlag\":\"0\",\"deptCheckStrictly\":true,\"flag\":false,\"menuCheckStrictly\":true,\"menuIds\":[2000,2001,2002,2100,2101,2102,2103,2104,2003,2105,2106,2107,2004,2005,2108,2109,2110,2111,2006,2007,2112,2113,2114,2008,2009,2115,2116,2010,2117,2118,2119],\"params\":{},\"roleId\":102,\"roleKey\":\"comp_admin\",\"roleName\":\"系统管理员\",\"roleSort\":0,\"status\":\"0\",\"updateBy\":\"admin\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-01 11:59:25', 23);
INSERT INTO `sys_oper_log` VALUES (133, '用户管理', 1, 'org.iflytek.web.controller.system.SysUserController.add()', 'POST', 1, 'admin', '研发部门', '/system/user', '127.0.0.1', '内网IP', '{\"admin\":false,\"createBy\":\"admin\",\"deptId\":100,\"nickName\":\"comp_admin\",\"params\":{},\"postIds\":[],\"roleIds\":[102],\"status\":\"0\",\"userId\":112,\"userName\":\"comp_admin\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-01 12:00:01', 98);
INSERT INTO `sys_oper_log` VALUES (134, '用户管理', 2, 'org.iflytek.web.controller.system.SysUserController.resetPwd()', 'PUT', 1, 'admin', '研发部门', '/system/user/resetPwd', '127.0.0.1', '内网IP', '{\"admin\":false,\"params\":{},\"updateBy\":\"admin\",\"userId\":111} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-01 12:03:37', 94);
INSERT INTO `sys_oper_log` VALUES (135, '权限管理', 1, 'org.iflytek.web.controller.admin.AdminPermissionController.batchGrantPermission()', 'POST', 1, 'admin', '研发部门', '/admin/permission/grant', '127.0.0.1', '内网IP', '{\"competitionId\":7,\"teacherIds\":[110,111]} ', '{\"msg\":\"操作成功\",\"code\":200,\"data\":2}', 0, NULL, '2026-02-01 12:18:19', 36);
INSERT INTO `sys_oper_log` VALUES (136, '权限管理', 1, 'org.iflytek.web.controller.admin.AdminPermissionController.batchGrantPermission()', 'POST', 1, 'admin', '研发部门', '/admin/permission/grant', '127.0.0.1', '内网IP', '{\"competitionId\":2,\"teacherIds\":[110]} ', '{\"msg\":\"操作成功\",\"code\":200,\"data\":0}', 0, NULL, '2026-02-01 13:40:46', 80);
INSERT INTO `sys_oper_log` VALUES (137, '用户管理', 1, 'org.iflytek.web.controller.admin.AdminUserController.insertTeacher()', 'POST', 1, 'admin', '研发部门', '/admin/user/teachers', '127.0.0.1', '内网IP', '{\"admin\":false,\"createBy\":\"admin\",\"email\":\"\",\"nickName\":\"teacher123\",\"params\":{},\"phonenumber\":\"\",\"roleIds\":[100],\"status\":\"0\",\"userId\":113,\"userName\":\"teacher123\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-01 13:50:47', 55);
INSERT INTO `sys_oper_log` VALUES (138, '用户管理', 1, 'org.iflytek.web.controller.admin.AdminUserController.insertTeacher()', 'POST', 1, 'admin', '研发部门', '/admin/user/teachers', '127.0.0.1', '内网IP', '{\"admin\":false,\"createBy\":\"admin\",\"email\":\"\",\"nickName\":\"teacher1\",\"params\":{},\"phonenumber\":\"\",\"roleIds\":[100],\"status\":\"0\",\"userId\":114,\"userName\":\"teacher1\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-01 13:55:42', 28);
INSERT INTO `sys_oper_log` VALUES (139, '用户管理', 1, 'org.iflytek.web.controller.admin.AdminUserController.batchCreateTeachers()', 'POST', 1, 'admin', '研发部门', '/admin/user/teachers/batch', '127.0.0.1', '内网IP', '{\"accountPrefix\":\"teacher_\",\"count\":1,\"defaultPassword\":\"123456\",\"nicknamePrefix\":\"教师\"} ', '{\"msg\":\"操作成功\",\"code\":200,\"data\":{\"failCount\":0,\"successCount\":1,\"accounts\":[{\"password\":\"123456\",\"nickname\":\"教师001\",\"userId\":115,\"account\":\"teacher_001\"}]}}', 0, NULL, '2026-02-01 13:56:18', 165);
INSERT INTO `sys_oper_log` VALUES (140, '用户管理', 2, 'org.iflytek.web.controller.admin.AdminUserController.resetTeacherPassword()', 'PUT', 1, 'admin', '研发部门', '/admin/user/teachers/104/resetPwd', '127.0.0.1', '内网IP', '104 {} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-01 14:02:21', 147);
INSERT INTO `sys_oper_log` VALUES (141, '用户管理', 1, 'org.iflytek.web.controller.admin.AdminUserController.insertTeacher()', 'POST', 1, 'admin', '研发部门', '/admin/user/teachers', '127.0.0.1', '内网IP', '{\"admin\":false,\"createBy\":\"admin\",\"email\":\"\",\"nickName\":\"123tea\",\"params\":{},\"phonenumber\":\"\",\"roleIds\":[100],\"status\":\"0\",\"userId\":116,\"userName\":\"123tea\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-01 14:14:35', 35);
INSERT INTO `sys_oper_log` VALUES (142, '竞赛管理', 1, 'org.iflytek.web.controller.admin.AdminCompetitionController.add()', 'POST', 1, 'admin', '研发部门', '/admin/competition', '127.0.0.1', '内网IP', '{\"competitionId\":17,\"competitionName\":\"1\",\"registerEndTime\":\"2026-02-22 00:00:00\",\"registerStartTime\":\"2026-02-01 00:00:00\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-01 14:38:07', 91);
INSERT INTO `sys_oper_log` VALUES (143, '个人信息', 2, 'org.iflytek.web.controller.system.SysProfileController.updateProfile()', 'PUT', 1, 'student', NULL, '/system/user/profile', '127.0.0.1', '内网IP', '{\"admin\":false,\"className\":\"2301版\",\"collegeName\":\"人工智能学院\",\"email\":\"1511441511@qq.com\",\"majorName\":\"计算机科学\",\"params\":{},\"phonenumber\":\"17347653930\",\"sex\":\"0\",\"studentName\":\"李明\",\"studentNo\":\"student\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-02 00:02:32', 160);
INSERT INTO `sys_oper_log` VALUES (144, '用户管理', 1, 'org.iflytek.web.controller.admin.AdminUserController.insertTeacher()', 'POST', 1, 'admin', '研发部门', '/admin/user/teachers', '127.0.0.1', '内网IP', '{\"admin\":false,\"createBy\":\"admin\",\"email\":\"\",\"nickName\":\"1\",\"params\":{},\"phonenumber\":\"\",\"roleIds\":[100],\"status\":\"0\",\"userId\":118,\"userName\":\"1\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-02 01:07:52', 89);
INSERT INTO `sys_oper_log` VALUES (145, '竞赛管理', 1, 'org.iflytek.web.controller.admin.AdminCompetitionController.add()', 'POST', 1, 'admin', '研发部门', '/admin/competition', '127.0.0.1', '内网IP', '{\"competitionId\":18,\"competitionName\":\"1\",\"registerEndTime\":\"2026-02-22 00:00:00\",\"registerStartTime\":\"2026-02-01 00:00:00\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-02 01:08:29', 18);
INSERT INTO `sys_oper_log` VALUES (146, '用户管理', 1, 'org.iflytek.web.controller.admin.AdminUserController.insertTeacher()', 'POST', 1, 'admin', '研发部门', '/admin/user/teachers', '127.0.0.1', '内网IP', '{\"admin\":false,\"createBy\":\"admin\",\"email\":\"2761269289@qq.com\",\"nickName\":\"0202\",\"params\":{},\"phonenumber\":\"\",\"roleIds\":[100],\"status\":\"0\",\"userId\":119,\"userName\":\"0202\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-02 02:15:08', 71);
INSERT INTO `sys_oper_log` VALUES (147, '用户管理', 2, 'org.iflytek.web.controller.admin.AdminUserController.resetStudentPassword()', 'PUT', 1, 'admin', '研发部门', '/admin/user/students/106/resetPwd', '127.0.0.1', '内网IP', '106 {} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-02 02:15:36', 137);
INSERT INTO `sys_oper_log` VALUES (148, '竞赛管理', 1, 'org.iflytek.web.controller.admin.AdminCompetitionController.add()', 'POST', 1, 'admin', '研发部门', '/admin/competition', '127.0.0.1', '内网IP', '{\"competitionId\":19,\"competitionName\":\"2222222\",\"registerEndTime\":\"2026-02-07 00:00:00\",\"registerStartTime\":\"2026-02-01 00:00:00\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-02 02:15:56', 17);
INSERT INTO `sys_oper_log` VALUES (149, '权限管理', 1, 'org.iflytek.web.controller.admin.AdminPermissionController.batchGrantPermission()', 'POST', 1, 'admin', '研发部门', '/admin/permission/grant', '127.0.0.1', '内网IP', '{\"competitionId\":19,\"teacherIds\":[104]} ', '{\"msg\":\"操作成功\",\"code\":200,\"data\":1}', 0, NULL, '2026-02-02 02:16:13', 62);
INSERT INTO `sys_oper_log` VALUES (150, '权限管理', 1, 'org.iflytek.web.controller.admin.AdminPermissionController.batchGrantPermission()', 'POST', 1, 'admin', '研发部门', '/admin/permission/grant', '182.118.255.230', 'XX XX', '{\"competitionId\":15,\"teacherIds\":[110]} ', '{\"msg\":\"操作成功\",\"code\":200,\"data\":1}', 0, NULL, '2026-02-03 09:11:22', 363);
INSERT INTO `sys_oper_log` VALUES (151, '个人信息', 2, 'org.iflytek.web.controller.system.SysProfileController.updateProfile()', 'PUT', 1, '20250003', NULL, '/system/user/profile', '223.88.237.155', 'XX XX', '{\"admin\":false,\"className\":\"人工智能2501\",\"collegeName\":\"计算机学院\",\"email\":\"3059547205@qq.com\",\"majorName\":\"人工智能\",\"params\":{},\"phonenumber\":\"18569256855\",\"sex\":\"0\",\"studentName\":\"小红\",\"studentNo\":\"20250003\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-03 09:48:31', 203);
INSERT INTO `sys_oper_log` VALUES (152, '用户管理', 1, 'org.iflytek.web.controller.admin.AdminUserController.insertTeacher()', 'POST', 1, 'admin', '研发部门', '/admin/user/teachers', '1.196.151.224', 'XX XX', '{\"admin\":false,\"createBy\":\"admin\",\"email\":\"\",\"nickName\":\"派大星\",\"params\":{},\"phonenumber\":\"\",\"roleIds\":[100],\"status\":\"0\",\"userId\":123,\"userName\":\"派大星\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-04 09:55:40', 357);
INSERT INTO `sys_oper_log` VALUES (153, '竞赛管理', 1, 'org.iflytek.web.controller.admin.AdminCompetitionController.add()', 'POST', 1, 'admin', '研发部门', '/admin/competition', '1.196.151.224', 'XX XX', '{\"competitionId\":20,\"competitionName\":\"蟹黄堡大赛\",\"registerEndTime\":\"2026-02-06 00:00:00\",\"registerStartTime\":\"2026-02-05 00:00:00\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-04 09:56:50', 184);
INSERT INTO `sys_oper_log` VALUES (154, '权限管理', 1, 'org.iflytek.web.controller.admin.AdminPermissionController.batchGrantPermission()', 'POST', 1, 'admin', '研发部门', '/admin/permission/grant', '1.196.151.224', 'XX XX', '{\"competitionId\":20,\"teacherIds\":[104]} ', '{\"msg\":\"操作成功\",\"code\":200,\"data\":1}', 0, NULL, '2026-02-04 09:57:16', 312);
INSERT INTO `sys_oper_log` VALUES (155, '竞赛管理', 3, 'org.iflytek.web.controller.admin.AdminCompetitionController.remove()', 'DELETE', 1, 'admin', '研发部门', '/admin/competition/19', '127.0.0.1', '内网IP', '[19] ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-04 15:04:36', 247);
INSERT INTO `sys_oper_log` VALUES (156, '竞赛管理', 3, 'org.iflytek.web.controller.admin.AdminCompetitionController.remove()', 'DELETE', 1, 'admin', '研发部门', '/admin/competition/20,18,17', '127.0.0.1', '内网IP', '[20,18,17] ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-04 15:07:16', 260);
INSERT INTO `sys_oper_log` VALUES (157, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'admin', '研发部门', '/admin/competition', '127.0.0.1', '内网IP', '{\"competitionId\":2,\"competitionName\":\"蓝桥杯程序设计竞赛\",\"competitionType\":\"算法设计\",\"createTime\":\"2026-01-27 21:37:27\",\"description\":\"分组科学,新手友好，适合大一学生参加的算法竞赛·\",\"registerEndTime\":\"2026-03-31 00:00:00\",\"registerStartTime\":\"2025-12-01 00:00:00\",\"updateTime\":\"2026-02-01 11:10:17\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-05 12:50:12', 1110);
INSERT INTO `sys_oper_log` VALUES (158, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'admin', '研发部门', '/admin/competition', '127.0.0.1', '内网IP', '{\"competitionId\":2,\"competitionName\":\"蓝桥杯程序设计竞赛\",\"competitionType\":\"算法设计\",\"createTime\":\"2026-01-27 21:37:27\",\"description\":\"分组科学,新手友好，适合大一学生参加的算法竞赛·\",\"registerEndTime\":\"2026-03-31 00:00:00\",\"registerStartTime\":\"2025-12-01 00:00:00\",\"updateTime\":\"2026-02-01 11:10:17\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-05 12:50:13', 559);
INSERT INTO `sys_oper_log` VALUES (159, '竞赛管理', 3, 'org.iflytek.web.controller.admin.AdminCompetitionController.remove()', 'DELETE', 1, 'admin', '研发部门', '/admin/competition/3', '127.0.0.1', '内网IP', '[3] ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-05 12:50:37', 792);
INSERT INTO `sys_oper_log` VALUES (160, '竞赛管理', 3, 'org.iflytek.web.controller.admin.AdminCompetitionController.remove()', 'DELETE', 1, 'admin', '研发部门', '/admin/competition/4,5,6,7,8,9,10,11,12,2', '127.0.0.1', '内网IP', '[4,5,6,7,8,9,10,11,12,2] ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-05 12:51:00', 2986);
INSERT INTO `sys_oper_log` VALUES (161, '竞赛管理', 3, 'org.iflytek.web.controller.admin.AdminCompetitionController.remove()', 'DELETE', 1, 'admin', '研发部门', '/admin/competition/13,14,15,16,1', '127.0.0.1', '内网IP', '[13,14,15,16,1] ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-05 12:51:11', 1856);
INSERT INTO `sys_oper_log` VALUES (162, '竞赛管理', 1, 'org.iflytek.web.controller.admin.AdminCompetitionController.add()', 'POST', 1, 'admin', '研发部门', '/admin/competition', '127.0.0.1', '内网IP', '{\"competitionId\":21,\"competitionName\":\"蓝桥杯\",\"competitionType\":\"算法设计\",\"description\":\"一个个人算法竞赛\",\"registerEndTime\":\"2026-03-31 00:00:00\",\"registerStartTime\":\"2025-12-01 00:00:00\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-05 12:58:59', 1966);
INSERT INTO `sys_oper_log` VALUES (163, '竞赛管理', 1, 'org.iflytek.web.controller.admin.AdminCompetitionController.add()', 'POST', 1, 'admin', '研发部门', '/admin/competition', '127.0.0.1', '内网IP', '{\"competitionId\":22,\"competitionName\":\"蓝桥杯\",\"competitionType\":\"算法设计\",\"description\":\"一个个人算法竞赛\",\"registerEndTime\":\"2026-03-31 00:00:00\",\"registerStartTime\":\"2025-12-01 00:00:00\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-05 12:58:59', 587);
INSERT INTO `sys_oper_log` VALUES (164, '竞赛管理', 3, 'org.iflytek.web.controller.admin.AdminCompetitionController.remove()', 'DELETE', 1, 'admin', '研发部门', '/admin/competition/22', '127.0.0.1', '内网IP', '[22] ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-05 12:59:03', 1247);
INSERT INTO `sys_oper_log` VALUES (165, '竞赛管理', 3, 'org.iflytek.web.controller.admin.AdminCompetitionController.remove()', 'DELETE', 1, 'admin', '研发部门', '/admin/competition/1', '127.0.0.1', '内网IP', '[1] ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-05 13:15:05', 223);
INSERT INTO `sys_oper_log` VALUES (166, '竞赛管理', 3, 'org.iflytek.web.controller.admin.AdminCompetitionController.remove()', 'DELETE', 1, 'admin', '研发部门', '/admin/competition/36,25,26,27,28,29,30,31,32,33,34,35,24,37,38,39,40,41,42,43,44,45,46,47,13,2,3,4,5,6,7,8,9,10,11,12,1,14,15,16,17,18,19,20,21,22,23', '127.0.0.1', '内网IP', '[36,25,26,27,28,29,30,31,32,33,34,35,24,37,38,39,40,41,42,43,44,45,46,47,13,2,3,4,5,6,7,8,9,10,11,12,1,14,15,16,17,18,19,20,21,22,23] ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-05 13:26:18', 10752);
INSERT INTO `sys_oper_log` VALUES (167, '竞赛管理', 3, 'org.iflytek.web.controller.admin.AdminCompetitionController.remove()', 'DELETE', 1, 'admin', '研发部门', '/admin/competition/36,25,26,27,28,29,30,31,32,33,34,35,24,37,38,39,40,41,42,43,44,45,46,47,13,2,3,4,5,6,7,8,9,10,11,12,1,14,15,16,17,18,19,20,21,22,23', '127.0.0.1', '内网IP', '[36,25,26,27,28,29,30,31,32,33,34,35,24,37,38,39,40,41,42,43,44,45,46,47,13,2,3,4,5,6,7,8,9,10,11,12,1,14,15,16,17,18,19,20,21,22,23] ', '{\"msg\":\"删除竞赛失败\",\"code\":500}', 0, NULL, '2026-02-05 13:26:27', 10943);
INSERT INTO `sys_oper_log` VALUES (168, '权限管理', 1, 'org.iflytek.web.controller.admin.AdminPermissionController.batchGrantPermission()', 'POST', 1, 'admin', '研发部门', '/admin/permission/grant', '127.0.0.1', '内网IP', '{\"competitionId\":47,\"teacherIds\":[104]} ', '{\"msg\":\"操作成功\",\"code\":200,\"data\":1}', 0, NULL, '2026-02-06 15:24:23', 200);
INSERT INTO `sys_oper_log` VALUES (169, '用户管理', 2, 'org.iflytek.web.controller.admin.AdminUserController.resetStudentPassword()', 'PUT', 1, 'admin', '研发部门', '/admin/user/students/106/resetPwd', '127.0.0.1', '内网IP', '106 {} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-06 17:06:04', 246);
INSERT INTO `sys_oper_log` VALUES (170, '竞赛作品附件', 1, 'org.iflytek.web.controller.system.CompetitionWorkController.add()', 'POST', 1, '20250003', NULL, '/system/work', '127.0.0.1', '内网IP', '{\"fileName\":\"《专业导论》数据库部分作业1.docx\",\"filePath\":\"/profile/upload/2026/02/07/《专业导论》数据库部分作业1_20260207010705A001.docx\",\"fileSize\":518616,\"fileType\":\"docx\",\"params\":{},\"participationId\":23,\"workId\":1} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-06 17:10:57', 177);
INSERT INTO `sys_oper_log` VALUES (171, '竞赛作品附件', 1, 'org.iflytek.web.controller.system.CompetitionWorkController.add()', 'POST', 1, '20250003', NULL, '/system/work', '127.0.0.1', '内网IP', '{\"fileName\":\"AI驱动“行走思政课”实践全景.pptx.(1).p(1).pptx\",\"filePath\":\"/profile/upload/2026/02/07/AI驱动“行走思政课”实践全景.pptx.(1).p(1)_20260207010711A002.pptx\",\"fileSize\":6560203,\"fileType\":\"pptx\",\"params\":{},\"participationId\":23,\"workId\":2} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-06 17:11:04', 52);
INSERT INTO `sys_oper_log` VALUES (172, '竞赛作品附件', 1, 'org.iflytek.web.controller.system.CompetitionWorkController.add()', 'POST', 1, '20250003', NULL, '/system/work', '127.0.0.1', '内网IP', '{\"fileName\":\"C语言文件操作实践与拓展.pptx\",\"filePath\":\"/profile/upload/2026/02/07/C语言文件操作实践与拓展_20260207010711A003.pptx\",\"fileSize\":17125991,\"fileType\":\"pptx\",\"params\":{},\"participationId\":23,\"workId\":3} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-06 17:11:04', 46);
INSERT INTO `sys_oper_log` VALUES (173, '竞赛作品附件', 1, 'org.iflytek.web.controller.system.CompetitionWorkController.add()', 'POST', 1, '20250003', NULL, '/system/work', '127.0.0.1', '内网IP', '{\"fileName\":\"789.jpg\",\"filePath\":\"/profile/upload/2026/02/07/789_20260207010900A004.jpg\",\"fileSize\":309742,\"fileType\":\"jpg\",\"params\":{},\"participationId\":23,\"workId\":4} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-06 17:12:53', 66);
INSERT INTO `sys_oper_log` VALUES (174, '竞赛作品附件', 1, 'org.iflytek.web.controller.system.CompetitionWorkController.add()', 'POST', 1, '20250003', NULL, '/system/work', '127.0.0.1', '内网IP', '{\"fileName\":\"123 - 副本.jpg\",\"filePath\":\"/profile/upload/2026/02/07/123 - 副本_20260207010900A006.jpg\",\"fileSize\":72920,\"fileType\":\"jpg\",\"params\":{},\"participationId\":23,\"workId\":5} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-06 17:12:53', 63);
INSERT INTO `sys_oper_log` VALUES (175, '竞赛作品附件', 1, 'org.iflytek.web.controller.system.CompetitionWorkController.add()', 'POST', 1, '20250003', NULL, '/system/work', '127.0.0.1', '内网IP', '{\"fileName\":\"456 - 副本.jpg\",\"filePath\":\"/profile/upload/2026/02/07/456 - 副本_20260207010900A005.jpg\",\"fileSize\":248809,\"fileType\":\"jpg\",\"params\":{},\"participationId\":23,\"workId\":6} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-06 17:12:53', 75);
INSERT INTO `sys_oper_log` VALUES (176, '竞赛作品附件', 1, 'org.iflytek.web.controller.system.CompetitionWorkController.add()', 'POST', 1, '20250003', NULL, '/system/work', '127.0.0.1', '内网IP', '{\"fileName\":\"20250929_224228.mp4\",\"filePath\":\"/profile/upload/2026/02/07/20250929_224228_20260207010900A007.mp4\",\"fileSize\":3726419,\"fileType\":\"mp4\",\"params\":{},\"participationId\":23,\"workId\":7} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-06 17:12:53', 98);
INSERT INTO `sys_oper_log` VALUES (177, '竞赛作品附件', 1, 'org.iflytek.web.controller.system.CompetitionWorkController.add()', 'POST', 1, 'student', NULL, '/system/work', '127.0.0.1', '内网IP', '{\"fileName\":\"Snipaste_2025-11-14_10-57-08.png\",\"filePath\":\"/profile/upload/2026/02/24/Snipaste_2025-11-14_10-57-08_20260224134448A001.png\",\"fileSize\":86790,\"fileType\":\"png\",\"params\":{},\"participationId\":25,\"workId\":8} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-24 05:48:54', 66);
INSERT INTO `sys_oper_log` VALUES (178, '竞赛作品附件', 1, 'org.iflytek.web.controller.system.CompetitionWorkController.add()', 'POST', 1, 'student', NULL, '/system/work', '127.0.0.1', '内网IP', '{\"fileName\":\"Snipaste_2025-10-06_10-29-54.png\",\"filePath\":\"/profile/upload/2026/02/24/Snipaste_2025-10-06_10-29-54_20260224134615A002.png\",\"fileSize\":58166,\"fileType\":\"png\",\"params\":{},\"participationId\":25,\"workId\":9} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-24 05:50:21', 54);
INSERT INTO `sys_oper_log` VALUES (179, '竞赛作品附件', 1, 'org.iflytek.web.controller.system.CompetitionWorkController.add()', 'POST', 1, 'student', NULL, '/system/work', '127.0.0.1', '内网IP', '{\"fileName\":\"C语言文件操作实践与拓展.pptx\",\"filePath\":\"/profile/upload/2026/02/24/C语言文件操作实践与拓展_20260224134713A003.pptx\",\"fileSize\":17125991,\"fileType\":\"pptx\",\"params\":{},\"participationId\":25,\"workId\":10} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-24 05:51:20', 56);
INSERT INTO `sys_oper_log` VALUES (180, '竞赛作品附件', 1, 'org.iflytek.web.controller.system.CompetitionWorkController.add()', 'POST', 1, 'student', NULL, '/system/work', '127.0.0.1', '内网IP', '{\"fileName\":\"《专业导论》数据库部分作业1.docx\",\"filePath\":\"/profile/upload/2026/02/24/《专业导论》数据库部分作业1_20260224134718A004.docx\",\"fileSize\":518616,\"fileType\":\"docx\",\"params\":{},\"participationId\":25,\"workId\":11} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-24 05:51:24', 55);
INSERT INTO `sys_oper_log` VALUES (181, '个人信息', 2, 'org.iflytek.web.controller.system.SysProfileController.updateProfile()', 'PUT', 1, '20250004', NULL, '/system/user/profile', '127.0.0.1', '内网IP', '{\"admin\":false,\"className\":\"2502\",\"collegeName\":\"计算机学院\",\"email\":\"5588840568@qq.com\",\"majorName\":\"软件工程\",\"params\":{},\"phonenumber\":\"15965268525\",\"sex\":\"0\",\"studentName\":\"王芳\",\"studentNo\":\"20250004\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-02-25 16:23:15', 363);
INSERT INTO `sys_oper_log` VALUES (182, '竞赛作品附件', 1, 'org.iflytek.web.controller.system.CompetitionWorkController.add()', 'POST', 1, 'student', NULL, '/system/work', '127.0.0.1', '内网IP', '{\"fileName\":\"劳动教育计算表格（2024-2025-2学期）(1).xlsx\",\"filePath\":\"/profile/upload/2026/03/02/劳动教育计算表格（2024-2025-2学期）(1)_20260302125049A001.xlsx\",\"fileSize\":11975,\"fileType\":\"xlsx\",\"params\":{},\"participationId\":28,\"workId\":12} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-02 04:55:02', 148);
INSERT INTO `sys_oper_log` VALUES (183, '竞赛作品附件', 1, 'org.iflytek.web.controller.system.CompetitionWorkController.add()', 'POST', 1, 'student', NULL, '/system/work', '127.0.0.1', '内网IP', '{\"fileName\":\"近现代史纲要.pdf\",\"filePath\":\"/profile/upload/2026/03/02/近现代史纲要_20260302125049A002.pdf\",\"fileSize\":160175,\"fileType\":\"pdf\",\"params\":{},\"participationId\":28,\"workId\":13} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-02 04:55:02', 136);
INSERT INTO `sys_oper_log` VALUES (184, '竞赛作品附件', 1, 'org.iflytek.web.controller.system.CompetitionWorkController.add()', 'POST', 1, 'student', NULL, '/system/work', '127.0.0.1', '内网IP', '{\"fileName\":\"Snipaste_2025-10-06_10-29-54.png\",\"filePath\":\"/profile/upload/2026/03/02/Snipaste_2025-10-06_10-29-54_20260302125108A003.png\",\"fileSize\":58166,\"fileType\":\"png\",\"params\":{},\"participationId\":28,\"workId\":14} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-02 04:55:20', 148);
INSERT INTO `sys_oper_log` VALUES (185, '竞赛作品附件', 1, 'org.iflytek.web.controller.system.CompetitionWorkController.add()', 'POST', 1, 'student', NULL, '/system/work', '127.0.0.1', '内网IP', '{\"fileName\":\"Forza Horizon 4 2024_8_24 1_08_44.png\",\"filePath\":\"/profile/upload/2026/03/02/Forza Horizon 4 2024_8_24 1_08_44_20260302125847A004.png\",\"fileSize\":23188,\"fileType\":\"png\",\"params\":{},\"participationId\":28,\"workId\":15} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-02 05:02:59', 85);
INSERT INTO `sys_oper_log` VALUES (186, '竞赛作品附件', 1, 'org.iflytek.web.controller.system.CompetitionWorkController.add()', 'POST', 1, 'student', NULL, '/system/work', '127.0.0.1', '内网IP', '{\"fileName\":\"lcd9648液晶原理图.pdf\",\"filePath\":\"/profile/upload/2026/03/02/lcd9648液晶原理图_20260302130118A005.pdf\",\"fileSize\":62986,\"fileType\":\"pdf\",\"params\":{},\"participationId\":28,\"workId\":16} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-02 05:05:30', 86);
INSERT INTO `sys_oper_log` VALUES (187, '用户头像', 2, 'org.iflytek.web.controller.system.SysProfileController.avatar()', 'POST', 1, '20250004', NULL, '/system/user/profile/avatar', '127.0.0.1', '内网IP', '', '{\"msg\":\"操作成功\",\"imgUrl\":\"/profile/avatar/2026/03/02/8bdd7f4277414f7189be6d6cbc063884.png\",\"code\":200}', 0, NULL, '2026-03-02 13:33:29', 357);
INSERT INTO `sys_oper_log` VALUES (188, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"competitionId\":6,\"competitionName\":\"国创赛\",\"competitionType\":\"算法与程序设计类\",\"createTime\":\"2026-02-05 22:00:00\",\"description\":\"面向高校大学生的计算机类赛事，包含程序设计、人工智能等多个赛道，提升计算机专业核心素养和创新实践能力，证书升学求职认可度高\",\"registerEndTime\":\"2026-08-31 00:00:00\",\"registerStartTime\":\"2026-08-01 00:00:00\",\"updateTime\":\"2026-02-05 22:00:00\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-02 14:51:50', 312);
INSERT INTO `sys_oper_log` VALUES (189, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"competitionId\":6,\"competitionName\":\"中国高校计算机大赛\",\"competitionType\":\"算法与程序设计类\",\"createTime\":\"2026-02-05 22:00:00\",\"description\":\"面向高校大学生的计算机类赛事，包含程序设计、人工智能等多个赛道，提升计算机专业核心素养和创新实践能力，证书升学求职认可度高\",\"registerEndTime\":\"2026-08-31 00:00:00\",\"registerStartTime\":\"2026-08-01 00:00:00\",\"updateTime\":\"2026-03-02 14:51:50\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-02 15:01:13', 247);
INSERT INTO `sys_oper_log` VALUES (190, '竞赛管理', 1, 'org.iflytek.web.controller.admin.AdminCompetitionController.add()', 'POST', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"competitionId\":60,\"competitionName\":\"国创赛\",\"competitionType\":\"算法与程序设计类\",\"description\":\"国创赛是面向全国高校学生的综合性科技创新竞赛\",\"registerEndTime\":\"2026-04-10 00:00:00\",\"registerStartTime\":\"2026-03-10 00:00:00\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-02 15:03:05', 234);
INSERT INTO `sys_oper_log` VALUES (191, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"competitionId\":60,\"competitionName\":\"国创赛\",\"competitionType\":\"算法与程序设计类\",\"createTime\":\"2026-03-02 15:03:05\",\"description\":\"国创赛是面向全国高校学生的综合性科技创新竞赛\",\"registerEndTime\":\"2026-04-10 00:00:00\",\"registerStartTime\":\"2026-03-01 00:00:00\",\"updateTime\":\"2026-03-02 15:03:05\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-02 15:08:40', 211);
INSERT INTO `sys_oper_log` VALUES (192, '用户头像', 2, 'org.iflytek.web.controller.system.SysProfileController.avatar()', 'POST', 1, '20250004', NULL, '/system/user/profile/avatar', '127.0.0.1', '内网IP', '', '{\"msg\":\"操作成功\",\"imgUrl\":\"/profile/avatar/2026/03/02/ca1a5f7522bb493b84753f64636d48ff.png\",\"code\":200}', 0, NULL, '2026-03-02 15:55:54', 360);
INSERT INTO `sys_oper_log` VALUES (193, '用户头像', 2, 'org.iflytek.web.controller.system.SysProfileController.avatar()', 'POST', 1, '20250004', NULL, '/system/user/profile/avatar', '127.0.0.1', '内网IP', '', '{\"msg\":\"操作成功\",\"imgUrl\":\"/profile/avatar/2026/03/03/dbb8861b85f642679b5ea5fc1fef5684.png\",\"code\":200}', 0, NULL, '2026-03-02 16:35:37', 707);
INSERT INTO `sys_oper_log` VALUES (194, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"competitionId\":60,\"competitionName\":\"国创赛\",\"competitionType\":\"算法与程序设计类\",\"createTime\":\"2026-03-02 15:03:05\",\"description\":\"国创赛是面向全国高校学生的综合性科技创新竞赛\",\"registerEndTime\":\"2026-04-10 00:00:00\",\"registerStartTime\":\"2026-03-01 00:00:00\",\"updateTime\":\"2026-03-02 15:08:40\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-03 03:47:26', 279);
INSERT INTO `sys_oper_log` VALUES (195, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"competitionId\":60,\"competitionLink\":\"https://youth.haut.edu.cn/info/1034/59478.htm\",\"competitionName\":\"国创赛\",\"competitionType\":\"算法与程序设计类\",\"createTime\":\"2026-03-02 15:03:05\",\"description\":\"国创赛是面向全国高校学生的综合性科技创新竞赛\",\"registerEndTime\":\"2026-04-10 00:00:00\",\"registerStartTime\":\"2026-03-01 00:00:00\",\"updateTime\":\"2026-03-02 15:08:40\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-03 04:26:44', 310);
INSERT INTO `sys_oper_log` VALUES (196, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"competitionId\":60,\"competitionLink\":\"https://youth.haut.edu.cn/info/1034/59478.htm\",\"competitionName\":\"国创赛\",\"competitionType\":\"算法与程序设计类\",\"createTime\":\"2026-03-02 15:03:05\",\"description\":\"国创赛是面向全国高校学生的综合性科技创新竞赛\",\"registerEndTime\":\"2026-04-10 00:00:00\",\"registerStartTime\":\"2026-03-01 00:00:00\",\"updateTime\":\"2026-03-03 04:26:43\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-03 04:33:12', 286);
INSERT INTO `sys_oper_log` VALUES (197, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"competitionId\":60,\"competitionLink\":\"https://youth.haut.edu.cn/info/1034/59478.htm\",\"competitionName\":\"国创赛\",\"competitionType\":\"算法与程序设计类\",\"createTime\":\"2026-03-02 15:03:05\",\"description\":\"国创赛是面向全国高校学生的综合性科技创新竞赛\",\"registerEndTime\":\"2026-04-10 00:00:00\",\"registerStartTime\":\"2026-03-01 00:00:00\",\"updateTime\":\"2026-03-03 04:26:43\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-03 04:33:16', 224);
INSERT INTO `sys_oper_log` VALUES (198, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"competitionId\":29,\"competitionLink\":\"https://youth.haut.edu.cn/info/1034/59478.htm\",\"competitionName\":\"睿抗机器人开发者大赛\",\"competitionType\":\"工程设计与开发类\",\"createTime\":\"2026-02-05 22:00:00\",\"description\":\"涵盖大数据赛道、工程竞技赛道，聚焦四足机器人、具身智能、工业数字孪生等技术，适合不同方向学生发展\",\"registerEndTime\":\"2026-07-31 00:00:00\",\"registerStartTime\":\"2026-02-01 00:00:00\",\"updateTime\":\"2026-02-05 22:00:00\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-03 04:50:07', 189);
INSERT INTO `sys_oper_log` VALUES (199, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"competitionId\":29,\"competitionLink\":\"https://www.baidu.com/?tn=68018901_16_pg\",\"competitionName\":\"睿抗机器人开发者大赛\",\"competitionType\":\"工程设计与开发类\",\"createTime\":\"2026-02-05 22:00:00\",\"description\":\"涵盖大数据赛道、工程竞技赛道，聚焦四足机器人、具身智能、工业数字孪生等技术，适合不同方向学生发展\",\"registerEndTime\":\"2026-07-31 00:00:00\",\"registerStartTime\":\"2026-02-01 00:00:00\",\"updateTime\":\"2026-03-03 04:50:07\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-03 05:02:44', 190);
INSERT INTO `sys_oper_log` VALUES (200, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"competitionId\":60,\"competitionLink\":\"https://youth.haut.edu.cn/info/1034/59478.htm\",\"competitionName\":\"国创赛\",\"competitionType\":\"算法与程序设计类\",\"createTime\":\"2026-03-02 15:03:05\",\"description\":\"各学院（书院）：\\n\\n      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-03 05:19:00', 223);
INSERT INTO `sys_oper_log` VALUES (201, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"competitionId\":60,\"competitionLink\":\"https://youth.haut.edu.cn/info/1034/59478.htm\",\"competitionName\":\"国创赛\",\"competitionType\":\"算法与程序设计类\",\"createTime\":\"2026-03-02 15:03:05\",\"description\":\"为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。\",\"registerEndTime\":\"2026-04-10 00:00:00\",\"registerStartTime\":\"2026-03-01 00:00:00\",\"updateTime\":\"2026-03-03 05:19:00\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-03 05:21:24', 197);
INSERT INTO `sys_oper_log` VALUES (202, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"competitionId\":60,\"competitionLink\":\"https://youth.haut.edu.cn/info/1034/59478.htm\",\"competitionName\":\"国创赛\",\"competitionType\":\"算法与程序设计类\",\"createTime\":\"2026-03-02 15:03:05\",\"description\":\"为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。\",\"registerEndTime\":\"2026-04-10 00:00:00\",\"registerStartTime\":\"2026-03-01 00:00:00\",\"updateTime\":\"2026-03-03 05:21:23\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-03 09:38:04', 331);
INSERT INTO `sys_oper_log` VALUES (203, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"请大家积极参与\",\"competitionId\":60,\"competitionLink\":\"https://youth.haut.edu.cn/info/1034/59478.htm\",\"competitionName\":\"国创赛\",\"competitionType\":\"算法与程序设计类\",\"createTime\":\"2026-03-02 15:03:05\",\"description\":\"为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。\",\"registerEndTime\":\"2026-04-10 00:00:00\",\"registerStartTime\":\"2026-03-01 00:00:00\",\"updateTime\":\"2026-03-03 05:21:23\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-03 11:38:16', 364);
INSERT INTO `sys_oper_log` VALUES (204, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"请大家积极参与\",\"competitionId\":60,\"competitionLink\":\"https://youth.haut.edu.cn/info/1034/59478.htm\",\"competitionName\":\"国创赛\",\"competitionType\":\"算法与程序设计类\",\"createTime\":\"2026-03-02 15:03:05\",\"description\":\"为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。\",\"registerEndTime\":\"2026-04-10 00:00:00\",\"registerStartTime\":\"2026-03-01 00:00:00\",\"updateTime\":\"2026-03-03 11:38:16\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-03 11:40:35', 210);
INSERT INTO `sys_oper_log` VALUES (205, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"请大家积极参与\",\"competitionId\":60,\"competitionLink\":\"https://youth.haut.edu.cn/info/1034/59478.htm\",\"competitionName\":\"国创赛\",\"competitionType\":\"算法与程序设计类\",\"createTime\":\"2026-03-02 15:03:05\",\"description\":\"为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。\",\"registerEndTime\":\"2026-04-10 00:00:00\",\"registerStartTime\":\"2026-03-01 00:00:00\",\"updateTime\":\"2026-03-03 11:38:16\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-03 11:42:46', 274);
INSERT INTO `sys_oper_log` VALUES (206, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"人工智能与大数据学院\",\"competitionId\":29,\"competitionLink\":\"https://www.baidu.com/?tn=68018901_16_pg\",\"competitionName\":\"睿抗机器人开发者大赛\",\"competitionType\":\"工程设计与开发类\",\"createTime\":\"2026-02-05 22:00:00\",\"description\":\"涵盖大数据赛道、工程竞技赛道，聚焦四足机器人、具身智能、工业数字孪生等技术，适合不同方向学生发展\",\"registerEndTime\":\"2026-07-31 00:00:00\",\"registerStartTime\":\"2026-02-01 00:00:00\",\"updateTime\":\"2026-03-03 05:02:44\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-03 11:44:06', 201);
INSERT INTO `sys_oper_log` VALUES (207, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"请大家积极参与\",\"competitionId\":60,\"competitionLink\":\"https://youth.haut.edu.cn/info/1034/59478.htm\",\"competitionName\":\"国创赛\",\"competitionType\":\"算法与程序设计类\",\"createTime\":\"2026-03-02 15:03:05\",\"description\":\"为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。\",\"registerEndTime\":\"2026-04-10 00:00:00\",\"registerStartTime\":\"2026-03-01 00:00:00\",\"updateTime\":\"2026-03-03 11:38:16\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-03 11:45:45', 206);
INSERT INTO `sys_oper_log` VALUES (208, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"请大家积极参与\",\"competitionId\":60,\"competitionLink\":\"https://youth.haut.edu.cn/info/1034/59478.htm\",\"competitionName\":\"国创赛\",\"competitionType\":\"算法与程序设计类\",\"createTime\":\"2026-03-02 15:03:05\",\"description\":\"为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。\",\"registerEndTime\":\"2026-04-10 00:00:00\",\"registerStartTime\":\"2026-03-01 00:00:00\",\"updateTime\":\"2026-03-03 11:38:16\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-03 11:49:54', 216);
INSERT INTO `sys_oper_log` VALUES (209, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"请大家积极参与\",\"competitionId\":60,\"competitionLink\":\"https://youth.haut.edu.cn/info/1034/59478.htm\",\"competitionName\":\"国创赛\",\"competitionType\":\"算法与程序设计类\",\"createTime\":\"2026-03-02 15:03:05\",\"description\":\"为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。\",\"registerEndTime\":\"2026-04-10 00:00:00\",\"registerStartTime\":\"2026-03-01 00:00:00\",\"updateTime\":\"2026-03-03 11:38:16\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-03 11:57:12', 193);
INSERT INTO `sys_oper_log` VALUES (210, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"请大家积极参与\",\"competitionId\":60,\"competitionLink\":\"https://youth.haut.edu.cn/info/1034/59478.htm\",\"competitionName\":\"国创赛\",\"competitionType\":\"算法与程序设计类\",\"createTime\":\"2026-03-02 15:03:05\",\"description\":\"为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。\",\"registerEndTime\":\"2026-04-10 00:00:00\",\"registerStartTime\":\"2026-03-01 00:00:00\",\"updateTime\":\"2026-03-03 11:38:16\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-03 12:04:05', 482);
INSERT INTO `sys_oper_log` VALUES (211, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"请大家积极参与\",\"competitionId\":60,\"competitionLink\":\"https://youth.haut.edu.cn/info/1034/59478.htm\",\"competitionName\":\"国创赛\",\"competitionType\":\"算法与程序设计类\",\"createTime\":\"2026-03-02 15:03:05\",\"description\":\"为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。\",\"registerEndTime\":\"2026-04-10 00:00:00\",\"registerStartTime\":\"2026-03-01 00:00:00\",\"updateTime\":\"2026-03-03 11:38:16\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-03 12:12:16', 203);
INSERT INTO `sys_oper_log` VALUES (212, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"请大家积极参与\",\"competitionId\":60,\"competitionLink\":\"https://youth.haut.edu.cn/info/1034/59478.htm\",\"competitionName\":\"国创赛\",\"competitionType\":\"算法与程序设计类\",\"createTime\":\"2026-03-02 15:03:05\",\"description\":\"为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。\",\"registerEndTime\":\"2026-04-10 00:00:00\",\"registerStartTime\":\"2026-03-01 00:00:00\",\"updateTime\":\"2026-03-03 11:38:16\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-03 12:12:25', 199);
INSERT INTO `sys_oper_log` VALUES (213, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"请大家积极参与\",\"competitionId\":60,\"competitionLink\":\"https://youth.haut.edu.cn/info/1034/59478.htm\",\"competitionName\":\"国创赛\",\"competitionType\":\"算法与程序设计类\",\"createTime\":\"2026-03-02 15:03:05\",\"description\":\"为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。\",\"registerEndTime\":\"2026-04-10 00:00:00\",\"registerStartTime\":\"2026-03-01 00:00:00\",\"updateTime\":\"2026-03-03 11:38:16\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-03 12:20:25', 219);
INSERT INTO `sys_oper_log` VALUES (214, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"请大家积极参与\",\"competitionId\":60,\"competitionLink\":\"https://youth.haut.edu.cn/info/1034/59478.htm\",\"competitionName\":\"国创赛\",\"competitionType\":\"算法与程序设计类\",\"createTime\":\"2026-03-02 15:03:05\",\"description\":\"为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。\",\"registerEndTime\":\"2026-04-10 00:00:00\",\"registerStartTime\":\"2026-03-01 00:00:00\",\"updateTime\":\"2026-03-03 11:38:16\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-03 12:20:51', 167);
INSERT INTO `sys_oper_log` VALUES (215, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"请大家积极参与\",\"competitionId\":60,\"competitionLink\":\"https://youth.haut.edu.cn/info/1034/59478.htm\",\"competitionName\":\"国创赛\",\"competitionType\":\"算法与程序设计类\",\"createTime\":\"2026-03-02 15:03:05\",\"description\":\"为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。\",\"registerEndTime\":\"2026-04-10 00:00:00\",\"registerStartTime\":\"2026-03-01 00:00:00\",\"updateTime\":\"2026-03-03 11:38:16\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-03 12:24:20', 244);
INSERT INTO `sys_oper_log` VALUES (216, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"请大家积极参与\",\"competitionId\":60,\"competitionLink\":\"https://youth.haut.edu.cn/info/1034/59478.htm\",\"competitionName\":\"国创赛\",\"competitionType\":\"算法与程序设计类\",\"createTime\":\"2026-03-02 15:03:05\",\"description\":\"为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。\",\"registerEndTime\":\"2026-04-10 00:00:00\",\"registerStartTime\":\"2026-03-01 00:00:00\",\"updateTime\":\"2026-03-03 11:38:16\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-03 12:24:27', 175);
INSERT INTO `sys_oper_log` VALUES (217, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"请大家积极参与\",\"competitionId\":60,\"competitionLink\":\"https://youth.haut.edu.cn/info/1034/59478.htm\",\"competitionName\":\"国创赛\",\"competitionType\":\"算法与程序设计类\",\"createTime\":\"2026-03-02 15:03:05\",\"description\":\"为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。\",\"registerEndTime\":\"2026-04-10 00:00:00\",\"registerStartTime\":\"2026-03-01 00:00:00\",\"updateTime\":\"2026-03-03 11:38:16\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-03 12:27:58', 222);
INSERT INTO `sys_oper_log` VALUES (218, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"请大家积极参与\",\"bannerImage\":\"http://localhost:8080/profile/upload/2026/03/03/Snipaste_2026-03-03_19-35-11_20260303203134A009.png\",\"competitionId\":60,\"competitionLink\":\"https://youth.haut.edu.cn/info/1034/59478.htm\",\"competitionName\":\"国创赛\",\"competitionType\":\"算法与程序设计类\",\"createTime\":\"2026-03-02 15:03:05\",\"description\":\"为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。\",\"registerEndTime\":\"2026-04-10 00:00:00\",\"registerStartTime\":\"2026-03-01 00:00:00\",\"updateTime\":\"2026-03-03 11:38:16\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-03 12:31:35', 207);
INSERT INTO `sys_oper_log` VALUES (219, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"请大家积极参与\",\"bannerImage\":\"http://localhost:8080/profile/upload/2026/03/03/Snipaste_2026-03-03_19-35-11_20260303203134A009.png\",\"competitionId\":60,\"competitionLink\":\"https://youth.haut.edu.cn/info/1034/59478.htm\",\"competitionName\":\"国创赛\",\"competitionType\":\"算法与程序设计类\",\"createTime\":\"2026-03-02 15:03:05\",\"description\":\"为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。\",\"registerEndTime\":\"2026-04-10 00:00:00\",\"registerStartTime\":\"2026-03-01 00:00:00\",\"updateTime\":\"2026-03-03 12:31:35\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-03 12:31:38', 204);
INSERT INTO `sys_oper_log` VALUES (220, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"人工智能与大数据学院\",\"bannerImage\":\"http://localhost:8080/profile/upload/2026/03/03/屏幕截图 2026-02-23 083856_20260303203210A011.png\",\"competitionId\":29,\"competitionLink\":\"https://www.baidu.com/?tn=68018901_16_pg\",\"competitionName\":\"睿抗机器人开发者大赛\",\"competitionType\":\"工程设计与开发类\",\"createTime\":\"2026-02-05 22:00:00\",\"description\":\"涵盖大数据赛道、工程竞技赛道，聚焦四足机器人、具身智能、工业数字孪生等技术，适合不同方向学生发展\",\"registerEndTime\":\"2026-07-31 00:00:00\",\"registerStartTime\":\"2026-02-01 00:00:00\",\"updateTime\":\"2026-03-03 11:44:06\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-03 12:32:12', 167);
INSERT INTO `sys_oper_log` VALUES (221, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"人工智能与大数据学院\",\"bannerImage\":\"http://localhost:8080/profile/upload/2026/03/03/屏幕截图 2026-02-23 083856_20260303203210A011.png\",\"competitionId\":29,\"competitionLink\":\"https://www.baidu.com/?tn=68018901_16_pg\",\"competitionName\":\"睿抗机器人开发者大赛\",\"competitionType\":\"工程设计与开发类\",\"createTime\":\"2026-02-05 22:00:00\",\"description\":\"涵盖大数据赛道、工程竞技赛道，聚焦四足机器人、具身智能、工业数字孪生等技术，适合不同方向学生发展\",\"registerEndTime\":\"2026-07-31 00:00:00\",\"registerStartTime\":\"2026-02-01 00:00:00\",\"updateTime\":\"2026-03-03 12:32:12\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-03 12:32:18', 196);
INSERT INTO `sys_oper_log` VALUES (222, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"请大家积极参与\",\"bannerImage\":\"http://localhost:8080/profile/upload/2026/03/03/Snipaste_2026-03-03_19-35-11_20260303203134A009.png\",\"competitionId\":60,\"competitionLink\":\"https://youth.haut.edu.cn/info/1034/59478.htm\",\"competitionName\":\"国创赛\",\"competitionType\":\"算法与程序设计类\",\"createTime\":\"2026-03-02 15:03:05\",\"description\":\"为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。\",\"registerEndTime\":\"2026-04-10 00:00:00\",\"registerStartTime\":\"2026-03-01 00:00:00\",\"updateTime\":\"2026-03-03 12:31:35\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-03 12:32:34', 201);
INSERT INTO `sys_oper_log` VALUES (223, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"各学院（书院）：\\n\\n      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年1', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-03 13:17:15', 211);
INSERT INTO `sys_oper_log` VALUES (224, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"各学院（书院）：\\n\\n      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年1', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-03 14:28:16', 295);
INSERT INTO `sys_oper_log` VALUES (225, '竞赛作品附件', 1, 'org.iflytek.web.controller.system.CompetitionWorkController.add()', 'POST', 1, 'student', NULL, '/system/work', '127.0.0.1', '内网IP', '{\"fileName\":\"《专业导论》数据库部分作业1.docx\",\"filePath\":\"/profile/upload/2026/03/03/《专业导论》数据库部分作业1_20260303233559A006.docx\",\"fileSize\":518616,\"fileType\":\"docx\",\"params\":{},\"participationId\":31,\"workId\":17} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-03 15:40:12', 87);
INSERT INTO `sys_oper_log` VALUES (226, '竞赛作品附件', 1, 'org.iflytek.web.controller.system.CompetitionWorkController.add()', 'POST', 1, 'student', NULL, '/system/work', '127.0.0.1', '内网IP', '{\"fileName\":\"123.jpg\",\"filePath\":\"/profile/upload/2026/03/03/123_20260303233612A007.jpg\",\"fileSize\":72920,\"fileType\":\"jpg\",\"params\":{},\"participationId\":31,\"workId\":18} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-03 15:40:26', 345);
INSERT INTO `sys_oper_log` VALUES (227, '竞赛作品附件', 1, 'org.iflytek.web.controller.system.CompetitionWorkController.add()', 'POST', 1, 'student', NULL, '/system/work', '127.0.0.1', '内网IP', '{\"fileName\":\"软件工程专业生涯规划报告.pptx\",\"filePath\":\"/profile/upload/2026/03/03/软件工程专业生涯规划报告_20260303233648A008.pptx\",\"fileSize\":1944489,\"fileType\":\"pptx\",\"params\":{},\"participationId\":31,\"workId\":19} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-03 15:41:01', 372);
INSERT INTO `sys_oper_log` VALUES (228, '竞赛作品附件', 1, 'org.iflytek.web.controller.system.CompetitionWorkController.add()', 'POST', 1, 'student', NULL, '/system/work', '127.0.0.1', '内网IP', '{\"fileName\":\"职业规划.pdf\",\"filePath\":\"/profile/upload/2026/03/03/职业规划_20260303233654A009.pdf\",\"fileSize\":205431,\"fileType\":\"pdf\",\"params\":{},\"participationId\":31,\"workId\":20} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-03 15:41:08', 88);
INSERT INTO `sys_oper_log` VALUES (229, '权限管理', 1, 'org.iflytek.web.controller.admin.AdminPermissionController.batchGrantPermission()', 'POST', 1, 'admin', '研发部门', '/admin/permission/grant', '127.0.0.1', '内网IP', '{\"competitionId\":47,\"teacherIds\":[104]} ', '{\"msg\":\"操作成功\",\"code\":200,\"data\":1}', 0, NULL, '2026-03-03 15:42:36', 342);
INSERT INTO `sys_oper_log` VALUES (230, '用户头像', 2, 'org.iflytek.web.controller.system.SysProfileController.avatar()', 'POST', 1, '20250003', NULL, '/system/user/profile/avatar', '127.0.0.1', '内网IP', '', '{\"msg\":\"操作成功\",\"imgUrl\":\"/profile/avatar/2026/03/04/8068f19903c24435b50610347407111c.jpg\",\"code\":200}', 0, NULL, '2026-03-04 04:33:28', 458);
INSERT INTO `sys_oper_log` VALUES (231, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"各学院（书院）：\\n\\n      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年1', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-04 10:02:14', 323);
INSERT INTO `sys_oper_log` VALUES (232, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"各学院（书院）：\\n\\n      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年1', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-04 12:36:36', 358);
INSERT INTO `sys_oper_log` VALUES (233, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"人工智能与大数据学院\",\"bannerImage\":\"http://localhost:8080/profile/upload/2026/03/03/屏幕截图 2026-02-23 083856_20260303203210A011.png\",\"competitionId\":29,\"competitionLink\":\"https://www.baidu.com/?tn=68018901_16_pg\",\"competitionName\":\"睿抗机器人开发者大赛\",\"competitionType\":\"工程设计与开发类\",\"createTime\":\"2026-02-05 22:00:00\",\"description\":\"涵盖大数据赛道、工程竞技赛道，聚焦四足机器人、具身智能、工业数字孪生等技术，适合不同方向学生发展\",\"registerEndTime\":\"2026-07-31 00:00:00\",\"registerStartTime\":\"2026-02-01 00:00:00\",\"updateTime\":\"2026-03-03 12:32:12\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-04 12:37:05', 494);
INSERT INTO `sys_oper_log` VALUES (234, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"competitionId\":21,\"competitionName\":\"中国高校智能机器人创意大赛\",\"competitionType\":\"工程设计与开发类\",\"createTime\":\"2026-02-05 22:00:00\",\"description\":\"聚焦智能机器人创意设计与研发，鼓励发挥想象力和创新力，设计具有实用价值或创意性的机器人作品，培养创新设计能力\",\"registerEndTime\":\"2026-05-31 00:00:00\",\"registerStartTime\":\"2026-03-01 00:00:00\",\"updateTime\":\"2026-02-05 22:00:00\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-04 12:37:27', 283);
INSERT INTO `sys_oper_log` VALUES (235, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'admin', '研发部门', '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"各学院（书院）：\\n\\n      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年1', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-04 14:15:37', 324);
INSERT INTO `sys_oper_log` VALUES (236, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'admin', '研发部门', '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"各学院（书院）：\\n\\n      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年1', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-05 05:14:47', 554);
INSERT INTO `sys_oper_log` VALUES (237, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'admin', '研发部门', '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"人工智能与大数据学院\",\"bannerImage\":\"http://localhost:8080/profile/upload/2026/03/03/屏幕截图 2026-02-23 083856_20260303203210A011.png\",\"competitionId\":29,\"competitionLink\":\"https://www.baidu.com/?tn=68018901_16_pg\",\"competitionName\":\"睿抗机器人开发者大赛\",\"competitionType\":\"工程设计与开发类\",\"createTime\":\"2026-02-05 22:00:00\",\"description\":\"涵盖大数据赛道、工程竞技赛道，聚焦四足机器人、具身智能、工业数字孪生等技术，适合不同方向学生发展\",\"registerEndTime\":\"2026-07-31 00:00:00\",\"registerStartTime\":\"2026-02-01 00:00:00\",\"updateTime\":\"2026-03-03 12:32:12\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-05 05:15:01', 456);
INSERT INTO `sys_oper_log` VALUES (238, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'admin', '研发部门', '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"各学院（书院）：\\n\\n      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年1', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-05 05:32:49', 475);
INSERT INTO `sys_oper_log` VALUES (239, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-06 06:04:03', 301);
INSERT INTO `sys_oper_log` VALUES (240, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-06 06:04:07', 166);
INSERT INTO `sys_oper_log` VALUES (241, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-09 10:13:44', 1100);
INSERT INTO `sys_oper_log` VALUES (242, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-10 07:08:05', 307);
INSERT INTO `sys_oper_log` VALUES (243, '权限管理', 1, 'org.iflytek.web.controller.admin.AdminPermissionController.batchGrantPermission()', 'POST', 1, 'admin', '研发部门', '/admin/permission/grant', '127.0.0.1', '内网IP', '{\"competitionId\":60,\"teacherIds\":[104]} ', '{\"msg\":\"操作成功\",\"code\":200,\"data\":1}', 0, NULL, '2026-03-10 08:50:29', 605);
INSERT INTO `sys_oper_log` VALUES (244, '用户头像', 2, 'org.iflytek.web.controller.system.SysProfileController.avatar()', 'POST', 1, '20250003', NULL, '/system/user/profile/avatar', '127.0.0.1', '内网IP', '', '{\"msg\":\"操作成功\",\"imgUrl\":\"/profile/avatar/2026/03/10/bb94864a50bd4fe5bd6c8009f2ff7cfa.jpg\",\"code\":200}', 0, NULL, '2026-03-10 11:40:52', 516);
INSERT INTO `sys_oper_log` VALUES (245, '用户头像', 2, 'org.iflytek.web.controller.system.SysProfileController.avatar()', 'POST', 1, '20250003', NULL, '/system/user/profile/avatar', '127.0.0.1', '内网IP', '', '{\"msg\":\"操作成功\",\"imgUrl\":\"/profile/avatar/2026/03/10/1a34e43f3f2f49f18dafcf70430af48e.jpg\",\"code\":200}', 0, NULL, '2026-03-10 15:54:39', 468);
INSERT INTO `sys_oper_log` VALUES (246, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '106.33.242.84', 'XX XX', '{\"competitionId\":60,\"competitionName\":\"国创赛\",\"competitionType\":\"算法与程序设计类\",\"createTime\":\"2026-03-02 07:03:05\",\"description\":\"学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。\",\"registerEndTime\":\"2026-04-09 16:00:00\",\"registerStartTime\":\"2026-02-28 16:00:00\",\"updateTime\":\"2026-03-05 22:04:03\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-11 02:19:43', 314);
INSERT INTO `sys_oper_log` VALUES (247, '菜单管理', 1, 'org.iflytek.web.controller.system.SysMenuController.add()', 'POST', 1, 'admin', '研发部门', '/system/menu', '106.33.242.84', 'XX XX', '{\"children\":[],\"icon\":\"build\",\"isCache\":\"0\",\"isFrame\":\"1\",\"menuName\":\"竞赛管理\",\"menuType\":\"M\",\"orderNum\":2,\"params\":{},\"parentId\":0,\"path\":\"/competition\",\"status\":\"0\",\"visible\":\"0\"} ', '{\"msg\":\"新增菜单\'竞赛管理\'失败，菜单名称已存在\",\"code\":500}', 0, NULL, '2026-03-11 03:12:15', 81);
INSERT INTO `sys_oper_log` VALUES (248, '菜单管理', 1, 'org.iflytek.web.controller.system.SysMenuController.add()', 'POST', 1, 'admin', '研发部门', '/system/menu', '106.33.242.84', 'XX XX', '{\"children\":[],\"icon\":\"build\",\"isCache\":\"0\",\"isFrame\":\"1\",\"menuName\":\"竞赛管理\",\"menuType\":\"M\",\"orderNum\":2,\"params\":{},\"parentId\":0,\"path\":\"/competition\",\"status\":\"0\",\"visible\":\"0\"} ', '{\"msg\":\"新增菜单\'竞赛管理\'失败，菜单名称已存在\",\"code\":500}', 0, NULL, '2026-03-11 03:12:20', 39);
INSERT INTO `sys_oper_log` VALUES (249, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-11 03:19:30', 295);
INSERT INTO `sys_oper_log` VALUES (250, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-11 04:36:11', 819);
INSERT INTO `sys_oper_log` VALUES (251, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"bannerImage\":\"http://tbdfy6a2v.hn-bkt.clouddn.com/c3aa8a16e11341c69f111d40f396ba53.png?e=1773224531&token=FRu7SKb01CWzWI4eq-Q98qks1Mh4MQHiqwPditoB:ZjVnjmSjHks_vI7rErkKn9Ej7G0=\",\"competitionId\":45,\"competitionName\":\"LeetCode周赛\",\"competitionType\":\"算法与程序设计类\",\"createTime\":\"2026-02-05 22:00:00\",\"description\":\"每周定期举办的个人算法竞赛，试题库与国际同步，是日常算法能力训练和求职备战的核心平台\",\"registerEndTime\":\"2026-12-31 00:00:00\",\"registerStartTime\":\"2026-01-01 00:00:00\",\"teamCount\":0,\"updateTime\":\"2026-02-05 22:00:00\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-11 09:23:31', 380);
INSERT INTO `sys_oper_log` VALUES (252, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-11 09:31:18', 285);
INSERT INTO `sys_oper_log` VALUES (253, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sys admin', NULL, '/admin/competition', '171.10.80.56', 'XX XX', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-11 13:41:01', 50);
INSERT INTO `sys_oper_log` VALUES (254, '用户管理', 1, 'org.iflytek.web.controller.system.SysUserController.add()', 'POST', 1, 'admin', '研发部门', '/system/user', '127.0.0.1', '内网IP', '{\"admin\":false,\"nickName\":\"wwwang\",\"params\":{},\"postIds\":[],\"roleIds\":[100],\"status\":\"0\",\"userName\":\"wwwang\"} ', '{\"msg\":\"新增用户\'wwwang\'失败，登录账号已存在\",\"code\":500}', 0, NULL, '2026-03-11 13:58:31', 214);
INSERT INTO `sys_oper_log` VALUES (255, '个人信息', 2, 'org.iflytek.web.controller.system.SysProfileController.updateProfile()', 'PUT', 1, 'mzq', NULL, '/system/user/profile', '127.0.0.1', '内网IP', '{\"admin\":false,\"className\":\"2407\",\"collegeName\":\"人工智能学院\",\"email\":\"1111@126.com\",\"majorName\":\"软件工程\",\"params\":{},\"phonenumber\":\"18762212134\",\"sex\":\"0\",\"studentName\":\"mzq\",\"studentNo\":\"mzq\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-11 15:36:00', 148);
INSERT INTO `sys_oper_log` VALUES (256, '个人信息', 2, 'org.iflytek.web.controller.system.SysProfileController.updateProfile()', 'PUT', 1, '蒋真娇', NULL, '/system/user/profile', '127.0.0.1', '内网IP', '{\"admin\":false,\"className\":\"2406\",\"collegeName\":\"人工智能学院\",\"email\":\"1529408479@qq.com\",\"majorName\":\"人工智能\",\"params\":{},\"phonenumber\":\"19283970270\",\"sex\":\"0\",\"studentName\":\"蒋真娇\",\"studentNo\":\"蒋真娇\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-12 12:38:45', 464);
INSERT INTO `sys_oper_log` VALUES (257, '个人信息', 2, 'org.iflytek.web.controller.system.SysProfileController.updateProfile()', 'PUT', 1, '241210200624', NULL, '/system/user/profile', '127.0.0.1', '内网IP', '{\"admin\":false,\"className\":\"2406\",\"collegeName\":\"人工智能学院\",\"email\":\"1529408479@qq.com\",\"majorName\":\"人工智能\",\"params\":{},\"phonenumber\":\"19283970270\",\"sex\":\"0\",\"studentName\":\"用户06671065\",\"studentNo\":\"241210200624\"} ', '{\"msg\":\"修改用户\'241210200624\'失败，手机号码已存在\",\"code\":500}', 0, NULL, '2026-03-12 12:48:49', 84);
INSERT INTO `sys_oper_log` VALUES (258, '个人信息', 2, 'org.iflytek.web.controller.system.SysProfileController.updateProfile()', 'PUT', 1, '241210200624', NULL, '/system/user/profile', '127.0.0.1', '内网IP', '{\"admin\":false,\"className\":\"2406\",\"collegeName\":\"人工智能学院\",\"email\":\"1529408479@qq.com\",\"majorName\":\"人工智能\",\"params\":{},\"phonenumber\":\"19283970270\",\"sex\":\"0\",\"studentName\":\"用户06671065\",\"studentNo\":\"241210200624\"} ', '{\"msg\":\"修改用户\'241210200624\'失败，手机号码已存在\",\"code\":500}', 0, NULL, '2026-03-12 12:48:54', 465);
INSERT INTO `sys_oper_log` VALUES (259, '个人信息', 2, 'org.iflytek.web.controller.system.SysProfileController.updateProfile()', 'PUT', 1, '241210200624', NULL, '/system/user/profile', '127.0.0.1', '内网IP', '{\"admin\":false,\"className\":\"2406\",\"collegeName\":\"人工智能学院\",\"email\":\"1529408479@qq.com\",\"majorName\":\"人工智能\",\"params\":{},\"phonenumber\":\"19283970270\",\"sex\":\"0\",\"studentName\":\"用户06671065\",\"studentNo\":\"241210200624\"} ', '{\"msg\":\"修改用户\'241210200624\'失败，手机号码已存在\",\"code\":500}', 0, NULL, '2026-03-12 12:49:08', 85);
INSERT INTO `sys_oper_log` VALUES (260, '个人信息', 2, 'org.iflytek.web.controller.system.SysProfileController.updateProfile()', 'PUT', 1, '241210100332', NULL, '/system/user/profile', '127.0.0.1', '内网IP', '{\"admin\":false,\"className\":\"2403\",\"collegeName\":\"人工智能学院\",\"email\":\"3201448650@qq.com\",\"majorName\":\"人工智能\",\"params\":{},\"phonenumber\":\"13526821782\",\"sex\":\"0\",\"studentName\":\"祝悦\",\"studentNo\":\"241210100332\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-12 12:49:15', 441);
INSERT INTO `sys_oper_log` VALUES (261, '个人信息', 2, 'org.iflytek.web.controller.system.SysProfileController.updateProfile()', 'PUT', 1, '241210200624', NULL, '/system/user/profile', '127.0.0.1', '内网IP', '{\"admin\":false,\"className\":\"2406\",\"collegeName\":\"人工智能学院\",\"email\":\"1529408479@qq.com\",\"majorName\":\"人工智能\",\"params\":{},\"phonenumber\":\"19283970270\",\"sex\":\"0\",\"studentName\":\"用户06671065\",\"studentNo\":\"241210200624\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-12 12:52:13', 11137);
INSERT INTO `sys_oper_log` VALUES (262, '个人信息', 2, 'org.iflytek.web.controller.system.SysProfileController.updateProfile()', 'PUT', 1, '241210200624', NULL, '/system/user/profile', '127.0.0.1', '内网IP', '{\"admin\":false,\"className\":\"2406\",\"collegeName\":\"人工智能学院\",\"email\":\"1529408479@qq.com\",\"majorName\":\"人工智能\",\"params\":{},\"phonenumber\":\"19283970270\",\"sex\":\"0\",\"studentName\":\"用户06671065\",\"studentNo\":\"241210200624\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-12 12:52:30', 958);
INSERT INTO `sys_oper_log` VALUES (263, '个人信息', 2, 'org.iflytek.web.controller.system.SysProfileController.updateProfile()', 'PUT', 1, '241210200624', NULL, '/system/user/profile', '127.0.0.1', '内网IP', '{\"admin\":false,\"className\":\"2406\",\"collegeName\":\"人工智能学院\",\"email\":\"1529408479@qq.com\",\"majorName\":\"人工智能\",\"params\":{},\"phonenumber\":\"19283970270\",\"sex\":\"0\",\"studentName\":\"蒋真娇\",\"studentNo\":\"241210200624\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-12 12:52:54', 352);
INSERT INTO `sys_oper_log` VALUES (264, '个人信息', 2, 'org.iflytek.web.controller.system.SysProfileController.updateProfile()', 'PUT', 1, '241210200327', NULL, '/system/user/profile', '127.0.0.1', '内网IP', '{\"admin\":false,\"className\":\"大数据2403\",\"collegeName\":\"人工智能学院\",\"email\":\"949323421@qq.com\",\"majorName\":\"计算机科学\",\"params\":{},\"phonenumber\":\"19337702526\",\"sex\":\"0\",\"studentName\":\"王倩\",\"studentNo\":\"241210200327\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-12 12:53:57', 279);
INSERT INTO `sys_oper_log` VALUES (265, '用户头像', 2, 'org.iflytek.web.controller.system.SysProfileController.avatar()', 'POST', 1, '241210200327', NULL, '/system/user/profile/avatar', '127.0.0.1', '内网IP', '', '{\"msg\":\"操作成功\",\"imgUrl\":\"/profile/avatar/2026/03/12/ee75dc33d0124a4799ac56106f295e40.jpg\",\"code\":200}', 0, NULL, '2026-03-12 12:55:10', 312);
INSERT INTO `sys_oper_log` VALUES (266, '个人信息', 2, 'org.iflytek.web.controller.system.SysProfileController.updateProfile()', 'PUT', 1, '241210100332', NULL, '/system/user/profile', '127.0.0.1', '内网IP', '{\"admin\":false,\"className\":\"2403\",\"collegeName\":\"人工智能学院\",\"email\":\"3201448650@qq.com\",\"majorName\":\"人工智能\",\"params\":{},\"phonenumber\":\"13526821782\",\"sex\":\"1\",\"studentName\":\"祝悦\",\"studentNo\":\"241210100332\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-12 12:55:20', 1536);
INSERT INTO `sys_oper_log` VALUES (267, '个人信息', 2, 'org.iflytek.web.controller.system.SysProfileController.updateProfile()', 'PUT', 1, '241210200625', NULL, '/system/user/profile', '127.0.0.1', '内网IP', '{\"admin\":false,\"className\":\"大数据2406\",\"collegeName\":\"人工智能学院\",\"email\":\"2250687905@qq.com\",\"majorName\":\"软件工程\",\"params\":{},\"phonenumber\":\"18317671601\",\"sex\":\"1\",\"studentName\":\"李孟圜\",\"studentNo\":\"241210200625\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-12 13:07:09', 467);
INSERT INTO `sys_oper_log` VALUES (268, '用户管理', 1, 'org.iflytek.web.controller.admin.AdminUserController.insertTeacher()', 'POST', 1, 'admin', '研发部门', '/admin/user/teachers', '127.0.0.1', '内网IP', '{\"admin\":false,\"createBy\":\"admin\",\"email\":\"\",\"nickName\":\"wwwang\",\"params\":{},\"phonenumber\":\"15038298401\",\"roleIds\":[100],\"status\":\"0\",\"userId\":135,\"userName\":\"王弯弯\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-12 13:28:51', 1821);
INSERT INTO `sys_oper_log` VALUES (269, '用户管理', 2, 'org.iflytek.web.controller.admin.AdminUserController.updateTeacher()', 'PUT', 1, 'admin', '研发部门', '/admin/user/teachers', '127.0.0.1', '内网IP', '{\"admin\":false,\"email\":\"\",\"nickName\":\"教师001\",\"params\":{},\"phonenumber\":\"\",\"roleIds\":[100],\"status\":\"0\",\"updateBy\":\"admin\",\"userId\":110,\"userName\":\"wang\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-12 13:31:00', 822);
INSERT INTO `sys_oper_log` VALUES (270, '用户管理', 2, 'org.iflytek.web.controller.admin.AdminUserController.updateTeacher()', 'PUT', 1, 'admin', '研发部门', '/admin/user/teachers', '127.0.0.1', '内网IP', '{\"admin\":false,\"email\":\"\",\"nickName\":\"教师001\",\"params\":{},\"phonenumber\":\"\",\"roleIds\":[100],\"status\":\"0\",\"updateBy\":\"admin\",\"userId\":110,\"userName\":\"wang\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-12 13:35:12', 1116);
INSERT INTO `sys_oper_log` VALUES (271, '个人信息', 2, 'org.iflytek.web.controller.system.SysProfileController.updateProfile()', 'PUT', 1, '241210200830', NULL, '/system/user/profile', '127.0.0.1', '内网IP', '{\"admin\":false,\"className\":\"大数据2408班\",\"collegeName\":\"人工智能学院\",\"email\":\"30845704655@qq.com\",\"majorName\":\"计算机科学\",\"params\":{},\"phonenumber\":\"15249603496\",\"sex\":\"1\",\"studentName\":\"用户92127963\",\"studentNo\":\"241210200830\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-12 13:47:48', 599);
INSERT INTO `sys_oper_log` VALUES (272, '个人信息', 2, 'org.iflytek.web.controller.system.SysProfileController.updateProfile()', 'PUT', 1, '241210200830', NULL, '/system/user/profile', '127.0.0.1', '内网IP', '{\"admin\":false,\"className\":\"大数据2408班\",\"collegeName\":\"人工智能学院\",\"email\":\"30845704655@qq.com\",\"majorName\":\"计算机科学\",\"params\":{},\"phonenumber\":\"15249603496\",\"sex\":\"1\",\"studentName\":\"唐依凡\",\"studentNo\":\"241210200830\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-12 13:48:26', 550);
INSERT INTO `sys_oper_log` VALUES (273, '竞赛管理', 1, 'org.iflytek.web.controller.admin.AdminCompetitionController.add()', 'POST', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"competitionId\":61,\"competitionName\":\"国创赛\",\"registerEndTime\":\"2026-03-31 00:00:00\",\"registerStartTime\":\"2026-03-30 00:00:00\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-12 14:02:58', 260);
INSERT INTO `sys_oper_log` VALUES (274, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"bannerImage\":\"http://tbdfy6a2v.hn-bkt.clouddn.com/c3aa8a16e11341c69f111d40f396ba53.png?e=1773224531&token=FRu7SKb01CWzWI4eq-Q98qks1Mh4MQHiqwPditoB:ZjVnjmSjHks_vI7rErkKn9Ej7G0=\",\"competitionId\":45,\"competitionName\":\"LeetCode周赛\",\"competitionType\":\"算法与程序设计类\",\"createTime\":\"2026-02-05 22:00:00\",\"description\":\"每周定期举办的个人算法竞赛，试题库与国际同步，是日常算法能力训练和求职备战的核心平台\",\"registerEndTime\":\"2026-12-31 00:00:00\",\"registerStartTime\":\"2026-01-01 00:00:00\",\"teamCount\":0,\"updateTime\":\"2026-03-11 09:23:30\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-12 14:09:53', 216);
INSERT INTO `sys_oper_log` VALUES (275, '个人信息', 2, 'org.iflytek.web.controller.system.SysProfileController.updateProfile()', 'PUT', 1, '241210200626', NULL, '/system/user/profile', '127.0.0.1', '内网IP', '{\"admin\":false,\"className\":\"大数据2406\",\"collegeName\":\"计算机学院\",\"email\":\"15323411550@qq.com\",\"majorName\":\"软件工程\",\"params\":{},\"phonenumber\":\"15323411550\",\"sex\":\"1\",\"studentName\":\"豆包\",\"studentNo\":\"241210200626\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 06:48:47', 329);
INSERT INTO `sys_oper_log` VALUES (276, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 08:48:46', 321);
INSERT INTO `sys_oper_log` VALUES (277, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 08:58:11', 218);
INSERT INTO `sys_oper_log` VALUES (278, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 09:07:38', 214);
INSERT INTO `sys_oper_log` VALUES (279, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 09:12:05', 244);
INSERT INTO `sys_oper_log` VALUES (280, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 09:18:12', 213);
INSERT INTO `sys_oper_log` VALUES (281, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 09:21:21', 234);
INSERT INTO `sys_oper_log` VALUES (282, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 09:29:09', 232);
INSERT INTO `sys_oper_log` VALUES (283, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 09:39:50', 225);
INSERT INTO `sys_oper_log` VALUES (284, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 09:46:07', 237);
INSERT INTO `sys_oper_log` VALUES (285, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 09:49:07', 221);
INSERT INTO `sys_oper_log` VALUES (286, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 09:53:06', 223);
INSERT INTO `sys_oper_log` VALUES (287, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 09:55:06', 217);
INSERT INTO `sys_oper_log` VALUES (288, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 09:55:30', 215);
INSERT INTO `sys_oper_log` VALUES (289, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 09:58:30', 217);
INSERT INTO `sys_oper_log` VALUES (290, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 10:06:42', 278);
INSERT INTO `sys_oper_log` VALUES (291, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 10:07:08', 242);
INSERT INTO `sys_oper_log` VALUES (292, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 10:10:54', 224);
INSERT INTO `sys_oper_log` VALUES (293, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 10:11:10', 199);
INSERT INTO `sys_oper_log` VALUES (294, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 10:25:41', 201);
INSERT INTO `sys_oper_log` VALUES (295, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 10:39:47', 169);
INSERT INTO `sys_oper_log` VALUES (296, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 10:40:37', 233);
INSERT INTO `sys_oper_log` VALUES (297, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 10:41:00', 393);
INSERT INTO `sys_oper_log` VALUES (298, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 10:44:17', 296);
INSERT INTO `sys_oper_log` VALUES (299, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 10:44:22', 231);
INSERT INTO `sys_oper_log` VALUES (300, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 11:20:06', 211);
INSERT INTO `sys_oper_log` VALUES (301, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"bannerImage\":\"http://tbdfy6a2v.hn-bkt.clouddn.com/c3aa8a16e11341c69f111d40f396ba53.png?e=1773224531&token=FRu7SKb01CWzWI4eq-Q98qks1Mh4MQHiqwPditoB:ZjVnjmSjHks_vI7rErkKn9Ej7G0=\",\"competitionId\":45,\"competitionName\":\"LeetCode周赛\",\"competitionType\":\"算法与程序设计类\",\"createTime\":\"2026-02-05 22:00:00\",\"description\":\"每周定期举办的个人算法竞赛，试题库与国际同步，是日常算法能力训练和求职备战的核心平台\",\"learningImage\":\"http://tbdfy6a2v.hn-bkt.clouddn.com/89d020e498e84605ab6c7a3768509cf8.jpg?e=1773404433&token=FRu7SKb01CWzWI4eq-Q98qks1Mh4MQHiqwPditoB:mbZp4yZ0b5DCDrQRUAN_pvZHC0M=\",\"registerEndTime\":\"2026-12-31 00:00:00\",\"registerStartTime\":\"2026-01-01 00:00:00\",\"teamCount\":0,\"updateTime\":\"2026-03-12 14:09:52\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 11:20:35', 207);
INSERT INTO `sys_oper_log` VALUES (302, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"bannerImage\":\"http://tbdfy6a2v.hn-bkt.clouddn.com/c3aa8a16e11341c69f111d40f396ba53.png?e=1773224531&token=FRu7SKb01CWzWI4eq-Q98qks1Mh4MQHiqwPditoB:ZjVnjmSjHks_vI7rErkKn9Ej7G0=\",\"competitionId\":45,\"competitionName\":\"LeetCode周赛\",\"competitionType\":\"算法与程序设计类\",\"createTime\":\"2026-02-05 22:00:00\",\"description\":\"每周定期举办的个人算法竞赛，试题库与国际同步，是日常算法能力训练和求职备战的核心平台\",\"learningImage\":\"http://tbdfy6a2v.hn-bkt.clouddn.com/89d020e498e84605ab6c7a3768509cf8.jpg?e=1773404433&token=FRu7SKb01CWzWI4eq-Q98qks1Mh4MQHiqwPditoB:mbZp4yZ0b5DCDrQRUAN_pvZHC0M=\",\"registerEndTime\":\"2026-12-31 00:00:00\",\"registerStartTime\":\"2026-01-01 00:00:00\",\"teamCount\":0,\"updateTime\":\"2026-03-13 11:20:35\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 11:20:39', 190);
INSERT INTO `sys_oper_log` VALUES (303, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 11:28:47', 197);
INSERT INTO `sys_oper_log` VALUES (304, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 11:30:32', 220);
INSERT INTO `sys_oper_log` VALUES (305, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 11:31:28', 203);
INSERT INTO `sys_oper_log` VALUES (306, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 11:33:09', 233);
INSERT INTO `sys_oper_log` VALUES (307, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 11:36:06', 267);
INSERT INTO `sys_oper_log` VALUES (308, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"人工智能与大数据学院\",\"bannerImage\":\"http://tbdfy6a2v.hn-bkt.clouddn.com/62d51f66c4084c62845214499726b0cd.png?e=1773405450&token=FRu7SKb01CWzWI4eq-Q98qks1Mh4MQHiqwPditoB:cIGAP7i6dDrrjBkXLOXwfRId4mo=\",\"competitionId\":29,\"competitionLink\":\"https://www.raicom.com.cn/\",\"competitionName\":\"睿抗机器人开发者大赛\",\"competitionType\":\"工程设计与开发类\",\"createTime\":\"2026-02-05 22:00:00\",\"description\":\"涵盖大数据赛道、工程竞技赛道，聚焦四足机器人、具身智能、工业数字孪生等技术，适合不同方向学生发展\",\"registerEndTime\":\"2026-07-31 00:00:00\",\"registerStartTime\":\"2026-02-01 00:00:00\",\"teamCount\":2,\"updateTime\":\"2026-03-03 12:32:12\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 11:38:47', 233);
INSERT INTO `sys_oper_log` VALUES (309, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"关于组织参加2026年睿抗机器人开发者大赛校内选拔赛的通知\\n\\n各学院（书院）、相关师生：\\n\\n为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。睿抗机器人开发者大赛（RAICOM）是工信部人才交流中心主办、入选全国高校学科竞赛排行榜的权威赛事，秉持“机器照护人”核心主题，聚焦机器人技术创新与实践应用，深化产教融合、科教融汇。学校拟在全校范围内开展2026年睿抗机器人开发者大赛校内选拔赛，助力提升学子科创能力与工程素养，发掘科创人才。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在机电工程学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外机器人、人工智能、信息技术等相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1. 主办单位\\n\\n校团委\\n\\n2. 承办单位\\n\\n机电工程学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛全国总决赛当年6月1日以前正式注册的我校全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，结合大赛“场景驱动、能力分层、岗位衔接”设计逻辑，设置四个赛道（因本届大赛官方文件尚未发布，参考上届睿抗机器人开发者大赛相关文件）（见附件4）。\\n\\nA组. CAIR工程竞技赛道：围绕机器人实体交互、智能决策、工程实现等核心能力，涵盖半自动竞技、自动任务、机器人漏洞挖掘等赛项，结合ROS框架、定位导航、抓取控制等技术设计项目，考验实操能力与策略优化水平。\\n\\nB组. CAIA数字文化创意赛道：聚焦数字技术与文化创意融合，在工业设计、动漫广告、智能交互设计等领域，结合机器人技术设计兼具创意与实用性的项目，推动文化与科技协同发展。\\n\\nC组. CAIM工程创客赛道：围绕机器人硬件研发、结构设计、功能优化等方向，结合工程实践，设计具有创新性、实用性的机器人相关创客项目，强化动手能力与工程思维培养。\\n\\nD组. CAIP信息技术创新赛道：聚焦人工智能、大数据、OpenHarmony应用开发等领域，结合机器人技术，在编程技能、智能算法、软硬件协同等方面设计项目，推动信息技术与机器人产业深度融合。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观，符合国家相关法律法规规定、政策导向及大赛规则要求。应为参赛团队真实研发项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规及赛事规则的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届睿抗机器人开发者大赛全国金奖、银奖的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过6人，每个项目指导教师原则上不超过2人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、技术应用价值等）。参赛设备需符合各赛项要求，未经申报不得擅自改装硬件结构。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目技术创新性与可行性的基础上，更加注重考察学生的工程实践能力、创新思维、团队协作能力及解决实际问题的能力。具体包括项目的技术创新意义、实践应用价值、发展前景、团队协作水平和赛事规则契合度等方面。\\n\\n六、奖项设置\\n\\n1. 各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校睿抗机器人开发者大赛校内选拔赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2. 校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围省级及以上比赛情况，设立“优秀组织奖”；对表现突出的指导教师，授予“优秀指导教师奖”。校级获奖作品将推荐参加省级选拔赛，省级一、二等奖获得者可晋级全国总决赛。\\n\\n七、注意事项\\n\\n1. 院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2. 所有推荐校赛的作品，均需提交完整获奖项', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 11:41:18', 257);
INSERT INTO `sys_oper_log` VALUES (310, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"关于组织参加2026年中国高校智能机器人创意大赛校内选拔赛的通知\\n\\n各学院（书院）、相关师生：\\n\\n为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。中国高校智能机器人创意大赛创办于2017年，已列入全国普通高校大学生竞赛排行榜，聚焦智能机器人领域前沿技术与实践应用，秉持“创意驱动创新，创新引领创业”宗旨，助力培养学生“创意-设计-实践”全链条创新能力。学校拟在全校范围内开展2026年中国高校智能机器人创意大赛校内选拔赛，发掘科创人才，搭建以赛促学、以赛促练平台。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在机电工程学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外机器人、人工智能、自动化、机械工程等相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1. 主办单位\\n\\n校团委\\n\\n2. 承办单位\\n\\n机电工程学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛全国总决赛当年6月1日以前正式注册的我校全日制在校普通本专科学生和研究生均可参加，经学校同意后即可报名组队参赛。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，结合大赛“更好、更快、更强”主题，设置主题赛和专项赛两大类别（因本届大赛官方文件尚未完全发布，参考上届中国高校智能机器人创意大赛相关文件）（见附件4）。\\n\\nA组. 主题赛（创意设计类）：家用智能机器人——让生活更美好，聚焦家庭应用场景，涵盖家务劳动、娱乐陪伴、安全防护、家庭管家等方向，作品形式分为无实物组、自制实物模型组、模块化产品搭建组、生成式人工智能（AIGC）组，鼓励结合创意构想设计实用型家用智能机器人方案或模型。\\n\\nB组. 主题赛（创意竞技类）：挑战更快·魔方机器人，参照人类魔方竞速规则，设计制作双手臂魔方机器人，综合运用机械、电子、信息等知识，实现快速还原魔方目标，对机器人尺寸、重量、结构有明确规范，同一学校参赛作品技术方案不得雷同。\\n\\nC组. 主题赛（对抗竞技类）：挑战更强·智能机器人对抗赛，分为统一部件组和开放部件组，通过策略制定和程序设计，实现机器人自主对抗，涵盖轮式格斗、仿人格斗、视觉对抗等多个子赛项，采用小组循环赛与淘汰赛相结合的赛制。\\n\\nD组. 专项赛：包含基于ROS技术应用的机器人挑战赛、足式机器人挑战赛、VEX U智能机器人对抗赛、产教融合-舜宇“未来视界”创意赛四个子赛项，分别聚焦ROS框架应用、足式机器人开发、国际标准对抗、光电领域创新等方向，各子赛项有明确技术要求和任务设定。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目，充分融合机械设计、编程、人工智能等多学科知识，提升作品创新性和实用性。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观，符合国家相关法律法规规定、政策导向及大赛规则要求。应为参赛团队真实研发或创意设计项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规及赛事规则的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届中国高校智能机器人创意大赛全国金奖、银奖的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，主题赛（A组、B组）每队学生人数1-3人，主题赛（C组）及专项赛（D组）每队学生人数1-4人，每个项目指导教师原则上不超过2人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。参赛作品需按对应赛项要求提交相关材料（文字方案、模型视频、技术报告等），参赛设备需符合赛项尺寸、重量、技术规范，未经申报不得擅自改装硬件结构。其中，B组（魔方机器人）每个学校进入全国决赛的参赛作品不超过2项。\\n\\n五、评审要点\\n\\n突出实践导向和创意导向，在考察项目技术可行性、实用性的基础上，更加注重考察学生的创意构想能力、工程实践能力、创新思维及团队协作能力。具体包括项目的创意价值、技术创新意义、实践应用前景、团队协作水平和赛事规则契合度等方面，坚持宁缺毋滥的评审原则，确保评审公平公正。\\n\\n六、奖项设置\\n\\n1. 各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 11:47:59', 243);
INSERT INTO `sys_oper_log` VALUES (311, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"bannerImage\":\"http://tbdfy6a2v.hn-bkt.clouddn.com/c3aa8a16e11341c69f111d40f396ba53.png?e=1773224531&token=FRu7SKb01CWzWI4eq-Q98qks1Mh4MQHiqwPditoB:ZjVnjmSjHks_vI7rErkKn9Ej7G0=\",\"competitionId\":45,\"competitionName\":\"LeetCode周赛\",\"competitionType\":\"算法与程序设计类\",\"createTime\":\"2026-02-05 22:00:00\",\"description\":\"每周定期举办的个人算法竞赛，试题库与国际同步，是日常算法能力训练和求职备战的核心平台\",\"learningImage\":\"http://tbdfy6a2v.hn-bkt.clouddn.com/052551f80f7f4400be9ffeff048a8f67.png?e=1773408167&token=FRu7SKb01CWzWI4eq-Q98qks1Mh4MQHiqwPditoB:S44MmFhttGEUgUDg_6yRUT3cRec=\",\"learningLink\":\"https://www.bilibili.com/video/BV1xa411A76q/?spm_id_from=333.337.search-card.all.click&vd_source=01da1f8a4719786297b94a8a1cd14f52\",\"registerEndTime\":\"2026-12-31 00:00:00\",\"registerStartTime\":\"2026-01-01 00:00:00\",\"teamCount\":0,\"updateTime\":\"2026-03-13 11:20:39\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 12:22:49', 187);
INSERT INTO `sys_oper_log` VALUES (312, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"bannerImage\":\"http://tbdfy6a2v.hn-bkt.clouddn.com/e2a4d8c3070d4c578b7d7628fb3dbe0d.png?e=1773408223&token=FRu7SKb01CWzWI4eq-Q98qks1Mh4MQHiqwPditoB:bsVM2ggiIS44WFZKC6SXNLRnN4U=\",\"competitionId\":32,\"competitionName\":\"河南省“豫你携手·创赢未来”青年科技人才创新创业大赛\",\"competitionType\":\"综合创新与创业类\",\"createTime\":\"2026-02-05 22:00:00\",\"description\":\"河南省面向青年科技人才的创新创业赛事，聚焦科技成果转化和产业升级，为本地创新创业项目提供展示和孵化平台\",\"learningImage\":\"http://tbdfy6a2v.hn-bkt.clouddn.com/d8f9279a63bf48e2992f7d014095b0ca.png?e=1773408208&token=FRu7SKb01CWzWI4eq-Q98qks1Mh4MQHiqwPditoB:WNMhTX-QZ1VNoQhQPrxOg8lmw2Q=\",\"learningLink\":\"https://www.bilibili.com/video/BV1xUheziEGM/?spm_id_from=333.337.search-card.all.click\",\"registerEndTime\":\"2026-07-31 00:00:00\",\"registerStartTime\":\"2026-04-01 00:00:00\",\"teamCount\":0,\"updateTime\":\"2026-02-05 22:00:00\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 12:24:02', 198);
INSERT INTO `sys_oper_log` VALUES (313, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"competitionId\":43,\"competitionName\":\"一带一路暨金砖国家技能发展与技术创新大赛\",\"competitionType\":\"工程设计与开发类\",\"createTime\":\"2026-02-05 22:00:00\",\"description\":\"国际性技能与技术创新赛事，涵盖多个技术领域，促进一带一路及金砖国家青年技能交流与合作\",\"learningImage\":\"http://tbdfy6a2v.hn-bkt.clouddn.com/9635fa4d8b3c42e89b2a62092a04b20b.png?e=1773408374&token=FRu7SKb01CWzWI4eq-Q98qks1Mh4MQHiqwPditoB:KT6Wm5HtsyAPVm96D3inUkSJ2wM=\",\"learningLink\":\"https://www.bilibili.com/video/BV1UU3qzeEKJ/?spm_id_from=333.337.search-card.all.click&vd_source=01da1f8a4719786297b94a8a1cd14f52\",\"registerEndTime\":\"2026-10-31 00:00:00\",\"registerStartTime\":\"2026-05-01 00:00:00\",\"teamCount\":0,\"updateTime\":\"2026-02-05 22:00:00\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 12:26:17', 200);
INSERT INTO `sys_oper_log` VALUES (314, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"competitionId\":33,\"competitionName\":\"数字媒体创新设计赛\",\"competitionType\":\"软件设计与开发类\",\"createTime\":\"2026-02-05 22:00:00\",\"description\":\"聚焦数字媒体设计与创新应用，涵盖影视动画、交互设计、游戏开发等方向，培养数字媒体创作与创新能力\",\"learningImage\":\"http://tbdfy6a2v.hn-bkt.clouddn.com/158e54c1ba1949ca8c06375752f97070.png?e=1773408440&token=FRu7SKb01CWzWI4eq-Q98qks1Mh4MQHiqwPditoB:XuiAG9bRTWf3qEU5CYreB3ttpFo=\",\"learningLink\":\"https://www.bilibili.com/video/BV1B8pgekEKw/?spm_id_from=333.337.search-card.all.click&vd_source=01da1f8a4719786297b94a8a1cd14f52\",\"registerEndTime\":\"2026-08-31 00:00:00\",\"registerStartTime\":\"2026-06-01 00:00:00\",\"teamCount\":0,\"updateTime\":\"2026-02-05 22:00:00\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 12:27:23', 216);
INSERT INTO `sys_oper_log` VALUES (315, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 12:28:09', 186);
INSERT INTO `sys_oper_log` VALUES (316, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"各学院（书院）、相关师生：\\n为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家数字经济发展主战场，充分激发我校学子编程创新潜能，提升算法设计、逻辑思维与工程实践能力，培育发展新质生产力的青春力量。LeetCode 周赛是国内外极具影响力的编程算法赛事，学校拟开展 LeetCode 周赛校内选拔赛，以赛促学、以赛促练，选拔优秀编程人才。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动有关事宜通知如下：\\n一、组织机构\\n竞赛设立组委会，组委会办公室设在计算机与人工智能学院，负责竞赛统筹组织。竞赛执行委员会负责日常事务与技术保障，评审委员会依据竞赛规则独立负责成绩评定。\\n主办单位：计算机与人工智能学院\\n承办单位：校团委、信息工程学院\\n二、参赛对象及要求\\n全日制在校本专科学生、研究生均可参加，不限专业，鼓励跨专业组队。参赛学生需具备基础编程与算法能力，自觉遵守竞赛纪律。\\n三、竞赛内容\\n围绕 LeetCode 周赛模式，主要考察算法思维、数据结构、程序设计与代码实现能力，题型包含模拟、搜索、动态规划、贪心、数学、字符串处理等。\\n四、参赛作品要求\\n参赛代码必须为本人独立完成，严禁抄袭、作弊、代打，一经发现取消成绩并通报。\\n以个人或团队形式参赛，每队不超过 3 人，指导教师不超过 2 人。\\n按时提交代码、截图及相关信息，逾期视为自动放弃。\\n五、评审要点\\n重点考察编程能力、算法效率、代码规范性、解题思路与逻辑严谨性，参照 LeetCode 评分标准评定成绩。\\n六、奖项设置\\n校级比赛设一、二、三等奖，根据参赛人数比例评定。对组织工作突出的学院设立优秀组织奖，对指导有力的教师颁发优秀指导教师奖。优秀选手将推荐参与更高层次赛事及实训交流。\\n七、注意事项\\n各学院积极动员，保证学生参与覆盖面，提升竞赛氛围。\\n严格遵守竞赛规则，诚信参赛，杜绝一切违规行为。\\n按要求完成校内报名与信息登记，未按时提交材料不予参评。\\n八、竞赛日程安排\\n宣传报名阶段：2026 年 3 月 18 日 —3 月 25 日\\n院级选拔阶段：2026 年 3 月 26 日 —4 月 2 日\\n校级作品报送：2026 年 4 月 3 日 —4 月 5 日\\n校级竞赛及评审：另行通知\\n材料报送地点：计算机与人工智能学院办公室电子版材料发送至：leetcode2026@126.com\\n联系人：XXX 联系电话：XXXXXXX\\n校团委计算机与人工智能学院2026 年 3 月 13 日\",\"bannerImage\":\"http://tbdfy6a2v.hn-bkt.clouddn.com/06205cd41f364185a49531d80d8089fa.png?e=1773408564&token=FRu7SKb01CWzWI4eq-Q98qks1Mh4MQHiqwPditoB:s5edPBdBZPv9aL5E24GWxND-CUk=\",\"competitionId\":45,\"competitionLink\":\"https://leetcode.cn/\",\"competitionName\":\"LeetCode周赛\",\"competitionType\":\"算法与程序设计类\",\"createTime\":\"2026-02-05 22:00:00\",\"description\":\"每周定期举办的个人算法竞赛，试题库与国际同步，是日常算法能力训练和求职备战的核心平台\",\"learningDescription\":\"力扣习题练习\",\"learningImage\":\"http://tbdfy6a2v.hn-bkt.clouddn.com/052551f80f7f4400be9ffeff048a8f67.png?e=1773408167&token=FRu7SKb01CWzWI4eq-Q98qks1Mh4MQHiqwPditoB:S44MmFhttGEUgUDg_6yRUT3cRec=\",\"learningLink\":\"https://www.bilibili.com/video/BV1xa411A76q/?spm_id_from=333.337.search-card.all.click&vd_source=01da1f8a4719786297b94a8a1cd14f52\",\"registerEndTime\":\"2026-12-31 00:00:00\",\"registerStartTime\":\"2026-01-01 00:00:00\",\"teamCount\":0,\"updateTime\":\"2026-03-13 12:22:49\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 12:30:54', 250);
INSERT INTO `sys_oper_log` VALUES (317, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"各学院（书院）、各科研团队、全体师生：\\n为深入实施创新驱动发展战略，加快培育新质生产力，发掘培养青年科技人才，推动科技成果转化，省委组织部（省委人才办）、团省委、省科技厅联合举办河南省 “豫你携手・创赢未来” 青年科技人才创新创业大赛。为做好我校参赛组织工作，现将有关事宜通知如下：\\n一、大赛基本信息\\n主办单位：河南省委组织部（省委人才办）、共青团河南省委、河南省科学技术厅\\n大赛主题：豫你携手・创赢未来\\n参赛对象：年龄 45 周岁（含）以下的青年科技人才，以团队形式申报，团队人数不超过 5 人\\n赛道设置：设科技创新、乡村振兴、数字经济、社会企业4 个专项赛道\\n报名时间：2025 年 7 月 20 日前\\n报名方式：登录大赛官网（http://www.hncxcy.com:66/）提交申请，所有项目须经各地市管理员审核推荐\\n赛程安排：初赛复赛（7 月下旬 —8 月上旬）、省级决赛（8 月中下旬）\\n二、参赛要求\\n项目应符合国家法律法规与政策导向，具有创新性、可行性与落地潜力，严禁抄袭、盗用他人成果。\\n参赛项目须为团队真实项目，涉及知识产权的需提供合法授权证明。\\n已获国家级同类大赛金奖 / 特等奖项目不得重复参赛。\\n三、奖励与支持\\n资金资助：金奖 10 万元、银奖 5 万元、铜奖 1 万元，择优给予最高 15 万元一次性项目补助\\n金融支持：金奖最高 500 万元、银奖 300 万元、铜奖 100 万元投资与授信支持\\n政策倾斜：推荐入驻省级创新创业园区、优先申报人才计划、职称评定绿色通道、推荐参加国赛\\n四、校内组织安排\\n宣传动员：各学院广泛宣传，组织符合条件的师生、团队积极参赛。\\n材料准备：参赛团队按要求完成线上报名，同步提交项目计划书、知识产权证明、团队简介等材料。\\n咨询对接：校内咨询联系人：XXX，联系电话：XXXXXXX；大赛官方咨询：杨天雷、王长新，0371-65902329、0371-65905131\\n五、注意事项\\n严格遵守大赛规则，诚信参赛，违规者取消资格并通报。\\n按时完成报名与材料提交，逾期视为自动放弃。\\n各学院做好参赛项目的初审与推荐工作，确保项目质量。\\n请各单位高度重视，积极动员，组织优秀项目参赛，展现我校青年科技人才创新风采。\\n校团委科研处2026 年 3 月 13 日\",\"bannerImage\":\"http://tbdfy6a2v.hn-bkt.clouddn.com/e2a4d8c3070d4c578b7d7628fb3dbe0d.png?e=1773408223&token=FRu7SKb01CWzWI4eq-Q98qks1Mh4MQHiqwPditoB:bsVM2ggiIS44WFZKC6SXNLRnN4U=\",\"competitionId\":32,\"competitionLink\":\"http://www.hncxcy.com:66/\",\"competitionName\":\"河南省“豫你携手·创赢未来”青年科技人才创新创业大赛\",\"competitionType\":\"综合创新与创业类\",\"createTime\":\"2026-02-05 22:00:00\",\"description\":\"河南省面向青年科技人才的创新创业赛事，聚焦科技成果转化和产业升级，为本地创新创业项目提供展示和孵化平台\",\"learningImage\":\"http://tbdfy6a2v.hn-bkt.clouddn.com/d8f9279a63bf48e2992f7d014095b0ca.png?e=1773408208&token=FRu7SKb01CWzWI4eq-Q98qks1Mh4MQHiqwPditoB:WNMhTX-QZ1VNoQhQPrxOg8lmw2Q=\",\"learningLink\":\"https://www.bilibili.com/video/BV1xUheziEGM/?spm_id_from=333.337.search-card.all.click\",\"registerEndTime\":\"2026-07-31 00:00:00\",\"registerStartTime\":\"2026-04-01 00:00:00\",\"teamCount\":0,\"updateTime\":\"2026-03-13 12:24:02\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 12:31:54', 212);
INSERT INTO `sys_oper_log` VALUES (318, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"各学院、各团队、全体同学：\\n为深入实施创新驱动发展战略，激发大学生创新精神与实践能力，推动产学研深度融合，第十九届 iCAN 大学生创新创业大赛（原中国 MEMS 传感器应用大赛）已启动报名。iCAN 大赛是教育部认可、连续多年入选《全国普通高校大学生竞赛分析报告》目录的国家级赛事。为做好我校参赛组织工作，现将有关事宜通知如下：\\n一、大赛基本信息\\n主办单位：iCAN 大学生创新创业大赛组委会\\n大赛主题：自信、坚持、梦想\\n参赛对象：全日制在校本科生、研究生（不限专业，鼓励跨学科组队）\\n赛道设置：创新赛道、创业赛道、挑战赛道三大类\\n报名时间：2025 年 4 月 1 日 —7 月 31 日\\n报名方式：登录官网 https://www.g-ican.com/ 提交材料\\n赛制：校内赛→区域赛→全国总决赛\\n二、参赛要求\\n团队 2–5 人，指导教师不超过 2 人，每人限报 1 队\\n项目原创、无知识产权纠纷，已获国赛一、二等奖项目不得重复参赛\\n创新赛道提交作品原型 + 说明书 + 演示视频；创业赛道提交商业计划书\\n三、赛程安排\\n校内选拔：各学院组织初选，推荐优秀项目参加校级评审\\n区域赛：9–10 月，各赛区择优晋级全国赛\\n全国总决赛：11 月，现场答辩与展示\\n四、奖励与支持\\n校级奖励：设一、二、三等奖，颁发证书与奖金，优先推荐省级、国家级竞赛\\n全国奖项：总决赛设一、二、三等奖、优秀指导教师奖、优秀组织单位奖\\n后续支持：优秀项目可获投融资对接、孵化入驻、国际赛事推荐等机会\\n五、校内组织安排\\n报名流程：团队在官网注册→提交材料→学院初审→学校推荐→区域赛\\n材料提交：项目计划书、演示视频、团队简介、知识产权证明（如有）\\n咨询对接：\\n校内联系人：XXX，电话：XXXXXXX\\n官方咨询：乔老师 13011247710，邮箱 contest@g-ican.com\\n六、注意事项\\n严格遵守大赛规则，诚信参赛，抄袭、侵权者取消资格并通报\\n按时完成报名与材料提交，逾期视为自动放弃\\n各学院做好宣传动员与初审推荐，确保项目质量\\n请各单位积极组织，鼓励学生踊跃参赛，展现我校学子创新风采。\\n校团委创新创业学院教务处2026 年 3 月 13 日\",\"bannerImage\":\"http://tbdfy6a2v.hn-bkt.clouddn.com/a6a1b1a63cc342638abbbddb33d9cedf.png?e=1773409019&token=FRu7SKb01CWzWI4eq-Q98qks1Mh4MQHiqwPditoB:fLiCcLDPD6eQ9RTIkJrhDAEjGf0=\",\"competitionId\":31,\"competitionName\":\"iCAN大学生创新创业大赛\",\"competitionType\":\"综合创新与创业类\",\"createTime\":\"2026-02-05 22:00:00\",\"description\":\"面向大学生的创新创业赛事，涵盖硬件创新、软件应用、社会服务等领域，鼓励技术创新与创业实践深度结合\",\"learningDescription\":\"快速入门大学生创新创业大赛\",\"learningImage\":\"http://tbdfy6a2v.hn-bkt.clouddn.com/a662cc96aa1945f7834e6f4749fa9cbb.png?e=1773408884&token=FRu7SKb01CWzWI4eq-Q98qks1Mh4MQHiqwPditoB:vGVlpqW-Io_MdhPMPaKkHzHTYB4=\",\"learningLink\":\"https://www.bilibili.com/video/BV1iy411e7RB/?spm_id_from=333.337.search-card.all.click\",\"registerEndTime\":\"2026-09-30 00:00:00\",\"registerStartTime\":\"2026-04-01 00:00:00\",\"teamCount\":0,\"updateTime\":\"2026-02-05 22:00:00\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 12:37:43', 222);
INSERT INTO `sys_oper_log` VALUES (319, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"bannerImage\":\"http://tbdfy6a2v.hn-bkt.clouddn.com/03667d6fdf97426db94cde7c6feb2337.png?e=1773411938&token=FRu7SKb01CWzWI4eq-Q98qks1Mh4MQHiqwPditoB:JU00heWPloROy0ge1s4qmh8YQuc=\",\"competitionId\":44,\"competitionName\":\"全国高校计算机能力挑战赛\",\"competitionType\":\"算法与程序设计类\",\"createTime\":\"2026-02-05 22:00:00\",\"description\":\"面向高校大学生的计算机能力竞赛，分组科学、新手友好，考察计算机基础知识和编程应用能力\",\"learningImage\":\"http://tbdfy6a2v.hn-bkt.clouddn.com/c7b9d79aa6864494b8dc09f45e82d2ab.png?e=1773411934&token=FRu7SKb01CWzWI4eq-Q98qks1Mh4MQHiqwPditoB:SKxLq_Jk3ov05LzmBaNGAbjbXLY=\",\"registerEndTime\":\"2026-04-30 00:00:00\",\"registerStartTime\":\"2026-03-01 00:00:00\",\"teamCount\":0,\"updateTime\":\"2026-02-05 22:00:00\"} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 13:25:41', 287);
INSERT INTO `sys_oper_log` VALUES (320, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"关于组织参加2026年睿抗机器人开发者大赛校内选拔赛的通知\\n\\n各学院（书院）、相关师生：\\n\\n为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。睿抗机器人开发者大赛（RAICOM）是工信部人才交流中心主办、入选全国高校学科竞赛排行榜的权威赛事，秉持“机器照护人”核心主题，聚焦机器人技术创新与实践应用，深化产教融合、科教融汇。学校拟在全校范围内开展2026年睿抗机器人开发者大赛校内选拔赛，助力提升学子科创能力与工程素养，发掘科创人才。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在机电工程学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外机器人、人工智能、信息技术等相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1. 主办单位\\n\\n校团委\\n\\n2. 承办单位\\n\\n机电工程学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛全国总决赛当年6月1日以前正式注册的我校全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，结合大赛“场景驱动、能力分层、岗位衔接”设计逻辑，设置四个赛道（因本届大赛官方文件尚未发布，参考上届睿抗机器人开发者大赛相关文件）（见附件4）。\\n\\nA组. CAIR工程竞技赛道：围绕机器人实体交互、智能决策、工程实现等核心能力，涵盖半自动竞技、自动任务、机器人漏洞挖掘等赛项，结合ROS框架、定位导航、抓取控制等技术设计项目，考验实操能力与策略优化水平。\\n\\nB组. CAIA数字文化创意赛道：聚焦数字技术与文化创意融合，在工业设计、动漫广告、智能交互设计等领域，结合机器人技术设计兼具创意与实用性的项目，推动文化与科技协同发展。\\n\\nC组. CAIM工程创客赛道：围绕机器人硬件研发、结构设计、功能优化等方向，结合工程实践，设计具有创新性、实用性的机器人相关创客项目，强化动手能力与工程思维培养。\\n\\nD组. CAIP信息技术创新赛道：聚焦人工智能、大数据、OpenHarmony应用开发等领域，结合机器人技术，在编程技能、智能算法、软硬件协同等方面设计项目，推动信息技术与机器人产业深度融合。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观，符合国家相关法律法规规定、政策导向及大赛规则要求。应为参赛团队真实研发项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规及赛事规则的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届睿抗机器人开发者大赛全国金奖、银奖的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过6人，每个项目指导教师原则上不超过2人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、技术应用价值等）。参赛设备需符合各赛项要求，未经申报不得擅自改装硬件结构。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目技术创新性与可行性的基础上，更加注重考察学生的工程实践能力、创新思维、团队协作能力及解决实际问题的能力。具体包括项目的技术创新意义、实践应用价值、发展前景、团队协作水平和赛事规则契合度等方面。\\n\\n六、奖项设置\\n\\n1. 各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校睿抗机器人开发者大赛校内选拔赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2. 校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围省级及以上比赛情况，设立“优秀组织奖”；对表现突出的指导教师，授予“优秀指导教师奖”。校级获奖作品将推荐参加省级选拔赛，省级一、二等奖获得者可晋级全国总决赛。\\n\\n七、注意事项\\n\\n1. 院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2. 所有推荐校赛的作品，均需提交完整获奖项', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-13 13:25:50', 240);
INSERT INTO `sys_oper_log` VALUES (321, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-14 02:32:24', 299);
INSERT INTO `sys_oper_log` VALUES (322, '竞赛管理', 2, 'org.iflytek.web.controller.admin.AdminCompetitionController.edit()', 'PUT', 1, 'sysAdmin', NULL, '/admin/competition', '127.0.0.1', '内网IP', '{\"announcement\":\"      为深入学习贯彻习近平新时代中国特色社会主义思想，紧密对接国家经济社会发展主战场，充分激发我校学子的创新创业潜能，引导大家面向世界科技前沿、经济主战场、国家重大需求和人民生命健康，将我校学科优势与科技成果转化为推动发展的现实生产力，积极培育发展新质生产力的青春力量。学校拟在全校范围内开展2026年“挑战杯”中国大学生创业计划竞赛校内选拔赛暨第十二届大学生创业大赛。希望各学院（书院）做好宣传、发动和组织工作，现将本次活动的有关事宜通知如下：\\n\\n一、组织机构\\n\\n竞赛设立组委会，组委会办公室设在校团委，负责竞赛的组织工作。竞赛执行委员会办公室设在管理学院，负责竞赛的日常事务。竞赛设立评审委员会，由组委会办公室聘请校内外相关专业、领域专家组成，独立负责参赛作品的评审工作。\\n\\n1.主办单位\\n\\n校团委\\n\\n2.承办单位\\n\\n管理学院\\n\\n二、参赛对象及要求\\n\\n凡在举办大赛决赛的当年6月1日以前正式注册的全日制在校普通本专科学生和研究生均可参加。\\n\\n三、参赛作品类型\\n\\n聚焦创新、协调、绿色、开放、共享五大发展理念，设置五个组别。（因本届文件尚未发布，参考上届“挑战杯”中国大学生创业计划竞赛相关文件）（见附件4）\\n\\nA组.科技创新和未来产业：围绕创新驱动发展战略，推动数字经济健康发展，在智能制造、信息技术、大数据、人工智能、生命科学、新材料、军民融合等领域，结合实践观察设计项目。\\n\\nB组.乡村振兴和农业农村现代化：围绕实施乡村振兴战略，在农林牧渔、电子商务、乡村旅游、城乡融合等领域，结合实践观察设计项目。\\n\\nC组.社会治理和公共服务：围绕国家治理体系和治理能力现代化建设，在政务服务、消费生活、公共卫生与医疗服务、金融与财经法务、教育培训、交通物流、人力资源等领域，结合实践观察设计项目。\\n\\nD组.生态环保和可持续发展：围绕可持续发展战略和碳达峰碳中和目标，在环境治理、可持续资源开发、生态环保、清洁能源应用等领域，结合实践观察设计项目。\\n\\nE组.文化创意和区域合作：突出共融、共享，紧密围绕“一带一路”和京津冀、长三角、粤港澳大湾区以及成渝地区双城经济圈、长江中游城市群等区域合作，在工业设计、动漫广告、体育竞技和国际文化传播、对外交流培训、对外经贸等领域，结合实践观察设计项目。\\n\\n鼓励跨专业、跨学科、跨学院的合作项目。\\n\\n四、参赛作品要求\\n\\n1. 参赛项目应有较高立意，积极践行社会主义核心价值观。应符合国家相关法律法规规定、政策导向。应为参赛团队真实项目，不得侵犯他人知识产权，不得借用他人项目参赛；存在剽窃、盗用、提供虚假材料或违反相关法律法规的，一经发现将取消参赛相关权利并自负一切法律责任。已获往届“挑战杯”中国大学生创业计划竞赛、“创青春”全国大学生创业大赛全国金奖（特等奖）、银奖（一等奖）的项目，不可重复报名。\\n\\n2. 参赛项目以团队形式参赛，每个团队人数原则上不超过 15 人，每个项目指导教师原则上不超过 5 人。参赛项目涉及知识产权的，在报名时须提交具有法律效力的发明创造或专利技术所有人的书面授权许可、项目鉴定证书、专利证书等。对于已工商注册的项目，在报名时可提交相关证明材料（含单位概况、法定代表人情况、加载统一社会信用代码的营业执照、股权结构等材料）。已工商注册项目的负责人须为企业法定代表人。企业法定代表人在通知发布之日后进行变更的不予认可。参赛项目可提供项目实践成效、预期成效等其他相关材料（包括项目的社会效益、经济效益、带动就业情况等）。\\n\\n五、评审要点\\n\\n突出实践导向，在考察项目商业价值的基础上，更加注重考察学生了解社会现状、关注社会民生、解决社会问题的意识、能力和水平。具体包括项目的社会价值、实践过程、创新意义、发展前景和团队协作等方面。\\n\\n六、奖项设置\\n\\n1.各学院积极组织院级选拔赛，选拔优秀作品推荐至校级比赛（其中，院级比赛一等奖比例不超学院推报校赛作品总数20%，二等奖比例不超学院推报校赛作品总数30%，三等奖不限；获得上届学校“挑战杯”创业计划竞赛优秀组织奖的学院一等奖总数不能超过8件，其余学院一等奖总数不能超过6件）。\\n\\n2.校级比赛设一、二、三等奖。综合学院初赛举办情况、作品上报数量、入围校级等以上比赛情况，设立“优秀组织奖”。\\n\\n七、注意事项\\n\\n1.院级比赛学生参与率不得低于学院学生总数的25%，比赛结果要进行学院官网公示，公示不少于3天。\\n\\n2.所有推荐校赛的作品，均需提交完整获奖项目资料，并在当年大赛官网系统里完成报备。未完成官网系统报备的项目，取消校赛获奖等级，不予颁发校赛获奖证书。\\n\\n八、竞赛日程安排\\n\\n1.院级比赛阶段：2025年11月24日—2026年3', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-03-14 08:14:16', 311);

-- ----------------------------
-- Table structure for sys_post
-- ----------------------------
DROP TABLE IF EXISTS `sys_post`;
CREATE TABLE `sys_post`  (
  `post_id` bigint NOT NULL AUTO_INCREMENT COMMENT '岗位ID',
  `post_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '岗位编码',
  `post_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '岗位名称',
  `post_sort` int NOT NULL COMMENT '显示顺序',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '状态（0正常 1停用）',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`post_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '岗位信息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_post
-- ----------------------------
INSERT INTO `sys_post` VALUES (1, 'ceo', '董事长', 1, '0', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_post` VALUES (2, 'se', '项目经理', 2, '0', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_post` VALUES (3, 'hr', '人力资源', 3, '0', 'admin', '2026-01-15 06:28:53', '', NULL, '');
INSERT INTO `sys_post` VALUES (4, 'user', '普通员工', 4, '0', 'admin', '2026-01-15 06:28:53', '', NULL, '');

-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role`  (
  `role_id` bigint NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '角色名称',
  `role_key` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '角色权限字符串',
  `role_sort` int NOT NULL COMMENT '显示顺序',
  `data_scope` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '1' COMMENT '数据范围（1：全部数据权限 2：自定数据权限 3：本部门数据权限 4：本部门及以下数据权限）',
  `menu_check_strictly` tinyint(1) NULL DEFAULT 1 COMMENT '菜单树选择项是否关联显示',
  `dept_check_strictly` tinyint(1) NULL DEFAULT 1 COMMENT '部门树选择项是否关联显示',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '角色状态（0正常 1停用）',
  `del_flag` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`role_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 103 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '角色信息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_role
-- ----------------------------
INSERT INTO `sys_role` VALUES (1, '超级管理员', 'admin', 1, '1', 1, 1, '0', '0', 'admin', '2026-01-15 06:28:53', '', NULL, '超级管理员');
INSERT INTO `sys_role` VALUES (2, '普通角色', 'common', 2, '2', 1, 1, '0', '0', 'admin', '2026-01-15 06:28:53', 'admin', '2026-01-31 21:54:01', '普通角色');
INSERT INTO `sys_role` VALUES (100, '教师', 'teacher', 0, '1', 1, 1, '0', '0', 'admin', '2026-01-16 07:29:45', '', NULL, NULL);
INSERT INTO `sys_role` VALUES (101, '学生', 'student', 0, '1', 1, 1, '0', '0', 'admin', '2026-01-16 07:31:33', '', NULL, NULL);
INSERT INTO `sys_role` VALUES (102, '系统管理员', 'comp_admin', 0, '1', 1, 1, '0', '0', 'admin', '2026-01-16 07:32:15', 'admin', '2026-02-01 11:59:25', NULL);

-- ----------------------------
-- Table structure for sys_role_dept
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_dept`;
CREATE TABLE `sys_role_dept`  (
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `dept_id` bigint NOT NULL COMMENT '部门ID',
  PRIMARY KEY (`role_id`, `dept_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '角色和部门关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_role_dept
-- ----------------------------
INSERT INTO `sys_role_dept` VALUES (2, 100);
INSERT INTO `sys_role_dept` VALUES (2, 101);
INSERT INTO `sys_role_dept` VALUES (2, 105);

-- ----------------------------
-- Table structure for sys_role_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu`  (
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `menu_id` bigint NOT NULL COMMENT '菜单ID',
  PRIMARY KEY (`role_id`, `menu_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '角色和菜单关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_role_menu
-- ----------------------------
INSERT INTO `sys_role_menu` VALUES (2, 1);
INSERT INTO `sys_role_menu` VALUES (2, 2);
INSERT INTO `sys_role_menu` VALUES (2, 3);
INSERT INTO `sys_role_menu` VALUES (2, 100);
INSERT INTO `sys_role_menu` VALUES (2, 101);
INSERT INTO `sys_role_menu` VALUES (2, 102);
INSERT INTO `sys_role_menu` VALUES (2, 103);
INSERT INTO `sys_role_menu` VALUES (2, 104);
INSERT INTO `sys_role_menu` VALUES (2, 105);
INSERT INTO `sys_role_menu` VALUES (2, 106);
INSERT INTO `sys_role_menu` VALUES (2, 107);
INSERT INTO `sys_role_menu` VALUES (2, 108);
INSERT INTO `sys_role_menu` VALUES (2, 109);
INSERT INTO `sys_role_menu` VALUES (2, 110);
INSERT INTO `sys_role_menu` VALUES (2, 111);
INSERT INTO `sys_role_menu` VALUES (2, 112);
INSERT INTO `sys_role_menu` VALUES (2, 113);
INSERT INTO `sys_role_menu` VALUES (2, 114);
INSERT INTO `sys_role_menu` VALUES (2, 115);
INSERT INTO `sys_role_menu` VALUES (2, 116);
INSERT INTO `sys_role_menu` VALUES (2, 117);
INSERT INTO `sys_role_menu` VALUES (2, 500);
INSERT INTO `sys_role_menu` VALUES (2, 501);
INSERT INTO `sys_role_menu` VALUES (2, 1000);
INSERT INTO `sys_role_menu` VALUES (2, 1001);
INSERT INTO `sys_role_menu` VALUES (2, 1002);
INSERT INTO `sys_role_menu` VALUES (2, 1003);
INSERT INTO `sys_role_menu` VALUES (2, 1004);
INSERT INTO `sys_role_menu` VALUES (2, 1005);
INSERT INTO `sys_role_menu` VALUES (2, 1006);
INSERT INTO `sys_role_menu` VALUES (2, 1007);
INSERT INTO `sys_role_menu` VALUES (2, 1008);
INSERT INTO `sys_role_menu` VALUES (2, 1009);
INSERT INTO `sys_role_menu` VALUES (2, 1010);
INSERT INTO `sys_role_menu` VALUES (2, 1011);
INSERT INTO `sys_role_menu` VALUES (2, 1012);
INSERT INTO `sys_role_menu` VALUES (2, 1013);
INSERT INTO `sys_role_menu` VALUES (2, 1014);
INSERT INTO `sys_role_menu` VALUES (2, 1015);
INSERT INTO `sys_role_menu` VALUES (2, 1016);
INSERT INTO `sys_role_menu` VALUES (2, 1017);
INSERT INTO `sys_role_menu` VALUES (2, 1018);
INSERT INTO `sys_role_menu` VALUES (2, 1019);
INSERT INTO `sys_role_menu` VALUES (2, 1020);
INSERT INTO `sys_role_menu` VALUES (2, 1021);
INSERT INTO `sys_role_menu` VALUES (2, 1022);
INSERT INTO `sys_role_menu` VALUES (2, 1023);
INSERT INTO `sys_role_menu` VALUES (2, 1024);
INSERT INTO `sys_role_menu` VALUES (2, 1025);
INSERT INTO `sys_role_menu` VALUES (2, 1026);
INSERT INTO `sys_role_menu` VALUES (2, 1027);
INSERT INTO `sys_role_menu` VALUES (2, 1028);
INSERT INTO `sys_role_menu` VALUES (2, 1029);
INSERT INTO `sys_role_menu` VALUES (2, 1030);
INSERT INTO `sys_role_menu` VALUES (2, 1031);
INSERT INTO `sys_role_menu` VALUES (2, 1032);
INSERT INTO `sys_role_menu` VALUES (2, 1033);
INSERT INTO `sys_role_menu` VALUES (2, 1034);
INSERT INTO `sys_role_menu` VALUES (2, 1035);
INSERT INTO `sys_role_menu` VALUES (2, 1036);
INSERT INTO `sys_role_menu` VALUES (2, 1037);
INSERT INTO `sys_role_menu` VALUES (2, 1038);
INSERT INTO `sys_role_menu` VALUES (2, 1039);
INSERT INTO `sys_role_menu` VALUES (2, 1040);
INSERT INTO `sys_role_menu` VALUES (2, 1041);
INSERT INTO `sys_role_menu` VALUES (2, 1042);
INSERT INTO `sys_role_menu` VALUES (2, 1043);
INSERT INTO `sys_role_menu` VALUES (2, 1044);
INSERT INTO `sys_role_menu` VALUES (2, 1045);
INSERT INTO `sys_role_menu` VALUES (2, 1046);
INSERT INTO `sys_role_menu` VALUES (2, 1047);
INSERT INTO `sys_role_menu` VALUES (2, 1048);
INSERT INTO `sys_role_menu` VALUES (2, 1049);
INSERT INTO `sys_role_menu` VALUES (2, 1050);
INSERT INTO `sys_role_menu` VALUES (2, 1051);
INSERT INTO `sys_role_menu` VALUES (2, 1052);
INSERT INTO `sys_role_menu` VALUES (2, 1053);
INSERT INTO `sys_role_menu` VALUES (2, 1054);
INSERT INTO `sys_role_menu` VALUES (2, 1055);
INSERT INTO `sys_role_menu` VALUES (2, 1056);
INSERT INTO `sys_role_menu` VALUES (2, 1057);
INSERT INTO `sys_role_menu` VALUES (2, 1058);
INSERT INTO `sys_role_menu` VALUES (2, 1059);
INSERT INTO `sys_role_menu` VALUES (2, 1060);
INSERT INTO `sys_role_menu` VALUES (102, 2000);
INSERT INTO `sys_role_menu` VALUES (102, 2001);
INSERT INTO `sys_role_menu` VALUES (102, 2002);
INSERT INTO `sys_role_menu` VALUES (102, 2003);
INSERT INTO `sys_role_menu` VALUES (102, 2004);
INSERT INTO `sys_role_menu` VALUES (102, 2005);
INSERT INTO `sys_role_menu` VALUES (102, 2006);
INSERT INTO `sys_role_menu` VALUES (102, 2007);
INSERT INTO `sys_role_menu` VALUES (102, 2008);
INSERT INTO `sys_role_menu` VALUES (102, 2009);
INSERT INTO `sys_role_menu` VALUES (102, 2010);
INSERT INTO `sys_role_menu` VALUES (102, 2100);
INSERT INTO `sys_role_menu` VALUES (102, 2101);
INSERT INTO `sys_role_menu` VALUES (102, 2102);
INSERT INTO `sys_role_menu` VALUES (102, 2103);
INSERT INTO `sys_role_menu` VALUES (102, 2104);
INSERT INTO `sys_role_menu` VALUES (102, 2105);
INSERT INTO `sys_role_menu` VALUES (102, 2106);
INSERT INTO `sys_role_menu` VALUES (102, 2107);
INSERT INTO `sys_role_menu` VALUES (102, 2108);
INSERT INTO `sys_role_menu` VALUES (102, 2109);
INSERT INTO `sys_role_menu` VALUES (102, 2110);
INSERT INTO `sys_role_menu` VALUES (102, 2111);
INSERT INTO `sys_role_menu` VALUES (102, 2112);
INSERT INTO `sys_role_menu` VALUES (102, 2113);
INSERT INTO `sys_role_menu` VALUES (102, 2114);
INSERT INTO `sys_role_menu` VALUES (102, 2115);
INSERT INTO `sys_role_menu` VALUES (102, 2116);
INSERT INTO `sys_role_menu` VALUES (102, 2117);
INSERT INTO `sys_role_menu` VALUES (102, 2118);
INSERT INTO `sys_role_menu` VALUES (102, 2119);

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`  (
  `user_id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `dept_id` bigint NULL DEFAULT NULL COMMENT '部门ID',
  `user_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户账号',
  `nick_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户昵称',
  `user_type` varchar(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '00' COMMENT '用户类型（00系统用户）',
  `email` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '用户邮箱',
  `phonenumber` varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '手机号码',
  `sex` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '0' COMMENT '用户性别（0男 1女 2未知）',
  `avatar` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '头像地址',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '密码',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '0' COMMENT '账号状态（0正常 1停用）',
  `del_flag` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `login_ip` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '最后登录IP',
  `login_date` datetime NULL DEFAULT NULL COMMENT '最后登录时间',
  `pwd_update_date` datetime NULL DEFAULT NULL COMMENT '密码最后更新时间',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  `student_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `student_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `college_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `major_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `class_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  PRIMARY KEY (`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 139 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户信息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT INTO `sys_user` VALUES (1, 103, 'admin', '若依', '00', 'ry@163.com', '15888888888', '1', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', '2026-03-14 23:24:48', '2026-01-15 06:28:53', 'admin', '2026-01-15 06:28:53', '', NULL, '管理员', NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (2, 105, 'ry', '若依', '00', 'ry@qq.com', '15666666666', '1', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', '2026-01-15 06:28:53', '2026-01-15 06:28:53', 'admin', '2026-01-15 06:28:53', '', NULL, '测试员', NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (100, NULL, 'mengzhiqi666', 'mengzhiqi666', '00', '', '', '0', '', '$2a$10$OFFsMyv2fN146P96MDxA6..dZvVE.cIMmF8uuBHYXDSUpPuR2nhly', '0', '2', '127.0.0.1', '2026-01-16 16:46:21', '2026-01-16 16:44:52', '', '2026-01-16 08:48:27', 'admin', '2026-01-21 15:21:06', NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (101, NULL, 'aaa', 'aaa', '00', '', '', '0', '', '$2a$10$2gLnddYCHpydhNGAYeSclOikcjeq5LY1M3STc3iGoHgPu4v8V9HKG', '0', '2', '', NULL, '2026-01-16 16:48:33', '', '2026-01-16 08:48:34', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (102, NULL, 'teacher', 'teacher', '00', 'ry@qq.com', '', '0', '', '$2a$10$LbVwnXaqU9psNa8GaWeDXu1fcheYODlPlImqRoLviQmY7MM5JUYTi', '0', '2', '', NULL, NULL, 'admin', '2026-01-16 08:51:56', 'admin', '2026-01-21 15:21:17', NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (103, NULL, 'mzq', 'mzq', '00', '', '', '0', '', '$2a$10$RhaoeYd1c39Nf9A5A8Uq8.j0SVktmWX0Gmx8KOSfwtfY9z/6zPc7S', '0', '2', '127.0.0.1', '2026-01-24 18:37:51', '2026-01-21 23:28:06', '', '2026-01-21 15:31:45', 'admin', '2026-01-21 16:23:13', NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (104, NULL, 'teacher', 'teacher', '00', '', '', '0', '', '$2a$10$tEFPcbo8qctjDNmFrSw3H.FK4hSMSXJ02yOgYcYlQUxWAawqLweh2', '0', '0', '127.0.0.1', '2026-03-14 23:51:31', '2026-01-21 23:33:22', '', '2026-01-21 15:37:01', 'admin', '2026-02-01 14:02:21', NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (105, NULL, 'sysAdmin', 'sysAdmin', '00', '', '', '0', '', '$2a$10$oP3vWiDi7a1YI/T.QJpaSOicyZ3Qs7.wDpANA13o/vi0B6ybr/CZG', '0', '0', '127.0.0.1', '2026-03-14 16:14:08', '2026-01-21 23:46:47', '', '2026-01-21 15:50:26', 'admin', '2026-01-21 16:23:11', NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (106, NULL, 'student', 'student', '00', '1511441511@qq.com', '17347653930', '0', '', '$2a$10$2/zxr.IIxfShnwlAcwHLjO292v77PakoOw/7dzogkOilGSEzdgbuS', '0', '0', '127.0.0.1', '2026-03-14 22:59:50', '2026-01-22 01:01:08', '', '2026-01-21 17:04:47', 'admin', '2026-02-06 17:06:04', NULL, '李明', 'student', '人工智能学院', '计算机科学', '2301版');
INSERT INTO `sys_user` VALUES (107, NULL, 'test01', 'test01', '00', '', '', '0', '', '$2a$10$R7AA37ZtoqTfIGvmU3R3..teZF0.Xv4jTqzL2SsxUoseCD9iTJmXO', '0', '0', '127.0.0.1', '2026-01-28 21:49:10', '2026-01-28 21:48:51', '', '2026-01-28 21:48:51', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (108, NULL, 'st01', 'st01', '00', '', '', '0', '', '$2a$10$B.P6d49uZnV5cwsDGT3wJOJJ1gFgJJogkCMFXAyMcsoU8Q3/WvcU6', '0', '0', '1.196.151.224', '2026-02-04 17:51:50', '2026-01-28 22:18:46', '', '2026-01-28 22:18:45', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (109, NULL, 'st02', 'st02', '00', '', '', '0', '', '$2a$10$y1t.5juRN4784K2WT/3f0ed/2wz1Kmw1ZHYr.gi/EJv1HUryFMLC.', '0', '0', '127.0.0.1', '2026-02-01 11:22:11', '2026-01-29 13:20:27', '', '2026-01-29 13:20:26', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (110, NULL, 'tc_001', '教师001', '00', '', '', '0', '', '$2a$10$bmMQ.7dgxEs5DKZr0MThbeu0qz2Okb567GhuouH9uGgn1Baigfr0S', '0', '0', '127.0.0.1', '2026-02-26 00:00:06', NULL, 'admin', '2026-01-31 20:57:32', 'admin', '2026-03-12 13:35:11', NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (111, NULL, 'tc_002', '教师002', '00', '', '', '0', '', '$2a$10$YuPlKF2LKMqMJ7jgAAKnLepdUm9qfaiUINGy3hXi5sp8ozEf6mqke', '0', '0', '127.0.0.1', '2026-02-01 12:03:41', '2026-02-01 12:03:37', 'admin', '2026-01-31 20:57:32', '', '2026-02-01 12:03:37', NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (112, 100, 'comp_admin', 'comp_admin', '00', '', '', '0', '', '$2a$10$lEvonRZRjYWltt.yYpFZWu.a7mqF7N3mmxtupmIJEV06GwzY4CWra', '0', '0', '127.0.0.1', '2026-02-01 12:00:17', NULL, 'admin', '2026-02-01 12:00:01', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (113, NULL, 'teacher123', 'teacher123', '00', '', '', '0', '', '123456', '0', '0', '', NULL, NULL, 'admin', '2026-02-01 13:50:47', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (114, NULL, 'teacher1', 'teacher1', '00', '', '', '0', '', '123456', '0', '0', '', NULL, NULL, 'admin', '2026-02-01 13:55:41', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (115, NULL, 'teacher_001', '教师001', '00', '', '', '0', '', '$2a$10$95ZVFmIB20OquJlN0XaTJ.acrZl0wzKIpwO6LETacWYpRJi/VhRSG', '0', '0', '127.0.0.1', '2026-03-04 21:45:39', NULL, 'admin', '2026-02-01 13:56:18', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (116, NULL, '123tea', '123tea', '00', '', '', '0', '', '123456', '0', '0', '', NULL, NULL, 'admin', '2026-02-01 14:14:35', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (117, NULL, 'student0201', 'student0201', '00', '', '', '0', '', '$2a$10$xE2SxCA7WESTtvmRo9Iu..sjiodNcR1Tb3Gk12LYyNTuAadGxH9oq', '0', '0', '127.0.0.1', '2026-02-01 16:14:00', '2026-02-01 14:28:45', '', '2026-02-01 14:28:45', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (118, NULL, '1', '1', '00', '', '', '0', '', '111111', '0', '0', '', NULL, NULL, 'admin', '2026-02-02 01:07:52', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (119, NULL, '0202', '0202', '00', '2761269289@qq.com', '', '0', '', 'admin123', '0', '0', '', NULL, NULL, 'admin', '2026-02-02 02:15:08', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (120, NULL, 'student22', 'student22', '00', '', '', '0', '', '$2a$10$v4TXnR7DmbrReLEBQWNUS.zUAT7i6LlFc0htbDipbw3fPJrST4OrO', '0', '0', '182.118.237.161', '2026-02-02 21:14:08', '2026-02-02 21:13:04', '', '2026-02-02 13:13:04', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (121, NULL, '20250003', '20250003', '00', '3059547205@qq.com', '18569256855', '0', '/profile/avatar/2026/03/10/1a34e43f3f2f49f18dafcf70430af48e.jpg', '$2a$10$QwqoyuRgO9zF829GaLFZq.vcAT1XaV/oDRP8KrGKgYBU7KxLSTCfq', '0', '0', '127.0.0.1', '2026-03-15 01:51:51', '2026-02-02 21:26:38', '', '2026-02-02 13:26:38', '', '2026-03-10 15:54:39', NULL, '小红', '20250003', '计算机学院', '人工智能', '人工智能2501');
INSERT INTO `sys_user` VALUES (123, NULL, '派大星', '派大星', '00', '', '', '0', '', 'paidaxing', '0', '0', '', NULL, NULL, 'admin', '2026-02-04 09:55:40', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (124, NULL, '20250004', '20250004', '00', '5588840568@qq.com', '15965268525', '0', '/profile/avatar/2026/03/03/dbb8861b85f642679b5ea5fc1fef5684.png', '$2a$10$eGgNz6buoR7gcOIJbDr2AOxv9e4BiU/iSaJ4LigvJQeUg9EJhVUx6', '0', '0', '127.0.0.1', '2026-03-11 12:49:41', '2026-02-04 23:57:08', '', '2026-02-04 16:00:58', '', '2026-03-02 16:35:36', NULL, '王芳', '20250004', '计算机学院', '软件工程', '2502');
INSERT INTO `sys_user` VALUES (126, NULL, 'wwwang', 'wwwang', '00', '', '', '0', '', '$2a$10$4efsKiCsIxR6/pHT/C9JDunhcaH81JqAul4LfxhBdSiaSpgs8iNT6', '0', '0', '127.0.0.1', '2026-03-13 18:39:59', '2026-03-11 22:01:30', '', '2026-03-11 14:05:51', '', NULL, NULL, '用户80217569', NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (127, NULL, 'mzq', 'mzq', '00', '1111@126.com', '18762212134', '0', '', '$2a$10$zkovjtuBLDM9Xs/nPQAF6uCKygulNHbwI53eq2DpGhCmPpSEstFgK', '0', '0', '127.0.0.1', '2026-03-13 22:44:09', '2026-03-11 22:09:22', '', '2026-03-11 14:13:43', '', '2026-03-11 15:36:00', NULL, 'mzq', 'mzq', '人工智能学院', '软件工程', '2407');
INSERT INTO `sys_user` VALUES (131, NULL, '241210200624', '241210200624', '00', '1529408479@qq.com', '19283970270', '0', '', '$2a$10$AeWELVqJ3Pb2VmzPH5vqF.5q3I3w/JibrOj/8YiXG4J0JLTxGIK7K', '0', '0', '127.0.0.1', '2026-03-13 14:31:15', '2026-03-12 20:45:54', '', '2026-03-12 12:45:54', '', '2026-03-12 12:52:54', NULL, '蒋真娇', '241210200624', '人工智能学院', '人工智能', '2406');
INSERT INTO `sys_user` VALUES (132, NULL, '241210200327', '241210200327', '00', '949323421@qq.com', '19337702526', '0', '/profile/avatar/2026/03/12/ee75dc33d0124a4799ac56106f295e40.jpg', '$2a$10$mO5SdPxzc0jBeKLA/k6.j.qmMCYGKPeFWF5UpNwequdpRYlVw6kc2', '0', '0', '127.0.0.1', '2026-03-15 11:47:08', '2026-03-12 20:46:13', '', '2026-03-12 12:46:13', '', '2026-03-12 12:55:10', NULL, '王倩', '241210200327', '人工智能学院', '计算机科学', '大数据2403');
INSERT INTO `sys_user` VALUES (133, NULL, '241210100332', '241210100332', '00', '3201448650@qq.com', '13526821782', '1', '', '$2a$10$vLgGqMo3CTwfY9SRpLrBdOW8Ka23VQD/xeS/0uruV4OTPlZjop5HC', '0', '0', '127.0.0.1', '2026-03-13 00:03:43', '2026-03-12 20:48:01', '', '2026-03-12 12:48:00', '', '2026-03-12 12:55:20', NULL, '祝悦', '241210100332', '人工智能学院', '人工智能', '2403');
INSERT INTO `sys_user` VALUES (134, NULL, '241210200625', '241210200625', '00', '2250687905@qq.com', '18317671601', '1', '', '$2a$10$kJwKQFF4h8XbWjSp8OAvruoWNAjYdQ7YIgjTY6tubSv0/NH3La0Wm', '0', '0', '127.0.0.1', '2026-03-13 14:50:49', '2026-03-12 21:04:14', '', '2026-03-12 13:04:22', '', '2026-03-12 13:07:08', NULL, '李孟圜', '241210200625', '人工智能学院', '软件工程', '大数据2406');
INSERT INTO `sys_user` VALUES (135, NULL, '王弯弯', 'wwwang', '00', '', '15038298401', '0', '', '123456', '0', '0', '', NULL, NULL, 'admin', '2026-03-12 13:28:51', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (136, NULL, '241210200830', '241210200830', '00', '30845704655@qq.com', '15249603496', '1', '', '$2a$10$6suFIZb/5zcmY9KqK/NlS.jpDoTCu7NkRY.ttjonwbgmJjl7XOUYK', '0', '0', '127.0.0.1', '2026-03-12 21:44:54', '2026-03-12 21:43:45', '', '2026-03-12 13:43:46', '', '2026-03-12 13:48:26', NULL, '唐依凡', '241210200830', '人工智能学院', '计算机科学', '大数据2408班');
INSERT INTO `sys_user` VALUES (137, NULL, '241210200626', '241210200626', '00', '15323411550@qq.com', '15323411550', '1', '', '$2a$10$Of2S99CxdcBcrbIJUKfja.SJfktsSc9H2zKg6GDt1QOlzO44NKQl6', '0', '0', '127.0.0.1', '2026-03-13 14:45:25', '2026-03-13 14:45:19', '', '2026-03-13 06:45:23', '', '2026-03-13 06:48:47', NULL, '豆包', '241210200626', '计算机学院', '软件工程', '大数据2406');
INSERT INTO `sys_user` VALUES (138, NULL, 'stu0314', 'stu0314', '00', '', '', '0', '', '$2a$10$9GgZ1YaXEpaiv.tc0NKf3OEehJzPMjR/c9zwClSRk0uNXREed7wVu', '0', '0', '127.0.0.1', '2026-03-14 22:53:07', '2026-03-14 19:25:31', '', '2026-03-14 11:25:31', '', NULL, NULL, '用户27607174', NULL, NULL, NULL, NULL);

-- ----------------------------
-- Table structure for sys_user_post
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_post`;
CREATE TABLE `sys_user_post`  (
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `post_id` bigint NOT NULL COMMENT '岗位ID',
  PRIMARY KEY (`user_id`, `post_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户与岗位关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_user_post
-- ----------------------------
INSERT INTO `sys_user_post` VALUES (1, 1);
INSERT INTO `sys_user_post` VALUES (2, 2);

-- ----------------------------
-- Table structure for sys_user_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role`  (
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`user_id`, `role_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户和角色关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_user_role
-- ----------------------------
INSERT INTO `sys_user_role` VALUES (1, 1);
INSERT INTO `sys_user_role` VALUES (2, 2);
INSERT INTO `sys_user_role` VALUES (104, 100);
INSERT INTO `sys_user_role` VALUES (105, 102);
INSERT INTO `sys_user_role` VALUES (106, 101);
INSERT INTO `sys_user_role` VALUES (108, 101);
INSERT INTO `sys_user_role` VALUES (109, 101);
INSERT INTO `sys_user_role` VALUES (110, 100);
INSERT INTO `sys_user_role` VALUES (111, 100);
INSERT INTO `sys_user_role` VALUES (112, 102);
INSERT INTO `sys_user_role` VALUES (113, 100);
INSERT INTO `sys_user_role` VALUES (114, 100);
INSERT INTO `sys_user_role` VALUES (115, 100);
INSERT INTO `sys_user_role` VALUES (116, 100);
INSERT INTO `sys_user_role` VALUES (117, 101);
INSERT INTO `sys_user_role` VALUES (118, 100);
INSERT INTO `sys_user_role` VALUES (119, 100);
INSERT INTO `sys_user_role` VALUES (120, 101);
INSERT INTO `sys_user_role` VALUES (121, 101);
INSERT INTO `sys_user_role` VALUES (122, 101);
INSERT INTO `sys_user_role` VALUES (123, 100);
INSERT INTO `sys_user_role` VALUES (124, 101);
INSERT INTO `sys_user_role` VALUES (126, 100);
INSERT INTO `sys_user_role` VALUES (127, 101);
INSERT INTO `sys_user_role` VALUES (128, 101);
INSERT INTO `sys_user_role` VALUES (129, 101);
INSERT INTO `sys_user_role` VALUES (130, 101);
INSERT INTO `sys_user_role` VALUES (131, 101);
INSERT INTO `sys_user_role` VALUES (132, 101);
INSERT INTO `sys_user_role` VALUES (133, 101);
INSERT INTO `sys_user_role` VALUES (134, 101);
INSERT INTO `sys_user_role` VALUES (135, 100);
INSERT INTO `sys_user_role` VALUES (136, 101);
INSERT INTO `sys_user_role` VALUES (137, 101);
INSERT INTO `sys_user_role` VALUES (138, 101);

-- ----------------------------
-- Table structure for tb_teacher_team
-- ----------------------------
DROP TABLE IF EXISTS `tb_teacher_team`;
CREATE TABLE `tb_teacher_team`  (
  `id` int NOT NULL COMMENT '主键id',
  `phone` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '教师手机号',
  `team_id` int NULL DEFAULT NULL COMMENT '关联队伍id',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_teacher_team
-- ----------------------------

-- ----------------------------
-- Table structure for teacher_info
-- ----------------------------
DROP TABLE IF EXISTS `teacher_info`;
CREATE TABLE `teacher_info`  (
  `teacher_id` bigint NOT NULL COMMENT '教师ID，对应 sys_user.user_id',
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '教师真实姓名',
  `sex` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '性别（0男 1女）',
  `unit` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '单位',
  `title` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '职称',
  `position` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '职务',
  `political_status` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '政治面貌',
  `birth_date` date NULL DEFAULT NULL COMMENT '出生年月',
  PRIMARY KEY (`teacher_id`) USING BTREE,
  CONSTRAINT `fk_teacher_user` FOREIGN KEY (`teacher_id`) REFERENCES `sys_user` (`user_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '教师扩展信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of teacher_info
-- ----------------------------
INSERT INTO `teacher_info` VALUES (102, '张三', '0', '计算机学院', '讲师', '班主任', '中共党员', '1985-06-12');
INSERT INTO `teacher_info` VALUES (104, '李四', '1', '人工智能学院', '副教授', '系主任', '中共预备党员', '1982-03-23');
INSERT INTO `teacher_info` VALUES (110, '王五', '0', '数学学院', '教授', '院长', '中共党员', '1978-11-05');
INSERT INTO `teacher_info` VALUES (111, '赵六', '1', '电子信息学院', '副教授', '教研室主任', '群众', '1980-08-17');
INSERT INTO `teacher_info` VALUES (115, '钱七', '0', '计算机学院', '讲师', '教师', '共青团员', '1990-12-02');
INSERT INTO `teacher_info` VALUES (116, '孙八', '1', '人工智能学院', '讲师', '教师', '群众', '1992-07-15');

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `user_id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID，主键',
  `account` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '登录账号，唯一',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户昵称',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户密码',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户手机号',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户邮箱',
  `role` enum('学生','教师','学校管理员','系统管理员') CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户角色：学生、教师、学校管理员、系统管理员',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '用户创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '用户更新时间',
  PRIMARY KEY (`user_id`) USING BTREE,
  UNIQUE INDEX `account`(`account` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, 'sysadmin', '系统管理员', 'sysadmin123', NULL, NULL, '系统管理员', '2026-01-27 20:52:45', '2026-01-27 20:52:45');
INSERT INTO `user` VALUES (2, 'admin1', '学校管理员1', 'admin123', NULL, NULL, '学校管理员', '2026-01-27 20:52:45', '2026-01-27 20:52:45');

SET FOREIGN_KEY_CHECKS = 1;
