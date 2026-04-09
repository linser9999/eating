package com.linser.Mapper;

import com.github.pagehelper.Page;
import com.linser.dto.DishPageQueryDTO;
import com.linser.entity.Dish;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface DishMapper {

    /**
     * 插入菜品
     * @param dish
     */
    @Insert("insert into dish (name, category_id, price, image, description, status, create_time, update_time, create_user, update_user) " +
            "values (#{name}, #{categoryId}, #{price}, #{image}, #{description}, #{status}, #{createTime}, #{updateTime}, #{createUser}, #{updateUser})")
    void insert(Dish dish);

    /**
     * 更新菜品
     * @param dish
     */
    void update(Dish dish);

    /**
     * 根据 id 删除菜品
     * @param id
     */
    @Delete("delete from dish where id = #{id}")
    void deleteById(Long id);

    /**
     * 根据 id 查询菜品
     * @param id
     * @return
     */
    Dish selectById(Long id);

    /**
     * 根据分类 id 查询菜品
     * @param categoryId
     * @return
     */
    List<Dish> list(Long categoryId);

    /**
     * 分页查询
     * @param dishPageQueryDTO
     * @return
     */
    Page<Dish> pageQuery(DishPageQueryDTO dishPageQueryDTO);

    /**
     * 根据分类 id 和状态查询菜品
     * @param categoryId
     * @param status
     * @return
     */
    List<Dish> listByCategoryIdAndStatus(Long categoryId, Integer status);
}
