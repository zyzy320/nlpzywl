package org.iflytek.system.service;

import java.util.List;
import java.util.Map;

import org.iflytek.system.domain.Competition;
import org.iflytek.system.domain.CompetitionRegister;

/**
 * 学生端竞赛报名相关服务
 */
public interface ICompetitionStudentService
{
    /**
     * 查询全部竞赛
     */
    List<Competition> selectAllCompetitions();

    /**
     * 分页查询竞赛
     *
     * @param pageNum  页码（从1开始）
     * @param pageSize 每页条数
     * @return 竞赛列表
     */
    List<Competition> selectCompetitionsByPage(Integer pageNum, Integer pageSize);

    /**
     * 分页查询竞赛（支持筛选）
     *
     * @param pageNum  页码（从1开始）
     * @param pageSize 每页条数
     * @param filters  筛选条件（keyword, type, level, status）
     * @return 竞赛列表
     */
    List<Competition> selectCompetitionsByPageAndFilters(Integer pageNum, Integer pageSize, Map<String, String> filters);

    /**
     * 获取竞赛的队伍列表
     *
     * @param competitionId 竞赛ID
     * @return 队伍列表（包含队伍ID、名称、成员数等信息）
     */
    List<Map<String, Object>> getCompetitionTeams(Long competitionId);

    /**
     * 报名竞赛：创建队伍或加入已有队伍，并生成报名记录和参赛记录
     *
     * @param competitionId 竞赛ID
     * @param teamId         队伍ID（如果为null则创建新队伍，否则加入已有队伍）
     * @param teamName       队伍名称（创建新队伍时必填）
     * @param teamMembers    队伍成员 JSON 串
     * @param userId         报名人用户ID
     * @return 报名记录
     */
    CompetitionRegister registerCompetition(Long competitionId, Long teamId, String teamName, String teamMembers, Long userId);

    /**
     * 提交材料
     *
     * @param registerId 报名ID
     * @param pptPath    PPT 路径
     * @param pdfPath    PDF 路径
     */
    void submitMaterials(Long registerId, String pptPath, String pdfPath);

    /**
     * 查询当前用户在某个竞赛下的报名状态
     *
     * @param competitionId 竞赛ID
     * @param userId        用户ID
     * @return 报名状态信息（是否已报名、队伍信息等）
     */
    Map<String, Object> getUserCompetitionStatus(Long competitionId, Long userId);

    /**
     * 查询已上传的参赛材料信息
     *
     * @param registerId 报名ID
     * @return 参赛材料信息（PPT路径、PDF路径、提交时间等）
     */
    Map<String, Object> getUploadedMaterials(Long registerId);

    /**
     * 查询当前用户最近N条报名记录
     *
     * @param userId 用户ID
     * @param limit  限制条数
     * @return 报名记录列表（包含竞赛名称、报名时间等）
     */
    List<Map<String, Object>> getRecentRegistrations(Long userId, Integer limit);

    /**
     * 取消报名
     *
     * @param registerId 报名ID
     * @param userId     操作用户ID
     * @return 是否成功
     */
    boolean cancelRegistration(Long registerId, Long userId);
}

