<p align="center">
	<img alt="logo" src="https://oscimg.oschina.net/oscnet/up-d3d0a9303e11d522a06cd263f3079027715.png">
</p>
<h1 align="center" style="margin: 30px 0 30px; font-weight: bold;">岗位与能力图谱平台 v3.9.1</h1>
<h4 align="center">多源异构数据驱动的岗位和能力图谱平台</h4>
<p align="center">
	<a href="https://gitee.com/y_project/RuoYi-Vue/stargazers"><img src="https://gitee.com/y_project/RuoYi-Vue/badge/star.svg?theme=dark"></a>
	<a href="https://gitee.com/y_project/RuoYi-Vue"><img src="https://img.shields.io/badge/Version-v3.9.1-brightgreen.svg"></a>
	<img src="https://img.shields.io/badge/Java-17-orange.svg">
	<img src="https://img.shields.io/badge/SpringBoot-3.5.8-green.svg">
	<img src="https://img.shields.io/badge/License-MIT-blue.svg">
</p>

---

## 平台简介

岗位与能力图谱平台是一套基于 **Spring Boot + Vue** 前后端分离架构的智能招聘与人才发展系统。平台融合了知识图谱、AI大模型、多源数据采集等先进技术，为企业和求职者提供智能化的岗位匹配、能力诊断、学习规划等一站式服务。

### 核心技术栈

- **后端框架**: Spring Boot 3.5.8 + Spring Security + JWT
- **持久层**: MyBatis + PageHelper + MySQL 8.x
- **图数据库**: Neo4j 5.x（岗位/技能/公司/城市知识图谱）
- **缓存中间件**: Redis（可选）
- **对象存储**: MinIO / S3 Compatible
- **定时任务**: Quartz 2.5.x
- **AI能力**: 兼容 OpenAI /chat/completions 协议（讯飞星火、DeepSeek等）
- **智能体防幻觉**: JSON固定问答知识库 + MySQL/Neo4j动态事实 + 后端结果校验
- **数据处理**: PDFBox（简历解析）、Apache POI（Excel导入导出）
- **接口文档**: SpringDoc OpenAPI 2.x
- **数据库连接池**: Druid 1.2.x

---

## 系统架构

```
┌─────────────────────────────────────────────────────────────────┐
│                        前端 (Vue/Element UI)                     │
└─────────────────────────────────┬───────────────────────────────┘
                                  │
┌─────────────────────────────────▼───────────────────────────────┐
│                        Job-admin (控制层)                        │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────────────┐   │
│  │  候选人模块   │  │   企业模块    │  │  知识图谱/系统管理    │   │
│  └──────────────┘  └──────────────┘  └──────────────────────┘   │
└─────────────────────────────────┬───────────────────────────────┘
                                  │
┌─────────────────────────────────▼───────────────────────────────┐
│  Job-framework (框架层) │ Job-system (业务层) │ Job-common (通用) │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────────────┐   │
│  │ 安全认证     │  │ 岗位/简历服务 │  │  工具类/注解/异常     │   │
│  │ 数据源配置   │  │ 图谱服务     │  │  常量/过滤器/序列化   │   │
│  │ 全局异常处理 │  │ AI优化服务   │  │  文件上传/Redis缓存   │   │
│  └──────────────┘  └──────────────┘  └──────────────────────┘   │
└─────────────────────────────────┬───────────────────────────────┘
                                  │
┌─────────┐  ┌─────────┐  ┌──────┴───────┐  ┌──────────┐  ┌────────┐
│  MySQL  │  │  Redis  │  │   Neo4j      │  │  MinIO   │  │  LLM   │
│ (关系库) │  │ (缓存)  │  │  (图数据库)   │  │(对象存储)│  │(大模型)│
└─────────┘  └─────────┘  └──────────────┘  └──────────┘  └────────┘
```

---

## 模块说明

| 模块 | 说明 | 路径 |
|------|------|------|
| **Job-admin** | 启动模块，Spring Boot主入口，包含所有Controller | `Job-admin/` |
| **Job-common** | 通用模块，工具类、注解、异常、常量、过滤器等 | `Job-common/` |
| **Job-framework** | 框架层，安全认证、数据源配置、Redis、MyBatis配置 | `Job-framework/` |
| **Job-system** | 业务层，包含岗位、简历、图谱、AI优化等核心Service与Mapper | `Job-system/` |
| **Job-quartz** | 定时任务模块，基于Quartz实现图谱同步等定时任务 | `Job-quartz/` |
| **Job-generator** | 代码生成器，一键生成CRUD前后端代码 | `Job-generator/` |

---

## 核心功能

### 一、候选人端功能

