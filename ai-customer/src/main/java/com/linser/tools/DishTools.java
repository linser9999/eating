package com.linser.tools;

import com.linser.mapper.DishMapper;
import com.linser.pojo.entity.AddressBook;
import com.linser.pojo.entity.Orders;
import com.linser.vo.DishVO;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DishTools {

    private final DishMapper dishMapper;

    @Tool(description = "查询菜品信息")
    public List<DishVO> getDishList() {
        return dishMapper.getDish();
    }

    @Tool(description = "根据用户id查询地址")
    public List<AddressBook> getAddressList(@ToolParam(description = "用户id") Long userId) {
        return dishMapper.getAddressList(userId);
    }

    @Tool(description = "下单")
    public Orders order(
                        @ToolParam(description = "用户id") Long userId,
                        @ToolParam(description = "菜品信息") com.linser.pojo.vo.DishVO dish,
                        @ToolParam(description = "地址id") Long addressBookId
                        ) {
        // TODO 下单以及插入数据逻辑
        return Orders.builder()
                .userId(userId)
                .addressBookId(addressBookId)
                .status(Orders.PENDING_PAYMENT)
                .orderTime(LocalDateTime.now())
                .payMethod(Orders.UN_PAID)
                .payStatus(Orders.UN_PAID)
                .amount(dish.getPrice())
                .cancelReason("")
                .rejectionReason("")
                .cancelTime(null)
                .estimatedDeliveryTime(null)
                .deliveryStatus(5)
                .deliveryTime(null)
                .build();



    }
}
