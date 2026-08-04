package org.iflytek.system.service.candidate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.iflytek.system.domain.vo.profilebeta.CandidateProfileBetaModels.TimelineItem;
import org.junit.jupiter.api.Test;

class CandidateProfileBetaTimelineParserTest
{
    private final CandidateProfileBetaTimelineParser parser = new CandidateProfileBetaTimelineParser();

    @Test
    void parsesMultipleDatedExperiences()
    {
        String value = "2023.04-至今 星河金融科技有限公司 · 高级后端工程师\n"
            + "负责核心交易平台架构与团队交付。\n"
            + "2020.07-2023.03 云杉企业服务有限公司 · 后端开发工程师\n"
            + "负责订单、计费及权限中心。";

        List<TimelineItem> result = parser.parse(value, "后端开发简历.docx");

        assertEquals(2, result.size());
        assertEquals("2023.04", result.get(0).getStartDate());
        assertEquals("至今", result.get(0).getEndDate());
        assertTrue(result.get(0).getCompany().contains("星河金融科技有限公司"));
        assertEquals("后端开发简历.docx", result.get(0).getSourceResumeNames().get(0));
    }

    @Test
    void preservesUnstructuredExperienceAsFallback()
    {
        List<TimelineItem> result = parser.parse("参与企业管理系统研发与跨部门协作。", "旧版简历.doc");

        assertEquals(1, result.size());
        assertTrue(!result.get(0).isParsed());
        assertEquals("参与企业管理系统研发与跨部门协作。", result.get(0).getPosition());
    }
}
