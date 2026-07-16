package org.iflytek.system.mapper;

import org.iflytek.system.domain.JobParticipation;

/**
 * 参赛材料 Mapper
 */
public interface JobParticipationMapper
{
    int insertCompetitionParticipation(JobParticipation participation);

    int updateCompetitionParticipation(JobParticipation participation);

    JobParticipation selectById(Long participationId);

    int deleteById(Long participationId);
}

