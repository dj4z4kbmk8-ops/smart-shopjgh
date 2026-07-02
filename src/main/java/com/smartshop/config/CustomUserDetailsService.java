package com.smartshop.config;

import com.smartshop.entity.Role;
import com.smartshop.entity.User;
import com.smartshop.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import java.util.ArrayList;
import java.util.List;

/**
 * 去掉 @Component，改为在 SecurityConfig 中手动创建，确保能被 Spring Security 发现
 */
public class CustomUserDetailsService implements UserDetailsService {

    private static final Logger log = LoggerFactory.getLogger(CustomUserDetailsService.class);

    private UserService userService;

    public void setUserService(UserService userService) {
        this.userService = userService;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.info("===== loadUserByUsername 被调用, username={} =====", username);

        User user = userService.findByUsername(username);
        if (user == null) {
            log.warn("===== 用户不存在: {} =====", username);
            throw new UsernameNotFoundException("用户不存在: " + username);
        }
        log.info("===== 查到用户: id={}, active={} =====", user.getId(), user.getActive());

        List<Role> roles = userService.findRolesByUserId(user.getId());

        List<GrantedAuthority> authorities = new ArrayList<>();
        for (Role role : roles) {
            authorities.add(new SimpleGrantedAuthority(role.getRole()));
        }

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(), user.getPassword(),
                user.getActive() == 1, true, true, true, authorities);
    }
}
