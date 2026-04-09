package com.linser.service.user.impl;

import cn.hutool.core.bean.BeanUtil;
import com.linser.Mapper.CategoryMapper;
import com.linser.Mapper.DishFlavorMapper;
import com.linser.Mapper.DishMapper;
import com.linser.context.StatusConstant;
import com.linser.entity.Category;
import com.linser.entity.Dish;
import com.linser.entity.DishFlavor;
import com.linser.service.user.DishService;
import com.linser.vo.DishVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service("userDishServiceImpl")
@Slf4j
public class DishServiceImpl implements DishService {

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private DishFlavorMapper dishFlavorMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    /**
     * 根据分类 id 查询菜品
     *
     * @param categoryId
     * @return
     */
    @Override
    public List<DishVO> list(Long categoryId) {

        /**
         * 方法一：
         * 分部查询
         * 先查改套餐的菜再根据菜查询相关口味
         */
        // // 查询菜品列表（只查询启售的菜品）
        // List<Dish> dishList = dishMapper.listByCategoryIdAndStatus(categoryId, StatusConstant.ENABLE);
        //
        // // 转换为 DishVO 并填充口味和分类名称
        // return dishList.stream()
        //         .map(dish -> {
        //             DishVO dishVO = BeanUtil.copyProperties(dish, DishVO.class);
        //
        //             // 查询菜品口味
        //             List<DishFlavor> flavors = dishFlavorMapper.selectByDishId(dish.getId());
        //             dishVO.setFlavors(flavors);
        //
        //             // 设置分类名称
        //             if (dish.getCategoryId() != null) {
        //                 Category category = categoryMapper.selectById(dish.getCategoryId());
        //                 if (category != null) {
        //                     dishVO.setCategoryName(category.getName());
        //                 }
        //             }
        //
        //             return dishVO;
        //         })
        //         .collect(Collectors.toList());

        /**
         * 方法二：
         * 多表联查： 1对多
         */
        List<Dish> dishList = dishMapper.listByCategoryIdAndStatus(categoryId, StatusConstant.ENABLE);
        return dishList.stream()
                .map(dish -> {
                    DishVO dishVO = BeanUtil.copyProperties(dish, DishVO.class);

                    return dishVO;
                })
                .collect(Collectors.toList());

    }
}
