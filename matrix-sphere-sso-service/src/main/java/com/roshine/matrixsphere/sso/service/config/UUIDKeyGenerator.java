package com.roshine.matrixsphere.sso.service.config;

import com.roshine.matrixsphere.base.client.utils.CommonUtils;
import org.springframework.security.crypto.keygen.StringKeyGenerator;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2023-09-15 22:02
 */
public class UUIDKeyGenerator implements StringKeyGenerator {
    @Override
    public String generateKey() {
        return CommonUtils.getUuidToken();
    }
}
