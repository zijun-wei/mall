package com.mall.gateway.filter;

import com.mall.gateway.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * 认证过滤器（示例）
 * 可以根据实际需求实现JWT、Token等认证逻辑
 */
@Slf4j
@Component
public class AuthFilter implements GlobalFilter, Ordered {

    @Autowired
    private JwtUtil jwtUtil;

    private static final String[] WHITE_LIST = {
        "/health",
        "/api/billing/health",
        "/login",
        "/register",
        "/oauth/**",
        "/actuator/**"
    };

    // 需要特定角色才能访问的路径前缀
    private static final String[] ADMIN_PATHS = {
        "/admin/**",
        "/api/billing/admin/**"
    };

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        // 检查是否在白名单中
        if (isWhiteList(path)) {
            return chain.filter(exchange);
        }

        // 提取并验证JWT令牌
        String token = extractToken(request);
        if (token == null || token.isEmpty()) {
            log.warn("未找到认证令牌，路径: {}", path);
            return unauthorizedResponse(exchange, "缺少认证令牌");
        }

        // 验证令牌有效性
        if (!jwtUtil.validateToken(token)) {
            log.warn("无效的认证令牌，路径: {}", path);
            return unauthorizedResponse(exchange, "无效的认证令牌");
        }

        // 检查路径是否需要管理员权限
        if (isAdminPath(path) && !jwtUtil.hasRole(token, "ADMIN")) {
            log.warn("用户无管理员权限访问受保护路径: {}", path);
            return forbiddenResponse(exchange, "无权访问该资源");
        }

        // 将用户信息添加到请求头中传递给下游服务
        String username = jwtUtil.getUsernameFromToken(token);
        ServerHttpRequest mutatedRequest = request.mutate()
                .header("X-User-Name", username)
                .header("X-User-Roles", String.join(",", jwtUtil.getRolesFromToken(token)))
                .build();

        log.debug("认证成功，用户: {}, 路径: {}", username, path);
        return chain.filter(exchange.mutate().request(mutatedRequest).build());
    }

    /**
     * 检查路径是否在白名单中
     */
    private boolean isWhiteList(String path) {
        for (String whitePath : WHITE_LIST) {
            if (path.startsWith(whitePath)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 检查路径是否需要管理员权限
     */
    private boolean isAdminPath(String path) {
        for (String adminPath : ADMIN_PATHS) {
            if (path.startsWith(adminPath.replace("**", ""))) {
                return true;
            }
        }
        return false;
    }

    /**
     * 从请求头中提取JWT令牌
     */
    private String extractToken(ServerHttpRequest request) {
        String bearerToken = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

    /**
     * 返回未授权响应
     */
    private Mono<Void> unauthorizedResponse(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);

        String jsonResponse = String.format("{\"error\":\"%s\",\"message\":\"%s\",\"status\":%d}",
                                          "Unauthorized", message, HttpStatus.UNAUTHORIZED.value());
        response.getHeaders().add("Content-Type", "application/json");

        return response.writeWith(
            Mono.fromSupplier(() ->
                response.bufferFactory().wrap(jsonResponse.getBytes())
            )
        );
    }

    /**
     * 返回禁止访问响应
     */
    private Mono<Void> forbiddenResponse(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.FORBIDDEN);

        String jsonResponse = String.format("{\"error\":\"%s\",\"message\":\"%s\",\"status\":%d}",
                                          "Forbidden", message, HttpStatus.FORBIDDEN.value());
        response.getHeaders().add("Content-Type", "application/json");

        return response.writeWith(
            Mono.fromSupplier(() ->
                response.bufferFactory().wrap(jsonResponse.getBytes())
            )
        );
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
