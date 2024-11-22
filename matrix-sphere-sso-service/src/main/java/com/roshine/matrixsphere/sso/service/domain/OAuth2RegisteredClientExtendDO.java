package com.roshine.matrixsphere.sso.service.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2023-10-31 21:04
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName(value = "oauth2_registered_client_extend")
public class OAuth2RegisteredClientExtendDO extends BaseDO<OAuth2RegisteredClientExtendDO> implements Serializable {

    @Serial
    private static final long serialVersionUID = -4912966667686382780L;

    @Schema(description = "client_id")
    private String clientId;

    @Schema(description = "success_redirect_uri")
    private String successRedirectUri;
}
