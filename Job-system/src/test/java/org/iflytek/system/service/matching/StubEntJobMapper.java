package org.iflytek.system.service.matching;

import java.util.List;
import org.iflytek.system.domain.EntJob;
import org.iflytek.system.mapper.EntJobMapper;

/**
 * 企业岗位 Mapper 测试桩：只服务岗位目录消歧的读取路径，
 * 记录调用次数以便把"整表只查一次、不逐条回查"写成断言。
 */
public class StubEntJobMapper implements EntJobMapper
{
    public List<EntJob> publishedJobs = List.of();
    public int publishedListCalls;
    public int publishedNameCalls;
    public int byIdCalls;

    public List<EntJob> selectEntJobList(EntJob query) { return List.of(); }

    public List<EntJob> selectPublishedEntJobList()
    {
        publishedListCalls++;
        return publishedJobs;
    }

    public List<String> selectPublishedEntJobNames()
    {
        publishedNameCalls++;
        return publishedJobs.stream().map(EntJob::getName).toList();
    }

    public EntJob selectEntJobById(Long id)
    {
        byIdCalls++;
        return null;
    }

    public int insertEntJob(EntJob job) { return 1; }
    public int updateEntJob(EntJob job) { return 1; }
    public int deleteEntJobById(Long id) { return 1; }
}
