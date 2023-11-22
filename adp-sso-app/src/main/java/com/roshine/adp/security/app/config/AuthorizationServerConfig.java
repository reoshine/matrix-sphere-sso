package com.roshine.adp.security.app.config;

import com.roshine.adp.security.service.config.UUIDOAuth2RefreshTokenGenerator;
import com.roshine.adp.security.service.config.UUIDOAuth2TokenGenerator;
import com.roshine.adp.security.service.constants.SecurityConstant;
import com.roshine.adp.security.service.handler.SsoLoginSuccessHandler;
import com.roshine.adp.security.service.handler.SsoLogoutHandler;
import com.roshine.adp.security.service.props.SsoProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.oidc.OidcScopes;
import org.springframework.security.oauth2.server.authorization.client.JdbcRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configuration.OAuth2AuthorizationServerConfiguration;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configurers.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.OAuth2TokenFormat;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.security.oauth2.server.authorization.token.DelegatingOAuth2TokenGenerator;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenGenerator;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2022-06-16 22:54
 * 认证配置
 */
@Component
@Configuration
@EnableWebSecurity
public class AuthorizationServerConfig {

    @Autowired
    private SsoLoginSuccessHandler successHandler;

    @Autowired
    private SsoLogoutHandler ssoLogoutHandler;

    @Autowired
    private SsoProperties ssoProperties;

    /**
     * 配置端点的过滤器链
     *
     * @param http spring security核心配置类
     * @return 过滤器链
     * @throws Exception 抛出
     */
    @Bean
    public SecurityFilterChain authorizationServerSecurityFilterChain(HttpSecurity http) throws Exception {
        // 配置默认的设置，忽略认证端点的csrf校验
        OAuth2AuthorizationServerConfiguration.applyDefaultSecurity(http);
        http.getConfigurer(OAuth2AuthorizationServerConfigurer.class);
        http.exceptionHandling((exceptions) -> exceptions.authenticationEntryPoint(
                new LoginUrlAuthenticationEntryPoint(SecurityConstant.LOGIN_URI)));
        return http.build();
    }

    /**
     * 配置认证相关的过滤器链
     *
     * @param http spring security核心配置类
     * @return 过滤器链
     * @throws Exception 抛出
     */
    @Bean
    public SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests((authorize) -> authorize
                        // 放行静态资源
                        .requestMatchers(SecurityConstant.IGNORE_URI)
                        .permitAll().anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults())
                // 指定登录页面
                .formLogin(login -> login
                        .loginPage(SecurityConstant.LOGIN_URI)
                        .loginProcessingUrl(SecurityConstant.LOGIN_PROCESSING_URI)
                        .successHandler(successHandler))
                .logout(logout -> logout
//                        .logoutUrl(SecurityConstant.LOGOUT_URI)
                        .addLogoutHandler(ssoLogoutHandler))
//                .exceptionHandling(exception -> exception.authenticationEntryPoint(new SsoAuthenticationEntryPoint()))
                .csrf(AbstractHttpConfigurer::disable);
        return http.build();
    }

    /**
     * 配置客户端Repository
     *
     * @param jdbcTemplate    db 数据源信息
     * @param passwordEncoder 密码解析器
     * @return 基于数据库的repository
     */
    @Bean
    public RegisteredClientRepository registeredClientRepository(JdbcTemplate jdbcTemplate, PasswordEncoder passwordEncoder) {
        RegisteredClient registeredClient = RegisteredClient.withId(UUID.randomUUID().toString())
                // 客户端id
                .clientId(ssoProperties.getClientId())
                // 客户端秘钥，使用密码解析器加密
                .clientSecret(ssoProperties.getClientSecret())
                .clientIdIssuedAt(Instant.now().atZone(ZoneId.systemDefault()).toInstant())
                .clientSecretExpiresAt(Instant.now().plus(30, ChronoUnit.DAYS).atZone(ZoneId.systemDefault()).toInstant())
                // 客户端认证方式，基于请求头的认证
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                // 配置资源服务器使用该客户端获取授权时支持的方式
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
                .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
                .redirectUri(ssoProperties.getAdpSsoUriPrefix() + SecurityConstant.LOGIN_CALLBACK_URI)
                // 该客户端的授权范围，OPENID与PROFILE是IdToken的scope，获取授权时请求OPENID的scope时认证服务会返回IdToken
                .scope(OidcScopes.OPENID)
                .scope(OidcScopes.PROFILE)
                // 自定scope
                .scope("message.read")
                .scope("message.write")
                // 客户端设置，设置用户需要确认授权
                .clientSettings(ClientSettings.builder().requireAuthorizationConsent(false).build())
                .tokenSettings(tokenSettings())
                .build();
        JdbcRegisteredClientRepository registeredClientRepository = new JdbcRegisteredClientRepository(jdbcTemplate);
        RegisteredClient repositoryByClientId = registeredClientRepository.findByClientId(registeredClient.getClientId());
        if (repositoryByClientId == null) {
            registeredClientRepository.save(registeredClient);
        }
        return registeredClientRepository;
    }

    /**
     * token设置，生成不透明token
     *
     * @return
     */
    @Bean
    public TokenSettings tokenSettings() {
        return TokenSettings.builder()
                .accessTokenFormat(OAuth2TokenFormat.REFERENCE)
                .accessTokenTimeToLive(Duration.ofSeconds(3600))
                .refreshTokenTimeToLive(Duration.ofSeconds(3600))
                .reuseRefreshTokens(true)
                .build();
    }

    /**
     * 自定义token生成器
     *
     * @return
     */
    @Bean
    public OAuth2TokenGenerator<?> tokenGenerator() {
        UUIDOAuth2RefreshTokenGenerator refreshTokenGenerator = new UUIDOAuth2RefreshTokenGenerator();
        UUIDOAuth2TokenGenerator uuidoAuth2TokenGenerator = new UUIDOAuth2TokenGenerator();
        return new DelegatingOAuth2TokenGenerator(refreshTokenGenerator, uuidoAuth2TokenGenerator);
    }

    /**
     * 添加认证服务器配置，设置jwt签发者、默认端点请求地址等
     *
     * @return AuthorizationServerSettings
     */
    @Bean
    public AuthorizationServerSettings authorizationServerSettings() {
        return AuthorizationServerSettings.builder().build();
    }
}
