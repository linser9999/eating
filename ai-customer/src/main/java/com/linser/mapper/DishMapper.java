package com.linser.mapper;

import com.linser.entity.Dish;
import com.linser.pojo.entity.AddressBook;
import com.linser.vo.DishVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DishMapper {

    @Select("select name, price, description from dish")
    List<DishVO> getDish();

    @Select("select * from address_book where user_id = #{userId}")
    List<AddressBook> getAddressList(Long userId);
}
