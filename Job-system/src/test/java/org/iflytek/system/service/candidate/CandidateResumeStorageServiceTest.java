package org.iflytek.system.service.candidate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import javax.imageio.ImageIO;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.iflytek.common.utils.file.MinioStorageUtils;
import org.iflytek.system.domain.CandidateResume;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class CandidateResumeStorageServiceTest
{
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

    @Test
    void embedsPhotoAndCertificateImagesAndHidesEmptyCertificateSection() throws Exception
    {
        BufferedImage image = new BufferedImage(120, 160, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream imageOut = new ByteArrayOutputStream();
        ImageIO.write(image, "png", imageOut);
        byte[] imageBytes = imageOut.toByteArray();

        CandidateResumeStorageService service = new CandidateResumeStorageService();
        ReflectionTestUtils.setField(service, "minioStorageUtils", new MinioStorageUtils()
        {
            @Override
            public byte[] readObject(String objectName)
            {
                return imageBytes;
            }
        });

        CandidateResume resume = new CandidateResume();
        resume.setRealName("测试用户");
        resume.setTargetPositions("[\"测试岗位\"]");
        resume.setSkills("[]");
        resume.setPhotoObjectKey("candidate/1/photos/photo.png");
        resume.setCertificates("[{\"name\":\"获奖证书.png\",\"objectKey\":\"candidate/1/certificates/cert.png\",\"contentType\":\"image/png\"}]");

        byte[] docx = ReflectionTestUtils.invokeMethod(service, "buildResumeDocx", resume);
        try (XWPFDocument document = new XWPFDocument(new ByteArrayInputStream(docx)))
        {
            long embeddedPictures = document.getParagraphs().stream()
                    .flatMap(paragraph -> paragraph.getRuns().stream())
                    .mapToLong(run -> run.getEmbeddedPictures().size())
                    .sum();
            assertEquals(2, embeddedPictures);
            assertTrue(document.getParagraphs().stream().anyMatch(p -> p.getText().contains("证书/荣誉")));
        }

        resume.setPhotoObjectKey("");
        resume.setCertificates("[]");
        byte[] emptyDocx = ReflectionTestUtils.invokeMethod(service, "buildResumeDocx", resume);
        try (XWPFDocument document = new XWPFDocument(new ByteArrayInputStream(emptyDocx)))
        {
            assertEquals(0, document.getAllPictures().size());
            assertFalse(document.getParagraphs().stream().anyMatch(p -> p.getText().contains("证书/荣誉")));
        }
    }
}
