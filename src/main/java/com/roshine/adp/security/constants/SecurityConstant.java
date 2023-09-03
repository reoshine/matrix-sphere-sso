package com.roshine.adp.security.constants;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2022-06-19 10:40
 * @description
 */
public class SecurityConstant {

    /**
     * ado-sso地址前缀
     */
    public final static String ADP_SSO_URI_PREFIX = "http://localhost:7001/adp-sso";

    /**
     * Token前缀 注意：带空格
     */
    public static final String BEARER = "Bearer ";

    /**
     * 存放Token的Header Key
     */
    public static final String HEADER_STRING = "Authorization";

    /**
     * 登录页面
     */
    public final static String LOGIN_PAGE = "login";

    /**
     * 去登录页地址
     */
    public final static String LOGIN_URL = "/sso/login";

    /**
     * 去登录页地址
     */
    public final static String CLIENT_LOGIN_URL = "/client/login";

    /**
     * 认证成功回调地址
     */
    public static final String LOGIN_CALLBACK_URL = "/sso/callback";

    /**
     * 表单登录请求
     */
    public final static String LOGIN_PROCESSING_URL = "/authentication/login";

    /**
     * 认证请求
     */
    public static final String OAUTH_AUTHORIZE_URL = ADP_SSO_URI_PREFIX + "/oauth/authorize";

    /**
     * 登出请求
     */
    public final static String LOGOUT_URL = "/sso/logout";

    /**
     * 跳过校验的uri
     */
    public final static String[] IGNORE_URI = {LOGIN_PAGE, LOGIN_PROCESSING_URL, LOGIN_URL, "/oauth/**", "/login/**", LOGOUT_URL};

    /**
     * redisToken前缀
     */
    public final static String CACHE_TOKEN_PREFIX = "ADP-SSO:";

    /**
     * 获取token uri
     */
    public final static String OAUTH_TOKEN_URI = ADP_SSO_URI_PREFIX + "/oauth/token";

    /**
     * clientId
     */
    public final static String CLIENT_ID = "oauth2-client-1";

    /**
     * clientSecret
     */
    public final static String CLIENT_SECRET = "oauth2-client-1";

    /**
     * access_token
     */
    public final static String ACCESS_TOKEN = "access_token";
}