#### 1. 简历管理 (`/candidate/resume`)
- 简历基本信息录入与编辑
- PDF/Word简历上传与自动解析
- 证件照片上传（MinIO存储）
- 证书附件管理
- 多简历切换与默认简历设置

#### 2. 智能岗位匹配 (`/candidate/matches`)
- 基于知识图谱的人岗智能匹配
- 匹配结果详情与匹配度分析
- 最新匹配记录查询
- 个性化岗位推荐列表
- 能力差距分析与诊断

#### 3. 学习成长计划 (`/candidate/matches/{id}/plan`)
- 自动生成针对性学习路径
- 学习阶段划分与阶段推荐
- B站学习资源智能推荐（`/candidate/learning/bilibili/first`）
- 学习项目进度追踪
- 学习项状态更新（未开始/进行中/已完成）

#### 4. 岗位市场 (`/candidate/position`)
- 岗位列表浏览与筛选
- 每周新增岗位统计
- 新兴岗位趋势分析

---

### 二、企业端功能

#### 1. 企业仪表盘 (`/enterprise/dashboard`)
- 招聘数据总览
- 关键指标可视化展示

#### 2. 岗位管理 (`/enterprise/jobs`)
- 岗位发布、编辑、删除
- 岗位状态管理（上架/下架）
- 岗位预览
- 岗位列表与详情查询
- 岗位选项快速获取

#### 3. 岗位智能优化 (`/enterprise/job-optimization`)
- **AI生成**: 基于大模型自动生成/优化岗位描述
  - 兼容讯飞星火、DeepSeek等OpenAI协议兼容服务
  - API Key为空时自动降级为内置规则生成
- 岗位优化版本管理
- 历史版本保存与回溯

#### 4. 人才挖掘 (`/enterprise/talent`)
- 人才库列表检索
- 候选人详情诊断
- 简历预览
- 简历上传入库
- 候选人招聘阶段流转
- 候选人备注管理

#### 5. 行业洞察 (`/enterprise/insights`)
- 行业列表查询
- 行业趋势分析
- 新兴岗位发现
- 新兴岗位关联图谱
- 技能词云分析

#### 6. 任务型智能体 (`/ai/agents`)
- **职业规划 Agent** (`career-planner`): 基于简历、岗位与技能数据生成职业定位、能力差距和学习路径
- **企业招聘顾问 Agent** (`recruitment-advisor`): 生成岗位草稿、JD、招聘难度和筛选建议
- **趋势洞察研究 Agent** (`trend-research`): 基于资讯信号和岗位样本生成带证据的趋势简报
- **连续追问**: `/ai/agents/{agentType}/chat`
- **防幻觉机制**: 职业规划和趋势研究使用固定问答知识检索、动态业务数据约束、引用保护和规则兜底

智能体的固定规则知识位于：

```text
Job-system/src/main/resources/knowledge/agent_qa.json
```

岗位、简历、企业、趋势资讯等动态数据仍从原有 MySQL、Neo4j 和业务服务查询，
不会复制到 JSON 中。招聘顾问 Agent 保持原有页面和回答流程，本次固定问答防幻觉改动不覆盖该智能体。
知识库加载失败时，系统继续使用原有规则编排和大模型兜底，不影响智能体接口。

---

### 三、知识图谱功能

#### 1. 图谱节点类型
- **岗位节点 (JobNode)**: 各行业岗位信息
- **技能节点 (SkillNode)**: 岗位所需技能
- **专业节点 (MajorNode)**: 院校专业信息
- **公司节点 (CompanyNode)**: 企业信息
- **城市节点 (CityNode)**: 地域信息

#### 2. 企业图谱应用 (`/enterprise/graph`)
- 图谱洞察分析 (`/insights`)
- 技能趋势演变 (`/skill-trends`)
- 岗位技能图谱查询 (`/job/{positionName}`)
- 关联技能推荐 (`/related-skills`)

#### 3. 候选人图谱应用 (`/candidate/graph`)
- 人岗匹配计算 (`/job-matching`)
- 能力差距分析 (`/gap-analysis`)
- 学习路径生成 (`/learning-path`)

#### 4. 图谱管理 (`/system/graph`)
- 全量图谱数据查询
- 图谱统计信息（节点数、关系数等）
- 节点CRUD操作
- 关系边创建
- 图谱同步任务（从MySQL同步到Neo4j）
- 同步状态查询
- 图谱数据清空

#### 5. 通用图谱接口 (`/knowledge-graph`)
- 全量/单岗位图谱同步
- 求职者岗位推荐
- 相似岗位推荐
- 技能差距分析
- 共现技能查询
- 互补技能发现
- 竞品公司分析
- Top技能排行
- 城市分布统计
- 图谱全局搜索

---

