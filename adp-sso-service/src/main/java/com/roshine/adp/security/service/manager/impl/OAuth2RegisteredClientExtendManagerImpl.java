package com.roshine.adp.security.service.manager.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.roshine.adp.security.service.domain.OAuth2RegisteredClientExtendDO;
import com.roshine.adp.security.service.manager.OAuth2RegisteredClientExtendManager;
import com.roshine.adp.security.service.mapper.OAuth2RegisteredClientExtendMapper;
import org.springframework.stereotype.Service;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2023-10-31 21:08
 */
@Service
public class OAuth2RegisteredClientExtendManagerImpl extends ServiceImpl<OAuth2RegisteredClientExtendMapper, OAuth2RegisteredClientExtendDO> implements OAuth2RegisteredClientExtendManager {
}
