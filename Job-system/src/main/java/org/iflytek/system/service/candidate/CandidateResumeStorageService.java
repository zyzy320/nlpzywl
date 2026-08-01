package org.iflytek.system.service.candidate;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Collections;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.iflytek.common.utils.StringUtils;
import org.iflytek.common.utils.file.MinioStorageUtils;
import org.iflytek.common.utils.file.MinioStorageUtils.MinioObject;
import org.iflytek.system.domain.CandidateResume;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * 求职者简历文件、照片对象存储服务。
 */
@Service
public class CandidateResumeStorageService
{
    private static final DateTimeFormatter VERSION_TIME = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final Pattern EDUCATION_LEVEL = Pattern.compile("博士研究生|博士|硕士研究生|硕士|本科|大专|专科|高中|中专");

    @Autowired
    private MinioStorageUtils minioStorageUtils;

    public MinioObject uploadResumeFile(Long userId, MultipartFile file) throws Exception
    {
        return minioStorageUtils.upload(file, "candidate/" + userId + "/resumes/uploaded");
    }

    public MinioObject uploadPhoto(Long userId, MultipartFile file) throws Exception
    {
        return minioStorageUtils.upload(file, "candidate/" + userId + "/photos");
    }

    public String previewUrl(String objectName) throws Exception
    {
        return minioStorageUtils.presignedGetUrl(objectName);
    }

    public void deleteResumeFile(String objectName)
    {
        if (StringUtils.isEmpty(objectName)) return;
        try
        {
            minioStorageUtils.delete(objectName);
        }
        catch (Exception ignored)
        {
            // 文件清理失败不影响数据库主流程，后续可通过对象存储生命周期策略兜底。
        }
    }

    public CandidateResume attachPreviewUrls(CandidateResume resume)
    {
        if (resume == null)
        {
            return null;
        }
        try
        {
            if (StringUtils.isNotEmpty(resume.getResumeObjectKey()))
            {
                resume.setResumeFileUrl(minioStorageUtils.presignedGetUrl(resume.getResumeObjectKey()));
            }
            if (StringUtils.isNotEmpty(resume.getPhotoObjectKey()))
            {
                resume.setPhotoUrl(minioStorageUtils.presignedGetUrl(resume.getPhotoObjectKey()));
            }
        }
        catch (Exception ignored)
        {
            // 保留数据库中的原始 URL，避免列表接口因为临时链接生成失败而整体不可用。
        }
        return resume;
    }

    public List<CandidateResume> attachPreviewUrls(List<CandidateResume> resumes)
    {
        if (resumes == null)
        {
            return Collections.emptyList();
        }
        resumes.forEach(this::attachPreviewUrls);
        return resumes;
    }

    public void prepareForInsert(CandidateResume resume) throws Exception
    {
        normalizeStructuredFields(resume);
        if (StringUtils.isEmpty(resume.getTargetPositions()))
        {
            resume.setTargetPositions("[]");
        }
        if (StringUtils.isEmpty(resume.getSkills()))
        {
            resume.setSkills("[]");
        }
        if (StringUtils.isEmpty(resume.getCertificates()))
        {
            resume.setCertificates("[]");
        }
        if (StringUtils.isEmpty(resume.getResumeType()))
        {
            resume.setResumeType(StringUtils.isNotEmpty(resume.getResumeFileUrl()) ? "uploaded" : "generated");
        }
        if (StringUtils.isEmpty(resume.getResumeName()))
        {
            String target = firstText(resume.getTargetPositions(), "求职简历");
            String name = StringUtils.isNotEmpty(resume.getRealName()) ? resume.getRealName() : "个人";
            resume.setResumeName(target + "_" + name + "_智能生成简历.docx");
        }
        resume.setResumeName(withVersionSuffix(resume.getResumeName()));

        if (StringUtils.isEmpty(resume.getResumeFileUrl()))
        {
            MinioObject generated = generateResumeFile(resume);
            resume.setResumeType("generated");
            resume.setResumeFileUrl(generated.getUrl());
            resume.setResumeObjectKey(generated.getObjectName());
            resume.setOriginalFileName(generated.getOriginalName());
        }
    }

    public void prepareDraftForInsert(CandidateResume resume)
    {
        normalizeStructuredFields(resume);
        resume.setResumeType("draft");
        if (StringUtils.isEmpty(resume.getResumeName()))
        {
            String target = firstText(resume.getTargetPositions(), "求职简历");
            String name = StringUtils.isNotEmpty(resume.getRealName()) ? resume.getRealName() : "个人";
            resume.setResumeName(target + "_" + name + "_简历草稿.txt");
        }
        resume.setResumeName(withVersionSuffix(resume.getResumeName()));
        resume.setResumeFileUrl("");
        resume.setResumeObjectKey("");
        resume.setOriginalFileName("");
    }

