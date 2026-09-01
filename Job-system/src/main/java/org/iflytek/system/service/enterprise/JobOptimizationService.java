package org.iflytek.system.service.enterprise;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Arrays;
import org.iflytek.common.utils.SecurityUtils;
import org.iflytek.system.domain.EntJob;
import org.iflytek.system.domain.EntJobOptimizeVersion;
import org.iflytek.system.domain.GenerateOptimizedJobRequest;
import org.iflytek.system.domain.SaveOptimizedVersionRequest;
import org.iflytek.system.mapper.EntJobMapper;
import org.iflytek.system.mapper.EntJobOptimizeVersionMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * 企业端-岗位智能优化服务
 * -------------------------------------------------------------
 * generateOptimizedJob：优先调用大模型生成；未配置 Key 或调用失败时，
 * 自动降级为内置规则生成（逻辑与前端原 mock 一致），保证功能永远可用。
 *
 * @author ruoyi
 */
@Service
public class JobOptimizationService
{
    private static final Logger log = LoggerFactory.getLogger(JobOptimizationService.class);

    @Autowired
    private EntJobMapper entJobMapper;

    @Autowired
    private EntJobOptimizeVersionMapper versionMapper;

    @Autowired
    private LlmService llmService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // ==================== 可优化岗位列表 ====================

    /**
     * 查询可优化岗位列表（仅 is_optimized=0 的原岗位，避免对优化产物重复优化）：
     * { id, name, version, intro, responsibilities[], requirements[], requiredSkills[], preferredSkills[] }
     */
    public List<Map<String, Object>> listOptimizableJobs()
    {
        EntJob query = new EntJob();
        query.setIsOptimized(0);
        query.setEnterpriseUserId(SecurityUtils.getUserId());
        List<EntJob> jobs = entJobMapper.selectEntJobList(query);
        List<Map<String, Object>> result = new ArrayList<>();
        for (EntJob j : jobs)
        {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", j.getId());
            item.put("name", j.getName());
            item.put("version", j.getVersion() != null ? j.getVersion() : "-");
            item.put("intro", j.getIntro());
            item.put("publishStatus", j.getPublishStatus());
            item.put("isOptimized", j.getIsOptimized() != null ? j.getIsOptimized() : 0);
            item.put("responsibilities", parseJsonArray(j.getResponsibilities()));
            item.put("requirements", parseJsonArray(j.getRequirements()));
            item.put("requiredSkills", parseJsonArray(j.getRequiredSkills()));
            item.put("preferredSkills", parseJsonArray(j.getPreferredSkills()));
            result.add(item);
        }
        return result;
    }

    // ==================== AI 生成优化内容 ====================

    /**
     * 生成优化后的岗位内容，输出形状与前端 mock 的 generateOptimizedJob() 一致：
     * { name, intro, responsibilities[], requirements[], requiredSkills[], preferredSkills[], sources[], confidence }
     */
    public Map<String, Object> generateOptimizedJob(GenerateOptimizedJobRequest req)
    {
        // 字段级优化：直接走规则，精准不跑偏
        if (req.getFocusField() != null && !req.getFocusField().isBlank())
        {
            return generateByRule(req);
        }
        // 1. 整体优化优先走大模型
        if (llmService.isEnabled())
        {
            try
            {
                return generateByLlm(req);
            }
            catch (Exception e)
            {
                log.warn("大模型生成失败，降级为规则生成：{}", e.getMessage());
            }
        }
        // 2. 兜底：内置规则生成
        return generateByRule(req);
    }

