package com.linser.service.admin.impl;

import com.linser.Mapper.DishMapper;
import com.linser.Mapper.OrdersMapper;
import com.linser.Mapper.SetmealMapper;
import com.linser.Mapper.UserMapper;
import com.linser.entity.Dish;
import com.linser.entity.Orders;
import com.linser.entity.Setmeal;
import com.linser.service.admin.WorkspaceService;
import com.linser.vo.BusinessDataVO;
import com.linser.vo.DishOverViewVO;
import com.linser.vo.OrderOverViewVO;
import com.linser.vo.SetmealOverViewVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class WorkspaceServiceImpl implements WorkspaceService {

    @Autowired
    private OrdersMapper ordersMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private SetmealMapper setmealMapper;

    /**
     * 查询指定时间范围内的运营数据
     * @param beginTime
     * @param endTime
     * @return
     */
    @Override
    public BusinessDataVO getBusinessData(LocalDateTime beginTime, LocalDateTime endTime) {
        //营业额
        Map<String, Object> map = new HashMap<>();
        map.put("status", Orders.COMPLETED);
        map.put("beginTime", beginTime);
        map.put("endTime", endTime);
        Double turnover = ordersMapper.sumByMap(map);
        turnover = turnover == null ? 0.0 : turnover;

        //有效订单数
        Integer validOrderCount = ordersMapper.countByStatus(Orders.COMPLETED);

        //订单完成率 = 已完成订单数 / (已完成订单数 + 已取消订单数)
        Integer cancelledOrders = ordersMapper.countByStatus(Orders.CANCELLED);
        Integer totalOrders = validOrderCount + cancelledOrders;
        Double orderCompletionRate = totalOrders == 0 ? 0.0 : (double) validOrderCount / totalOrders;

        //平均客单价 = 营业额 / 有效订单数
        Double unitPrice = validOrderCount == 0 ? 0.0 : turnover / validOrderCount;

        //新增用户数
        Integer newUsers = userMapper.countByBeginTimeAndEndTime(beginTime, endTime);

        return BusinessDataVO.builder()
                .turnover(turnover)
                .validOrderCount(validOrderCount)
                .orderCompletionRate(orderCompletionRate)
                .unitPrice(unitPrice)
                .newUsers(newUsers)
                .build();
    }

    /**
     * 查询套餐总览
     * @return
     */
    @Override
    public SetmealOverViewVO overviewSetmeals() {
        // 查询已启售的套餐数量（状态为 1）
        List<Setmeal> soldList = setmealMapper.listByCategoryIdAndStatus(null, 1);

        // 查询已停售的套餐数量（状态为 0）
        List<Setmeal> discontinuedList = setmealMapper.listByCategoryIdAndStatus(null, 0);

        return SetmealOverViewVO.builder()
                .sold(soldList.size())
                .discontinued(discontinuedList.size())
                .build();
    }

    /**
     * 查询菜品总览
     * @return
     */
    @Override
    public DishOverViewVO overviewDishes() {
        // 查询已启售的菜品数量（状态为 1）
        List<Dish> soldList = dishMapper.listByCategoryIdAndStatus(null, 1);

        // 查询已停售的菜品数量（状态为 0）
        List<Dish> discontinuedList = dishMapper.listByCategoryIdAndStatus(null, 0);

        return DishOverViewVO.builder()
                .sold(soldList.size())
                .discontinued(discontinuedList.size())
                .build();
    }

    /**
     * 查询订单管理数据
     * @return
     */
    @Override
    public OrderOverViewVO overviewOrders() {
        // 全部订单
        Integer allOrders = ordersMapper.countAll();

        // 待接单数量（状态 2）
        Integer waitingOrders = ordersMapper.countByStatus(Orders.TO_BE_CONFIRMED);

        // 待派送数量（状态 3）
        Integer deliveredOrders = ordersMapper.countByStatus(Orders.CONFIRMED);

        // 已完成数量（状态 5）
        Integer completedOrders = ordersMapper.countByStatus(Orders.COMPLETED);

        // 已取消数量（状态 6）
        Integer cancelledOrders = ordersMapper.countByStatus(Orders.CANCELLED);

        return OrderOverViewVO.builder()
                .allOrders(allOrders)
                .waitingOrders(waitingOrders)
                .deliveredOrders(deliveredOrders)
                .completedOrders(completedOrders)
                .cancelledOrders(cancelledOrders)
                .build();
    }
}
