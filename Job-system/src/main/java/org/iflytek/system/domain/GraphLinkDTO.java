package org.iflytek.system.domain;

/**
 * 图谱关系/边DTO
 */
public class GraphLinkDTO
{
    private String source;
    private String target;
    private String type;
    private Double weight;

    public GraphLinkDTO() {}

    public GraphLinkDTO(String source, String target, String type)
    {
        this.source = source;
        this.target = target;
        this.type = type;
    }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getTarget() { return target; }
    public void setTarget(String target) { this.target = target; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public Double getWeight() { return weight; }
    public void setWeight(Double weight) { this.weight = weight; }
}
