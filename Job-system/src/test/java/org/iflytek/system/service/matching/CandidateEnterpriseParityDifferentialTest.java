package org.iflytek.system.service.matching;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.iflytek.system.domain.CandidateResume;
import org.iflytek.system.domain.JobPosition;
import org.iflytek.system.service.candidate.CandidateMatchService;
import org.iflytek.system.service.enterprise.TalentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * 两端差分验收：同一份岗位与简历，求职者端与企业管理端必须给出同一个合成分与逐项相同的维度分。
 *
 * <p>两端的服务入口都只依赖 {@link MatchJobAssembler}。这条差分把"口径不重复实现"钉在测试里：
 * 任何一端再私自拼 MatchInput 或改维度命名，这里立刻红。</p>
 */
class CandidateEnterpriseParityDifferentialTest
{
    private CandidateMatchService candidateSide;
    private TalentService enterpriseSide;

    @BeforeEach
    void setUp()
    {
        StubEmergingJobClusterMapper clusterMapper = new StubEmergingJobClusterMapper();
        clusterMapper.namedJobs = List.of(
            cluster(500L, "算法工程师", "[\"PyTorch\"]", "[\"LangChain\"]"));
        SkillNormalizer normalizer = new SkillNormalizer();
        MatchJobAssembler assembler = new MatchJobAssembler(new UnifiedMatchEngine(normalizer), normalizer,
            new JobSkillResolver(clusterMapper), new ObjectMapper());
        candidateSide = new CandidateMatchService();
        ReflectionTestUtils.setField(candidateSide, "matchJobAssembler", assembler);
        enterpriseSide = new TalentService();
        ReflectionTestUtils.setField(enterpriseSide, "matchJobAssembler", assembler);
    }

    static List<Arguments> corpus()
    {
        List<Arguments> cases = new ArrayList<>();
        cases.add(Arguments.of("必备技能全空，只剩任职要求条目",
            cluster(1L, "Java后端工程师", "[]", "[]"),
            resume("[\"Java\"]", "订单系统重构", "[\"Java后端工程师\"]")));
        cases.add(Arguments.of("必备技能与优先技能都齐备",
            cluster(2L, "Java后端工程师", "[\"Java\",\"Spring Boot\",\"MySQL\"]", "[\"Kubernetes\"]"),
            resume("[\"Java\",\"MySQL\"]", "使用 Spring Boot 与 MySQL 完成订单异步化", "[]")));
        cases.add(Arguments.of("必备为空但优先技能非空",
            cluster(3L, "数据分析师", "[]", "[\"SQL\",\"Python\",\"Tableau\"]"),
            resume("[\"Python\"]", "用 SQL 做用户留存分析", "[]")));
        cases.add(Arguments.of("学历只写在任职要求条目里",
            cluster(4L, "测试工程师", "[\"Selenium\"]", "[]"),
            resume("[\"Selenium\"]", "", "[]")));
        cases.add(Arguments.of("技能只出现在教育经历的课程描述",
            cluster(5L, "大数据开发工程师", "[\"Hadoop\",\"Spark\",\"Flink\"]", "[]"),
            resume("[]", "", "[]", "[{\"school\":\"某大学\",\"major\":\"数据科学\","
                + "\"courses\":[\"Hadoop 原理\",\"Spark 计算框架\"]}]")));
        cases.add(Arguments.of("简历没有任何项目经历",
            cluster(6L, "运维工程师", "[\"Linux\",\"Docker\",\"Kubernetes\"]", "[\"Prometheus\"]"),
            resume("[\"Linux\",\"Docker\"]", "", "[]")));
        cases.add(Arguments.of("简历技能用中文别名表述",
            cluster(7L, "中间件研发", "[\"Kafka\",\"RocketMQ\",\"Zookeeper\"]", "[]"),
            resume("[\"消息队列\",\"ZK\"]", "参与 Kafka Broker 稳定性治理", "[]")));
        cases.add(Arguments.of("岗位与简历完全不相关",
            cluster(8L, "临床协调员", "[\"GCP\",\"受试者招募\"]", "[]"),
            resume("[\"Java\",\"Redis\"]", "交易平台后端重构", "[]")));
        cases.add(Arguments.of("目标岗位命中的技能并入两端输入",
            cluster(9L, "Java后端工程师", "[\"Java\"]", "[]"),
            resume("[\"JavaScript\"]", "后台管理系统开发", "[\"算法工程师\"]")));
        return cases;
    }

