package com.roshine.adp.security.client.service;

import com.roshine.adp.base.client.response.ServiceResponse;
import com.roshine.adp.security.client.domain.AuthClientDetailsDTO;
import com.roshine.adp.security.client.domain.req.IAuthClientDetailsRequest;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2023-09-05 22:18
 */
public interface RpcAuthClientDetailsService {

    /**
     * 根据clientId查询授权客户端信息
     *
     * @param request clientId
     * @return 授权客户端信息
     */
    ServiceResponse<AuthClientDetailsDTO> loadClientByClientId(IAuthClientDetailsRequest request);
}
