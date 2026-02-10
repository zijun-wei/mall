# CLAUDE.md

本文档为 Claude Code (claude.ai/code) 在order模块中处理代码时提供指导。

## 架构设计

系统采用微服务架构，包含：
- 用于服务发现和配置管理的中心化 Nacos 服务器
- 路由请求至后端服务的 API 网关（端口 8082）
- 基于 MySQL 和 Druid 连接池的数据库持久化方案
- 使用 MyBatis 进行数据库交互

## 关键配置

- **网关端口**：8082（将 /api/billing/** 路由至计费服务）
- **Nacos 地址**：localhost:8848（默认）
- **JDK 要求**：21（Spring Boot 3 兼容性要求）

## 核心模块
- `./src/main/java/com/mall/order/mapper`为持久化层，用于保存持久化逻辑
- `./src/main/java/com/mall/order/machine`保存状态机逻辑，用于处理状态流转

