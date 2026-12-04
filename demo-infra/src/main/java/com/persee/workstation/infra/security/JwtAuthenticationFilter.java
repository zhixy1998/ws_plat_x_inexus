package com.persee.workstation.infra.security;

import com.persee.workstation.common.result.ResultCodeEnum;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT 请求过滤器。
 *
 * 作用：
 * 1. 从请求头 Authorization: Bearer <token> 中取出 JWT
 * 2. 调用 JwtTokenService 解析 token
 * 3. 把解析出的用户放进 LoginUserContext，供 @RequirePermission 使用
 * 4. token 无效或过期时，直接返回 401 JSON
 *
 * 注意：
 * Filter 在 DispatcherServlet 之前执行，
 * 所以 @RestControllerAdvice 抓不到这里抛出的异常，必须自己 catch 并写响应。
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    /** 登录接口本身不能要求 token，否则没法登录 */
    private static final String LOGIN_PATH = "/api/system/login";

    /** Authorization 头的前缀，注意后面有一个空格 */
    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtTokenService jwtTokenService;

    public JwtAuthenticationFilter(JwtTokenService jwtTokenService) {
        this.jwtTokenService = jwtTokenService;
    }

    /**
     * 哪些请求跳过 JWT 解析。
     * 目前只排除登录接口；错误页、静态资源等一般也不会带 token，放行即可。
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return LOGIN_PATH.equals(request.getRequestURI());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);

        // 没带 Authorization 头：放行。
        // 是否需要强制登录，由业务方法上的 @RequirePermission 决定。
        if (authorization == null || !authorization.startsWith(BEARER_PREFIX)) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            // 去掉 "Bearer " 前缀，得到纯 token 字符串
            String token = authorization.substring(BEARER_PREFIX.length());
            LoginUser loginUser = jwtTokenService.parseToken(token);

            // 放入 ThreadLocal，后续 @RequirePermission 从这里取当前用户
            LoginUserContext.set(loginUser);

            filterChain.doFilter(request, response);
        } catch (JwtException | IllegalArgumentException ex) {
            // JwtException：过期、签名错误、格式错误
            // IllegalArgumentException：空 token 等参数问题
            writeUnauthorized(response);
        } finally {
            // 必须清理，避免线程池复用时把上一个用户的信息带到下一个请求
            LoginUserContext.clear();
        }
    }

    /**
     * 直接写 401 响应，格式与项目统一 Result 保持一致。
     * 这里手写 JSON，是为了不依赖具体 Jackson 版本（Boot 4 可能使用 Jackson 3）。
     */
    private void writeUnauthorized(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(String.format(
                "{\"code\":%d,\"success\":false,\"message\":\"%s\",\"data\":null}",
                ResultCodeEnum.TOKEN_ERROR.getCode(),
                ResultCodeEnum.TOKEN_ERROR.getMessage()
        ));
    }
}
