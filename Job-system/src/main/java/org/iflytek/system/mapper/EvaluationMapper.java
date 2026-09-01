package org.iflytek.system.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.iflytek.system.domain.EvaluationDataset;
import org.iflytek.system.domain.EvaluationTask;

@Mapper
public interface EvaluationMapper {
    @Insert("INSERT INTO evaluation_dataset(dataset_code,dataset_name,version,raw_file_name,raw_file_path,raw_file_hash,gold_file_name,gold_file_path,gold_file_hash,sample_count,dev_count,regression_count,blind_count,status,validation_result,create_by) " +
            "VALUES(#{datasetCode},#{datasetName},#{version},#{rawFileName},#{rawFilePath},#{rawFileHash},#{goldFileName},#{goldFilePath},#{goldFileHash},#{sampleCount},#{devCount},#{regressionCount},#{blindCount},#{status},#{validationResult},#{createBy})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertDataset(EvaluationDataset dataset);

    @Select("SELECT id,dataset_code datasetCode,dataset_name datasetName,version,raw_file_name rawFileName,raw_file_path rawFilePath,raw_file_hash rawFileHash,gold_file_name goldFileName,gold_file_path goldFilePath,gold_file_hash goldFileHash,sample_count sampleCount,dev_count devCount,regression_count regressionCount,blind_count blindCount,status,validation_result validationResult,create_by createBy,create_time createTime,freeze_time freezeTime FROM evaluation_dataset WHERE id=#{id}")
    EvaluationDataset selectDataset(Long id);

    @Select("SELECT id,dataset_code datasetCode,dataset_name datasetName,version,raw_file_name rawFileName,gold_file_name goldFileName,sample_count sampleCount,dev_count devCount,regression_count regressionCount,blind_count blindCount,status,validation_result validationResult,create_by createBy,create_time createTime,freeze_time freezeTime FROM evaluation_dataset ORDER BY id DESC")
    List<Map<String, Object>> selectDatasets();

    @Update("UPDATE evaluation_dataset SET status='FROZEN',freeze_time=NOW() WHERE id=#{id} AND status='VALIDATED'")
    int freezeDataset(Long id);

    @Insert("INSERT INTO evaluation_task(task_code,task_name,dataset_id,dataset_split,task_type,algorithm_version,status,total_count,completed_count,success_count,failed_count,create_by) " +
            "VALUES(#{taskCode},#{taskName},#{datasetId},#{datasetSplit},#{taskType},#{algorithmVersion},#{status},0,0,0,0,#{createBy})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertTask(EvaluationTask task);

    @Select("SELECT id,task_code taskCode,task_name taskName,dataset_id datasetId,dataset_split datasetSplit,task_type taskType,algorithm_version algorithmVersion,status,total_count totalCount,completed_count completedCount,success_count successCount,failed_count failedCount,started_time startedTime,completed_time completedTime,duration_ms durationMs,error_message errorMessage,create_by createBy,create_time createTime FROM evaluation_task WHERE id=#{id}")
    EvaluationTask selectTask(Long id);

    @Select("SELECT t.id,t.task_code taskCode,t.task_name taskName,t.dataset_id datasetId,COALESCE(d.dataset_name,t.task_name) datasetName,t.dataset_split datasetSplit,t.task_type taskType,t.algorithm_version algorithmVersion,t.status,t.total_count totalCount,t.completed_count completedCount,t.success_count successCount,t.failed_count failedCount,t.started_time startedTime,t.completed_time completedTime,t.duration_ms durationMs,t.error_message errorMessage,t.create_time createTime FROM evaluation_task t LEFT JOIN evaluation_dataset d ON d.id=t.dataset_id ORDER BY t.id DESC LIMIT 100")
    List<Map<String, Object>> selectTasks();

    @Select("SELECT t.id,t.task_code taskCode,t.task_name taskName,t.dataset_id datasetId,COALESCE(d.dataset_name,t.task_name) datasetName,t.dataset_split datasetSplit,t.task_type taskType,t.algorithm_version algorithmVersion,t.status,t.total_count totalCount,t.completed_count completedCount,t.success_count successCount,t.failed_count failedCount,t.started_time startedTime,t.completed_time completedTime,t.duration_ms durationMs,t.error_message errorMessage,t.create_time createTime FROM evaluation_task t LEFT JOIN evaluation_dataset d ON d.id=t.dataset_id WHERE t.task_type=#{taskType} ORDER BY t.id DESC LIMIT 1")
    Map<String, Object> selectLatestTaskByType(@Param("taskType") String taskType);

    @Select("SELECT t.id,t.task_code taskCode,t.task_name taskName,t.dataset_id datasetId,COALESCE(d.dataset_name,t.task_name) datasetName,t.dataset_split datasetSplit,t.task_type taskType,t.algorithm_version algorithmVersion,t.status,t.total_count totalCount,t.completed_count completedCount,t.success_count successCount,t.failed_count failedCount,t.started_time startedTime,t.completed_time completedTime,t.duration_ms durationMs,t.error_message errorMessage,t.create_time createTime FROM evaluation_task t LEFT JOIN evaluation_dataset d ON d.id=t.dataset_id WHERE t.task_type=#{taskType} AND t.status='COMPLETED' ORDER BY t.id DESC LIMIT 1")
    Map<String, Object> selectLatestCompletedTaskByType(@Param("taskType") String taskType);

    @Select("SELECT t.id,t.task_code taskCode,t.task_name taskName,t.dataset_id datasetId,COALESCE(d.dataset_name,t.task_name) datasetName,t.dataset_split datasetSplit,t.task_type taskType,t.algorithm_version algorithmVersion,t.status,t.total_count totalCount,t.completed_count completedCount,t.success_count successCount,t.failed_count failedCount,t.started_time startedTime,t.completed_time completedTime,t.duration_ms durationMs,t.error_message errorMessage,t.create_time createTime FROM evaluation_task t LEFT JOIN evaluation_dataset d ON d.id=t.dataset_id WHERE t.id=#{taskId} AND t.task_type='RESUME_PARSE' AND t.status='COMPLETED'")
    Map<String, Object> selectCompletedResumeParseTask(@Param("taskId") Long taskId);

    @Insert("INSERT INTO evaluation_task(task_code,task_name,dataset_id,dataset_split,task_type,algorithm_version,status,total_count,completed_count,success_count,failed_count,create_by) " +
            "VALUES(#{taskCode},#{taskName},#{datasetId},#{datasetSplit},#{taskType},#{algorithmVersion},#{status},#{totalCount},#{completedCount},#{successCount},#{failedCount},#{createBy})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertTaskWithoutDataset(EvaluationTask task);

    @Update("UPDATE evaluation_task SET status='RUNNING',total_count=#{total},started_time=NOW() WHERE id=#{id}")
    int markTaskRunning(@Param("id") Long id, @Param("total") int total);

    @Update("UPDATE evaluation_task SET completed_count=#{completed},success_count=#{success},failed_count=#{failed} WHERE id=#{id}")
    int updateTaskProgress(@Param("id") Long id, @Param("completed") int completed, @Param("success") int success, @Param("failed") int failed);

    @Update("UPDATE evaluation_task SET status='COMPLETED',completed_count=total_count,success_count=#{success},failed_count=#{failed},completed_time=NOW(),duration_ms=#{duration} WHERE id=#{id}")
    int markTaskCompleted(@Param("id") Long id, @Param("success") int success, @Param("failed") int failed, @Param("duration") long duration);

    @Update("UPDATE evaluation_task SET status='FAILED',completed_time=NOW(),duration_ms=#{duration},error_message=#{message} WHERE id=#{id}")
    int markTaskFailed(@Param("id") Long id, @Param("duration") long duration, @Param("message") String message);

    @Insert("INSERT INTO evaluation_result(task_id,sample_id,dataset_split,job_category,prediction_json,comparison_json,passed,error_field_count,execution_status,duration_ms,error_message) " +
            "VALUES(#{taskId},#{sampleId},#{split},#{category},#{prediction},#{comparison},#{passed},#{errorCount},#{status},#{duration},#{errorMessage})")
    int insertResult(Map<String, Object> result);

    @Insert("INSERT INTO evaluation_resume_parse_result(task_id,file_name,parse_status,duration_ms,real_name,phone,email,city,job_intent,education_level,school,major,education_experience,work_years,work_experience_count,work_experience,project_count,project_experience,stability_score,stability_level,stability_evidence,skills,parsed_json,gold_json,comparison_json,passed,field_accuracy,error_field_count,error_message) " +
            "VALUES(#{taskId},#{fileName},#{parseStatus},#{durationMs},#{realName},#{phone},#{email},#{city},#{jobIntent},#{educationLevel},#{school},#{major},#{educationExperience},#{workYears},#{workExperienceCount},#{workExperience},#{projectCount},#{projectExperience},#{stabilityScore},#{stabilityLevel},#{stabilityEvidence},#{skills},#{parsedJson},#{goldJson},#{comparisonJson},#{passed},#{fieldAccuracy},#{errorCount},#{errorMessage})")
    int insertResumeParseResult(Map<String, Object> result);

    @Select("SELECT file_name fileName,parse_status parseStatus,duration_ms durationMs,real_name realName,job_intent jobIntent,education_level educationLevel,school,major,education_experience educationExperience,work_years workYears,work_experience workExperience,project_experience projectExperience,skills,parsed_json parsedJson,gold_json goldJson,comparison_json comparisonJson,passed,field_accuracy fieldAccuracy,error_field_count errorCount,error_message errorMessage FROM evaluation_resume_parse_result WHERE task_id=#{taskId} ORDER BY id")
    List<Map<String, Object>> selectResumeParseResults(Long taskId);

    @Insert("INSERT INTO evaluation_job_match_history(history_code,resume_task_id,jd_task_id,algorithm_version,threshold_value,total_count,resume_count,job_count,matched_count,average_score,match_rate,create_by) " +
            "VALUES(#{historyCode},#{resumeTaskId},#{jdTaskId},#{algorithmVersion},#{threshold},#{total},#{resumeCount},#{jobCount},#{matchedCount},#{averageScore},#{matchRate},#{createBy})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertJobMatchHistory(Map<String, Object> history);

    @Insert("INSERT INTO evaluation_job_match_detail(history_id,sample_id,dataset_split,resume_name,resume_target_position,job_title,skill_match_score,role_match_score,predicted_match,matched_skill_count,required_skill_count,match_reason,role_match_reason,resume_skills,required_skills,matched_skills,missing_skills,job_description) " +
            "VALUES(#{historyId},#{sampleId},#{datasetSplit},#{resumeName},#{resumeTargetPosition},#{jobTitle},#{skillMatchScore},#{roleMatchScore},#{predictedMatch},#{matchedSkillCount},#{requiredSkillCount},#{matchReason},#{roleMatchReason},#{resumeSkills},#{requiredSkills},#{matchedSkills},#{missingSkills},#{jobDescription})")
    int insertJobMatchDetail(Map<String, Object> detail);

    @Select("SELECT h.id,h.history_code historyCode,h.resume_task_id resumeTaskId,h.jd_task_id jdTaskId,h.algorithm_version algorithmVersion,h.threshold_value thresholdValue,h.total_count totalCount,h.resume_count resumeCount,h.job_count jobCount,h.matched_count matchedCount,h.average_score averageScore,h.match_rate matchRate,h.create_by createBy,h.create_time createTime,rt.task_name resumeTaskName,jt.task_name jdTaskName " +
            "FROM evaluation_job_match_history h LEFT JOIN evaluation_task rt ON rt.id=h.resume_task_id LEFT JOIN evaluation_task jt ON jt.id=h.jd_task_id WHERE h.create_by=#{createBy} ORDER BY h.id DESC LIMIT #{limit}")
    List<Map<String, Object>> selectJobMatchHistories(@Param("createBy") String createBy, @Param("limit") int limit);

    @Select("SELECT h.id,h.history_code historyCode,h.resume_task_id resumeTaskId,h.jd_task_id jdTaskId,h.algorithm_version algorithmVersion,h.threshold_value thresholdValue,h.total_count totalCount,h.resume_count resumeCount,h.job_count jobCount,h.matched_count matchedCount,h.average_score averageScore,h.match_rate matchRate,h.create_by createBy,h.create_time createTime,rt.task_name resumeTaskName,jt.task_name jdTaskName " +
            "FROM evaluation_job_match_history h LEFT JOIN evaluation_task rt ON rt.id=h.resume_task_id LEFT JOIN evaluation_task jt ON jt.id=h.jd_task_id WHERE h.id=#{id} AND h.create_by=#{createBy}")
    Map<String, Object> selectJobMatchHistory(@Param("id") Long id, @Param("createBy") String createBy);

    @Select("SELECT sample_id sampleId,dataset_split datasetSplit,resume_name resumeName,resume_target_position resumeTargetPosition,job_title jobTitle,skill_match_score score,skill_match_score skillMatchScore,role_match_score roleMatchScore,predicted_match predictedMatch,matched_skill_count matchedSkillCount,required_skill_count requiredSkillCount,match_reason matchReason,role_match_reason roleMatchReason,resume_skills resumeSkills,required_skills requiredSkills,matched_skills matchedSkills,missing_skills missingSkills,job_description jobDescription FROM evaluation_job_match_detail WHERE history_id=#{historyId} ORDER BY id")
    List<Map<String, Object>> selectJobMatchDetails(Long historyId);

    @Delete("DELETE FROM evaluation_job_match_history WHERE id=#{id} AND create_by=#{createBy}")
    int deleteJobMatchHistory(@Param("id") Long id, @Param("createBy") String createBy);

    @Insert("INSERT INTO evaluation_metric(task_id,metric_scope,group_name,metric_name,metric_value,precision_value,recall_value,f1_value,correct_count,evaluated_count,tp_count,fp_count,fn_count,threshold_value,passed) " +
            "VALUES(#{taskId},#{scope},#{groupName},#{metricName},#{metricValue},#{precision},#{recall},#{f1},#{correct},#{evaluated},#{tp},#{fp},#{fn},#{threshold},#{passed})")
    int insertMetric(Map<String, Object> metric);

    @Select("SELECT metric_scope metricScope,group_name groupName,metric_name metricName,metric_value metricValue,precision_value precisionValue,recall_value recallValue,f1_value f1Value,correct_count correctCount,evaluated_count evaluatedCount,tp_count tpCount,fp_count fpCount,fn_count fnCount,threshold_value thresholdValue,passed FROM evaluation_metric WHERE task_id=#{taskId} ORDER BY id")
    List<Map<String, Object>> selectMetrics(Long taskId);

    @Select("SELECT sample_id sampleId,dataset_split datasetSplit,job_category jobCategory,passed,error_field_count errorFieldCount,execution_status executionStatus,duration_ms durationMs,error_message errorMessage,comparison_json comparisonJson,prediction_json predictionJson FROM evaluation_result WHERE task_id=#{taskId} AND (passed=0 OR execution_status='FAILED') ORDER BY error_field_count DESC,id LIMIT 100")
    List<Map<String, Object>> selectErrorResults(Long taskId);

    @Select("SELECT sample_id sampleId,dataset_split datasetSplit,job_category jobCategory,passed,error_field_count errorFieldCount,execution_status executionStatus,duration_ms durationMs,error_message errorMessage,comparison_json comparisonJson,prediction_json predictionJson FROM evaluation_result WHERE task_id=#{taskId} ORDER BY id")
    List<Map<String, Object>> selectResults(Long taskId);

    @Delete("DELETE FROM evaluation_metric WHERE task_id=#{taskId}")
    int deleteMetrics(Long taskId);

    @Delete("DELETE FROM evaluation_result WHERE task_id=#{taskId}")
    int deleteResults(Long taskId);

    @Delete("DELETE FROM evaluation_resume_parse_result WHERE task_id=#{taskId}")
    int deleteResumeParseResults(Long taskId);

    @Delete("DELETE FROM evaluation_task WHERE id=#{taskId}")
    int deleteTask(Long taskId);
}
