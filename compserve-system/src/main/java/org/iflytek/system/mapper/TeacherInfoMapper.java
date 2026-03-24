package org.iflytek.system.mapper;

import org.iflytek.system.domain.TeacherInfo;

/**
 * 教师扩展信息 Mapper
 */
public interface TeacherInfoMapper {

    /**
     * 根据教师ID（sys_user.user_id）查询教师扩展信息
     */
    TeacherInfo selectByTeacherId(Long teacherId);

    /**
     * 新增教师扩展信息
     */
    int insertTeacherInfo(TeacherInfo teacherInfo);

    /**
     * 更新教师扩展信息
     */
    int updateTeacherInfo(TeacherInfo teacherInfo);
}
