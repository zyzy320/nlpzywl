package org.iflytek.system.domain.graph.node;

import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Property;

/**
 * 公司图谱节点
 * 对应 Neo4j 中的 (:Company) 标签
 *
 * @author ruoyi
 */
@Node("Company")
public class CompanyNode {

    /** 公司名称作为唯一标识 */
    @Id
    private String name;

    /** 公司简介 */
    @Property("intro")
    private String intro;

    public CompanyNode() {
    }

    public CompanyNode(String name) {
        this.name = name;
    }

    public CompanyNode(String name, String intro) {
        this.name = name;
        this.intro = intro;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getIntro() {
        return intro;
    }

    public void setIntro(String intro) {
        this.intro = intro;
    }
}
