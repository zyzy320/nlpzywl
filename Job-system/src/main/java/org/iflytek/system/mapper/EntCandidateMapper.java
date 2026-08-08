package org.iflytek.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import org.iflytek.system.domain.EntCandidate;

/**
 * 候选人 Mapper 接口
 *
 * @author ruoyi
 */
public interface EntCandidateMapper
{
    /**
     * 列表查询，支持按 stage / applyJobId 过滤
     */
    public List<EntCandidate> selectEntCandidateList(EntCandidate candidate);

    /**
     * 按ID查询
     */
    public EntCandidate selectEntCandidateById(Long id);

    /**
     * 新增候选人（自增ID回填）
     */
    public int insertEntCandidate(EntCandidate candidate);

    /**
     * 按ID更新候选人（用于修改阶段等场景）
     */
    public int updateEntCandidate(EntCandidate candidate);

    /**
     * 按求职者简历与岗位查询已投递记录
     */
    public EntCandidate selectByCandidateDelivery(@Param("candidateUserId") Long candidateUserId,
                                                  @Param("candidateResumeId") Long candidateResumeId,
                                                  @Param("applyJobId") Long applyJobId);

    /**
     * 按求职者用户查询已投递的人才记录。
     */
    public List<EntCandidate> selectByCandidateUserId(@Param("candidateUserId") Long candidateUserId);
}
