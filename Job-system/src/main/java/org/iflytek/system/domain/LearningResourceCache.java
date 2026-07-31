package org.iflytek.system.domain;

import java.util.Date;

/**
 * Cached external learning resource. The keyword is unique so repeated plan
 * generation does not repeatedly call the external provider.
 */
public class LearningResourceCache
{
    private Long id;
    private String keyword;
    private String resourceTitle;
    private String resourceUrl;
    private String resourceCover;
    private String resourceBvid;
    private String resourceAuthor;
    private String resourceSource;
    private Date fetchedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
    public String getResourceTitle() { return resourceTitle; }
    public void setResourceTitle(String resourceTitle) { this.resourceTitle = resourceTitle; }
    public String getResourceUrl() { return resourceUrl; }
    public void setResourceUrl(String resourceUrl) { this.resourceUrl = resourceUrl; }
    public String getResourceCover() { return resourceCover; }
    public void setResourceCover(String resourceCover) { this.resourceCover = resourceCover; }
    public String getResourceBvid() { return resourceBvid; }
    public void setResourceBvid(String resourceBvid) { this.resourceBvid = resourceBvid; }
    public String getResourceAuthor() { return resourceAuthor; }
    public void setResourceAuthor(String resourceAuthor) { this.resourceAuthor = resourceAuthor; }
    public String getResourceSource() { return resourceSource; }
    public void setResourceSource(String resourceSource) { this.resourceSource = resourceSource; }
    public Date getFetchedAt() { return fetchedAt; }
    public void setFetchedAt(Date fetchedAt) { this.fetchedAt = fetchedAt; }
}
