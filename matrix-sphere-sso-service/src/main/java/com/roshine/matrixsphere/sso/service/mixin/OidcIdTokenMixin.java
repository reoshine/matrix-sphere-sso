package com.roshine.matrixsphere.sso.service.mixin;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import java.time.Instant;
import java.util.Map;

/**
 * OidcIdTokenMixin
 *
 * @author roshine
 * @version 1.0.0
 * @date 2023-10-22 21:23
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.CLASS)
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY, getterVisibility = JsonAutoDetect.Visibility.NONE,
    isGetterVisibility = JsonAutoDetect.Visibility.NONE)
public abstract class OidcIdTokenMixin {

    @JsonCreator
    OidcIdTokenMixin(@JsonProperty("tokenValue") String tokenValue,
                     @JsonProperty("issuedAt") Instant issuedAt,
                     @JsonProperty("expiresAt") Instant expiresAt,
                     @JsonProperty("claims") Map<String, Object> claims) {
    }

}
