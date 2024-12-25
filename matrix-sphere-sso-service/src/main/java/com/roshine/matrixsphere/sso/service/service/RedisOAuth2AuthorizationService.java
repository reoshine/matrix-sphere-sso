package com.roshine.matrixsphere.sso.service.service;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.Module;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.roshine.matrixsphere.base.core.utils.RedisUtils;
import com.roshine.matrixsphere.sso.service.constants.SecurityConstant;
import com.roshine.matrixsphere.sso.service.mixin.module.OAuth2AuthorizationModule;
import com.roshine.matrixsphere.sso.service.util.ObjectMapperUtils;
import lombok.Setter;
import org.springframework.beans.factory.config.AutowireCapableBeanFactory;
import org.springframework.http.converter.json.SpringHandlerInstantiator;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.jackson2.SecurityJackson2Modules;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationCode;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.jackson2.OAuth2AuthorizationServerJackson2Module;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2023-09-17 21:57
 */
//@Slf4j
//@Service
public class RedisOAuth2AuthorizationService implements OAuth2AuthorizationService {


    private final RegisteredClientRepository clientRepository;

    @Setter
    private ObjectMapper objectMapper = ObjectMapperUtils.objectMapper();

    public RedisOAuth2AuthorizationService(RegisteredClientRepository clientRepository, AutowireCapableBeanFactory beanFactory) {
        this.clientRepository = clientRepository;
        ClassLoader classLoader = this.getClass().getClassLoader();
        List<Module> securityModules = SecurityJackson2Modules.getModules(classLoader);
        objectMapper.registerModules(securityModules);
        objectMapper.registerModule(new OAuth2AuthorizationServerJackson2Module());
        objectMapper.registerModule(new OAuth2AuthorizationModule());
        objectMapper.setHandlerInstantiator(new SpringHandlerInstantiator(beanFactory));
    }

    @Override
    public void save(OAuth2Authorization authorization) {
        final String clientId = authorization.getRegisteredClientId();
        RegisteredClient registeredClient = clientRepository.findById(clientId);
        org.springframework.util.Assert.notNull(registeredClient, "Registered client must not be null");

        Duration codeTtl = registeredClient.getTokenSettings().getAuthorizationCodeTimeToLive();
        Duration accessTokenTtl = registeredClient.getTokenSettings().getAccessTokenTimeToLive();
        Duration refreshTokenTtl = registeredClient.getTokenSettings().getRefreshTokenTimeToLive();
        Duration stateTtl = codeTtl;
        Duration max = authorization.getRefreshToken() == null ?
                accessTokenTtl : Collections.max(Arrays.asList(accessTokenTtl, refreshTokenTtl));
        Duration authorizationTtl = max;
        Duration correlationsTtl = max;
        Duration uidTtl = max;
        Duration cidTtl = max;

        final String authorizationId = authorization.getId();
        final String idToAuthorizationKey = SecurityConstant.getIdToAuthorizationKey(authorizationId);
        final String cidToAuthorizationsKey = SecurityConstant.getCidToAuthorizations(clientId);

        RedisUtils.setEx(idToAuthorizationKey, write(authorization), authorizationTtl.getSeconds(), TimeUnit.SECONDS);
        RedisUtils.sAdd(cidToAuthorizationsKey, authorizationId);
        RedisUtils.expire(cidToAuthorizationsKey, cidTtl.getSeconds(), TimeUnit.SECONDS);

        Set<String> correlationValues = new HashSet<>();
        Optional.ofNullable(authorization.getAttribute(OAuth2ParameterNames.STATE)).ifPresent(token -> {
            final String stateToAuthorizationKey = SecurityConstant.getStateToAuthorization((String) token);
            RedisUtils.setEx(stateToAuthorizationKey, authorizationId, stateTtl.getSeconds(), TimeUnit.SECONDS);
            correlationValues.add(stateToAuthorizationKey);
        });
        Optional.ofNullable(authorization.getToken(OAuth2AuthorizationCode.class)).ifPresent(token -> {
            final String codeToAuthorizationKey = SecurityConstant.getCodeToAuthorization(token.getToken().getTokenValue());
            RedisUtils.setEx(codeToAuthorizationKey, authorizationId, codeTtl.getSeconds(), TimeUnit.SECONDS);
            correlationValues.add(codeToAuthorizationKey);
        });
        Optional.ofNullable(authorization.getAccessToken()).ifPresent(token -> {
            final String accessToAuthorization = SecurityConstant.getAccessToAuthorization(token.getToken().getTokenValue());
            RedisUtils.setEx(accessToAuthorization, authorizationId, accessTokenTtl.getSeconds(), TimeUnit.SECONDS);
            correlationValues.add(accessToAuthorization);
        });
        Optional.ofNullable(authorization.getRefreshToken()).ifPresent(token -> {
            final String refreshToAuthorization = SecurityConstant.getRefreshToAuthorization(token.getToken().getTokenValue());
            RedisUtils.setEx(refreshToAuthorization, authorizationId, refreshTokenTtl.getSeconds(), TimeUnit.SECONDS);
            correlationValues.add(refreshToAuthorization);
        });
        if (!CollectionUtils.isEmpty(correlationValues)) {
            RedisUtils.sAdd(SecurityConstant.getIdToCorrelations(authorizationId), correlationValues.toArray(String[]::new));
            RedisUtils.expire(SecurityConstant.getIdToCorrelations(authorizationId), correlationsTtl.getSeconds(), TimeUnit.SECONDS);
        }
    }

