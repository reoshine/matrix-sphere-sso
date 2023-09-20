package com.roshine.adp.security.service.serializer;

import cn.hutool.core.collection.CollUtil;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.fasterxml.jackson.databind.node.MissingNode;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationConsent;

import java.io.IOException;
import java.io.Serial;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Set;
import java.util.function.Consumer;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2023-09-18 21:47
 */
public class OAuth2AuthenticationJackson2Deserializer extends StdDeserializer<OAuth2AuthorizationConsent> {

    @Serial
    private static final long serialVersionUID = -2250187654414786415L;

    protected OAuth2AuthenticationJackson2Deserializer(Class<?> vc) {
        super(vc);
    }

    private static String readString(ObjectMapper mapper, JsonNode jsonNode) {
        return readValue(mapper, jsonNode, String.class);
    }

    private static <T> T readValue(ObjectMapper mapper, JsonNode jsonNode, Class<T> clazz) {
        if (mapper == null || jsonNode == null || clazz == null) {
            return null;
        }
        try {
            return mapper.readValue(jsonNode.traverse(), clazz);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static <T> T readValue(ObjectMapper mapper, JsonNode jsonNode, TypeReference<T> type) {
        if (mapper == null || jsonNode == null || type == null) {
            return null;
        }
        try {
            return mapper.readValue(jsonNode.traverse(), type);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public OAuth2AuthorizationConsent deserialize(JsonParser jp, DeserializationContext ctxt) throws IOException {
        ObjectMapper mapper = (ObjectMapper) jp.getCodec();
        JsonNode jsonNode = mapper.readTree(jp);
        String registeredClientId = readJsonNode(jsonNode, "registeredClientId").asText();
        String principalName = readJsonNode(jsonNode, "principalName").asText();
        String scope = readJsonNode(jsonNode, "scope").asText();
        JsonNode authoritiesNode = readJsonNode(jsonNode, "authorities");

        return OAuth2AuthorizationConsent
                .withId(registeredClientId, principalName)
                .scope(scope)
//                .authorities(parseSimpleGrantedAuthorities(mapper, authoritiesNode))
                .build();
    }

    private Consumer<Set<GrantedAuthority>> parseSimpleGrantedAuthorities(ObjectMapper mapper, JsonNode json) {
        Set<LinkedHashMap<String, String>> authorities = readValue(mapper, json, new TypeReference<>() {});
        Set<GrantedAuthority> grantedAuthorities = new HashSet<>(0);
        if (CollUtil.isNotEmpty(authorities)) {
            authorities.forEach(s -> {
                if (s != null && !s.isEmpty()) {
                    new Consumer<String>() {
                        @Override
                        public void accept(String authority) {
                            grantedAuthorities.add(new SimpleGrantedAuthority(s.get("authority")));
                        }
                    };
                }
            });
        }
        return new Consumer<Set<GrantedAuthority>>() {
            @Override
            public void accept(Set<GrantedAuthority> grantedAuthorities) {
            }
        };
    }

    private JsonNode readJsonNode(JsonNode jsonNode, String field) {
        return jsonNode.has(field) ? jsonNode.get(field) : MissingNode.getInstance();
    }
}

