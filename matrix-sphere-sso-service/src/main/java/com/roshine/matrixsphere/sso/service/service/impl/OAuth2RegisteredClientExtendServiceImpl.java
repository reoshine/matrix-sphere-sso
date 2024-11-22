package com.roshine.matrixsphere.sso.service.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import com.roshine.matrixsphere.sso.client.domain.dto.OAuth2RegisteredClientExtendDTO;
import com.roshine.matrixsphere.sso.service.domain.OAuth2RegisteredClientExtendDO;
import com.roshine.matrixsphere.sso.service.manager.OAuth2RegisteredClientExtendManager;
import com.roshine.matrixsphere.sso.service.service.OAuth2RegisteredClientExtendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2023-10-31 21:11
 */
@Service
public class OAuth2RegisteredClientExtendServiceImpl implements OAuth2RegisteredClientExtendService {

    @Autowired
    private OAuth2RegisteredClientExtendManager registeredClientExtendManager;

    @Override
    public OAuth2RegisteredClientExtendDTO getByClientId(String clientId) {
        OAuth2RegisteredClientExtendDO registeredClientExtendDO = registeredClientExtendManager.lambdaQuery()
                .eq(OAuth2RegisteredClientExtendDO::getClientId, clientId)
                .one();
        Assert.isTrue(ObjectUtil.isNotEmpty(registeredClientExtendDO), "客户端扩展信息为空");
        return BeanUtil.copyProperties(registeredClientExtendDO, OAuth2RegisteredClientExtendDTO.class);
    }
}
