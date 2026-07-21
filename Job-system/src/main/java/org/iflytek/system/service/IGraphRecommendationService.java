package org.iflytek.system.service;

import java.util.List;
import org.iflytek.system.domain.LearningPathDTO;
import org.iflytek.system.domain.SkillMatchDTO;

/**
 * 知识图谱推荐服务接口
 */
public interface IGraphRecommendationService
{
    /**
     * 人岗匹配：计算用户技能与岗位的匹配度
     */
    List<SkillMatchDTO> getJobMatching(List<String> userSkills);

    /**
     * 差距分析：对比用户技能与目标岗位要求的差距
     */
    List<String> getGapAnalysis(List<String> userSkills, String positionName);

    /**
     * 学习路径推荐：从当前技能到达目标岗位所需技能的最短学习路径
     */
    LearningPathDTO getLearningPath(List<String> userSkills, String targetPositionName);

    /**
     * 技能共现分析：获取与指定技能共同出现频率最高的技能
     */
    List<String> getRelatedSkills(String skillName, int limit);
}
