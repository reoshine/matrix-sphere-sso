package com.roshine.matrixsphere.sso.service.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.roshine.matrixsphere.base.core.utils.RedisUtils;
import com.roshine.matrixsphere.sso.service.util.ObjectMapperUtils;
import lombok.Setter;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationConsent;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationConsentService;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * @author roshine
 * @version 1.0.0
 * @since 2025-05-18 下午10:43
 */
public class RedisAuthorizationConsentService implements OAuth2AuthorizationConsentService {

    private final RegisteredClientRepository clientRepository;

    @Setter
    private ObjectMapper objectMapper = ObjectMapperUtils.objectMapper();

    public RedisAuthorizationConsentService(RegisteredClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Override
    public void save(OAuth2AuthorizationConsent authorizationConsent) {
        String registeredClientId = authorizationConsent.getRegisteredClientId();
        String principalName = authorizationConsent.getPrincipalName();
        RegisteredClient registeredClient = clientRepository.findByClientId(registeredClientId);
        Duration authorizationCodeTimeToLive = registeredClient.getTokenSettings().getAuthorizationCodeTimeToLive();
        RedisUtils.setEx(registeredClientId + authorizationConsent.getPrincipalName(), write(authorizationConsent), authorizationCodeTimeToLive.getSeconds(), TimeUnit.SECONDS);
    }

    @Override
    public void remove(OAuth2AuthorizationConsent authorizationConsent) {
        String registeredClientId = authorizationConsent.getRegisteredClientId();
        String principalName = authorizationConsent.getPrincipalName();
        RedisUtils.delete(registeredClientId + authorizationConsent.getPrincipalName());
    }

    @Override
    public OAuth2AuthorizationConsent findById(String registeredClientId, String principalName) {
        String authorizationConsentStr = RedisUtils.get(registeredClientId + principalName);
        return parse(authorizationConsentStr);
    }

    private String write(Object data) {
        try {
            return this.objectMapper.writeValueAsString(data);
        } catch (Exception ex) {
            throw new IllegalArgumentException(ex.getMessage(), ex);
        }
    }

    private OAuth2AuthorizationConsent parse(String data) {
        try {
            return this.objectMapper.readValue(data, new TypeReference<>() {
            });
        } catch (Exception ex) {
            throw new IllegalArgumentException(ex.getMessage(), ex);
        }
    }
}
