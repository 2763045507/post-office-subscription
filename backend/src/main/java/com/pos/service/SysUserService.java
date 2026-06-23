package com.pos.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pos.entity.SysUser;

import java.util.Map;

public interface SysUserService extends IService<SysUser> {

    SysUser login(String username, String password);

    SysUser register(String username, String password, String nickname, String phone);

    SysUser findByUsername(String username);

    boolean existsByUsername(String username);
}