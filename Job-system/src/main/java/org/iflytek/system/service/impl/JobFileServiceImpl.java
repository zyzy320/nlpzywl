package org.iflytek.system.service.impl;

import org.iflytek.system.domain.JobFile;
import org.iflytek.system.mapper.JobFileMapper;
import org.iflytek.system.service.IJobFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JobFileServiceImpl implements IJobFileService {

    @Autowired
    private JobFileMapper competitionFileMapper;

    @Override
    public int saveCompetitionFiles(Long competitionId, List<JobFile> files, Long uploadUserId) {
        // 先删除该竞赛的所有文件
        competitionFileMapper.deleteCompetitionFileByCompetitionId(competitionId);
        
        // 保存新文件
        int count = 0;
        for (JobFile file : files) {
            file.setCompetitionId(competitionId);
            count += competitionFileMapper.insertCompetitionFile(file);
        }
        return count;
    }

    @Override
    public List<JobFile> getCompetitionFilesByCompetitionId(Long competitionId) {
        return competitionFileMapper.selectCompetitionFilesByCompetitionId(competitionId);
    }

    @Override
    public String generateSignedUrl(String fileUrl) {
        return fileUrl;
    }
}
