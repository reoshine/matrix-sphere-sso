package com.roshine.adp.security.service.service;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.databind.Module;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.roshine.adp.base.core.utils.RedisUtils;
import com.roshine.adp.security.service.serializer.JsonSerializer;
import com.roshine.adp.security.service.serializer.mixin.OAuth2AuthorizationConsentMixin;
import lombok.SneakyThrows;
import org.springframework.security.jackson2.SecurityJackson2Modules;
import org.springframework.security.oauth2.server.authorization.JdbcOAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationConsent;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationConsentService;
import org.springframework.security.oauth2.server.authorization.jackson2.OAuth2AuthorizationServerJackson2Module;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2023-09-18 21:42
 */
public class RedisOAuth2AuthorizationConsentService implements OAuth2AuthorizationConsentService {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    static {
        ClassLoader classLoader = JdbcOAuth2AuthorizationService.class.getClassLoader();
        List<Module> securityModules = SecurityJackson2Modules.getModules(classLoader);
        objectMapper.registerModules(securityModules);
        objectMapper.registerModule(new OAuth2AuthorizationServerJackson2Module());
        objectMapper.addMixIn(OAuth2AuthorizationConsent.class, OAuth2AuthorizationConsentMixin.class);
    }

    @SneakyThrows
    @Override
    public void save(OAuth2AuthorizationConsent authorizationConsent) {
        String key = "Consent:" + authorizationConsent.getRegisteredClientId() + ":" + authorizationConsent.getPrincipalName();
        String authorizationConsentStr = objectMapper.writeValueAsString(authorizationConsent);
        RedisUtils.setEx(key, authorizationConsentStr, 10, TimeUnit.MINUTES);
    }

    @Override
    public void remove(OAuth2AuthorizationConsent authorizationConsent) {
        String key = "Consent:" + authorizationConsent.getRegisteredClientId() + ":" + authorizationConsent.getPrincipalName();
        RedisUtils.delete(key);
    }

    @SneakyThrows
    @Override
    public OAuth2AuthorizationConsent findById(String registeredClientId, String principalName) {
        String key = "Consent:" + registeredClientId + ":" + principalName;
        String authorizationConsentStr = RedisUtils.get(key);
        if (StrUtil.isBlank(authorizationConsentStr)) {
            return null;
        }
        JsonSerializer jsonSerializer = new JsonSerializer(new ObjectMapper());
        return objectMapper.readValue(authorizationConsentStr, OAuth2AuthorizationConsent.class);
    }
}
