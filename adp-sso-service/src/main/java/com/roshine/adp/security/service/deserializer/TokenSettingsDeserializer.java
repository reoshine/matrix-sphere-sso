//package com.roshine.adp.security.service.deserializer;
//
//import com.fasterxml.jackson.core.JsonParser;
//import com.fasterxml.jackson.core.TreeNode;
//import com.fasterxml.jackson.core.type.TypeReference;
//import com.fasterxml.jackson.databind.DeserializationContext;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
//import lombok.SneakyThrows;
//import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
//import org.springframework.security.oauth2.server.authorization.settings.OAuth2TokenFormat;
//import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
//
//import java.io.IOException;
//import java.io.Serial;
//import java.time.Duration;
//import java.util.Arrays;
//import java.util.List;
//import java.util.Map;
//
//import static org.springframework.security.oauth2.server.authorization.settings.ConfigurationSettingNames.Token.*;
//
///**
// * TokenSettings反序列化
// *
// * @author roshine
// * @version 1.0.0
// * @date 2023-09-17 21:23
// */
//public class TokenSettingsDeserializer extends StdDeserializer<TokenSettings> {
//
//	@Serial
//	private static final long serialVersionUID = -2458353231152553960L;
//
//	private static final ObjectMapper objectMapper = new ObjectMapper();
//
//	public TokenSettingsDeserializer() {
//		super(TokenSettings.class);
//	}
//
//	@Override
//	public TokenSettings deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
//		TreeNode treeNode = p.getCodec().readTree(p);
//		Map<String, Object> settings = settingsTreeNodeToMap(treeNode);
//		accessTokenFormat(settings);
//		idTokenSignatureAlgorithm(settings);
//		duration(settings);
//		TokenSettings.Builder builder = TokenSettings.withSettings(settings);
//		return builder.build();
//	}
//
//	@SneakyThrows
//	public static Map<String, Object> settingsTreeNodeToMap(TreeNode treeNode) {
//		TreeNode settingsTreeNode = treeNode.get("settings");
//		String string = settingsTreeNode.toString();
//		return objectMapper.readValue(string, new TypeReference<>() {});
//	}
//
//	public static void accessTokenFormat(Map<String, Object> settings) {
//		Object accessTokenFormatObj = settings.get(ACCESS_TOKEN_FORMAT);
//		if (accessTokenFormatObj instanceof Map) {
//			settings.remove(ACCESS_TOKEN_FORMAT);
//			Map<String, String> accessTokenFormatMap = (Map<String, String>) accessTokenFormatObj;
//			for (String value : accessTokenFormatMap.values()) {
//				settings.put(ACCESS_TOKEN_FORMAT, new OAuth2TokenFormat(value));
//				break;
//			}
//		}
//	}
//
//	public static void idTokenSignatureAlgorithm(Map<String, Object> settings) {
//		Object idTokenSignatureAlgorithmObj = settings.get(ID_TOKEN_SIGNATURE_ALGORITHM);
//		if (idTokenSignatureAlgorithmObj instanceof String idTokenSignatureAlgorithmStr) {
//			settings.remove(ID_TOKEN_SIGNATURE_ALGORITHM);
//			settings.put(ID_TOKEN_SIGNATURE_ALGORITHM, SignatureAlgorithm.from(idTokenSignatureAlgorithmStr));
//		}
//	}
//
//	public static void duration(Map<String, Object> settings) {
//		List<String> list = Arrays.asList(AUTHORIZATION_CODE_TIME_TO_LIVE, ACCESS_TOKEN_TIME_TO_LIVE,
//				REFRESH_TOKEN_TIME_TO_LIVE);
//		for (String name : list) {
//			Object object = settings.get(name);
//			if (object instanceof Double d) {
//				long l = d.longValue();
//				Duration duration = Duration.ofSeconds(l);
//				settings.put(name, duration);
//			}
//		}
//	}
//}
