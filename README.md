# Todo List API

## 语言 / Language
- [中文 (Chinese)](#中文)
- [English](#english)

---

## 中文

一个功能完整、可扩展的Todo List API，使用Spring Boot和MySQL构建，遵循SOLID原则和Test-Driven Development (TDD)实践。

## 技术栈

- **后端框架**: Spring Boot 3.2.0
- **数据库**: MySQL 8.0
- **安全**: Spring Security with JWT
- **API文档**: Swagger/OpenAPI 3.0
- **构建工具**: Maven
- **测试**: JUnit 5
- **ORM**: Hibernate
- **映射**: MapStruct
- **简化代码**: Lombok

## 运行环境

- **Java版本**: JDK 17 或更高版本（Spring Boot 3.2.0 要求）
- **Maven版本**: 3.8.0 或更高版本
- **MySQL版本**: 8.0 或更高版本

## 项目结构

```
├── src/
│   ├── main/
│   │   ├── java/com/todolist/api/
│   │   │   ├── config/         # 应用配置
│   │   │   ├── controller/     # REST控制器
│   │   │   ├── dto/            # 数据传输对象
│   │   │   ├── model/          # 实体类
│   │   │   ├── repository/     # 数据访问层
│   │   │   ├── security/       # 安全配置
│   │   │   ├── service/        # 业务逻辑
│   │   │   └── TodoListApiApplication.java  # 应用入口
│   │   └── resources/
│   │       └── application.properties  # 应用配置
│   └── test/                   # 测试代码
├── pom.xml                     # Maven依赖
└── README.md                   # 项目文档
```

## 功能特性

### 核心功能
- **用户认证与授权**: JWT令牌认证，支持用户注册、登录
- **Todo管理**: 完整CRUD操作，支持高级筛选和分页查询
- **优先级管理**: 支持低、中、高优先级设置
- **状态管理**: 支持待处理、进行中、已完成状态
- **标签功能**: 完整的标签CRUD管理和批量查询
- **活动日志**: 记录用户操作和Todo变更历史
- **管理员功能**: 用户管理、角色权限控制、全数据访问

### API端点
- **认证**: `/api/auth/register`, `/api/auth/login`
- **Todo**: `/api/todos` (完整CRUD操作 + 高级筛选)
- **标签**: `/api/tags` (标签CRUD管理 + 批量查询)
- **活动日志**: `/api/activities` (用户活动记录)
- **用户管理**: `/api/users/admin/*` (管理员专用)

## 安装与启动步骤

### 1. 安装Java

确保您已安装JDK 17或更高版本。您可以从[Oracle官方网站](https://www.oracle.com/java/technologies/downloads/)或[OpenJDK](https://adoptium.net/)下载安装。

验证Java安装：
```bash
java -version
```

### 2. 安装Maven

确保您已安装Maven 3.8.0或更高版本。您可以从[Maven官方网站](https://maven.apache.org/download.cgi)下载安装。

验证Maven安装：
```bash
mvn -version
```

### 3. 安装MySQL

确保您已安装MySQL 8.0或更高版本。您可以从[MySQL官方网站](https://dev.mysql.com/downloads/mysql/)下载安装。

### 4. 创建数据库

使用MySQL命令行或管理工具创建名为`todolist`的数据库：

```sql
CREATE DATABASE todolist CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 5. 配置数据库连接

在`application.properties`文件中配置MySQL连接信息：

```properties
# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/todolist?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=root
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
```

### 6. 构建并启动应用

使用Maven构建并启动应用：

```bash
cd todolist-api
mvn spring-boot:run
```

应用将在`http://localhost:8080`上运行。

## Postman Collection

项目根目录 `postman/` 目录下已包含 `TodoListAPI.postman_collection.json`，可直接导入 Postman ：

```text
File  ->  Import  ->  Raw text / File  ->  选择 postman/TodoListAPI.postman_collection.json
```

导入后在环境变量中设置：

| 变量 | 示例值 |
|------|--------|
| `baseUrl` | `http://localhost:8080` |
| `token`   | `Bearer eyJhbGciOi...` |

> 提示：登录接口返回的 `token` 字段即 JWT，本集合已在需要认证的请求头中引用 `Bearer {{token}}`。

---

## API文档

应用启动后，您可以通过Swagger UI访问API文档：

```
http://localhost:8080/swagger-ui.html
```

### API端点概览

#### 认证API
- `POST /api/auth/register` - 注册新用户
- `POST /api/auth/login` - 用户登录

#### Todo API
- `GET /api/todos` - 获取当前用户的Todo列表（分页）
- `GET /api/todos/{id}` - 获取单个Todo项
- `POST /api/todos` - 创建新的Todo项
- `PUT /api/todos/{id}` - 更新Todo项
- `DELETE /api/todos/{id}` - 删除Todo项
- `PATCH /api/todos/{id}/status` - 更新Todo项状态
- `GET /api/todos/status/{status}` - 按状态获取Todo
- `GET /api/todos/due-before/{dateTime}` - 获取截止日期前的Todo
- `GET /api/todos/due-after/{dateTime}` - 获取截止日期后的Todo
- `GET /api/todos/due-between/{startDate}/{endDate}` - 获取日期范围内的Todo
- `GET /api/todos/admin/all` - 管理员获取所有用户Todo

#### 标签API
- `GET /api/tags` - 获取标签列表（分页）
- `GET /api/tags/{id}` - 获取单个标签
- `POST /api/tags` - 创建新标签
- `PUT /api/tags/{id}` - 更新标签
- `DELETE /api/tags/{id}` - 删除标签
- `GET /api/tags/batch` - 批量获取标签

#### 活动日志API
- `GET /api/activities` - 获取当前用户活动记录
- `GET /api/activities/todo/{todoId}` - 获取特定Todo的活动记录

#### 管理员API
- `POST /api/users/make-admin/{username}` - 设置用户为管理员（临时）
- `GET /api/users/admin/all` - 获取所有用户列表
- `GET /api/users/admin/{id}` - 根据ID获取用户
- `PATCH /api/users/admin/{id}/role` - 更新用户角色
- `DELETE /api/users/admin/{id}` - 删除用户

## 设计原则

### SOLID原则
- **单一职责原则(S)**: 每个类和方法只负责一个功能
- **开放-封闭原则(O)**: 类对扩展开放，对修改封闭
- **里氏替换原则(L)**: 子类可以替换父类
- **接口隔离原则(I)**: 客户端不应该依赖它不需要的接口
- **依赖倒置原则(D)**: 高层模块不应该依赖低层模块，两者都应该依赖抽象

### Test-Driven Development (TDD)
- 先编写测试用例
- 再实现功能代码
- 最后重构优化

### 代码质量
- 使用Lombok减少样板代码
- 使用MapStruct进行对象映射
- 完整的异常处理
- 适当的日志记录
- 遵循RESTful API设计规范

## 数据模型

### User
- id: Long
- username: String
- email: String
- password: String
- role: Enum (ADMIN, USER)

### Todo
- id: Long
- name: String
- description: String
- dueDate: LocalDateTime
- priority: Enum (LOW, MEDIUM, HIGH)
- status: Enum (PENDING, IN_PROGRESS, COMPLETED)
- user: User
- tags: List<Tag>
- createdAt: LocalDateTime
- updatedAt: LocalDateTime

### Tag
- id: Long
- name: String

### Activity
- id: Long
- action: Enum (CREATE, UPDATE, DELETE, COMPLETE, SHARE)
- timestamp: LocalDateTime
- user: User
- todo: Todo

## 安全特性

- **JWT认证**: 使用JSON Web Tokens进行无状态认证
- **密码加密**: 使用BCrypt加密存储密码
- **权限控制**: 基于角色的访问控制
- **API保护**: 除认证和文档外，所有API都需要认证

## 扩展功能

- [ ] WebSockets实现实时通知
- [ ] 批量操作API
- [ ] 导入/导出功能
- [ ] 数据统计和分析
- [ ] 多语言支持

## 贡献

欢迎提交Issue和Pull Request！

## 许可证

MIT License

---

## English

A complete and scalable Todo List API built with Spring Boot and MySQL, following SOLID principles and Test-Driven Development (TDD) practices.

## Tech Stack

- **Backend Framework**: Spring Boot 3.2.0
- **Database**: MySQL 8.0
- **Security**: Spring Security with JWT
- **API Documentation**: Swagger/OpenAPI 3.0
- **Build Tool**: Maven
- **Testing**: JUnit 5
- **ORM**: Hibernate
- **Mapping**: MapStruct
- **Code Simplification**: Lombok

## Runtime Environment

- **Java Version**: JDK 17 or higher (required by Spring Boot 3.2.0)
- **Maven Version**: 3.8.0 or higher
- **MySQL Version**: 8.0 or higher

## Project Structure

```
├── src/
│   ├── main/
│   │   ├── java/com/todolist/api/
│   │   │   ├── config/         # Application configuration
│   │   │   ├── controller/     # REST controllers
│   │   │   ├── dto/            # Data Transfer Objects
│   │   │   ├── model/          # Entity classes
│   │   │   ├── repository/     # Data access layer
│   │   │   ├── security/       # Security configuration
│   │   │   ├── service/        # Business logic
│   │   │   └── TodoListApiApplication.java  # Application entry point
│   │   └── resources/
│   │       └── application.properties  # Application configuration
│   └── test/                   # Test code
├── pom.xml                     # Maven dependencies
└── README.md                   # Project documentation
```

## Features

### Core Features
- **User Authentication & Authorization**: JWT token authentication, supporting user registration and login
- **Todo Management**: Complete CRUD operations with advanced filtering and pagination
- **Priority Management**: Support for Low, Medium, High priority settings
- **Status Management**: Support for Pending, In Progress, Completed statuses
- **Tag Functionality**: Complete tag CRUD management and batch queries
- **Activity Logs**: Record user operations and Todo change history
- **Admin Features**: User management, role permissions control, full data access

### API Endpoints
- **Authentication**: `/api/auth/register`, `/api/auth/login`
- **Todo**: `/api/todos` (Complete CRUD operations + advanced filtering)
- **Tags**: `/api/tags` (Tag CRUD management + batch queries)
- **Activity Logs**: `/api/activities` (User activity records)
- **User Management**: `/api/users/admin/*` (Admin only)

## Installation and Startup Steps

### 1. Install Java

Ensure you have JDK 17 or higher installed. You can download it from the [Oracle official website](https://www.oracle.com/java/technologies/downloads/) or [OpenJDK](https://adoptium.net/).

Verify Java installation:
```bash
java -version
```

### 2. Install Maven

Ensure you have Maven 3.8.0 or higher installed. You can download it from the [Maven official website](https://maven.apache.org/download.cgi).

Verify Maven installation:
```bash
mvn -version
```

### 3. Install MySQL

Ensure you have MySQL 8.0 or higher installed. You can download it from the [MySQL official website](https://dev.mysql.com/downloads/mysql/).

### 4. Create Database

Create a database named `todolist` using MySQL command line or management tool:

```sql
CREATE DATABASE todolist CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 5. Configure Database Connection

Configure MySQL connection information in the `application.properties` file:

```properties
# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/todolist?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=root
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
```

### 6. Build and Start Application

Build and start the application using Maven:

```bash
cd todolist-api
mvn spring-boot:run
```

The application will run on `http://localhost:8080`.

## API Documentation

After starting the application, you can access the API documentation through Swagger UI:

```
http://localhost:8080/swagger-ui.html
```

### API Endpoints Overview

#### Authentication API
- `POST /api/auth/register` - Register a new user
- `POST /api/auth/login` - User login

#### Todo API
- `GET /api/todos` - Get current user's Todo list (paginated)
- `GET /api/todos/{id}` - Get a single Todo item
- `POST /api/todos` - Create a new Todo item
- `PUT /api/todos/{id}` - Update a Todo item
- `DELETE /api/todos/{id}` - Delete a Todo item
- `PATCH /api/todos/{id}/status` - Update Todo item status
- `GET /api/todos/status/{status}` - Get Todos by status
- `GET /api/todos/due-before/{dateTime}` - Get Todos before due date
- `GET /api/todos/due-after/{dateTime}` - Get Todos after due date
- `GET /api/todos/due-between/{startDate}/{endDate}` - Get Todos in date range
- `GET /api/todos/admin/all` - Admin get all users' Todos

#### Tag API
- `GET /api/tags` - Get tag list (paginated)
- `GET /api/tags/{id}` - Get single tag
- `POST /api/tags` - Create a new tag
- `PUT /api/tags/{id}` - Update a tag
- `DELETE /api/tags/{id}` - Delete a tag
- `GET /api/tags/batch` - Batch get tags

#### Activity Log API
- `GET /api/activities` - Get current user's activity records
- `GET /api/activities/todo/{todoId}` - Get activity records for specific Todo

#### Admin API
- `POST /api/users/make-admin/{username}` - Set user as admin (temporary)
- `GET /api/users/admin/all` - Get all users list
- `GET /api/users/admin/{id}` - Get user by ID
- `PATCH /api/users/admin/{id}/role` - Update user role
- `DELETE /api/users/admin/{id}` - Delete a user

## Design Principles

### SOLID Principles
- **Single Responsibility Principle (S)**: Each class and method is responsible for only one function
- **Open-Closed Principle (O)**: Classes are open for extension but closed for modification
- **Liskov Substitution Principle (L)**: Subclasses can replace their parent classes
- **Interface Segregation Principle (I)**: Clients should not depend on interfaces they don't use
- **Dependency Inversion Principle (D)**: High-level modules should not depend on low-level modules, both should depend on abstractions

### Test-Driven Development (TDD)
- Write test cases first
- Then implement functional code
- Finally refactor and optimize

### Code Quality
- Use Lombok to reduce boilerplate code
- Use MapStruct for object mapping
- Complete exception handling
- Appropriate logging
- Follow RESTful API design specifications

## Data Models

### User
- id: Long
- username: String
- email: String
- password: String
- role: Enum (ADMIN, USER)

### Todo
- id: Long
- name: String
- description: String
- dueDate: LocalDateTime
- priority: Enum (LOW, MEDIUM, HIGH)
- status: Enum (PENDING, IN_PROGRESS, COMPLETED)
- user: User
- tags: List<Tag>
- createdAt: LocalDateTime
- updatedAt: LocalDateTime

### Tag
- id: Long
- name: String

### Activity
- id: Long
- action: Enum (CREATE, UPDATE, DELETE, COMPLETE, SHARE)
- timestamp: LocalDateTime
- user: User
- todo: Todo

## Security Features

- **JWT Authentication**: Stateless authentication using JSON Web Tokens
- **Password Encryption**: Store passwords using BCrypt encryption
- **Permission Control**: Role-based access control
- **API Protection**: All APIs require authentication except authentication and documentation endpoints

## Extension Features

- [ ] Real-time notifications using WebSockets
- [ ] Batch operation API
- [ ] Import/export functionality
- [ ] Data statistics and analysis
- [ ] Multi-language support

## Contributing

Welcome to submit Issues and Pull Requests!

## License

MIT License
