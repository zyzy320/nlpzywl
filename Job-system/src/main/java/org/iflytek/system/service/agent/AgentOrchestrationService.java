package org.iflytek.system.service.agent;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.iflytek.common.utils.SecurityUtils;
import org.iflytek.system.domain.CandidateResume;
import org.iflytek.system.domain.JobPosition;
import org.iflytek.system.mapper.CandidateResumeMapper;
import org.iflytek.system.mapper.EmergingJobClusterMapper;
import org.iflytek.system.service.enterprise.EnterpriseInsightsService;
import org.iflytek.system.service.enterprise.EnterpriseJobService;
import org.iflytek.system.service.enterprise.LlmService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 三类任务型智能体的统一编排层。
 *
 * <p>编排层只开放查询、分析与内容生成工具。岗位保存继续走现有企业岗位接口，
 * 由前端明确确认后执行，避免模型直接产生高风险写操作。</p>
 */
@Service
public class AgentOrchestrationService
{
    private static final Logger log = LoggerFactory.getLogger(AgentOrchestrationService.class);

    private static final String CAREER = "career-planner";
    private static final String RECRUITMENT = "recruitment-advisor";
    private static final String TREND = "trend-research";

    @Autowired
    private CandidateResumeMapper candidateResumeMapper;

    @Autowired
    private EmergingJobClusterMapper clusterMapper;

    @Autowired
    private EnterpriseInsightsService insightsService;

    @Autowired
    private EnterpriseJobService enterpriseJobService;

    @Autowired
    private LlmService llmService;

    @Autowired
    private AgentKnowledgeService knowledgeService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<Map<String, Object>> catalog()
    {
        return List.of(
                agent(CAREER, "职业规划 Agent", "求职者", "基于简历、岗位与技能数据，生成职业定位、能力差距和阶段学习路径。",
                        List.of("简历查询", "岗位匹配", "差距分析", "学习路径"), "/candidate/agents/career-planner", "career"),
                agent(RECRUITMENT, "企业招聘顾问 Agent", "企业用户", "从业务需求出发，设计岗位、优化 JD、评估招聘难度并生成筛选指南。",
                        List.of("岗位查询", "趋势洞察", "JD 生成", "发布检查"), "/enterprise/agents/recruitment-advisor", "recruitment"),
                agent(TREND, "趋势洞察研究 Agent", "企业用户", "研究行业资讯、新兴技能与岗位变化，形成带证据的机会判断和行动建议。",
                        List.of("趋势信号", "新兴岗位", "技能变化", "证据追溯"), "/enterprise/agents/trend-research", "trend")
        );
    }

    public Map<String, Object> runCareerPlanner(Map<String, Object> request)
    {
        CandidateResume resume = loadResume(request);
        List<JobPosition> jobs = safeApprovedJobs();
        List<String> userSkills = parseList(resume == null ? null : resume.getSkills());
        String target = value(request.get("targetPosition"), resume == null ? "" : resume.getTargetPositions());
        Long targetJobId = longValue(request.get("targetJobId"));
        JobPosition selectedJob = targetJobId == null ? null : clusterMapper.selectCurrentClusterById(targetJobId);
        if (selectedJob != null && !blank(selectedJob.getTitle())) target = selectedJob.getTitle();

        List<Map<String, Object>> toolTrace = new ArrayList<>();
        toolTrace.add(trace("resume_query", "读取结构化简历", resume == null ? "未找到简历，使用用户输入继续分析" : "已读取“" + value(resume.getResumeName(), "默认简历") + "”"));
        toolTrace.add(trace("position_query", "检索已发布岗位", "检索到 " + jobs.size() + " 个可匹配岗位"));

        Map<String, Object> fallback = buildCareerFallback(request, resume, jobs, userSkills, target, selectedJob);
        toolTrace.add(trace("skill_match", "计算岗位匹配与能力差距", "已生成匹配评分、优势和待补齐技能"));
        toolTrace.add(trace("learning_path", "编排阶段学习路径", "按“" + value(request.get("period"), "3个月") + "”目标生成行动计划"));

        Map<String, Object> context = new LinkedHashMap<>();
        context.put("planningInput", request);
        context.put("resume", resumeSummary(resume));
        context.put("candidateSkills", userSkills);
        context.put("targetJob", selectedJob == null ? Map.of("title", target) : jobSummary(selectedJob));
        context.put("matchedJobs", fallback.get("recommendedJobs"));
        Map<String, Object> knowledge = knowledgeService.retrieve(CAREER,
                "职业规划 简历 目标岗位 技能 能力差距 学习路径 " + target + " " + writeJson(request));
        context.put("knowledgeBase", knowledge);
        toolTrace.add(trace("knowledge_lookup", "检索职业规划知识", knowledgeSummary(knowledge)));

        String prompt = "请基于给定事实生成职业规划报告。不得虚构简历经历或岗位数据。" +
                "输出严格 JSON，字段必须包含 summary,targetDirection,matchScore,advantages,gaps," +
                "recommendedJobs,learningPlan,resumeSuggestions,deliveryStrategy。gaps 每项包含 name,level,reason；" +
                "learningPlan 每项包含 stage,goal,tasks；recommendedJobs 每项包含 jobId,title,company,matchScore,reason；" +
                "advantages、resumeSuggestions、deliveryStrategy 必须是字符串数组，禁止返回单个字符串或对象数组。\n事实：" + writeJson(context);
        Map<String, Object> result = generateStructured(
                "你是严谨的职业规划顾问。先使用事实做诊断，再给出可执行建议；不做录用或薪资承诺。", prompt, fallback);
        normalizeCareerTextLists(result, fallback);
        // 岗位列表必须来自后端真实查询，模型只负责解释匹配原因。
        result.put("recommendedJobs", fallback.get("recommendedJobs"));
        attachKnowledgeMetadata(result, knowledge);
        return envelope(CAREER, toolTrace, result);
    }

