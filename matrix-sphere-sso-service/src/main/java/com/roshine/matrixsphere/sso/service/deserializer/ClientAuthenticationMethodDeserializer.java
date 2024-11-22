//package com.roshine.adp.security.service.deserializer;
//
//import com.fasterxml.jackson.core.JsonParser;
//import com.fasterxml.jackson.core.type.TypeReference;
//import com.fasterxml.jackson.databind.DeserializationContext;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
//import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
//
//import java.io.IOException;
//import java.io.Serial;
//import java.util.Map;
//
///**
// * ClientAuthenticationMethod反序列化
// *
// * @author roshine
// * @version 1.0.0
// * @date 2023-09-17 21:23
// */
//public class ClientAuthenticationMethodDeserializer extends StdDeserializer<ClientAuthenticationMethod> {
//
//	@Serial
//	private static final long serialVersionUID = -1062919767895690767L;
//
//	public final ObjectMapper objectMapper = new ObjectMapper();
//
//	public ClientAuthenticationMethodDeserializer() {
//		super(ClientAuthenticationMethod.class);
//	}
//
//	@Override
//	public ClientAuthenticationMethod deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
//		Map<String, String> map = objectMapper.readValue(p, new TypeReference<>() {});
//		return new ClientAuthenticationMethod(map.values().stream().findFirst().orElse(null));
//	}
//
//}
