package com.linser.service.user;

import com.linser.entity.Category;
import java.util.List;

public interface CategoryService {

    List<Category> list(Integer type);
}
