package com.holmes.todoservice.mapper;

import com.holmes.todoservice.entity.UserProfileRecent;
import org.apache.ibatis.annotations.*;

import java.util.Optional;

@Mapper
public interface UserProfileRecentMapper {

    @Select("SELECT * FROM user_profile_recent WHERE user_id=#{userId}")
    Optional<UserProfileRecent> selectByUserId(@Param("userId") Long userId);

        @Insert("INSERT INTO user_profile_recent (user_id, timezone, work_hours, chronotype, energy_curve, default_task_duration, focus_block_minutes, summary, created_at, updated_at) " +
            "VALUES (#{userId}, #{timezone}, #{workHours}, #{chronotype}, #{energyCurve}, #{defaultTaskDuration}, #{focusBlockMinutes}, #{summary}, #{createdAt}, #{updatedAt}) " +
            "ON DUPLICATE KEY UPDATE timezone=VALUES(timezone), work_hours=VALUES(work_hours), chronotype=VALUES(chronotype), energy_curve=VALUES(energy_curve), " +
            "default_task_duration=VALUES(default_task_duration), focus_block_minutes=VALUES(focus_block_minutes), summary=VALUES(summary), updated_at=VALUES(updated_at)")
    int upsert(UserProfileRecent profile);
}
