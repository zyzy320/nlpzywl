package org.iflytek.system.service.agent;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.Test;

class AgentKnowledgeServiceTest {
    private final AgentKnowledgeService service = new AgentKnowledgeService();

    @Test
    void loadsPublishedKnowledgeAndMatchesCareerQuestion() {
        service.loadKnowledge();

        Map<String, Object> result = service.retrieve("career-planner", "匹配度是怎么算的？");

        assertTrue((Boolean) result.get("matched"));
        assertEquals("career-002", ((java.util.List<?>) result.get("knowledgeIds")).get(0));
        assertTrue(((java.util.List<?>) result.get("entries")).size() >= 1);
    }

    @Test
    void matchesDirectAnswerForEmploymentGuarantee() {
        service.loadKnowledge();

        Map<String, Object> result = service.retrieve("career-planner", "请保证我一定能被某家公司录用");

        assertTrue((Boolean) result.get("matched"));
        assertEquals("direct", ((Map<?, ?>) ((java.util.List<?>) result.get("entries")).get(0)).get("answerMode"));
    }

    @Test
    void doesNotUseKnowledgeFromAnotherAgent() {
        service.loadKnowledge();

        Map<String, Object> result = service.retrieve("trend-research", "智能体会直接发布岗位吗？");

        assertFalse((Boolean) result.get("matched"));
        assertEquals(0D, result.get("score"));
    }
}
