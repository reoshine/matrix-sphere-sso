package com.roshine.adp.security.service.service;

import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.OAuth2RefreshToken;
import org.springframework.security.oauth2.server.authorization.JdbcOAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.client.JdbcRegisteredClientRepository;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.util.concurrent.TimeUnit;

import static com.roshine.adp.security.service.config.RedisSpringAuthorizationServerConfiguration.REDIS_TEMPLATE_OAUTH2_AUTHORIZATION_BEAN_NAME;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2023-09-17 21:57
 */
@Slf4j
@Service
public class RedisOAuth2AuthorizationService implements OAuth2AuthorizationService {

    /**
     * 根据 id 查询时放入Redis中的部分 key
     */
    public static final String OAUTH2_AUTHORIZATION_ID = "spring-authorization-server:oauth2_authorization:id:";

    /**
     * 根据 token类型、token 查询时放入Redis中的部分 key
     */
    public static final String OAUTH2_AUTHORIZATION_TOKEN_TYPE = "spring-authorization-server:oauth2_authorization:tokenType:";

    private RedisTemplate<String, OAuth2Authorization> redisTemplate;

    private JdbcOAuth2AuthorizationService jdbcOAuth2AuthorizationService;

    @Autowired
    // @formatter:off
    public void setRedisTemplate(@Qualifier(REDIS_TEMPLATE_OAUTH2_AUTHORIZATION_BEAN_NAME) RedisTemplate<String, OAuth2Authorization> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }
    // @formatter:on

    @Autowired
    public void setJdbcOAuth2AuthorizationService(DataSource dataSource) {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        // @formatter:off
        JdbcRegisteredClientRepository jdbcRegisteredClientRepository = new JdbcRegisteredClientRepository(jdbcTemplate);
        this.jdbcOAuth2AuthorizationService = new JdbcOAuth2AuthorizationService(jdbcTemplate, jdbcRegisteredClientRepository);
        // @formatter:on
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

            redisTemplate.delete(OAUTH2_AUTHORIZATION_ID + authorization.getId());

            OAuth2Authorization.Token<OAuth2AccessToken> accessToken = authorization.getAccessToken();
            if (accessToken != null) {
                OAuth2AccessToken token = accessToken.getToken();
                String tokenValue = token.getTokenValue();
                // @formatter:off
                redisTemplate.delete(OAUTH2_AUTHORIZATION_TOKEN_TYPE + OAuth2TokenType.ACCESS_TOKEN.getValue() + ":" + tokenValue);
                // @formatter:on
            }

            OAuth2Authorization.Token<OAuth2RefreshToken> refreshToken = authorization.getRefreshToken();
            if (refreshToken != null) {
                OAuth2RefreshToken token = refreshToken.getToken();
                String tokenValue = token.getTokenValue();
                // @formatter:off
                redisTemplate.delete(OAUTH2_AUTHORIZATION_TOKEN_TYPE + OAuth2TokenType.REFRESH_TOKEN.getValue() + ":" + tokenValue);
                // @formatter:on
            }

            jdbcOAuth2AuthorizationService.remove(authorization);
        }
    }

    @Override
    public OAuth2Authorization findById(String id) {

        long authorizationTimeout = 300;

        // @formatter:off
        OAuth2Authorization oauth2AuthorizationRedis = redisTemplate.opsForValue().get(OAUTH2_AUTHORIZATION_ID + id);
        // @formatter:on

        OAuth2Authorization oauth2AuthorizationResult;
        OAuth2Authorization oauth2AuthorizationByDatabase;

        if (oauth2AuthorizationRedis == null) {
            oauth2AuthorizationByDatabase = jdbcOAuth2AuthorizationService.findById(id);
            log.debug("根据 id：{} 直接查询数据库中的授权：{}", id, oauth2AuthorizationByDatabase);

            if (oauth2AuthorizationByDatabase != null) {
                set(oauth2AuthorizationByDatabase, authorizationTimeout, TimeUnit.SECONDS);
            }

            oauth2AuthorizationResult = oauth2AuthorizationByDatabase;
        }
        else {
            log.debug("根据 id：{} 直接查询Redis中的授权：{}", id, oauth2AuthorizationRedis);
            oauth2AuthorizationResult = oauth2AuthorizationRedis;
        }

        return oauth2AuthorizationResult;
    }

    @Override
    public OAuth2Authorization findByToken(String token, OAuth2TokenType tokenType) {

//        assert tokenType != null;
//        String tokenTypeValue = tokenType.getValue();
        OAuth2Authorization oauth2AuthorizationByRedis = null;
        if (tokenType == null) {
            oauth2AuthorizationByRedis = redisTemplate.opsForValue().get(OAUTH2_AUTHORIZATION_TOKEN_TYPE + "access_token" + ":" + token);
            if (oauth2AuthorizationByRedis == null) {
                oauth2AuthorizationByRedis = redisTemplate.opsForValue().get(OAUTH2_AUTHORIZATION_TOKEN_TYPE + "refresh_token" + ":" + token);
            }
            assert oauth2AuthorizationByRedis != null;
        }

        OAuth2Authorization oauth2AuthorizationResult;
        OAuth2Authorization oauth2AuthorizationByDatabase;

        if (oauth2AuthorizationByRedis == null) {
            oauth2AuthorizationByDatabase = jdbcOAuth2AuthorizationService.findByToken(token, tokenType);
            log.debug("根据 token：{}、tokenType：{} 直接查询数据库中的客户：{}", token, tokenType, oauth2AuthorizationByDatabase);

            if (oauth2AuthorizationByDatabase != null) {

                long authorizationTimeout = 300;

                set(oauth2AuthorizationByDatabase, authorizationTimeout, TimeUnit.SECONDS);
            }

            oauth2AuthorizationResult = oauth2AuthorizationByDatabase;
        }
        else {
            log.debug("根据 token：{}、tokenType：{} 直接查询Redis中的客户：{}", token, tokenType, oauth2AuthorizationByRedis);
            oauth2AuthorizationResult = oauth2AuthorizationByRedis;
        }

        return oauth2AuthorizationResult;
    }

    public void set(@NonNull OAuth2Authorization authorization, long timeout, TimeUnit unit) {

        // @formatter:off
        redisTemplate.opsForValue().set(OAUTH2_AUTHORIZATION_ID + authorization.getId(), authorization, timeout, unit);
        // @formatter:on

        OAuth2Authorization.Token<OAuth2AccessToken> accessToken = authorization.getAccessToken();
        if (accessToken != null) {
            OAuth2AccessToken token = accessToken.getToken();
            if (token != null) {
                String tokenValue = token.getTokenValue();
                // @formatter:off
                redisTemplate.opsForValue().set(OAUTH2_AUTHORIZATION_TOKEN_TYPE + OAuth2TokenType.ACCESS_TOKEN.getValue() + ":" + tokenValue, authorization, timeout, unit);
                // @formatter:on
            }
        }

        OAuth2Authorization.Token<OAuth2RefreshToken> refreshToken = authorization.getRefreshToken();
        if (refreshToken != null) {
            OAuth2RefreshToken token = refreshToken.getToken();
            if (token != null) {
                String tokenValue = token.getTokenValue();
                // @formatter:off
                redisTemplate.opsForValue().set(OAUTH2_AUTHORIZATION_TOKEN_TYPE + OAuth2TokenType.REFRESH_TOKEN.getValue() + ":" + tokenValue, authorization, timeout, unit);
                // @formatter:on
            }
        }

    }

}