    @Override
    public void remove(OAuth2Authorization authorization) {
        List<String> keysToRemove = new ArrayList<>();
        keysToRemove.add(SecurityConstant.getIdToAuthorizationKey(authorization.getId()));
        keysToRemove.add(SecurityConstant.getIdToCorrelations(authorization.getId()));
        Optional.ofNullable(RedisUtils.setMembers(SecurityConstant.getIdToCorrelations(authorization.getId())))
                .ifPresent(keysToRemove::addAll);
        RedisUtils.delete(keysToRemove);

        final String clientId = authorization.getRegisteredClientId();
        RedisUtils.sRemove(SecurityConstant.getCidToAuthorizations(clientId), authorization.getId());
    }

    @Override
    public OAuth2Authorization findById(String id) {
        return Optional.ofNullable(RedisUtils.get(SecurityConstant.getIdToAuthorizationKey(id))).map(this::parse).orElse(null);
    }

    @Override
    public OAuth2Authorization findByToken(String token, OAuth2TokenType tokenType) {
        Assert.hasText(token, "token cannot be empty");
        if (tokenType == null) {
            String id = RedisUtils.get(SecurityConstant.getStateToAuthorization(token));
            if (StrUtil.isBlank(id)) {
                id = RedisUtils.get(SecurityConstant.getCodeToAuthorization(token));
            }
            if (StrUtil.isBlank(id)) {
                id = RedisUtils.get(SecurityConstant.getAccessToAuthorization(token));
            }
            if (StrUtil.isBlank(id)) {
                id = RedisUtils.get(SecurityConstant.getRefreshToAuthorization(token));
            }
            if (StrUtil.isBlank(id)) {
                return null;
            }
            OAuth2Authorization authorization = findById(id);
            boolean authenticated = ((UsernamePasswordAuthenticationToken)authorization.getAttributes().get("java.security.Principal")).isAuthenticated();
            return authorization;
        } else if (OAuth2ParameterNames.STATE.equals(tokenType.getValue())) {
            return Optional.ofNullable(RedisUtils.get(SecurityConstant.getStateToAuthorization(token))).map(this::findById).orElse(null);
        } else if (OAuth2ParameterNames.CODE.equals(tokenType.getValue())) {
            return Optional.ofNullable(RedisUtils.get(SecurityConstant.getCodeToAuthorization(token))).map(this::findById).orElse(null);
        } else if (OAuth2TokenType.ACCESS_TOKEN.equals(tokenType)) {
            return Optional.ofNullable(RedisUtils.get(SecurityConstant.getAccessToAuthorization(token))).map(this::findById).orElse(null);
        } else if (OAuth2TokenType.REFRESH_TOKEN.equals(tokenType)) {
            return Optional.ofNullable(RedisUtils.get(SecurityConstant.getRefreshToAuthorization(token))).map(this::findById).orElse(null);
        }
        return null;
    }

    private String write(Object data) {
        try {
            return this.objectMapper.writeValueAsString(data);
        } catch (Exception ex) {
            throw new IllegalArgumentException(ex.getMessage(), ex);
        }
    }

    private OAuth2Authorization parse(String data) {
        try {
            return this.objectMapper.readValue(data, new TypeReference<>() {
            });
        } catch (Exception ex) {
            throw new IllegalArgumentException(ex.getMessage(), ex);
        }
    }
}
