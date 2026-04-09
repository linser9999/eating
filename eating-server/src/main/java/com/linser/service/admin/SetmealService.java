package com.linser.service.admin;

import com.linser.dto.SetmealDTO;
import com.linser.dto.SetmealPageQueryDTO;
import com.linser.entity.Setmeal;
import com.linser.result.PageResult;

import java.util.List;

public interface SetmealService {

    void saveWithDish(SetmealDTO setmealDTO);

    void updateWithDish(SetmealDTO setmealDTO);

    void deleteBatch(String ids);

    SetmealDTO getByIdWithDish(Long id);

    List<Setmeal> list(Long categoryId);

    PageResult pageQuery(SetmealPageQueryDTO setmealPageQueryDTO);

    void updateStatus(Integer status, Long id);
}
