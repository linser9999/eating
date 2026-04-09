package com.linser.controller.user;


import com.linser.context.RedisConstant;
import com.linser.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController("userShopController")
@RequestMapping("/user/shop")
@Slf4j
public class ShopController {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 查询店铺营业状态
     * @return
     */
    @GetMapping("/status")
    public Result<Integer> seleteShopStatus() {
        Integer status = Integer.valueOf(stringRedisTemplate.opsForValue().get(RedisConstant.SHOPSTATUS));
        log.info("店铺{}中", status == 1 ? "营业" : "停业");
        return Result.success(status);
    }

}
