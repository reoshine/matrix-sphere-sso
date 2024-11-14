package com.roshine.adp.security.service.manager.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.roshine.adp.security.service.domain.OAuth2RegisteredClient;
import com.roshine.adp.security.service.manager.OAuth2RegisteredClientManager;
import com.roshine.adp.security.service.mapper.OAuth2RegisteredClientMapper;
import org.springframework.stereotype.Service;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2023-09-22 21:10
 */
@Service
public class OAuth2RegisteredClientManagerImpl extends ServiceImpl<OAuth2RegisteredClientMapper, OAuth2RegisteredClient> implements OAuth2RegisteredClientManager {
}
