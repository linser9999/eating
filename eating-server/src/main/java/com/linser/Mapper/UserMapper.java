package com.linser.Mapper;

import com.linser.entity.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;

@Mapper
public interface UserMapper {

    /**
     * 根据 openid 查询用户
     * @param openid
     * @return
     */
    @Select("select * from user where openid = #{openid}")
    User seleteByOpenId(String openid);

    /**
     * 插入用户
     * @param user
     */
    @Insert("insert into user (openid, name, phone, sex, id_number, avatar, create_time) " +
            "values (#{openid}, #{name}, #{phone}, #{sex}, #{idNumber}, #{avatar}, #{createTime})")
    void insert(User user);

    /**
     * 更新用户
     * @param user
     */
    @Update("<script>" +
            "update user" +
            "<set>" +
            "<if test='name != null'>name = #{name},</if>" +
            "<if test='phone != null'>phone = #{phone},</if>" +
            "<if test='sex != null'>sex = #{sex},</if>" +
            "<if test='idNumber != null'>id_number = #{idNumber},</if>" +
            "<if test='avatar != null'>avatar = #{avatar},</if>" +
            "</set>" +
            "where id = #{id}" +
            "</script>")
    void update(User user);

    /**
     * 根据 id 查询用户
     * @param id
     * @return
     */
    @Select("select * from user where id = #{id}")
    User getById(Long id);

    /**
     * 根据时间范围统计新增用户数
     * @param beginTime
     * @param endTime
     * @return
     */
    @Select("<script>" +
            "select count(*) from user " +
            "<where>" +
            "<if test='beginTime != null'>create_time &gt;= #{beginTime}</if>" +
            "<if test='endTime != null'>and create_time &lt;= #{endTime}</if>" +
            "</where>" +
            "</script>")
    Integer countByBeginTimeAndEndTime(LocalDateTime beginTime, LocalDateTime endTime);


    /**
     * 根据截止时间统计总用户数
     * @param endTime
     * @return
     */
    @Select("<script>" +
            "select count(*) from user " +
            "<where>" +
            "<if test='endTime != null'>create_time &lt;= #{endTime}</if>" +
            "</where>" +
            "</script>")
    Integer countByEndTime(LocalDateTime endTime);
}