    /** 大模型生成：拼提示词 → 调用 → 抽取 JSON → 校验补全字段 */
    private Map<String, Object> generateByLlm(GenerateOptimizedJobRequest req) throws Exception
    {
        // 通用铁律：保留骨架、保留硬约束、允许精炼删减冗余
        String ironRules = "【优化原则，四条铁律】\n"
                + "1. 岗位职责与岗位介绍：保留全部核心职责方向，不得删除或整体替换为新方向；可合并同类项、精简冗余表述（每条建议 30-50 字），允许删减明显重复或与业务方向无关的细节。\n"
                + "2. 任职要求：经验年限、学历、证书等硬性条件必须保持原值不变；只能追加与业务需求相关的新要求，原必备技能全部保留，不得降级为加分项。\n"
                + "3. 整体输出：优化后篇幅应更精炼或与原岗位相当，不得为凑数堆砌空话；新增内容应明显对应业务需求（不得无中生有）。\n"
                + "4. 新增内容占比：与【业务需求】相关的新增职责、技能不得超过总条数的三分之一，原岗位核心职责必须占主导，不得喧宾夺主。\n";

        String systemPrompt = "你是资深的人力资源与岗位设计专家，熟悉新兴技术岗位的能力模型与招聘市场趋势。"
                + "你的回答必须是严格的 JSON 对象，不要输出任何解释性文字、不要用 markdown 代码块包裹。";

        StringBuilder userPrompt = new StringBuilder();
        if ("existing".equals(req.getMode()) && req.getOriginJob() != null)
        {
            Map<String, Object> o = req.getOriginJob();
            userPrompt.append("请对以下已有岗位做\"增强式优化\"——保留岗位骨架、补强薄弱点、精简冗余表述，并贴合下方的【业务需求】。\n\n");
            userPrompt.append(ironRules);
            userPrompt.append("\n【原岗位信息】\n");
            userPrompt.append("岗位名称：").append(str(o.get("name"))).append("\n");
            userPrompt.append("岗位简介：").append(str(o.get("intro"))).append("\n");
            userPrompt.append("岗位职责：").append(str(o.get("responsibilities"))).append("\n");
            userPrompt.append("任职要求：").append(str(o.get("requirements"))).append("\n");
            userPrompt.append("必备技能：").append(str(o.get("requiredSkills"))).append("\n");
            userPrompt.append("加分技能：").append(str(o.get("preferredSkills"))).append("\n");
        }
        else
        {
            String desc = req.getNewJob() != null ? str(req.getNewJob().get("desc")) : "";
            userPrompt.append("请根据以下【岗位描述】和【业务需求】设计一个新岗位（精简表达，避免套话堆砌）。\n\n");
            userPrompt.append(ironRules.replace("保留全部核心职责方向", "聚焦岗位核心方向")
                    .replace("不得删除或整体替换为新方向", "围绕岗位描述展开")
                    .replace("允许删减明显重复或与业务方向无关的细节", "避免冗余套话"));
            userPrompt.append("\n【岗位描述】").append(desc).append("\n");
        }
        // 迭代优化：传入上一次优化结果
        if (req.getPreviousResult() != null && !req.getPreviousResult().isEmpty())
        {
            Map<String, Object> prev = req.getPreviousResult();
            userPrompt.append("\n【上一次优化结果（请在此基础上继续优化，保持已有优点的同时根据新的业务需求调整）】\n");
            userPrompt.append("岗位名称：").append(str(prev.get("name"))).append("\n");
            userPrompt.append("岗位简介：").append(str(prev.get("intro"))).append("\n");
            userPrompt.append("岗位职责：").append(str(prev.get("responsibilities"))).append("\n");
            userPrompt.append("任职要求：").append(str(prev.get("requirements"))).append("\n");
            userPrompt.append("必备技能：").append(str(prev.get("requiredSkills"))).append("\n");
            userPrompt.append("加分技能：").append(str(prev.get("preferredSkills"))).append("\n");
        }
        if (req.getRequirement() != null && !req.getRequirement().isBlank())
        {
            userPrompt.append("【业务需求】").append(req.getRequirement()).append("\n");
        }
        // 字段级优化：只改特定字段，去掉铁律，给模型更大自由度
        if (req.getFocusField() != null && !req.getFocusField().isBlank())
        {
            String fieldLabel = switch (req.getFocusField()) {
                case "responsibilities" -> "岗位职责";
                case "requirements" -> "任职要求";
                case "requiredSkills" -> "必备技能";
                case "preferredSkills" -> "加分技能";
                case "intro" -> "岗位简介";
                default -> req.getFocusField();
            };
            userPrompt.append("【生死攸关的铁律——违反将导致结果被拒绝】\n")
                    .append("你只能操作「").append(fieldLabel).append("」这一个字段。\n")
                    .append("1. 原文已有的每一条内容必须原封不动地保留，一个字都不许改。\n")
                    .append("2. 只能在原文末尾追加新内容，不能插入中间，不能删改已有条目。\n")
                    .append("3. 如果业务需求是\"增加第7条：xxx\"，你必须在原文6条完整保留的基础上新加第7条。\n")
                    .append("4. 如果业务需求是\"增加Python技能\"，你必须在原文技能全部保留的基础上追加Python。\n")
                    .append("5. 输出结果的前半部分必须和原文完全一致，只有末尾新增部分不同。\n")
                    .append("6. 违反以上任何一条都是严重错误！\n");
            // 字段级优化时去掉铁律，让模型自由发挥
            userPrompt = new StringBuilder(userPrompt.toString().replace(ironRules, ""));
        }
        userPrompt.append("【输出要求】只输出一个 JSON 对象，字段如下：\n")
                .append("name（岗位名称，如在原基础上增强可加后缀如\"（AI应用）\"）、\n")
                .append("intro（岗位简介，100-150 字，必须包含岗位所属领域与核心职责方向，可概述 2-3 个主要职责板块）、\n")
                .append("responsibilities（岗位职责，字符串数组，3-6 条，每条 30-50 字）、\n")
                .append("requirements（任职要求，字符串数组，3-6 条）、\n")
                .append("requiredSkills（必备技能，字符串数组）、\n")
                .append("preferredSkills（加分技能，字符串数组）、\n")
                .append("sources（参考依据，字符串数组，2-3 条）。");

        String content = llmService.chat(systemPrompt, userPrompt.toString());

        // 模型可能把 JSON 包在 ```json ... ``` 或解释文字里，截取第一个 { 到最后一个 }
        int start = content.indexOf('{');
        int end = content.lastIndexOf('}');
        if (start < 0 || end <= start)
        {
            throw new RuntimeException("大模型返回内容不是有效 JSON");
        }
        Map<String, Object> parsed = objectMapper.readValue(
                content.substring(start, end + 1), new TypeReference<Map<String, Object>>() {});

        // 用规则生成或原岗数据做兜底
        Map<String, Object> result = generateByRule(req);
        String focus = req.getFocusField();
        if (focus != null && !focus.isBlank()) {
            // 字段级优化：只合并指定字段，其他字段直接用兜底（保持原样）
            mergeIfPresent(result, parsed, focus);
        } else {
            mergeIfPresent(result, parsed, "name");
            mergeIfPresent(result, parsed, "intro");
            mergeIfPresent(result, parsed, "responsibilities");
            mergeIfPresent(result, parsed, "requirements");
            mergeIfPresent(result, parsed, "requiredSkills");
            mergeIfPresent(result, parsed, "preferredSkills");
            mergeIfPresent(result, parsed, "sources");
        }
        result.put("confidence", 0.9);
        return result;
    }

