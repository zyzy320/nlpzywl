package org.iflytek.system.service.candidate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.iflytek.system.domain.vo.profilebeta.CandidateProfileBetaModels.TimelineItem;
import org.junit.jupiter.api.Test;

class CandidateProfileBetaTimelineParserExtraTest {
    private final CandidateProfileBetaTimelineParser parser = new CandidateProfileBetaTimelineParser();

    @Test
    void parsesMultipleWorkExperiencesAndCurrentJob() {
        List<TimelineItem> items = parser.parse(
                "2021.03-2023.06 示例科技有限公司·Java开发工程师\n负责后端服务开发\n"
                        + "2023.07-至今 智能平台中心·算法工程师\n负责RAG应用开发", "张三简历");
        assertEquals(2, items.size());
        assertEquals("2021.03", items.get(0).getStartDate());
        assertEquals("2023.06", items.get(0).getEndDate());
        assertEquals("至今", items.get(1).getEndDate());
        assertEquals("示例科技有限公司", items.get(0).getCompany());
        assertEquals("Java开发工程师", items.get(0).getPosition());
        assertEquals("张三简历", items.get(0).getSourceResumeNames().get(0));
        assertTrue(items.get(0).isParsed());
    }

    @Test
    void handlesBlankAndUnstructuredInput() {
        assertTrue(parser.parse(null, "简历.pdf").isEmpty());
        assertTrue(parser.parse("", "简历.pdf").isEmpty());
        List<TimelineItem> items = parser.parse("项目经历：参与岗位匹配系统开发", null);
        assertEquals(1, items.size());
        assertFalse(items.get(0).isParsed());
        assertEquals("未命名简历", items.get(0).getSourceResumeNames().get(0));
    }
}
