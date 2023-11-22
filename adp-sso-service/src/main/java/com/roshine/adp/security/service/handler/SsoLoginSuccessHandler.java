package com.roshine.adp.security.service.handler;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.roshine.adp.security.service.constants.SecurityConstant;
import com.roshine.adp.security.service.domain.AccAccountDO;
import com.roshine.adp.security.service.props.SsoProperties;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.RequestCache;
import org.springframework.security.web.savedrequest.SavedRequest;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2023-08-29 22:52
 */
@Slf4j
@Component
public class SsoLoginSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

    @Autowired
    private SsoProperties ssoProperties;

    private final RequestCache requestCache = new HttpSessionRequestCache();

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws ServletException, IOException {
        AccAccountDO user = (AccAccountDO) authentication.getPrincipal();
        String username = user.getUsername();
        log.info("用户: {}登录成功！", username);
        SavedRequest cacheRequest = requestCache.getRequest(request, response);
        if (ObjectUtil.isNull(cacheRequest)) {
            //进行oauth2 授权码获取令牌流程
            setDefaultTargetUrl(SecurityConstant.CLIENT_LOGIN_URI);
            setAlwaysUseDefaultTargetUrl(true);
        } else {
            String redirectUrl = cacheRequest.getRedirectUrl();
            log.info("重定向跳转地址: {}",redirectUrl);
            if (!StrUtil.containsIgnoreCase(redirectUrl, SecurityConstant.OAUTH_AUTHORIZE_URL)) {
                //非oauth请求登陆
                requestCache.removeRequest(request, response);
                log.info("跳转到授权码获取令牌流程: "+ SecurityConstant.CLIENT_LOGIN_URI);
                setDefaultTargetUrl(SecurityConstant.CLIENT_LOGIN_URI);
                setAlwaysUseDefaultTargetUrl(true);
            } else {
                //oauth/authorize请求登陆
                setDefaultTargetUrl("/");
                setAlwaysUseDefaultTargetUrl(false);
            }
        }
        super.onAuthenticationSuccess(request, response, authentication);
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