    /** 规则兜底生成（移植自前端原 mock 逻辑，保证无 Key 时行为与现状一致） */
    @SuppressWarnings("unchecked")
    private Map<String, Object> generateByRule(GenerateOptimizedJobRequest req)
    {
        Map<String, Object> base = defaultResult();
        Map<String, Object> source = req.getPreviousResult() != null ? req.getPreviousResult()
                : (req.getOriginJob() != null ? req.getOriginJob() : defaultResult());
        base.putAll(source);

        // 字段级优化：只改指定字段
        String focus = req.getFocusField();
        String need = req.getRequirement() != null ? req.getRequirement().trim() : "";
        // 清理指令前缀
        need = need.replaceAll("^.*?[：:]", "").trim();
        need = need.replaceAll("(?i)^(增加|新增|添加|追加)(第?\\d+\\s*[条项个]\\s*)?", "").trim();

        // LLM 润色短文本（仅对文本类字段，技能类直接追加）
        if (!need.isEmpty() && !"requiredSkills".equals(focus) && !"preferredSkills".equals(focus))
        {
            try {
                need = enhanceText(need);
            } catch (Exception e) {
                log.warn("文本润色失败，使用原文: {}", e.getMessage());
            }
        }

        if (focus != null && !focus.isBlank())
        {
            switch (focus)
            {
                case "responsibilities":
                case "requirements": {
                    List<String> existing = new ArrayList<>(toStrList(source.get(focus)));
                    if (!need.isEmpty()) {
                        // 按换行、分号、句号拆分为多条
                        for (String line : need.split("[\\n；;。]")) {
                            String s = line.trim();
                            if (!s.isEmpty() && !existing.contains(s)) existing.add(s);
                        }
                    }
                    base.put(focus, existing);
                    break;
                }
                case "requiredSkills":
                case "preferredSkills":
                    base.put(focus, mergeUnique(toStrList(source.get(focus)), parseSkillsFromText(need)));
                    break;
                case "intro": {
                    String cur = str(source.get("intro"));
                    if (!need.isEmpty()) {
                        // 用两个换行分隔，formatIntro 会统一重新编号
                        cur += "\n\n" + need;
                    }
                    base.put("intro", cur);
                    break;
                }
            }
            return base;
        }
        else if ("new".equals(req.getMode()))
        {
            String desc = req.getNewJob() != null ? str(req.getNewJob().get("desc")).trim() : "";
            String rq = req.getRequirement() != null ? req.getRequirement().trim() : "";
            String text = desc + " " + rq;

            String domain = "";
            if (Pattern.compile("大模型|LLM|智能体|知识库|AI|人工智能", Pattern.CASE_INSENSITIVE).matcher(text).find()) domain = "大模型应用";
            else if (Pattern.compile("算法|机器学习|深度学习").matcher(text).find()) domain = "算法";
            else if (Pattern.compile("数据|数仓|治理|数据中台").matcher(text).find()) domain = "数据";
            else if (Pattern.compile("前端|web|页面", Pattern.CASE_INSENSITIVE).matcher(text).find()) domain = "前端";
            else if (Pattern.compile("后端|服务端|微服务|系统集成").matcher(text).find()) domain = "后端";

            String role = "工程师";
            if (Pattern.compile("架构").matcher(text).find()) role = "架构师";
            else if (Pattern.compile("算法|机器学习|深度学习").matcher(text).find()) role = "算法工程师";
            else if (Pattern.compile("产品").matcher(text).find()) role = "产品经理";
            else if (Pattern.compile("运维|部署|SRE", Pattern.CASE_INSENSITIVE).matcher(text).find()) role = "运维工程师";
            else if (Pattern.compile("测试|质量").matcher(text).find()) role = "测试工程师";

            base.put("name", !domain.isEmpty() && !role.startsWith(domain) ? domain + role : role);
            if (!desc.isEmpty())
            {
                base.put("intro", desc + (rq.isEmpty() ? "" : "，" + rq));
            }
            base.put("sources", List.of("岗位描述输入", "AI 行业招聘趋势报告 2026"));
        }
        return base;
    }

