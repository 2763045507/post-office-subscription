package com.pos.config;

import com.pos.entity.SysUser;
import com.pos.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        SysUser admin = sysUserMapper.findByUsername("admin");
        if (admin == null) {
            admin = new SysUser();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("123456"));
            admin.setRole(SysUser.ROLE_ADMIN);
            admin.setNickname("管理员");
            admin.setStatus(1);
            sysUserMapper.insert(admin);
        } else {
            if (!admin.getPassword().startsWith("$2a$")) {
                admin.setPassword(passwordEncoder.encode("123456"));
                sysUserMapper.updateById(admin);
            }
        }
    }
}