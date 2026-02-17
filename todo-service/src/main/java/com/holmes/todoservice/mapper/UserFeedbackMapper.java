package com.holmes.todoservice.mapper;

import com.holmes.todoservice.entity.UserFeedback;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserFeedbackMapper {

    @Insert("INSERT INTO user_feedback (user_id, todo_id, plan_id, action, reason, rating, created_at) " +
            "VALUES (#{userId}, #{todoId}, #{planId}, #{action}, #{reason}, #{rating}, #{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(UserFeedback feedback);

    @Select("SELECT * FROM user_feedback WHERE user_id=#{userId} ORDER BY created_at DESC")
    List<UserFeedback> selectByUserId(@Param("userId") Long userId);
}
