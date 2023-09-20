//package com.roshine.adp.security.service.config;
//
//import cn.hutool.core.util.StrUtil;
//import com.alibaba.fastjson.util.IOUtils;
//import com.google.common.base.Preconditions;
//import org.apache.commons.lang3.SerializationException;
//
//import java.nio.charset.StandardCharsets;
//
///**
// * @author roshine
// * @version 1.0.0
// * @date 2022-11-23 22:01
// * @description
// */
//public class JacksonRedisTokenStoreSerializationStrategy implements RedisTokenStoreSerializationStrategy {
//
//    private final JsonSerializer jsonSerializer;
//
//    public JacksonRedisTokenStoreSerializationStrategy(JsonSerializer jsonSerializer) {
//        this.jsonSerializer = jsonSerializer;
//    }
//
//    @Override
//    public <T> T deserialize(byte[] bytes, Class<T> clazz) {
//        Preconditions.checkArgument(clazz != null,
//                "clazz can't be null");
//        if (bytes == null || bytes.length == 0) {
//            return null;
//        }
//
//        try {
//            return jsonSerializer.deserialize(new String(bytes, IOUtils.UTF8), clazz);
//        } catch (Exception ex) {
//            throw new SerializationException("Could not serialize: " + ex.getMessage(), ex);
//        }
//    }
//
//    @Override
//    public String deserializeString(byte[] bytes) {
//        if (bytes == null || bytes.length == 0) {
//            return null;
//        }
//        return new String(bytes, IOUtils.UTF8);
//    }
//
//    @Override
//    public byte[] serialize(Object object) {
//        if (object == null) {
//            return new byte[0];
//        }
//
//        try {
//            return jsonSerializer.deserialize(object);
//        } catch (Exception ex) {
//            throw new SerializationException("Could not serialize: " + ex.getMessage(), ex);
//        }
//    }
//
//    @Override
//    public byte[] serialize(String data) {
//        if (StrUtil.isBlank(data)) {
//            return new byte[0];
//        }
//
//        return data.getBytes(StandardCharsets.UTF_8);
//    }
//}
//
