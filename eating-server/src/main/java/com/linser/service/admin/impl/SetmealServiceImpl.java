package com.linser.service.admin.impl;

import cn.hutool.core.bean.BeanUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.linser.Mapper.SetmealDishMapper;
import com.linser.Mapper.SetmealMapper;
import com.linser.context.BaseContext;
import com.linser.dto.SetmealDTO;
import com.linser.dto.SetmealPageQueryDTO;
import com.linser.entity.Setmeal;
import com.linser.entity.SetmealDish;
import com.linser.result.PageResult;
import com.linser.service.admin.SetmealService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
@Slf4j
public class SetmealServiceImpl implements SetmealService {

    @Autowired
    private SetmealMapper setmealMapper;

    @Autowired
    private SetmealDishMapper setmealDishMapper;

    /**
     * 新增套餐（含菜品）
     *
     * @param setmealDTO
     */
    @Override
    @Transactional
    public void saveWithDish(SetmealDTO setmealDTO) {
        // 拷贝属性到 Setmeal 对象
        Setmeal setmeal = BeanUtil.copyProperties(setmealDTO, Setmeal.class);

        // 获取当前用户 ID
        Long currentId = BaseContext.getCurrentId();
        setmeal.setCreateUser(currentId);
        setmeal.setUpdateUser(currentId);

        // 设置时间
        setmeal.setCreateTime(LocalDateTime.now());
        setmeal.setUpdateTime(LocalDateTime.now());

        // 插入套餐
        setmealMapper.insert(setmeal);

        // 获取生成的套餐 ID
        Long setmealId = setmeal.getId();

        // 插入套餐菜品关系
        List<SetmealDish> setmealDishes = setmealDTO.getSetmealDishes();
        if (setmealDishes != null && !setmealDishes.isEmpty()) {
            for (SetmealDish setmealDish : setmealDishes) {
                setmealDish.setSetmealId(setmealId);
                setmealDishMapper.insert(setmealDish);
            }
        }
    }

    /**
     * 修改套餐（含菜品）
     *
     * @param setmealDTO
     */
    @Override
    @Transactional
    public void updateWithDish(SetmealDTO setmealDTO) {
        // 更新套餐基本信息
        Setmeal setmeal = BeanUtil.copyProperties(setmealDTO, Setmeal.class);

        // 获取当前用户 ID
        Long currentId = BaseContext.getCurrentId();
        setmeal.setUpdateUser(currentId);

        // 设置更新时间
        setmeal.setUpdateTime(LocalDateTime.now());

        setmealMapper.update(setmeal);

        // 删除原有套餐菜品关系
        setmealDishMapper.deleteBySetmealId(setmealDTO.getId());

        // 插入新的套餐菜品关系
        List<SetmealDish> setmealDishes = setmealDTO.getSetmealDishes();
        if (setmealDishes != null && !setmealDishes.isEmpty()) {
            for (SetmealDish setmealDish : setmealDishes) {
                setmealDish.setSetmealId(setmealDTO.getId());
                setmealDishMapper.insert(setmealDish);
            }
        }
    }

    /**
     * 批量删除套餐
     *
     * @param ids
     */
    @Override
    @Transactional
    public void deleteBatch(String ids) {
        // 解析 ID 字符串
        List<Long> idList = Arrays.asList(Arrays.stream(ids.split(",")).count());

        // 删除套餐和对应关系
        for (Long id : idList) {
            setmealMapper.deleteById(id);
            // 删除对应套餐菜品关系
            setmealDishMapper.deleteBySetmealId(id);
        }
    }

    /**
     * 根据 id 查询套餐（含菜品）
     *
     * @param id
     * @return
     */
    @Override
    public SetmealDTO getByIdWithDish(Long id) {
        // 查询套餐
        Setmeal setmeal = setmealMapper.selectById(id);

        // 查询套餐菜品关系
        List<SetmealDish> setmealDishes = setmealDishMapper.selectBySetmealId(id);

        // 组装 DTO
        SetmealDTO setmealDTO = BeanUtil.copyProperties(setmeal, SetmealDTO.class);
        setmealDTO.setSetmealDishes(setmealDishes);

        return setmealDTO;
    }

    /**
     * 根据分类 id 查询套餐
     *
     * @param categoryId
     * @return
     */
    @Override
    public List<Setmeal> list(Long categoryId) {
        return setmealMapper.list(categoryId);
    }

    /**
     * 套餐分页查询
     *
     * @param setmealPageQueryDTO
     * @return
     */
    @Override
    public PageResult pageQuery(SetmealPageQueryDTO setmealPageQueryDTO) {
        // 设置分页参数
        PageHelper.startPage(setmealPageQueryDTO.getPage(), setmealPageQueryDTO.getPageSize());

        // 执行查询
        Page<Setmeal> page = setmealMapper.pageQuery(setmealPageQueryDTO);

        // 封装结果
        long total = page.getTotal();
        List<Setmeal> records = page.getResult();

        return new PageResult(total, records);
    }

    /**
     * 套餐起售、停售
     *
     * @param status
     * @param id
     */
    @Override
    public void updateStatus(Integer status, Long id) {
        Setmeal setmeal = Setmeal.builder()
                .id(id)
                .status(status)
                .updateTime(LocalDateTime.now())
                .updateUser(BaseContext.getCurrentId())
                .build();

        setmealMapper.update(setmeal);
    }
}
