package com.smartshop.config;

import com.smartshop.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final Logger log = LoggerFactory.getLogger(SecurityConfig.class);

    /**
     * 手动创建 CustomUserDetailsService，不依赖 @Component 扫描
     */
    @Bean
    public UserDetailsService userDetailsService(UserService userService) {
        CustomUserDetailsService c = new CustomUserDetailsService();
        c.setUserService(userService);
        log.info("===== CustomUserDetailsService Bean 已创建 =====");
        return c;
    }

    /**
     * 自定义 DelegatingPasswordEncoder：默认使用明文编码器（noop）。
     * 数据库中的 "123456" 和 "{noop}123456" 都能正常验证；
     * 后续迁移到 bcrypt 时，只需在密码前加 "{bcrypt}" 前缀即可。
     */
    @Bean
    @SuppressWarnings("deprecation")
    public PasswordEncoder passwordEncoder() {
        Map<String, PasswordEncoder> encoders = new HashMap<>();
        encoders.put("noop", NoOpPasswordEncoder.getInstance());
        encoders.put("bcrypt", new BCryptPasswordEncoder());
        // ★ 关键：默认编码器 ID = "noop"，不带前缀的密码走明文比对
        return new DelegatingPasswordEncoder("noop", encoders);
    }

    /**
     * 显式创建 DaoAuthenticationProvider，确保 UserDetailsService + PasswordEncoder 正确绑定。
     * 不依赖 Spring Security 内部的 InitializeUserDetailsBeanManagerConfigurer。
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider(
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        log.info("===== DaoAuthenticationProvider 已创建, userDetailsService={} =====",
                userDetailsService.getClass().getSimpleName());
        return provider;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/css/**", "/img/**", "/js/**").permitAll()
                .requestMatchers("/product/add", "/product/edit/**", "/product/delete/**").hasRole("admin")
                .requestMatchers("/category/**").hasRole("admin")
                .anyRequest().authenticated()
        );

        http.formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/doLogin")
                .defaultSuccessUrl("/index", true)
                .failureUrl("/login?error")
                .permitAll()
        );

        http.logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll()
        );

        // 允许同源 iframe 加载（X-Frame-Options: SAMEORIGIN），否则首页 iframe 内容会被浏览器拦截
        http.headers(headers -> headers.frameOptions(f -> f.sameOrigin()));

        http.csrf(csrf -> csrf.disable());

        return http.build();
    }
}
