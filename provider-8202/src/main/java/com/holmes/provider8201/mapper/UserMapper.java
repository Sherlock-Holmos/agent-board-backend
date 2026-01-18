package com.holmes.provider8201.mapper;

import com.holmes.provider8201.entity.UserEntity;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

@Mapper
public interface UserMapper {

    /**
     * 插入新用户
     *
     * @param user 用户实体
     */
    @Insert("INSERT INTO user(name, email, phone, password, create_time, update_time) " +
            "VALUES(#{name}, #{email}, #{phone}, #{password}, #{createTime}, #{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    void insert(UserEntity user);

    /**
     * 根据ID删除用户
     *
     * @param id 用户ID
     */
    @Delete("DELETE FROM user WHERE id = #{id}")
    void deleteById(@Param("id") Long id);

    /**
     * 更新用户信息
     *
     * @param user 用户实体
     */
    @Update("UPDATE user SET " +
            "name = #{name}, " +
            "email = #{email}, " +
            "phone = #{phone}, " +
            "password = #{password}, " +
            "update_time = #{updateTime} " +
            "WHERE id = #{id}")
    void update(UserEntity user);

    /**
     * 根据ID查询用户
     *
     * @param id 用户ID
     * @return 用户实体（Optional包装）
     */
    @Select("SELECT id, name, email, phone, password, create_time, update_time FROM user WHERE id = #{id}")
    @Results(id = "userResultMap", value = {
            @Result(column = "id", property = "id"),
            @Result(column = "name", property = "name"),
            @Result(column = "email", property = "email"),
            @Result(column = "phone", property = "phone"),
            @Result(column = "password", property = "password"),
            @Result(column = "create_time", property = "createTime"),
            @Result(column = "update_time", property = "updateTime")
    })
    Optional<UserEntity> findById(@Param("id") Long id);


    /**     * 根据用户名查询用户
     *
     * @param name 用户名
     * @return 用户实体（Optional包装）
     */
    @Select("SELECT id, name, email, phone, password, create_time, update_time FROM user WHERE name = #{name}")
    @ResultMap("userResultMap")
    // 复用上面的结果映射
    Optional<UserEntity> findByName(@Param("name") String name);

    /**
     * 根据邮箱查询用户
     *
     * @param email 邮箱
     * @return 用户实体（Optional包装）
     */
    @Select("SELECT id, name, email, phone, password, create_time, update_time FROM user WHERE email = #{email}")
    @ResultMap("userResultMap")
    // 复用上面的结果映射
    Optional<UserEntity> findByEmail(@Param("email") String email);

    /**
     * 查询所有用户
     *
     * @return 用户列表
     */
    @Select("SELECT id, name, email, phone, password, create_time, update_time FROM user ORDER BY id DESC")
    @ResultMap("userResultMap")
    List<UserEntity> findAll();

    /**
     * 根据邮箱或用户名查询用户
     * @param emailOrName 邮箱地址或用户名
     * @return 用户列表
     */
    @Select("SELECT id, name, email, phone, password, create_time, update_time FROM user " +
            "WHERE email = #{emailOrName} OR name = #{emailOrName}")
    @ResultMap("userResultMap")
    Optional<UserEntity> findByEmailOrName(@Param("emailOrName") String emailOrName);

    /**
     * 分页查询用户
     *
     * @param offset 偏移量
     * @param limit  每页数量
     * @return 用户列表
     */
    @Select("SELECT id, name, email, phone, password, create_time, update_time FROM user ORDER BY id DESC LIMIT #{offset}, #{limit}")
    @ResultMap("userResultMap")
    List<UserEntity> findPage(@Param("offset") int offset, @Param("limit") int limit);

    /**
     * 统计用户总数
     *
     * @return 用户总数
     */
    @Select("SELECT COUNT(*) FROM user")
    int count();

    /**
     * 根据ID检查用户是否存在
     *
     * @param id 用户ID
     * @return 是否存在
     */
    @Select("SELECT COUNT(*) FROM user WHERE id = #{id}")
    boolean existsById(@Param("id") Long id);

    /**
     * 根据邮箱检查用户是否存在
     *
     * @param email 邮箱
     * @return 是否存在
     */
    @Select("SELECT COUNT(*) FROM user WHERE email = #{email}")
    boolean existsByEmail(@Param("email") String email);

    /**
     * 根据手机号检查用户是否存在
     *
     * @param phone 手机号
     * @return 是否存在
     */
    @Select("SELECT COUNT(*) FROM user WHERE phone = #{phone}")
    boolean existsByPhone(@Param("phone") String phone);
}