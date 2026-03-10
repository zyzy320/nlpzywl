package org.iflytek.web.controller.admin;

import java.util.List;
import org.iflytek.common.annotation.Log;
import org.iflytek.common.core.controller.BaseController;
import org.iflytek.common.core.domain.AjaxResult;
import org.iflytek.common.core.page.TableDataInfo;
import org.iflytek.common.enums.BusinessType;
import org.iflytek.common.utils.PageUtils;
import org.iflytek.system.domain.Competition;
import org.iflytek.system.service.IAdminCompetitionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;




/**
 * 管理员端竞赛管理Controller
 */
@RestController
@RequestMapping("/admin/competition")
public class AdminCompetitionController extends BaseController
{
    @Autowired
    private IAdminCompetitionService adminCompetitionService;


    // 路径：org.iflytek.web.controller.admin.AdminCompetitionController
    @GetMapping("/detail/{competitionId}")
    public AjaxResult getDetail(@PathVariable Long competitionId) {
        AjaxResult ajax = AjaxResult.success();
        // 1. 查询比赛基本信息（包含公告背景图等）
        ajax.put("competition", adminCompetitionService.selectCompetitionById(competitionId));
        // 2. 查询该比赛下的队伍列表
        ajax.put("teams", adminCompetitionService.selectTeamListByCompId(competitionId));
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
     * 根据ID查询竞赛详情
     */
    @PreAuthorize("@ss.hasPermi('admin:competition:query')")
    @GetMapping("/{competitionId}")
    public AjaxResult getInfo(@PathVariable Long competitionId)
    {
        Competition competition = adminCompetitionService.selectCompetitionById(competitionId);
        return success(competition);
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
}
