package org.iflytek.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.iflytek.system.domain.vo.evolution.PositionCategoryEvolutionVO;

@Mapper
public interface JobEvolutionCategoryMapper {

    List<PositionCategoryEvolutionVO> selectList(@Param("standardPositionName") String standardPositionName,
                                                 @Param("startYear") Integer startYear,
                                                 @Param("endYear") Integer endYear);
}