    // ==================== 保存优化版本 ====================

    /**
     * 保存优化结果为一个新版本，并把优化后的岗位作为【新行】写入 ent_job：
     * - existing 模式：新增一行 is_optimized=1（原岗位行保留不变，可再次优化）
     * - new 模式（或无原岗位ID）：作为新岗位插入 ent_job
     *
     * 不加 @Transactional：本项目里 Neo4jTransactionManager 抢占了默认事务管理器（异常栈确认），
     * 一旦带上 @Transactional 就去连 Neo4j，本地没装就直接回滚。两次写各自原子，
     * 极端情况下版本表写入成功但岗位表失败，可由运维重跑或根据版本表内容补齐。
     *
     * @return 版本ID（ent_job_optimize_version 主键）
     */
    public Long saveOptimizedVersion(SaveOptimizedVersionRequest req)
    {
        try
        {
            String publishStatus = (req.getPublishStatus() != null && !req.getPublishStatus().isBlank())
                    ? req.getPublishStatus() : "draft";
            Long enterpriseUserId = SecurityUtils.getUserId();
            if (req.getJobId() != null)
            {
                EntJob existingJob = entJobMapper.selectEntJobById(req.getJobId());
                if (existingJob == null || !Objects.equals(existingJob.getEnterpriseUserId(), enterpriseUserId))
                {
                    throw new IllegalArgumentException("岗位不存在或无权优化");
                }
            }
            String username;
            try
            {
                username = SecurityUtils.getUsername();
            }
            catch (Exception e)
            {
                username = "enterprise";
            }

            // 1. 写入优化版本表（历史记录，不删除）
            EntJobOptimizeVersion v = new EntJobOptimizeVersion();
            v.setJobId(req.getJobId());
            v.setJobName(req.getName() != null ? req.getName() : "未命名岗位");
            v.setMode(req.getMode() != null ? req.getMode() : "existing");
            v.setPublishStatus(publishStatus);
            v.setRequirement(req.getRequirement());
            if (req.getOriginJob() != null)
            {
                v.setOriginContent(objectMapper.writeValueAsString(req.getOriginJob()));
            }
            Map<String, Object> content = req.getContent() != null ? req.getContent() : Map.of();
            v.setOptimizedContent(objectMapper.writeValueAsString(content));
            if (content.get("sources") != null)
            {
                v.setSources(objectMapper.writeValueAsString(content.get("sources")));
            }
            v.setEnterpriseUserId(enterpriseUserId);
            v.setCreateBy(username);
            versionMapper.insertEntJobOptimizeVersion(v);

            // 2. 回写企业岗位表
            EntJob job = new EntJob();
            job.setName(v.getJobName());
            job.setIntro(content.get("intro") != null ? String.valueOf(content.get("intro")) : null);
            job.setResponsibilities(writeJsonOrNull(content.get("responsibilities")));
            job.setRequirements(writeJsonOrNull(content.get("requirements")));
            job.setRequiredSkills(writeJsonOrNull(content.get("requiredSkills")));
            job.setPreferredSkills(writeJsonOrNull(content.get("preferredSkills")));
            job.setDepartment(content.get("department") != null ? String.valueOf(content.get("department")) : null);
            job.setCity(content.get("city") != null ? String.valueOf(content.get("city")) : null);
            job.setPublishStatus(publishStatus);
            job.setIsOptimized(1);
            job.setEnterpriseUserId(enterpriseUserId);
            job.setCreateBy(username);
            if (req.getJobId() != null) {
                job.setId(req.getJobId());
                entJobMapper.updateEntJob(job);
            } else {
                entJobMapper.insertEntJob(job);
            }
            return v.getId();
        }
        catch (Exception e)
        {
            log.error("保存优化版本失败", e);
            throw new RuntimeException("保存优化版本失败：" + e.getMessage(), e);
        }
    }

