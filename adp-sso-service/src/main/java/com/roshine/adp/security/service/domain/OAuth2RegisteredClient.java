package com.roshine.adp.security.service.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2023-09-17 19:58
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "oauth2客户端表")
@TableName(value = "oauth2_registered_client")
public class OAuth2RegisteredClient extends RegisteredClient implements Serializable {

    @Serial
    private static final long serialVersionUID = -27210646465884614L;

    @Schema(description = "认证成功的回调地址")
    @TableField(value = "success_redirect_uri")
    private String successRedirectUri;
}