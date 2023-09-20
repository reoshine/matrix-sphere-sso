package com.roshine.adp.security.service.config;

import com.roshine.adp.base.client.utils.AdpCommonUtils;
import org.springframework.security.crypto.keygen.StringKeyGenerator;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2023-09-15 22:02
 */
public class UUIDKeyGenerator implements StringKeyGenerator {
    @Override
    public String generateKey() {
        return AdpCommonUtils.getUuidToken();
    }
}
