package com.linser.service.admin;

import com.linser.vo.BusinessDataVO;
import com.linser.vo.DishOverViewVO;
import com.linser.vo.OrderOverViewVO;
import com.linser.vo.SetmealOverViewVO;

import java.time.LocalDateTime;

public interface WorkspaceService {

    /**
     * 查询指定时间范围内的运营数据
     * @param beginTime
     * @param endTime
     * @return
     */
    BusinessDataVO getBusinessData(LocalDateTime beginTime, LocalDateTime endTime);

    /**
     * 查询套餐总览
     * @return
     */
    SetmealOverViewVO overviewSetmeals();

    /**
     * 查询菜品总览
     * @return
     */
    DishOverViewVO overviewDishes();

    /**
     * 查询订单管理数据
     * @return
     */
    OrderOverViewVO overviewOrders();
}
