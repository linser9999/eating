package com.linser.controller.user;

import com.linser.entity.Setmeal;
import com.linser.entity.SetmealDish;
import com.linser.result.Result;
import com.linser.service.user.SetmealService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController("userSetmealController")
@RequestMapping("/user/setmeal")
@Slf4j
public class SetmealController {

    @Autowired
    private SetmealService setmealService;

    /**
     * 根据分类 id 查询套餐
     * @param categoryId
     * @return
     */
    @GetMapping("/list")
    public Result<List<Setmeal>> list(Long categoryId) {
        log.info("根据分类 id 查询套餐，categoryId:{}", categoryId);
        List<Setmeal> list = setmealService.list(categoryId);
        return Result.success(list);
    }

    /**
     * 根据套餐 id 查询包含的菜品
     * @param id
     * @return
     */
    @GetMapping("/dish/{id}")
    public Result<List<SetmealDish>> getDishListBySetmealId(@PathVariable Long id) {
        log.info("根据套餐 id 查询包含的菜品，id:{}", id);
        List<SetmealDish> list = setmealService.getDishListBySetmealId(id);
        return Result.success(list);
    }
}
