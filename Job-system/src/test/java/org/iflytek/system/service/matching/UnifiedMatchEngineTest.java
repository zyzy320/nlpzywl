package org.iflytek.system.service.matching;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UnifiedMatchEngineTest
{
    private UnifiedMatchEngine engine;

    @BeforeEach
    void setUp()
    {
        engine = new UnifiedMatchEngine(new SkillNormalizer());
    }

    @Test
    void normalizesAliasesWithoutConfusingJavaAndJavaScript()
    {
        MatchInput input = baseInput();
        input.setRequiredSkills(List.of("Java", "Spring Boot", "Redis"));
        input.setDeclaredSkills(List.of("JavaScript", "熟练掌握 SpringBoot"));

        MatchResult result = engine.match(input);

        assertEquals(List.of("Spring Boot"), result.getMatchedSkills());
        assertTrue(result.getMissingSkills().contains("Redis"));
        assertFalse(result.getMatchedSkills().contains("Java"));
        assertTrue(result.getPartialMatchedSkills().contains("Java"));
    }

    @Test
    void matchesActionPrefixedResumeSkillsWithBareJobSkills()
    {
        MatchInput input = baseInput();
        input.setRequiredSkills(List.of("Java", "Redis", "Docker"));
        input.setDeclaredSkills(List.of("熟练掌握Java", "使用Redis", "了解Docker"));

        MatchResult result = engine.match(input);

        assertEquals(List.of("Java", "Redis", "Docker"), result.getMatchedSkills());
        assertTrue(result.getMissingSkills().isEmpty());
    }

    @Test
    void ignoresCommonSkillVersionSuffixes()
    {
        MatchInput input = baseInput();
        input.setRequiredSkills(List.of("Python", "PyTorch", "C++"));
        input.setDeclaredSkills(List.of("Python 3.10", "PyTorch v2.1", "C++17"));

        MatchResult result = engine.match(input);

        assertEquals(List.of("Python", "PyTorch", "C++"), result.getMatchedSkills());
        assertTrue(result.getMissingSkills().isEmpty());
    }

    @Test
    void extractsProjectEvidenceAndSeparatesPartialAndMissingSkills()
    {
        MatchInput input = baseInput();
        input.setRequiredSkills(List.of("Spring Boot", "Redis", "Kubernetes"));
        input.setDeclaredSkills(List.of("Spring"));
        input.setProjectExperience("使用 Redis 构建缓存，并通过 Docker 完成服务部署");

        MatchResult result = engine.match(input);

        assertEquals(List.of("Redis"), result.getMatchedSkills());
        assertEquals(List.of("Spring Boot", "Kubernetes"), result.getPartialMatchedSkills());
        assertTrue(result.getMissingSkills().isEmpty());
        assertTrue(result.getSkillEvidence().stream().anyMatch(item ->
            item.skill().equals("Redis") && item.source().equals("project")));
    }

    @Test
    void excludesUnavailableDimensionsAndUsesExplicitWeights()
    {
        MatchInput input = baseInput();
        input.setRequiredSkills(List.of("Java", "Redis"));
        input.setDeclaredSkills(List.of("Java"));
        input.setWorkYears(null);
        input.setEducation("");
        input.setJobRequirements("");

        MatchResult result = engine.match(input);

        assertFalse(result.getDimensionScores().stream().anyMatch(item ->
            item.get("name").equals("工作经验") || item.get("name").equals("学历要求")));
        assertEquals(50, result.getSkillCoverage());
        assertTrue(result.getCompositeScore() >= 0 && result.getCompositeScore() <= 100);
    }

    @Test
    void recognizesJobSpecificSkillEvidenceOutsideBuiltInDictionary()
    {
        MatchInput input = baseInput();
        input.setRequiredSkills(List.of("OpenTelemetry"));
        input.setProjectExperience("通过 OpenTelemetry 建设链路追踪和可观测性平台");

        MatchResult result = engine.match(input);

        assertEquals(List.of("OpenTelemetry"), result.getMatchedSkills());
        assertTrue(result.getSkillEvidence().stream().anyMatch(item ->
            item.skill().equals("OpenTelemetry") && item.source().equals("project")));
    }

    private MatchInput baseInput()
    {
        MatchInput input = new MatchInput();
        input.setJobTitle("Java后端工程师");
        input.setJobRequirements("本科及以上，3年以上工作经验");
        input.setEducation("本科");
        input.setWorkYears(BigDecimal.valueOf(4));
        input.setTargetPositions(List.of("Java后端工程师"));
        return input;
    }
}
