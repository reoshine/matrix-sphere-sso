package com.roshine.adp.security.service.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.Module;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.roshine.adp.security.service.serializer.mixin.OAuth2AuthorizationModule;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.AutowireCapableBeanFactory;
import org.springframework.data.redis.core.RedisOperations;
import org.springframework.http.converter.json.SpringHandlerInstantiator;
import org.springframework.security.jackson2.SecurityJackson2Modules;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationCode;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.jackson2.OAuth2AuthorizationServerJackson2Module;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2023-09-17 21:57
 */
@Slf4j
public class RedisOAuth2AuthorizationService implements OAuth2AuthorizationService {

    private final RegisteredClientRepository registeredClientRepository;

    private static final ObjectMapper objectMapper = new ObjectMapper();

    private static final MessageDigest DIGEST;

    private static final String ID_TO_AUTHORIZATION = "id_to_authorization:";

    private static final String STATE_TO_AUTHORIZATION = "state_to_authorization:";

    private static final String CODE_TO_AUTHORIZATION = "code_to_authorization:";

    private static final String ACCESS_TO_AUTHORIZATION = "access_to_authorization:";

    private static final String REFRESH_TO_AUTHORIZATION = "refresh_to_authorization:";

    private static final String ID_TO_CORRELATIONS = "id_to_correlations:";

    private static final String UID_TO_AUTHORIZATIONS = "uid_to_authorizations:";

    private static final String CID_TO_AUTHORIZATIONS = "cid_to_authorizations:";

    private final RedisOperations<String, String> redisOperations;

