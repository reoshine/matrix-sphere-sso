package com.roshine.adp.security.handler;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * @author luoxin
 * @version 1.0.0
 * @date 2023-08-26 22:07
 */
@Service
public class SsoLogoutSuccessHandler implements LogoutSuccessHandler {

    @Override
    public void onLogoutSuccess(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, Authentication authentication) {
//        Principal principal = (Principal) authentication.getPrincipal();
        System.out.println("登出...");
//        System.out.println(principal);
    }
}
