package com.linser.service.user.impl;

import cn.hutool.core.bean.BeanUtil;
import com.linser.Mapper.DishMapper;
import com.linser.Mapper.SetmealMapper;
import com.linser.Mapper.ShoppingCartMapper;
import com.linser.context.BaseContext;
import com.linser.dto.ShoppingCartDTO;
import com.linser.entity.Dish;
import com.linser.entity.Setmeal;
import com.linser.entity.ShoppingCart;
import com.linser.exception.ShoppingCartBusinessException;
import com.linser.service.user.ShoppingCartService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service("userShoppingCartServiceImpl")
@Slf4j
public class ShoppingCartServiceImpl implements ShoppingCartService {

    @Autowired
    private ShoppingCartMapper shoppingCartMapper;

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private SetmealMapper setmealMapper;

    /**
     * 查看购物车
     *
     * @return
     */
    @Override
    public List<ShoppingCart> list() {
        // 获取当前用户 ID
        Long userId = BaseContext.getCurrentId();

        // 查询购物车
        List<ShoppingCart> shoppingCartList = shoppingCartMapper.list(userId);

        log.info("查看购物车，userId: {}, 商品数量：{}", userId, shoppingCartList.size());

        return shoppingCartList;
    }

    /**
     * 添加购物车
     *
     * @param shoppingCartDTO
     */
    @Override
    public void add(ShoppingCartDTO shoppingCartDTO) {
        // 获取当前用户 ID
        Long userId = BaseContext.getCurrentId();

        // 拷贝属性
        ShoppingCart shoppingCart = BeanUtil.copyProperties(shoppingCartDTO, ShoppingCart.class);
        shoppingCart.setUserId(userId);

        // 判断是菜品还是套餐
        Long dishId = shoppingCartDTO.getDishId();
        if (dishId != null) {
            // 添加的是菜品
            Dish dish = dishMapper.selectById(dishId);
            shoppingCart.setName(dish.getName());
            shoppingCart.setImage(dish.getImage());
            shoppingCart.setAmount(dish.getPrice());
        } else {
            // 添加的是套餐
            Long setmealId = shoppingCartDTO.getSetmealId();
            Setmeal setmeal = setmealMapper.selectById(setmealId);
            shoppingCart.setName(setmeal.getName());
            shoppingCart.setImage(setmeal.getImage());
            shoppingCart.setAmount(setmeal.getPrice());
            shoppingCart.setSetmealId(setmealId);
        }

        // 检查购物车中是否已有该商品
        ShoppingCart existCart = shoppingCartMapper.selectByUserIdAndDishId(shoppingCart);

        if (existCart != null) {
            // 已存在，数量 +1
            existCart.setNumber(existCart.getNumber() + 1);
            shoppingCartMapper.updateNumberById(existCart);
            log.info("购物车中已有该商品，数量 +1，cartId: {}", existCart.getId());
        } else {
            // 不存在，插入新记录
            shoppingCart.setNumber(1);
            shoppingCart.setCreateTime(LocalDateTime.now());
            shoppingCartMapper.insert(shoppingCart);
            log.info("添加商品到购物车，userId: {}", userId);
        }
    }

    /**
     * 删除购物车中一个商品
     *
     * @param shoppingCartDTO
     */
    @Override
    public void sub(ShoppingCartDTO shoppingCartDTO) {
        // 获取当前用户 ID
        Long userId = BaseContext.getCurrentId();

        // 拷贝属性
        ShoppingCart shoppingCart = BeanUtil.copyProperties(shoppingCartDTO, ShoppingCart.class);
        shoppingCart.setUserId(userId);

        // 查询购物车中的商品
        ShoppingCart existCart = shoppingCartMapper.selectByUserIdAndDishId(shoppingCart);

        if (existCart != null) {
            Integer number = existCart.getNumber();
            if (number == 1) {
                // 数量为 1，直接删除
                shoppingCartMapper.deleteById(existCart.getId());
                log.info("删除购物车商品，cartId: {}", existCart.getId());
            } else {
                // 数量 -1
                existCart.setNumber(number - 1);
                shoppingCartMapper.updateNumberById(existCart);
                log.info("购物车商品数量 -1，cartId: {}, 新数量：{}", existCart.getId(), number - 1);
            }
        } else {
            throw new ShoppingCartBusinessException("购物车中不存在该商品");
        }
    }

    /**
     * 清空购物车
     */
    @Override
    public void clean() {
        // 获取当前用户 ID
        Long userId = BaseContext.getCurrentId();

        // 删除购物车
        shoppingCartMapper.deleteByUserId(userId);

        log.info("清空购物车，userId: {}", userId);
    }
}
