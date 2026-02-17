package com.holmes.todoservice.mapper;

import com.holmes.todoservice.entity.AgentPlan;
import org.apache.ibatis.annotations.*;

import java.time.LocalDate;
import java.util.Optional;

@Mapper
public interface AgentPlanMapper {

    @Insert("INSERT INTO agent_plan (user_id, plan_date, plan_json, score, version, created_at, updated_at) " +
            "VALUES (#{userId}, #{planDate}, #{planJson}, #{score}, #{version}, #{createdAt}, #{updatedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AgentPlan plan);

    @Select("SELECT * FROM agent_plan WHERE user_id=#{userId} AND plan_date=#{planDate} ORDER BY version DESC, id DESC LIMIT 1")
    Optional<AgentPlan> selectLatest(@Param("userId") Long userId, @Param("planDate") LocalDate planDate);
}
