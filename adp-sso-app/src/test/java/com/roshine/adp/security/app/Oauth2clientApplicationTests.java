package com.roshine.adp.security.app;

import cn.hutool.json.JSONUtil;
import com.roshine.adp.base.client.response.RPCServiceHelper;
import com.roshine.adp.base.core.utils.RedisUtils;
import com.roshine.adp.security.client.domain.dto.OAuth2RegisteredClientDTO;
import com.roshine.adp.security.client.domain.req.IOAuth2RegisteredClientRequest;
import com.roshine.adp.security.client.service.RpcAuthClientDetailsService;
import com.roshine.adp.security.service.constants.SecurityConstant;
import org.apache.dubbo.config.annotation.DubboReference;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;

import java.util.ArrayList;
import java.util.List;

@SpringBootTest
class SecurityApplicationTests {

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
        System.out.println(passwordEncoder.encode("adp-matrix-secret"));
    }

    @Test
    public void test03() {
        IOAuth2RegisteredClientRequest request = new IOAuth2RegisteredClientRequest();
        request.setClientId("adp-matrix");
        OAuth2RegisteredClientDTO matrix = RPCServiceHelper.handleResponse(rpcAuthClientDetailsService.loadClientByClientId(request));
        matrix.setClientSecret("adp-matrix-secret");

        request.setClientId("adp-management");
        OAuth2RegisteredClientDTO management = RPCServiceHelper.handleResponse(rpcAuthClientDetailsService.loadClientByClientId(request));
        management.setClientSecret("adp-management-secret");

        List<OAuth2RegisteredClientDTO> list = new ArrayList<>();
        list.add(matrix);
        list.add(management);
        RedisUtils.set(SecurityConstant.CACHE_TOKEN_PREFIX + "REGISTERED-CLIENT:", JSONUtil.toJsonStr(list));
    }
}
