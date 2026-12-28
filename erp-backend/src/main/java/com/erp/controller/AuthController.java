package com.erp.controller;

import com.erp.common.Result;
import com.erp.entity.SysUser;
import com.erp.service.SysUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    @Resource
    private SysUserService sysUserService;

    @PostMapping("/login")
    public Result<Map<String, String>> login(@RequestBody Map<String, String> loginData) {
        String username = loginData.get("username");
        String password = loginData.get("password");
        String token = sysUserService.login(username, password);
        return Result.success(Map.of("token", token));
    }

    @GetMapping("/info")
    public Result<String> info() {
        return Result.success("当前用户信息");
    }

    @GetMapping("/menus")
    public Result<String> menus() {
        return Result.success("用户菜单");
    }
}
