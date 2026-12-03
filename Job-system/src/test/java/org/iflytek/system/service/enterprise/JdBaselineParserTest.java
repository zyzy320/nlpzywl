package org.iflytek.system.service.enterprise;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class JdBaselineParserTest {
    private final JdBaselineParser parser = new JdBaselineParser();

    @Test
    @SuppressWarnings("unchecked")
    void parsesTitleEducationLocationExperienceAndSkills() {
        Map<String, Object> result = parser.parse(
                "岗位名称：Java开发工程师\n工作地点：合肥\n任职要求：本科，3-5年经验，熟悉Java、Spring Boot、MySQL。\n"
                        + "1.负责后端服务开发\n2.参与接口优化");
        assertEquals("Java开发工程师", result.get("job_name"));
        assertEquals("本科", result.get("education"));
        assertEquals("合肥", result.get("location"));
        Map<String, Object> experience = (Map<String, Object>) result.get("experience");
        assertEquals(3, experience.get("min_years"));
        assertEquals(5, experience.get("max_years"));
        assertTrue(((List<String>) result.get("required_skills")).containsAll(List.of("Java", "Spring Boot", "MySQL")));
        assertEquals(2, ((List<String>) result.get("responsibilities")).size());
    }

    @Test
    @SuppressWarnings("unchecked")
    void handlesNullAndMissingOptionalFields() {
        Map<String, Object> result = parser.parse(null);
        assertEquals(null, result.get("job_name"));
        assertEquals(null, result.get("education"));
        assertTrue(((List<String>) result.get("required_skills")).isEmpty());
        Map<String, Object> salary = (Map<String, Object>) result.get("salary");
        assertEquals(null, salary.get("min"));
        assertEquals(null, salary.get("max"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void extractsAnnualExperienceAndTechnicalSkills() {
        Map<String, Object> result = parser.parse("算法工程师\n硕士学历，至少5年以上经验。熟悉Python、PyTorch、机器学习和Docker。");
        assertEquals("硕士", result.get("education"));
        assertEquals(5, ((Map<String, Object>) result.get("experience")).get("min_years"));
        assertTrue(((List<String>) result.get("required_skills")).containsAll(List.of("Python", "PyTorch", "机器学习", "Docker")));
    }
}
