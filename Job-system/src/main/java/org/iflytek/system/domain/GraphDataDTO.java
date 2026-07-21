package org.iflytek.system.domain;

import java.util.List;

/**
 * 完整图谱数据DTO（含节点、关系、分类）
 */
public class GraphDataDTO
{
    private List<GraphNodeDTO> nodes;
    private List<GraphLinkDTO> links;
    private List<GraphCategoryDTO> categories;

    public List<GraphNodeDTO> getNodes() { return nodes; }
    public void setNodes(List<GraphNodeDTO> nodes) { this.nodes = nodes; }
    public List<GraphLinkDTO> getLinks() { return links; }
    public void setLinks(List<GraphLinkDTO> links) { this.links = links; }
    public List<GraphCategoryDTO> getCategories() { return categories; }
    public void setCategories(List<GraphCategoryDTO> categories) { this.categories = categories; }
}
