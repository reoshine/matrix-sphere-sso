package com.roshine.adp.security.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2022-06-16 22:48
 * @description
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User implements UserDetails {

    private static final long serialVersionUID = -6155520593458223103L;

    @ApiModelProperty(value = "账号")
    private String accountNo;

    @ApiModelProperty(value = "账号状态")
    private Integer accountStatus;

    @ApiModelProperty(value = "账户名称")
    private String accountName;

    @ApiModelProperty(value = "账户密码")
    private String accountPassword;

    @ApiModelProperty(value = "电话号码")
    private String cellPhone;

    @ApiModelProperty(value = "身份证号")
    private String idCardNo;

    private Collection<? extends GrantedAuthority> authorities;
    /**
     * 账号是否过期
     */
    private boolean accountNonExpired = true;
    /**
     * 认证是否过期
     */
    private boolean credentialsNonExpired = true;
    /**
     * 账号是否锁定
     */
    private boolean accountNonLocked = true;
    /**
     * 账号是否删除
     */
    private boolean enabled = true;

    @Override
    public String getPassword() {
        return accountPassword;
    }

    @Override
    public String getUsername() {
        return accountName;
    }
}
