package com.roshine.adp.security.service.serializer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationConsent;

import java.text.SimpleDateFormat;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2023-08-30 22:52
 */
public class JsonSerializer {

    private final ObjectMapper objectMapper;

    public JsonSerializer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        SimpleModule module = new SimpleModule();
        module.addDeserializer(OAuth2AuthorizationConsent.class, new OAuth2AuthenticationJackson2Deserializer(OAuth2AuthorizationConsent.class));
        objectMapper.registerModule(module);
        objectMapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));
    }

    public String serialize(Object object) throws JsonProcessingException {
        return objectMapper.writeValueAsString(object);
    }

    public <T> T deserialize(String json, Class<T> targetType) throws JsonProcessingException {
        return objectMapper.readValue(json, targetType);
    }

    public byte[] deserialize(Object json) throws JsonProcessingException {
        return objectMapper.writeValueAsBytes(json);
    }
}
