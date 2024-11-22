package com.roshine.matrixsphere.sso.service.service;

import com.roshine.matrixsphere.sso.client.domain.dto.OAuth2RegisteredClientExtendDTO;
import jakarta.validation.constraints.NotBlank;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2023-10-31 21:08
 */
public interface OAuth2RegisteredClientExtendService {

    /**
     * 根据clientId查询客户端扩展信息
     *
     * @param clientId 客户端id
     * @return OAuth2RegisteredClientExtendDTO
     */
    OAuth2RegisteredClientExtendDTO getByClientId(@NotBlank String clientId);
}
