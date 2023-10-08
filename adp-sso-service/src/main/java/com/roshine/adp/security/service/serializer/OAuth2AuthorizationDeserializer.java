package com.roshine.adp.security.service.serializer;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.MissingNode;
import com.roshine.adp.security.service.domain.AccAccountDO;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.OAuth2Token;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.util.Assert;

import java.io.IOException;
import java.security.Principal;
import java.util.*;

import static org.springframework.security.oauth2.server.authorization.OAuth2Authorization.withRegisteredClient;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2023-09-29 09:51
 */
public class OAuth2AuthorizationDeserializer extends JsonDeserializer<OAuth2Authorization> {

    private final RegisteredClientRepository registeredClientRepository;

    private static final TypeReference<Set<String>> SET_TYPE_REFERENCE = new TypeReference<>() {
    };

    private static final TypeReference<Map<String, Object>> MAP_TYPE_REFERENCE = new TypeReference<>() {
    };

    private static final TypeReference<AuthorizationGrantType> GRANT_TYPE_TYPE_REFERENCE = new TypeReference<>() {
    };

    public OAuth2AuthorizationDeserializer(RegisteredClientRepository registeredClientRepository) {
        this.registeredClientRepository = registeredClientRepository;
    }

    @Override
    public OAuth2Authorization deserialize(JsonParser jp, DeserializationContext ctxt) throws IOException {
        ObjectMapper mapper = (ObjectMapper) jp.getCodec();
        JsonNode jsonNode = mapper.readTree(jp);

        String id = readJsonNode(jsonNode, "id").asText();
        String registeredClientId = readJsonNode(jsonNode, "registeredClientId").asText();
        String principalName = readJsonNode(jsonNode, "principalName").asText();

        RegisteredClient registeredClient = registeredClientRepository.findById(registeredClientId);
        Assert.notNull(registeredClient, "Registered client must not be null");

        AuthorizationGrantType grantType = mapper.convertValue(jsonNode.get("authorizationGrantType"), GRANT_TYPE_TYPE_REFERENCE);
        OAuth2Authorization.Builder builder = withRegisteredClient(registeredClient)
                .id(id)
                .principalName(principalName)
                .authorizationGrantType(grantType);
        JsonNode authorizedScopesNode = jsonNode.get("authorizedScopes");
        Set<String> authorizedScopes = new HashSet<>();
        if (authorizedScopesNode.isArray()) {
            for (JsonNode scopeNode : authorizedScopesNode) {
                if (scopeNode.isArray()) {
                    for (JsonNode node : scopeNode) {
                        authorizedScopes.add(node.asText());
                    }
                }
            }
            builder.authorizedScopes(authorizedScopes);
        }
        JsonNode attributesNode = jsonNode.get("attributes");
        Map<String, Object> attributes = new HashMap<>();
        if (attributesNode.isObject()) {
            Iterator<Map.Entry<String, JsonNode>> entries = attributesNode.fields();
            while (entries.hasNext()) {
                Map.Entry<String, JsonNode> entry = entries.next();
                String key = entry.getKey();
                JsonNode value = entry.getValue();
                if (key.equals(Principal.class.getName())) {
                    Map<String, Object> principal = extractPrincipal(value, mapper);
                    attributes.put(Principal.class.getName(), principal);
                } else if (key.equals(OAuth2AuthorizationRequest.class.getName())) {
                    Map<String, Object> oAuth2AuthorizationRequest = extractOAuth2AuthorizationRequest(value, mapper);
                    attributes.put(OAuth2AuthorizationRequest.class.getName(), oAuth2AuthorizationRequest);
                }
            }
            if (attributesNode.isObject() && attributesNode.has(OAuth2AuthorizationRequest.class.getName())) {
                attributes.put(OAuth2AuthorizationRequest.class.getName(), attributesNode.get(OAuth2AuthorizationRequest.class.getName()));
            }
            builder.attributes(grantedAuthorities -> grantedAuthorities.putAll(attributes));
        }

        JsonNode tokensNode = jsonNode.get("tokens");
        if (tokensNode.isObject()) {
            Iterator<Map.Entry<String, JsonNode>> entries = tokensNode.fields();
            while (entries.hasNext()) {
                Map.Entry<String, JsonNode> entry = entries.next();
                String key = entry.getKey();
                JsonNode value = entry.getValue();
            }
        }


//        Optional.ofNullable(tokens.get(OAuth2AuthorizationCode.class.getName())).ifPresent(
//                token -> addToken((OAuth2Authorization.Token) token, builder));
//        Optional.ofNullable(tokens.get(OAuth2AccessToken.class.getName())).ifPresent(
//                token -> addToken((OAuth2Authorization.Token) token, builder));
//        Optional.ofNullable(tokens.get(OAuth2RefreshToken.class.getName())).ifPresent(
//                token -> addToken((OAuth2Authorization.Token) token, builder));
//        Optional.ofNullable(tokens.get(OidcIdToken.class.getName())).ifPresent(
//                token -> addToken((OAuth2Authorization.Token) token, builder));

        return builder.build();
    }

