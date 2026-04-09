
package com.linser.service.user.impl;

import com.linser.Mapper.CategoryMapper;
import com.linser.context.StatusConstant;
import com.linser.entity.Category;
import com.linser.service.user.CategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service("userCategoryServiceImpl")
@Slf4j
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    /**
     * 根据类型查询分类
     *
     * @param type
     * @return
     */
    @Override
    public List<Category> list(Integer type) {
        // 查询启用的分类
        List<Category> categoryList = categoryMapper.listByTypeAndStatus(type, StatusConstant.ENABLE);
        return categoryList;
    }
}