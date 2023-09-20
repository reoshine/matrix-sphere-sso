//package com.roshine.adp.security.service.handler;
//
//import cn.hutool.core.util.StrUtil;
//import com.roshine.adp.base.core.utils.RedisUtils;
//import com.roshine.adp.security.service.constants.SecurityConstant;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.web.authentication.logout.LogoutHandler;
//import org.springframework.stereotype.Service;
//
//
///**
// * @author roshine
// * @version 1.0.0
// * @date 2023-08-26 22:29
// */
//@Service
//public class SsoLogoutHandler implements LogoutHandler {
//    @Override
//    public void logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
//        String authorization = request.getHeader(SecurityConstant.HEADER_STRING);
//        if (StrUtil.isNotBlank(authorization)) {
//            String accessToken = authorization.substring(SecurityConstant.BEARER.length());
//            if (StrUtil.isNotBlank(accessToken)) {
//                RedisUtils.delete("ADP-SSO:auth:" + accessToken);
//            }
//        }
//    }
//}
