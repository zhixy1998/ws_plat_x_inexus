package com.persee.workstation.infra.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * JWT 配置属性。
 *
 * 读取 application.properties 中：
 * - jwt.secret         签名密钥
 * - jwt.expiration-ms token 有效期（毫秒）
 *
 * 说明：
 * 当前实现使用 JJWT 的 HS256 算法，密钥至少 32 字节。
 * 这里给的默认值仅用于本地开发，生产环境必须替换为随机强密钥，且不要提交到代码仓库。
 */
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    /** HS256 签名密钥，至少 32 字节 */
    private String secret = "demo-jwt-secret-key-please-change-in-production-1234567890";

    /** token 有效期，默认 1 小时（单位：毫秒） */
    private long expirationMs = 3600000L;

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public long getExpirationMs() {
        return expirationMs;
    }

    public void setExpirationMs(long expirationMs) {
        this.expirationMs = expirationMs;
    }
}
