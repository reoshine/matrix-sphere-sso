package com.roshine.adp.security.service.service.impl;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.roshine.adp.security.service.domain.Oauth2RegisteredClient;
import com.roshine.adp.security.service.mapper.Oauth2RegisteredClientMapper;
import com.roshine.adp.security.service.service.Oauth2RegisteredClientService;
import org.springframework.stereotype.Service;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2023-09-17 20:04
 */
@Service
public class Oauth2RegisteredClientServiceImpl extends ServiceImpl<Oauth2RegisteredClientMapper, Oauth2RegisteredClient> implements Oauth2RegisteredClientService {

    @Override
    public Oauth2RegisteredClient loadClientByClientId(String clientId) {
        Oauth2RegisteredClient registeredClient = this.lambdaQuery().eq(Oauth2RegisteredClient::getClientId, clientId).one();
        Assert.isTrue(ObjectUtil.isNotEmpty(registeredClient), "客户端信息未找到");
        return registeredClient;
    }
}
