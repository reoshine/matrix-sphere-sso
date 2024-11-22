package com.roshine.matrixsphere.sso.service.constants;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2022-06-19 10:40
 * @description
 */
public class SecurityConstant {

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
    public final static String LOGIN_URI = "/sso/login";

    /**
     * 去登录页地址
     */
    public final static String CLIENT_LOGIN_URI = "/client/login";

    /**
     * 认证成功回调地址
     */
    public static final String LOGIN_CALLBACK_URI = "/sso/callback";

    /**
     * 表单登录请求
     */
    public final static String LOGIN_PROCESSING_URI = "/authentication/login";

    /**
     * 认证url
     */
    public static final String OAUTH_AUTHORIZE_URL = "/oauth2/authorize";

    /**
     * 获取token url
     */
    public final static String OAUTH_TOKEN_URL = "/oauth2/token";


    /**
     * oauth2内省uri
     */
    public final static String OAUTH_INTROSPECT = "/oauth2/introspect";

    /**
     * 登出请求
     */
    public final static String LOGOUT_URI = "/sso/logout";

    /**
     * 跳过校验的uri
     */
    public final static String[] IGNORE_URI = {"/swagger-resources", "/**/doc.html", "/webjars/**", "/favicon.ico",
            "/v2/api-docs", "/v2/api-docs/**", "classpath:/META-INF/resources/**", "/oauth2/introspect",
            "/oauth2/**", "/login/**", "/logout", OAUTH_AUTHORIZE_URL,
            LOGIN_PAGE, LOGIN_PROCESSING_URI, LOGIN_URI, LOGIN_CALLBACK_URI, CLIENT_LOGIN_URI, LOGOUT_URI};

    /**
     * redisToken前缀
     */
    public final static String CACHE_TOKEN_PREFIX = "ADP-SSO:";

    public static final String REGISTERED_CLIENT = "REGISTERED-CLIENT:";

    /**
     * 根据token类型、token查询时放入Redis中的key
     */
    public static final String OAUTH2_AUTHORIZATION_TOKEN_TYPE = CACHE_TOKEN_PREFIX + "oauth2_authorization:tokenType:";

    /**
     * authorization_id key
     */
    public static final String ID_TO_AUTHORIZATION = CACHE_TOKEN_PREFIX + "id_to_authorization:";

    /**
     * state key
     */
    public static final String STATE_TO_AUTHORIZATION = CACHE_TOKEN_PREFIX + "state_to_authorization:";

    /**
     * authorization_code key
     */
    public static final String CODE_TO_AUTHORIZATION = CACHE_TOKEN_PREFIX + "code_to_authorization:";

    /**
     * access_token key
     */
    public static final String ACCESS_TO_AUTHORIZATION = CACHE_TOKEN_PREFIX + "access_to_authorization:";

    /**
     * refresh_token key
     */
    public static final String REFRESH_TO_AUTHORIZATION = CACHE_TOKEN_PREFIX + "refresh_to_authorization:";

    /**
     * code_to_authorization等key的聚合，供删除的时候使用
     */
    public static final String ID_TO_CORRELATIONS = CACHE_TOKEN_PREFIX + "id_to_correlations:";

    /**
     * oidc key
     */
    public static final String CID_TO_AUTHORIZATIONS = CACHE_TOKEN_PREFIX + "cid_to_authorizations:";

    /**
     * access_token
     */
    public final static String ACCESS_TOKEN = "access_token";

    /**
     * refresh_token
     */
    public final static String REFRESH_TOKEN = "refresh_token";


    private static final MessageDigest DIGEST;

    static {
        try {
            DIGEST = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    protected static String generateKey(String rawKey) {
        byte[] bytes = DIGEST.digest(rawKey.getBytes(StandardCharsets.UTF_8));
        return String.format("%032x", new BigInteger(1, bytes));
    }

    public static String getIdToAuthorizationKey(String authorizationId) {
        return SecurityConstant.ID_TO_AUTHORIZATION + authorizationId;
    }

    public static String getStateToAuthorization(String state) {
        return SecurityConstant.STATE_TO_AUTHORIZATION + generateKey(state);
    }

    public static String getCodeToAuthorization(String code) {
        return SecurityConstant.CODE_TO_AUTHORIZATION + generateKey(code);
    }

    public static String getAccessToAuthorization(String accessToken) {
        return SecurityConstant.ACCESS_TO_AUTHORIZATION + generateKey(accessToken);
    }

    public static String getRefreshToAuthorization(String refreshToken) {
        return SecurityConstant.REFRESH_TO_AUTHORIZATION + generateKey(refreshToken);
    }

    public static String getIdToCorrelations(String authorizationId) {
        return SecurityConstant.ID_TO_CORRELATIONS + authorizationId;
    }

    public static String getCidToAuthorizations(String clientId) {
        return SecurityConstant.CID_TO_AUTHORIZATIONS + clientId;
    }

}
