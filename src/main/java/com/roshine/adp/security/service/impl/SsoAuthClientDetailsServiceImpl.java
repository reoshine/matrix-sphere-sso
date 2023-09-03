package com.roshine.adp.security.service.impl;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.dubbo.config.annotation.Reference;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.roshine.adp.management.client.rpc.RpcBmcProjectService;
import com.roshine.adp.security.domain.AuthClientDetails;
import com.roshine.adp.security.mapper.SsoAuthClientDetailsMapper;
import com.roshine.adp.security.service.SsoAuthClientDetailsService;
import org.springframework.security.oauth2.provider.ClientRegistrationException;
import org.springframework.stereotype.Service;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2022-06-19 0:48
 * @description
 */
@Service
public class SsoAuthClientDetailsServiceImpl extends ServiceImpl<SsoAuthClientDetailsMapper, AuthClientDetails> implements SsoAuthClientDetailsService {

    @Reference(group = "adp-management-service", version = "1.0.0")
    private RpcBmcProjectService rpcBmcProjectService;

    @Override
    public AuthClientDetails loadClientByClientId(String clientId) throws ClientRegistrationException {
        AuthClientDetails clientDetails = this.lambdaQuery().eq(AuthClientDetails::getClientId, clientId).one();
        Assert.isTrue(ObjectUtil.isNotEmpty(clientDetails), "项目不存在");
        return clientDetails;
    }
}
