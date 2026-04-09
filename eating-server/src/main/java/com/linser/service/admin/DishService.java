package com.linser.service.admin;

import com.linser.dto.DishDTO;
import com.linser.dto.DishPageQueryDTO;
import com.linser.entity.Dish;
import com.linser.result.PageResult;

import java.util.List;

public interface DishService {

    void saveWithFlavor(DishDTO dishDTO);

    void updateWithFlavor(DishDTO dishDTO);

    void deleteBatch(String ids);

    DishDTO getByIdWithFlavor(Long id);

    List<Dish> list(Long categoryId);

    PageResult pageQuery(DishPageQueryDTO dishPageQueryDTO);

    void updateStatus(Integer status, Long id);
}
