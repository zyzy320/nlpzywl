import { createWebHistory, createRouter } from "vue-router";
/* Layout */
import Layout from "@/layout";

/**
 * Note: 路由配置项
 *
 * hidden: true                     // 当设置 true 的时候该路由不会再侧边栏出现 如401，login等页面，或者如一些编辑页面/edit/1
 * alwaysShow: true                 // 当你一个路由下面的 children 声明的路由大于1个时，自动会变成嵌套的模式--如组件页面
 * // 只有一个时，会将那个子路由当做根路由显示在侧边栏--如引导页面
 * // 若你想不管路由下面的 children 声明的个数都显示你的根路由
 * // 你可以设置 alwaysShow: true，这样它就会忽略之前定义的规则，一直显示根路由
 * redirect: noRedirect             // 当设置 noRedirect 的时候该路由在面包屑导航中不可被点击
 * name:'router-name'               // 设定路由的名字，一定要填写不然使用<keep-alive>时会出现各种问题
 * query: '{"id": 1, "name": "ry"}' // 访问路由的默认传递参数
 * roles: ['admin', 'common']       // 访问路由的角色权限
 * permissions: ['a:a:a', 'b:b:b']  // 访问路由的菜单权限
 * meta : {
 noCache: true                   // 如果设置为true，则不会被 <keep-alive> 缓存(默认 false)
 title: 'title'                  // 设置该路由在侧边栏和面包屑中展示的名字
 icon: 'svg-name'                // 设置该路由的图标，对应路径src/assets/icons/svg
 breadcrumb: false               // 如果设置为false，则不会在breadcrumb屑中显示
 activeMenu: '/system/user'      // 当路由设置了该属性，则会高亮相对应的侧边栏。
 }
 */

