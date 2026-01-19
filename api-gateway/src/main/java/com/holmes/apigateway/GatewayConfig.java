package com.holmes.apigateway;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // 路由1：将访问 /api/provider/** 的请求，负载均衡到 provider-8201 服务
                .route("provider_route", r -> r
                        .path("/api/user/**") // 断言：匹配路径
                        .filters(f -> f.stripPrefix(2)) // 过滤器：去掉第一段路径（/api），再转发给Provider
                        .uri("lb://PROVIDER-SERVICE") // 目标URI: lb:// 表示从注册中心负载均衡获取实例
                )
                // 路由2：将访问 /api/user/** 的请求，负载均衡到 todo-service 服务
                 .route("todo_route", r -> r
                         .path("/api/todos/**")
                         .filters(f -> f.stripPrefix(1))
                         .uri("lb://TODO-SERVICE")
                 )
                // 路由3：将访问 /api/agent/** 的请求，负载均衡到 agent-service 服务
                .route("agent_route", r -> r
                        .path("/api/agent/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("lb://AGENT-SERVICE")
                )
                // 路由4：直接重定向或转发到固定URL
                .route("baidu_redirect", r -> r
                        .path("/baidu")
                        .filters(f -> f.rewritePath("/baidu", "/"))
                        .uri("https://www.baidu.com")
                )
                .build();
    }
}