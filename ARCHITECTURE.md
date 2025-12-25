# Todo List API 架构文档

## 概述

Todo List API 是一个基于Spring Boot的RESTful Web服务，采用分层架构设计，实现了完整的Todo管理系统，包含用户认证、Todo管理、标签系统和活动日志记录。

## 技术栈

- **后端框架**: Spring Boot 3.2.0
- **数据库**: MySQL 8.0
- **ORM**: MyBatis 3.0.3
- **安全**: Spring Security + JWT
- **API文档**: Swagger/OpenAPI 3.0
- **映射**: 自定义Mapper + MapStruct
- **构建工具**: Maven
- **Java版本**: JDK 17+

## 架构分层

### 1. 表现层 (Presentation Layer)
**职责**: 处理HTTP请求，参数验证，响应格式化

```
controller/
├── AuthenticationController.java  # 用户认证接口
├── TodoController.java          # Todo管理接口  
├── TagController.java           # 标签管理接口
├── ActivityController.java       # 活动记录接口
├── UserController.java          # 用户管理接口(管理员)
└── GlobalExceptionHandler.java   # 全局异常处理
```

### 2. 业务逻辑层 (Business Logic Layer)
**职责**: 实现业务规则，数据处理逻辑，事务管理

```
service/
├── AuthenticationServiceImpl  # 认证业务逻辑
├── TodoServiceImpl         # Todo业务逻辑
├── TagServiceImpl         # 标签业务逻辑
├── ActivityServiceImpl     # 活动记录业务逻辑
└── UserDetailsServiceImpl  # 用户详情服务
```

### 3. 数据访问层 (Data Access Layer)
**职责**: 数据库操作，SQL映射和查询

```
repository/
├── TodoRepository    # Todo数据访问接口
├── UserRepository    # 用户数据访问接口
├── TagRepository     # 标签数据访问接口
└── ActivityRepository # 活动数据访问接口
```

#### MyBatis映射层 (Mapping Layer)
```
mapper/
├── TodoMapper.xml    # Todo SQL映射文件
├── UserMapper.xml    # 用户 SQL映射文件
├── TagMapper.xml     # 标签 SQL映射文件
└── ActivityMapper.xml # 活动 SQL映射文件
```

### 4. 安全层 (Security Layer)
**职责**: 身份认证，授权控制，JWT令牌管理

```
security/
├── SecurityConfig        # 安全配置
├── JwtUtils            # JWT工具类
├── AuthTokenFilter     # JWT认证过滤器
└── AuthEntryPointJwt   # 认证入口点
```

### 5. 数据传输层 (Data Transfer Layer)
**职责**: 数据对象映射，API接口定义

```
dto/
├── TodoDTO           # Todo数据传输对象
├── UserDTO           # 用户数据传输对象
├── TagDTO            # 标签数据传输对象
├── JwtResponseDTO     # JWT响应对象
├── LoginRequestDTO    # 登录请求对象
└── RegisterRequestDTO # 注册请求对象
```

### 6. 实体层 (Entity Layer)
**职责**: 数据库模型，JPA实体定义

```
model/
├── User           # 用户实体
├── Todo           # Todo实体
├── Tag            # 标签实体
├── Activity       # 活动记录实体
├── Status         # Todo状态枚举
├── Priority       # Todo优先级枚举
├── Role           # 用户角色枚举
└── Action         # 活动类型枚举
```

### 7. 映射层 (Mapping Layer)
**职责**: DTO与Entity之间的转换

```
mapper/
├── TodoMapper    # Todo映射器
├── UserMapper    # 用户映射器
└── TagMapper     # 标签映射器
```

## 数据库设计

### 用户表 (users)
```sql
- id: Long (PK)
- username: String (UNIQUE)
- email: String (UNIQUE) 
- password: String (encrypted)
- role: Enum (USER, ADMIN)
```

### Todo表 (todos)
```sql
- id: Long (PK)
- name: String
- description: String
- due_date: LocalDateTime
- priority: Enum (LOW, MEDIUM, HIGH)
- status: Enum (PENDING, IN_PROGRESS, COMPLETED)
- user_id: Long (FK -> users.id)
- created_at: LocalDateTime
- updated_at: LocalDateTime
```

### 标签表 (tags)
```sql
- id: Long (PK)
- name: String (UNIQUE)
```

### Todo标签关联表 (todo_tags)
```sql
- todo_id: Long (FK -> todos.id)
- tag_id: Long (FK -> tags.id)
```

### 活动记录表 (activities)
```sql
- id: Long (PK)
- action: Enum (CREATE, UPDATE, DELETE, COMPLETE, SHARE)
- timestamp: LocalDateTime
- user_id: Long (FK -> users.id)
- todo_id: Long (FK -> todos.id)
```

## API设计

### 认证API
- `POST /api/auth/register` - 用户注册
- `POST /api/auth/login` - 用户登录

