package com.holmes.todoservice.mapper;

import com.holmes.todoservice.entity.UserPreference;
import org.apache.ibatis.annotations.*;

import java.util.Optional;

@Mapper
public interface UserPreferenceMapper {

    @Select("SELECT * FROM user_preference WHERE user_id=#{userId}")
    Optional<UserPreference> selectByUserId(@Param("userId") Long userId);

    @Insert("INSERT INTO user_preference (user_id, timezone, work_hours, chronotype, energy_curve, default_task_duration, focus_block_minutes, preferred_contexts, created_at, updated_at) " +
            "VALUES (#{userId}, #{timezone}, #{workHours}, #{chronotype}, #{energyCurve}, #{defaultTaskDuration}, #{focusBlockMinutes}, #{preferredContexts}, #{createdAt}, #{updatedAt}) " +
            "ON DUPLICATE KEY UPDATE timezone=VALUES(timezone), work_hours=VALUES(work_hours), chronotype=VALUES(chronotype), energy_curve=VALUES(energy_curve), " +
            "default_task_duration=VALUES(default_task_duration), focus_block_minutes=VALUES(focus_block_minutes), preferred_contexts=VALUES(preferred_contexts), updated_at=VALUES(updated_at)")
    int upsert(UserPreference preference);
}
