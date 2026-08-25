package org.iflytek.web.controller.candidate;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.iflytek.common.annotation.Anonymous;
import org.iflytek.common.core.controller.BaseController;
import org.iflytek.common.core.domain.R;
import org.iflytek.common.core.page.TableDataInfo;
import org.iflytek.system.domain.JobPosition;
import org.iflytek.system.domain.EmergingJobEvidence;
import org.iflytek.system.service.enterprise.EnterpriseJobService;
import org.iflytek.system.mapper.EmergingJobClusterMapper;
import org.iflytek.system.mapper.EmergingJobEvidenceMapper;

/**
 * 求职者端岗位查询，唯一主数据为 emerging_job_cluster。
 *
     * 审核状态由服务端固定限制，关键词直接返回管理员维护的 tags，
     * 不在接口层根据岗位描述推断或补充关键词。
 */
@RestController
@RequestMapping("/candidate/position")
public class CandidateJobPositionController extends BaseController
{
    @Autowired
    private EmergingJobClusterMapper clusterMapper;

    @Autowired
    private EmergingJobEvidenceMapper evidenceMapper;

    @Autowired
    private EnterpriseJobService enterpriseJobService;

    @GetMapping("/list")
    @Anonymous
    public TableDataInfo list()
    {
        List<JobPosition> jobs = new java.util.ArrayList<>(enterpriseJobService.listPublishedCandidateJobs());
        // 求职者端只需岗位选择与匹配所需字段，限制聚类岗位数量，避免全量关联证据查询拖慢匹配页。
        jobs.addAll(clusterMapper.selectCurrentClusterSummaryList());
        return getDataTable(jobs);
    }

    /** 返回当前聚类合并的原始岗位，供求职者查看来源而不重复铺满列表。 */
    @GetMapping("/{clusterId}/evidences")
    @Anonymous
    public R<List<EmergingJobEvidence>> evidences(@org.springframework.web.bind.annotation.PathVariable Long clusterId)
    {
        return R.ok(evidenceMapper.selectByClusterId(clusterId));
    }

    @GetMapping("/weekly-new-count")
    @Anonymous
    public R<Integer> weeklyNewCount()
    {
        return R.ok(clusterMapper.countCurrentClustersCreatedThisWeek());
    }

    @GetMapping("/emerging-trends")
    @Anonymous
    public R<List<JobPosition>> emergingTrends(@RequestParam(defaultValue = "10") int limit)
    {
        List<JobPosition> list = clusterMapper.selectEmergingClusterTrends(limit);
        return R.ok(list);
    }
}
