package com.roshine.matrixsphere.sso.app;

import com.roshine.matrixsphere.base.client.response.RPCServiceHelper;
import com.roshine.matrixsphere.sso.client.domain.dto.OAuth2RegisteredClientDTO;
import com.roshine.matrixsphere.sso.client.domain.req.IOAuth2RegisteredClientRequest;
import com.roshine.matrixsphere.sso.client.service.RpcAuthClientDetailsService;
import org.apache.dubbo.config.annotation.DubboReference;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;

@SpringBootTest
class SSOApplicationTests {

    @DubboReference(group = "adp-sso-service", version = "1.0.0")
    private RpcAuthClientDetailsService rpcAuthClientDetailsService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private RegisteredClientRepository registeredClientRepository;

    @Test
    public void test01() {
        IOAuth2RegisteredClientRequest request = new IOAuth2RegisteredClientRequest();
        request.setClientId("adp-management");
        OAuth2RegisteredClientDTO clientDTO = RPCServiceHelper.handleResponse(rpcAuthClientDetailsService.loadClientByClientId(request));
        System.out.println(clientDTO);
    }

    @Test
    public void test02() {
        System.out.println(passwordEncoder.encode("matrix-sphere-secret"));
    }

    @Test
    public void test03() {
        IOAuth2RegisteredClientRequest request = new IOAuth2RegisteredClientRequest();
        request.setClientId("matrix-sphere-matrix");
        OAuth2RegisteredClientDTO matrix = RPCServiceHelper.handleResponse(rpcAuthClientDetailsService.loadClientByClientId(request));
        matrix.setClientSecret("matrix-sphere-secret");

        request.setClientId("matrix-sphere-management");
        OAuth2RegisteredClientDTO management = RPCServiceHelper.handleResponse(rpcAuthClientDetailsService.loadClientByClientId(request));
        management.setClientSecret("matrix-sphere-management-secret");
    }
}
