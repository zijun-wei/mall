# 计费系统

基于SpringBoot、SpringCloud、MyBatis实现的计费微服务系统，使用Nacos作为注册中心，Spring Cloud Gateway作为API网关。

## 技术栈

- **JDK**: 21
- **Spring Boot**: 3.2.0
- **Spring Cloud**: 2023.0.0
- **Spring Cloud Gateway**: API网关
- **Spring Cloud Alibaba**: 2023.0.1.1
- **MyBatis**: 3.0.3
- **MySQL**: 8.2.0 (mysql-connector-j)
- **Druid**: 1.2.20
- **Nacos**: 作为服务注册与发现中心、配置中心

## 项目结构

```
billing-system/
├── gateway/                      # API网关服务
│   ├── src/main/java/com/mall/gateway/
│   │   ├── GatewayApplication.java    # 启动类
│   │   ├── controller/               # 控制器层
│   │   ├── config/                   # 配置类（跨域等）
│   │   └── filter/                   # 过滤器（日志、认证等）
│   └── src/main/resources/
│       ├── application.yml            # 配置文件（路由规则）
│       └── bootstrap.yml             # Nacos配置
├── charging/                    # 计费微服务
│   ├── src/main/java/com/mall/charging/
│   │   ├── ChargingApplication.java    # 启动类
│   │   ├── controller/                # 控制器层
│   │   ├── service/                   # 服务层
│   │   ├── mapper/                    # Mapper接口
│   │   ├── entity/                    # 实体类
│   │   └── config/                    # 配置类
│   └── src/main/resources/
│       ├── application.yml            # 配置文件
│       ├── bootstrap.yml              # Nacos配置
│       ├── mapper/                    # MyBatis映射文件
│       └── db/
│           └── schema.sql             # 数据库脚本
└── pom.xml                        # 父POM
```

## 功能特性

### 1. API网关（Gateway）
- 统一入口：所有外部请求通过Gateway转发
- 服务发现：基于Nacos自动发现后端服务
- 路由转发：将请求路由到对应的微服务
- 全局过滤：日志记录、认证校验等
- 跨域支持：统一处理跨域请求
- 限流保护：支持请求限流（需配置Redis）

### 2. 计费功能
- 支持多种计费类型：订单计费、充值、退款
- 支持多种计费规则：固定金额、百分比、阶梯计费
- 自动应用计费规则计算实际金额
- 支持金额上下限限制

### 3. 计费规则管理
- 创建、更新、删除计费规则
- 规则启用/禁用
- 按类型查询规则

### 4. 计费记录查询
- 按用户ID查询计费记录
- 按订单ID查询计费记录
- 查询用户总消费金额

## 快速开始

### 前置要求

1. **JDK 21+**（必须，Spring Boot 3 要求最低 JDK 17）
2. **Maven 3.6+**
3. **MySQL 8.0+**
4. **Nacos Server 2.x**（已包含在项目中，见 `nacos-server` 目录）
5. **Docker**（可选，用于Docker方式启动Nacos）

### 依赖版本说明

如果遇到Maven依赖解析问题，请确保：

1. **Maven仓库配置正确**：确保可以访问Maven Central仓库
2. **刷新Maven项目**：在IDE中执行Maven Reload/Update Project
3. **清理并重新构建**：
   ```bash
   mvn clean install -U
   ```
4. **版本兼容性**：
   - JDK: 21（Spring Boot 3 要求最低 JDK 17）
   - Spring Boot: 3.2.0
   - Spring Cloud: 2023.0.0
   - Spring Cloud Alibaba: 2023.0.1.1
   - MyBatis Spring Boot Starter: 3.0.3
   - MySQL Connector: 8.2.0 (使用 mysql-connector-j 而非 mysql-connector-java)
   
   注意：Spring Boot 3 使用了 Jakarta EE 9+，包名从 `javax.*` 改为 `jakarta.*`。
   本项目代码已适配 Spring Boot 3。

### 安装步骤

#### 1. 启动Nacos Server

**方式一：使用Docker Compose（推荐）**

```bash
cd nacos-server
docker-compose up -d
```

**方式二：使用启动脚本**

Windows:
```cmd
cd nacos-server
start-nacos.bat
```

Linux/Mac:
```bash
cd nacos-server
chmod +x start-nacos.sh
./start-nacos.sh
```

**方式三：手动启动**

下载Nacos Server，解压后执行：
```bash
# Windows
startup.cmd -m standalone

# Linux/Mac
sh startup.sh -m standalone
```

访问 http://localhost:8848/nacos，默认用户名/密码：nacos/nacos

#### 1.1 配置Nacos配置中心（可选但推荐）

1. 登录Nacos控制台
2. 进入 **配置管理** -> **配置列表**
3. 创建以下配置（参考 `nacos-server/nacos-config-examples/` 目录下的示例文件）：
   - `charging-service-common.yaml`：通用配置
   - `charging-service-db.yaml`：数据库配置
   - `charging-service-ext.yaml`：扩展配置

详细说明请参考 `nacos-server/NACOS_CONFIG_GUIDE.md`

#### 2. 创建数据库

**计费系统数据库：**
执行 `charging/src/main/resources/db/schema.sql` 脚本创建数据库和表。

