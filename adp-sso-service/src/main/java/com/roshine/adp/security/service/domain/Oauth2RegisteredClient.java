package com.roshine.adp.security.service.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2023-09-17 19:58
 */
@Data
@Schema(description = "oauth2客户端表")
public class Oauth2RegisteredClient implements Serializable {

    @Serial
    private static final long serialVersionUID = -27210646465884614L;

    @Schema(description = "客户端标识符")
    @TableId(value = "id", type = IdType.AUTO)
    private String id;

    /**
     * 客户端标识符
     */
    @Schema(description = "客户端标识符")
    @TableField(value = "client_id")
    private String clientId;

    /**
     * 发出客户端标识符的时间
     */
    @Schema(description = "发出客户端标识符的时间")
    @TableField(value = "client_id_issued_at")
    private Date clientIdIssuedAt;

    /**
     * 客户端秘钥
     */
    @Schema(description = "客户端秘钥")
    @TableField(value = "client_secret")
    private String clientSecret;

    /**
     * 客户端密钥过期的时间
     */
    @Schema(description = "客户端密钥过期的时间")
    @TableField(value = "client_secret_expires_at")
    private Date clientSecretExpiresAt;

    /**
     * 用于客户端的描述性名称
     */
    @Schema(description = "用于客户端的描述性名称")
    @TableField(value = "client_name")
    private String clientName;

    /**
     * 客户端可以使用的身份验证方法
     */
    @Schema(description = "客户端可以使用的身份验证方法")
    @TableField(value = "client_authentication_methods")
    private String clientAuthenticationMethods;

    /**
     * 客户端可以使用的授权授予类型
     */
    @Schema(description = "客户端可以使用的授权授予类型")
    @TableField(value = "authorization_grant_types")
    private String authorizationGrantTypes;

    /**
     * 重定向的urls
     */
    @Schema(description = "重定向的urls")
    @TableField(value = "redirect_uris")
    private String redirectUris;

    /**
     * 客户端可用于注销的注销后重定向 URI
     */
    @Schema(description = "客户端可用于注销的注销后重定向 URI")
    @TableField(value = "post_logout_redirect_uris")
    private String postLogoutRedirectUris;

    /**
     * 允许客户端请求的范围
     */
    @Schema(description = "允许客户端请求的范围")
    @TableField(value = "scopes")
    private String scopes;

    /**
     * 客户端的自定义设置
     */
    @Schema(description = "客户端的自定义设置")
    @TableField(value = "client_settings")
    private String clientSettings;

    /**
     * 向客户端颁发的 OAuth2 令牌的自定义设置
     */
    @Schema(description = "向客户端颁发的 OAuth2 令牌的自定义设置")
    @TableField(value = "token_settings")
    private String tokenSettings;
}