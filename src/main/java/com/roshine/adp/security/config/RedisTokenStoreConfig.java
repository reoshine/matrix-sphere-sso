package com.roshine.adp.security.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.roshine.adp.security.constants.SecurityConstant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.security.oauth2.provider.token.TokenStore;
import org.springframework.security.oauth2.provider.token.store.redis.RedisTokenStore;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2022-06-26 13:31
 * @description
 */
@Configuration
public class RedisTokenStoreConfig {

    @Autowired
    private RedisConnectionFactory redisConnectionFactory;

    @Bean
    public TokenStore tokenStore() {
        RedisTokenStore tokenStore = new RedisTokenStore(redisConnectionFactory);
        tokenStore.setSerializationStrategy(new JacksonRedisTokenStoreSerializationStrategy(new JsonSerializer(new ObjectMapper())));
        tokenStore.setPrefix(SecurityConstant.CACHE_TOKEN_PREFIX);
        return tokenStore;
    }
}
