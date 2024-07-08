//package com.roshine.adp.security.service.deserializer;
//
//import com.fasterxml.jackson.core.JsonParser;
//import com.fasterxml.jackson.core.TreeNode;
//import com.fasterxml.jackson.core.type.TypeReference;
//import com.fasterxml.jackson.databind.DeserializationContext;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
//import org.springframework.security.core.GrantedAuthority;
//import org.springframework.security.core.authority.SimpleGrantedAuthority;
//import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationConsent;
//
//import java.io.IOException;
//import java.io.Serial;
//import java.util.HashSet;
//import java.util.List;
//import java.util.Map;
//import java.util.Set;
//
///**
// * OAuth2AuthorizationConsent反序列化
// *
// * @author roshine
// * @version 1.0.0
// * @date 2023-09-17 21:23
// */
//public class OAuth2AuthorizationConsentDeserializer extends StdDeserializer<OAuth2AuthorizationConsent> {
//
//	@Serial
//	private static final long serialVersionUID = 2176624101269799926L;
//
//	private final ObjectMapper objectMapper = new ObjectMapper();
//
//	public OAuth2AuthorizationConsentDeserializer() {
//		super(OAuth2AuthorizationConsent.class);
//	}
//
//	@Override
//	public OAuth2AuthorizationConsent deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
//		TreeNode treeNode = p.getCodec().readTree(p);
//		String treeNodeStr = treeNode.toString();
//		Map<String, Object> treeNodeMap = objectMapper.readValue(treeNodeStr, new TypeReference<>() {});
//		String registeredClientId = treeNodeMap.get("registeredClientId").toString();
//		String principalName = treeNodeMap.get("principalName").toString();
//		Set<GrantedAuthority> authorities = new HashSet<>();
//		toSetAuthorities(treeNodeMap.get("authorities"), authorities);
//		OAuth2AuthorizationConsent.Builder builder = OAuth2AuthorizationConsent
//			.withId(registeredClientId, principalName)
//			.authorities(authoritiesConsumer -> authoritiesConsumer.addAll(authorities));
//		Object scopesObj = treeNodeMap.get("scopes");
//		if (scopesObj instanceof List) {
//			List<Object> list = (List<Object>) scopesObj;
//			list.stream()
//				.filter(o -> o instanceof Map)
//				.map(map -> (Map<String, String>) map)
//				.flatMap(map -> map.values().stream())
//				.forEach(builder::scope);
//		}
//		return builder.build();
//	}
//
//	private void toSetAuthorities(Object authoritiesObj, Set<GrantedAuthority> authorities) {
//		if (authoritiesObj instanceof List) {
//			List<Object> list = (List<Object>) authoritiesObj;
//			list.stream()
//				.filter(o -> o instanceof Map)
//				.map(map -> (Map<String, String>) map)
//				.flatMap(map -> map.values().stream())
//				.map(SimpleGrantedAuthority::new)
//				.forEach(authorities::add);
//		}
//	}
//}
