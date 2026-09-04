package org.iflytek.system.service.matching;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import org.iflytek.system.domain.CandidateResume;
import org.iflytek.system.domain.EntJob;
import org.iflytek.system.domain.JobPosition;
import org.iflytek.system.service.enterprise.EnterpriseJobService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * 共享装配器的口径断言：同一岗位在两端视图下必须装配出逐字段相同的输入，
 * 这是"同一简历 + 同一岗位 ⇒ 两端同一个分"的充要前提。
 */
class MatchJobAssemblerTest
{
    private StubEmergingJobClusterMapper clusterMapper;
    private MatchJobAssembler assembler;

    @BeforeEach
    void setUp()
    {
        clusterMapper = new StubEmergingJobClusterMapper();
        SkillNormalizer normalizer = new SkillNormalizer();
        assembler = new MatchJobAssembler(new UnifiedMatchEngine(normalizer), normalizer,
            new JobSkillResolver(clusterMapper), new ObjectMapper());
    }

    @Test
    void enterpriseAndCandidateViewOfSameEntJobProduceIdenticalInput()
    {
        EntJob entJob = publishedEntJob();
        CandidateResume resume = resume();

        MatchInput enterpriseSide = assembler.input(MatchJobSource.ofEntJob(entJob), resume);
        MatchInput candidateSide = assembler.input(
            MatchJobSource.ofJobPosition(candidateViewOf(entJob)), resume);

        assertEquals(snapshot(enterpriseSide), snapshot(candidateSide));
        assertEquals(assembler.match(MatchJobSource.ofEntJob(entJob), resume).getCompositeScore(),
            assembler.match(MatchJobSource.ofJobPosition(candidateViewOf(entJob)), resume)
                .getCompositeScore());
    }

    @Test
    void preferredSkillsNeverSourcedFromRequirementBullets()
    {
        JobPosition cluster = new JobPosition();
        cluster.setId(7L);
        cluster.setTitle("数据分析师");
        cluster.setTags("[\"SQL\",\"Python\"]");
        cluster.setPreferredSkills("[\"Tableau\"]");
        cluster.setRequirements("[\"3年以上经验\",\"良好的沟通能力\"]");

        MatchInput input = assembler.input(MatchJobSource.ofJobPosition(cluster), resume());

        assertEquals(List.of("SQL", "Python"), input.getRequiredSkills());
        assertEquals(List.of("Tableau"), input.getPreferredSkills());
    }

    @Test
    void requiredFallsBackToPreferredThenRequirementBullets()
    {
        JobPosition preferredOnly = new JobPosition();
        preferredOnly.setId(8L);
        preferredOnly.setTitle("后端工程师");
        preferredOnly.setTags("[]");
        preferredOnly.setPreferredSkills("[\"Java\",\"Redis\"]");
        preferredOnly.setRequirements("[\"本科及以上\"]");

        MatchInput fromPreferred = assembler.input(MatchJobSource.ofJobPosition(preferredOnly), resume());
        assertEquals(List.of("Java", "Redis"), fromPreferred.getRequiredSkills());
        assertEquals(List.of(), fromPreferred.getPreferredSkills());

        JobPosition bulletsOnly = new JobPosition();
        bulletsOnly.setId(9L);
        bulletsOnly.setTitle("后端工程师");
        bulletsOnly.setRequirements("[\"精通 Java\",\"3年以上经验\"]");

        MatchInput fromBullets = assembler.input(MatchJobSource.ofJobPosition(bulletsOnly), resume());
        assertEquals(List.of("精通 Java", "3年以上经验"), fromBullets.getRequiredSkills());
    }

    @Test
    void targetPositionSkillsAreMergedForBothViews()
    {
        clusterMapper.namedJobs = List.of(clusterJob("算法工程师", "[\"PyTorch\"]", "[\"LangChain\"]"));
        CandidateResume resume = resume();
        resume.setTargetPositions("[\"算法工程师\"]");
        EntJob entJob = publishedEntJob();

        MatchInput enterpriseSide = assembler.input(MatchJobSource.ofEntJob(entJob), resume);
        MatchInput candidateSide = assembler.input(
            MatchJobSource.ofJobPosition(candidateViewOf(entJob)), resume);

        assertTrue(enterpriseSide.getRequiredSkills().contains("PyTorch"));
        assertTrue(enterpriseSide.getPreferredSkills().contains("LangChain"));
        assertEquals(snapshot(enterpriseSide), snapshot(candidateSide));
    }

    @Test
    void declaredSkillsIncludeResumeTextEvidence()
    {
        List<String> declared = assembler.declaredSkills(resume());

        assertTrue(declared.contains("Java"), "显式技能应保留");
        assertTrue(declared.contains("Kafka"), "项目经历中出现的技能应进入声明集合");
    }

    private EntJob publishedEntJob()
    {
        EntJob job = new EntJob();
        job.setId(21L);
        job.setName("Java后端工程师");
        job.setIntro("负责交易平台后端研发");
        job.setResponsibilities("[\"核心链路研发\",\"性能优化\"]");
        job.setRequirements("[\"本科及以上\",\"5年以上经验\",\"熟悉 Kafka\"]");
        job.setRequiredSkills("[\"Java\",\"Spring Boot\",\"MySQL\"]");
        job.setPreferredSkills("[\"Kubernetes\"]");
        job.setPublishStatus("published");
        return job;
    }

    /** 走真实的求职者端视图映射，避免测试与生产代码各自维护一份字段对应关系。 */
    private JobPosition candidateViewOf(EntJob entJob)
    {
        return ReflectionTestUtils.invokeMethod(new EnterpriseJobService(), "toCandidateJob", entJob);
    }

    /** 聚类行的 preferred_skills 同时投影到 requirements 与 preferred_skills 两列，夹具须与真实映射一致。 */
    private JobPosition clusterJob(String title, String requiredSkills, String preferredSkills)
    {
        JobPosition job = new JobPosition();
        job.setId(101L);
        job.setTitle(title);
        job.setTags(requiredSkills);
        job.setRequirements(preferredSkills);
        job.setPreferredSkills(preferredSkills);
        return job;
    }

    private CandidateResume resume()
    {
        CandidateResume resume = new CandidateResume();
        resume.setId(3L);
        resume.setRealName("张三");
        resume.setSkills("[\"Java\",\"JavaScript\"]");
        resume.setProfessionalSummary("五年后端经验，主导过订单链路重构");
        resume.setProjectExperience("使用 Kafka 与 MySQL 完成订单异步化改造");
        resume.setWorkExperience("某科技公司 · Java开发工程师（2020-至今）");
        resume.setEducation("本科");
        resume.setEducationExperience("[{\"school\":\"某大学\",\"major\":\"软件工程\"}]");
        resume.setWorkYears(new BigDecimal("5"));
        resume.setTargetPositions("[\"Java后端工程师\"]");
        return resume;
    }

    private List<Object> snapshot(MatchInput input)
    {
        return Arrays.asList(input.getJobTitle(), input.getRequiredSkills(), input.getPreferredSkills(),
            input.getJobRequirements(), input.getJobDescription(), input.getDeclaredSkills(),
            input.getProfessionalSummary(), input.getProjectExperience(), input.getWorkExperience(),
            input.getEducation(), input.getWorkYears(), input.getTargetPositions());
    }
}
