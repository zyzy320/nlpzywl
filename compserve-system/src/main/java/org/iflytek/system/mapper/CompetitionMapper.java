package org.iflytek.system.mapper;

import java.util.List;
import java.util.Map;
import org.iflytek.system.domain.Competition;

/**
 * 竞赛信息 Mapper
 */
public interface CompetitionMapper
{
    /**
     * 查询全部竞赛
     */
    List<Competition> selectCompetitionList();

    /**
     * 分页查询竞赛
     *
     * @param offset 偏移量
     * @param limit  每页条数
     */
    List<Competition> selectCompetitionListByPage(int offset, int limit);

    /**
     * 分页查询竞赛（支持筛选）
     *
     * @param offset  偏移量
     * @param limit   每页条数
     * @param filters 筛选条件
     */
    List<Competition> selectCompetitionListByPageAndFilters(int offset, int limit, Map<String, String> filters);

    /**
     * 根据ID查询竞赛
     */
    Competition selectCompetitionById(Long competitionId);
}

