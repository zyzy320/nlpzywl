package org.iflytek.system.domain;

import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.iflytek.common.annotation.Excel;
import org.iflytek.common.core.domain.BaseEntity;

public class TrendSignal extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long id;

    @Excel(name = "文章标题")
    private String articleTitle;

    @Excel(name = "行业")
    private String industry;

    @Excel(name = "来源")
    private String source;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "发布时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date publishTime;

    @Excel(name = "新兴关键词")
    private String emergingKeywords;

    @Excel(name = "信号分数")
    private BigDecimal signalScore;

    private String summary;

    private String businessLink;

    private String efficiency;

    private String relatedJobs;

    private String url;

    private String articleContent;

    private String sentiment;

    private Long sourceId;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public String getArticleTitle()
    {
        return articleTitle;
    }

    public void setArticleTitle(String articleTitle)
    {
        this.articleTitle = articleTitle;
    }

    public String getIndustry()
    {
        return industry;
    }

    public void setIndustry(String industry)
    {
        this.industry = industry;
    }

    public String getSource()
    {
        return source;
    }

    public void setSource(String source)
    {
        this.source = source;
    }

    public Date getPublishTime()
    {
        return publishTime;
    }

    public void setPublishTime(Date publishTime)
    {
        this.publishTime = publishTime;
    }

    public String getEmergingKeywords()
    {
        return emergingKeywords;
    }

    public void setEmergingKeywords(String emergingKeywords)
    {
        this.emergingKeywords = emergingKeywords;
    }

    public BigDecimal getSignalScore()
    {
        return signalScore;
    }

    public void setSignalScore(BigDecimal signalScore)
    {
        this.signalScore = signalScore;
    }

    public String getSummary()
    {
        return summary;
    }

    public void setSummary(String summary)
    {
        this.summary = summary;
    }

    public String getBusinessLink()
    {
        return businessLink;
    }

    public void setBusinessLink(String businessLink)
    {
        this.businessLink = businessLink;
    }

    public String getEfficiency()
    {
        return efficiency;
    }

    public void setEfficiency(String efficiency)
    {
        this.efficiency = efficiency;
    }

    public String getRelatedJobs()
    {
        return relatedJobs;
    }

    public void setRelatedJobs(String relatedJobs)
    {
        this.relatedJobs = relatedJobs;
    }

    public String getUrl()
    {
        return url;
    }

    public void setUrl(String url)
    {
        this.url = url;
    }

    public String getArticleContent()
    {
        return articleContent;
    }

    public void setArticleContent(String articleContent)
    {
        this.articleContent = articleContent;
    }

    public String getSentiment()
    {
        return sentiment;
    }

    public void setSentiment(String sentiment)
    {
        this.sentiment = sentiment;
    }

    public Long getSourceId()
    {
        return sourceId;
    }

    public void setSourceId(Long sourceId)
    {
        this.sourceId = sourceId;
    }
}