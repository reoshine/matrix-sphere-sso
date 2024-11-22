package com.roshine.matrixsphere.sso.service.manager.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.roshine.matrixsphere.sso.service.domain.OAuth2RegisteredClient;
import com.roshine.matrixsphere.sso.service.domain.OAuth2RegisteredClientExtendDO;
import com.roshine.matrixsphere.sso.service.manager.OAuth2RegisteredClientExtendManager;
import com.roshine.matrixsphere.sso.service.manager.OAuth2RegisteredClientManager;
import com.roshine.matrixsphere.sso.service.mapper.OAuth2RegisteredClientMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2023-09-22 21:10
 */
@Service
public class OAuth2RegisteredClientManagerImpl extends ServiceImpl<OAuth2RegisteredClientMapper, OAuth2RegisteredClient> implements OAuth2RegisteredClientManager {

    @Autowired
    private RegisteredClientRepository registeredClientRepository;

    @Autowired
    private OAuth2RegisteredClientExtendManager registeredClientExtendManager;

    @Override
    public List<OAuth2RegisteredClient> getRegisteredClients() {
        List<OAuth2RegisteredClient> list = this.list();
        if (CollUtil.isEmpty(list)) {
            return Collections.emptyList();
        }
        List<String> registeredClientIds = list.parallelStream().map(OAuth2RegisteredClient::getClientId).toList();

        List<RegisteredClient> registeredClientList = registeredClientIds.parallelStream()
                .map(registeredClientId -> registeredClientRepository.findByClientId(registeredClientId)).toList();
        Assert.isTrue(CollUtil.isNotEmpty(registeredClientList), "已注册的客户端信息为空");
        list = BeanUtil.copyToList(registeredClientList, OAuth2RegisteredClient.class);
        List<OAuth2RegisteredClientExtendDO> registeredClientExtendList = registeredClientExtendManager.lambdaQuery()
                .in(OAuth2RegisteredClientExtendDO::getClientId, registeredClientIds).list();
        if (CollUtil.isEmpty(registeredClientExtendList)) {
            return list;
        }
        Map<String, String> clientIdWithSuccessUriMap = registeredClientExtendList.parallelStream().
                collect(Collectors.toMap(OAuth2RegisteredClientExtendDO::getClientId, OAuth2RegisteredClientExtendDO::getSuccessRedirectUri, (k1, k2) -> k1));
        list.forEach(item -> {
            if (clientIdWithSuccessUriMap.containsKey(item.getClientId())) {
                item.setSuccessRedirectUri(clientIdWithSuccessUriMap.get(item.getClientId()));
                item.setClientSecret(item.getClientId() + "-secret");
            }
        });
        return list;
    }
}
