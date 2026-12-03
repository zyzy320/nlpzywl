package org.iflytek.system.service.enterprise;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * 挑战杯提交材料中的代表性单元测试：覆盖岗位解析的正常、边界和安全行为。
 */
class ChallengeCupUnitTestExamples {
    private final RuleBasedJdParserService parser = new RuleBasedJdParserService();

    @Test
    @SuppressWarnings("unchecked")
    void extractsCoreSkillsFromAiApplicationJob() {
        Map<String, Object> result = parser.parse(
                "岗位职责：开发大模型Agent课程；实现RAG检索和ROS2机器人SLAM导航。"
        );

        List<String> skills = (List<String>) result.get("required_skills");
        assertTrue(skills.containsAll(List.of("LLM", "Agent", "RAG", "ROS", "SLAM")));
    }

    @Test
    @SuppressWarnings("unchecked")
    void keepsMissingLabelsEmptyInsteadOfInventingJobFacts() {
        Map<String, Object> result = parser.parse("负责数据清洗和报表开发。");

        assertEquals(null, result.get("education"));
        assertEquals(null, result.get("location"));
        assertFalse(((List<String>) result.get("responsibilities")).isEmpty());
    }

    @Test
    @SuppressWarnings("unchecked")
    void convertsAnnualSalaryToAnnualUnit() {
        Map<String, Object> result = parser.parse("岗位名称：数据工程师\n薪资：18万-24万/年");

        Map<String, Object> salary = (Map<String, Object>) result.get("salary");
        assertEquals(180000, salary.get("min"));
        assertEquals(240000, salary.get("max"));
        assertEquals("元/年", salary.get("unit"));
    }
}
