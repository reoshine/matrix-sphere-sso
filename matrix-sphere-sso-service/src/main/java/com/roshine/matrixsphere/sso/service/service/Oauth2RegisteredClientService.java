package com.roshine.matrixsphere.sso.service.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.roshine.matrixsphere.sso.service.domain.OAuth2RegisteredClient;
import jakarta.validation.constraints.NotBlank;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2023-09-17 20:04
 */
public interface Oauth2RegisteredClientService extends IService<OAuth2RegisteredClient> {

    /**
     * 根据clientId查询授权客户端信息
     *
     * @param clientId 客户端id
     * @return 授权客户端信息
     */
    OAuth2RegisteredClient loadClientByClientId(@NotBlank String clientId);
}
