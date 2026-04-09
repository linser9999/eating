package com.linser.service.user;


import com.linser.entity.User;

public interface UserService {

    /**
     * 用户登录
     * @param code
     * @return
     */
    User wxLogin(String code);
}