    @ParameterizedTest
    @MethodSource("corpus")
    void bothEndsAgreeOnScoreAndDimensions(String label, JobPosition job, CandidateResume resume)
    {
        Map<String, Object> candidate = candidateSide.evaluateTransient(job, resume);
        Map<String, Object> enterprise = enterpriseMatch(job, resume);

        assertEquals(enterprise.get("matchScore"), candidate.get("compositeScore"), label + " 合成分");
        assertEquals(candidate.get("dimensionScores"), enterprise.get("dimensionScores"), label + " 维度分");
        assertEquals(candidate.get("matchedSkills"), enterprise.get("fullMatch"), label + " 命中技能");
        assertEquals(candidate.get("missingSkills"), enterprise.get("missingSkills"), label + " 缺口技能");
        assertEquals(candidate.get("algorithmVersion"), enterprise.get("algorithmVersion"), label + " 算法版本");
    }

    @Test
    void dimensionNamesAreTheSharedFiveOnBothEnds()
    {
        JobPosition job = cluster(10L, "Java后端工程师", "[\"Java\",\"Redis\"]", "[\"Kafka\"]");
        // 学历要求与工作经验按岗位需求文本门控，需求里没有年限/学历条目时引擎会剔除该维度。
        job.setRequirements("[\"本科及以上学历\",\"5年以上后端开发经验\",\"独立完成核心模块设计与落地\"]");
        CandidateResume resume = resume("[\"Java\"]", "订单服务缓存改造", "[]");

        List<String> candidateNames = names(candidateSide.evaluateTransient(job, resume).get("dimensionScores"));
        List<String> enterpriseNames = names(enterpriseMatch(job, resume).get("dimensionScores"));

        assertEquals(candidateNames, enterpriseNames);
        assertEquals(List.of("必备技能", "项目经验", "工作经验", "学历要求", "岗位方向"), enterpriseNames);
    }

    private Map<String, Object> enterpriseMatch(JobPosition job, CandidateResume resume)
    {
        return ReflectionTestUtils.invokeMethod(enterpriseSide,
            "evaluateMatch", MatchJobSource.ofJobPosition(job), resume);
    }

    private List<String> names(Object rawDimensions)
    {
        List<String> names = new ArrayList<>();
        for (Map<String, Object> item : (List<Map<String, Object>>) rawDimensions)
        {
            names.add(String.valueOf(item.get("name")));
        }
        return names;
    }

    private static JobPosition cluster(Long id, String title, String required, String preferred)
    {
        JobPosition job = new JobPosition();
        job.setId(id);
        job.setTitle(title);
        job.setTags(required);
        job.setPreferredSkills(preferred);
        // 真实聚类行把 preferred_skills 同时投影到 requirements 与 preferred_skills 两列。
        job.setRequirements(preferred);
        job.setIntroduction("负责核心链路研发与性能优化");
        return job;
    }

    private static CandidateResume resume(String skills, String project, String targets)
    {
        return resume(skills, project, targets, "[{\"school\":\"某大学\",\"major\":\"软件工程\"}]");
    }

    private static CandidateResume resume(String skills, String project, String targets, String educationExperience)
    {
        CandidateResume resume = new CandidateResume();
        resume.setId(3L);
        resume.setUserId(9L);
        resume.setRealName("张三");
        resume.setEducation("本科");
        resume.setWorkYears(new BigDecimal("4"));
        resume.setSkills(skills);
        resume.setTargetPositions(targets);
        resume.setProfessionalSummary("四年研发经验，具备本科及以上学历要求的背景");
        resume.setProjectExperience(project);
        resume.setWorkExperience("某科技公司 · Java开发工程师（2020-07 至今）");
        resume.setEducationExperience(educationExperience);
        return resume;
    }
}
