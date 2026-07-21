package org.iflytek.system.domain.graph.node;

import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Property;
import org.springframework.data.neo4j.core.schema.Relationship;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;

/**
 * 岗位图谱节点
 * 对应 Neo4j 中的 (:Job) 标签
 *
 * @author ruoyi
 */
@Node("Job")
public class JobNode {

    /** MySQL 主键ID，用于数据同步 */
    @Id
    private Long id;

    /** 岗位名称 */
    @Property("title")
    private String title;

    /** 薪资范围 */
    @Property("salary")
    private String salary;

    /** 发布日期 */
    @Property("publishDate")
    private Date publishDate;

    /** 数据来源 */
    @Property("source")
    private String source;

    /** 岗位介绍(摘要) */
    @Property("introduction")
    private String introduction;

    /** 岗位职责(前500字) */
    @Property("jdSummary")
    private String jdSummary;

    /** 状态 */
    @Property("status")
    private String status;

    // ========== 图谱关系 ==========

    /** 岗位 → 公司 */
    @Relationship(type = "BELONGS_TO", direction = Relationship.Direction.OUTGOING)
    private CompanyNode company;

    /** 岗位 → 城市 */
    @Relationship(type = "LOCATED_IN", direction = Relationship.Direction.OUTGOING)
    private CityNode city;

    /** 岗位 → 技能 */
    @Relationship(type = "REQUIRES", direction = Relationship.Direction.OUTGOING)
    private Set<SkillNode> skills = new HashSet<>();

    public JobNode() {
    }

    public JobNode(Long id, String title) {
        this.id = id;
        this.title = title;
    }

    // ========== Getters & Setters ==========

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSalary() {
        return salary;
    }

    public void setSalary(String salary) {
        this.salary = salary;
    }

    public Date getPublishDate() {
        return publishDate;
    }

    public void setPublishDate(Date publishDate) {
        this.publishDate = publishDate;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getIntroduction() {
        return introduction;
    }

    public void setIntroduction(String introduction) {
        this.introduction = introduction;
    }

    public String getJdSummary() {
        return jdSummary;
    }

    public void setJdSummary(String jdSummary) {
        this.jdSummary = jdSummary;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public CompanyNode getCompany() {
        return company;
    }

    public void setCompany(CompanyNode company) {
        this.company = company;
    }

    public CityNode getCity() {
        return city;
    }

    public void setCity(CityNode city) {
        this.city = city;
    }

    public Set<SkillNode> getSkills() {
        return skills;
    }

    public void setSkills(Set<SkillNode> skills) {
        this.skills = skills;
    }
}
