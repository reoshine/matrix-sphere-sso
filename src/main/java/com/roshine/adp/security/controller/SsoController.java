package com.roshine.adp.security.controller;

import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.roshine.adp.base.core.utils.RedisUtils;
import com.roshine.adp.security.config.JsonSerializer;
import com.roshine.adp.security.constants.SecurityConstant;
import com.roshine.adp.security.domain.AuthClientDetails;
import com.roshine.adp.security.mapper.OauthCodeMapper;
import com.roshine.adp.security.service.SsoAuthClientDetailsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.provider.OAuth2Authentication;
import org.springframework.security.oauth2.provider.OAuth2Request;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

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
    private OauthCodeMapper oauthCodeMapper;

    @Autowired
    private SsoAuthClientDetailsService ssoAuthClientDetailsService;

    @GetMapping(SecurityConstant.LOGIN_URL)
    public ModelAndView login(ModelAndView modelAndView, HttpServletRequest request, HttpServletResponse response) {
        modelAndView.setViewName(SecurityConstant.LOGIN_PAGE);
        return modelAndView;
    }

    @GetMapping(SecurityConstant.CLIENT_LOGIN_URL)
    public RedirectView login() throws UnsupportedEncodingException {
        AuthClientDetails clientDetails = ssoAuthClientDetailsService.loadClientByClientId("adp-matrix");
        String template = SecurityConstant.OAUTH_AUTHORIZE_URL + "?response_type=code&scope={}&client_id={}&state={}&redirect_uri={}";
        String authorizeUrl = StrUtil.format(template,
                clientDetails.getScope().parallelStream().map(String::valueOf).findFirst().orElse("all"),
                clientDetails.getClientId(),
                "ok",
                URLEncoder.encode(clientDetails.getWebServerRedirectUri(), CharsetUtil.UTF_8));
        return new RedirectView(authorizeUrl);
    }

    @GetMapping(SecurityConstant.LOGIN_CALLBACK_URL)
    public void callback(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String code = request.getParameter("code");
        log.info("authCode = {}", code);
        JsonSerializer jsonSerializer = new JsonSerializer(new ObjectMapper());
        String authenticationStr = RedisUtils.get(SecurityConstant.CACHE_TOKEN_PREFIX + code);
        OAuth2Authentication authentication = jsonSerializer.deserialize(authenticationStr, OAuth2Authentication.class);
        OAuth2Request oAuth2Request = authentication.getOAuth2Request();
        AuthClientDetails authClientDetails = ssoAuthClientDetailsService.loadClientByClientId(oAuth2Request.getClientId());

        String template = SecurityConstant.OAUTH_TOKEN_URI + "?grant_type=authorization_code&scope=%s&code=%s&redirect_uri=%s";
        String url = String.format(template, oAuth2Request.getScope().stream().findFirst().orElse("all"), code, URLEncoder.encode(oAuth2Request.getRedirectUri(), StandardCharsets.UTF_8.toString()));
        String body = HttpRequest.post(url)
                .basicAuth(oAuth2Request.getClientId(), SecurityConstant.CLIENT_SECRET)
                .execute()
                .body();
        JSONObject parseObj = JSONUtil.parseObj(body);
        String accessToken = parseObj.getStr(SecurityConstant.ACCESS_TOKEN);
        log.info("accessToken = {}", accessToken);
        response.sendRedirect(authClientDetails.getSuccessRedirectUri() + "?accessToken=" + accessToken);
    }
}
