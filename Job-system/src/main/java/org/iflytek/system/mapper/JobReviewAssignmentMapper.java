package org.iflytek.system.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;
import org.iflytek.system.domain.JobReviewAssignment;

/**
 * 赛事评审分配 Mapper
 */
public interface JobReviewAssignmentMapper
{
    JobReviewAssignment selectById(Long id);

    List<JobReviewAssignment> selectByCompetitionId(Long competitionId);

    List<JobReviewAssignment> selectByParticipationId(Long participationId);

    List<JobReviewAssignment> selectByCompetitionAndParticipation(@Param("competitionId") Long competitionId,
            @Param("participationId") Long participationId);

    List<JobReviewAssignment> selectByReviewerAndCompetition(@Param("reviewerId") Long reviewerId,
            @Param("competitionId") Long competitionId);

    JobReviewAssignment selectByParticipationAndReviewer(@Param("participationId") Long participationId,
            @Param("reviewerId") Long reviewerId);

    int insertAssignment(JobReviewAssignment assignment);

    int updateAssignment(JobReviewAssignment assignment);

    int deleteById(Long id);

    int deletePendingByCompetitionId(Long competitionId);

    int deletePendingByCompetitionAndReviewer(@Param("competitionId") Long competitionId,
            @Param("reviewerId") Long reviewerId);

    int deletePendingByParticipationId(Long participationId);
}
