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
     * 查询已经发布、可在求职者端投递的企业岗位。
     */
    public List<EntJob> selectPublishedEntJobList();

    /**
     * 只取已发布企业岗位的标题，供岗位列表消歧使用，避免加载整行数据。
     */
    public List<String> selectPublishedEntJobNames();

    /**
     * 根据ID查询岗位
     */
    public EntJob selectEntJobById(Long id);

    /**
     * 新增岗位（优化结果为新建模式时使用，自增ID回填）
     */
    public int insertEntJob(EntJob entJob);

    /**
     * 按ID更新岗位内容与发布状态（优化结果回写原岗位时使用）
     */
    public int updateEntJob(EntJob entJob);

    /**
     * 删除企业岗位。
     */
    public int deleteEntJobById(Long id);
}
