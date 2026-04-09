package com.linser.service.admin;

import com.linser.dto.CategoryDTO;
import com.linser.dto.CategoryPageQueryDTO;
import com.linser.entity.Category;
import com.linser.result.PageResult;

import java.util.List;

public interface CategoryService {

    void save(CategoryDTO categoryDTO);

    void update(CategoryDTO categoryDTO);

    void updateStatus(Integer status, Long id);

    void deleteById(Long id);

    PageResult pageQuery(CategoryPageQueryDTO categoryPageQueryDTO);

    List<Category> list(Integer type);
}