### Todo API
- `GET /api/todos` - 获取用户Todos (分页)
- `GET /api/todos/{id}` - 获取单个Todo
- `POST /api/todos` - 创建Todo
- `PUT /api/todos/{id}` - 更新Todo
- `DELETE /api/todos/{id}` - 删除Todo
- `PATCH /api/todos/{id}/status` - 更新Todo状态
- `GET /api/todos/status/{status}` - 按状态筛选
- `GET /api/todos/due-before/{date}` - 截止日期前筛选
- `GET /api/todos/due-after/{date}` - 截止日期后筛选
- `GET /api/todos/due-between/{start}/{end}` - 日期范围筛选
- `GET /api/todos/admin/all` - 管理员获取所有Todos

### 标签API
- `GET /api/tags` - 获取标签列表 (分页)
- `GET /api/tags/{id}` - 获取单个标签
- `POST /api/tags` - 创建标签
- `PUT /api/tags/{id}` - 更新标签
- `DELETE /api/tags/{id}` - 删除标签
- `GET /api/tags/batch` - 批量获取标签

### 活动API
- `GET /api/activities` - 获取用户活动
- `GET /api/activities/todo/{id}` - 获取Todo活动

### 管理员API
- `GET /api/users/admin/all` - 获取所有用户
- `GET /api/users/admin/{id}` - 获取用户详情
- `PATCH /api/users/admin/{id}/role` - 更新用户角色
- `DELETE /api/users/admin/{id}` - 删除用户
- `POST /api/users/make-admin/{username}` - 设置管理员

## 安全特性

### JWT认证流程
1. 用户登录后获取JWT令牌
2. 请求头携带 `Authorization: Bearer <token>`
3. AuthTokenFilter验证令牌有效性
4. 设置Spring Security上下文

### 权限控制
- **普通用户**: 只能访问自己的Todos
- **管理员**: 可以访问所有数据和用户管理功能

### 数据保护
- 密码BCrypt加密
- JWT令牌有效期控制
- API端点权限保护

## 设计原则

### SOLID原则应用
- **单一职责**: 每个类专注单一功能
- **开闭原则**: 通过接口扩展，不修改现有代码
- **里氏替换**: 接口实现可互换
- **接口隔离**: 细粒度接口设计
- **依赖倒置**: 依赖抽象而非具体实现

### 其他设计原则
- **RESTful设计**: 遵循REST API规范
- **分层架构**: 清晰的层次划分
- **DTO模式**: 解耦内部和外部数据模型
- **异常处理**: 统一的异常处理机制
- **日志记录**: 完整的操作审计

## 扩展性考虑

### 水平扩展
- 无状态JWT认证
- 数据库读写分离
- 微服务架构可拆分

### 功能扩展
- WebSocket实时通知
- 批量操作接口
- 数据导入导出
- 多租户支持

## 部署架构

### 生产环境建议
```
[客户端] -> [负载均衡器] -> [API集群] -> [数据库集群]
                      |
                   [Redis缓存] 
```

### 容器化部署
- Docker容器化
- Kubernetes编排
- CI/CD自动化部署

---

*架构图请参考 `architecture.puml` 文件，可使用PlantUML工具生成可视化图表。*

---

# Todo List API Architecture Documentation

## Overview

Todo List API is a Spring Boot-based RESTful web service implementing layered architecture design, providing a complete Todo management system with user authentication, Todo management, tagging system, and activity logging.

## Technology Stack

- **Backend Framework**: Spring Boot 3.2.0
- **Database**: MySQL 8.0
- **ORM**: MyBatis 3.0.3
- **Security**: Spring Security + JWT
- **API Documentation**: Swagger/OpenAPI 3.0
- **Mapping**: MapStruct
- **Build Tool**: Maven
- **Java Version**: JDK 17+

## Architectural Layers

### 1. Presentation Layer
**Responsibilities**: Handle HTTP requests, parameter validation, response formatting

```
controller/
├── AuthenticationController.java  # User authentication APIs
├── TodoController.java          # Todo management APIs  
├── TagController.java           # Tag management APIs
├── ActivityController.java       # Activity logging APIs
├── UserController.java          # User management APIs (admin)
└── GlobalExceptionHandler.java   # Global exception handling
```

### 2. Business Logic Layer
**Responsibilities**: Implement business rules, data processing logic, transaction management

```
service/
├── AuthenticationServiceImpl  # Authentication business logic
├── TodoServiceImpl         # Todo business logic
├── TagServiceImpl         # Tag business logic
├── ActivityServiceImpl     # Activity logging business logic
└── UserDetailsServiceImpl  # User details service
```

### 3. Data Access Layer
**Responsibilities**: Database operations, query optimization

```
repository/
├── TodoRepository    # Todo data access
├── UserRepository    # User data access
├── TagRepository     # Tag data access
└── ActivityRepository # Activity data access
```

### 4. Security Layer
**Responsibilities**: Identity authentication, authorization control, JWT token management

```
security/
├── SecurityConfig        # Security configuration
├── JwtUtils            # JWT utility class
├── AuthTokenFilter     # JWT authentication filter
└── AuthEntryPointJwt   # Authentication entry point
```

### 5. Data Transfer Layer
**Responsibilities**: Data object mapping, API interface definitions

