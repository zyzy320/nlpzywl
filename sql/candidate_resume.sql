-- 求职者结构化简历表及演示数据
-- 可重复执行：建表使用 IF NOT EXISTS，演示简历使用唯一键更新。

CREATE TABLE IF NOT EXISTS `candidate_resume` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '简历ID',
  `user_id` bigint NOT NULL COMMENT '求职者用户ID',
  `resume_name` varchar(100) NOT NULL COMMENT '简历名称',
  `resume_type` varchar(20) NOT NULL DEFAULT 'generated' COMMENT '简历类型：generated/uploaded',
  `real_name` varchar(50) DEFAULT NULL COMMENT '姓名',
  `phone` varchar(30) DEFAULT NULL COMMENT '联系电话',
  `email` varchar(100) DEFAULT NULL COMMENT '电子邮箱',
  `city` varchar(80) DEFAULT NULL COMMENT '所在城市',
  `photo_url` varchar(500) DEFAULT NULL COMMENT '个人照片访问地址',
  `photo_object_key` varchar(255) DEFAULT NULL COMMENT '个人照片MinIO对象名',
  `resume_file_url` varchar(500) DEFAULT NULL COMMENT '简历文件访问地址',
  `resume_object_key` varchar(255) DEFAULT NULL COMMENT '简历文件MinIO对象名',
  `original_file_name` varchar(255) DEFAULT NULL COMMENT '上传原始文件名',
  `target_positions` json DEFAULT NULL COMMENT '目标岗位(JSON数组)',
  `education` varchar(50) DEFAULT NULL COMMENT '最高学历',
  `education_experience` text COMMENT '详细教育经历',
  `work_years` decimal(4,1) DEFAULT NULL COMMENT '工作/项目年限',
  `skills` json NOT NULL COMMENT '技能(JSON数组)',
  `work_experience` text COMMENT '工作经历',
  `project_experience` text COMMENT '项目经历',
  `certificates` json DEFAULT NULL COMMENT '证书(JSON数组)',
  `professional_summary` text COMMENT '个人简介',
  `is_default` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否默认简历',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_candidate_resume_user_name` (`user_id`, `resume_name`),
  KEY `idx_candidate_resume_user_default` (`user_id`, `is_default`),
  CONSTRAINT `fk_candidate_resume_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='求职者结构化简历';

SET @candidate_resume_db = DATABASE();
SET @candidate_resume_sql = (SELECT IF(COUNT(*) = 0, 'ALTER TABLE `candidate_resume` ADD COLUMN `resume_type` varchar(20) NOT NULL DEFAULT ''generated'' COMMENT ''简历类型：generated/uploaded'' AFTER `resume_name`', 'SELECT 1') FROM information_schema.columns WHERE table_schema = @candidate_resume_db AND table_name = 'candidate_resume' AND column_name = 'resume_type'); PREPARE stmt FROM @candidate_resume_sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @candidate_resume_sql = (SELECT IF(COUNT(*) = 0, 'ALTER TABLE `candidate_resume` ADD COLUMN `phone` varchar(30) DEFAULT NULL COMMENT ''联系电话'' AFTER `real_name`', 'SELECT 1') FROM information_schema.columns WHERE table_schema = @candidate_resume_db AND table_name = 'candidate_resume' AND column_name = 'phone'); PREPARE stmt FROM @candidate_resume_sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @candidate_resume_sql = (SELECT IF(COUNT(*) = 0, 'ALTER TABLE `candidate_resume` ADD COLUMN `email` varchar(100) DEFAULT NULL COMMENT ''电子邮箱'' AFTER `phone`', 'SELECT 1') FROM information_schema.columns WHERE table_schema = @candidate_resume_db AND table_name = 'candidate_resume' AND column_name = 'email'); PREPARE stmt FROM @candidate_resume_sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @candidate_resume_sql = (SELECT IF(COUNT(*) = 0, 'ALTER TABLE `candidate_resume` ADD COLUMN `city` varchar(80) DEFAULT NULL COMMENT ''所在城市'' AFTER `email`', 'SELECT 1') FROM information_schema.columns WHERE table_schema = @candidate_resume_db AND table_name = 'candidate_resume' AND column_name = 'city'); PREPARE stmt FROM @candidate_resume_sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @candidate_resume_sql = (SELECT IF(COUNT(*) = 0, 'ALTER TABLE `candidate_resume` ADD COLUMN `photo_url` varchar(500) DEFAULT NULL COMMENT ''个人照片访问地址'' AFTER `city`', 'SELECT 1') FROM information_schema.columns WHERE table_schema = @candidate_resume_db AND table_name = 'candidate_resume' AND column_name = 'photo_url'); PREPARE stmt FROM @candidate_resume_sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @candidate_resume_sql = (SELECT IF(COUNT(*) = 0, 'ALTER TABLE `candidate_resume` ADD COLUMN `photo_object_key` varchar(255) DEFAULT NULL COMMENT ''个人照片MinIO对象名'' AFTER `photo_url`', 'SELECT 1') FROM information_schema.columns WHERE table_schema = @candidate_resume_db AND table_name = 'candidate_resume' AND column_name = 'photo_object_key'); PREPARE stmt FROM @candidate_resume_sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @candidate_resume_sql = (SELECT IF(COUNT(*) = 0, 'ALTER TABLE `candidate_resume` ADD COLUMN `resume_file_url` varchar(500) DEFAULT NULL COMMENT ''简历文件访问地址'' AFTER `photo_object_key`', 'SELECT 1') FROM information_schema.columns WHERE table_schema = @candidate_resume_db AND table_name = 'candidate_resume' AND column_name = 'resume_file_url'); PREPARE stmt FROM @candidate_resume_sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @candidate_resume_sql = (SELECT IF(COUNT(*) = 0, 'ALTER TABLE `candidate_resume` ADD COLUMN `resume_object_key` varchar(255) DEFAULT NULL COMMENT ''简历文件MinIO对象名'' AFTER `resume_file_url`', 'SELECT 1') FROM information_schema.columns WHERE table_schema = @candidate_resume_db AND table_name = 'candidate_resume' AND column_name = 'resume_object_key'); PREPARE stmt FROM @candidate_resume_sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @candidate_resume_sql = (SELECT IF(COUNT(*) = 0, 'ALTER TABLE `candidate_resume` ADD COLUMN `original_file_name` varchar(255) DEFAULT NULL COMMENT ''上传原始文件名'' AFTER `resume_object_key`', 'SELECT 1') FROM information_schema.columns WHERE table_schema = @candidate_resume_db AND table_name = 'candidate_resume' AND column_name = 'original_file_name'); PREPARE stmt FROM @candidate_resume_sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @candidate_resume_sql = (SELECT IF(COUNT(*) = 0, 'ALTER TABLE `candidate_resume` ADD COLUMN `education_experience` text COMMENT ''详细教育经历'' AFTER `education`', 'SELECT 1') FROM information_schema.columns WHERE table_schema = @candidate_resume_db AND table_name = 'candidate_resume' AND column_name = 'education_experience'); PREPARE stmt FROM @candidate_resume_sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @candidate_resume_sql = (SELECT IF(COUNT(*) = 0, 'ALTER TABLE `candidate_resume` ADD COLUMN `work_experience` text COMMENT ''工作经历'' AFTER `skills`', 'SELECT 1') FROM information_schema.columns WHERE table_schema = @candidate_resume_db AND table_name = 'candidate_resume' AND column_name = 'work_experience'); PREPARE stmt FROM @candidate_resume_sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @demo_candidate_user_id = (
  SELECT u.user_id
  FROM sys_user u
  JOIN sys_user_role ur ON ur.user_id = u.user_id
  JOIN sys_role r ON r.role_id = ur.role_id
  WHERE u.del_flag = '0'
    AND r.role_key IN ('candidate', 'student')
  ORDER BY CASE WHEN u.user_id = 106 THEN 0 ELSE 1 END, u.user_id
  LIMIT 1
);

INSERT INTO `candidate_resume` (
  `user_id`, `resume_name`, `real_name`, `target_positions`, `education`,
  `work_years`, `skills`, `project_experience`, `certificates`,
  `professional_summary`, `is_default`
) SELECT
  @demo_candidate_user_id,
  '林晓_Java与AI应用工程师_演示简历',
  '林晓',
  JSON_ARRAY('Java后端开发工程师', 'AI应用工程师', '云原生开发工程师'),
  '本科',
  3.0,
  JSON_ARRAY(
    'Java', 'Spring Boot', 'Spring Cloud', 'MyBatis', 'MySQL', 'Redis',
    'RabbitMQ', 'Docker', 'Linux', 'Git', 'Python', 'Vue', 'RESTful API'
  ),
  '参与企业级招聘服务平台开发，负责岗位、简历与人岗匹配模块；使用 Spring Boot、MyBatis、MySQL 和 Redis 完成后端服务，使用 Docker 完成环境部署；参与大模型知识库应用原型开发。',
  JSON_ARRAY('大学英语四级', '软件设计师'),
  '具备 Java 后端与数据库开发基础，有完整项目交付经验，能够参与微服务和 AI 应用工程项目。',
  1
FROM dual
WHERE @demo_candidate_user_id IS NOT NULL
ON DUPLICATE KEY UPDATE
  `real_name` = VALUES(`real_name`),
  `target_positions` = VALUES(`target_positions`),
  `education` = VALUES(`education`),
  `work_years` = VALUES(`work_years`),
  `skills` = VALUES(`skills`),
  `project_experience` = VALUES(`project_experience`),
  `certificates` = VALUES(`certificates`),
  `professional_summary` = VALUES(`professional_summary`),
  `is_default` = VALUES(`is_default`);

INSERT INTO `candidate_resume` (
  `user_id`, `resume_name`, `real_name`, `target_positions`, `education`,
  `work_years`, `skills`, `project_experience`, `certificates`,
  `professional_summary`, `is_default`
) SELECT
  @demo_candidate_user_id,
  '林晓_前端开发工程师_演示简历',
  '林晓',
  JSON_ARRAY('前端开发工程师', 'Web前端工程师', 'Vue开发工程师'),
  '本科',
  2.5,
  JSON_ARRAY('JavaScript', 'TypeScript', 'Vue', 'Vue Router', 'Pinia', 'HTML', 'CSS', 'Element Plus', 'Vite', 'Git', 'RESTful API'),
  '参与招聘服务平台和数据看板开发，负责 Vue 组件、权限路由、表单交互和 ECharts 可视化；完成移动端适配、接口联调及页面性能优化。',
  JSON_ARRAY('Web前端开发职业技能证书'),
  '熟悉 Vue 技术栈和组件化开发，能够独立完成中后台页面、数据可视化和接口联调。',
  0
FROM dual
WHERE @demo_candidate_user_id IS NOT NULL
ON DUPLICATE KEY UPDATE
  `target_positions` = VALUES(`target_positions`), `education` = VALUES(`education`),
  `work_years` = VALUES(`work_years`), `skills` = VALUES(`skills`),
  `project_experience` = VALUES(`project_experience`), `certificates` = VALUES(`certificates`),
  `professional_summary` = VALUES(`professional_summary`);

INSERT INTO `candidate_resume` (
  `user_id`, `resume_name`, `real_name`, `target_positions`, `education`,
  `work_years`, `skills`, `project_experience`, `certificates`,
  `professional_summary`, `is_default`
) SELECT
  @demo_candidate_user_id,
  '林晓_数据分析师_演示简历',
  '林晓',
  JSON_ARRAY('数据分析师', '商业数据分析师', '数据运营'),
  '本科',
  2.0,
  JSON_ARRAY('Python', 'SQL', 'MySQL', 'Pandas', 'NumPy', 'Excel', 'Power BI', 'Tableau', '数据清洗', '数据可视化', '统计分析'),
  '完成招聘岗位数据清洗和趋势分析项目，使用 Python、Pandas 与 SQL 构建分析数据集，制作岗位热度、薪资和技能需求可视化看板。',
  JSON_ARRAY('全国计算机二级Python', '数据分析职业技能证书'),
  '具备数据清洗、指标设计和可视化能力，能够从业务问题出发完成数据分析并输出结论。',
  0
FROM dual
WHERE @demo_candidate_user_id IS NOT NULL
ON DUPLICATE KEY UPDATE
  `target_positions` = VALUES(`target_positions`), `education` = VALUES(`education`),
  `work_years` = VALUES(`work_years`), `skills` = VALUES(`skills`),
  `project_experience` = VALUES(`project_experience`), `certificates` = VALUES(`certificates`),
  `professional_summary` = VALUES(`professional_summary`);

INSERT INTO `candidate_resume` (
  `user_id`, `resume_name`, `real_name`, `target_positions`, `education`,
  `work_years`, `skills`, `project_experience`, `certificates`,
  `professional_summary`, `is_default`
) SELECT
  @demo_candidate_user_id,
  '林晓_嵌入式开发工程师_演示简历',
  '林晓',
  JSON_ARRAY('嵌入式开发工程师', '物联网开发工程师', '单片机开发工程师'),
  '本科',
  2.0,
  JSON_ARRAY('C', 'C++', 'STM32', 'FreeRTOS', 'Linux', 'UART', 'SPI', 'I2C', 'MQTT', 'Git', '示波器', '电路调试'),
  '完成基于 STM32 的环境监测终端，负责传感器驱动、FreeRTOS 任务调度、MQTT 数据上报和异常重连；参与硬件联调及功耗优化。',
  JSON_ARRAY('嵌入式系统工程师认证'),
  '掌握 C/C++、STM32 和常用通信协议，具有软硬件联调和嵌入式项目实践经验。',
  0
FROM dual
WHERE @demo_candidate_user_id IS NOT NULL
ON DUPLICATE KEY UPDATE
  `target_positions` = VALUES(`target_positions`), `education` = VALUES(`education`),
  `work_years` = VALUES(`work_years`), `skills` = VALUES(`skills`),
  `project_experience` = VALUES(`project_experience`), `certificates` = VALUES(`certificates`),
  `professional_summary` = VALUES(`professional_summary`);

INSERT INTO `candidate_resume` (
  `user_id`, `resume_name`, `real_name`, `target_positions`, `education`,
  `work_years`, `skills`, `project_experience`, `certificates`,
  `professional_summary`, `is_default`
) SELECT
  @demo_candidate_user_id,
  '林晓_测试开发工程师_演示简历',
  '林晓',
  JSON_ARRAY('测试开发工程师', '自动化测试工程师', '质量平台工程师'),
  '本科',
  2.5,
  JSON_ARRAY('Java', 'Python', 'Selenium', 'JMeter', 'Postman', 'JUnit', 'Pytest', 'MySQL', 'Linux', 'Docker', 'Git', '接口测试', '性能测试'),
  '参与招聘平台质量保障，设计岗位发布、简历投递和权限模块测试用例；使用 Postman、JMeter 和 Selenium 建设接口、性能及 UI 自动化测试。',
  JSON_ARRAY('软件评测师'),
  '具备接口测试、自动化测试和性能测试经验，能够参与测试平台与持续集成质量体系建设。',
  0
FROM dual
WHERE @demo_candidate_user_id IS NOT NULL
ON DUPLICATE KEY UPDATE
  `target_positions` = VALUES(`target_positions`), `education` = VALUES(`education`),
  `work_years` = VALUES(`work_years`), `skills` = VALUES(`skills`),
  `project_experience` = VALUES(`project_experience`), `certificates` = VALUES(`certificates`),
  `professional_summary` = VALUES(`professional_summary`);

INSERT INTO `candidate_resume` (
  `user_id`, `resume_name`, `real_name`, `target_positions`, `education`,
  `work_years`, `skills`, `project_experience`, `certificates`,
  `professional_summary`, `is_default`
) SELECT
  @demo_candidate_user_id,
  '林晓_互联网产品经理_演示简历',
  '林晓',
  JSON_ARRAY('互联网产品经理', '工业互联网产品经理', 'AI产品经理'),
  '本科',
  3.0,
  JSON_ARRAY('需求分析', '产品规划', '原型设计', 'Axure', 'Figma', 'SQL', '数据分析', '用户研究', '竞品分析', '项目管理', '敏捷开发'),
  '参与智能招聘平台产品设计，完成用户访谈、岗位匹配业务流程、产品原型及需求文档；协同研发和测试团队推进版本上线并跟踪使用数据。',
  JSON_ARRAY('NPDP产品经理认证'),
  '具有技术背景和完整产品项目经验，能够完成需求分析、产品设计、跨团队推进和数据复盘。',
  0
FROM dual
WHERE @demo_candidate_user_id IS NOT NULL
ON DUPLICATE KEY UPDATE
  `target_positions` = VALUES(`target_positions`), `education` = VALUES(`education`),
  `work_years` = VALUES(`work_years`), `skills` = VALUES(`skills`),
  `project_experience` = VALUES(`project_experience`), `certificates` = VALUES(`certificates`),
  `professional_summary` = VALUES(`professional_summary`);