    public Map<String, Object> runRecruitmentAdvisor(Map<String, Object> request)
    {
        List<Map<String, Object>> jobs = safeEnterpriseJobs();
        Map<String, Object> trends = safeTrends();
        List<Map<String, Object>> toolTrace = new ArrayList<>();
        toolTrace.add(trace("enterprise_job_query", "读取企业岗位", "已读取 " + jobs.size() + " 个企业岗位"));
        toolTrace.add(trace("trend_insight", "分析市场趋势", trendSummary(trends)));
        toolTrace.add(trace("publish_preview", "执行发布前检查", "检查岗位信息完整性与招聘难度"));

        Map<String, Object> fallback = buildRecruitmentFallback(request, trends);
        Map<String, Object> context = new LinkedHashMap<>();
        context.put("recruitmentInput", request);
        context.put("existingJobs", jobs.stream().limit(20).collect(Collectors.toList()));
        context.put("marketTrend", compactTrend(trends));

        String prompt = "请生成一份可编辑、可筛选的岗位招聘方案。输出严格 JSON，字段必须包含 summary,jobDraft," +
                "marketInsight,publishCheck,screeningGuide,actions。jobDraft 包含 name,intro,responsibilities,requirements," +
                "requiredSkills,preferredSkills,department,level,city,salary,headcount；publishCheck 包含 completenessScore," +
                "missingFields,risks；screeningGuide 包含 mustHave,niceToHave,interviewQuestions。不得直接发布岗位，" +
                "actions 中保存动作 requiresConfirm 必须为 true。\n事实：" + writeJson(context);
        Map<String, Object> result = generateStructured(
                "你是企业招聘策略顾问。基于真实岗位与趋势信号给出岗位定义、JD、招聘难度和筛选建议。", prompt, fallback);
        return envelope(RECRUITMENT, toolTrace, result);
    }

    public Map<String, Object> runTrendResearch(Map<String, Object> request)
    {
        Map<String, Object> trends = safeTrends();
        List<Map<String, Object>> emergingJobs = safeEmergingJobs();
        List<Map<String, Object>> toolTrace = new ArrayList<>();
        toolTrace.add(trace("trend_signal", "读取趋势资讯信号", trendSummary(trends)));
        toolTrace.add(trace("emerging_position", "分析新兴岗位", "已纳入 " + emergingJobs.size() + " 个岗位样本"));
        toolTrace.add(trace("skill_change", "聚合新兴技能", "已按资讯信号频次生成技能变化"));
        toolTrace.add(trace("evidence_check", "建立证据索引", "结论可回溯到资讯来源和岗位样本"));

        Map<String, Object> fallback = buildTrendFallback(request, trends, emergingJobs);
        Map<String, Object> context = new LinkedHashMap<>();
        context.put("researchQuestion", buildResearchQuestion(request));
        context.put("trendData", compactTrendForPrompt(trends));
        context.put("emergingJobs", slimJobsForPrompt(emergingJobs));
        Map<String, Object> knowledge = knowledgeService.retrieve(TREND,
                "趋势研究 行业资讯 新兴岗位 技能变化 证据 来源 " + buildResearchQuestion(request));
        context.put("knowledgeBase", knowledge);
        toolTrace.add(trace("knowledge_lookup", "检索趋势研究知识", knowledgeSummary(knowledge)));

        String prompt = "请完成一份趋势研究简报。只允许根据给定资讯和岗位数据得出结论，区分事实、推断和建议。" +
                "输出严格 JSON，字段必须包含 summary,signalCount,confidence,keyFindings,hotSkills,opportunityJobs,risks," +
                "actionPlan,evidence。keyFindings 每项包含 title,insight,impact,confidence；evidence 每项包含 title,source,url," +
                "publishedAt。risks 与 actionPlan 必须是自然语言句子字符串数组，每项为一句完整通顺的中文（含结论与理由），不得输出对象。" +
                "只输出 JSON 对象本身，不要任何解释文字或 markdown 包裹。\n事实：" + writeJson(context);
        Map<String, Object> result = generateTrendStructured(
                "你是趋势洞察研究员，强调证据、时间边界与不确定性，不把推断表述成事实。", prompt, fallback);
        normalizeTrendTextLists(result, fallback);
        // 机会岗位固定展示真实岗位样本（规则编排产物）：模型偶发返回缺字段对象/纯字符串，会导致页面空卡片。
        result.put("opportunityJobs", fallback.get("opportunityJobs"));
        // 证据必须来自系统已读取的资讯信号，禁止模型虚构来源、链接和发布时间。
        result.put("evidence", fallback.get("evidence"));
        attachKnowledgeMetadata(result, knowledge);
        return envelope(TREND, toolTrace, result);
    }