// 公共路由
export const constantRoutes = [
  {
    path: "/redirect",
    component: Layout,
    hidden: true,
    children: [
      {
        path: "/redirect/:path(.*)",
        component: () => import("@/views/redirect/index.vue"),
      },
    ],
  },
  {
    path: "/login",
    component: () => import("@/views/login"),
    hidden: true,
  },
  {
    path: "/register",
    component: () => import("@/views/register"),
    hidden: true,
  },
  {
    path: "/:pathMatch(.*)*",
    component: () => import("@/views/error/404"),
    hidden: true,
  },
  {
    path: "/401",
    component: () => import("@/views/error/401"),
    hidden: true,
  },
  {
    path: "",
    component: Layout,

    redirect: "/index",
    hidden: true,

    children: [
      {
        path: "/index",
        component: () => import("@/views/index"),
        name: "Index",
        meta: { title: "首页", icon: "dashboard", affix: true },
      },
    ],
  },
  {
    path: "/user",
    component: Layout,
    hidden: true,
    redirect: "noredirect",
    children: [
      {
        path: "profile/:activeTab?",
        component: () => import("@/views/system/user/profile/index"),
        name: "Profile",
        meta: { title: "个人中心", icon: "user" },
      },
    ],
  },

  {
    path: "/candidate",
    alias: "/student",
    component: () => import("@/views/candidate/index"),
    hidden: true,
    meta: { roles: ["student"] },
  },
  {
    path: "/jobs",
    alias: "/competition",
    component: () => import("@/views/candidate/jobs"),
    name: "CandidateJobs",

    hidden: true,
    meta: { roles: ["student"] },
  },
  {
    path: "/learning-resources",
    component: () => import("@/views/candidate/learning-resources/index.vue"),
    hidden: true,
    meta: { roles: ["student"] },
  },
  {
    path: "/candidate/resume-intent",
    component: () => import("@/views/candidate/resume-intent.vue"),
    hidden: true,
    meta: { roles: ["student"], title: "上传简历/岗位意向" },
  },
  {
    path: "/candidate/jobUpload",
    component: () => import("@/views/candidate/jobUpload.vue"),
    hidden: true,
    meta: { roles: ["student"], title: "上传岗位" },
  },
  {
    path: "/candidate/jobParse",
    component: () => import("@/views/candidate/jobParse.vue"),
    hidden: true,
    meta: { roles: ["student"], title: "人岗匹配" },
  },
  {
    path: "/candidate/course-learning/:key?",
    name: "CandidateCourseLearning",
    component: () => import("@/views/candidate/courseLearning.vue"),
    hidden: true,
    meta: { roles: ["student"], title: "课程学习" },
  },
  {
    path: "/candidate/skillProfile",
    component: () => import("@/views/candidate/skillProfile.vue"),
    hidden: true,
    meta: { roles: ["student"], title: "个人技能画像" },
  },
  {
    path: "/candidate/profile-beta",
    name: "CandidateProfileBeta",
    component: () => import("@/views/candidate/profile-beta/index.vue"),
    hidden: true,
    meta: { roles: ["student"], title: "个人画像" },
  },
  {
    path: "/candidate/emergingJobDetail/:id",
    component: () => import("@/views/candidate/emergingJobDetail.vue"),
    hidden: true,
    meta: { roles: ["student"], title: "新兴岗位详情" },
  },
  {
    path: "/candidate/personality",
    component: () => import("@/views/candidate/personality.vue"),
    hidden: true,
    meta: { roles: ["student"], title: "性格测试/岗位推荐" },
  },
  {
    path: "/candidate/agents",
    component: () => import("@/views/candidate/agents/index.vue"),
    name: "CandidateAgents",
    hidden: true,
    meta: { roles: ["student"], title: "AI 智能体" },
  },
  {
    path: "/candidate/agents/career-planner",
    component: () => import("@/views/candidate/agents/career-planner.vue"),
    name: "CandidateCareerPlannerAgent",
    hidden: true,
    meta: { roles: ["student"], title: "职业规划 Agent" },
  },
  {
    path: "/ai-assistant/mock-defense",
    component: () => import("@/views/candidate/ai-assistant/mock-defense.vue"),
    hidden: true,
    meta: { roles: ["student"], title: "模拟面试" },
  },
  {
    path: "/ai-assistant/material-optimization",
    component: () => import("@/views/candidate/ai-assistant/material-optimization.vue"),
    hidden: true,
    meta: { roles: ["student"], title: "简历优化" },
  },
  {
    path: "/job-guide",
    alias: "/competition-guide",
    component: () => import("@/views/candidate/job-guide/index.vue"),
    hidden: true,
    meta: { roles: ["student"] },
  },
  {
    path: "/job-matching",
    alias: "/team-matching",
    component: () => import("@/views/candidate/job-matching/index.vue"),
    hidden: true,
    meta: { roles: ["student"], title: "人岗匹配" },
  },
  {
    path: "/ability-profile",
    component: () => import("@/views/candidate/ability-profile/index.vue"),
    hidden: true,
    meta: { roles: ["student"], title: "能力画像" },
  },
  // {
  //   path: "/jobs/apply/:id",
  //   alias: "/competition/register/:id",
  //   component: () => import("@/views/candidate/job-apply.vue"),
  //   hidden: true,
  //   meta: { roles: ["student"] },
  // },
  // {path: '/mock-exam',
  //   component: () => import('@/views/candidate/mock-exam'),
  //   hidden: true,
  //   meta: { roles: ['student'], title: '模拟测评' }
  // },
  // {
  //   path: '/mock-exam/take/:id',
  //   component: () => import('@/views/candidate/mock-exam-take.vue'),
  //   hidden: true,
  //   meta: { roles: ['student'], title: '模拟测评' }
  // },
  // {
  //   path: '/practice',
  //   component: () => import('@/views/candidate/practice'),
  //   hidden: true,
  //   meta: { roles: ['student'], title: '笔试训练' }
  // },
  {
    path: "/candidate-center/profile",
    alias: "/student-center/profile",
    component: () => import("@/views/candidate/profile/index.vue"),
    hidden: true,
    meta: { roles: ["student", "sys_admin", "sys admin", "admin"] },
  },
  // 企业端工作台：以布局组件承载嵌套子路由，全部懒加载
  {
    path: "/enterprise",
    alias: "/teacher",
    component: () => import("@/views/enterprise/layout.vue"),
    hidden: true,
    meta: { roles: ["teacher", "enterprise"] },
    children: [
      {
        path: "",
        component: () => import("@/views/enterprise/dashboard/index.vue"),
        name: "EnterpriseDashboard",
        meta: { title: "工作台首页", roles: ["teacher", "enterprise"] },
      },
      {
        path: "insights",
        component: () => import("@/views/enterprise/insights/index.vue"),
        name: "EnterpriseInsights",
        meta: { title: "岗位洞察", roles: ["teacher", "enterprise"] },
      },
      {
        path: "job-optimization",
        component: () => import("@/views/enterprise/job-optimization/index.vue"),
        name: "EnterpriseJobOptimization",
        meta: { title: "岗位智能优化", roles: ["teacher", "enterprise"] },
      },
      {
        path: "agents",
        component: () => import("@/views/enterprise/agents/index.vue"),
        name: "EnterpriseAgents",
        meta: { title: "智能招聘助手", roles: ["teacher", "enterprise"] },
      },
      {
        path: "agents/recruitment-advisor",
        component: () => import("@/views/enterprise/agents/recruitment-advisor.vue"),
        name: "EnterpriseRecruitmentAdvisorAgent",
        meta: { title: "企业招聘顾问 Agent", roles: ["teacher", "enterprise"] },
      },
      {
        path: "agents/trend-research",
        component: () => import("@/views/enterprise/agents/trend-research.vue"),
        name: "EnterpriseTrendResearchAgent",
        meta: { title: "趋势洞察研究 Agent", roles: ["teacher", "enterprise"] },
      },
      {
        path: "jobs",
        component: () => import("@/views/enterprise/jobs/index.vue"),
        name: "EnterpriseJobs",
        meta: { title: "岗位管理与AI优化", roles: ["teacher", "enterprise"] },
      },
      {
        path: "jobs/create",
        component: () => import("@/views/enterprise/jobs/create.vue"),
        name: "EnterpriseJobCreate",
        meta: { title: "创建岗位", roles: ["teacher", "enterprise"] },
      },
      {
        path: "jobs/:id",
        component: () => import("@/views/enterprise/jobs/detail.vue"),
        name: "EnterpriseJobDetail",
        meta: { title: "岗位详情", roles: ["teacher", "enterprise"] },
      },
      {
        path: "talent",
        component: () => import("@/views/enterprise/talent/index.vue"),
        name: "EnterpriseTalent",
        meta: { title: "人才管理", roles: ["teacher", "enterprise"] },
      },
      {
        path: "talent/:id",
        component: () => import("@/views/enterprise/talent/index.vue"),
        name: "EnterpriseTalentDetail",
        meta: { title: "人才管理", roles: ["teacher", "enterprise"] },
      },
      {
        path: "settings/profile",
        component: () => import("@/views/enterprise/settings/profile.vue"),
        name: "EnterpriseSettingsProfile",
        meta: { title: "企业管理设置", roles: ["teacher", "enterprise"] },
      },
      {
        path: "settings/organization",
        component: () => import("@/views/enterprise/settings/organization.vue"),
        name: "EnterpriseSettingsOrganization",
        meta: { title: "组织与职级", roles: ["teacher", "enterprise"] },
      },
    ],
  },
  // 企业端兼容路由：旧路径重定向到合并后的新路径
  {
    // 旧「岗位能力标准」已并入「新兴岗位」，重定向保留外部链接可用
    path: "/enterprise/ability-standards",
    redirect: "/enterprise/insights?tab=emerging",
    hidden: true,
  },
  {
    path: "/enterprise/market-trends",
    redirect: "/enterprise/insights?tab=trends",
    hidden: true,
  },
  {
    path: "/enterprise/emerging-jobs",
    redirect: "/enterprise/insights?tab=emerging",
    hidden: true,
  },
  {
    path: "/enterprise/recruitment-dashboard",
    redirect: "/enterprise?section=dashboard",
    hidden: true,
  },
  {
    path: "/enterprise/resumes",
    redirect: "/enterprise/talent",
    hidden: true,
  },
  {
    path: "/enterprise/resumes/:id",
    redirect: (to) => `/enterprise/talent/${to.params.id}`,
    hidden: true,
  },
  {
    path: "/enterprise/settings/industry",
    redirect: "/enterprise/settings/profile",
    hidden: true,
  },
  {
    path: "/enterprise/settings/job-architecture",
    redirect: "/enterprise/settings/organization",
    hidden: true,
  },
  {
    path: "/enterprise/settings/level-mapping",
    redirect: "/enterprise/settings/organization",
    hidden: true,
  },
  // 保留：竞赛评审与个人资料路由
  {
    path: "/enterprise/review/:competitionId/:participationId",
    alias: "/teacher/review/:competitionId/:participationId",
    component: () => import("@/views/enterprise/review/CompetitionReview.vue"),
    hidden: true,
    meta: { roles: ["teacher"] },
  },
  {
    path: "/enterprise/review/:competitionId/detail",
    alias: "/teacher/review/:competitionId/detail",
    component: () => import("@/views/enterprise/review/CompetitionDetail.vue"),
    hidden: true,
    meta: { roles: ["teacher"] },
  },
  {
    path: "/enterprise/profile",
    alias: "/teacher/profile",
    component: () => import("@/views/candidate/profile/index.vue"),
    hidden: true,
    meta: { roles: ["teacher"] },
  },

  {
    path: "/sys-admin",
    component: () => import("@/views/sys-admin/layout"),
    hidden: true,
    meta: { roles: ["sys_admin", "admin", "comp_admin"] },
    redirect: "/sys-admin/source-management",
    children: [
      {
        path: "source-management",
        component: () => import("@/views/sys-admin/source-management"),
        name: "SysAdminSourceManagement",
        meta: {
          title: "采集来源管理",
          roles: ["sys_admin", "admin", "comp_admin"],
        },
      },
      {
        path: "source-management/type/:type",
        component: () => import("@/views/sys-admin/source-type-detail"),
        name: "SysAdminSourceTypeDetail",
        meta: {
          title: "来源类型详情",
          roles: ["sys_admin", "admin", "comp_admin"],
        },
      },
      {
        path: "data-governance",
        component: () => import("@/views/sys-admin/data-governance"),
        name: "SysAdminDataGovernance",
        meta: {
          title: "数据治理流程",
          roles: ["sys_admin", "admin", "comp_admin"],
        },
      },
      {
        path: "job-data",
        component: () => import("@/views/sys-admin/job-data"),
        name: "SysAdminJobData",
        meta: {
          title: "新兴岗位数据",
          roles: ["sys_admin", "admin", "comp_admin"],
        },
      },
      {
        path: "skill-graph",
        component: () => import("@/views/sys-admin/skill-graph"),
        name: "SysAdminSkillGraph",
        meta: {
          title: "技能图谱",
          roles: ["sys_admin", "admin", "comp_admin"],
        },
      },
      {
        path: "profile",
        component: () => import("@/views/admin/competition/profile.vue"),
        name: "AdminProfile",
        meta: { title: "个人中心", roles: ["sys_admin", "admin", "comp_admin"] }
      },
    ],
  },

  // 重点修改：管理员端详情页路由配置
  {
    path: "/admin/competition-detail/:id",
    // 逻辑补全：指向你刚在 admin/competition 目录下新建的详情文件
    component: () => import("@/views/admin/competition/detail"),
    hidden: true,
    meta: {
      title: "岗位详情",
      // 显性权限补全：确保管理员能够进入
      roles: ["sys_admin", "admin", "comp_admin"],
      // 逻辑补全：确保进入详情页后，侧边栏的“岗位总览”高亮不消失
      activeMenu: "/sys-admin/competition-list"
    },
  },

  // 新增：简历投递详情页路由配置
  {
    path: "/admin/competition-team/:id/:registerId/index",
    component: () => import("@/views/admin/competition/teamDetail"),
    name: "TeamDetail",
    hidden: true,
    meta: {
      title: "简历投递详情",
      roles: ["sys_admin", "admin", "comp_admin"],
      activeMenu: "/sys-admin/competition-list"
    },
  },
  // 求职者详情页面
  {
    path: "/admin/competition/team-detail/:teamId",
    component: () => import("@/views/admin/competition/teamDetail"),
    hidden: true,
    meta: {
      title: "求职者详情",
      roles: ["sys_admin", "admin", "comp_admin"],
      activeMenu: "/sys-admin/competition-list"
    },
  },

  // 求职者端岗位详情路由（文件不存在，暂时注释）
  // {
  //   path: "/jobs/detail/:id",
  //   alias: "/competition/detail/:id",
  //   component: () => import("@/views/candidate/job-detail.vue"),
  //   hidden: true,
  //   meta: { roles: ["student"] },
  // },
];

