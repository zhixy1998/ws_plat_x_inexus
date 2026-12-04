package com.persee.workstation.infra.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * JWT 签发与解析服务。
 *
 * 这个类只负责 token 本身：
 * 1. generateToken：登录成功后生成 token
 * 2. parseToken：后续请求解析 token，还原成 LoginUser
 *
 * 注意：
 * JJWT 0.13 的 API 与老版本完全不同。
 * 生成用 Jwts.builder().subject(...).claim(...).signWith(...).compact()
 * 解析用 Jwts.parser().verifyWith(key).build().parseSignedClaims(token)
 */
public class JwtTokenService {

    private final JwtProperties properties;

    public JwtTokenService(JwtProperties properties) {
        this.properties = properties;
    }

    /**
     * 登录成功后调用，生成 JWT 字符串。
     *
     * @param userId      用户 ID，放进标准 claim：sub
     * @param userName    用户名，放进自定义 claim：userName
     * @param permissions 权限集合，放进自定义 claim：permissions
     * @return 签名后的 JWT 字符串
     */
    public String generateToken(String userId, String userName, Set<String> permissions) {
        Set<String> safePermissions = permissions == null ? Set.of() : permissions;

        return Jwts.builder()
                // sub 是 JWT 标准 claim，通常放用户唯一标识
                .subject(userId == null ? "" : userId)
                // 自定义 claim：后续解析时可以取出来构造 LoginUser
                .claim("userName", userName == null ? "" : userName)
                .claim("permissions", String.join(",", safePermissions))
                // 签发时间
                .issuedAt(new Date())
                // 过期时间 = 当前时间 + 配置的有效期
                .expiration(new Date(System.currentTimeMillis() + properties.getExpirationMs()))
                // 使用 HS256 签名；密钥长度不足会抛 WeakKeyException
                .signWith(signingKey())
                .compact();
    }

    /**
     * 后续请求中调用，解析并校验 JWT。
     *
     * 如果 token 过期、签名不对、格式错误，JJWT 会抛 JwtException 及其子类，
     * 由 JwtAuthenticationFilter 捕获并统一返回 401。
     */
    public LoginUser parseToken(String token) {
        Claims claims = Jwts.parser()
                // 用同一个密钥验签；验签失败会直接抛异常
                .verifyWith(signingKey())
                .build()
                // 只解析签名 JWT 的 claims，不会接受未签名 token
                .parseSignedClaims(token)
                .getPayload();

        Set<String> permissions = parsePermissions(claims.get("permissions", String.class));

        return LoginUser.builder()
                .userId(claims.getSubject())
                .userName(claims.get("userName", String.class))
                // 当前没有角色表，roles 先置空；后续可从 token 或数据库补充
                .roles(Set.of())
                .permissions(permissions)
                .build();
    }

    /**
     * 根据配置的字符串密钥构造 SecretKey。
     *
     * 生产环境建议：
     * 1. 用 Jwts.SIG.HS256.key().build() 生成随机密钥
     * 2. Base64 后存入配置中心或环境变量
     * 3. 这里用 Decoders.BASE64.decode(secret) 解码
     *
     * 当前为了和现有 jwt.secret 配置兼容，直接按 UTF-8 字节读取。
     */
    private SecretKey signingKey() {
        String secret = properties.getSecret();
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalArgumentException("jwt.secret 至少应为 32 字节（HS256 要求）");
        }
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * token 里的 permissions 是用逗号拼接的字符串，这里还原成 Set。
     */
    private Set<String> parsePermissions(String permissionsText) {
        if (permissionsText == null || permissionsText.isBlank()) {
            return Set.of();
        }
        Set<String> result = new LinkedHashSet<>();
        Arrays.stream(permissionsText.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .forEach(result::add);
        return result;
    }
}
