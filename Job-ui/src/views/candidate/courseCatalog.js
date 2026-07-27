const chapter = (title, description, duration, page = 1) => ({ title, description, duration, page });

export const courseCatalog = {
  'Kubernetes 核心概念与实操': {
    bvid: 'BV19K411T7Ty', cover: '/bilibili-kubernetes-cover.png',
    intro: '从容器编排基础出发，理解 Kubernetes 核心对象、集群组件、服务发布与运维排障。',
    chapters: [
      chapter('Kubernetes 前世今生与核心概念', '了解 Kubernetes 的应用场景，并建立容器编排的整体认知。', '12 分钟', 1),
      chapter('集群组件与工作原理', '认识控制平面、Node 节点及各组件之间的协作关系。', '18 分钟', 5),
      chapter('Pod、Deployment 与 Service 实操', '完成工作负载部署、扩缩容及服务暴露的核心操作。', '24 分钟', 14),
      chapter('日志监控与故障排查', '掌握常用排查思路，形成可复用的上线与运维检查清单。', '15 分钟', 64),
    ],
  },
  'Spring Boot 微服务部署专题': {
    bvid: 'BV1kt411N7mw', cover: '/course-covers/spring-boot.jpg',
    intro: '围绕 Spring Boot 工程搭建、Web 开发、缓存与健康监控，补齐微服务部署所需基础。',
    chapters: [
      chapter('Spring Boot 入门与工程搭建', '理解自动配置机制，快速创建可运行的 Spring Boot 服务。', '6 分钟', 1),
      chapter('Web 服务开发与公共配置', '完成接口、页面与公共配置抽取，形成规范的服务结构。', '21 分钟', 38),
      chapter('缓存接入与基础环境搭建', '掌握缓存配置方式，理解它在高并发服务中的作用。', '17 分钟', 75),
      chapter('健康检查与服务监管', '配置健康指标，为部署后的服务监控和告警打好基础。', '7 分钟', 112),
    ],
  },
  '云原生服务上线实战': {
    bvid: 'BV1v34y187MM', cover: '/course-covers/cloud-native.jpg',
    intro: '以微服务项目为主线，完成服务拆分、领域设计、异步通信与数据一致性方案设计。',
    chapters: [
      chapter('云原生实战路线与项目拆解', '明确从需求到上线的实践路线，梳理服务边界与交付目标。', '11 分钟', 1),
      chapter('领域驱动设计与服务拆分', '根据业务领域划分微服务，降低模块之间的耦合。', '19 分钟', 8),
      chapter('事件驱动与异步消息', '使用领域事件连接服务，理解异步通信的设计方式。', '16 分钟', 15),
      chapter('数据一致性与 Saga 模式', '学习分布式事务中的一致性问题及 Saga 解决思路。', '13 分钟', 21),
    ],
  },
  '高可用系统设计基础': {
    bvid: 'BV1vV4y1C7GU', cover: '/course-covers/high-availability.png',
    intro: '从链路追踪、服务治理到限流熔断，建立高可用系统的观测、保护与恢复能力。',
    chapters: [
      chapter('为什么需要链路追踪', '理解分布式系统中请求链路不可见带来的排障难题。', '11 分钟', 1),
      chapter('服务端链路埋点实操', '为服务添加子链路，掌握调用链数据采集的基本方法。', '7 分钟', 10),
      chapter('Sentinel QPS 限流', '通过流量控制保护核心服务，避免突发请求击穿系统。', '20 分钟', 19),
      chapter('限流方案对比与实践总结', '比较常见限流方式，整理高可用设计的落地检查项。', '5 分钟', 27),
    ],
  },
  '消息队列性能调优': {
    bvid: 'BV1Xt411g7Fi', cover: '/course-covers/kafka.jpg',
    intro: '系统认识 Kafka 的消息模型、持久化机制、消费参数及与数据采集组件的协同方式。',
    chapters: [
      chapter('Kafka 课程导入与核心概念', '认识 Topic、Partition、Producer 与 Consumer 的职责。', '6 分钟', 1),
      chapter('消息保存与持久化机制', '理解消息落盘、分区存储及吞吐性能之间的关系。', '13 分钟', 9),
      chapter('消费者参数与性能配置', '掌握消费端关键参数，分析积压和重复消费问题。', '6 分钟', 17),
      chapter('Kafka 与 Flume 集成', '完成消息队列与采集链路的整合，并总结调优思路。', '19 分钟', 24),
    ],
  },
  '电商核心链路架构改造': {
    bvid: 'BV1PY411r7Si', cover: '/course-covers/ecommerce.png',
    intro: '以高并发电商项目为案例，学习微服务拆分、规格中心、搜索链路与权限体系改造。',
    chapters: [
      chapter('电商业务与项目架构', '从业务模块出发理解电商系统的服务划分和技术选型。', '8 分钟', 1),
      chapter('规格参数服务化改造', '拆分规格中心的数据访问与服务层，规范领域接口。', '17 分钟', 34),
      chapter('商城搜索索引设计', '围绕商品检索设计索引结构，优化核心搜索链路。', '23 分钟', 67),
      chapter('RBAC 权限数据管理', '建立角色与权限模型，为后台系统补齐安全控制能力。', '6 分钟', 100),
    ],
  },
  '项目成果量化表达': {
    bvid: 'BV1Ue411o7kA', cover: '/course-covers/project-result.jpg',
    intro: '用结果导向和 STAR 结构重写项目经历，把技术动作转化成招聘方能快速理解的成果。',
    chapters: [
      chapter('识别“只有过程、没有结果”', '找出项目描述中职责罗列、重点不清等常见问题。', '6 分钟', 1),
      chapter('从业务目标挖掘成果指标', '围绕效率、质量、成本和体验寻找可量化的数据。', '8 分钟', 1),
      chapter('使用 STAR 结构重写经历', '按情境、任务、行动、结果组织一条完整项目亮点。', '10 分钟', 1),
      chapter('成果表达检查与精炼', '检查数字依据、个人贡献和技术关键词，形成最终版本。', '8 分钟', 1),
    ],
  },
  '高级 Java 岗位模拟面试': {
    bvid: 'BV13T421k794', cover: '/course-covers/java-interview.png',
    intro: '按真实面试节奏复习 Java 核心原理、并发、数据库和项目设计，训练结构化作答能力。',
    chapters: [
      chapter('高级 Java 面试准备与答题框架', '明确知识范围，学习先结论、再原理、后场景的表达方式。', '8 分钟', 1),
      chapter('JUC 与 ThreadLocal 原理', '理解线程隔离、内存引用及常见泄漏风险。', '9 分钟', 35),
      chapter('MySQL 复合索引设计', '掌握最左匹配和索引选择，能够分析常见慢查询。', '7 分钟', 69),
      chapter('支付场景设计模式重构', '结合策略、工厂和模板模式讲清项目设计取舍。', '7 分钟', 102),
    ],
  },
  '技能画像与简历优化': {
    bvid: 'BV1h1tbzpEbf', cover: '/course-covers/resume.jpg',
    intro: '从招聘经理视角梳理个人简介、技能矩阵和项目经历，提升简历与目标岗位的匹配度。',
    chapters: [
      chapter('招聘经理如何筛选简历', '理解招聘方的阅读顺序和首轮筛选关注点。', '5 分钟', 2),
      chapter('撰写有说服力的个人简介', '用目标岗位、核心能力和代表成果完成开场定位。', '5 分钟', 3),
      chapter('技能矩阵与项目经历匹配', '按岗位要求组织技术栈，并用项目证据支撑熟练度。', '6 分钟', 6),
      chapter('格式规范与最终检查', '检查层级、关键词、真实性与可读性，完成投递版本。', '3 分钟', 7),
    ],
  },
};

export const defaultCourse = courseCatalog['Kubernetes 核心概念与实操'];
