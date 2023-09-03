package com.roshine.adp.security;

import com.roshine.adp.security.service.SsoAuthClientDetailsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.provider.ClientDetails;

@SpringBootTest
class SecurityApplicationTests {

    @Autowired
    private SsoAuthClientDetailsService ssoAuthClientDetailsService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void contextLoads() {
        ClientDetails clientDetails = ssoAuthClientDetailsService.loadClientByClientId("oauth2-client-1");
        System.out.println(clientDetails);
    }

    @Test
    void testPasswordEncoder() {
        System.out.println(passwordEncoder.encode("oauth2-client-1"));

    }

}
