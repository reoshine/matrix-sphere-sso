package com.roshine.matrixsphere.sso.service.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.roshine.matrixsphere.base.client.response.Response;
import com.roshine.matrixsphere.base.client.response.ResultCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;

import java.io.IOException;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2023-10-24 21:37
 */

@Slf4j
public class SsoAccessDeniedHandler implements AccessDeniedHandler {

    @Override
    public void handle(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse,
                       AccessDeniedException accessDeniedException) throws IOException {
        log.error("授权已过期...");
        httpServletResponse.setCharacterEncoding("UTF-8");
        httpServletResponse.setContentType("application/json; charset=utf-8");
        httpServletResponse.setStatus(HttpServletResponse.SC_OK);
        Response<Object> response = Response.<Object>init(httpServletResponse)
                .setCode(ResultCode.NOT_ACCESS_PERMISSION)
                .setMessage(ResultCode.NOT_ACCESS_PERMISSION_MESSAGE)
                .setBody(accessDeniedException.getMessage());
        httpServletResponse.getWriter().write(new ObjectMapper().writeValueAsString(response));
    }
}
