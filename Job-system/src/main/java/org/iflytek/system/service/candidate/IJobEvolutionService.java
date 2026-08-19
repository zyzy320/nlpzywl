package org.iflytek.system.service.candidate;

import java.util.List;
import org.iflytek.system.domain.vo.evolution.JobEvolutionDataVO;
import org.iflytek.system.domain.vo.evolution.PositionEvolutionSummaryVO;
import org.iflytek.system.domain.vo.evolution.PositionCategoryEvolutionVO;
import org.iflytek.system.domain.vo.evolution.SkillEvolutionDetailVO;

public interface IJobEvolutionService {

    List<JobEvolutionDataVO> listJobOptions();

    JobEvolutionDataVO getJobEvolutionDetail(String standardPositionName, Integer startYear, Integer endYear);

    List<PositionEvolutionSummaryVO> listEvolutionSummaries(String standardPositionName, Integer startYear, Integer endYear);

    List<SkillEvolutionDetailVO> listSkillEvolutionDetails(String standardPositionName, Integer startYear, Integer endYear);

    List<PositionCategoryEvolutionVO> listCategoryEvolution(String standardPositionName, Integer startYear, Integer endYear);

    void refreshCache();
}