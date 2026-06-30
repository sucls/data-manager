package com.cycads.base.auth.controller;

import com.cycads.base.auth.entity.User;
import com.cycads.base.auth.service.UserService;
import com.cycads.common.base.controller.BaseController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 用户控制器 */
@RestController
@RequestMapping("/user")
public class UserController extends BaseController<User, Long> {

    private final UserService userService;

    public UserController(UserService baseService) {
        super(baseService);
        this.userService = baseService;
    }
}
