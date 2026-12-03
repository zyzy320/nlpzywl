package org.iflytek.system.service.matching;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class SkillNormalizerTest {
    private final SkillNormalizer normalizer = new SkillNormalizer();

    @Test
    void canonicalizesAliasesAndVersions() {
        assertEquals("Spring Boot", normalizer.canonicalName("熟悉 SpringBoot v3.2"));
        assertEquals("Java", normalizer.canonicalName("j2ee"));
        assertTrue(normalizer.sameSkill("Java", "Java 17"));
        assertFalse(normalizer.sameSkill("Java", "JavaScript"));
    }

    @Test
    void normalizesDistinctValuesAndDropsBlankValues() {
        assertEquals(List.of("Java", "Spring Boot", "Redis"),
                normalizer.normalizeDistinct(Arrays.asList("Java", "j2ee", "SpringBoot", "Redis", " ", null)));
        assertTrue(normalizer.normalizeDistinct(null).isEmpty());
    }

    @Test
    void identifiesRelatedSkillsByFamily() {
        assertTrue(normalizer.relatedSkill("Spring", "Spring Cloud"));
        assertTrue(normalizer.relatedSkill("RAG", "Agent"));
        assertFalse(normalizer.relatedSkill("Java", "Python"));
    }

    @Test
    void extractsAndMergesEvidenceWithHighestConfidence() {
        var extracted = normalizer.extractEvidence("使用 Python 和 SpringBoot 完成接口开发", "project", 80);
        assertTrue(extracted.stream().anyMatch(item -> item.skill().equals("Python")));
        assertTrue(extracted.stream().anyMatch(item -> item.skill().equals("Spring Boot")));

        var merged = normalizer.mergeEvidence(
                List.of(new SkillEvidence("Java", "resume", "Java", 70)),
                List.of(new SkillEvidence("Java", "project", "Java项目", 95)));
        assertEquals(1, merged.size());
        assertEquals(95, merged.get(0).confidence());
    }
}