// 动态路由，基于用户权限动态去加载
export const dynamicRoutes = [
  {
    path: "/system/user-auth",
    component: Layout,
    hidden: true,
    permissions: ["system:user:edit"],
    children: [
      {
        path: "role/:userId(\\d+)",
        component: () => import("@/views/system/user/authRole"),
        name: "AuthRole",
        meta: { title: "分配角色", activeMenu: "/system/user" },
      },
    ],
  },
  {
    path: "/system/role-auth",
    component: Layout,
    hidden: true,
    permissions: ["system:role:edit"],
    children: [
      {
        path: "user/:roleId(\\d+)",
        component: () => import("@/views/system/role/authUser"),
        name: "AuthUser",
        meta: { title: "分配用户", activeMenu: "/system/role" },
      },
    ],
  },
  {
    path: "/system/dict-data",
    component: Layout,
    hidden: true,
    permissions: ["system:dict:list"],
    children: [
      {
        path: "index/:dictId(\\d+)",
        component: () => import("@/views/system/dict/data"),
        name: "Data",
        meta: { title: "字典数据", activeMenu: "/system/dict" },
      },
    ],
  },
  {
    path: "/monitor/job-log",
    component: Layout,
    hidden: true,
    permissions: ["monitor:job:list"],
    children: [
      {
        path: "index/:jobId(\\d+)",
        component: () => import("@/views/monitor/job/log"),
        name: "JobLog",
        meta: { title: "调度日志", activeMenu: "/monitor/job" },
      },
    ],
  },
  {
    path: "/tool/gen-edit",
    component: Layout,
    hidden: true,
    permissions: ["tool:gen:edit"],
    children: [
      {
        path: "index/:tableId(\\d+)",
        component: () => import("@/views/tool/gen/editTable"),
        name: "GenEdit",
        meta: { title: "修改生成配置", activeMenu: "/tool/gen" },
      },
    ],
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes: constantRoutes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) {
      return savedPosition;
    }
    // 在新兴岗位详情页内切换岗位时只更新详情内容，保留页面当前位置。
    if (
      to.path === "/enterprise/insights" &&
      from.path === to.path &&
      to.query.tab === "emerging" &&
      from.query.tab === "emerging" &&
      to.query.job !== from.query.job
    ) {
      return false;
    }
    if (to.hash) {
      return { el: to.hash, top: 86, behavior: "smooth" };
    }
    return { top: 0 };
  },
});

export default router;
