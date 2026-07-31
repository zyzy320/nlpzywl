package org.iflytek.system.mapper;

import org.apache.ibatis.annotations.Param;
import org.iflytek.system.domain.LearningResourceCache;

public interface LearningResourceCacheMapper
{
    LearningResourceCache selectByKeyword(@Param("keyword") String keyword);
    int upsert(LearningResourceCache resource);
}
