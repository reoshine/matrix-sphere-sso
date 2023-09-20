//package com.roshine.adp.security.service.config;
//
//import cn.hutool.core.lang.Assert;
//import cn.hutool.core.util.StrUtil;
//import com.fasterxml.jackson.core.JsonProcessingException;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.roshine.adp.base.core.utils.RedisUtils;
//import com.roshine.adp.security.service.constants.SecurityConstant;
//import org.apache.commons.lang3.SerializationException;
//import org.springframework.security.oauth2.provider.OAuth2Authentication;
//import org.springframework.security.oauth2.provider.code.RandomValueAuthorizationCodeServices;
//
///**
// * @author roshine
// * @version 1.0.0
// * @date 2023-08-30 21:31
// */
//public class RedisAuthorizationCodeServices extends RandomValueAuthorizationCodeServices {
//
//    protected static JsonSerializer jsonSerializer = new JsonSerializer(new ObjectMapper());
//
//    @Override
//    protected void store(String code, OAuth2Authentication authentication) {
//        Assert.isTrue(StrUtil.isNotBlank(code), "授权码为空");
//        try {
//            String authenticationStr = jsonSerializer.serialize(authentication);
//            RedisUtils.set(getKey(code), authenticationStr);
//        } catch (JsonProcessingException e) {
//            throw new SerializationException("Could not serialize: " + e.getMessage(), e);
//        }
//    }
//
//    @Override
//    protected OAuth2Authentication remove(String code) {
//        OAuth2Authentication authentication;
//        Assert.isTrue(StrUtil.isNotBlank(code), "授权码为空");
//        String authenticationStr = RedisUtils.get(getKey(code));
//        if (StrUtil.isBlank(authenticationStr)) {
//            return null;
//        }
//        try {
//            authentication = jsonSerializer.deserialize(authenticationStr, OAuth2Authentication.class);
//        } catch (JsonProcessingException e) {
//            throw new SerializationException("Could not serialize: " + e.getMessage(), e);
//        }
//        RedisUtils.delete(getKey(code));
//        return authentication;
//    }
//
//    private String getKey(String code) {
//        return SecurityConstant.CACHE_TOKEN_PREFIX + code;
//    }
//}
