package com.linser.service.user;

import com.linser.entity.Setmeal;
import com.linser.entity.SetmealDish;
import java.util.List;

public interface SetmealService {

    List<Setmeal> list(Long categoryId);

    List<SetmealDish> getDishListBySetmealId(Long id);
}
