package com.roshine.adp.security.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2022-06-24 23:27
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("oauth_code")
public class OauthCode extends Model<OauthCode> implements Serializable {

    private static final long serialVersionUID = -7688438210244644168L;

    @TableId
    private Long id;

    @TableField("code")
    private String code;

    @TableField("authentication")
    private byte[] authentication;
}
