//package com.roshine.adp.security.service.service;
//
//import com.roshine.adp.security.service.domain.OAuth2RegisteredClient;
//import com.roshine.adp.security.service.manager.OAuth2RegisteredClientManager;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.jdbc.core.JdbcOperations;
//import org.springframework.security.oauth2.server.authorization.client.JdbcRegisteredClientRepository;
//import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
//import org.springframework.stereotype.Service;
//
///**
// * @author roshine
// * @version 1.0.0
// * @date 2023-09-22 21:03
// */
//@Service
//public class OAuth2RegisteredClientRepository extends JdbcRegisteredClientRepository {
//
//    @Autowired
//    private OAuth2RegisteredClientManager registeredClientManager;
//
//    /**
//     * Constructs a {@code JdbcRegisteredClientRepository} using the provided parameters.
//     *
//     * @param jdbcOperations the JDBC operations
//     */
//    public OAuth2RegisteredClientRepository(JdbcOperations jdbcOperations) {
//        super(jdbcOperations);
//    }
//
//    @Override
//    public void save(RegisteredClient registeredClient) {
//        OAuth2RegisteredClient oAuth2RegisteredClient = (OAuth2RegisteredClient) registeredClient;
//        registeredClientManager.save(oAuth2RegisteredClient);
//    }
//
//    @Override
//    public OAuth2RegisteredClient findById(String id) {
//        return registeredClientManager.lambdaQuery().eq(OAuth2RegisteredClient::getId, id).one();
//    }
//
//    @Override
//    public OAuth2RegisteredClient findByClientId(String clientId) {
//        return registeredClientManager.lambdaQuery().eq(OAuth2RegisteredClient::getClientId, clientId).one();
//    }
//}
