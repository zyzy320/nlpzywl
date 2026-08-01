package org.iflytek.system.service.candidate;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.iflytek.system.domain.CandidateResume;
import org.junit.jupiter.api.Test;

class CandidateResumeStorageServiceTest
{
    @Test
    void preparesDraftWithoutGeneratingAFile()
    {
        CandidateResume resume = new CandidateResume();
        resume.setUserId(1L);
        resume.setRealName("张三");
        resume.setTargetPositions("[\"前端开发工程师\"]");

        new CandidateResumeStorageService().prepareDraftForInsert(resume);

        assertEquals("draft", resume.getResumeType());
        assertEquals("", resume.getResumeFileUrl());
        assertEquals("", resume.getResumeObjectKey());
        assertEquals("[]", resume.getSkills());
        assertEquals("[]", resume.getCertificates());
    }

    @Test
    void movesDetailedEducationAndWorkOutOfSummaryColumns() throws Exception
    {
        CandidateResume resume = new CandidateResume();
        String educationDetail = "北京大学 · 计算机科学与技术 · 本科（2018-2022）\n"
                + "主修课程：数据结构、计算机网络、操作系统、数据库原理";
        String workDetail = "示例科技有限公司 · 前端开发工程师（2022-至今）";
        resume.setUserId(1L);
        resume.setResumeName("测试上传简历.docx");
        resume.setResumeType("uploaded");
        resume.setResumeFileUrl("https://example.com/resume.docx");
        resume.setTargetPositions("[]");
        resume.setSkills("[]");
        resume.setCertificates("[]");
        resume.setEducation(educationDetail);
        resume.setProjectExperience(workDetail);

        new CandidateResumeStorageService().prepareForInsert(resume);

        assertEquals("本科", resume.getEducation());
        assertEquals(educationDetail, resume.getEducationExperience());
        assertEquals(workDetail, resume.getWorkExperience());
    }
}
