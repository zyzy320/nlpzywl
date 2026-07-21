package org.iflytek.system.domain.graph.node;

import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Property;

/**
 * 城市图谱节点
 * 对应 Neo4j 中的 (:City) 标签
 *
 * @author ruoyi
 */
@Node("City")
public class CityNode {

    /** 城市名称作为唯一标识 */
    @Id
    private String name;

    /** 省份 */
    @Property("province")
    private String province;

    public CityNode() {
    }

    public CityNode(String name) {
        this.name = name;
    }

    public CityNode(String name, String province) {
        this.name = name;
        this.province = province;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }
}
