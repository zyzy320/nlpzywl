package org.iflytek.system.service.enterprise;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class RuleBasedJdParserServiceTest {
    private final RuleBasedJdParserService parser = new RuleBasedJdParserService();

    @Test
    @SuppressWarnings("unchecked")
    void parsesLabelledJavaJob() {
        String jd = "岗位名称：Java开发工程师\n工作地点：上海浦东新区\n薪资：15K-25K/月\n"
                + "岗位职责：1.负责核心系统开发；2.参与架构设计和性能优化。\n"
                + "任职要求：本科及以上学历，3-5年Java开发经验，熟悉SpringBoot、Spring Cloud、MySQL、Redis和Kafka。\n"
                + "加分项：熟悉Docker和K8s。";
        Map<String, Object> result = parser.parse(jd);
        assertEquals("Java开发工程师", result.get("job_name"));
        assertEquals("本科", result.get("education"));
        assertEquals("上海浦东新区", result.get("location"));
        assertEquals(3, ((Map<String, Object>) result.get("experience")).get("min_years"));
        assertEquals(5, ((Map<String, Object>) result.get("experience")).get("max_years"));
        assertEquals(15000, ((Map<String, Object>) result.get("salary")).get("min"));
        assertEquals(25000, ((Map<String, Object>) result.get("salary")).get("max"));
        List<String> required = (List<String>) result.get("required_skills");
        assertTrue(required.containsAll(List.of("Java", "Spring Boot", "Spring Cloud", "MySQL", "Redis", "Kafka")));
        List<String> preferred = (List<String>) result.get("preferred_skills");
        assertTrue(preferred.containsAll(List.of("Docker", "Kubernetes")));
    }

    @Test
    @SuppressWarnings("unchecked")
    void parsesAiAndRobotAliasesWithoutInventingFields() {
        String jd = "岗位职责：1、开发大模型Agent课程；2、实现RAG检索和ROS2机器人SLAM导航。";
        Map<String, Object> result = parser.parse(jd);
        assertEquals(null, result.get("job_name"));
        assertEquals(null, result.get("education"));
        List<String> skills = (List<String>) result.get("required_skills");
        assertTrue(skills.containsAll(List.of("LLM", "Agent", "RAG", "ROS", "SLAM")));
        assertTrue(((List<String>) result.get("responsibilities")).size() >= 2);
    }

    @Test
    @SuppressWarnings("unchecked")
    void normalizesChineseExperienceAndAnnualSalary() {
        String jd = "招聘职位：算法工程师\n要求硕士学历，至少五年以上机器学习经验。薪资20万-30万/年。";
        Map<String, Object> result = parser.parse(jd);
        assertEquals("硕士", result.get("education"));
        assertEquals(5, ((Map<String, Object>) result.get("experience")).get("min_years"));
        assertEquals(200000, ((Map<String, Object>) result.get("salary")).get("min"));
        assertEquals("元/年", ((Map<String, Object>) result.get("salary")).get("unit"));
    }
}