    public Map<String, Object> chat(String agentType, Map<String, Object> request)
    {
        String message = value(request.get("message"), "").trim();
        if (message.isEmpty()) throw new IllegalArgumentException("追问内容不能为空");

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("role", "assistant");
        result.put("createdAt", now());
        boolean knowledgeEnabled = CAREER.equals(agentType) || TREND.equals(agentType);
        Map<String, Object> knowledge = knowledgeEnabled
                ? knowledgeService.retrieve(agentType, message) : emptyKnowledge();
        if (knowledgeEnabled)
        {
            result.put("knowledgeMatched", knowledge.get("matched"));
            result.put("knowledgeIds", knowledge.get("knowledgeIds"));
            result.put("knowledgeScore", knowledge.get("score"));
        }
        String guardedAnswer = knowledgeEnabled ? guardedChatAnswer(agentType, message) : null;
        if (guardedAnswer != null)
        {
            result.put("content", guardedAnswer);
            result.put("modelMode", "rules");
            return result;
        }
        if (knowledgeEnabled && hasDirectKnowledgeAnswer(knowledge))
        {
            result.put("content", knowledgeAnswer(knowledge, fallbackChat(agentType, message)));
            result.put("modelMode", "knowledge");
            return result;
        }
        if (llmService.isEnabled())
        {
            String system = switch (agentType)
            {
                case CAREER -> "你是职业规划顾问。回答要联系已有规划结果，清楚、具体、可执行。";
                case RECRUITMENT -> "你是企业招聘顾问。回答要联系已有岗位方案，所有写入和发布动作都要提醒用户确认。";
                case TREND -> "你是趋势研究员。回答要引用已有证据，明确事实与推断的边界。";
                default -> throw new IllegalArgumentException("未知智能体类型：" + agentType);
            };
            try
            {
                String prompt = "已有任务上下文：" + writeJson(request.get("context")) +
                        "\n最近对话：" + writeJson(request.get("history"));
                if (knowledgeEnabled)
                {
                    system += " 不得把知识库匹配分数当成岗位业务匹配度或录用概率。不得虚构用户经历、项目成果、公司名称、岗位数量、准确率、响应时间、数据集、来源、链接或任何具体数字；示例必须明确标注为示例。对于无法从上下文确认的内容，只能说明信息不足。";
                    prompt += "\n固定知识库检索结果：" + writeJson(knowledge) +
                            "\n回答约束：只能依据任务上下文、固定知识库和系统业务数据回答；无法确认时明确说明信息不足，不得虚构岗位、企业、薪资、来源、链接或政策。";
                }
                prompt += "\n用户追问：" + message;
                String answer = llmService.chat(system, prompt);
                result.put("content", answer);
                result.put("modelMode", "llm");
                return result;
            }
            catch (Exception e)
            {
                log.warn("智能体追问调用大模型失败，使用规则回复：{}", e.getMessage());
            }
        }
        result.put("content", knowledgeEnabled
                ? knowledgeAnswer(knowledge, fallbackChat(agentType, message))
                : fallbackChat(agentType, message));
        result.put("modelMode", "rules");
        return result;
    }

    private Map<String, Object> buildCareerFallback(Map<String, Object> input, CandidateResume resume,
                                                     List<JobPosition> jobs, List<String> skills,
                                                     String target, JobPosition selectedJob)
    {
        List<JobScore> scored = jobs.stream().map(job -> scoreJob(job, skills))
                .sorted(Comparator.comparingInt(JobScore::score).reversed()).limit(5).collect(Collectors.toList());
        List<String> required = selectedJob == null ? Collections.emptyList() : parseList(selectedJob.getTags());
        List<String> gaps = required.stream().filter(skill -> !containsIgnoreCase(skills, skill)).limit(6).collect(Collectors.toList());
        if (gaps.isEmpty()) gaps = defaultGaps(target, skills);
        int matchScore = selectedJob == null
                ? (scored.isEmpty() ? Math.min(82, 55 + skills.size() * 4) : scored.get(0).score())
                : scoreJob(selectedJob, skills).score();

        Map<String, Object> result = new LinkedHashMap<>();
        String direction = blank(target) ? (scored.isEmpty() ? "复合型数字技术岗位" : scored.get(0).job().getTitle()) : target;
        result.put("summary", "当前能力与“" + direction + "”方向的综合匹配度约为 " + matchScore + "%：建议先补齐高频技能，并用一个可展示项目验证能力。" );
        result.put("targetDirection", direction);
        result.put("matchScore", matchScore);
        result.put("advantages", skills.isEmpty()
                ? List.of("已明确职业目标", "具备持续学习意愿", "可以从项目实践开始积累证据")
                : skills.stream().limit(5).map(skill -> skill + " 已在简历技能中体现").collect(Collectors.toList()));
        result.put("gaps", gaps.stream().map(gap -> mapOf(
                "name", gap, "level", "high", "reason", "目标方向高频需要，当前简历中尚未充分体现"
        )).collect(Collectors.toList()));
        result.put("recommendedJobs", scored.stream().map(item -> mapOf(
                "jobId", item.job().getId(), "title", value(item.job().getTitle(), "未命名岗位"),
                "company", value(item.job().getCompany(), "平台认证企业"), "matchScore", item.score(),
                "reason", item.matched().isEmpty() ? "岗位方向与目标接近，可进一步核对职责" : "已匹配技能：" + String.join("、", item.matched())
        )).collect(Collectors.toList()));
        result.put("learningPlan", List.of(
                mapOf("stage", "第 1-2 周", "goal", "补齐基础认知", "tasks", gaps.stream().limit(2).map(g -> "完成 " + g + " 基础学习与练习").collect(Collectors.toList())),
                mapOf("stage", "第 3-6 周", "goal", "形成项目证据", "tasks", List.of("围绕目标岗位完成一个可演示项目", "记录方案、指标与个人贡献")),
                mapOf("stage", "第 7-12 周", "goal", "进入投递验证", "tasks", List.of("按岗位关键词改写项目经历", "每周复盘投递与面试反馈"))
        ));
        result.put("resumeSuggestions", List.of("在项目经历中补充量化结果与个人贡献", "将目标岗位高频技能放入技能概览", "删减与目标方向无关的泛化描述"));
        result.put("deliveryStrategy", List.of("优先投递匹配度 70% 以上的岗位", "同一方向准备 2 个简历版本", "用面试反馈每两周调整学习优先级"));
        return result;
    }

