package org.iflytek.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import org.iflytek.system.domain.CandidateLearningPlan;
import org.iflytek.system.domain.CandidateLearningPlanItem;

public interface CandidateLearningPlanMapper
{
    int insertPlan(CandidateLearningPlan plan);
    int insertItems(@Param("items") List<CandidateLearningPlanItem> items);
    int updateItemResource(CandidateLearningPlanItem item);
    CandidateLearningPlan selectByMatchIdAndUserId(@Param("matchId") Long matchId,
        @Param("userId") Long userId);
    CandidateLearningPlan selectByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);
    List<CandidateLearningPlanItem> selectItemsByPlanId(@Param("planId") Long planId);
    CandidateLearningPlanItem selectItemByIdAndUserId(@Param("id") Long id,
        @Param("userId") Long userId);
    int updateItemStatus(@Param("id") Long id, @Param("userId") Long userId,
        @Param("status") String status, @Param("progress") Integer progress);
    int refreshPlanStatus(@Param("planId") Long planId, @Param("userId") Long userId);
}
