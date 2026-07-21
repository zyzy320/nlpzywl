package org.iflytek.system.domain;

import java.util.List;

/**
 * 学习路径DTO
 */
public class LearningPathDTO
{
    private String targetPosition;
    private List<LearningStepDTO> steps;
    private int estimatedHours;

    public String getTargetPosition() { return targetPosition; }
    public void setTargetPosition(String targetPosition) { this.targetPosition = targetPosition; }
    public List<LearningStepDTO> getSteps() { return steps; }
    public void setSteps(List<LearningStepDTO> steps) { this.steps = steps; }
    public int getEstimatedHours() { return estimatedHours; }
    public void setEstimatedHours(int estimatedHours) { this.estimatedHours = estimatedHours; }

    /**
     * 学习步骤
     */
    public static class LearningStepDTO
    {
        private int order;
        private String skillName;
        private String action; // "learn", "practice", "master"
        private String resource;

        public int getOrder() { return order; }
        public void setOrder(int order) { this.order = order; }
        public String getSkillName() { return skillName; }
        public void setSkillName(String skillName) { this.skillName = skillName; }
        public String getAction() { return action; }
        public void setAction(String action) { this.action = action; }
        public String getResource() { return resource; }
        public void setResource(String resource) { this.resource = resource; }
    }
}
