package org.iflytek.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import org.iflytek.system.domain.CandidateJobMatch;

public interface CandidateMatchMapper
{
    int insert(CandidateJobMatch match);
    CandidateJobMatch selectByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);
    CandidateJobMatch selectLatest(@Param("resumeId") Long resumeId, @Param("jobId") Long jobId,
        @Param("userId") Long userId);
    CandidateJobMatch selectLatestByUserId(@Param("userId") Long userId);
    List<CandidateJobMatch> selectLatestByResumeId(@Param("resumeId") Long resumeId,
        @Param("userId") Long userId);
}
