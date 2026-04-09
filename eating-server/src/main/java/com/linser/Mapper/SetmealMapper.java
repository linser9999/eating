package com.linser.Mapper;

import com.github.pagehelper.Page;
import com.linser.dto.SetmealPageQueryDTO;
import com.linser.entity.Setmeal;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface SetmealMapper {

    /**
     * 插入套餐
     * @param setmeal
     */
    void insert(Setmeal setmeal);

    /**
     * 更新套餐
     * @param setmeal
     */
    @Update("<script>" +
            "update setmeal" +
            "<set>" +
            "<if test='name != null'>name = #{name},</if>" +
            "<if test='categoryId != null'>category_id = #{categoryId},</if>" +
            "<if test='price != null'>price = #{price},</if>" +
            "<if test='image != null'>image = #{image},</if>" +
            "<if test='description != null'>description = #{description},</if>" +
            "<if test='status != null'>status = #{status},</if>" +
            "<if test='updateTime != null'>update_time = #{updateTime},</if>" +
            "<if test='updateUser != null'>update_user = #{updateUser},</if>" +
            "</set>" +
            "where id = #{id}" +
            "</script>")
    void update(Setmeal setmeal);

    /**
     * 根据 id 删除套餐
     * @param id
     */
    @Delete("delete from setmeal where id = #{id}")
    void deleteById(Long id);

    /**
     * 根据 id 查询套餐
     * @param id
     * @return
     */
    @Select("select * from setmeal where id = #{id}")
    Setmeal selectById(Long id);

    /**
     * 根据分类 id 查询套餐
     * @param categoryId
     * @return
     */
    List<Setmeal> list(Long categoryId);

    /**
     * 分页查询
     * @param setmealPageQueryDTO
     * @return
     */
    Page<Setmeal> pageQuery(SetmealPageQueryDTO setmealPageQueryDTO);

    /**
     * 根据分类 id 和状态查询套餐
     * @param categoryId
     * @param status
     * @return
     */
    List<Setmeal> listByCategoryIdAndStatus(Long categoryId, Integer status);

}
