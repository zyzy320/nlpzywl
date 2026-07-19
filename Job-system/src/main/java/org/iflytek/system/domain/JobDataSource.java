package org.iflytek.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.iflytek.common.annotation.Excel;
import org.iflytek.common.core.domain.BaseEntity;

/**
 * 数据源管理对象 job_data_source
 * 
 * @author ruoyi
 */
public class JobDataSource extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 数据源名称 */
    @Excel(name = "数据源名称")
    private String name;

    /** 数据源类型 */
    @Excel(name = "数据源类型")
    private String type;

    /** 数据源网址 */
    @Excel(name = "数据源网址")
    private String url;

    /** 状态 */
    @Excel(name = "状态")
    private String status;

    /** 最后采集时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "最后采集时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date lastCollectTime;

    /** 今日抓取量 */
    @Excel(name = "今日抓取量")
    private Integer todayCount;

    /** 描述 */
    private String description;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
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