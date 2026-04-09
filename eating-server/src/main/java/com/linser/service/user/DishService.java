package com.linser.service.user;

import com.linser.vo.DishVO;
import java.util.List;

public interface DishService {

    List<DishVO> list(Long categoryId);
}
