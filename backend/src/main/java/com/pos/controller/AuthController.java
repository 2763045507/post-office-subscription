package com.pos.controller;

import com.pos.common.Result;
import com.pos.entity.SysUser;
import com.pos.service.SysUserService;
import com.pos.vo.LoginVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private SysUserService sysUserService;

    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody Map<String, Object> params) {
        String username = params.get("username") != null ? params.get("username").toString() : "";
        String password = params.get("password") != null ? params.get("password").toString() : "";

        SysUser user = sysUserService.login(username, password);
        if (user != null) {
            LoginVO vo = new LoginVO();
            vo.setId(user.getId());
            vo.setUsername(user.getUsername());
            vo.setNickname(user.getNickname());
            vo.setRole(user.getRole());
            vo.setPhone(user.getPhone());
            vo.setEmail(user.getEmail());
            return Result.ok(vo);
        }
        return Result.error("用户名或密码错误");
    }

    @PostMapping("/register")
    public Result<LoginVO> register(@RequestBody Map<String, Object> params) {
        String username = params.get("username") != null ? params.get("username").toString() : "";
        String password = params.get("password") != null ? params.get("password").toString() : "";
        String nickname = params.get("nickname") != null ? params.get("nickname").toString() : null;
        String phone = params.get("phone") != null ? params.get("phone").toString() : null;

        if (username.isEmpty() || password.isEmpty()) {
            return Result.error("用户名和密码不能为空");
        }

        if (sysUserService.existsByUsername(username)) {
            return Result.error("用户名已存在");
        }

        SysUser user = sysUserService.register(username, password, nickname, phone);
        if (user != null) {
            LoginVO vo = new LoginVO();
            vo.setId(user.getId());
            vo.setUsername(user.getUsername());
            vo.setNickname(user.getNickname());
            vo.setRole(user.getRole());
            vo.setPhone(user.getPhone());
            vo.setEmail(user.getEmail());
            return Result.ok(vo);
        }
        return Result.error("注册失败");
    }

    @GetMapping("/check-username")
    public Result<Map<String, Boolean>> checkUsername(@RequestParam String username) {
        boolean exists = sysUserService.existsByUsername(username);
        Map<String, Boolean> result = new HashMap<>();
        result.put("exists", exists);
        return Result.ok(result);
    }
}