**Nacos配置数据库（如果使用数据库模式）：**
执行 `nacos-server/nacos-mysql.sql` 脚本创建Nacos配置数据库。

#### 3. 配置数据库连接

修改 `charging/src/main/resources/application.yml` 中的数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/billing_db?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: your_username
    password: your_password
```

#### 4. 配置Nacos地址

如果Nacos不在本地，修改 `application.yml` 中的Nacos地址：

```yaml
spring:
  cloud:
    nacos:
      discovery:
        server-addr: your_nacos_host:8848
```

#### 5. 启动服务

**启动顺序：**
1. 先启动Nacos Server
2. 启动charging计费服务
3. 启动gateway网关服务

```bash
# 在项目根目录执行
mvn clean install

# 启动计费服务（端口8081）
cd charging
mvn spring-boot:run

# 启动网关服务（端口8080）
cd ../gateway
mvn spring-boot:run
```

**服务端口：**
- Gateway网关：http://localhost:8080
- Charging计费服务：http://localhost:8081

**访问方式：**
- 通过网关访问：http://localhost:8080/api/billing/**
- 直接访问计费服务：http://localhost:8081/api/billing/**

## API接口

> **注意**：所有API接口都可以通过Gateway网关访问（端口8080），也可以直接访问charging服务（端口8081）。

### 1. 执行计费

**POST** `http://localhost:8080/api/billing/execute`（通过网关）

或

**POST** `http://localhost:8081/api/billing/execute`（直接访问）

请求体：
```json
{
  "userId": 1001,
  "orderId": "ORDER20240101001",
  "baseAmount": 100.00,
  "billingType": "ORDER"
}
```

响应：
```json
{
  "success": true,
  "data": {
    "id": 1,
    "userId": 1001,
    "orderId": "ORDER20240101001",
    "billingType": "ORDER",
    "amount": 105.00,
    "status": "SUCCESS",
    "description": "订单计费，基础金额: 100.00, 实际金额: 105.00"
  },
  "message": "计费成功"
}
```

### 2. 查询用户计费记录

**GET** `http://localhost:8080/api/billing/records/{userId}`

响应：
```json
{
  "success": true,
  "data": [
    {
      "id": 1,
      "userId": 1001,
      "orderId": "ORDER20240101001",
      "billingType": "ORDER",
      "amount": 105.00,
      "status": "SUCCESS"
    }
  ]
}
```

### 3. 查询用户总消费金额

**GET** `http://localhost:8080/api/billing/total/{userId}`

响应：
```json
{
  "success": true,
  "data": 105.00
}
```

### 4. 根据订单ID查询计费记录

**GET** `http://localhost:8080/api/billing/order/{orderId}`

### 5. 创建计费规则

**POST** `http://localhost:8080/api/billing/rule`

请求体：
```json
{
  "ruleName": "订单计费-10%手续费",
  "ruleType": "ORDER",
  "ruleValue": 10.0000,
  "minAmount": 0.01,
  "maxAmount": 2000.00,
  "enabled": 1
}
```

### 6. 查询所有启用的规则

**GET** `http://localhost:8080/api/billing/rules`

### 7. 网关健康检查

**GET** `http://localhost:8080/gateway/health`

**GET** `http://localhost:8080/gateway/info`

## 计费规则类型说明

- **FIXED**: 固定金额，在基础金额上直接加上或减去固定值
- **PERCENTAGE**: 百分比，按百分比计算（ruleValue为百分比值，如5表示5%）
- **TIERED**: 阶梯计费，根据金额区间应用不同费率（可根据业务需求扩展）

## 网关路由配置

Gateway网关配置了以下路由规则：

| 路由ID | 路径 | 目标服务 | 说明 |
|--------|------|---------|------|
| charging-service | `/api/billing/**` | charging-service | 计费服务路由 |
| charging-health | `/health/**` | charging-service | 健康检查路由 |

所有以 `/api/billing/` 开头的请求都会被转发到 `charging-service` 服务。

## 注意事项

1. **JDK版本要求**：必须使用 JDK 21（Spring Boot 3 要求最低 JDK 17，推荐使用 JDK 21）
2. **启动顺序**：先启动Nacos，再启动charging服务，最后启动gateway服务
3. 确保Nacos服务已启动并可以访问
4. 确保MySQL数据库已创建并执行了初始化脚本
5. Gateway默认端口为8080，Charging服务默认端口为8081，可在各自的application.yml中修改
6. 所有金额计算使用BigDecimal，确保精度
7. 计费记录支持幂等性，相同订单ID不会重复计费
8. Gateway支持跨域，可直接在前端调用
9. 限流功能需要配置Redis（当前配置中已预留，但未启用）
10. **Spring Boot 3变更**：
    - 使用 Jakarta EE 9+（包名从 `javax.*` 改为 `jakarta.*`）
    - MySQL驱动使用 `mysql-connector-j` 而非 `mysql-connector-java`
    - MyBatis Spring Boot Starter 升级到 3.0.3

## 开发建议

1. 可以根据实际业务需求扩展阶梯计费逻辑
2. 可以添加更多的计费规则类型
3. 可以集成分布式事务（如Seata）保证数据一致性
4. 可以添加缓存提高查询性能
5. 可以添加消息队列处理异步计费任务
