package com.newsradar.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 轻量 JWT 工具（HS256，不引第三方库，方便看清 JWT 到底长什么样）。
 * 结构：base64Url(header) + "." + base64Url(payload) + "." + base64Url(signature)
 * payload 里放：sub（用户名）、role（角色）、iat（签发时间）、exp（过期时间，秒）。
 *
 * 说明：Spring Boot 4 默认用 Jackson 3（包名 tools.jackson.*），这里注入它的 ObjectMapper 来拼/解 JSON。
 */
@Component
public class JwtService {

    private static final Base64.Encoder B64_ENC = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder B64_DEC = Base64.getUrlDecoder();

    private final byte[] secret;
    private final long expireSeconds;
    private final ObjectMapper objectMapper;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expire-hours:24}") long expireHours,
                      ObjectMapper objectMapper) {
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        this.expireSeconds = expireHours * 3600L;
        this.objectMapper = objectMapper;
    }

    /** 生成 token */
    public String generate(String username, String role) {
        try {
            long now = System.currentTimeMillis() / 1000;

            Map<String, Object> header = new LinkedHashMap<>();
            header.put("alg", "HS256");
            header.put("typ", "JWT");

            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("sub", username);
            payload.put("role", role);
            payload.put("iat", now);
            payload.put("exp", now + expireSeconds);

            String h = B64_ENC.encodeToString(objectMapper.writeValueAsBytes(header));
            String p = B64_ENC.encodeToString(objectMapper.writeValueAsBytes(payload));
            String signature = sign(h + "." + p);
            return h + "." + p + "." + signature;
        } catch (Exception e) {
            throw new IllegalStateException("生成 JWT 失败", e);
        }
    }

    /** 校验签名和过期时间，成功返回用户名；无效返回 null */
    public String parseUsername(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                return null;
            }
            // 1) 验签（用常量时间比较，避免时序攻击）
            String expected = sign(parts[0] + "." + parts[1]);
            if (!MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                    parts[2].getBytes(StandardCharsets.UTF_8))) {
                return null;
            }
            // 2) 解 payload，检查过期
            byte[] json = B64_DEC.decode(parts[1]);
            Map<?, ?> payload = objectMapper.readValue(json, Map.class);
            Object exp = payload.get("exp");
            if (!(exp instanceof Number)) {
                return null;
            }
            if (((Number) exp).longValue() < System.currentTimeMillis() / 1000) {
                return null;
            }
            Object sub = payload.get("sub");
            return sub == null ? null : sub.toString();
        } catch (Exception e) {
            return null;
        }
    }

    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            return B64_ENC.encodeToString(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("JWT 签名失败", e);
        }
    }
}
