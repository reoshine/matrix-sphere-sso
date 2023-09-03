package com.roshine.adp.security.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.roshine.adp.security.domain.AuthClientDetails;

import javax.validation.constraints.NotBlank;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2022-06-19 0:48
 * @description
 */
public interface SsoAuthClientDetailsService extends IService<AuthClientDetails> {

    AuthClientDetails loadClientByClientId(@NotBlank String clientId);
}
