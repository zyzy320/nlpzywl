package org.iflytek.system.domain.graph.node;

import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Property;

/**
 * 技能图谱节点
 * 对应 Neo4j 中的 (:Skill) 标签
 *
 * @author ruoyi
 */
@Node("Skill")
public class SkillNode {

    /** 技能名称作为唯一标识 */
    @Id
    private String name;

    /** 技能分类（编程语言/框架/数据库/工具/软技能等） */
    @Property("category")
    private String category;

    /** 技能热度（被岗位引用的次数） */
    @Property("popularity")
    private Long popularity;

    public SkillNode() {
    }

    public SkillNode(String name) {
        this.name = name;
    }

    public SkillNode(String name, String category) {
        this.name = name;
        this.category = category;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Long getPopularity() {
        return popularity;
    }

    public void setPopularity(Long popularity) {
        this.popularity = popularity;
    }
}
