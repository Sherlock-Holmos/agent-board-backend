package com.holmes.todoservice.mapper;

import com.holmes.todoservice.entity.AgentRecommendation;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface AgentRecommendationMapper {

    @Insert("INSERT INTO agent_recommendation (plan_id, todo_id, start_at, end_at, reason, confidence, created_at) " +
            "VALUES (#{planId}, #{todoId}, #{startAt}, #{endAt}, #{reason}, #{confidence}, #{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AgentRecommendation recommendation);

    @Select("SELECT * FROM agent_recommendation WHERE plan_id=#{planId} ORDER BY start_at")
    List<AgentRecommendation> selectByPlanId(@Param("planId") Long planId);

    @Delete("DELETE FROM agent_recommendation WHERE plan_id=#{planId}")
    int deleteByPlanId(@Param("planId") Long planId);
}
