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
import org.iflytek.system.service.candidate.CandidateJobCatalogService;
import org.iflytek.system.mapper.EmergingJobClusterMapper;
import org.iflytek.system.mapper.EmergingJobEvidenceMapper;

/**
 * 求职者端岗位查询：企业已发布岗位优先，同名的平台聚合画像由目录服务抑制后不再重复出现。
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
    private CandidateJobCatalogService jobCatalogService;

    @GetMapping("/list")
    @Anonymous
    public TableDataInfo list()
    {
        return getDataTable(jobCatalogService.listForCandidate());
    }

    /** 列表已抑制同名画像，详情页按标题精确回读平台标准画像。 */
    @GetMapping("/profile-by-title")
    @Anonymous
    public R<JobPosition> profileByTitle(@RequestParam String title)
    {
        return R.ok(jobCatalogService.findProfileByTitle(title));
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
