package org.iflytek.system.domain.graph.node;

import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Property;

/**
 * 专业图谱节点
 * 对应 Neo4j 中的 (:Major) 标签
 *
 * @author ruoyi
 */
@Node("Major")
public class MajorNode {

    /** 专业名称作为唯一标识 */
    @Id
    private String name;

    /** 所属学院 */
    @Property("college")
    private String college;

    public MajorNode() {
    }

    public MajorNode(String name) {
        this.name = name;
    }

    public MajorNode(String name, String college) {
        this.name = name;
        this.college = college;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCollege() {
        return college;
    }

    public void setCollege(String college) {
        this.college = college;
    }
}
