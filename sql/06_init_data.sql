-- ============================================================
-- 岗位与能力图谱平台 - 初始化数据
-- 版本: v3.9.1
-- 描述: 基础角色/菜单/字典/配置/管理员账户等初始化数据
-- 执行顺序: 01 -> 02 -> 03 -> 04 -> 05 -> 06
-- ============================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================
-- 1. 部门数据 (sys_dept)
-- ============================================================

INSERT INTO sys_dept VALUES (100, 0, '0', '若依科技', 0, '若依', '15888888888', 'ry@qq.com', '0', '0', 'admin', sysdate(), '', NULL, '系统管理员部门');
INSERT INTO sys_dept VALUES (101, 100, '0,100', '深圳总公司', 1, '若依', '15888888888', 'ry@qq.com', '0', '0', 'admin', sysdate(), '', NULL, '');
INSERT INTO sys_dept VALUES (102, 101, '0,100,101', '研发部门', 1, '若依', '15888888888', 'ry@qq.com', '0', '0', 'admin', sysdate(), '', NULL, '');
INSERT INTO sys_dept VALUES (103, 101, '0,100,101', '市场部门', 2, '若依', '15888888888', 'ry@qq.com', '0', '0', 'admin', sysdate(), '', NULL, '');
INSERT INTO sys_dept VALUES (104, 101, '0,100,101', '测试部门', 3, '若依', '15888888888', 'ry@qq.com', '0', '0', 'admin', sysdate(), '', NULL, '');
INSERT INTO sys_dept VALUES (105, 101, '0,100,101', '财务部门', 4, '若依', '15888888888', 'ry@qq.com', '0', '0', 'admin', sysdate(), '', NULL, '');
INSERT INTO sys_dept VALUES (106, 101, '0,100,101', '运营部门', 5, '若依', '15888888888', 'ry@qq.com', '0', '0', 'admin', sysdate(), '', NULL, '');

-- ============================================================
-- 2. 岗位数据 (sys_post)
-- ============================================================

INSERT INTO sys_post VALUES (1, 'ceo', '董事长', 1, '0', 'admin', sysdate(), '', NULL, '');
INSERT INTO sys_post VALUES (2, 'se', '项目经理', 2, '0', 'admin', sysdate(), '', NULL, '');
INSERT INTO sys_post VALUES (3, 'hr', '人力资源', 3, '0', 'admin', sysdate(), '', NULL, '');
INSERT INTO sys_post VALUES (4, 'user', '普通员工', 4, '0', 'admin', sysdate(), '', NULL, '');

-- ============================================================
-- 3. 角色数据 (sys_role) - 含平台自定义角色
-- ============================================================

INSERT INTO sys_role VALUES (1, '超级管理员', 'admin', 1, '1', 1, 1, '0', '0', 'admin', sysdate(), '', NULL, '拥有所有权限');
INSERT INTO sys_role VALUES (2, '普通角色', 'common', 2, '2', 1, 1, '0', '0', 'admin', sysdate(), '', NULL, '拥有基本权限');
INSERT INTO sys_role VALUES (3, '企业HR', 'hr', 3, '3', 1, 1, '0', '0', 'admin', sysdate(), '', NULL, '企业招聘人员 - 岗位发布/优化/人才库管理');
INSERT INTO sys_role VALUES (4, '求职者/学生', 'candidate', 4, '1', 1, 1, '0', '0', 'admin', sysdate(), '', NULL, '候选人角色 - 简历/匹配/学习计划');
INSERT INTO sys_role VALUES (5, '数据分析员', 'analyst', 5, '1', 1, 1, '0', '0', 'admin', sysdate(), '', NULL, '数据分析师 - 岗位趋势/图谱数据');
INSERT INTO sys_role VALUES (6, '学生角色', 'student', 6, '4', 1, 1, '0', '0', 'admin', sysdate(), '', NULL, '校内学生角色');

