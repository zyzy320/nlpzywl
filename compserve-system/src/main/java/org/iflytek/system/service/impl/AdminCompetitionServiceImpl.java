package org.iflytek.system.service.impl;

import java.util.List;
import java.util.Map;

import org.iflytek.common.exception.ServiceException;
import org.iflytek.system.domain.Competition;
import org.iflytek.system.domain.CompetitionRegister;
import org.iflytek.system.mapper.CompetitionMapper;
import org.iflytek.system.service.IAdminCompetitionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 管理员端竞赛管理服务实现
 */
@Service
public class AdminCompetitionServiceImpl implements IAdminCompetitionService
{
    @Autowired
    private CompetitionMapper competitionMapper;


    @Override
    public CompetitionRegister selectTeamDetailById(Long registerId) {
        return competitionMapper.selectTeamDetailById(registerId);
    }

    // 路径：org.iflytek.system.service.impl.AdminCompetitionServiceImpl
    @Override
    public List<Map<String, Object>> selectTeamListByCompId(Long competitionId) {
        return competitionMapper.selectTeamListByCompId(competitionId);
    }

    @Override
    public Map<String, Object> selectCompetitionCountStats() {
        return competitionMapper.selectCompetitionCountStats();
    }

    @Override
    public List<Competition> selectCompetitionList(Competition competition) {
        // 这里的逻辑通常 RuoYi 已经生成好了，直接调用即可
        return competitionMapper.selectCompetitionList(competition);
    }

    /*@Override
    public List<Competition> selectCompetitionList(Competition competition)
    {
        return competitionMapper.selectCompetitionList();
    }*/

    @Override
    public Competition selectCompetitionById(Long competitionId)
    {
        return competitionMapper.selectCompetitionById(competitionId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertCompetition(Competition competition)
    {
        // 验证必填字段
        if (competition.getCompetitionName() == null || competition.getCompetitionName().trim().isEmpty())
        {
            throw new ServiceException("竞赛名称不能为空");
        }
        if (competition.getRegisterStartTime() == null)
        {
            throw new ServiceException("报名开始时间不能为空");
        }
        if (competition.getRegisterEndTime() == null)
        {
            throw new ServiceException("报名结束时间不能为空");
        }
        if (competition.getRegisterStartTime().after(competition.getRegisterEndTime()))
        {
            throw new ServiceException("报名开始时间不能晚于结束时间");
        }

        return competitionMapper.insertCompetition(competition);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateCompetition(Competition competition)
    {
        if (competition.getCompetitionId() == null)
        {
            throw new ServiceException("竞赛ID不能为空");
        }
        
        // 验证必填字段
        if (competition.getCompetitionName() != null && competition.getCompetitionName().trim().isEmpty())
        {
            throw new ServiceException("竞赛名称不能为空");
        }
        if (competition.getRegisterStartTime() != null && competition.getRegisterEndTime() != null)
        {
            if (competition.getRegisterStartTime().after(competition.getRegisterEndTime()))
            {
                throw new ServiceException("报名开始时间不能晚于结束时间");
            }
        }

        return competitionMapper.updateCompetition(competition);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteCompetitionByIds(Long[] competitionIds)
    {
        if (competitionIds == null || competitionIds.length == 0)
        {
            throw new ServiceException("竞赛ID数组不能为空");
        }
        
        int count = 0;
        for (Long competitionId : competitionIds)
        {
            count += competitionMapper.deleteCompetitionById(competitionId);
        }
        return count;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteCompetitionById(Long competitionId)
    {
        if (competitionId == null)
        {
            throw new ServiceException("竞赛ID不能为空");
        }
        return competitionMapper.deleteCompetitionById(competitionId);
    }

    // 路径：org.iflytek.system.service.impl.AdminCompetitionServiceImpl

    @Override
    public List<Map<String, Object>> selectTeamListByCompId(Long competitionId, String sortType, Double minScore, Double maxScore) {
        return competitionMapper.selectTeamListByCompId(competitionId, sortType, minScore, maxScore);
    }

    @Override
    public List<Map<String, Object>> selectScoresByParticipationId(Long participationId) {
        return competitionMapper.selectScoresByParticipationId(participationId);
    }
}
