package com.roshine.adp.security.app;

import com.roshine.adp.base.client.response.RPCServiceHelper;
import com.roshine.adp.security.client.domain.dto.OAuth2RegisteredClientDTO;
import com.roshine.adp.security.client.domain.req.IOAuth2RegisteredClientRequest;
import com.roshine.adp.security.client.service.RpcAuthClientDetailsService;
import org.apache.dubbo.config.annotation.DubboReference;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootTest
class SecurityApplicationTests {

    @DubboReference(group = "adp-sso-service", version = "1.0.0")
    private RpcAuthClientDetailsService rpcAuthClientDetailsService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    public void test01() {
        IOAuth2RegisteredClientRequest request = new IOAuth2RegisteredClientRequest();
        request.setClientId("adp-management");
        OAuth2RegisteredClientDTO clientDTO = RPCServiceHelper.handleResponse(rpcAuthClientDetailsService.loadClientByClientId(request));
        System.out.println(clientDTO);
    }

    @Test
    public void test02() {
        System.out.println(passwordEncoder.encode("adp-matrix-secret"));
    }
}
