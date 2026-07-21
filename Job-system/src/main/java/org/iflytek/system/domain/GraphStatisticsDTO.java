package org.iflytek.system.domain;

/**
 * 图谱统计信息DTO
 */
public class GraphStatisticsDTO
{
    private int positionCount;
    private int skillCount;
    private int companyCount;
    private int industryCount;
    private int toolCount;
    private int scenarioCount;
    private int relationCount;

    public int getPositionCount() { return positionCount; }
    public void setPositionCount(int positionCount) { this.positionCount = positionCount; }
    public int getSkillCount() { return skillCount; }
    public void setSkillCount(int skillCount) { this.skillCount = skillCount; }
    public int getCompanyCount() { return companyCount; }
    public void setCompanyCount(int companyCount) { this.companyCount = companyCount; }
    public int getIndustryCount() { return industryCount; }
    public void setIndustryCount(int industryCount) { this.industryCount = industryCount; }
    public int getToolCount() { return toolCount; }
    public void setToolCount(int toolCount) { this.toolCount = toolCount; }
    public int getScenarioCount() { return scenarioCount; }
    public void setScenarioCount(int scenarioCount) { this.scenarioCount = scenarioCount; }
    public int getRelationCount() { return relationCount; }
    public void setRelationCount(int relationCount) { this.relationCount = relationCount; }
}
