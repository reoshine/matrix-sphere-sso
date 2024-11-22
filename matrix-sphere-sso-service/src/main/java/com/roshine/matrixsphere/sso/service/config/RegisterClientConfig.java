package com.roshine.matrixsphere.sso.service.config;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONUtil;
import com.roshine.matrixsphere.base.core.utils.RedisUtils;
import com.roshine.matrixsphere.sso.service.constants.SecurityConstant;
import com.roshine.matrixsphere.sso.service.domain.OAuth2RegisteredClient;
import com.roshine.matrixsphere.sso.service.manager.OAuth2RegisteredClientManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 启动后缓存客户端信息
 *
 * @author roshine
 * @version 1.0.0
 * @since 2024-11-17 21:52
 */
@Slf4j
@Component
public class RegisterClientConfig implements CommandLineRunner {

    @Autowired
    private OAuth2RegisteredClientManager registeredClientManager;

    @Override
    public void run(String... args) {
        List<OAuth2RegisteredClient> list = registeredClientManager.getRegisteredClients();
        if (CollUtil.isEmpty(list)) {
            return;
        }
        String key = SecurityConstant.CACHE_TOKEN_PREFIX + SecurityConstant.REGISTERED_CLIENT;
        RedisUtils.delete(key);
        log.info("客户端信息已缓存，请查看key: {}", key);
        RedisUtils.set(key, JSONUtil.toJsonStr(list));
    }
}
