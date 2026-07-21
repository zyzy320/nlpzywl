package org.iflytek.system.domain;

/**
 * 图谱分类DTO
 */
public class GraphCategoryDTO
{
    private String name;
    private String itemStyleColor;

    public GraphCategoryDTO() {}

    public GraphCategoryDTO(String name, String itemStyleColor)
    {
        this.name = name;
        this.itemStyleColor = itemStyleColor;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getItemStyleColor() { return itemStyleColor; }
    public void setItemStyleColor(String itemStyleColor) { this.itemStyleColor = itemStyleColor; }
}
