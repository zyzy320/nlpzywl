package org.iflytek.system.mapper;

import java.util.List;
import org.iflytek.system.domain.TrendSignal;

public interface TrendSignalMapper
{
    public List<TrendSignal> selectTrendSignalList(TrendSignal trendSignal);

    public TrendSignal selectTrendSignalById(Long id);

    public int insertTrendSignal(TrendSignal trendSignal);

    public int updateTrendSignal(TrendSignal trendSignal);

    public int deleteTrendSignalById(Long id);

    public int deleteTrendSignalByIds(Long[] ids);

    public List<String> selectDistinctIndustries();
}