```
dto/
├── TodoDTO           # Todo data transfer object
├── UserDTO           # User data transfer object
├── TagDTO            # Tag data transfer object
├── JwtResponseDTO     # JWT response object
├── LoginRequestDTO    # Login request object
└── RegisterRequestDTO # Registration request object
```

### 6. Entity Layer
**Responsibilities**: Database models, JPA entity definitions

```
model/
├── User           # User entity
├── Todo           # Todo entity
├── Tag            # Tag entity
├── Activity       # Activity record entity
├── Status         # Todo status enum
├── Priority       # Todo priority enum
├── Role           # User role enum
└── Action         # Activity type enum
```

### 7. Mapping Layer
**Responsibilities**: DTO and Entity transformation

```
mapper/
├── TodoMapper    # Todo mapper
├── UserMapper    # User mapper
└── TagMapper     # Tag mapper
```

## Database Design

### Users Table
```sql
- id: Long (PK)
- username: String (UNIQUE)
- email: String (UNIQUE) 
- password: String (encrypted)
- role: Enum (USER, ADMIN)
```

### Todos Table
```sql
- id: Long (PK)
- name: String
- description: String
- due_date: LocalDateTime
- priority: Enum (LOW, MEDIUM, HIGH)
- status: Enum (PENDING, IN_PROGRESS, COMPLETED)
- user_id: Long (FK -> users.id)
- created_at: LocalDateTime
- updated_at: LocalDateTime
```

### Tags Table
```sql
- id: Long (PK)
- name: String (UNIQUE)
```

### Todo Tags Junction Table (todo_tags)
```sql
- todo_id: Long (FK -> todos.id)
- tag_id: Long (FK -> tags.id)
```

### Activities Table
```sql
- id: Long (PK)
- action: Enum (CREATE, UPDATE, DELETE, COMPLETE, SHARE)
- timestamp: LocalDateTime
- user_id: Long (FK -> users.id)
- todo_id: Long (FK -> todos.id)
```

## API Design

### Authentication APIs
- `POST /api/auth/register` - User registration
- `POST /api/auth/login` - User login

### Todo APIs
- `GET /api/todos` - Get user Todos (paginated)
- `GET /api/todos/{id}` - Get single Todo
- `POST /api/todos` - Create Todo
- `PUT /api/todos/{id}` - Update Todo
- `DELETE /api/todos/{id}` - Delete Todo
- `PATCH /api/todos/{id}/status` - Update Todo status
- `GET /api/todos/status/{status}` - Filter by status
- `GET /api/todos/due-before/{date}` - Filter by due date before
- `GET /api/todos/due-after/{date}` - Filter by due date after
- `GET /api/todos/due-between/{start}/{end}` - Filter by date range
- `GET /api/todos/admin/all` - Admin get all Todos

### Tag APIs
- `GET /api/tags` - Get tag list (paginated)
- `GET /api/tags/{id}` - Get single tag
- `POST /api/tags` - Create tag
- `PUT /api/tags/{id}` - Update tag
- `DELETE /api/tags/{id}` - Delete tag
- `GET /api/tags/batch` - Batch get tags

### Activity APIs
- `GET /api/activities` - Get user activities
- `GET /api/activities/todo/{id}` - Get Todo activities

### Admin APIs
- `GET /api/users/admin/all` - Get all users
- `GET /api/users/admin/{id}` - Get user details
- `PATCH /api/users/admin/{id}/role` - Update user role
- `DELETE /api/users/admin/{id}` - Delete user
- `POST /api/users/make-admin/{username}` - Set admin

## Security Features

### JWT Authentication Flow
1. User login to get JWT token
2. Request header carries `Authorization: Bearer <token>`
3. AuthTokenFilter validates token validity
4. Set Spring Security context

### Access Control
- **Regular Users**: Can only access their own Todos
- **Admin Users**: Can access all data and user management

### Data Protection
- Password BCrypt encryption
- JWT token expiration control
- API endpoint protection

## Design Principles

### SOLID Principles Application
- **Single Responsibility**: Each class focuses on single functionality
- **Open/Closed**: Extend through interfaces, don't modify existing code
- **Liskov Substitution**: Interface implementations are interchangeable
- **Interface Segregation**: Fine-grained interface design
- **Dependency Inversion**: Depend on abstractions, not concrete implementations

### Other Design Principles
- **RESTful Design**: Follow REST API specifications
- **Layered Architecture**: Clear layer separation
- **DTO Pattern**: Decouple internal and external data models
- **Exception Handling**: Unified exception handling mechanism
- **Logging**: Complete operation auditing

## Scalability Considerations

### Horizontal Scaling
- Stateless JWT authentication
- Database read-write separation
- Microservice architecture can be split

### Feature Extensions
- WebSocket real-time notifications
- Batch operation APIs
- Data import/export
- Multi-tenant support

## Deployment Architecture

### Production Environment Recommendation
```
[Client] -> [Load Balancer] -> [API Cluster] -> [Database Cluster]
                      |
                   [Redis Cache] 
```

### Containerized Deployment
- Docker containerization
- Kubernetes orchestration
- CI/CD automated deployment

---

*Architecture diagram: Please refer to the `architecture.puml` file, which can be used to generate visual diagrams using PlantUML tools.*