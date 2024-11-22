package com.roshine.matrixsphere.sso.client.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2022-06-19 0:34
 * @description
 */
@Data
public class AuthClientDetailsDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 7010978382393050451L;

    private Long id;

    private String clientId;

    private String clientSecret;

    private String resourceIds;

    private String scope;

    private String authorizedGrantTypes;

    private String webServerRedirectUri;

    private String authorities;

    private Long accessTokenValidity;

    private Long refreshTokenValidity;

    private String additionalInformation;

    private String autoapprove;

    private String successRedirectUri;

    @Schema(defaultValue = "创建人id")
    private Long createBy;

    @Schema(defaultValue = "创建人")
    private String createByName;

    @Schema(defaultValue = "创建时间")
    private LocalDateTime gmtCreate;

    @Schema(defaultValue = "修改人id")
    private Long modifyBy;

    @Schema(defaultValue = "修改人")
    private String modifyByName;

    @Schema(defaultValue = "修改时间")
    private LocalDateTime gmtModify;

    @Schema(defaultValue = "是否已删除 1-已删除 0-未删除")
    private Integer isDeleted;

    @Schema(defaultValue = "版本号")
    private Long version;
}
