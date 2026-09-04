package org.iflytek.system.service.matching;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class MatchKeysTest
{
    @Test
    void titleStripsPunctuationAndCase()
    {
        assertEquals("java工程师", MatchKeys.title("Java 工程师"));
        assertEquals("java工程师", MatchKeys.title("java-工程师/"));
        assertEquals("ai应用工程师", MatchKeys.title("AI（应用）工程师"));
    }

    @Test
    void titleCoreAlsoStripsSeniorityWords()
    {
        assertEquals("java工程师", MatchKeys.titleCore("高级 Java-工程师 "));
        assertEquals("java工程师", MatchKeys.titleCore("Java 工程师"));
        assertEquals("架构师", MatchKeys.titleCore("技术专家架构师"));
    }

    @Test
    void keysAreDeterministicAndIdempotent()
    {
        String raw = "资深 大数据 开发（专家）工程师";
        assertEquals(MatchKeys.titleCore(raw), MatchKeys.titleCore(MatchKeys.titleCore(raw)));
        assertEquals(MatchKeys.text(raw), MatchKeys.text(MatchKeys.text(raw)));
    }

    @Test
    void nullAndBlankBecomeEmptyKeys()
    {
        assertEquals("", MatchKeys.title(null));
        assertEquals("", MatchKeys.titleCore("   "));
        assertEquals("", MatchKeys.text(null));
    }

    @Test
    void textKeepsTheEngineNormalizationRule()
    {
        assertEquals("springboot", MatchKeys.text("Spring Boot"));
        assertEquals("c++", MatchKeys.text("C++"));
    }
}
