package com.holmes.todoservice.mapper;

import com.holmes.todoservice.entity.UserAvailability;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserAvailabilityMapper {

    @Select("SELECT * FROM user_availability WHERE user_id=#{userId} ORDER BY day_of_week, start_time")
    List<UserAvailability> selectByUserId(@Param("userId") Long userId);

    @Delete("DELETE FROM user_availability WHERE user_id=#{userId}")
    int deleteByUserId(@Param("userId") Long userId);

    @Insert("INSERT INTO user_availability (user_id, day_of_week, start_time, end_time, source, created_at, updated_at) " +
            "VALUES (#{userId}, #{dayOfWeek}, #{startTime}, #{endTime}, #{source}, #{createdAt}, #{updatedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(UserAvailability availability);
}
