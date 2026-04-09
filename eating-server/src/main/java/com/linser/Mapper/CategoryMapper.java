package com.linser.Mapper;

import com.github.pagehelper.Page;
import com.linser.dto.CategoryPageQueryDTO;
import com.linser.entity.Category;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CategoryMapper {

    /**
     * 插入分类
     * @param category
     */
    @Insert("insert into category (name, type, sort, status, create_time, update_time, create_user, update_user) " +
            "values (#{name}, #{type}, #{sort}, #{status}, #{createTime}, #{updateTime}, #{createUser}, #{updateUser})")
    void insert(Category category);

    /**
     * 更新分类
     * @param category
     */
    void update(Category category);

    /**
     * 根据 id 删除分类
     * @param id
     */
    @Delete("delete from category where id = #{id}")
    void deleteById(Long id);

    /**
     * 分页查询
     * @param categoryPageQueryDTO
     * @return
     */
    Page<Category> pageQuery(CategoryPageQueryDTO categoryPageQueryDTO);

    /**
     * 根据类型查询分类
     * @param type
     * @return
     */
    List<Category> list(Integer type);

    /**
     * 根据 id 查询分类
     * @param id
     * @return
     */
    @Select("select * from category where id = #{id}")
    Category selectById(Long id);


    /**
     * 根据类型和状态查询分类
     * @param type
     * @param status
     * @return
     */
    List<Category> listByTypeAndStatus(Integer type, Integer status);
}
