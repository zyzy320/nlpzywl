/*
 Navicat Premium Dump SQL

 Source Server         : localhost_3306
 Source Server Type    : MySQL
 Source Server Version : 80039 (8.0.39)
 Source Host           : localhost:3306
 Source Schema         : competition0127

 Target Server Type    : MySQL
 Target Server Version : 80039 (8.0.39)
 File Encoding         : 65001

 Date: 27/01/2026 21:38:22
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for competition
-- ----------------------------
DROP TABLE IF EXISTS `competition`;
CREATE TABLE `competition`  (
  `competition_id` bigint NOT NULL AUTO_INCREMENT COMMENT '竞赛ID，主键',
  `competition_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '竞赛名称',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '竞赛描述',
  `competition_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '竞赛类型（算法设计、软件开发、创新创业等）',
  `register_start_time` datetime NOT NULL COMMENT '报名开始时间',
  `register_end_time` datetime NOT NULL COMMENT '报名结束时间',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '竞赛创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '竞赛更新时间',
  PRIMARY KEY (`competition_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 17 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of competition
-- ----------------------------
INSERT INTO `competition` VALUES (1, '数学建模竞赛', '本次竞赛主要考察参赛者的数学建模能力', '创新创业', '2026-03-01 00:00:00', '2026-03-30 23:59:59', '2026-01-27 20:52:45', '2026-01-27 20:52:45');
INSERT INTO `competition` VALUES (2, '蓝桥杯程序设计竞赛', '分组科学,新手友好，适合大一学生参加的算法竞赛', '算法设计', '2026-02-01 00:00:00', '2026-03-15 23:59:59', '2026-01-27 21:37:27', '2026-01-27 21:37:27');
INSERT INTO `competition` VALUES (3, '全国高校计算机能力挑战赛', '分组科学,新手友好，支持个人或团队参赛', '算法设计', '2026-02-01 00:00:00', '2026-03-15 23:59:59', '2026-01-27 21:37:27', '2026-01-27 21:37:27');
INSERT INTO `competition` VALUES (4, '中国高校计算机大赛-团体程序设计天梯赛', '10人团体赛，强调团队协作,证书保研优势显著', '算法设计', '2026-03-01 00:00:00', '2026-04-15 23:59:59', '2026-01-27 21:37:27', '2026-01-27 21:37:27');
INSERT INTO `competition` VALUES (5, 'ACM-ICPC', '算法\"奥林匹克\"，顶尖企业认可度高，3人组队', '算法设计', '2026-06-01 00:00:00', '2026-08-31 23:59:59', '2026-01-27 21:37:27', '2026-01-27 21:37:27');
INSERT INTO `competition` VALUES (6, '蓝桥杯-网络安全赛道', '适合未来想要走网络安全方向的同学', '软件开发', '2026-02-01 00:00:00', '2026-03-15 23:59:59', '2026-01-27 21:37:27', '2026-01-27 21:37:27');
INSERT INTO `competition` VALUES (7, '全国大学生信息安全与对抗技术竞赛', '适合网络安全方向，个人或团队参赛', '软件开发', '2026-02-01 00:00:00', '2026-03-31 23:59:59', '2026-01-27 21:37:27', '2026-01-27 21:37:27');
INSERT INTO `competition` VALUES (8, '睿抗机器人开发者大赛-大数据赛道', '适合未来想要走大数据开发方向的同学', '软件开发', '2026-04-01 00:00:00', '2026-06-30 23:59:59', '2026-01-27 21:37:27', '2026-01-27 21:37:27');
INSERT INTO `competition` VALUES (9, '全球校园人工智能算法精英大赛', '适合未来想要走人工智能算法方向的同学', '算法设计', '2026-03-01 00:00:00', '2026-04-30 23:59:59', '2026-01-27 21:37:27', '2026-01-27 21:37:27');
INSERT INTO `competition` VALUES (10, '科大讯飞AI开发者大赛(算法赛)', '适合AI算法方向，个人或团队参赛，每年6-10月举办', '算法设计', '2026-04-01 00:00:00', '2026-05-31 23:59:59', '2026-01-27 21:37:27', '2026-01-27 21:37:27');
INSERT INTO `competition` VALUES (11, '华为ICT大赛', '适合未来想要走网络、运维等方向的学生', '软件开发', '2026-08-01 00:00:00', '2026-09-30 23:59:59', '2026-01-27 21:37:27', '2026-01-27 21:37:27');
INSERT INTO `competition` VALUES (12, '\"中国软件杯\"大学生软件设计大赛', '企业命题类赛事,项目经历适合写入简历中', '软件开发', '2026-01-01 00:00:00', '2026-02-28 23:59:59', '2026-01-27 21:37:27', '2026-01-27 21:37:27');
INSERT INTO `competition` VALUES (13, '中国大学生服务外包创新创业大赛', '企业命题类赛事,项目经历适合写入简历中', '创新创业', '2026-09-01 00:00:00', '2026-11-30 23:59:59', '2026-01-27 21:37:27', '2026-01-27 21:37:27');
INSERT INTO `competition` VALUES (14, '全国大学生智能汽车竞赛', '覆盖自动控制、传感技术、嵌入式开发全流程', '软件开发', '2026-02-01 00:00:00', '2026-04-30 23:59:59', '2026-01-27 21:37:27', '2026-01-27 21:37:27');
INSERT INTO `competition` VALUES (15, '中国国际大学生创新大赛(原互联网+)', '竞赛含金量高，适合各年级学生参加', '创新创业', '2026-02-01 00:00:00', '2026-04-30 23:59:59', '2026-01-27 21:37:27', '2026-01-27 21:37:27');
INSERT INTO `competition` VALUES (16, '\"挑战杯\"全国大学生课外学术科技作品竞赛', '竞赛含金量高，奇数年举办', '创新创业', '2026-01-01 00:00:00', '2026-02-28 23:59:59', '2026-01-27 21:37:27', '2026-01-27 21:37:27');

-- ----------------------------
-- Table structure for competition_participation
-- ----------------------------
DROP TABLE IF EXISTS `competition_participation`;
CREATE TABLE `competition_participation`  (
  `participation_id` bigint NOT NULL COMMENT '参赛ID（等于报名ID）',
  `ppt_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'PPT材料路径',
  `pdf_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'PDF材料路径',
  `submit_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
  `final_score` decimal(5, 2) NULL DEFAULT NULL COMMENT '最终得分',
  `participation_status` enum('未提交','已提交','已评分') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '未提交',
  PRIMARY KEY (`participation_id`) USING BTREE,
  CONSTRAINT `competition_participation_ibfk_1` FOREIGN KEY (`participation_id`) REFERENCES `competition_register` (`register_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of competition_participation
-- ----------------------------
INSERT INTO `competition_participation` VALUES (1, 'path_to_ppt.ppt', 'path_to_pdf.pdf', '2026-01-27 20:52:45', NULL, '未提交');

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
  CONSTRAINT `competition_permissions_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `competition_permissions_ibfk_2` FOREIGN KEY (`competition_id`) REFERENCES `competition` (`competition_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `competition_permissions_chk_1` CHECK (`permission_id` in (0,1))
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of competition_permissions
-- ----------------------------
INSERT INTO `competition_permissions` VALUES (2, 1, 1);

-- ----------------------------
-- Table structure for competition_register
-- ----------------------------
DROP TABLE IF EXISTS `competition_register`;
CREATE TABLE `competition_register`  (
  `register_id` bigint NOT NULL AUTO_INCREMENT COMMENT '报名ID，主键',
  `competition_id` bigint NULL DEFAULT NULL COMMENT '关联竞赛ID，外键',
  `team_id` bigint NULL DEFAULT NULL COMMENT '关联队伍ID，外键',
  `team_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '队伍名称',
  `user_id` bigint NULL DEFAULT NULL COMMENT '报名人用户ID（sys_user表）',
  `register_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
  PRIMARY KEY (`register_id`) USING BTREE,
  UNIQUE INDEX `competition_user`(`competition_id` ASC, `user_id` ASC) USING BTREE COMMENT '联合唯一约束：竞赛ID和用户ID（每个用户在一个竞赛中只能报名一次）',
  INDEX `team_id`(`team_id` ASC) USING BTREE,
  INDEX `user_id`(`user_id` ASC) USING BTREE,
  CONSTRAINT `competition_register_ibfk_1` FOREIGN KEY (`competition_id`) REFERENCES `competition` (`competition_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `competition_register_ibfk_2` FOREIGN KEY (`team_id`) REFERENCES `team` (`team_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of competition_register
-- ----------------------------
INSERT INTO `competition_register` VALUES (1, 1, 1, '队伍A', 1, '2026-01-27 20:52:45');

-- ----------------------------
-- Table structure for competition_score
-- ----------------------------
DROP TABLE IF EXISTS `competition_score`;
CREATE TABLE `competition_score`  (
  `score_id` bigint NOT NULL AUTO_INCREMENT COMMENT '评分ID，主键',
  `participation_id` bigint NULL DEFAULT NULL COMMENT '参赛ID，外键',
  `reviewer_id` bigint NULL DEFAULT NULL COMMENT '评审人ID，外键',
  `reviewer_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '评审人姓名',
  `score` decimal(5, 2) NULL DEFAULT NULL COMMENT '得分',
  `comment` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '评语',
  `score_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评分时间',
  PRIMARY KEY (`score_id`) USING BTREE,
  INDEX `participation_id`(`participation_id` ASC) USING BTREE,
  INDEX `reviewer_id`(`reviewer_id` ASC) USING BTREE,
  CONSTRAINT `competition_score_ibfk_1` FOREIGN KEY (`participation_id`) REFERENCES `competition_participation` (`participation_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `competition_score_ibfk_2` FOREIGN KEY (`reviewer_id`) REFERENCES `user` (`user_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of competition_score
-- ----------------------------
INSERT INTO `competition_score` VALUES (1, 1, 2, NULL, 95.00, '非常好的作品！', '2026-01-27 20:52:45');

-- ----------------------------
-- Table structure for team
-- ----------------------------
DROP TABLE IF EXISTS `team`;
CREATE TABLE `team`  (
  `team_id` bigint NOT NULL AUTO_INCREMENT COMMENT '队伍ID，主键',
  `competition_id` bigint NULL DEFAULT NULL COMMENT '关联竞赛ID，外键',
  `team_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '队伍名称',
  `team_members` json NOT NULL COMMENT '队伍成员信息，JSON格式存储',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '队伍创建时间',
  PRIMARY KEY (`team_id`) USING BTREE,
  INDEX `competition_id`(`competition_id` ASC) USING BTREE,
  CONSTRAINT `team_ibfk_1` FOREIGN KEY (`competition_id`) REFERENCES `competition` (`competition_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of team
-- ----------------------------
INSERT INTO `team` VALUES (1, 1, '队伍A', '[{\"name\": \"张三\", \"major\": \"计算机\", \"student_no\": \"2023001\", \"teacher_name\": \"王老师\"}]', '2026-01-27 20:52:45');

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `user_id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID，主键',
  `account` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '登录账号，唯一',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '用户昵称',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户密码',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '用户手机号',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '用户邮箱',
  `role` enum('学生','教师','学校管理员','系统管理员') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户角色：学生、教师、学校管理员、系统管理员',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '用户创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '用户更新时间',
  PRIMARY KEY (`user_id`) USING BTREE,
  UNIQUE INDEX `account`(`account` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, 'sysadmin', '系统管理员', 'sysadmin123', NULL, NULL, '系统管理员', '2026-01-27 20:52:45', '2026-01-27 20:52:45');
INSERT INTO `user` VALUES (2, 'admin1', '学校管理员1', 'admin123', NULL, NULL, '学校管理员', '2026-01-27 20:52:45', '2026-01-27 20:52:45');

SET FOREIGN_KEY_CHECKS = 1;
