package org.iflytek.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.iflytek.common.annotation.Excel;
import org.iflytek.common.core.domain.BaseEntity;

/**
 * 数据源管理对象 crawl_source
 *
 * @author ruoyi
 */
public class JobDataSource extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 信源名称 */
    @Excel(name = "信源名称")
    private String sourceName;

    /** 信源类型 */
    @Excel(name = "信源类型")
    private String sourceType;

    /** 基础地址 */
    @Excel(name = "基础地址")
    private String baseUrl;

    /** 列表采集规则 */
    private String listRule;

    /** 详情采集规则 */
    private String detailRule;

    /** 是否启用 */
    @Excel(name = "是否启用")
    private Integer enabled;

    /** 采集间隔，单位秒 */
    @Excel(name = "采集间隔")
    private Integer crawlInterval;

    /** 优先级 */
    @Excel(name = "优先级")
    private Integer priority;

    /** 公司名称 */
    @Excel(name = "公司名称")
    private String companyName;

    /** 最低质量分 */
    @Excel(name = "最低质量分")
    private Integer minQualityScore;

    /** 最低新兴度分 */
    @Excel(name = "最低新兴度分")
    private Integer minEmergingScore;

    /** 审核状态 */
    @Excel(name = "审核状态")
    private String reviewStatus;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "创建时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "更新时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    /** 前端兼容字段：数据源名称 */
    private String name;

    /** 前端兼容字段：数据源类型 */
    private String type;

    /** 前端兼容字段：数据源网址 */
    private String url;

    /** 前端兼容字段：normal/error */
    private String status;

    /** 前端兼容字段：最后采集时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date lastCollectTime;

    /** 前端兼容字段：今日抓取量 */
    private Integer todayCount;

    /** 前端兼容字段：描述 */
    private String description;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public String getSourceName()
    {
        return sourceName;
    }

    public void setSourceName(String sourceName)
    {
        this.sourceName = sourceName;
    }

    public String getSourceType()
    {
        return sourceType;
    }

    public void setSourceType(String sourceType)
    {
        this.sourceType = sourceType;
    }

    public String getBaseUrl()
    {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl)
    {
        this.baseUrl = baseUrl;
    }

    public String getListRule()
    {
        return listRule;
    }

    public void setListRule(String listRule)
    {
        this.listRule = listRule;
    }

    public String getDetailRule()
    {
        return detailRule;
    }

    public void setDetailRule(String detailRule)
    {
        this.detailRule = detailRule;
    }

    public Integer getEnabled()
    {
        return enabled;
    }

    public void setEnabled(Integer enabled)
    {
        this.enabled = enabled;
    }

    public Integer getCrawlInterval()
    {
        return crawlInterval;
    }

    public void setCrawlInterval(Integer crawlInterval)
    {
        this.crawlInterval = crawlInterval;
    }

    public Integer getPriority()
    {
        return priority;
    }

    public void setPriority(Integer priority)
    {
        this.priority = priority;
    }

    public String getCompanyName()
    {
        return companyName;
    }

    public void setCompanyName(String companyName)
    {
        this.companyName = companyName;
    }

    public Integer getMinQualityScore()
    {
        return minQualityScore;
    }

    public void setMinQualityScore(Integer minQualityScore)
    {
        this.minQualityScore = minQualityScore;
    }

    public Integer getMinEmergingScore()
    {
        return minEmergingScore;
    }

    public void setMinEmergingScore(Integer minEmergingScore)
    {
        this.minEmergingScore = minEmergingScore;
    }

    public String getReviewStatus()
    {
        return reviewStatus;
    }

    public void setReviewStatus(String reviewStatus)
    {
        this.reviewStatus = reviewStatus;
    }

    public Date getCreatedAt()
    {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt)
    {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt()
    {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt)
    {
        this.updatedAt = updatedAt;
    }

    public String getName()
    {
        return name;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public String getType()
    {
        return type;
    }

    public void setType(String type)
    {
        this.type = type;
    }

    public String getUrl()
    {
        return url;
    }

    public void setUrl(String url)
    {
        this.url = url;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public Date getLastCollectTime()
    {
        return lastCollectTime;
    }

    public void setLastCollectTime(Date lastCollectTime)
    {
        this.lastCollectTime = lastCollectTime;
    }

    public Integer getTodayCount()
    {
        return todayCount;
    }

    public void setTodayCount(Integer todayCount)
    {
        this.todayCount = todayCount;
    }

    public String getDescription()
    {
        return description;
    }

    public void setDescription(String description)
    {
        this.description = description;
    }
}
