package com.roshine.adp.security.app.controller;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.roshine.adp.security.service.constants.SecurityConstant;
import com.roshine.adp.security.service.domain.Oauth2RegisteredClient;
import com.roshine.adp.security.service.service.Oauth2RegisteredClientService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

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
    private Oauth2RegisteredClientService registeredClientService;

    @GetMapping(SecurityConstant.LOGIN_URI)
    public ModelAndView login(ModelAndView modelAndView) {
        modelAndView.setViewName(SecurityConstant.LOGIN_PAGE);
        return modelAndView;
    }

    @GetMapping(SecurityConstant.CLIENT_LOGIN_URI)
    public RedirectView login() {
        Oauth2RegisteredClient registeredClient = registeredClientService.loadClientByClientId(SecurityConstant.CLIENT_ID);
        String template = SecurityConstant.OAUTH_AUTHORIZE_URL + "?response_type=code&scope={}&client_id={}&state={}&redirect_uri={}";
        String authorizeUrl = StrUtil.format(template,
                "message.write",
                registeredClient.getClientId(),
                "ok",
                URLEncoder.encode(registeredClient.getRedirectUris(), StandardCharsets.UTF_8));
        return new RedirectView(authorizeUrl);
    }

    @GetMapping(value = SecurityConstant.LOGIN_CALLBACK_URI)
    public void callback(HttpServletRequest request, HttpServletResponse response) throws IOException {

        String code = request.getParameter("code");
        Assert.isTrue(StrUtil.isNotBlank(code), "授权码不存在");
        log.info("authCode = {}", code);
        Map<String, Object> param = new HashMap<>(8);
        param.put("grant_type", "authorization_code");
        param.put("redirect_uri", SecurityConstant.ADP_SSO_URI_PREFIX + SecurityConstant.LOGIN_CALLBACK_URI);
        param.put("code", code);
        String url = SecurityConstant.OAUTH_TOKEN_URL;
        String body = HttpRequest.post(url)
                .basicAuth(SecurityConstant.CLIENT_ID, SecurityConstant.CLIENT_SECRET)
                .form(param)
                .execute()
                .body();
        JSONObject parseObj = JSONUtil.parseObj(body);
//        JSONObject parseObj = new JsonSerializer(new ObjectMapper()).deserialize(body, JSONObject.class);
        String accessToken = parseObj.getStr(SecurityConstant.ACCESS_TOKEN);
        String refreshToken = parseObj.getStr(SecurityConstant.REFRESH_TOKEN);
        log.info("accessToken = {}", accessToken);
        log.info("refreshToken = {}", refreshToken);
        response.sendRedirect("http://127.0.0.1:8080/login" + "?accessToken=" + accessToken);
    }
}
