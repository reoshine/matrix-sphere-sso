package com.roshine.matrixsphere.sso.client.domain.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2023-10-30 21:09
 */
@Data
public class OAuth2RegisteredClientExtendDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = -27210646465884614L;

    private String clientId;

    private String successRedirectUri;
}
