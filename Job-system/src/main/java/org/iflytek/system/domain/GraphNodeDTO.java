package org.iflytek.system.domain;

import java.util.Map;

/**
 * 图谱节点DTO
 */
public class GraphNodeDTO
{
    private String id;
    private String name;
    private String category;
    private String description;
    private Integer symbolSize;
    private Map<String, Object> properties;

    public GraphNodeDTO() {}

    public GraphNodeDTO(String id, String name, String category)
    {
        this.id = id;
        this.name = name;
        this.category = category;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getSymbolSize() { return symbolSize; }
    public void setSymbolSize(Integer symbolSize) { this.symbolSize = symbolSize; }
    public Map<String, Object> getProperties() { return properties; }
    public void setProperties(Map<String, Object> properties) { this.properties = properties; }
}
