//package com.roshine.adp.security.service.deserializer;
//
//import com.fasterxml.jackson.core.JsonParser;
//import com.fasterxml.jackson.core.type.TypeReference;
//import com.fasterxml.jackson.databind.DeserializationContext;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
//import org.springframework.security.oauth2.core.AuthorizationGrantType;
//
//import java.io.IOException;
//import java.io.Serial;
//import java.util.Map;
//
///**
// * @author roshine
// * @version 1.0.0
// * @date 2023-09-17 21:23
// */
//
//public class AuthorizationGrantTypeDeserializer extends StdDeserializer<AuthorizationGrantType> {
//
//	@Serial
//	private static final long serialVersionUID = 2884780317780523184L;
//	public final ObjectMapper objectMapper = new ObjectMapper();
//
//	public AuthorizationGrantTypeDeserializer() {
//		super(AuthorizationGrantType.class);
//	}
//
//	@Override
//	public AuthorizationGrantType deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
//		Map<String, String> map = objectMapper.readValue(p, new TypeReference<>() {});
//		return new AuthorizationGrantType(map.values().stream().findFirst().orElse(null));
//	}
//
//}