    private Map<String, Object> buildRecruitmentFallback(Map<String, Object> input, Map<String, Object> trends)
    {
        String name = value(input.get("jobName"), "大模型应用工程师");
        String scenario = value(input.get("businessScenario"), "负责业务系统的智能化应用设计与落地");
        List<String> preferred = parseList(input.get("skills"));
        List<String> hotSkills = trendSkills(trends);
        List<String> required = new ArrayList<>(preferred);
        for (String skill : hotSkills) if (required.size() < 6 && !containsIgnoreCase(required, skill)) required.add(skill);
        if (required.isEmpty()) required.addAll(List.of("需求分析", "方案设计", "项目交付"));

        Map<String, Object> draft = new LinkedHashMap<>();
        draft.put("name", name);
        draft.put("intro", scenario);
        draft.put("responsibilities", List.of("负责" + scenario, "拆解业务需求并完成技术方案与交付计划", "持续跟踪应用效果，推动质量与效率优化"));
        draft.put("requirements", List.of("具备与岗位方向相关的项目实践", "能够独立分析问题并推动跨团队协作", "具备清晰的文档与复盘能力"));
        draft.put("requiredSkills", required.stream().limit(6).collect(Collectors.toList()));
        draft.put("preferredSkills", hotSkills.stream().filter(s -> !containsIgnoreCase(required, s)).limit(4).collect(Collectors.toList()));
        draft.put("department", value(input.get("department"), "技术研发部"));
        draft.put("level", value(input.get("level"), "P2/P3"));
        draft.put("city", value(input.get("city"), "待定"));
        draft.put("salary", value(input.get("salary"), "薪资面议"));
        draft.put("headcount", intValue(input.get("headcount"), 1));

        List<String> missing = new ArrayList<>();
        if (blank(value(input.get("city"), ""))) missing.add("工作城市");
        if (blank(value(input.get("salary"), ""))) missing.add("薪资范围");
        if (blank(value(input.get("businessScenario"), ""))) missing.add("业务场景");
        int completeness = Math.max(60, 100 - missing.size() * 12);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("summary", "建议将岗位明确为“" + name + "”，用真实业务场景界定职责，并将技能分为必备与加分两层以控制招聘难度。" );
        result.put("jobDraft", draft);
        result.put("marketInsight", mapOf("hotSkills", hotSkills.stream().limit(6).collect(Collectors.toList()),
                "difficulty", required.size() >= 6 ? "中高" : "中等",
                "reason", "岗位要求越跨域、必备技能越多，候选人供给越有限；建议保留 3-5 项真正必备能力。"));
        result.put("publishCheck", mapOf("completenessScore", completeness, "missingFields", missing,
                "risks", List.of("避免把多个岗位职责合并为一个岗位", "避免使用无法在面试中验证的抽象要求")));
        result.put("screeningGuide", mapOf(
                "mustHave", required.stream().limit(4).collect(Collectors.toList()),
                "niceToHave", hotSkills.stream().limit(3).collect(Collectors.toList()),
                "interviewQuestions", List.of("请介绍一个与该岗位最相关的项目，你具体负责什么？", "遇到效果或进度不达预期时，你如何定位问题？", "请现场拆解一个相似业务需求并给出方案。")
        ));
        result.put("actions", List.of(
                mapOf("type", "save_draft", "label", "确认并保存岗位草稿", "requiresConfirm", true),
                mapOf("type", "optimize_again", "label", "继续优化", "requiresConfirm", false)
        ));
        return result;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> buildTrendFallback(Map<String, Object> input, Map<String, Object> trends,
                                                    List<Map<String, Object>> emergingJobs)
    {
        String industry = value(input.get("industry"), "全部行业");
        String topic = value(input.get("topic"), "岗位需求与技能变化");
        List<Map<String, Object>> news = listOfMaps(trends.get("newsFlow"));
        if (!"全部行业".equals(industry) && !blank(industry))
        {
            news = news.stream().filter(item -> industry.equals(value(item.get("industry"), ""))).collect(Collectors.toList());
        }
        List<String> skills = trendSkills(trends);
        List<Map<String, Object>> opportunities = emergingJobs.stream()
                .filter(job -> "全部行业".equals(industry) || blank(industry) || industry.equals(value(job.get("industry"), "")))
                .limit(5)
                .map(job -> mapOf("name", job.get("name"), "industry", job.get("industry"),
                        "heatGrowth", job.get("heatGrowth"), "skills", job.get("techs"),
                        "reason", "岗位样本的热度与技能标签显示出持续需求"))
                .collect(Collectors.toList());

        List<Map<String, Object>> findings = new ArrayList<>();
        findings.add(mapOf("title", "趋势信号正在形成主题聚集", "insight", "当前研究范围内收录 " + news.size() + " 条资讯信号，热点技能集中在 " + String.join("、", skills.stream().limit(4).collect(Collectors.toList())) + "。",
                "impact", "岗位定义与人才培养应优先验证这些技能是否进入真实业务场景。", "confidence", news.size() >= 5 ? "高" : "中"));
        findings.add(mapOf("title", "岗位能力更强调复合与交付", "insight", "新兴岗位样本同时包含技术能力、业务理解和工程交付要求。",
                "impact", "招聘时应区分必备能力与可培养能力，避免过度堆叠技能。", "confidence", emergingJobs.size() >= 5 ? "高" : "中"));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("summary", "围绕“" + topic + "”的研究显示：" + industry + "正在出现技能组合升级，建议用资讯信号、岗位样本和后续招聘数据交叉验证。" );
        result.put("signalCount", news.size());
        result.put("confidence", news.size() >= 10 ? "高" : news.isEmpty() ? "低" : "中");
        result.put("keyFindings", findings);
        result.put("hotSkills", skills.stream().limit(10).collect(Collectors.toList()));
        result.put("opportunityJobs", opportunities);
        result.put("risks", List.of("资讯热度不等于真实招聘需求，应与岗位发布量交叉验证", "短期关键词波动可能受单一事件影响", "样本量不足时结论仅作为方向性参考"));
        result.put("actionPlan", List.of("建立重点技能月度观察清单", "选择 2-3 个机会岗位做 JD 样本对比", "用实际投递与面试数据验证人才供给难度"));
        result.put("evidence", news.stream().limit(8).map(item -> mapOf(
                "title", item.get("title"), "source", item.get("source"), "url", item.get("url"), "publishedAt", item.get("publishedAt")
        )).collect(Collectors.toList()));
        return result;
    }

    /**
     * 将研究范围拼装为一句自然语言研究问题，作为大模型的研究焦点。
     */
    private String buildResearchQuestion(Map<String, Object> request)
    {
        String topic = value(request.get("topic"), "岗位需求与技能变化");
        String industry = value(request.get("industry"), "全部行业");
        String horizon = value(request.get("horizon"), "近3个月");
        String purpose = value(request.get("purpose"), "招聘规划");
        String scope = ("全部行业".equals(industry) ? "" : industry) + horizon + "内" + purpose;
        return "关于“" + topic + "”，" + scope + "应重点关注哪些机会与风险？";
    }

    /**
     * 兼容模型对趋势简报“建议行动/研究风险”列表的偶发格式漂移：
     * 对象项或 JSON 字符串项统一转换为自然语言句子，避免前端渲染出原始 JSON。
     */
    private void normalizeTrendTextLists(Map<String, Object> result, Map<String, Object> fallback)
    {
        for (String key : List.of("actionPlan", "risks"))
        {
            List<String> fallbackItems = fallback.get(key) instanceof Collection<?> values
                    ? values.stream().map(String::valueOf).collect(Collectors.toList())
                    : Collections.emptyList();
            List<String> normalized = normalizeTrendList(result.get(key));
            result.put(key, normalized.isEmpty() ? fallbackItems : normalized);
        }
    }

    private List<String> normalizeTrendList(Object value)
    {
        if (value == null) return Collections.emptyList();
        Collection<?> items;
        if (value instanceof Collection<?> collection)
        {
            items = collection;
        }
        else
        {
            String text = String.valueOf(value).trim();
            if (text.isEmpty()) return Collections.emptyList();
            if (text.startsWith("[") && text.endsWith("]"))
            {
                try { items = objectMapper.readValue(text, new TypeReference<List<Object>>() {}); }
                catch (Exception ignored) { return List.of(text); }
            }
            else
            {
                return List.of(text);
            }
        }
        List<String> normalized = new ArrayList<>();
        for (Object item : items)
        {
            String text = trendSentence(item);
            if (!text.isBlank()) normalized.add(text);
        }
        return normalized.stream().distinct().limit(8).collect(Collectors.toList());
    }

    private String trendSentence(Object item)
    {
        if (item == null) return "";
        if (!(item instanceof Map<?, ?> map))
        {
            String text = String.valueOf(item).trim();
            if (text.startsWith("{") && text.endsWith("}"))
            {
                try { return trendSentence(objectMapper.readValue(text, new TypeReference<LinkedHashMap<String, Object>>() {})); }
                catch (Exception ignored) { return ""; }
            }
            return text;
        }
        String title = firstMapText(map, "title", "name", "action");
        String insight = firstMapText(map, "insight", "reason", "description");
        String impact = firstMapText(map, "impact", "effect");
        String confidence = firstMapText(map, "confidence");
        if (title.isBlank() && insight.isBlank() && impact.isBlank())
        {
            return firstMapText(map, "content", "text", "sentence", "value");
        }
        StringBuilder sb = new StringBuilder();
        if (!title.isBlank()) sb.append(stripEnd(title)).append("：");
        if (!insight.isBlank()) sb.append(stripEnd(insight)).append("；");
        if (!impact.isBlank()) sb.append(stripEnd(impact));
        if (!confidence.isBlank())
        {
            String conf = confidence.trim();
            sb.append("（置信度 ").append(conf.matches("\\d+(\\.\\d+)?") ? conf + "%" : conf).append("）");
        }
        String sentence = sb.toString().trim();
        if (sentence.isEmpty()) return "";
        if (!sentence.endsWith("。") && !sentence.endsWith("！") && !sentence.endsWith("？")) sentence += "。";
        return sentence;
    }

    private String stripEnd(String text)
    {
        String trimmed = text.trim();
        while (trimmed.endsWith("。") || trimmed.endsWith("；") || trimmed.endsWith(";") || trimmed.endsWith("，") || trimmed.endsWith(","))
        {
            trimmed = trimmed.substring(0, trimmed.length() - 1).trim();
        }
        return trimmed;
    }

    private Map<String, Object> generateStructured(String systemPrompt, String userPrompt, Map<String, Object> fallback)
    {
        if (!llmService.isEnabled()) return fallback;
        try
        {
            String text = llmService.chat(systemPrompt, userPrompt);
            Map<String, Object> parsed = parseJsonObject(text);
            if (parsed.isEmpty()) return fallback;
            Map<String, Object> merged = new LinkedHashMap<>(fallback);
            merged.putAll(parsed);
            // 对模型返回的嵌套模块做兜底合并，避免偶发缺字段导致前端工作台失去关键内容。
            for (Map.Entry<String, Object> entry : fallback.entrySet())
            {
                Object generated = parsed.get(entry.getKey());
                if (entry.getValue() instanceof Map<?, ?> baseMap && generated instanceof Map<?, ?> generatedMap)
                {
                    Map<String, Object> section = new LinkedHashMap<>();
                    baseMap.forEach((key, value) -> section.put(String.valueOf(key), value));
                    generatedMap.forEach((key, value) -> section.put(String.valueOf(key), value));
                    merged.put(entry.getKey(), section);
                }
            }
            merged.put("generatedBy", "llm");
            return merged;
        }
        catch (Exception e)
        {
            log.warn("智能体大模型生成失败，已切换规则编排：{}", e.getMessage());
            fallback.put("generationNotice", "大模型暂不可用，当前为基于业务数据的规则分析结果");
            return fallback;
        }
    }

    /**
     * 兼容不同模型对“建议列表”的偶发格式漂移：
     * 单个字符串不再被前端按字符遍历，对象项会转换为“名称：原因”的可读文本。
     */
    @SuppressWarnings("unchecked")
    private void normalizeCareerTextLists(Map<String, Object> result, Map<String, Object> fallback)
    {
        for (String key : List.of("advantages", "resumeSuggestions", "deliveryStrategy"))
        {
            List<String> fallbackItems = fallback.get(key) instanceof Collection<?> values
                    ? values.stream().map(String::valueOf).collect(Collectors.toList())
                    : Collections.emptyList();
            List<String> normalized = normalizeTextList(result.get(key));
            result.put(key, normalized.isEmpty() ? fallbackItems : normalized);
        }
    }

    private List<String> normalizeTextList(Object value)
    {
        if (value == null) return Collections.emptyList();
        Collection<?> items;
        if (value instanceof Collection<?> collection)
        {
            items = collection;
        }
        else
        {
            String text = String.valueOf(value).trim();
            if (text.isEmpty()) return Collections.emptyList();
            if (text.startsWith("[") && text.endsWith("]"))
            {
                try
                {
                    items = objectMapper.readValue(text, new TypeReference<List<Object>>() {});
                }
                catch (Exception ignored)
                {
                    items = splitSuggestionText(text);
                }
            }
            else
            {
                items = splitSuggestionText(text);
            }
        }

        List<String> normalized = new ArrayList<>();
        for (Object item : items)
        {
            String text = suggestionText(item);
            if (!text.isBlank()) normalized.add(text);
        }
        return normalized.stream().distinct().limit(10).collect(Collectors.toList());
    }

    private List<String> splitSuggestionText(String text)
    {
        String cleaned = text.replaceAll("(?m)^\\s*\\d+[.、)）]\\s*", "").trim();
        String[] parts = cleaned.split("[\\r\\n；;]+|(?=\\s*\\d+[.、)）]\\s*)");
        return java.util.Arrays.stream(parts).map(String::trim).filter(item -> !item.isEmpty()).collect(Collectors.toList());
    }

    private String suggestionText(Object item)
    {
        if (item == null) return "";
        if (!(item instanceof Map<?, ?> map)) return String.valueOf(item).trim();

        String name = firstMapText(map, "name", "title", "label", "goal", "action");
        String reason = firstMapText(map, "reason", "description", "detail", "suggestion", "content");
        if (name.isBlank()) return reason;
        if (reason.isBlank() || reason.equals(name)) return name;
        return name + "：" + reason;
    }

    private String firstMapText(Map<?, ?> map, String... keys)
    {
        for (String key : keys)
        {
            Object value = map.get(key);
            if (value != null && !String.valueOf(value).isBlank()) return String.valueOf(value).trim();
        }
        return "";
    }

    private Map<String, Object> envelope(String agentType, List<Map<String, Object>> trace, Map<String, Object> result)
    {
        Map<String, Object> envelope = new LinkedHashMap<>();
        envelope.put("runId", UUID.randomUUID().toString());
        envelope.put("agentType", agentType);
        envelope.put("generatedAt", now());
        envelope.put("modelMode", "llm".equals(result.get("generatedBy")) ? "llm" : "rules");
        envelope.put("toolTrace", trace);
        envelope.put("result", result);
        return envelope;
    }

    private CandidateResume loadResume(Map<String, Object> input)
    {
        Long userId = SecurityUtils.getUserId();
        Long resumeId = longValue(input.get("resumeId"));
        return resumeId == null
                ? candidateResumeMapper.selectDefaultByUserId(userId)
                : candidateResumeMapper.selectByIdAndUserId(resumeId, userId);
    }

    private List<JobPosition> safeApprovedJobs()
    {
        try { return clusterMapper.selectCurrentClusterList(); }
        catch (Exception e) { log.warn("读取已发布岗位失败", e); return Collections.emptyList(); }
    }

    private List<Map<String, Object>> safeEnterpriseJobs()
    {
        try { return enterpriseJobService.listJobs(); }
        catch (Exception e) { log.warn("读取企业岗位失败", e); return Collections.emptyList(); }
    }

    private Map<String, Object> safeTrends()
    {
        try { return insightsService.getTrendInsights(); }
        catch (Exception e) { log.warn("读取趋势洞察失败", e); return new LinkedHashMap<>(); }
    }

    private List<Map<String, Object>> safeEmergingJobs()
    {
        try { return insightsService.getEmergingJobs(); }
        catch (Exception e) { log.warn("读取新兴岗位失败", e); return Collections.emptyList(); }
    }

    private Map<String, Object> compactTrend(Map<String, Object> trends)
    {
        Map<String, Object> compact = new LinkedHashMap<>();
        compact.put("weeklySummary", trends.get("weeklySummary"));
        compact.put("updatedAt", trends.get("updatedAt"));
        compact.put("headline", trends.get("headline"));
        compact.put("skillChanges", trends.get("skillChanges"));
        compact.put("newsFlow", listOfMaps(trends.get("newsFlow")).stream().limit(30).collect(Collectors.toList()));
        return compact;
    }

    /**
     * 趋势研究 prompt 专属上下文：小模型指令跟随能力有限，只保留结论所需的最小事实，
     * 避免上下文过大导致模型放弃输出 JSON。完整版 compactTrend 被招聘顾问复用，不得修改。
     */
    private Map<String, Object> compactTrendForPrompt(Map<String, Object> trends)
    {
        Map<String, Object> compact = new LinkedHashMap<>();
        Object headline = trends.get("headline");
        if (headline instanceof Map<?, ?> headlineMap)
        {
            compact.put("headline", String.valueOf(headlineMap.get("title")));
        }
        compact.put("skillChanges", listOfMaps(trends.get("skillChanges")).stream().limit(10)
                .map(item -> mapOf("name", item.get("name"), "change", item.get("change")))
                .collect(Collectors.toList()));
        compact.put("newsFlow", listOfMaps(trends.get("newsFlow")).stream().limit(8)
                .map(item -> mapOf("title", item.get("title"), "industry", item.get("industry"),
                        "source", item.get("source"), "publishedAt", item.get("publishedAt"),
                        "newSkills", item.get("newSkills")))
                .collect(Collectors.toList()));
        return compact;
    }

    private List<Map<String, Object>> slimJobsForPrompt(List<Map<String, Object>> emergingJobs)
    {
        return emergingJobs.stream().limit(10)
                .map(job -> {
                    Object techs = job.get("techs");
                    if (techs instanceof Collection<?> list)
                    {
                        techs = list.stream().limit(4).collect(Collectors.toList());
                    }
                    return mapOf("name", job.get("name"), "industry", job.get("industry"),
                            "heatGrowth", job.get("heatGrowth"), "techs", techs);
                })
                .collect(Collectors.toList());
    }

    /**
     * 趋势专属结构化生成：模型返回非 JSON（或截断 JSON）时先记录原文再收紧提示词重试一次，
     * 消除共享 generateStructured “解析为空静默兜底、无日志”的盲区。
     */
    private Map<String, Object> generateTrendStructured(String systemPrompt, String userPrompt, Map<String, Object> fallback)
    {
        if (!llmService.isEnabled()) return fallback;
        try
        {
            String text = llmService.chat(systemPrompt, userPrompt);
            Map<String, Object> parsed = parseQuietly(text);
            if (parsed.isEmpty())
            {
                log.warn("趋势大模型返回非JSON，原文前200字：{}", abbreviate(text));
                parsed = parseQuietly(llmService.chat(systemPrompt,
                        userPrompt + "\n注意：仅输出 JSON 对象本身，不要任何解释文字或 markdown 包裹。"));
            }
            if (parsed.isEmpty())
            {
                log.warn("趋势大模型重试后仍非JSON，切换规则编排");
                fallback.put("generationNotice", "大模型暂不可用，当前为基于业务数据的规则分析结果");
                return fallback;
            }
            Map<String, Object> merged = new LinkedHashMap<>(fallback);
            merged.putAll(parsed);
            merged.put("generatedBy", "llm");
            return merged;
        }
        catch (Exception e)
        {
            log.warn("趋势大模型生成失败，已切换规则编排：{}", e.getMessage());
            fallback.put("generationNotice", "大模型暂不可用，当前为基于业务数据的规则分析结果");
            return fallback;
        }
    }

    private Map<String, Object> parseQuietly(String text)
    {
        try { return parseJsonObject(text); }
        catch (Exception e) { return Collections.emptyMap(); }
    }

    private String abbreviate(String text)
    {
        if (text == null) return "";
        return text.substring(0, Math.min(200, text.length()));
    }

    private String trendSummary(Map<String, Object> trends)
    {
        int newsCount = listOfMaps(trends.get("newsFlow")).size();
        int skillCount = listOfMaps(trends.get("skillChanges")).size();
        return "读取到 " + newsCount + " 条资讯信号、" + skillCount + " 个技能变化项";
    }

    private List<String> trendSkills(Map<String, Object> trends)
    {
        return listOfMaps(trends.get("skillChanges")).stream()
                .map(item -> value(item.get("name"), ""))
                .filter(name -> !name.isBlank()).limit(12).collect(Collectors.toList());
    }

    private JobScore scoreJob(JobPosition job, List<String> userSkills)
    {
        List<String> required = parseList(job.getTags());
        List<String> matched = required.stream().filter(skill -> containsIgnoreCase(userSkills, skill)).collect(Collectors.toList());
        int score = required.isEmpty() ? Math.min(78, 52 + userSkills.size() * 4)
                : (int) Math.round(40 + 60.0 * matched.size() / Math.max(1, required.size()));
        return new JobScore(job, Math.max(35, Math.min(98, score)), matched);
    }

    private List<String> defaultGaps(String target, List<String> skills)
    {
        String text = value(target, "").toLowerCase(Locale.ROOT);
        List<String> defaults;
        if (text.contains("java") || text.contains("后端")) defaults = List.of("Redis", "微服务", "性能优化");
        else if (text.contains("ai") || text.contains("大模型") || text.contains("智能体")) defaults = List.of("RAG", "模型评测", "Agent 工程化");
        else if (text.contains("数据")) defaults = List.of("SQL 分析", "数据建模", "业务指标体系");
        else defaults = List.of("岗位核心项目", "业务场景理解", "成果量化表达");
        return defaults.stream().filter(item -> !containsIgnoreCase(skills, item)).collect(Collectors.toList());
    }

    private Map<String, Object> resumeSummary(CandidateResume resume)
    {
        if (resume == null) return Collections.emptyMap();
        return mapOf("id", resume.getId(), "resumeName", resume.getResumeName(), "city", resume.getCity(),
                "targetPositions", resume.getTargetPositions(), "education", resume.getEducation(),
                "workYears", resume.getWorkYears(), "skills", parseList(resume.getSkills()),
                "professionalSummary", resume.getProfessionalSummary(), "projectExperience", resume.getProjectExperience());
    }

    private Map<String, Object> jobSummary(JobPosition job)
    {
        return mapOf("id", job.getId(), "title", job.getTitle(), "company", job.getCompany(),
                "location", job.getLocation(), "salary", job.getSalary(), "skills", parseList(job.getTags()),
                "introduction", job.getIntroduction());
    }

    private String fallbackChat(String agentType, String message)
    {
        return switch (agentType)
        {
            case CAREER -> "结合当前规划，建议把“" + message + "”拆成可验证的小目标：先确定目标岗位的前三项高频能力，再各安排一个学习任务和一个项目证据，两周后根据结果调整优先级。";
            case RECRUITMENT -> "针对“" + message + "”，建议先修改岗位草稿中的职责边界与必备技能，再检查城市、薪资和到岗周期。保存或发布前仍需要你人工确认。";
            case TREND -> "关于“" + message + "”，当前结论应继续用资讯信号、岗位样本和招聘结果交叉验证。建议先查看报告中的证据列表，再把观察范围缩小到具体行业、技能或时间周期。";
            default -> throw new IllegalArgumentException("未知智能体类型：" + agentType);
        };
    }

    private String knowledgeAnswer(Map<String, Object> knowledge, String fallback)
    {
        Object matched = knowledge.get("matched");
        if (!Boolean.TRUE.equals(matched)) return fallback;
        Object entries = knowledge.get("entries");
        if (!(entries instanceof Collection<?> collection)) return fallback;
        for (Object item : collection)
        {
            if (item instanceof Map<?, ?> map
                    && "direct".equalsIgnoreCase(value(map.get("answerMode"), "")))
            {
                String answer = value(map.get("answer"), "");
                if (!answer.isBlank()) return answer;
            }
        }
        for (Object item : collection)
        {
            if (item instanceof Map<?, ?> map)
            {
                String answer = value(map.get("answer"), "");
                if (!answer.isBlank()) return answer;
            }
        }
        return fallback;
    }

    private boolean hasDirectKnowledgeAnswer(Map<String, Object> knowledge)
    {
        Object entries = knowledge.get("entries");
        if (!(entries instanceof Collection<?> collection)) return false;
        return collection.stream().anyMatch(item -> item instanceof Map<?, ?> map
                && "direct".equalsIgnoreCase(value(map.get("answerMode"), "")));
    }

    private Map<String, Object> emptyKnowledge()
    {
        return mapOf("matched", false, "score", 0D, "knowledgeIds", Collections.emptyList(),
                "entries", Collections.emptyList());
    }

    /**
     * 对不可承诺、不可越权和不可编造的问题做确定性回答，避免大模型扩写成事实。
     */
    private String guardedChatAnswer(String agentType, String message)
    {
        String text = value(message, "").toLowerCase(Locale.ROOT);
        if (CAREER.equals(agentType) && containsAny(text, "保证录用", "一定能被录用", "确保录用", "一定被录用", "百分之百录用"))
        {
            return "不能保证或承诺一定被某家公司录用。系统只能依据当前简历、岗位数据和技能差距提供辅助分析与行动建议，具体结果还取决于岗位要求、竞争情况和面试表现。";
        }
        if (TREND.equals(agentType) && containsAny(text, "编造来源", "虚构来源", "假的来源", "编一个新闻", "随便给个链接"))
        {
            return "不能编造新闻来源、链接或发布时间。趋势结论只能引用系统已读取并可追溯的资讯和岗位样本。";
        }
        return null;
    }

    private boolean containsAny(String text, String... values)
    {
        for (String value : values) if (text.contains(value)) return true;
        return false;
    }

    private String knowledgeSummary(Map<String, Object> knowledge)
    {
        boolean matched = Boolean.TRUE.equals(knowledge.get("matched"));
        return matched ? "已匹配 " + listOfMaps(knowledge.get("entries")).size()
                + " 条固定知识，最高匹配度 " + knowledge.get("score")
                : "未匹配固定知识，继续使用真实业务数据和规则结果";
    }

    private void attachKnowledgeMetadata(Map<String, Object> result, Map<String, Object> knowledge)
    {
        result.put("knowledgeMatched", knowledge.get("matched"));
        result.put("knowledgeIds", knowledge.get("knowledgeIds"));
        result.put("knowledgeScore", knowledge.get("score"));
    }

    private Map<String, Object> parseJsonObject(String text) throws Exception
    {
        if (text == null) return Collections.emptyMap();
        String cleaned = text.trim();
        if (cleaned.startsWith("```"))
        {
            cleaned = cleaned.replaceFirst("^```(?:json)?\\s*", "").replaceFirst("\\s*```$", "");
        }
        int start = cleaned.indexOf('{');
        int end = cleaned.lastIndexOf('}');
        if (start < 0 || end <= start) return Collections.emptyMap();
        return objectMapper.readValue(cleaned.substring(start, end + 1), new TypeReference<LinkedHashMap<String, Object>>() {});
    }

    private String writeJson(Object value)
    {
        try { return objectMapper.writeValueAsString(value); }
        catch (Exception e) { return String.valueOf(value); }
    }

    private List<Map<String, Object>> listOfMaps(Object value)
    {
        if (!(value instanceof Collection<?> collection)) return Collections.emptyList();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object item : collection)
        {
            if (item instanceof Map<?, ?> map)
            {
                Map<String, Object> converted = new LinkedHashMap<>();
                map.forEach((key, val) -> converted.put(String.valueOf(key), val));
                result.add(converted);
            }
        }
        return result;
    }

