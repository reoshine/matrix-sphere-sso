package com.roshine.adp.security.service.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.roshine.adp.base.core.utils.RedisUtils;
import com.roshine.adp.security.service.constants.SecurityConstant;
import com.roshine.adp.security.service.util.ObjectMapperUtils;
import lombok.NonNull;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.OAuth2RefreshToken;
import org.springframework.security.oauth2.server.authorization.JdbcOAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.client.JdbcRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.util.concurrent.TimeUnit;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2023-09-17 21:57
 */
@Slf4j
@Service
public class RedisOAuth2AuthorizationService implements OAuth2AuthorizationService {

    private JdbcOAuth2AuthorizationService jdbcOAuth2AuthorizationService;

    @Autowired
    private RegisteredClientRepository clientRepository;

    private final ObjectMapper objectMapper = ObjectMapperUtils.objectMapper();

    @Autowired
    public void setJdbcOAuth2AuthorizationService(DataSource dataSource) {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        JdbcRegisteredClientRepository jdbcRegisteredClientRepository = new JdbcRegisteredClientRepository(jdbcTemplate);
        this.jdbcOAuth2AuthorizationService = new JdbcOAuth2AuthorizationService(jdbcTemplate, jdbcRegisteredClientRepository);
    }

    @Override
    public void save(OAuth2Authorization authorization) {
        if (authorization != null) {
            long authorizationTimeout = 300;
            set(authorization, authorizationTimeout, TimeUnit.SECONDS);
            jdbcOAuth2AuthorizationService.save(authorization);
        }
    }

    @Override
    public void remove(OAuth2Authorization authorization) {
        if (authorization != null) {
            RedisUtils.delete(SecurityConstant.ID_TO_AUTHORIZATION + authorization.getId());
            OAuth2Authorization.Token<OAuth2AccessToken> accessToken = authorization.getAccessToken();
            if (accessToken != null) {
                OAuth2AccessToken token = accessToken.getToken();
                String tokenValue = token.getTokenValue();
                RedisUtils.delete(SecurityConstant.OAUTH2_AUTHORIZATION_TOKEN_TYPE + OAuth2TokenType.ACCESS_TOKEN.getValue() + ":" + tokenValue);
            }

            OAuth2Authorization.Token<OAuth2RefreshToken> refreshToken = authorization.getRefreshToken();
            if (refreshToken != null) {
                OAuth2RefreshToken token = refreshToken.getToken();
                String tokenValue = token.getTokenValue();
                RedisUtils.delete(SecurityConstant.OAUTH2_AUTHORIZATION_TOKEN_TYPE + OAuth2TokenType.REFRESH_TOKEN.getValue() + ":" + tokenValue);
            }
            jdbcOAuth2AuthorizationService.remove(authorization);
        }
    }

    @SneakyThrows
    @Override
    public OAuth2Authorization findById(String id) {
        String oAuth2AuthorizationStr = RedisUtils.get(SecurityConstant.ID_TO_AUTHORIZATION + id);
        return objectMapper.readValue(oAuth2AuthorizationStr, OAuth2Authorization.class);
    }

    @SneakyThrows
    @Override
    public OAuth2Authorization findByToken(String token, OAuth2TokenType tokenType) {
//        assert tokenType != null;
//        String tokenTypeValue = tokenType.getValue();
        OAuth2Authorization oauth2AuthorizationByRedis = null;
        if (tokenType == null) {
            String OAuth2AuthorizationStr = RedisUtils.get(SecurityConstant.OAUTH2_AUTHORIZATION_TOKEN_TYPE + "access_token" + ":" + token);
            oauth2AuthorizationByRedis = objectMapper.readValue(OAuth2AuthorizationStr, OAuth2Authorization.class);
            if (oauth2AuthorizationByRedis == null) {
                String authorizationStr = RedisUtils.get(SecurityConstant.OAUTH2_AUTHORIZATION_TOKEN_TYPE + "refresh_token" + ":" + token);
                oauth2AuthorizationByRedis = objectMapper.readValue(OAuth2AuthorizationStr, OAuth2Authorization.class);
            }
            assert oauth2AuthorizationByRedis != null;
        }

        OAuth2Authorization oauth2AuthorizationResult;
        OAuth2Authorization oauth2AuthorizationByDatabase;

        if (oauth2AuthorizationByRedis == null) {
            oauth2AuthorizationByDatabase = jdbcOAuth2AuthorizationService.findByToken(token, tokenType);
//            String tokenTypeKey = SecurityConstant.OAUTH2_AUTHORIZATION_TOKEN_TYPE + ":" + tokenType.getValue() + ":" + token;
//            String oauth2AuthorizationStr = RedisUtils.get(tokenTypeKey);
//            oauth2AuthorizationByDatabase = objectMapper.readValue(oauth2AuthorizationStr, OAuth2Authorization.class);
            log.info("根据 token：{}、tokenType：{} 直接查询数据库中的客户：{}", token, tokenType, oauth2AuthorizationByDatabase);
            if (oauth2AuthorizationByDatabase != null) {
                long authorizationTimeout = 300;
                set(oauth2AuthorizationByDatabase, authorizationTimeout, TimeUnit.SECONDS);
            }
            oauth2AuthorizationResult = oauth2AuthorizationByDatabase;
        } else {
            log.info("根据 token：{}、tokenType：{} 直接查询Redis中的客户：{}", token, tokenType, oauth2AuthorizationByRedis);
            oauth2AuthorizationResult = oauth2AuthorizationByRedis;
        }
        return oauth2AuthorizationResult;
    }

    @SneakyThrows
    public void set(@NonNull OAuth2Authorization authorization, long timeout, TimeUnit unit) {
        RedisUtils.setEx(SecurityConstant.ID_TO_AUTHORIZATION + authorization.getId(), objectMapper.writeValueAsString(authorization), timeout, unit);
        OAuth2Authorization.Token<OAuth2AccessToken> accessToken = authorization.getAccessToken();
        if (accessToken != null) {
            OAuth2AccessToken token = accessToken.getToken();
            if (token != null) {
                String tokenValue = token.getTokenValue();
                RedisUtils.setEx(SecurityConstant.OAUTH2_AUTHORIZATION_TOKEN_TYPE + OAuth2TokenType.ACCESS_TOKEN.getValue() + ":" + tokenValue, objectMapper.writeValueAsString(authorization), timeout, unit);
            }
        }

        OAuth2Authorization.Token<OAuth2RefreshToken> refreshToken = authorization.getRefreshToken();
        if (refreshToken != null) {
            OAuth2RefreshToken token = refreshToken.getToken();
            if (token != null) {
                String tokenValue = token.getTokenValue();
                RedisUtils.setEx(SecurityConstant.OAUTH2_AUTHORIZATION_TOKEN_TYPE + OAuth2TokenType.REFRESH_TOKEN.getValue() + ":" + tokenValue, objectMapper.writeValueAsString(authorization), timeout, unit);
            }
        }
    }
}
