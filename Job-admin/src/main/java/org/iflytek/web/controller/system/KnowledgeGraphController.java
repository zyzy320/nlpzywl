package org.iflytek.web.controller.system;

import org.iflytek.common.core.domain.AjaxResult;
import org.iflytek.system.repository.JobNodeRepository;
import org.iflytek.system.repository.SkillNodeRepository;
import org.iflytek.system.service.graph.KnowledgeGraphQueryService;
import org.iflytek.system.service.graph.KnowledgeGraphSyncService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Arrays;
import java.util.Map;

/**
 * 知识图谱控制器
 * 提供图谱同步触发 + 三端图谱查询 API
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/knowledge-graph")
@ConditionalOnProperty(prefix = "spring.neo4j", name = "enabled", havingValue = "true", matchIfMissing = true)
public class KnowledgeGraphController {

    @Autowired
    private KnowledgeGraphSyncService syncService;

    @Autowired
    private KnowledgeGraphQueryService queryService;

    @Autowired
    private JobNodeRepository jobNodeRepository;

    @Autowired
    private SkillNodeRepository skillNodeRepository;

    // ==================== 图谱同步 ====================

    /**
     * 触发全量同步（管理员操作）
     */
    @PostMapping("/sync/full")
    @PreAuthorize("@ss.hasAnyRoles('admin,sys_admin,comp_admin')")
    public AjaxResult fullSync() {
        Map<String, Object> result = syncService.fullSync();
        return AjaxResult.success(result);
    }

    /** 清空图谱数据 */
    @PostMapping("/sync/clear")
    @PreAuthorize("@ss.hasAnyRoles('admin,sys_admin,comp_admin')")
    public AjaxResult clearGraph() {
        syncService.clearGraph();
        return AjaxResult.success("已清空");
    }

    /**
     * 触发单个岗位同步
     */
    @PostMapping("/sync/job/{jobId}")
    @PreAuthorize("@ss.hasAnyRoles('admin,sys_admin,comp_admin')")
    public AjaxResult syncSingle(@PathVariable Long jobId) {
        syncService.syncSingleJob(jobId);
        return AjaxResult.success("岗位 " + jobId + " 已同步");
    }

    /**
     * 从图谱删除单个岗位
     */
    @DeleteMapping("/sync/job/{jobId}")
    @PreAuthorize("@ss.hasAnyRoles('admin,sys_admin,comp_admin')")
    public AjaxResult deleteFromGraph(@PathVariable Long jobId) {
        syncService.deleteJobFromGraph(jobId);
        return AjaxResult.success("已删除");
    }

    // ==================== 求职者端 ====================

    /**
     * 根据技能推荐岗位（带匹配详情）
     */
    @GetMapping("/jobseeker/recommend")
    public AjaxResult recommendBySkills(@RequestParam List<String> skills,
                                         @RequestParam(defaultValue = "20") int limit) {
        return AjaxResult.success(queryService.recommendJobs(skills, limit));
    }

    /**
     * 查询相似岗位
     */
    @GetMapping("/jobseeker/similar-jobs/{jobId}")
    public AjaxResult similarJobs(@PathVariable Long jobId,
                                   @RequestParam(defaultValue = "10") int limit) {
        return AjaxResult.success(jobNodeRepository.findSimilarJobs(jobId, limit));
    }

    /**
     * 技能差距分析
     */
    @PostMapping("/jobseeker/skill-gap/{jobId}")
    public AjaxResult skillGap(@RequestParam List<String> mySkills,
                                @PathVariable Long jobId) {
        return AjaxResult.success(queryService.skillGapAnalysis(mySkills, jobId));
    }

    /**
     * 技能共现查询（学会A的人通常也会B）
     */
    @GetMapping("/jobseeker/co-skills/{skillName}")
    public AjaxResult coOccurringSkills(@PathVariable String skillName,
                                         @RequestParam(defaultValue = "10") int limit) {
        return AjaxResult.success(skillNodeRepository.findCoOccurringSkills(skillName, limit));
    }

    /**
     * 互补技能查询
     */
    @GetMapping("/jobseeker/complementary-skills/{skillName}")
    public AjaxResult complementarySkills(@PathVariable String skillName,
                                           @RequestParam(defaultValue = "10") int limit) {
        return AjaxResult.success(skillNodeRepository.findComplementarySkills(skillName, limit));
    }

    // ==================== 企业端 ====================

    /**
     * 竞品分析
     */
    @GetMapping("/company/competitors")
    public AjaxResult competitorAnalysis(@RequestParam String companyName,
                                          @RequestParam(defaultValue = "10") int limit) {
        return AjaxResult.success(queryService.competitorAnalysis(companyName, limit));
    }

    // ==================== 管理员端 ====================

    /**
     * 热门技能排行
     */
    @GetMapping("/admin/top-skills")
    @PreAuthorize("@ss.hasAnyRoles('admin,sys_admin,comp_admin,candidate,student')")
    public AjaxResult topSkills(@RequestParam(defaultValue = "50") int limit) {
        return AjaxResult.success(queryService.topSkills(limit));
    }

    /**
     * 城市岗位分布
     */
    @GetMapping("/admin/city-distribution")
    @PreAuthorize("@ss.hasAnyRoles('admin,sys_admin,comp_admin,candidate,student')")
    public AjaxResult cityDistribution() {
        return AjaxResult.success(queryService.cityDistribution());
    }

    /**
     * 图谱全局统计
     */
    @GetMapping("/admin/stats")
    @PreAuthorize("@ss.hasAnyRoles('admin,sys_admin,comp_admin,candidate,student')")
    public AjaxResult graphStats() {
        return AjaxResult.success(queryService.graphStats());
    }

    /**
     * 完整图谱数据（ECharts 格式：nodes + links + categories）
     */
    @GetMapping("/admin/graph")
    @PreAuthorize("@ss.hasAnyRoles('admin,sys_admin,comp_admin,candidate,student')")
    public AjaxResult fullGraph(
            @RequestParam(defaultValue = "position,skill,company,industry") String categories,
            @RequestParam(defaultValue = "200") int positionLimit,
            @RequestParam(defaultValue = "false") boolean showAll,
            @RequestParam(required = false) String focusJobId,
            @RequestParam(required = false) String skills,
            @RequestParam(required = false) String jobLevel) {
        List<String> catList = List.of(categories.split(","));
        List<String> skillList = skills == null || skills.isBlank() ? List.of()
                : Arrays.stream(skills.split(",")).map(String::trim).filter(value -> !value.isEmpty()).toList();
        return AjaxResult.success(queryService.fullGraph(catList, positionLimit, showAll, focusJobId, skillList, jobLevel));
    }

    /**
     * 岗位搜索（输入关键词，返回匹配岗位及关联技能）
     */
    @GetMapping("/admin/search")
    @PreAuthorize("@ss.hasAnyRoles('admin,sys_admin,comp_admin,candidate,student')")
    public AjaxResult search(@RequestParam String keyword,
                              @RequestParam(defaultValue = "20") int limit,
                              @RequestParam(required = false) String jobLevel) {
        return AjaxResult.success(queryService.searchJobs(keyword, limit, jobLevel));
    }

    /**
     * 技能搜索（输入关键词，返回匹配技能及关联岗位）
     */
    @GetMapping("/admin/search-skill")
    @PreAuthorize("@ss.hasAnyRoles('admin,sys_admin,comp_admin,candidate,student')")
    public AjaxResult searchSkill(@RequestParam String keyword,
                                   @RequestParam(defaultValue = "20") int limit) {
        return AjaxResult.success(queryService.searchSkills(keyword, limit));
    }

    /**
     * 查询图谱节点详情
     */
    @GetMapping("/admin/node-detail")
    @PreAuthorize("@ss.hasAnyRoles('admin,sys_admin,comp_admin,candidate,student')")
    public AjaxResult nodeDetail(@RequestParam String category,
                                 @RequestParam String key) {
        return AjaxResult.success(queryService.nodeDetail(category, key));
    }
}