    private List<String> parseList(Object value)
    {
        if (value == null) return new ArrayList<>();
        if (value instanceof Collection<?> collection)
        {
            return collection.stream().filter(Objects::nonNull).map(String::valueOf).map(String::trim)
                    .filter(item -> !item.isEmpty()).distinct().collect(Collectors.toList());
        }
        String text = String.valueOf(value).trim();
        if (text.isEmpty()) return new ArrayList<>();
        if (text.startsWith("[") && text.endsWith("]"))
        {
            try { return objectMapper.readValue(text, new TypeReference<List<String>>() {}); }
            catch (Exception ignored) { }
        }
        Set<String> result = new LinkedHashSet<>();
        for (String item : text.split("[,，;；|/\\r\\n]+"))
        {
            String cleaned = item.trim();
            if (!cleaned.isEmpty() && cleaned.length() <= 40) result.add(cleaned);
        }
        return new ArrayList<>(result);
    }

    private boolean containsIgnoreCase(List<String> values, String target)
    {
        if (target == null) return false;
        String normalized = target.trim().toLowerCase(Locale.ROOT);
        return values.stream().filter(Objects::nonNull)
                .anyMatch(value -> value.trim().toLowerCase(Locale.ROOT).equals(normalized));
    }

    private Map<String, Object> agent(String key, String name, String role, String description,
                                      List<String> tools, String path, String theme)
    {
        return mapOf("key", key, "name", name, "role", role, "description", description,
                "tools", tools, "path", path, "theme", theme, "status", "available", "estimatedTime", "约 1-2 分钟");
    }

    private Map<String, Object> trace(String tool, String label, String summary)
    {
        return mapOf("tool", tool, "label", label, "status", "completed", "summary", summary);
    }

    private Map<String, Object> mapOf(Object... values)
    {
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i + 1 < values.length; i += 2) map.put(String.valueOf(values[i]), values[i + 1]);
        return map;
    }

    private String value(Object value, String fallback)
    {
        return value == null || String.valueOf(value).isBlank() ? fallback : String.valueOf(value);
    }

    private boolean blank(String value) { return value == null || value.isBlank(); }

    private Long longValue(Object value)
    {
        try { return value == null || String.valueOf(value).isBlank() ? null : Long.valueOf(String.valueOf(value).replace("job-", "")); }
        catch (NumberFormatException e) { return null; }
    }

    private int intValue(Object value, int fallback)
    {
        try { return value == null ? fallback : Integer.parseInt(String.valueOf(value)); }
        catch (NumberFormatException e) { return fallback; }
    }

    private String now() { return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()); }

    private record JobScore(JobPosition job, int score, List<String> matched) {}
}
