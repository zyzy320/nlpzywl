package org.iflytek.system.service;

import org.iflytek.system.domain.JobFile;

import java.util.List;

public interface IJobFileService {
    int saveCompetitionFiles(Long competitionId, List<JobFile> files, Long uploadUserId);
    List<JobFile> getCompetitionFilesByCompetitionId(Long competitionId);
    String generateSignedUrl(String fileUrl);
}