    // ==================== 工具方法 ====================

    /** 默认优化结果（对应前端 mock 的 optimizedJobResult） */
    private Map<String, Object> defaultResult()
    {
        Map<String, Object> base = new LinkedHashMap<>();
        base.put("name", "Java开发工程师（AI增强方向）");
        base.put("intro", "在传统后端开发基础上融合大模型应用能力，负责将知识库与智能体能力集成到企业后端服务中，推动业务系统智能化升级。");
        base.put("responsibilities", List.of(
                "负责后端微服务模块的设计、开发与维护",
                "集成大模型能力，开发知识库问答与智能体后端服务",
                "构建 RAG 检索增强链路并对接向量数据库",
                "编写单元测试与接口文档，保障代码质量与系统稳定性"));
        base.put("requirements", List.of(
                "本科及以上学历，计算机相关专业，3 年以上后端开发经验",
                "熟练掌握 Java 与 Spring Boot，具备微服务开发经验",
                "了解大模型应用与 RAG 检索增强，有相关项目经验优先",
                "具备良好的问题拆解与跨团队协作能力"));
        base.put("requiredSkills", List.of("Java", "Spring Boot", "MySQL", "大模型应用(LLM)", "RAG检索增强"));
        base.put("preferredSkills", List.of("向量数据库", "微服务架构", "Docker", "消息队列"));
        base.put("sources", List.of("原岗位标准", "AI应用工程师标准", "AI 行业招聘趋势报告 2026"));
        base.put("confidence", 0.88);
        return base;
    }