    private Map<String, Object> extractPrincipal(JsonNode principalNode, ObjectMapper mapper) {
        Map<String, Object> map = new HashMap<>();
        if (principalNode.isObject()) {
            Iterator<Map.Entry<String, JsonNode>> entries = principalNode.fields();
            while (entries.hasNext()) {
                Map.Entry<String, JsonNode> entry = entries.next();
                String key = entry.getKey();
                JsonNode value = entry.getValue();
                if (key.equals("authorities")) {
                    Map<String, Object> authoritiesMap = extractAuthorities(value, mapper);
                    map.put("authorities", authoritiesMap);
                }
                if (key.equals("details")) {
                    Map<String, Object> detailsMap = extractDetails(value, mapper);
                    map.put("details", detailsMap);
                }
                if (key.equals("authenticated")) {
                    map.put("authenticated", value);
                }
                if (key.equals("principal")) {
                    AccAccountDO accAccountDO = mapper.convertValue(value, new TypeReference<>() {});
                    map.put("principal", accAccountDO);
                }
            }
        }
        return map;
    }

    private Map<String, Object> extractAuthorities(JsonNode authoritiesNode, ObjectMapper mapper) {
        Map<String, Object> map = new HashMap<>();
        List<SimpleGrantedAuthority> authorityList = new ArrayList<>();
        if (authoritiesNode.isArray()) {
            Map<String, Object> simpleGrantedAuthorityMap = new HashMap<>();
            for (JsonNode authorityNode : authoritiesNode) {
                if (authorityNode.isArray()) {
                    for (JsonNode jsonNode : authorityNode) {
                        if (jsonNode.isObject()) {
                            Iterator<Map.Entry<String, JsonNode>> entries = jsonNode.fields();
                            while (entries.hasNext()) {
                                Map.Entry<String, JsonNode> entry = entries.next();
                                String key = entry.getKey();
                                JsonNode value = entry.getValue();
                                if (key.equals("authority")) {
                                    String authority = value.asText();
                                    authorityList.add(new SimpleGrantedAuthority(authority));
                                }
                            }
                        }
                    }
                    simpleGrantedAuthorityMap.put(SimpleGrantedAuthority.class.getName(), authorityList);
                }
            }
            map.put("authorities", simpleGrantedAuthorityMap);
        }
        return map;
    }

    private Map<String, Object> extractDetails(JsonNode detailsNode, ObjectMapper mapper) {
        Map<String, Object> map = new HashMap<>();
        if (detailsNode.isObject()) {
            Map<String, Object> objectMap = new HashMap<>();
            String remoteAddress = detailsNode.get("remoteAddress").asText();
            objectMap.put("remoteAddress", remoteAddress);
            String sessionId = detailsNode.get("sessionId").asText();
            objectMap.put("sessionId", sessionId);
            map.put("details", objectMap);
        }
        return map;
    }

    private Map<String, Object> extractPrincipalDetails(JsonNode principalDetailsNode, ObjectMapper mapper) {
        Map<String, Object> map = new HashMap<>();
        return map;
    }

    private Map<String, Object> extractOAuth2AuthorizationRequest(JsonNode oAuth2AuthorizationRequestNode, ObjectMapper mapper) {
        Map<String, Object> map = new HashMap<>();
        return map;
    }

    public void addToken(OAuth2Authorization.Token<OAuth2Token> token, OAuth2Authorization.Builder builder) {
        builder.token(token.getToken(), map -> map.putAll(token.getMetadata()));
    }

    private JsonNode readJsonNode(JsonNode jsonNode, String field) {
        return jsonNode.has(field) ? jsonNode.get(field) : MissingNode.getInstance();
    }

}
