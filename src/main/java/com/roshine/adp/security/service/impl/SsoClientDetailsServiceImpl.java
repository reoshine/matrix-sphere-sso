package com.roshine.adp.security.service.impl;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.roshine.adp.security.domain.AuthClientDetails;
import com.roshine.adp.security.mapper.SsoAuthClientDetailsMapper;
import com.roshine.adp.security.service.SsoClientDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.provider.ClientDetails;
import org.springframework.security.oauth2.provider.ClientRegistrationException;
import org.springframework.stereotype.Service;

/**
 * @author luoxin
 * @version 1.0.0
 * @date 2023-08-30 20:28
 */
@Service
public class SsoClientDetailsServiceImpl implements SsoClientDetailsService {

    @Autowired
    private SsoAuthClientDetailsMapper ssoAuthClientDetailsMapper;

    @Override
    public ClientDetails loadClientByClientId(String clientId) throws ClientRegistrationException {
        LambdaQueryWrapper<AuthClientDetails> wrapper = Wrappers.<AuthClientDetails>lambdaQuery().eq(AuthClientDetails::getClientId, clientId);
        AuthClientDetails clientDetails = ssoAuthClientDetailsMapper.selectOne(wrapper);
        Assert.isTrue(ObjectUtil.isNotEmpty(clientDetails), "项目不存在");
        return clientDetails;
    }
}
