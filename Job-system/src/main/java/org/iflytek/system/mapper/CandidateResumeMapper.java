package org.iflytek.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import org.iflytek.system.domain.CandidateResume;

public interface CandidateResumeMapper
{
    CandidateResume selectDefaultByUserId(Long userId);

    List<CandidateResume> selectByUserId(Long userId);

    CandidateResume selectByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    int insert(CandidateResume resume);

    int updateByIdAndUserId(CandidateResume resume);

    int setDefaultForUser(@Param("id") Long id, @Param("userId") Long userId);

    int deleteByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    List<CandidateResume> selectAllForEvaluation();
}