### 四、数据采集与多源管理 (`/system/datasource`)
- **数据源配置**: 多招聘平台数据源管理
- **Python爬虫集成**:
  - 支持调用外部Python爬虫脚本抓取岗位数据
  - 配置项：Python路径、工作目录、配置文件、超时时间
- **抓取进度监控**:
  - 今日趋势统计
  - 数据处理概览
  - 抓取任务启动与日志

---

### 五、系统管理功能

1. **用户管理** (`/system/user`): 用户CRUD、密码重置、角色分配、导入导出、学号查询
2. **角色管理** (`/system/role`): 角色CRUD、菜单权限、数据权限、用户分配
3. **部门管理** (`/system/dept`): 组织机构树、数据权限
4. **菜单管理** (`/system/menu`): 动态菜单配置、按钮权限标识
5. **岗位管理** (`/system/post`): 用户岗位配置
6. **字典管理** (`/system/dict`): 系统固定数据维护
7. **参数管理** (`/system/config`): 动态参数配置
8. **通知公告** (`/system/notice`): 系统公告发布
9. **操作日志** (`/monitor/operlog`): 操作审计日志
10. **登录日志** (`/monitor/logininfor`): 登录记录查询
11. **在线用户** (`/monitor/online`): 当前在线用户监控
12. **服务监控** (`/monitor/server`): CPU/内存/JVM/磁盘监控
13. **缓存监控** (`/monitor/cache`): Redis缓存信息
14. **定时任务** (`/monitor/job`): Quartz任务调度（含图谱同步任务）
15. **代码生成** (`/tool/gen`): 一键生成Controller/Mapper/Service/Vue等代码
16. **系统接口**: Swagger / SpringDoc OpenAPI 文档

---

## 环境要求

| 软件 | 版本要求 | 说明 |
|------|----------|------|
| JDK | 17+ | 项目基于Java 17编译 |
| Maven | 3.6+ | 依赖管理 |
| MySQL | 8.0+ | 关系型数据库 |
| Redis | 5.0+ | 缓存（可选，可关闭） |
| Neo4j | 4.4+ | 图数据库（可选，可关闭） |
| MinIO | 最新版 | 对象存储服务（可选） |
| Python | 3.8+ | 岗位爬虫脚本（可选） |
| Node.js | 16+ | 前端构建 |

---

## 快速开始

### 1. 克隆项目

```bash
git clone <repository-url>
cd zywl
```

### 2. 配置数据库

创建MySQL数据库并导入初始数据（若依基础表结构 + 业务表）。

### 3. 修改配置文件

编辑 `Job-admin/src/main/resources/application.yml`:

```yaml
# 数据库配置 (见 application-druid.yml)
# Neo4j配置（默认关闭）
neo4j:
  enabled: true  # 开启图谱功能
  uri: bolt://localhost:7687
  authentication:
    username: neo4j
    password: your-password

# Redis配置（默认关闭）
spring:
  data:
    redis:
      enabled: true
      host: localhost
      port: 6379

# MinIO配置（默认开启）
zywl:
  minio:
    enabled: true
    endpoint: http://localhost:9000
    bucket: zywl
    access-key: your-access-key
    secret-key: your-secret-key

# 大模型配置（岗位优化）
llm:
  base-url: https://spark-api-open.xf-yun.com/v1
  api-key: your-api-key
  model: generalv3.5
```

### 4.1 智能体知识库与防幻觉说明

智能体知识库采用项目资源目录中的 JSON 问答对，当前由后端启动时加载并在内存中检索，
不需要额外安装向量数据库。每条知识包含智能体范围、问题变体、关键词、回答、事实和来源等字段。

```json
{
  "id": "career-001",
  "agentTypes": ["career-planner"],
  "questions": ["职业规划是根据什么生成的？"],
  "keywords": ["职业规划", "简历", "岗位"],
  "answer": "职业规划主要依据简历、岗位要求和能力差距生成。",
  "source": {"type": "system", "name": "智能求职平台规则"},
  "status": "published"
}
```

防幻觉链路如下：

```text
用户问题
  ↓
AgentKnowledgeService 检索固定知识
  ↓
拼接固定知识 + 真实业务数据 + 任务上下文
  ↓
大模型生成或规则兜底
  ↓
后端校验列表结构、真实岗位、趋势证据和人工确认动作
```

实现原则：

- JSON 只保存稳定的规则、流程和解释，不保存用户简历、实时岗位或企业隐私数据。
- 检索不到固定知识时，模型只能依据真实业务数据回答；无法确认时必须说明信息不足。
- 对录用承诺、自动发布、虚构来源等高风险问题，直接返回固定安全回答，不交给模型自由扩写。
- 职业规划中的推荐岗位由后端真实岗位查询结果保护。
- 趋势报告中的机会岗位和证据由系统已读取的真实样本保护。
- 招聘顾问页面和保存、发布流程保持原有实现，不在本次求职者智能体改动范围内。
- 知识库内容只作为后端上下文发送给模型，前端无需修改即可兼容新增的依据字段。

