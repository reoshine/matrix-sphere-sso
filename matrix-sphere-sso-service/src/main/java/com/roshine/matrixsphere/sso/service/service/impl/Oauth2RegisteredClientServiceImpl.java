package com.roshine.matrixsphere.sso.service.service.impl;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.roshine.matrixsphere.sso.service.domain.OAuth2RegisteredClient;
import com.roshine.matrixsphere.sso.service.mapper.OAuth2RegisteredClientMapper;
import com.roshine.matrixsphere.sso.service.service.Oauth2RegisteredClientService;
import org.springframework.stereotype.Service;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2023-09-17 20:04
 */
@Service
public class Oauth2RegisteredClientServiceImpl extends ServiceImpl<OAuth2RegisteredClientMapper, OAuth2RegisteredClient> implements Oauth2RegisteredClientService {

    @Override
    public OAuth2RegisteredClient loadClientByClientId(String clientId) {
        OAuth2RegisteredClient registeredClient = this.lambdaQuery().eq(OAuth2RegisteredClient::getClientId, clientId).one();
        Assert.isTrue(ObjectUtil.isNotEmpty(registeredClient), "客户端信息未找到");
        return registeredClient;
    }
}
