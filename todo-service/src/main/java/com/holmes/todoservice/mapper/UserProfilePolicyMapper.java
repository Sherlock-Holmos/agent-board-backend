package com.holmes.todoservice.mapper;

import com.holmes.todoservice.entity.UserProfilePolicy;
import org.apache.ibatis.annotations.*;

import java.util.Optional;

@Mapper
public interface UserProfilePolicyMapper {

    @Select("SELECT * FROM user_profile_policy WHERE user_id=#{userId}")
    Optional<UserProfilePolicy> selectByUserId(@Param("userId") Long userId);

    @Insert("INSERT INTO user_profile_policy (user_id, base_weight, recent_weight, created_at, updated_at) " +
            "VALUES (#{userId}, #{baseWeight}, #{recentWeight}, #{createdAt}, #{updatedAt}) " +
            "ON DUPLICATE KEY UPDATE base_weight=VALUES(base_weight), recent_weight=VALUES(recent_weight), updated_at=VALUES(updated_at)")
    int upsert(UserProfilePolicy policy);
}
