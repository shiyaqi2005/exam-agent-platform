# Exam Agent Platform

第一阶段后端基础架构已经初始化，包含：

- Spring Boot 3 工程骨架
- PostgreSQL + Flyway
- Redis
- Spring Security + JWT
- 统一响应结构与全局异常处理
- 参数校验
- OpenAPI / Swagger
- Docker Compose 本地环境

## 启动方式

### 使用 Docker Compose

```bash
docker compose up --build
```

### 本地启动

1. 复制 `.env.example` 中的配置到本地环境变量。
2. 启动 PostgreSQL 与 Redis。
3. 执行：

```bash
mvn spring-boot:run
```

## 关键接口

- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/users/me`
- `GET /actuator/health`
- `GET /swagger-ui/index.html`
