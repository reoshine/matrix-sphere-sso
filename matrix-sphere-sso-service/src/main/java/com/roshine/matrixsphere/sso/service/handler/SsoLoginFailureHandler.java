package com.roshine.matrixsphere.sso.service.handler;

import com.roshine.matrixsphere.base.client.response.Response;
import com.roshine.matrixsphere.base.client.response.ResultCode;
import com.roshine.matrixsphere.sso.service.util.ObjectMapperUtils;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;

import java.io.IOException;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2023-10-28 20:16
 */
@Slf4j
public class SsoLoginFailureHandler implements AuthenticationFailureHandler {

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception) throws IOException, ServletException {
        log.error("登录失败，原因: {}", exception.getMessage());
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json; charset=utf-8");
        response.setStatus(HttpServletResponse.SC_OK);
        Response<Object> result = Response.init()
                .setCode(ResultCode.NOT_LOGIN_ERROR)
                .setMessage(ResultCode.NOT_LOGIN_ERROR_MESSAGE)
                .setBody(exception.getMessage());
        response.getWriter().write(ObjectMapperUtils.objectMapper().writeValueAsString(result));
    }
}