    /** 对象序列化为 JSON 字符串，为 null 或失败时返回 null（供回写 ent_job 使用） */
    private String writeJsonOrNull(Object obj)
    {
        if (obj == null)
        {
            return null;
        }
        try
        {
            return objectMapper.writeValueAsString(obj);
        }
        catch (Exception e)
        {
            return null;
        }
    }

    /** 把数据库里的 JSON 数组字符串解析成 List<String>，容错为空数组 */
    private List<String> parseJsonArray(String json)
    {
        if (json == null || json.isBlank())
        {
            return new ArrayList<>();
        }
        try
        {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {});
        }
        catch (Exception e)
        {
            return new ArrayList<>();
        }
    }

    /** Object 转 List<String>（前端传来的数组反序列化后通常是 ArrayList） */
    private List<String> toStrList(Object obj)
    {
        List<String> list = new ArrayList<>();
        if (obj instanceof List<?> src)
        {
            for (Object item : src)
            {
                if (item != null)
                {
                    list.add(String.valueOf(item));
                }
            }
        }
        return list;
    }

    /** 有序去重合并 */
    private List<String> mergeUnique(List<String> a, List<String> b)
    {
        LinkedHashSet<String> set = new LinkedHashSet<>(a);
        set.addAll(b);
        return new ArrayList<>(set);
    }

    /** parsed 中字段存在且非空时覆盖到 result */
    private void mergeIfPresent(Map<String, Object> result, Map<String, Object> parsed, String key)
    {
        Object val = parsed.get(key);
        if (val != null && !String.valueOf(val).isBlank())
        {
            result.put(key, val);
        }
    }

    /**
     * 用 LLM 将短文本润色为专业描述（仅字段级优化时调用）
     */
    private String enhanceText(String input) {
        if (!llmService.isEnabled() || input.length() > 30) return input;
        String prompt = "请把以下短语扩写为一条专业的岗位描述（20-40字，保留原意，不要加编号）：" + input;
        try {
            String result = llmService.chat("你是一位资深HR，擅长撰写专业的岗位描述。只返回一句话，不要解释。", prompt);
            if (result != null && result.length() > input.length() + 3) return result.trim();
        } catch (Exception e) {
            log.warn("润色失败: {}", e.getMessage());
        }
        return input;
    }

    private List<String> parseSkillsFromText(String text) {
        if (text == null || text.isBlank()) return List.of();
        return Arrays.stream(text.split("[,，;；、\\s]+"))
                .map(String::trim).filter(s -> !s.isEmpty()).toList();
    }

    private String str(Object o)
    {
        return o == null ? "" : String.valueOf(o);
    }
}
