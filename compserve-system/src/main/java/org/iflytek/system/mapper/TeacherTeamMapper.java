package org.iflytek.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import org.iflytek.system.domain.TeacherTeam;

public interface TeacherTeamMapper
{
    List<TeacherTeam> selectByTeamId(Long teamId);

    List<TeacherTeam> selectByTeamIds(@Param("teamIds") List<Long> teamIds);

    TeacherTeam selectBaseTeacherByPhone(String phone);

    int deleteByTeamId(Long teamId);

    int batchInsert(@Param("list") List<TeacherTeam> list);

    int insertBaseTeacher(TeacherTeam teacherTeam);

    int updateBaseTeacherByPhone(TeacherTeam teacherTeam);

    int deleteBaseTeacherByPhone(String phone);
}
