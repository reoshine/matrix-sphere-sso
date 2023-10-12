package com.roshine.adp.security.service.serializer.mixin;

import com.fasterxml.jackson.core.Version;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.roshine.adp.security.service.domain.AccAccountDO;
import org.springframework.security.jackson2.SecurityJackson2Modules;

import java.io.Serial;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2023-09-29 22:55
 */
public class OAuth2AuthorizationModule extends SimpleModule {

    @Serial
    private static final long serialVersionUID = 7649574281368955785L;

    public OAuth2AuthorizationModule() {
        super(OAuth2AuthorizationModule.class.getName(), new Version(1, 0, 0, null, null, null));
    }

    @Override
    public void setupModule(SetupContext context) {
        SecurityJackson2Modules.enableDefaultTyping(context.getOwner());
        context.setMixInAnnotations(AccAccountDO.class, AccountMixin.class);
    }

}