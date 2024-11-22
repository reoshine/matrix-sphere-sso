package com.roshine.matrixsphere.sso.service.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.roshine.matrixsphere.sso.service.deserializer.AccountDeserializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.Accessors;
import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serial;
import java.util.Set;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2022-06-16 22:48
 * @description
 */
@Builder
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@TableName(value = "acc_account")
@JsonDeserialize(using = AccountDeserializer.class)
public class AccAccountDO extends BaseDO<AccAccountDO> implements UserDetails, CredentialsContainer {

    @Serial
    private static final long serialVersionUID = -6155520593458223103L;

    @Schema(defaultValue = "账号")
    @TableField(value = "account_no")
    private String accountNo;

    @Schema(defaultValue = "账户名称")
    @TableField(value = "account_name")
    private String accountName;

    @Schema(defaultValue = "账户密码")
    @TableField(value = "account_password")
    private String accountPassword;

    @Schema(defaultValue = "是否启用")
    @TableField(value = "enabled")
    private Boolean enabled;

    @Schema(defaultValue = "权限列表")
    @TableField(value = "authorities", exist = false)
    Set<GrantedAuthority> authorities;

    @Override
    public String getPassword() {
        return accountPassword;
    }

    @Override
    public String getUsername() {
        return accountName;
    }

    @Override
    public Set<GrantedAuthority> getAuthorities() {
        return this.authorities;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return this.enabled;
    }

    @Override
    public void eraseCredentials() {
        this.accountPassword = null;
    }
}
