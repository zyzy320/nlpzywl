package org.iflytek.system.mapper;

import java.util.List;
import org.iflytek.system.domain.EntJob;

/**
 * 企业岗位 Mapper 接口
 * 只写方法签名，SQL 实现在 resources/mapper/system/EntJobMapper.xml
 *
 * @author ruoyi
 */
public interface EntJobMapper
{
    /**
     * 查询企业岗位列表（默认只查状态正常的）
     */
    public List<EntJob> selectEntJobList(EntJob entJob);

    /**
     * 根据ID查询岗位
     */
    public EntJob selectEntJobById(Long id);
}
