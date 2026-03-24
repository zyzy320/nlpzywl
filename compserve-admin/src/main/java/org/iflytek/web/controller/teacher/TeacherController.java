package org.iflytek.web.controller.teacher;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.iflytek.common.core.controller.BaseController;
import org.iflytek.common.core.domain.AjaxResult;
import org.iflytek.common.core.domain.entity.SysUser;
import org.iflytek.common.core.domain.model.LoginUser;
import org.iflytek.common.core.page.TableDataInfo;
import org.iflytek.common.utils.StringUtils;
import org.iflytek.framework.web.service.TokenService;
import org.iflytek.system.domain.Competition;
import org.iflytek.system.domain.TeacherInfo;
import org.iflytek.system.mapper.TeacherInfoMapper;
import org.iflytek.system.service.ISysUserService;
import org.iflytek.system.service.ITeacherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 教师端接口
 */
@RestController
@RequestMapping("/teacher")
public class TeacherController extends BaseController
{
    @Autowired
    private ITeacherService teacherService;

    @Autowired
    private ISysUserService sysUserService;

    @Autowired
    private TeacherInfoMapper teacherInfoMapper;

    @Autowired
    private TokenService tokenService;

    /**
     * 查询公开竞赛列表（支持分页）
     */
    @GetMapping("/competition/list")
    public TableDataInfo listCompetitions(
            @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(value = "pageSize", defaultValue = "9") Integer pageSize,
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "status", required = false) String status)
    {
        startPage();
        // 将空字符串转换为null，避免MyBatis判断错误
        String keywordParam = StringUtils.isEmpty(keyword) ? null : keyword;
        String statusParam = StringUtils.isEmpty(status) ? null : status;
        List<Competition> list = teacherService.listPublicCompetitions(keywordParam, statusParam);
        return getDataTable(list);
    }

    /**
     * 获取竞赛统计数据
     */
    @GetMapping("/competition/stats")
    public AjaxResult getCompetitionStats()
    {
        Map<String, Object> stats = teacherService.getCompetitionStats();
        return success(stats);
    }

    /**
     * 查询竞赛详情
     */
    @GetMapping("/competition/{competitionId}")
    public AjaxResult getCompetitionDetail(@PathVariable Long competitionId)
    {
        Competition competition = teacherService.getCompetitionDetail(competitionId);
        return success(competition);
    }

    /**
     * 查询可评审竞赛列表（已赋权的竞赛）
     */
    @GetMapping("/review/competitions")
    public AjaxResult getReviewableCompetitions()
    {
        Long teacherId = getUserId();
        List<Map<String, Object>> list = teacherService.getReviewableCompetitions(teacherId);
        return success(list);
    }

    /**
     * 查询竞赛的队伍列表（用于评审）
     */
    @GetMapping("/review/{competitionId}/teams")
    public AjaxResult getReviewTeams(@PathVariable Long competitionId)
    {
        Long teacherId = getUserId();
        List<Map<String, Object>> teams = teacherService.getReviewTeams(competitionId, teacherId);
        return success(teams);
    }

    /**
     * 查询队伍详情（包含材料路径）
     */
    @GetMapping("/review/{competitionId}/teams/{teamId}")
    public AjaxResult getReviewTeamDetail(@PathVariable Long competitionId, @PathVariable Long teamId)
    {
        Long teacherId = getUserId();
        Map<String, Object> detail = teacherService.getReviewTeamDetail(competitionId, teamId, teacherId);
        return success(detail);
    }

    /**
     * 查询队伍的评分记录
     */
    @GetMapping("/review/{competitionId}/teams/{teamId}/scores")
    public AjaxResult getTeamScores(@PathVariable Long competitionId, @PathVariable Long teamId)
    {
        // 先获取队伍详情以获取participationId
        Long teacherId = getUserId();
        Map<String, Object> detail = teacherService.getReviewTeamDetail(competitionId, teamId, teacherId);
        Long participationId = (Long) detail.get("registerId");
        
        List<Map<String, Object>> scores = teacherService.getTeamScores(participationId);
        return success(scores);
    }

    /**
     * 提交评分
     */
    @PostMapping("/review/score")
    public AjaxResult submitScore(@RequestBody Map<String, Object> body)
    {
        Long participationId = body.get("participationId") == null ? null
                : Long.valueOf(body.get("participationId").toString());
        BigDecimal score = body.get("score") == null ? null
                : new BigDecimal(body.get("score").toString());
        String comment = (String) body.get("comment");
        Long teacherId = getUserId();
        
        // 获取当前登录教师的昵称
        org.iflytek.common.core.domain.entity.SysUser currentUser = getLoginUser().getUser();
        String teacherNickName = currentUser.getNickName() != null ? currentUser.getNickName() : currentUser.getUserName();

        Long scoreId = teacherService.submitScore(participationId, teacherId, teacherNickName, score, comment);
        return success(scoreId);
    }

    /**
     * 修改评分
     */
    @PutMapping("/review/score/{scoreId}")
    public AjaxResult updateScore(@PathVariable Long scoreId, @RequestBody Map<String, Object> body)
    {
        BigDecimal score = body.get("score") == null ? null
                : new BigDecimal(body.get("score").toString());
        String comment = (String) body.get("comment");
        Long teacherId = getUserId();

        teacherService.updateScore(scoreId, teacherId, score, comment);
        return success();
    }

    /**
     * 删除评分
     */
    @DeleteMapping("/review/score/{scoreId}")
    public AjaxResult deleteScore(@PathVariable Long scoreId)
    {
        Long teacherId = getUserId();
        teacherService.deleteScore(scoreId, teacherId);
        return success();
    }

    /**
     * 查询评审统计信息
     */
    @GetMapping("/review/{competitionId}/stats")
    public AjaxResult getReviewStats(@PathVariable Long competitionId)
    {
        Long teacherId = getUserId();
        Map<String, Object> stats = teacherService.getReviewStats(competitionId, teacherId);
        return success(stats);
    }

    /**
     * 获取当前教师个人中心信息（用户基本信息 + teacher_info 扩展信息）
     */
    @GetMapping("/profile")
    public AjaxResult getProfile()
    {
        Long userId = getUserId();
        SysUser user = sysUserService.selectUserById(userId);
        if (user == null) {
            user = getLoginUser().getUser();
        }
        TeacherInfo teacherInfo = teacherInfoMapper.selectByTeacherId(userId);
        AjaxResult ajax = AjaxResult.success(user);
        ajax.put("roleGroup", sysUserService.selectUserRoleGroup(getLoginUser().getUsername()));
        ajax.put("postGroup", sysUserService.selectUserPostGroup(getLoginUser().getUsername()));
        ajax.put("teacherInfo", teacherInfo);
        return ajax;
    }

    /**
     * 更新当前教师个人信息（sys_user 的 phone/email/sex + teacher_info 扩展信息）
     */
    @PutMapping("/profile")
    public AjaxResult updateProfile(@RequestBody Map<String, Object> body)
    {
        Long userId = getUserId();
        SysUser user = sysUserService.selectUserById(userId);
        if (user == null) {
            return error("用户不存在");
        }
        if (body.get("phonenumber") != null) {
            user.setPhonenumber((String) body.get("phonenumber"));
        }
        if (body.get("email") != null) {
            user.setEmail((String) body.get("email"));
        }
        if (body.get("sex") != null) {
            user.setSex((String) body.get("sex"));
        }
        if (body.get("nickName") != null) {
            user.setNickName((String) body.get("nickName"));
        }
        if (sysUserService.updateUserProfile(user) <= 0) {
            return error("更新用户信息失败");
        }
        LoginUser loginUser = getLoginUser();
        if (loginUser != null && loginUser.getUser() != null) {
            loginUser.getUser().setPhonenumber(user.getPhonenumber());
            loginUser.getUser().setEmail(user.getEmail());
            loginUser.getUser().setSex(user.getSex());
            loginUser.getUser().setNickName(user.getNickName());
            tokenService.setLoginUser(loginUser);
        }
        TeacherInfo teacherInfo = teacherInfoMapper.selectByTeacherId(userId);
        if (teacherInfo == null) {
            teacherInfo = new TeacherInfo();
            teacherInfo.setTeacherId(userId);
        }
        if (body.get("realName") != null) {
            teacherInfo.setRealName((String) body.get("realName"));
        }
        if (body.get("unit") != null) {
            teacherInfo.setUnit((String) body.get("unit"));
        }
        if (body.get("title") != null) {
            teacherInfo.setTitle((String) body.get("title"));
        }
        if (body.get("position") != null) {
            teacherInfo.setPosition((String) body.get("position"));
        }
        if (body.get("politicalStatus") != null) {
            teacherInfo.setPoliticalStatus((String) body.get("politicalStatus"));
        }
        if (body.get("birthDate") != null) {
            String dateStr = body.get("birthDate").toString();
            try {
                teacherInfo.setBirthDate(java.sql.Date.valueOf(dateStr));
            } catch (Exception e) {
                // ignore
            }
        }
        if (teacherInfo.getRealName() == null) {
            teacherInfo.setRealName(user.getNickName() != null ? user.getNickName() : user.getUserName());
        }
        if (teacherInfoMapper.selectByTeacherId(userId) == null) {
            teacherInfoMapper.insertTeacherInfo(teacherInfo);
        } else {
            teacherInfoMapper.updateTeacherInfo(teacherInfo);
        }
        return success();
    }

    /**
     * 查询当前教师作为指导老师的竞赛列表
     */
    @GetMapping("/my-teams/competitions")
    public AjaxResult getMyTeamCompetitions()
    {
        Long teacherId = getUserId();
        // 获取当前登录教师的昵称
        org.iflytek.common.core.domain.entity.SysUser currentUser = getLoginUser().getUser();
        String teacherNickName = currentUser.getNickName() != null ? currentUser.getNickName() : currentUser.getUserName();
        
        List<Map<String, Object>> list = teacherService.getMyTeamCompetitions(teacherId, teacherNickName);
        return success(list);
    }
}
