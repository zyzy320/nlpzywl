package org.iflytek.web.controller.admin;

import java.util.List;
import java.util.Map;

import org.iflytek.common.annotation.Log;
import org.iflytek.common.core.controller.BaseController;
import org.iflytek.common.core.domain.AjaxResult;
import org.iflytek.common.core.page.TableDataInfo;
import org.iflytek.common.enums.BusinessType;
import org.iflytek.common.utils.PageUtils;
import org.iflytek.common.utils.SecurityUtils;
import org.iflytek.system.domain.Competition;
import org.iflytek.system.domain.CompetitionFile;
import org.iflytek.system.domain.CompetitionRegister;
import org.iflytek.system.service.IAdminCompetitionService;
import org.iflytek.system.service.ICompetitionFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


/**
 * 管理员端竞赛管理Controller
 */
@RestController
@RequestMapping("/admin/competition")
public class AdminCompetitionController extends BaseController
{
    @Autowired
    private IAdminCompetitionService adminCompetitionService;

    @Autowired
    private ICompetitionFileService competitionFileService;

    @GetMapping("/team-detail/{registerId}")
    public AjaxResult getTeamDetail(@PathVariable("registerId") Long registerId) {
        // 官僚核对：拿到 ID -> 查档 -> 返回
        CompetitionRegister detail = adminCompetitionService.selectTeamDetailById(registerId);
        if (detail == null) {
            return AjaxResult.error("档案不存在");
        }
        return AjaxResult.success(detail);
    }

    @GetMapping("/detail/{competitionId}")
    public AjaxResult getDetail(@PathVariable Long competitionId,
                                @RequestParam(required = false) String sortType,
                                @RequestParam(required = false) Double minScore,
                                @RequestParam(required = false) Double maxScore) {
        AjaxResult ajax = AjaxResult.success();
        // 1. 查询比赛基本信息
        ajax.put("competition", adminCompetitionService.selectCompetitionById(competitionId));
        // 2. 查询该比赛下的队伍列表（确保参数顺序正确：sortType 在前，两个 Double 在后）
        ajax.put("teams", adminCompetitionService.selectTeamListByCompId(competitionId, sortType, minScore, maxScore));
        return ajax;
    }
    /**
     * 获取赛事状态统计数据
     */
    @PreAuthorize("@ss.hasPermi('admin:competition:list')")
    @GetMapping("/stats")
    public AjaxResult getStats() {
        return success(adminCompetitionService.selectCompetitionCountStats());
    }

    /**
     * 查询竞赛列表（支持分页）
     */
    @PreAuthorize("@ss.hasPermi('admin:competition:list')")
    @GetMapping("/list")
    public TableDataInfo list(Competition competition)
    {
        PageUtils.startPage();
        List<Competition> list = adminCompetitionService.selectCompetitionList(competition);
        return getDataTable(list);
    }

    /**
     * 新增竞赛
     */
    @PreAuthorize("@ss.hasPermi('admin:competition:add')")
    @Log(title = "竞赛管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody Competition competition)
    {
        int result = adminCompetitionService.insertCompetition(competition);
        if (result > 0 && competition.getOfficialFiles() != null && !competition.getOfficialFiles().isEmpty()) {
            competitionFileService.saveCompetitionFiles(competition.getCompetitionId(), competition.getOfficialFiles(), SecurityUtils.getUserId());
        }
        return result > 0 ? success() : error("新增竞赛失败");
    }

    /**
     * 修改竞赛
     */
    @PreAuthorize("@ss.hasPermi('admin:competition:edit')")
    @Log(title = "竞赛管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody Competition competition)
    {
        int result = adminCompetitionService.updateCompetition(competition);
        if (result > 0) {
            competitionFileService.saveCompetitionFiles(competition.getCompetitionId(), competition.getOfficialFiles(), SecurityUtils.getUserId());
        }
        return result > 0 ? success() : error("修改竞赛失败");
    }

    /**
     * 删除竞赛
     */
    @PreAuthorize("@ss.hasPermi('admin:competition:remove')")
    @Log(title = "竞赛管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{competitionIds}")
    public AjaxResult remove(@PathVariable Long[] competitionIds)
    {
        int result = adminCompetitionService.deleteCompetitionByIds(competitionIds);
        return result > 0 ? success() : error("删除竞赛失败");
    }

    // 路径：org.iflytek.web.controller.admin.AdminCompetitionController

    @GetMapping("/{competitionId}")
    public AjaxResult getInfo(@PathVariable Long competitionId,
                              @RequestParam(required = false) String sortType,
                              @RequestParam(required = false) Double minScore,
                              @RequestParam(required = false) Double maxScore)
    {
        // 获取赛事基本信息
        Competition competition = adminCompetitionService.selectCompetitionById(competitionId);

        // 获取报名队伍列表（传入排序和筛选参数）
        List<Map<String, Object>> teams = adminCompetitionService.selectTeamListByCompId(competitionId, sortType, minScore, maxScore);

        // 获取竞赛官方文件列表
        List<CompetitionFile> files = competitionFileService.getCompetitionFilesByCompetitionId(competitionId);
        competition.setOfficialFiles(files);

        AjaxResult ajax = AjaxResult.success();
        ajax.put("competition", competition);
        ajax.put("teams", teams);
        return ajax;
    }

    /**
     * 获取单支队伍的评审明细（用于前端大弹窗）
     */
    @GetMapping("/team-scores/{participationId}")
    public AjaxResult getTeamScores(@PathVariable Long participationId)
    {
        return AjaxResult.success(adminCompetitionService.selectScoresByParticipationId(participationId));
    }
}
