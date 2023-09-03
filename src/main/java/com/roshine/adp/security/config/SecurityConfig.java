package com.roshine.adp.security.config;

import com.roshine.adp.security.constants.SecurityConstant;
import com.roshine.adp.security.handler.SsoLoginSuccessHandler;
import com.roshine.adp.security.handler.SsoLogoutHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2022-06-14 23:18
 * @description Security配置
 */
@EnableWebSecurity
@Configuration
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Autowired
    private SsoLoginSuccessHandler loginSuccessHandler;

    @Autowired
    private SsoLogoutHandler ssoLogoutHandler;

    @Autowired
    private LogoutSuccessHandler logoutSuccessHandler;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager() throws Exception {
        return super.authenticationManager();
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        //表单提交
        http.formLogin()
                //自定义登录页面
                .loginPage(SecurityConstant.LOGIN_URL)
                .successHandler(loginSuccessHandler)
                //当发现请求是login时认为是登录，必须和表单提交的请求一致，才会去执行com.roshine.security.service.impl.UserServiceImpl.loadUserByUsername
                .loginProcessingUrl(SecurityConstant.LOGIN_PROCESSING_URL)
                .and()
                .logout()
                .logoutUrl(SecurityConstant.LOGOUT_URL)
                .addLogoutHandler(ssoLogoutHandler)
                .logoutSuccessHandler(logoutSuccessHandler)
                .and()
                .authorizeRequests()
                //登录页及不需要认证的uri
                .antMatchers(SecurityConstant.IGNORE_URI)
                .permitAll()
                .anyRequest()
                .authenticated()
                .and()
                .csrf().disable()
        ;
    }

    @Override
    public void configure(WebSecurity web) {
        web.ignoring().requestMatchers(PathRequest.toStaticResources().atCommonLocations());
    }
}
