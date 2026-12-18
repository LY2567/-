package com.campus.pet.common;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 轻量 JWT 实现（HS256），不引入额外三方库。
 * 载荷：sub=用户ID、username、role、iat、exp。
 */
@Component
public class JwtUtil {

    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DECODER = Base64.getUrlDecoder();

    private final byte[] secret;
    private final long expireSeconds;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public JwtUtil(@Value("${app.jwt.secret}") String secret,
                   @Value("${app.jwt.expire-hours:72}") long expireHours) {
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        this.expireSeconds = expireHours * 3600;
    }

    public String create(Long userId, String username, String role) {
        try {
            long now = System.currentTimeMillis() / 1000;
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("sub", userId);
            payload.put("username", username);
            payload.put("role", role);
            payload.put("iat", now);
            payload.put("exp", now + expireSeconds);

            String header = encode("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
            String body = encode(objectMapper.writeValueAsBytes(payload));
            String content = header + "." + body;
            return content + "." + encode(sign(content));
        } catch (Exception e) {
            throw new IllegalStateException("生成 token 失败", e);
        }
    }

    public JwtUser parse(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                throw new BizException(401, "登录凭证格式不正确");
            }
            String content = parts[0] + "." + parts[1];
            byte[] expected = sign(content);
            byte[] actual = DECODER.decode(parts[2]);
            if (!MessageDigest.isEqual(expected, actual)) {
                throw new BizException(401, "登录凭证校验失败，请重新登录");
            }
            JsonNode node = objectMapper.readTree(DECODER.decode(parts[1]));
            long exp = node.path("exp").asLong();
            if (exp < System.currentTimeMillis() / 1000) {
                throw new BizException(401, "登录已过期，请重新登录");
            }
            return new JwtUser(node.path("sub").asLong(),
                    node.path("username").asText(),
                    node.path("role").asText());
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            throw new BizException(401, "登录凭证无效，请重新登录");
        }
    }

    private byte[] sign(String content) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret, "HmacSHA256"));
        return mac.doFinal(content.getBytes(StandardCharsets.UTF_8));
    }

    private String encode(byte[] bytes) {
        return ENCODER.encodeToString(bytes);
    }

    public record JwtUser(Long userId, String username, String role) {
    }
}
