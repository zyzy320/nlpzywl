package org.iflytek.system.mapper;

import org.iflytek.system.domain.JobFile;

import java.util.List;

public interface JobFileMapper {
    int insertCompetitionFile(JobFile competitionFile);
    int deleteCompetitionFileByCompetitionId(Long competitionId);
    List<JobFile> selectCompetitionFilesByCompetitionId(Long competitionId);
}
