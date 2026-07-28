package org.iflytek.system.mapper;

import java.util.List;
import org.iflytek.system.domain.EntJobOptimizeVersion;

/**
 * 岗位优化版本 Mapper 接口
 *
 * @author ruoyi
 */
public interface EntJobOptimizeVersionMapper
{
    /**
     * 新增优化版本（自增ID回填到实体 id 字段）
     */
    public int insertEntJobOptimizeVersion(EntJobOptimizeVersion version);

    /**
     * 查询某岗位的优化版本历史（按时间倒序）
     */
    public List<EntJobOptimizeVersion> selectByJobId(Long jobId);
}
