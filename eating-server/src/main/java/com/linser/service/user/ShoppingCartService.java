package com.linser.service.user;

import com.linser.dto.ShoppingCartDTO;
import com.linser.entity.ShoppingCart;
import java.util.List;

public interface ShoppingCartService {

    List<ShoppingCart> list();

    void add(ShoppingCartDTO shoppingCartDTO);

    void sub(ShoppingCartDTO shoppingCartDTO);

    void clean();
}
