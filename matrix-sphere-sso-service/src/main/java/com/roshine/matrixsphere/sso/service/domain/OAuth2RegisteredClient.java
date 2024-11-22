package com.roshine.matrixsphere.sso.service.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.Set;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2023-09-17 19:58
 */
@Data
@Schema(description = "oauth2客户端表")
@TableName(value = "oauth2_registered_client")
public class OAuth2RegisteredClient implements Serializable {

    @Serial
    private static final long serialVersionUID = -27210646465884614L;

    private String id;
    private String clientId;
    private Instant clientIdIssuedAt;
    private String clientSecret;
    private Instant clientSecretExpiresAt;
    private String clientName;
    private Set<ClientAuthenticationMethod> clientAuthenticationMethods;
    private Set<AuthorizationGrantType> authorizationGrantTypes;
    private Set<String> redirectUris;
    private Set<String> postLogoutRedirectUris;
    private Set<String> scopes;
    private ClientSettings clientSettings;
    private TokenSettings tokenSettings;

    @Schema(description = "认证成功的回调地址")
    @TableField(value = "success_redirect_uri", exist = false)
    private String successRedirectUri;
}