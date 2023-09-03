package com.roshine.adp.security.domain;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.oauth2.provider.ClientDetails;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.*;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2022-06-19 0:34
 * @description
 */
@TableName("oauth_client_details")
@Data
public class AuthClientDetails implements Serializable, ClientDetails {

    private static final long serialVersionUID = 7010978382393050451L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField(value = "client_id")
    private String clientId;

    @TableField(value = "client_secret")
    private String clientSecret;

    @TableField(value = "resource_ids")
    private String resourceIds;

    @TableField(value = "scope")
    private String scope;

    @TableField(value = "authorized_grant_types")
    private String authorizedGrantTypes;

    @TableField(value = "web_server_redirect_uri")
    private String webServerRedirectUri;

    @TableField(value = "authorities")
    private String authorities;

    @TableField(value = "access_token_validity")
    private Long accessTokenValidity;

    @TableField(value = "refresh_token_validity")
    private Long refreshTokenValidity;

    @TableField(value = "additional_information")
    private String additionalInformation;

    @TableField(value = "autoapprove")
    private String autoapprove;

    @TableField(value = "success_redirect_uri")
    private String successRedirectUri;

    @ApiModelProperty(value = "创建人id")
    @TableField(value = "create_by", fill = FieldFill.INSERT)
    private Long createBy;

    @ApiModelProperty(value = "创建人")
    @TableField(value = "create_by_name", fill = FieldFill.INSERT)
    private String createByName;

    @ApiModelProperty(value = "创建时间")
    @TableField(value = "gmt_create", fill = FieldFill.INSERT)
    private LocalDateTime gmtCreate;

    @ApiModelProperty(value = "修改人id")
    @TableField(value = "modify_by", fill = FieldFill.INSERT_UPDATE)
    private Long modifyBy;

    @ApiModelProperty(value = "修改人")
    @TableField(value = "modify_by_name", fill = FieldFill.INSERT_UPDATE)
    private String modifyByName;

    @ApiModelProperty(value = "修改时间")
    @TableField(value = "gmt_modify", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime gmtModify;

    @ApiModelProperty(value = "是否已删除 1-已删除 0-未删除")
    @TableField(value = "is_deleted", fill = FieldFill.INSERT)
    @TableLogic
    private Integer isDeleted;

    @ApiModelProperty(value = "版本号")
    @TableField(value = "version", fill = FieldFill.INSERT)
    private Long version;

    @Override
    public boolean isSecretRequired() {
        return false;
    }

    @Override
    public boolean isScoped() {
        return true;
    }

    @Override
    public Integer getAccessTokenValiditySeconds() {
        return 3600 * 12;
    }

    @Override
    public Integer getRefreshTokenValiditySeconds() {
        return 3600 * 12;
    }

    @Override
    public boolean isAutoApprove(String s) {
        return true;
    }

    @Override
    public Set<String> getRegisteredRedirectUri() {
        return new HashSet<>(Collections.singleton(webServerRedirectUri));
    }

    public Collection<GrantedAuthority> getAuthorities() {
        return (authorities != null && authorities.trim().length() > 0) ?
                AuthorityUtils.commaSeparatedStringToAuthorityList(authorities) : Collections.emptyList();
    }

    @Override
    public Set<String> getAuthorizedGrantTypes() {
        return StrUtil.isNotBlank(authorizedGrantTypes) ? new HashSet<>(Arrays.asList(authorizedGrantTypes.split(","))) : new HashSet<>();
    }

    @Override
    public Set<String> getScope() {
        return StrUtil.isNotBlank(scope) ? new HashSet<>(Arrays.asList(scope.split(","))) : new HashSet<>();

    }

    @Override
    public Set<String> getResourceIds() {
        return StrUtil.isNotBlank(resourceIds) ? new HashSet<>(Arrays.asList(resourceIds.split(","))) : new HashSet<>();
    }

    @Override
    public Map<String, Object> getAdditionalInformation() {
        return new HashMap<>();
    }
}
