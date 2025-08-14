package com.roshine.matrixsphere.sso.app.config;

import com.roshine.matrixsphere.sso.service.config.UUIDOAuth2RefreshTokenGenerator;
import com.roshine.matrixsphere.sso.service.config.UUIDOAuth2TokenGenerator;
import com.roshine.matrixsphere.sso.service.constants.SecurityConstant;
import com.roshine.matrixsphere.sso.service.handler.SsoLoginSuccessHandler;
import com.roshine.matrixsphere.sso.service.handler.SsoLogoutHandler;
import com.roshine.matrixsphere.sso.service.props.SsoProperties;
import com.roshine.matrixsphere.sso.service.service.RedisOAuth2AuthorizationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.AutowireCapableBeanFactory;
import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.client.JdbcRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configuration.OAuth2AuthorizationServerConfiguration;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.authorization.settings.OAuth2TokenFormat;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.security.oauth2.server.authorization.token.DelegatingOAuth2TokenGenerator;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenGenerator;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;

import java.time.Duration;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2022-06-16 22:54
 * 认证配置
 */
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
//        http.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        http.exceptionHandling(exceptions -> exceptions.authenticationEntryPoint(new LoginUrlAuthenticationEntryPoint(SecurityConstant.LOGIN_URI)));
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
        http.authorizeHttpRequests(auth -> auth
                        .requestMatchers(SecurityConstant.IGNORE_URI).permitAll()
                        .anyRequest().authenticated())
                // 禁用表单登录，改用API触发认证
                .httpBasic(Customizer.withDefaults())
                // 指定登录页面
                .formLogin(login -> login
                        .loginPage(SecurityConstant.LOGIN_URI)
                        .loginProcessingUrl(SecurityConstant.LOGIN_PROCESSING_URI))
                .logout(logout -> logout
                        .addLogoutHandler(ssoLogoutHandler)
                        .logoutSuccessUrl(SecurityConstant.LOGOUT_URI)
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID"))
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                        .maximumSessions(1)
                        .expiredUrl(SecurityConstant.LOGIN_URI))
//                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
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
        JdbcRegisteredClientRepository registeredClientRepository = new JdbcRegisteredClientRepository(jdbcTemplate);
        return registeredClientRepository;
    }

    @Bean
    public OAuth2AuthorizationService authorizationService(RegisteredClientRepository registeredClientRepository, AutowireCapableBeanFactory beanFactory) {
        return new RedisOAuth2AuthorizationService(registeredClientRepository, beanFactory);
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
                .refreshTokenTimeToLive(Duration.ofSeconds(36000))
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
        /*
          这里我们实现了自定义的AccessToken和RefreshToken生成器，并且将时间将Instant时间转成了东八区，
          在最后校验AccessToken是否有效时，发现org.springframework.security.oauth2.server.authorization.OAuth2Authorization源码中
          仍是使用new Instant()时间来计算，导致token.isActive为false，会报错"Provided token isn't active"，所以也只能复刻一份将其改掉
         */
        UUIDOAuth2TokenGenerator oauth2TokenGenerator = new UUIDOAuth2TokenGenerator();
        UUIDOAuth2RefreshTokenGenerator refreshTokenGenerator = new UUIDOAuth2RefreshTokenGenerator();
        /*
          如果想自定义授权码生成器，原理上可以通过org.springframework.security.oauth2.server.authorization.authentication.OAuth2AuthorizationCodeGenerator
          此方法可以传入自定义授权码生成器，但是在源码中没有地方调用，只能将
          org.springframework.security.oauth2.server.authorization.authentication.OAuth2AuthorizationCodeGenerator复刻一份，修改成我们需要的
          注意：我的授权码生成器将Instant时间转成了东八区
         */
        //UUIDOAuth2AuthorizationCodeGenerator oauth2AuthorizationCodeGenerator = new UUIDOAuth2AuthorizationCodeGenerator();
        return new DelegatingOAuth2TokenGenerator(oauth2TokenGenerator, refreshTokenGenerator);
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

    /**
     * 配置密码解析器，使用BCrypt的方式对密码进行加密和验证
     *
     * @return BCryptPasswordEncoder
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        return (web) -> web.ignoring().requestMatchers(PathRequest.toStaticResources().atCommonLocations());
    }
}
