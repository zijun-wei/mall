# CLAUDE.md

本文档为 Claude Code (claude.ai/code) 在gateway模块中处理代码时提供指导。

## 架构设计

系统采用微服务架构，包含：
- 用于服务发现和配置管理的中心化 Nacos 服务器
- 路由请求至后端服务的 API 网关（端口 8080）

## 关键配置

- **网关端口**：8080（将 /api/billing/** 路由至计费服务）
- **Nacos 地址**：localhost:8848（默认）
- **JDK 要求**：21（Spring Boot 3 兼容性要求）

## 核心模块
- `../src/main/java/com/mall/gateway/config`为配置模块，用于规划配置信息
- `../src/main/java/com/mall/gateway/filter`为过滤器，用于鉴权，日志记录等功能

