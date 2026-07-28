package org.iflytek.system.mapper;

import java.util.List;
import org.iflytek.system.domain.EntCandidateRemark;

/**
 * 候选人评价 Mapper 接口
 *
 * @author ruoyi
 */
public interface EntCandidateRemarkMapper
{
    /**
     * 按候选人ID查询评价列表（按时间倒序）
     */
    public List<EntCandidateRemark> selectByCandidateId(Long candidateId);

    /**
     * 新增评价（自增ID回填）
     */
    public int insertEntCandidateRemark(EntCandidateRemark remark);
}