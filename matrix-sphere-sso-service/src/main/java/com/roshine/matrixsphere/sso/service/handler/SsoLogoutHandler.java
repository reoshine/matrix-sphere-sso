package com.roshine.matrixsphere.sso.service.handler;

import cn.hutool.core.util.StrUtil;
import com.roshine.matrixsphere.base.core.utils.RedisUtils;
import com.roshine.matrixsphere.sso.service.constants.SecurityConstant;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


/**
 * @author roshine
 * @version 1.0.0
 * @date 2023-08-26 22:29
 */
@Slf4j
@Component
public class SsoLogoutHandler implements LogoutHandler {

    @Override
    public void logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
        String authorization = request.getHeader(SecurityConstant.HEADER_STRING);
        if (StrUtil.isNotBlank(authorization)) {
            String accessToken = authorization.substring(SecurityConstant.BEARER.length());
            if (StrUtil.isNotBlank(accessToken)) {
                String authorizationId = RedisUtils.get(SecurityConstant.getAccessToAuthorization(accessToken));
                if (StrUtil.isNotBlank(authorizationId)) {
                    List<String> keysToRemove = new ArrayList<>();
                    Optional.ofNullable(RedisUtils.setMembers(SecurityConstant.getIdToCorrelations(authorizationId))).ifPresent(keysToRemove::addAll);
                    keysToRemove.add(SecurityConstant.getIdToAuthorizationKey(authorizationId));
                    keysToRemove.add(SecurityConstant.getIdToCorrelations(authorizationId));
                    RedisUtils.delete(keysToRemove);
                }
            }
        }
    }
}