-- ============================================================
-- 4. 管理员用户 (sys_user) - 默认密码 admin123 (BCrypt)
-- ============================================================

INSERT INTO sys_user VALUES (1, 102, 'admin', '若依', '00', 'ry@163.com', '15888888888', '1', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', sysdate(), 'admin', sysdate(), '', NULL, '管理员', NULL);
INSERT INTO sys_user VALUES (101, 102, 'ry', '若依测试', '00', 'ry@qq.com', '15666666666', '1', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', sysdate(), 'admin', sysdate(), '', NULL, '测试员', NULL);
INSERT INTO sys_user VALUES (106, 102, 'linxiao', '林晓', '00', 'linxiao@example.com', '13800138000', '1', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', sysdate(), 'admin', sysdate(), '', NULL, '演示用户: 求职者/学生', '2024001');
INSERT INTO sys_user VALUES (107, 102, 'hr001', 'HR小李', '00', 'hr@example.com', '13900139000', '1', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', sysdate(), 'admin', sysdate(), '', NULL, '演示用户: 企业HR', NULL);

-- ============================================================
-- 5. 用户-角色 关联 (sys_user_role)
-- ============================================================

INSERT INTO sys_user_role VALUES ('1', '1');
INSERT INTO sys_user_role VALUES ('101', '2');
INSERT INTO sys_user_role VALUES ('106', '4');
INSERT INTO sys_user_role VALUES ('106', '6');
INSERT INTO sys_user_role VALUES ('107', '3');

-- ============================================================
-- 6. 用户-岗位 关联 (sys_user_post)
-- ============================================================

INSERT INTO sys_user_post VALUES (1, 1);
INSERT INTO sys_user_post VALUES (101, 4);
INSERT INTO sys_user_post VALUES (106, 4);
INSERT INTO sys_user_post VALUES (107, 3);

-- ============================================================
-- 7. 菜单数据 (sys_menu) - 核心权限菜单
-- ============================================================
-- 一级菜单
INSERT INTO sys_menu VALUES (1, '系统管理', 0, 1, 'system', NULL, '', 1, 0, 'M', '0', '0', '', 'system', 'admin', sysdate(), '', NULL, '系统管理目录');
INSERT INTO sys_menu VALUES (2, '系统监控', 0, 2, 'monitor', NULL, '', 1, 0, 'M', '0', '0', '', 'monitor', 'admin', sysdate(), '', NULL, '系统监控目录');
INSERT INTO sys_menu VALUES (3, '系统工具', 0, 3, 'tool', NULL, '', 1, 0, 'M', '0', '0', '', 'tool', 'admin', sysdate(), '', NULL, '系统工具目录');
INSERT INTO sys_menu VALUES (4, '岗位图谱', 0, 4, 'graph', NULL, '', 1, 0, 'M', '0', '0', '', 'chart', 'admin', sysdate(), '', NULL, '岗位与能力图谱主模块');
INSERT INTO sys_menu VALUES (5, '候选人服务', 0, 5, 'candidate', NULL, '', 1, 0, 'M', '0', '0', '', 'user', 'admin', sysdate(), '', NULL, '求职者/学生端服务');
INSERT INTO sys_menu VALUES (6, '企业服务', 0, 6, 'enterprise', NULL, '', 1, 0, 'M', '0', '0', '', 'peoples', 'admin', sysdate(), '', NULL, '企业HR招聘服务');

-- 二级菜单 - 系统管理
INSERT INTO sys_menu VALUES (100, '用户管理', 1, 1, 'user', 'system/user/index', '', 1, 0, 'C', '0', '0', 'system:user:list', 'user', 'admin', sysdate(), '', NULL, '用户管理菜单');
INSERT INTO sys_menu VALUES (101, '角色管理', 1, 2, 'role', 'system/role/index', '', 1, 0, 'C', '0', '0', 'system:role:list', 'peoples', 'admin', sysdate(), '', NULL, '角色管理菜单');
INSERT INTO sys_menu VALUES (102, '菜单管理', 1, 3, 'menu', 'system/menu/index', '', 1, 0, 'C', '0', '0', 'system:menu:list', 'tree-table', 'admin', sysdate(), '', NULL, '菜单管理菜单');
INSERT INTO sys_menu VALUES (103, '部门管理', 1, 4, 'dept', 'system/dept/index', '', 1, 0, 'C', '0', '0', 'system:dept:list', 'tree', 'admin', sysdate(), '', NULL, '部门管理菜单');
INSERT INTO sys_menu VALUES (104, '岗位管理', 1, 5, 'post', 'system/post/index', '', 1, 0, 'C', '0', '0', 'system:post:list', 'post', 'admin', sysdate(), '', NULL, '岗位管理菜单');
INSERT INTO sys_menu VALUES (105, '字典管理', 1, 6, 'dict', 'system/dict/index', '', 1, 0, 'C', '0', '0', 'system:dict:list', 'dict', 'admin', sysdate(), '', NULL, '字典管理菜单');
INSERT INTO sys_menu VALUES (106, '参数设置', 1, 7, 'config', 'system/config/index', '', 1, 0, 'C', '0', '0', 'system:config:list', 'edit', 'admin', sysdate(), '', NULL, '参数设置菜单');
INSERT INTO sys_menu VALUES (107, '通知公告', 1, 8, 'notice', 'system/notice/index', '', 1, 0, 'C', '0', '0', 'system:notice:list', 'message', 'admin', sysdate(), '', NULL, '通知公告菜单');
INSERT INTO sys_menu VALUES (108, '日志管理', 1, 9, 'log', '', '', 1, 0, 'M', '0', '0', '', 'log', 'admin', sysdate(), '', NULL, '日志管理目录');
INSERT INTO sys_menu VALUES (109, '学院专业', 1, 10, 'college', 'system/college/index', '', 1, 0, 'C', '0', '0', 'system:college:list', 'education', 'admin', sysdate(), '', NULL, '学院专业管理');

-- 二级菜单 - 系统监控
INSERT INTO sys_menu VALUES (200, '在线用户', 2, 1, 'online', 'monitor/online/index', '', 1, 0, 'C', '0', '0', 'monitor:online:list', 'online', 'admin', sysdate(), '', NULL, '在线用户菜单');
INSERT INTO sys_menu VALUES (201, '定时任务', 2, 2, 'job', 'monitor/job/index', '', 1, 0, 'C', '0', '0', 'monitor:job:list', 'job', 'admin', sysdate(), '', NULL, '定时任务菜单');
INSERT INTO sys_menu VALUES (202, '数据监控', 2, 3, 'druid', 'monitor/druid/index', '', 1, 0, 'C', '0', '0', 'monitor:druid:list', 'druid', 'admin', sysdate(), '', NULL, '数据监控菜单');
INSERT INTO sys_menu VALUES (203, '服务监控', 2, 4, 'server', 'monitor/server/index', '', 1, 0, 'C', '0', '0', 'monitor:server:list', 'server', 'admin', sysdate(), '', NULL, '服务监控菜单');
INSERT INTO sys_menu VALUES (204, '缓存监控', 2, 5, 'cache', 'monitor/cache/index', '', 1, 0, 'C', '0', '0', 'monitor:cache:list', 'redis', 'admin', sysdate(), '', NULL, '缓存监控菜单');

-- 二级菜单 - 系统工具
INSERT INTO sys_menu VALUES (300, '表单构建', 3, 1, 'build', 'tool/build/index', '', 1, 0, 'C', '0', '0', 'tool:build:list', 'build', 'admin', sysdate(), '', NULL, '表单构建菜单');
INSERT INTO sys_menu VALUES (301, '代码生成', 3, 2, 'gen', 'tool/gen/index', '', 1, 0, 'C', '0', '0', 'tool:gen:list', 'code', 'admin', sysdate(), '', NULL, '代码生成菜单');
INSERT INTO sys_menu VALUES (302, '系统接口', 3, 3, 'swagger', 'tool/swagger/index', '', 1, 0, 'C', '0', '0', 'tool:swagger:list', 'swagger', 'admin', sysdate(), '', NULL, '系统接口菜单');

-- 二级菜单 - 岗位图谱模块
INSERT INTO sys_menu VALUES (400, '图谱可视化', 4, 1, 'graph-visual', 'graph/visual/index', '', 1, 0, 'C', '0', '0', 'graph:visual:list', 'chart', 'admin', sysdate(), '', NULL, '图谱可视化查询');
INSERT INTO sys_menu VALUES (401, '岗位数据', 4, 2, 'position', 'graph/position/index', '', 1, 0, 'C', '0', '0', 'graph:position:list', 'list', 'admin', sysdate(), '', NULL, '采集的岗位数据管理');
INSERT INTO sys_menu VALUES (402, '数据采集', 4, 3, 'data-source', 'graph/datasource/index', '', 1, 0, 'C', '0', '0', 'graph:datasource:list', 'download', 'admin', sysdate(), '', NULL, '数据源配置与采集');
INSERT INTO sys_menu VALUES (403, '趋势信号', 4, 4, 'trend', 'graph/trend/index', '', 1, 0, 'C', '0', '0', 'graph:trend:list', 'trend', 'admin', sysdate(), '', NULL, '岗位趋势信号分析');

-- 二级菜单 - 候选人服务
INSERT INTO sys_menu VALUES (500, '简历管理', 5, 1, 'resume', 'candidate/resume/index', '', 1, 0, 'C', '0', '0', 'candidate:resume:list', 'documentation', 'admin', sysdate(), '', NULL, '我的简历');
INSERT INTO sys_menu VALUES (501, '智能匹配', 5, 2, 'match', 'candidate/match/index', '', 1, 0, 'C', '0', '0', 'candidate:match:list', 'guide', 'admin', sysdate(), '', NULL, '人岗智能匹配');
INSERT INTO sys_menu VALUES (502, '学习成长', 5, 3, 'learning', 'candidate/learning/index', '', 1, 0, 'C', '0', '0', 'candidate:learning:list', 'skill', 'admin', sysdate(), '', NULL, '能力提升学习计划');
INSERT INTO sys_menu VALUES (503, '个人画像', 5, 4, 'profile', 'candidate/profile-beta/index', '', 1, 0, 'C', '0', '0', 'candidate:profile:list', 'user', 'admin', sysdate(), '', NULL, '用户画像与优化');

-- 二级菜单 - 企业服务
INSERT INTO sys_menu VALUES (600, '岗位管理', 6, 1, 'job', 'enterprise/job/index', '', 1, 0, 'C', '0', '0', 'enterprise:job:list', 'list', 'admin', sysdate(), '', NULL, '企业岗位发布管理');
INSERT INTO sys_menu VALUES (601, '岗位智能优化', 6, 2, 'optimize', 'enterprise/optimize/index', '', 1, 0, 'C', '0', '0', 'enterprise:optimize:list', 'magic', 'admin', sysdate(), '', NULL, 'AI岗位智能优化');
INSERT INTO sys_menu VALUES (602, '人才库', 6, 3, 'candidate', 'enterprise/candidate/index', '', 1, 0, 'C', '0', '0', 'enterprise:candidate:list', 'peoples', 'admin', sysdate(), '', NULL, '人才库管理');
INSERT INTO sys_menu VALUES (603, '面试评价', 6, 4, 'interview', 'enterprise/interview/index', '', 1, 0, 'C', '0', '0', 'enterprise:interview:list', 'edit', 'admin', sysdate(), '', NULL, '候选人面试评价');

-- ============================================================
-- 8. 角色-菜单 关联 (sys_role_menu)
-- ============================================================
-- 超级管理员(1) 拥有所有菜单权限
INSERT INTO sys_role_menu SELECT 1, menu_id FROM sys_menu;
-- 普通角色(2) 基本权限
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(2,1),(2,100),(2,107),
(2,5),(2,500),(2,501),(2,502),(2,503);
-- HR角色(3) 企业服务
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(3,4),(3,400),(3,401),(3,403),
(3,6),(3,600),(3,601),(3,602),(3,603);
-- 求职者(4)/学生(6) 候选人服务
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(4,4),(4,400),(4,403),
(4,5),(4,500),(4,501),(4,502),(4,503);
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(6,4),(6,400),(6,403),
(6,5),(6,500),(6,501),(6,502),(6,503);
-- 数据分析师(5) 图谱与数据
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(5,4),(5,400),(5,401),(5,402),(5,403);

-- ============================================================
-- 9. 字典类型 (sys_dict_type)
-- ============================================================

INSERT INTO sys_dict_type VALUES (1, '用户性别', 'sys_user_sex', '0', 'admin', sysdate(), '', NULL, '用户性别列表');
INSERT INTO sys_dict_type VALUES (2, '菜单状态', 'sys_show_hide', '0', 'admin', sysdate(), '', NULL, '菜单状态列表');
INSERT INTO sys_dict_type VALUES (3, '系统开关', 'sys_normal_disable', '0', 'admin', sysdate(), '', NULL, '系统开关列表');
INSERT INTO sys_dict_type VALUES (4, '任务状态', 'sys_job_status', '0', 'admin', sysdate(), '', NULL, '任务状态列表');
INSERT INTO sys_dict_type VALUES (5, '任务分组', 'sys_job_group', '0', 'admin', sysdate(), '', NULL, '任务分组列表');
INSERT INTO sys_dict_type VALUES (6, '系统是否', 'sys_yes_no', '0', 'admin', sysdate(), '', NULL, '系统是否列表');
INSERT INTO sys_dict_type VALUES (7, '通知类型', 'sys_notice_type', '0', 'admin', sysdate(), '', NULL, '通知类型列表');
INSERT INTO sys_dict_type VALUES (8, '通知状态', 'sys_notice_status', '0', 'admin', sysdate(), '', NULL, '通知状态列表');
INSERT INTO sys_dict_type VALUES (9, '操作类型', 'sys_oper_type', '0', 'admin', sysdate(), '', NULL, '操作类型列表');
INSERT INTO sys_dict_type VALUES (10, '系统状态', 'sys_common_status', '0', 'admin', sysdate(), '', NULL, '登录状态列表');
INSERT INTO sys_dict_type VALUES (11, '最高学历', 'candidate_education', '0', 'admin', sysdate(), '', NULL, '候选人最高学历');
INSERT INTO sys_dict_type VALUES (12, '发布状态', 'publish_status', '0', 'admin', sysdate(), '', NULL, '岗位/简历发布状态');
INSERT INTO sys_dict_type VALUES (13, '招聘阶段', 'recruit_stage', '0', 'admin', sysdate(), '', NULL, '候选人招聘阶段');
INSERT INTO sys_dict_type VALUES (14, '推荐结论', 'recommend_conclusion', '0', 'admin', sysdate(), '', NULL, '候选人推荐结论');
INSERT INTO sys_dict_type VALUES (15, '学习计划状态', 'learning_plan_status', '0', 'admin', sysdate(), '', NULL, '学习计划状态');

-- ============================================================
-- 10. 字典数据 (sys_dict_data) - 常用字典
-- ============================================================

INSERT INTO sys_dict_data VALUES (1, 1, '男', '0', 'sys_user_sex', '', '', 'Y', '0', 'admin', sysdate(), '', NULL, '性别男');
INSERT INTO sys_dict_data VALUES (2, 2, '女', '1', 'sys_user_sex', '', '', 'N', '0', 'admin', sysdate(), '', NULL, '性别女');
INSERT INTO sys_dict_data VALUES (3, 3, '未知', '2', 'sys_user_sex', '', '', 'N', '0', 'admin', sysdate(), '', NULL, '性别未知');
INSERT INTO sys_dict_data VALUES (4, 1, '显示', '0', 'sys_show_hide', '', 'primary', 'Y', '0', 'admin', sysdate(), '', NULL, '显示菜单');
INSERT INTO sys_dict_data VALUES (5, 2, '隐藏', '1', 'sys_show_hide', '', 'danger', 'N', '0', 'admin', sysdate(), '', NULL, '隐藏菜单');
INSERT INTO sys_dict_data VALUES (6, 1, '正常', '0', 'sys_normal_disable', '', 'primary', 'Y', '0', 'admin', sysdate(), '', NULL, '正常状态');
INSERT INTO sys_dict_data VALUES (7, 2, '停用', '1', 'sys_normal_disable', '', 'danger', 'N', '0', 'admin', sysdate(), '', NULL, '停用状态');
INSERT INTO sys_dict_data VALUES (8, 1, '正常', '0', 'sys_job_status', '', 'primary', 'Y', '0', 'admin', sysdate(), '', NULL, '正常状态');
INSERT INTO sys_dict_data VALUES (9, 2, '暂停', '1', 'sys_job_status', '', 'danger', 'N', '0', 'admin', sysdate(), '', NULL, '暂停状态');
INSERT INTO sys_dict_data VALUES (10, 1, '默认', 'DEFAULT', 'sys_job_group', '', '', 'Y', '0', 'admin', sysdate(), '', NULL, '默认分组');
INSERT INTO sys_dict_data VALUES (11, 2, '系统', 'SYSTEM', 'sys_job_group', '', '', 'N', '0', 'admin', sysdate(), '', NULL, '系统分组');
INSERT INTO sys_dict_data VALUES (12, 1, '是', 'Y', 'sys_yes_no', '', 'primary', 'Y', '0', 'admin', sysdate(), '', NULL, '系统默认是');
INSERT INTO sys_dict_data VALUES (13, 2, '否', 'N', 'sys_yes_no', '', 'danger', 'N', '0', 'admin', sysdate(), '', NULL, '系统默认否');
INSERT INTO sys_dict_data VALUES (14, 1, '通知', '1', 'sys_notice_type', '', 'warning', 'Y', '0', 'admin', sysdate(), '', NULL, '通知');
INSERT INTO sys_dict_data VALUES (15, 2, '公告', '2', 'sys_notice_type', '', 'success', 'N', '0', 'admin', sysdate(), '', NULL, '公告');
INSERT INTO sys_dict_data VALUES (16, 1, '正常', '0', 'sys_notice_status', '', 'primary', 'Y', '0', 'admin', sysdate(), '', NULL, '正常状态');
INSERT INTO sys_dict_data VALUES (17, 2, '关闭', '1', 'sys_notice_status', '', 'danger', 'N', '0', 'admin', sysdate(), '', NULL, '关闭状态');
INSERT INTO sys_dict_data VALUES (18, 1, '新增', '1', 'sys_oper_type', '', 'info', 'N', '0', 'admin', sysdate(), '', NULL, '新增操作');
INSERT INTO sys_dict_data VALUES (19, 2, '修改', '2', 'sys_oper_type', '', 'info', 'N', '0', 'admin', sysdate(), '', NULL, '修改操作');
INSERT INTO sys_dict_data VALUES (20, 3, '删除', '3', 'sys_oper_type', '', 'danger', 'N', '0', 'admin', sysdate(), '', NULL, '删除操作');
INSERT INTO sys_dict_data VALUES (21, 4, '授权', '4', 'sys_oper_type', '', 'primary', 'N', '0', 'admin', sysdate(), '', NULL, '授权操作');
INSERT INTO sys_dict_data VALUES (22, 5, '导出', '5', 'sys_oper_type', '', 'warning', 'N', '0', 'admin', sysdate(), '', NULL, '导出操作');
INSERT INTO sys_dict_data VALUES (23, 6, '导入', '6', 'sys_oper_type', '', 'warning', 'N', '0', 'admin', sysdate(), '', NULL, '导入操作');
INSERT INTO sys_dict_data VALUES (24, 7, '强退', '7', 'sys_oper_type', '', 'danger', 'N', '0', 'admin', sysdate(), '', NULL, '强退操作');
INSERT INTO sys_dict_data VALUES (25, 8, '生成代码', '8', 'sys_oper_type', '', 'warning', 'N', '0', 'admin', sysdate(), '', NULL, '生成操作');
INSERT INTO sys_dict_data VALUES (26, 9, '清空数据', '9', 'sys_oper_type', '', 'danger', 'N', '0', 'admin', sysdate(), '', NULL, '清空操作');
INSERT INTO sys_dict_data VALUES (27, 1, '成功', '0', 'sys_common_status', '', 'primary', 'N', '0', 'admin', sysdate(), '', NULL, '正常状态');
INSERT INTO sys_dict_data VALUES (28, 2, '失败', '1', 'sys_common_status', '', 'danger', 'N', '0', 'admin', sysdate(), '', NULL, '停用状态');

-- 业务字典 - 学历
INSERT INTO sys_dict_data VALUES
(100, 1, '高中/中专', 'high_school', 'candidate_education', '', '', 'N', '0', 'admin', sysdate(), '', NULL, ''),
(101, 2, '大专', 'college', 'candidate_education', '', '', 'N', '0', 'admin', sysdate(), '', NULL, ''),
(102, 3, '本科', 'bachelor', 'candidate_education', '', 'primary', 'Y', '0', 'admin', sysdate(), '', NULL, ''),
(103, 4, '硕士', 'master', 'candidate_education', '', '', 'N', '0', 'admin', sysdate(), '', NULL, ''),
(104, 5, '博士', 'phd', 'candidate_education', '', '', 'N', '0', 'admin', sysdate(), '', NULL, '');

-- 发布状态
INSERT INTO sys_dict_data VALUES
(110, 1, '草稿', 'draft', 'publish_status', '', 'info', 'Y', '0', 'admin', sysdate(), '', NULL, ''),
(111, 2, '已发布', 'published', 'publish_status', '', 'success', 'N', '0', 'admin', sysdate(), '', NULL, ''),
(112, 3, '已关闭', 'closed', 'publish_status', '', 'danger', 'N', '0', 'admin', sysdate(), '', NULL, '');

-- 招聘阶段
INSERT INTO sys_dict_data VALUES
(120, 1, '初筛', 'screening', 'recruit_stage', '', 'info', 'Y', '0', 'admin', sysdate(), '', NULL, ''),
(121, 2, '面试', 'interview', 'recruit_stage', '', 'warning', 'N', '0', 'admin', sysdate(), '', NULL, ''),
(122, 3, '已发Offer', 'offered', 'recruit_stage', '', 'primary', 'N', '0', 'admin', sysdate(), '', NULL, ''),
(123, 4, '已入职', 'candidate', 'recruit_stage', '', 'success', 'N', '0', 'admin', sysdate(), '', NULL, ''),
(124, 5, '已拒绝', 'rejected', 'recruit_stage', '', 'danger', 'N', '0', 'admin', sysdate(), '', NULL, '');

-- 推荐结论
INSERT INTO sys_dict_data VALUES
(130, 1, '强烈推荐', 'strong', 'recommend_conclusion', '', 'success', 'N', '0', 'admin', sysdate(), '', NULL, ''),
(131, 2, '推荐', 'recommend', 'recommend_conclusion', '', 'primary', 'Y', '0', 'admin', sysdate(), '', NULL, ''),
(132, 3, '待定', 'pending', 'recommend_conclusion', '', 'warning', 'N', '0', 'admin', sysdate(), '', NULL, ''),
(133, 4, '拒绝', 'reject', 'recommend_conclusion', '', 'danger', 'N', '0', 'admin', sysdate(), '', NULL, '');

-- 学习计划状态
INSERT INTO sys_dict_data VALUES
(140, 1, '未开始', 'not_started', 'learning_plan_status', '', 'info', 'Y', '0', 'admin', sysdate(), '', NULL, ''),
(141, 2, '进行中', 'in_progress', 'learning_plan_status', '', 'primary', 'N', '0', 'admin', sysdate(), '', NULL, ''),
(142, 3, '已暂停', 'paused', 'learning_plan_status', '', 'warning', 'N', '0', 'admin', sysdate(), '', NULL, ''),
(143, 4, '已完成', 'completed', 'learning_plan_status', '', 'success', 'N', '0', 'admin', sysdate(), '', NULL, '');

-- ============================================================
-- 11. 参数配置 (sys_config)
-- ============================================================

INSERT INTO sys_config VALUES (1, '主框架页-默认皮肤样式名称', 'sys.index.skinName', 'skin-blue', 'Y', 'admin', sysdate(), '', NULL, '蓝色 skin-blue、绿色 skin-green、紫色 skin-purple、红色 skin-red、黄色 skin-yellow');
INSERT INTO sys_config VALUES (2, '用户管理-账号初始密码', 'sys.user.initPassword', '123456', 'Y', 'admin', sysdate(), '', NULL, '初始化密码 123456');
INSERT INTO sys_config VALUES (3, '主框架页-侧边栏主题', 'sys.index.sideTheme', 'theme-dark', 'Y', 'admin', sysdate(), '', NULL, '深色主题theme-dark，浅色主题theme-light');
INSERT INTO sys_config VALUES (4, '账号自助-是否开启用户注册功能', 'sys.account.registerUser', 'true', 'Y', 'admin', sysdate(), '', NULL, '是否开启注册用户功能（true开启，false关闭）');
INSERT INTO sys_config VALUES (5, '账号自助-用户注册默认角色编码', 'sys.account.defaultRole', 'candidate', 'Y', 'admin', sysdate(), '', NULL, '注册用户默认绑定角色编码');

-- ============================================================
-- 12. 定时任务 (sys_job)
-- ============================================================

INSERT INTO sys_job VALUES (1, ' 系统默认（无参）', 'DEFAULT', 'ryTask.ryNoParams', '0/10 * * * * ?', '3', '1', '1', 'admin', sysdate(), '', NULL, ''),
(2, ' 系统默认（有参）', 'DEFAULT', 'ryTask.ryParams(\'ry\')', '0/15 * * * * ?', '3', '1', '1', 'admin', sysdate(), '', NULL, ''),
(3, ' 系统默认（多参）', 'DEFAULT', 'ryTask.ryMultipleParams(\'ry\', true, 2000L, 316.50D, 100)', '0/20 * * * * ?', '3', '1', '1', 'admin', sysdate(), '', NULL, ''),
(4, ' 岗位数据同步至Neo4j', 'SYSTEM', 'graphSyncTask.syncPositionsToNeo4j', '0 0 2 * * ?', '3', '1', '0', 'admin', sysdate(), '', NULL, '每天凌晨2点同步图谱节点'),
(5, ' 岗位趋势信号计算', 'SYSTEM', 'trendAnalysisTask.calculateWeeklySignals', '0 30 2 * * ?', '3', '1', '0', 'admin', sysdate(), '', NULL, '每周一计算趋势信号'),
(6, ' 外部岗位数据采集', 'SYSTEM', 'dataCrawlTask.fetchAllSources', '0 0 */6 * * ?', '3', '1', '0', 'admin', sysdate(), '', NULL, '每6小时采集一次数据源');

SET FOREIGN_KEY_CHECKS = 1;
