package com.linser.service.admin.impl;

import cn.hutool.core.bean.BeanUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.linser.Mapper.DishFlavorMapper;
import com.linser.Mapper.DishMapper;
import com.linser.context.BaseContext;
import com.linser.dto.DishDTO;
import com.linser.dto.DishPageQueryDTO;
import com.linser.entity.Dish;
import com.linser.entity.DishFlavor;
import com.linser.result.PageResult;
import com.linser.service.admin.DishService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
@Slf4j
public class DishServiceImpl implements DishService {

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private DishFlavorMapper dishFlavorMapper;

    /**
     * 新增菜品（含口味）
     *
     * @param dishDTO
     */
    @Override
    @Transactional
    public void saveWithFlavor(DishDTO dishDTO) {
        // 拷贝属性到 Dish 对象
        Dish dish = BeanUtil.copyProperties(dishDTO, Dish.class);

        // 获取当前用户 ID
        Long currentId = BaseContext.getCurrentId();
        dish.setCreateUser(currentId);
        dish.setUpdateUser(currentId);

        // 设置时间
        dish.setCreateTime(LocalDateTime.now());
        dish.setUpdateTime(LocalDateTime.now());

        // 插入菜品
        dishMapper.insert(dish);

        // 获取生成的菜品 ID
        Long dishId = dish.getId();

        // 插入口味
        List<DishFlavor> flavors = dishDTO.getFlavors();
        if (flavors != null && !flavors.isEmpty()) {
            for (DishFlavor flavor : flavors) {
                flavor.setDishId(dishId);
                dishFlavorMapper.insert(flavor);
            }
        }
    }

    /**
     * 修改菜品（含口味）
     *
     * @param dishDTO
     */
    @Override
    @Transactional
    public void updateWithFlavor(DishDTO dishDTO) {
        // 更新菜品基本信息
        Dish dish = BeanUtil.copyProperties(dishDTO, Dish.class);

        // 获取当前用户 ID
        Long currentId = BaseContext.getCurrentId();
        dish.setUpdateUser(currentId);

        // 设置更新时间
        dish.setUpdateTime(LocalDateTime.now());

        dishMapper.update(dish);

        // 删除原有口味
        dishFlavorMapper.deleteByDishId(dishDTO.getId());

        // 插入新口味
        List<DishFlavor> flavors = dishDTO.getFlavors();
        if (flavors != null && !flavors.isEmpty()) {
            for (DishFlavor flavor : flavors) {
                flavor.setDishId(dishDTO.getId());
                dishFlavorMapper.insert(flavor);
            }
        }
    }

    /**
     * 批量删除菜品
     *
     * @param ids
     */
    @Override
    @Transactional
    public void deleteBatch(String ids) {
        // 解析 ID 字符串
        List<Long> idList = Arrays.asList(Arrays.stream(ids.split(",")).count());

        // 删除菜品
        for (Long id : idList) {
            dishMapper.deleteById(id);
            // 删除对应口味
            dishFlavorMapper.deleteByDishId(id);
        }
    }

    /**
     * 根据 id 查询菜品（含口味）
     *
     * @param id
     * @return
     */
    @Override
    public DishDTO getByIdWithFlavor(Long id) {
        // 查询菜品
        Dish dish = dishMapper.selectById(id);

        // 查询口味
        List<DishFlavor> flavors = dishFlavorMapper.selectByDishId(id);

        // 组装 DTO
        DishDTO dishDTO = BeanUtil.copyProperties(dish, DishDTO.class);
        dishDTO.setFlavors(flavors);

        return dishDTO;
    }

    /**
     * 根据分类 id 查询菜品
     *
     * @param categoryId
     * @return
     */
    @Override
    public List<Dish> list(Long categoryId) {
        return dishMapper.list(categoryId);
    }

    /**
     * 菜品分页查询
     *
     * @param dishPageQueryDTO
     * @return
     */
    @Override
    public PageResult pageQuery(DishPageQueryDTO dishPageQueryDTO) {
        // 设置分页参数
        PageHelper.startPage(dishPageQueryDTO.getPage(), dishPageQueryDTO.getPageSize());

        // 执行查询
        Page<Dish> page = dishMapper.pageQuery(dishPageQueryDTO);

        // 封装结果
        long total = page.getTotal();
        List<Dish> records = page.getResult();

        return new PageResult(total, records);
    }

    /**
     * 菜品起售、停售
     *
     * @param status
     * @param id
     */
    @Override
    public void updateStatus(Integer status, Long id) {
        Dish dish = Dish.builder()
                .id(id)
                .status(status)
                .updateTime(LocalDateTime.now())
                .updateUser(BaseContext.getCurrentId())
                .build();

        dishMapper.update(dish);
    }
}
