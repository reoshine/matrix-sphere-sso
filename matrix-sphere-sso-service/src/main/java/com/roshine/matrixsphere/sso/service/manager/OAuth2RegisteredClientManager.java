package com.roshine.matrixsphere.sso.service.manager;

import com.baomidou.mybatisplus.extension.service.IService;
import com.roshine.matrixsphere.sso.service.domain.OAuth2RegisteredClient;

import java.util.List;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2023-09-22 21:08
 */
public interface OAuth2RegisteredClientManager extends IService<OAuth2RegisteredClient> {

    /**
     * 获取所有客户端信息及客户端扩展信息
     * @return
     */
    List<OAuth2RegisteredClient> getRegisteredClients();
}
