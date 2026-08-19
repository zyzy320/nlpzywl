package org.iflytek.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.iflytek.system.domain.vo.evolution.PositionEvolutionSummaryVO;

@Mapper
public interface JobEvolutionSummaryMapper {

    List<PositionEvolutionSummaryVO> selectList(@Param("standardPositionName") String standardPositionName,
                                                @Param("startYear") Integer startYear,
                                                @Param("endYear") Integer endYear);
}