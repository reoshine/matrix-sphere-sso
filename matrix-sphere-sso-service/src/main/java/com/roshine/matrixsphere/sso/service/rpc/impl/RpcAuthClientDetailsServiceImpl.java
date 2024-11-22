package com.roshine.matrixsphere.sso.service.rpc.impl;

import cn.hutool.core.bean.BeanUtil;
import com.roshine.matrixsphere.base.client.response.AbstractServiceCallback;
import com.roshine.matrixsphere.base.client.response.ServiceResponse;
import com.roshine.matrixsphere.base.client.response.ServiceTemplate;
import com.roshine.matrixsphere.sso.client.domain.dto.OAuth2RegisteredClientDTO;
import com.roshine.matrixsphere.sso.client.domain.dto.OAuth2RegisteredClientExtendDTO;
import com.roshine.matrixsphere.sso.client.domain.req.IOAuth2RegisteredClientRequest;
import com.roshine.matrixsphere.sso.client.service.RpcAuthClientDetailsService;
import com.roshine.matrixsphere.sso.service.service.OAuth2RegisteredClientExtendService;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.stereotype.Component;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2023-09-05 22:19
 */
@Component
@DubboService(version = "${spring.rpc.version}", group = "${spring.rpc.group}", interfaceClass = RpcAuthClientDetailsService.class)
public class RpcAuthClientDetailsServiceImpl implements RpcAuthClientDetailsService {

    @Autowired
    private ServiceTemplate serviceTemplate;

    @Autowired
    private RegisteredClientRepository registeredClientRepository;

    @Autowired
    private OAuth2RegisteredClientExtendService registeredClientExtendService;

    @Override
    public ServiceResponse<OAuth2RegisteredClientDTO> loadClientByClientId(IOAuth2RegisteredClientRequest request) {
        return serviceTemplate.execute(request, new AbstractServiceCallback<>() {
            @Override
            public ServiceResponse<OAuth2RegisteredClientDTO> doInOperation(ServiceResponse<OAuth2RegisteredClientDTO> response) throws Exception {
                RegisteredClient registeredClient = registeredClientRepository.findByClientId(request.getClientId());
                OAuth2RegisteredClientDTO oAuth2RegisteredClientDTO = BeanUtil.copyProperties(registeredClient, OAuth2RegisteredClientDTO.class);
                OAuth2RegisteredClientExtendDTO registeredClientExtendDTO = registeredClientExtendService.getByClientId(request.getClientId());
                oAuth2RegisteredClientDTO.setSuccessRedirectUri(registeredClientExtendDTO.getSuccessRedirectUri());
                return response.setBody(oAuth2RegisteredClientDTO);
            }
        });
    }
}
