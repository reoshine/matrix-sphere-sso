package com.roshine.adp.security.service.service.impl;

import com.roshine.adp.base.core.utils.RedisUtils;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2023-09-17 21:57
 */
public class RedisOAuth2AuthorizationService implements OAuth2AuthorizationService {

    private RedisUtils redisUtils;

    @Override
    public void save(OAuth2Authorization authorization) {

    }

    @Override
    public void remove(OAuth2Authorization authorization) {

    }

    @Override
    public OAuth2Authorization findById(String id) {
        return null;
    }

    @Override
    public OAuth2Authorization findByToken(String token, OAuth2TokenType tokenType) {
        return null;
    }
}