    private MinioObject generateResumeFile(CandidateResume resume) throws Exception
    {
        String fileName = normalizeDocxName(resume.getResumeName());
        byte[] bytes = buildResumeDocx(resume);
        return minioStorageUtils.upload(
                bytes,
                "candidate/" + resume.getUserId() + "/resumes/generated",
                fileName,
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document");
    }

    private byte[] buildResumeDocx(CandidateResume resume) throws Exception
    {
        try (XWPFDocument document = new XWPFDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream())
        {
            XWPFParagraph title = document.createParagraph();
            title.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun titleRun = title.createRun();
            titleRun.setText(StringUtils.isNotEmpty(resume.getRealName()) ? resume.getRealName() + " 的个人简历" : "个人简历");
            titleRun.setBold(true);
            titleRun.setFontSize(18);
            titleRun.setFontFamily("Microsoft YaHei");

            addLine(document, "求职意向：" + firstText(resume.getTargetPositions(), "待完善"));
            addLine(document, "联系电话：" + defaultText(resume.getPhone()));
            addLine(document, "电子邮箱：" + defaultText(resume.getEmail()));
            addLine(document, "所在城市：" + defaultText(resume.getCity()));
            addLine(document, "最高学历：" + defaultText(resume.getEducation()));
            addLine(document, "工作/项目年限：" + workYearsText(resume.getWorkYears()));

            addSection(document, "个人简介", resume.getProfessionalSummary());
            addSection(document, "教育背景", resume.getEducationExperience());
            addSection(document, "专业技能", joinJsonLike(resume.getSkills()));
            addSection(document, "工作经历", resume.getWorkExperience());
            if (StringUtils.isNotEmpty(resume.getProjectExperience())
                    && !resume.getProjectExperience().equals(resume.getWorkExperience()))
            {
                addSection(document, "项目经历", resume.getProjectExperience());
            }
            addSection(document, "证书/荣誉", joinJsonLike(resume.getCertificates()));

            document.write(out);
            return out.toByteArray();
        }
    }

    private void addSection(XWPFDocument document, String heading, String content)
    {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setSpacingBefore(180);
        XWPFRun run = paragraph.createRun();
        run.setText(heading);
        run.setBold(true);
        run.setFontSize(13);
        run.setFontFamily("Microsoft YaHei");

        String text = StringUtils.isNotEmpty(content) ? content : "待完善";
        for (String line : text.split("\\r?\\n"))
        {
            addLine(document, line);
        }
    }

    private void addLine(XWPFDocument document, String text)
    {
        XWPFParagraph paragraph = document.createParagraph();
        XWPFRun run = paragraph.createRun();
        run.setText(text);
        run.setFontSize(11);
        run.setFontFamily("Microsoft YaHei");
    }

    private String normalizeDocxName(String fileName)
    {
        String name = StringUtils.isNotEmpty(fileName) ? fileName.trim() : "智能生成简历.docx";
        return name.replaceAll("\\.(pdf|txt|doc)$", "") + (name.toLowerCase().endsWith(".docx") ? "" : ".docx");
    }

    public void normalizeStructuredFields(CandidateResume resume)
    {
        if (StringUtils.isEmpty(resume.getTargetPositions())) resume.setTargetPositions("[]");
        if (StringUtils.isEmpty(resume.getSkills())) resume.setSkills("[]");
        if (StringUtils.isEmpty(resume.getCertificates())) resume.setCertificates("[]");

        String education = resume.getEducation();
        String educationExperience = resume.getEducationExperience();
        boolean detailedEducationInSummaryField = StringUtils.isNotEmpty(education)
                && (education.length() > 20
                || education.contains("\n")
                || education.matches(".*(?:大学|学院|专业|\\d{4}\\s*[-—至到]\\s*\\d{4}).*"));

        if (StringUtils.isEmpty(educationExperience) && detailedEducationInSummaryField)
        {
            resume.setEducationExperience(education);
            educationExperience = education;
        }
        if (StringUtils.isEmpty(education) || detailedEducationInSummaryField || education.length() > 50)
        {
            resume.setEducation(extractEducationLevel(
                    StringUtils.isNotEmpty(educationExperience) ? educationExperience : education));
        }

        if (StringUtils.isEmpty(resume.getWorkExperience())
                && StringUtils.isNotEmpty(resume.getProjectExperience()))
        {
            resume.setWorkExperience(resume.getProjectExperience());
        }
    }

    private String extractEducationLevel(String value)
    {
        if (StringUtils.isEmpty(value)) return "";
        Matcher matcher = EDUCATION_LEVEL.matcher(value);
        return matcher.find() ? matcher.group() : "";
    }

    private String withVersionSuffix(String fileName)
    {
        String name = StringUtils.isNotEmpty(fileName) ? fileName.trim() : "简历.docx";
        int dot = name.lastIndexOf('.');
        String base = dot > 0 ? name.substring(0, dot) : name;
        String ext = dot > 0 ? name.substring(dot) : ".docx";
        if (base.matches(".*_\\d{14}$"))
        {
            return base + ext;
        }
        return base + "_" + VERSION_TIME.format(LocalDateTime.now()) + ext;
    }

    private String firstText(String jsonLike, String fallback)
    {
        List<String> items = parseJsonLike(jsonLike);
        return items.isEmpty() ? fallback : items.get(0);
    }

    private String joinJsonLike(String jsonLike)
    {
        List<String> items = parseJsonLike(jsonLike);
        if (items.isEmpty()) return "";
        return items.stream().map(item -> "• " + item).collect(Collectors.joining("\n"));
    }

    private List<String> parseJsonLike(String value)
    {
        if (StringUtils.isEmpty(value)) return List.of();
        String cleaned = value
                .replaceAll("^\\s*\\[|]\\s*$", "")
                .replace("\"", "")
                .replace("'", "");
        return Arrays.stream(cleaned.split("[,，、;；\\n]+"))
                .map(String::trim)
                .filter(StringUtils::isNotEmpty)
                .collect(Collectors.toList());
    }

    private String defaultText(String value)
    {
        return StringUtils.isNotEmpty(value) ? value : "待完善";
    }

    private String workYearsText(BigDecimal value)
    {
        return value != null ? value.stripTrailingZeros().toPlainString() + " 年" : "待完善";
    }
}
