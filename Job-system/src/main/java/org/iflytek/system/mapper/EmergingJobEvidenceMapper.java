package org.iflytek.system.mapper;

import java.util.List;
import org.iflytek.system.domain.EmergingJobEvidence;

public interface EmergingJobEvidenceMapper
{
    List<EmergingJobEvidence> selectByClusterId(Long clusterId);
}