    static {
        try {
            DIGEST = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    public RedisOAuth2AuthorizationService (RedisOperations<String, String> redisOperations, RegisteredClientRepository registeredClientRepository, AutowireCapableBeanFactory beanFactory) {
        this.registeredClientRepository = registeredClientRepository;
        this.redisOperations = redisOperations;

//        ClassLoader classLoader = JdbcOAuth2AuthorizationService.class.getClassLoader();
//        List<Module> securityModules = SecurityJackson2Modules.getModules(classLoader);
//        objectMapper.registerModules(securityModules);
//        objectMapper.registerModule(new OAuth2AuthorizationServerJackson2Module());
//        objectMapper.addMixIn(OAuth2Authorization.class, OAuth2AuthorizationMixin.class);
        ClassLoader classLoader = RedisOAuth2AuthorizationService.class.getClassLoader();
        List<Module> securityModules = SecurityJackson2Modules.getModules(classLoader);
        objectMapper.registerModules(securityModules);
        objectMapper.registerModule(new OAuth2AuthorizationServerJackson2Module());
        objectMapper.registerModule(new OAuth2AuthorizationModule());
        objectMapper.setHandlerInstantiator(new SpringHandlerInstantiator(beanFactory));
    }

    @SneakyThrows
    @Override
    public void save(OAuth2Authorization authorization) {
        String registeredClientId = authorization.getRegisteredClientId();
        RegisteredClient registeredClient = registeredClientRepository.findById(registeredClientId);
        Assert.isTrue(ObjectUtil.isNotEmpty(registeredClient), "registeredClient cannot be null");

        Duration codeTimeToLive = registeredClient.getTokenSettings().getAuthorizationCodeTimeToLive();
        Duration accessTokenTimeToLive = registeredClient.getTokenSettings().getAccessTokenTimeToLive();
        Duration refreshTokenTimeToLive = registeredClient.getTokenSettings().getRefreshTokenTimeToLive();
        Duration stateTimeToLive = codeTimeToLive;
        Duration max = authorization.getRefreshToken() == null ? accessTokenTimeToLive : Collections.max(Arrays.asList(accessTokenTimeToLive, refreshTokenTimeToLive));
        Duration authorizationTimeToLive = max;
        Duration correlationsTimeToLive = max;
        Duration uidTimeToLive = max;
        Duration cidTimeToLive = max;

        final String authorizationId = authorization.getId();
        final String idToAuthorizationKey = getIdToAuthorizationKey(authorizationId);
        final String cidToAuthorizationsKey = getCidToAuthorizations(registeredClientId);

        redisOperations.opsForValue().set(idToAuthorizationKey, write(authorization), authorizationTimeToLive.getSeconds(), TimeUnit.SECONDS);
        redisOperations.opsForSet().add(cidToAuthorizationsKey, authorizationId);
        redisOperations.expire(cidToAuthorizationsKey, cidTimeToLive.getSeconds(), TimeUnit.SECONDS);
        Set<String> correlationValues = new HashSet<>();
        Optional.ofNullable(authorization.getAttribute(OAuth2ParameterNames.STATE)).ifPresent(token -> {
            final String stateToAuthorizationKey = getStateToAuthorization((String) token);
            redisOperations.opsForValue().set(stateToAuthorizationKey, authorizationId, stateTimeToLive.getSeconds(), TimeUnit.SECONDS);
            correlationValues.add(stateToAuthorizationKey);
        });
        Optional.ofNullable(authorization.getToken(OAuth2AuthorizationCode.class)).ifPresent(token -> {
            final String codeToAuthorizationKey = getCodeToAuthorization(token.getToken().getTokenValue());
            redisOperations.opsForValue().set(codeToAuthorizationKey, authorizationId, codeTimeToLive.getSeconds(), TimeUnit.SECONDS);
            correlationValues.add(codeToAuthorizationKey);
        });
        Optional.ofNullable(authorization.getAccessToken()).ifPresent(token -> {
            final String accessToAuthorization = getAccessToAuthorization(token.getToken().getTokenValue());
            redisOperations.opsForValue().set(accessToAuthorization, authorizationId, accessTokenTimeToLive.getSeconds(), TimeUnit.SECONDS);
            correlationValues.add(accessToAuthorization);
        });
        Optional.ofNullable(authorization.getRefreshToken()).ifPresent(token -> {
            final String refreshToAuthorization = getRefreshToAuthorization(token.getToken().getTokenValue());
            redisOperations.opsForValue().set(refreshToAuthorization, authorizationId, refreshTokenTimeToLive.getSeconds(), TimeUnit.SECONDS);
            correlationValues.add(refreshToAuthorization);
        });
        if (CollUtil.isNotEmpty(correlationValues)) {
            redisOperations.opsForSet().add(getIdToCorrelations(authorizationId), correlationValues.toArray(String[]::new));
            redisOperations.expire(getIdToCorrelations(authorizationId), correlationsTimeToLive.getSeconds(), TimeUnit.SECONDS);
        }
    }

    @Override
    public void remove(OAuth2Authorization authorization) {
        List<String> keysToRemove = new ArrayList<>();
        keysToRemove.add(getIdToAuthorizationKey(authorization.getId()));
        keysToRemove.add(getIdToCorrelations(authorization.getId()));
        Optional.ofNullable(redisOperations.opsForSet().members(getIdToCorrelations(authorization.getId()))).ifPresent(keysToRemove::addAll);
        redisOperations.delete(keysToRemove);
        final String clientId = authorization.getRegisteredClientId();
        redisOperations.opsForSet().remove(getCidToAuthorizations(clientId), authorization.getId());
    }

    @Override
    public OAuth2Authorization findById(String id) {
        return Optional.ofNullable(redisOperations.opsForValue().get(getIdToAuthorizationKey(id))).map(this::parse).orElse(null);
    }

    @Override
    public OAuth2Authorization findByToken(String token, OAuth2TokenType tokenType) {

        if (tokenType == null) {
            return Optional.ofNullable(redisOperations.opsForValue().get(getStateToAuthorization(token)))
                    .or(() -> Optional.ofNullable(redisOperations.opsForValue().get(getCodeToAuthorization(token))))
                    .or(() -> Optional.ofNullable(redisOperations.opsForValue().get(getAccessToAuthorization(token))))
                    .or(() -> Optional.ofNullable(redisOperations.opsForValue().get(getRefreshToAuthorization(token))))
                    .map(this::findById).orElse(null);
        } else if (OAuth2ParameterNames.STATE.equals(tokenType.getValue())) {
            return Optional.ofNullable(redisOperations.opsForValue().get(getStateToAuthorization(token))).map(this::findById).orElse(null);
        } else if (OAuth2ParameterNames.CODE.equals(tokenType.getValue())) {
            return Optional.ofNullable(redisOperations.opsForValue().get(getCodeToAuthorization(token))).map(this::findById).orElse(null);
        } else if (OAuth2TokenType.ACCESS_TOKEN.equals(tokenType)) {
            return Optional.ofNullable(redisOperations.opsForValue().get(getAccessToAuthorization(token))).map(this::findById).orElse(null);
        } else if (OAuth2TokenType.REFRESH_TOKEN.equals(tokenType)) {
            return Optional.ofNullable(redisOperations.opsForValue().get(getRefreshToAuthorization(token))).map(this::findById).orElse(null);
        }
        return null;
    }

    private String getIdToAuthorizationKey(String authorizationId) {
        return ID_TO_AUTHORIZATION + authorizationId;
    }

    private String getStateToAuthorization(String state) {
        return STATE_TO_AUTHORIZATION + generateKey(state);
    }

    private String getCodeToAuthorization(String code) {
        return CODE_TO_AUTHORIZATION + generateKey(code);
    }

    private String getAccessToAuthorization(String accessToken) {
        return ACCESS_TO_AUTHORIZATION + generateKey(accessToken);
    }

    private String getRefreshToAuthorization(String refreshToken) {
        return REFRESH_TO_AUTHORIZATION + generateKey(refreshToken);
    }

    private String getIdToCorrelations(String authorizationId) {
        return ID_TO_CORRELATIONS + authorizationId;
    }

    public String getCidToAuthorizations(String clientId) {
        return CID_TO_AUTHORIZATIONS + clientId;
    }

    protected static String generateKey(String rawKey) {
        byte[] bytes = DIGEST.digest(rawKey.getBytes(StandardCharsets.UTF_8));
        return String.format("%032x", new BigInteger(1, bytes));
    }

    private String write(Object data) {
        try {
            return new String(objectMapper.writeValueAsBytes(data));
        } catch (Exception e) {
            throw new IllegalArgumentException(e.getMessage(), e);
        }
    }

    private OAuth2Authorization parse(String data) {
        try {
            return objectMapper.readValue(data, new TypeReference<>() {});
        } catch (Exception e) {
            throw new IllegalArgumentException(e.getMessage(), e);
        }
    }
}
