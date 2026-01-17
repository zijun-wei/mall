# CLAUDE.md

本文档为 Claude Code (claude.ai/code) 在charging模块中处理代码时提供指导。

## 架构设计

系统采用微服务架构，包含：
- 用于服务发现和配置管理的中心化 Nacos 服务器
- 处理计费操作的计费微服务（端口 8081）
- 基于 MySQL 和 Druid 连接池的数据库持久化方案
- 使用 MyBatis 进行数据库交互

## 常用命令

### 数据库设置
```bash
# 执行数据库架构脚本
# 在 MySQL 实例中运行 charging/src/main/resources/db/schema.sql
```

## 关键配置

- **计费服务端口**：8081
- **Nacos 地址**：localhost:8848（默认）
- **JDK 要求**：21（Spring Boot 3 兼容性要求）

## 重要说明

- Spring Boot 3 使用 Jakarta EE 9+（使用 jakarta.* 包而非 javax.*）
- 所有金额计算均使用 BigDecimal 保证精度
- 计费记录支持幂等性（防止同一订单 ID 重复计费）