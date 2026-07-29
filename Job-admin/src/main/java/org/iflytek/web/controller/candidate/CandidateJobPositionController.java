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
import org.iflytek.system.mapper.JobPositionMapper;

/**
 * 求职者端岗位查询，数据与管理员端岗位管理共用 job_position 表。
 *
     * 审核状态由服务端固定限制，关键词直接返回管理员维护的 tags，
     * 不在接口层根据岗位描述推断或补充关键词。
 */
@RestController
@RequestMapping("/candidate/position")
public class CandidateJobPositionController extends BaseController
{
    @Autowired
    private JobPositionMapper jobPositionMapper;

    @GetMapping("/list")
    @Anonymous
    public TableDataInfo list()
    {
        List<JobPosition> list = jobPositionMapper.selectApprovedJobPositionList();
        return getDataTable(list);
    }

    @GetMapping("/weekly-new-count")
    @Anonymous
    public R<Integer> weeklyNewCount()
    {
        return R.ok(jobPositionMapper.countApprovedJobPositionsCreatedThisWeek());
    }

    @GetMapping("/emerging-trends")
    @Anonymous
    public R<List<JobPosition>> emergingTrends(@RequestParam(defaultValue = "10") int limit)
    {
        List<JobPosition> list = jobPositionMapper.selectEmergingJobTrends(limit);
        return R.ok(list);
    }
}