编辑 `Job-admin/src/main/resources/application-druid.yml` 配置MySQL连接信息。

### 5. 编译运行

```bash
# 编译
mvn clean package -DskipTests

# 运行
cd Job-admin
java -jar target/job-admin.jar
```

或者使用Maven直接运行：

```bash
cd Job-admin
mvn spring-boot:run
```

启动成功后访问：
- 后端服务: http://localhost:8080
- 接口文档: http://localhost:8080/swagger-ui.html

---

## 对象存储说明

- 平台已统一迁移到 **MinIO / S3 Compatible** 对象存储
- 运行配置见 `Job-admin/src/main/resources/application.yml` 中 `zywl.minio.*` 节点
- 支持通过环境变量覆盖配置：
  - `ZYWL_MINIO_ENABLED`: 是否启用MinIO
  - `ZYWL_MINIO_ENDPOINT`: MinIO服务端点
  - `ZYWL_MINIO_PUBLIC_URL`: 公共访问URL
  - `ZYWL_MINIO_BUCKET`: 存储桶名称
  - `ZYWL_MINIO_ACCESS_KEY`: 访问密钥
  - `ZYWL_MINIO_SECRET_KEY`: 私密密钥
- MinIO控制台通常在端口 **9001** 访问（如 http://localhost:9001）

---

## 定时任务说明

内置定时任务位于 `Job-quartz` 模块：

| 任务类 | 说明 |
|--------|------|
| `RyTask` | 若依内置示例任务 |
| `GraphSyncTask` | 知识图谱同步任务（MySQL → Neo4j） |

可通过系统管理 > 定时任务菜单在线管理任务。

---

## 默认账户

- 管理员账号: `admin` / `admin123`

---

## 技术亮点

1. **知识图谱驱动**: 基于Neo4j构建岗位-技能-专业-公司多维知识图谱，支持复杂关系查询与推荐
2. **AI智能优化**: 集成大模型能力，支持岗位描述智能生成与优化
3. **多源数据采集**: 集成Python爬虫，支持多招聘平台数据汇聚
4. **智能人岗匹配**: 结合图谱算法实现精准人岗匹配与能力差距分析
5. **智能体防幻觉**: 通过 JSON 固定知识、动态数据检索、引用保护和规则兜底降低模型幻觉
6. **个性化学习推荐**: 基于匹配差距自动生成学习路径与资源推荐
7. **对象存储集成**: MinIO统一管理简历、照片、证书等附件文件
8. **完善的权限体系**: RBAC权限模型 + 数据权限 + 多终端JWT认证

---

## 项目结构概览

```
zywl/
├── Job-admin/                 # 启动模块 & 控制层
│   └── src/main/java/org/iflytek/web/controller/
│       ├── candidate/         # 候选人端接口
│       ├── common/            # 通用接口（验证码、文件上传等）
│       ├── monitor/           # 监控接口
│       ├── system/            # 系统管理 & 企业端接口
│       └── tool/              # 工具接口
├── Job-common/                # 通用工具模块
│   ├── annotation/            # 自定义注解
│   ├── config/                # 基础配置
│   ├── constant/              # 常量定义
│   ├── core/                  # 核心基类
│   ├── enums/                 # 枚举定义
│   ├── exception/             # 异常体系
│   ├── filter/                # 过滤器
│   └── utils/                 # 工具类（文件、Excel、加密、HTTP等）
├── Job-framework/             # 框架层
│   ├── aspectj/               # AOP切面（日志、数据权限、限流等）
│   ├── config/                # 配置类（安全、Redis、MyBatis等）
│   ├── datasource/            # 动态数据源
│   ├── interceptor/           # 拦截器
│   ├── manager/               # 异步管理器
│   ├── security/              # 安全认证
│   └── web/                   # Web层全局异常、系统服务等
├── Job-system/                # 业务层
│   ├── domain/                # 领域实体
│   │   └── graph/node/        # 图谱节点实体
│   ├── mapper/                # MyBatis Mapper
│   ├── repository/            # Neo4j Repository
│   └── service/               # 业务服务
│       ├── agent/             # 智能体编排、JSON知识检索与防幻觉校验
│       ├── candidate/         # 候选人服务（匹配、简历分析、学习资源等）
│       ├── enterprise/        # 企业服务（仪表盘、洞察、岗位优化、人才等）
│       ├── graph/             # 图谱服务
│       └── impl/              # 系统服务实现
│   └── src/main/resources/knowledge/
│       └── agent_qa.json      # 智能体固定问答知识库
├── Job-quartz/                # 定时任务模块
└── Job-generator/             # 代码生成器模块
```

