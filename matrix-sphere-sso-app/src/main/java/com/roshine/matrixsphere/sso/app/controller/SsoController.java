package com.roshine.matrixsphere.sso.app.controller;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.roshine.matrixsphere.sso.service.constants.SecurityConstant;
import com.roshine.matrixsphere.sso.service.props.SsoProperties;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2022-06-18 18:52
 * @description
 */
@Slf4j
@Controller
public class SsoController {

    @Autowired
    private SsoProperties ssoProperties;

    @Autowired
    private RegisteredClientRepository registeredClientRepository;

    @GetMapping(SecurityConstant.LOGIN_URI)
    public ModelAndView login(ModelAndView modelAndView) {
        modelAndView.setViewName(SecurityConstant.LOGIN_PAGE);
        return modelAndView;
    }

    @GetMapping(SecurityConstant.CLIENT_LOGIN_URI)
    public RedirectView login() {
        RegisteredClient registeredClient = registeredClientRepository.findByClientId(ssoProperties.getClientId());
        String uri = registeredClient.getRedirectUris().stream().map(item -> "&redirect_uri=" + item).collect(Collectors.joining("&"));
        String template = ssoProperties.getAdpSsoUriPrefix() + SecurityConstant.OAUTH_AUTHORIZE_URL + "?response_type=code&scope={}&client_id={}&state={}&redirect_uri={}";
        String authorizeUrl = StrUtil.format(template,
                "message.read",
                registeredClient.getClientId(),
                "ok",
                uri);
        return new RedirectView(authorizeUrl);
    }

    @GetMapping(value = SecurityConstant.LOGIN_CALLBACK_URI)
    public void callback(HttpServletRequest request, HttpServletResponse response) throws IOException {

        String code = request.getParameter("code");
        Assert.isTrue(StrUtil.isNotBlank(code), "授权码不存在");
        log.info("authCode = {}", code);
        Map<String, Object> param = new HashMap<>(8);
        param.put("grant_type", "authorization_code");
        param.put("redirect_uri", SecurityConstant.LOGIN_CALLBACK_URI);
        param.put("code", code);
        String url = ssoProperties.getAdpSsoUriPrefix() + SecurityConstant.OAUTH_TOKEN_URL;
        String body = HttpRequest.post(url)
                .basicAuth(ssoProperties.getClientId(), ssoProperties.getClientSecret())
                .form(param)
                .execute()
                .body();
        JSONObject parseObj = JSONUtil.parseObj(body);
        String accessToken = parseObj.getStr(SecurityConstant.ACCESS_TOKEN);
        String refreshToken = parseObj.getStr(SecurityConstant.REFRESH_TOKEN);
        log.info("accessToken = {}", accessToken);
        log.info("refreshToken = {}", refreshToken);
        response.sendRedirect("http://192.168.0.10:8081/login" + "?accessToken=" + accessToken + "&refreshToken=" + refreshToken);
    }

//    @GetMapping(SecurityConstant.LOGOUT_URL)
//    public void logout(HttpServletRequest request, HttpServletResponse response) {
//
//    }
}
