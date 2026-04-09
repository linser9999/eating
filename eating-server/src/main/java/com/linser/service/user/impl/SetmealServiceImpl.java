package com.linser.service.user.impl;

import com.linser.Mapper.CategoryMapper;
import com.linser.Mapper.SetmealDishMapper;
import com.linser.Mapper.SetmealMapper;
import com.linser.context.StatusConstant;
import com.linser.entity.Category;
import com.linser.entity.Setmeal;
import com.linser.entity.SetmealDish;
import com.linser.service.user.SetmealService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service("userSetmealServiceImpl")
@Slf4j
public class SetmealServiceImpl implements SetmealService {

    @Autowired
    private SetmealMapper setmealMapper;

    @Autowired
    private SetmealDishMapper setmealDishMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    /**
     * 根据分类 id 查询套餐
     *
     * @param categoryId
     * @return
     */
    @Override
    public List<Setmeal> list(Long categoryId) {
        // 查询启售的套餐
        List<Setmeal> setmealList = setmealMapper.listByCategoryIdAndStatus(categoryId, StatusConstant.ENABLE);

        // 填充分类名称
        for (Setmeal setmeal : setmealList) {
            if (setmeal.getCategoryId() != null) {
                Category category = categoryMapper.selectById(setmeal.getCategoryId());
                if (category != null) {
                    setmeal.setCategoryName(category.getName());
                }
            }
        }

        return setmealList;
    }

    /**
     * 根据套餐 id 查询包含的菜品
     *
     * @param id
     * @return
     */
    @Override
    public List<SetmealDish> getDishListBySetmealId(Long id) {
        return setmealDishMapper.selectBySetmealId(id);
    }
}
