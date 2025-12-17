# Todo List API 测试指南

## 语言 / Language
- [中文 (Chinese)](#中文)
- [English](#english)

---

## 中文

## 准备工作

1. **确保应用正在运行**
   ```bash
   mvn spring-boot:run
   ```

2. **访问Swagger UI**
   - 打开浏览器，访问：`http://localhost:8080/swagger-ui.html`
   - 您将看到完整的API文档和测试界面

## 测试步骤和用例

### 1. 用户认证功能测试

#### 1.1 注册新用户
- **端点**: `POST /api/auth/register`
- **请求体**:
  ```json
  {
    "username": "bruce1234",
    "email": "test@example.com",
    "password": "bruce1234pass"
  }
  ```
- **预期结果**: 注册成功，返回用户信息
- **状态码**: 201 Created

#### 1.2 用户登录
- **端点**: `POST /api/auth/login`
- **请求体**:
  ```json
  {
    "username": "bruce1234",
    "password": "bruce1234pass"
  }
  ```
- **预期结果**: 登录成功，返回JWT令牌
- **状态码**: 200 OK
- **关键操作**: 复制返回的`token`值，用于后续API调用的认证

### 2. Todo管理功能测试

**注意**: 所有Todo相关的API都需要在请求头中添加JWT令牌:
```
Authorization: Bearer <your-jwt-token>
```

#### 2.1 创建新Todo
- **端点**: `POST /api/todos`
- **请求体**:
  ```json
  {
    "name": "完成项目文档",
    "description": "编写API文档和用户指南",
    "dueDate": "2025-12-31T23:59:59",
    "priority": "HIGH",
    "status": "PENDING",
    "tags": ["文档", "重要"]
  }
  ```
- **预期结果**: Todo创建成功，返回完整的Todo信息
- **状态码**: 201 Created

#### 2.2 获取Todo列表
- **端点**: `GET /api/todos`
- **可选参数**:
  - `page`: 页码（默认为0）
  - `size`: 每页大小（默认为10）
  - `sort`: 排序字段和方向（如"createdAt,desc"）
- **预期结果**: 返回当前用户的所有Todo列表（分页）
- **状态码**: 200 OK

#### 2.2a 按状态获取Todo列表
- **端点**: `GET /api/todos/status/{status}`
- **路径参数**: `status` - Todo状态（PENDING, IN_PROGRESS, COMPLETED）
- **可选参数**: 分页参数（page, size, sort）
- **预期结果**: 返回指定状态的Todo列表
- **状态码**: 200 OK

#### 2.2b 按截止日期范围获取Todo列表
- **端点1**: `GET /api/todos/due-before/{dateTime}`
- **端点2**: `GET /api/todos/due-after/{dateTime}`
- **端点3**: `GET /api/todos/due-between/{startDate}/{endDate}`
- **路径参数**: 日期时间（格式：ISO 8601，如2024-12-25T10:00:00）
- **可选参数**: 分页参数（page, size, sort）
- **预期结果**: 返回符合日期条件的Todo列表
- **状态码**: 200 OK

#### 2.3 获取单个Todo
- **端点**: `GET /api/todos/{id}`
- **路径参数**: `id` - Todo的ID（例如: 1）
- **预期结果**: 返回指定ID的Todo详细信息
- **状态码**: 200 OK

#### 2.4 更新Todo
- **端点**: `PUT /api/todos/{id}`
- **路径参数**: `id` - Todo的ID
- **请求体**:
  ```json
  {
    "name": "完成项目文档",
    "description": "编写API文档和用户指南，包括测试用例",
    "dueDate": "2025-12-25T23:59:59",
    "priority": "MEDIUM",
    "status": "IN_PROGRESS",
    "tags": ["文档", "更新"]
  }
  ```
- **预期结果**: Todo更新成功，返回更新后的Todo信息
- **状态码**: 200 OK

#### 2.5 更新Todo状态
- **端点**: `PATCH /api/todos/{id}/status`
- **路径参数**: `id` - Todo的ID
- **请求体**:
  ```json
  "COMPLETED"
  ```
- **说明**: 允许值为 `PENDING`, `IN_PROGRESS`, `COMPLETED`
- **预期结果**: Todo状态更新成功，返回更新后的Todo信息
- **状态码**: 200 OK

#### 2.6 删除Todo
- **端点**: `DELETE /api/todos/{id}`
- **路径参数**: `id` - Todo的ID
- **预期结果**: Todo删除成功
- **状态码**: 204 No Content

### 3. 标签管理功能测试

#### 3.1 创建新标签
- **端点**: `POST /api/tags`
- **请求体**:
  ```json
  {
    "name": "工作"
  }
  ```
- **预期结果**: 标签创建成功，返回标签信息
- **状态码**: 201 Created

#### 3.2 获取所有标签（分页）
- **端点**: `GET /api/tags`
- **可选参数**:
  - `page`: 页码（默认为0）
  - `size`: 每页大小（默认为10）
  - `sort`: 排序字段和方向
- **预期结果**: 返回所有标签列表（分页）
- **状态码**: 200 OK

#### 3.3 获取单个标签
- **端点**: `GET /api/tags/{id}`
- **路径参数**: `id` - 标签的ID
- **预期结果**: 返回指定标签信息
- **状态码**: 200 OK

#### 3.4 更新标签
- **端点**: `PUT /api/tags/{id}`
- **路径参数**: `id` - 标签的ID
- **请求体**:
  ```json
  {
    "name": "更新后的标签名"
  }
  ```
- **预期结果**: 标签更新成功，返回更新后的标签信息
- **状态码**: 200 OK

#### 3.5 删除标签
- **端点**: `DELETE /api/tags/{id}`
- **路径参数**: `id` - 标签的ID
- **预期结果**: 标签删除成功
- **状态码**: 204 No Content

#### 3.6 批量获取标签
- **端点**: `GET /api/tags/batch?names=工作&names=个人`
- **查询参数**: `names` - 标签名称列表（可重复）
- **预期结果**: 返回指定名称的标签列表
- **状态码**: 200 OK

### 4. 活动记录功能测试

#### 4.1 获取用户活动记录
- **端点**: `GET /api/activities`
- **认证要求**: 需要JWT令牌
- **预期结果**: 返回当前用户的所有活动记录
- **状态码**: 200 OK

#### 4.2 获取Todo活动记录
- **端点**: `GET /api/activities/todo/{todoId}`
- **路径参数**: `todoId` - Todo的ID
- **认证要求**: 需要JWT令牌
- **预期结果**: 返回指定Todo的所有活动记录
- **状态码**: 200 OK

### 5. 管理员功能测试

#### 5.1 设置用户为管理员（临时接口）
- **端点**: `POST /api/users/make-admin/{username}`
- **路径参数**: `username` - 用户名
- **预期结果**: 用户角色更新为管理员
- **状态码**: 200 OK

#### 5.2 获取所有用户（管理员）
- **端点**: `GET /api/users/admin/all`
- **认证要求**: 需要管理员JWT令牌
- **可选参数**: 分页参数（page, size, sort）
- **预期结果**: 返回所有用户列表（分页）
- **状态码**: 200 OK

#### 5.3 根据ID获取用户（管理员）
- **端点**: `GET /api/users/admin/{id}`
- **路径参数**: `id` - 用户ID
- **认证要求**: 需要管理员JWT令牌
- **预期结果**: 返回指定用户信息
- **状态码**: 200 OK

#### 5.4 更新用户角色（管理员）
- **端点**: `PATCH /api/users/admin/{id}/role`
- **路径参数**: `id` - 用户ID
- **请求体**: `"USER"` 或 `"ADMIN"`
- **认证要求**: 需要管理员JWT令牌
- **预期结果**: 用户角色更新成功
- **状态码**: 200 OK

#### 5.5 删除用户（管理员）
- **端点**: `DELETE /api/users/admin/{id}`
- **路径参数**: `id` - 用户ID
- **认证要求**: 需要管理员JWT令牌
- **预期结果**: 用户及其所有相关数据被删除
- **状态码**: 204 No Content

#### 5.6 获取所有用户Todos（管理员）
- **端点**: `GET /api/todos/admin/all`
- **认证要求**: 需要管理员JWT令牌
- **可选参数**: 分页参数（page, size, sort）
- **预期结果**: 返回所有用户的Todos
- **状态码**: 200 OK

### 6. 权限控制测试

#### 6.1 测试普通用户权限
- 使用普通用户账号登录
- 尝试访问其他用户的Todo: `GET /api/todos/{other-user-todo-id}`
- **预期结果**: 访问被拒绝，返回403 Forbidden

#### 6.2 测试管理员权限
- 注册或使用管理员账号登录
- 尝试访问其他用户的Todo: `GET /api/todos/{other-user-todo-id}`
- **预期结果**: 访问成功，返回Todo信息

## 使用Swagger UI进行测试的步骤

1. **登录获取JWT令牌**
   - 调用`/api/auth/login`端点
   - 复制返回的`token`值

2. **设置认证**
   - 在Swagger UI页面顶部，点击"Authorize"按钮
   - 在输入框中输入: `Bearer <your-jwt-token>`
   - 点击"Authorize"完成认证设置

3. **测试API端点**
   - 展开要测试的API端点
   - 点击"Try it out"
   - 填写请求参数
   - 点击"Execute"
   - 查看响应结果

## 测试验证清单

✅ 用户可以成功注册和登录
✅ 用户可以创建、读取、更新和删除自己的Todo
✅ 用户可以管理标签（创建、查询、更新、删除、批量查询）
✅ Todo可以按状态、截止日期范围筛选
✅ Todo支持分页查询
✅ 系统记录用户和Todo的活动日志
✅ 管理员可以管理用户（查询、更新角色、删除）
✅ 管理员可以访问所有用户的Todos
✅ 普通用户只能访问自己的Todo
✅ API文档可以正常访问

## 常见问题排查

1. **401 Unauthorized**: 检查JWT令牌是否有效或已过期
2. **403 Forbidden**: 检查用户权限是否足够
3. **404 Not Found**: 检查请求的资源ID是否存在
4. **500 Internal Server Error**: 查看应用日志以获取详细错误信息

---

## English

## Preparation

1. **Ensure the application is running**
   ```bash
   mvn spring-boot:run
   ```

2. **Access Swagger UI**
   - Open your browser and visit: `http://localhost:8080/swagger-ui.html`
   - You will see the complete API documentation and testing interface

## Test Steps and Use Cases

### 1. User Authentication Tests

#### 1.1 Register a New User
- **Endpoint**: `POST /api/auth/register`
- **Request Body**:
  ```json
  {
    "username": "testuser",
    "email": "test@example.com",
    "password": "password123"
  }
  ```
- **Expected Result**: Registration successful, returns user information
- **Status Code**: 201 Created

#### 1.2 User Login
- **Endpoint**: `POST /api/auth/login`
- **Request Body**:
  ```json
  {
    "username": "testuser",
    "password": "password123"
  }
  ```
- **Expected Result**: Login successful, returns JWT token
- **Status Code**: 200 OK
- **Key Action**: Copy the returned `token` value for authentication in subsequent API calls

### 2. Todo Management Tests

**Note**: All Todo-related APIs require a JWT token in the request header:
```
Authorization: Bearer <your-jwt-token>
```

#### 2.1 Create a New Todo
- **Endpoint**: `POST /api/todos`
- **Request Body**:
  ```json
  {
    "name": "Complete project documentation",
    "description": "Write API documentation and user guide",
    "dueDate": "2025-12-31T23:59:59",
    "priority": "HIGH",
    "status": "PENDING",
    "tags": ["Documentation", "Important"]
  }
  ```
- **Expected Result**: Todo created successfully, returns complete Todo information
- **Status Code**: 201 Created

#### 2.2 Get Todo List
- **Endpoint**: `GET /api/todos`
- **Optional Parameters**:
  - `page`: Page number (default is 0)
  - `size`: Page size (default is 10)
  - `sort`: Sort field and direction (e.g., "createdAt,desc")
- **Expected Result**: Returns all Todo items of the current user (paginated)
- **Status Code**: 200 OK

#### 2.2a Get Todo List by Status
- **Endpoint**: `GET /api/todos/status/{status}`
- **Path Parameter**: `status` - Todo status (PENDING, IN_PROGRESS, COMPLETED)
- **Optional Parameters**: Pagination parameters (page, size, sort)
- **Expected Result**: Returns Todo items with specified status
- **Status Code**: 200 OK

#### 2.2b Get Todo List by Due Date Range
- **Endpoint1**: `GET /api/todos/due-before/{dateTime}`
- **Endpoint2**: `GET /api/todos/due-after/{dateTime}`
- **Endpoint3**: `GET /api/todos/due-between/{startDate}/{endDate}`
- **Path Parameters**: Date time in ISO 8601 format (e.g., 2024-12-25T10:00:00)
- **Optional Parameters**: Pagination parameters (page, size, sort)
- **Expected Result**: Returns Todo items matching date criteria
- **Status Code**: 200 OK

#### 2.3 Get Single Todo
- **Endpoint**: `GET /api/todos/{id}`
- **Path Parameter**: `id` - Todo ID (e.g., 1)
- **Expected Result**: Returns detailed information of the specified Todo
- **Status Code**: 200 OK

#### 2.4 Update Todo
- **Endpoint**: `PUT /api/todos/{id}`
- **Path Parameter**: `id` - Todo ID
- **Request Body**:
  ```json
  {
    "name": "Complete project documentation",
    "description": "Write API documentation and user guide, including test cases",
    "dueDate": "2025-12-25T23:59:59",
    "priority": "MEDIUM",
    "status": "IN_PROGRESS",
    "tags": ["Documentation", "Updated"]
  }
  ```
- **Expected Result**: Todo updated successfully, returns updated Todo information
- **Status Code**: 200 OK

#### 2.5 Update Todo Status
- **Endpoint**: `PATCH /api/todos/{id}/status`
- **Path Parameter**: `id` - Todo ID
- **Request Body**:
  ```json
  "COMPLETED"
  ```
- **Note**: Allowed values are `NOT_STARTED`, `IN_PROGRESS`, `COMPLETED`
- **Expected Result**: Todo status updated successfully, returns updated Todo information
- **Status Code**: 200 OK

#### 2.6 Delete Todo
- **Endpoint**: `DELETE /api/todos/{id}`
- **Path Parameter**: `id` - Todo ID
- **Expected Result**: Todo deleted successfully
- **Status Code**: 204 No Content

### 3. Tag Management Tests

#### 3.1 Create a New Tag
- **Endpoint**: `POST /api/tags`
- **Request Body**:
  ```json
  {
    "name": "Work"
  }
  ```
- **Expected Result**: Tag created successfully, returns tag information
- **Status Code**: 201 Created

#### 3.2 Get All Tags (Paginated)
- **Endpoint**: `GET /api/tags`
- **Optional Parameters**:
  - `page`: Page number (default is 0)
  - `size`: Page size (default is 10)
  - `sort`: Sort field and direction
- **Expected Result**: Returns all tags (paginated)
- **Status Code**: 200 OK

#### 3.3 Get Single Tag
- **Endpoint**: `GET /api/tags/{id}`
- **Path Parameter**: `id` - Tag ID
- **Expected Result**: Returns specified tag information
- **Status Code**: 200 OK

#### 3.4 Update Tag
- **Endpoint**: `PUT /api/tags/{id}`
- **Path Parameter**: `id` - Tag ID
- **Request Body**:
  ```json
  {
    "name": "Updated Tag Name"
  }
  ```
- **Expected Result**: Tag updated successfully, returns updated tag information
- **Status Code**: 200 OK

#### 3.5 Delete Tag
- **Endpoint**: `DELETE /api/tags/{id}`
- **Path Parameter**: `id` - Tag ID
- **Expected Result**: Tag deleted successfully
- **Status Code**: 204 No Content

#### 3.6 Batch Get Tags
- **Endpoint**: `GET /api/tags/batch?names=Work&names=Personal`
- **Query Parameters**: `names` - List of tag names (can be repeated)
- **Expected Result**: Returns list of tags with specified names
- **Status Code**: 200 OK

### 4. Activity Log Tests

#### 4.1 Get User Activities
- **Endpoint**: `GET /api/activities`
- **Authentication Required**: JWT token needed
- **Expected Result**: Returns all activity records for current user
- **Status Code**: 200 OK

#### 4.2 Get Todo Activities
- **Endpoint**: `GET /api/activities/todo/{todoId}`
- **Path Parameter**: `todoId` - Todo ID
- **Authentication Required**: JWT token needed
- **Expected Result**: Returns all activity records for specified Todo
- **Status Code**: 200 OK

### 5. Admin Function Tests

#### 5.1 Make User Admin (Temporary)
- **Endpoint**: `POST /api/users/make-admin/{username}`
- **Path Parameter**: `username` - Username
- **Expected Result**: User role updated to admin
- **Status Code**: 200 OK

#### 5.2 Get All Users (Admin)
- **Endpoint**: `GET /api/users/admin/all`
- **Authentication Required**: Admin JWT token needed
- **Optional Parameters**: Pagination parameters (page, size, sort)
- **Expected Result**: Returns list of all users (paginated)
- **Status Code**: 200 OK

#### 5.3 Get User by ID (Admin)
- **Endpoint**: `GET /api/users/admin/{id}`
- **Path Parameter**: `id` - User ID
- **Authentication Required**: Admin JWT token needed
- **Expected Result**: Returns specified user information
- **Status Code**: 200 OK

#### 5.4 Update User Role (Admin)
- **Endpoint**: `PATCH /api/users/admin/{id}/role`
- **Path Parameter**: `id` - User ID
- **Request Body**: `"USER"` or `"ADMIN"`
- **Authentication Required**: Admin JWT token needed
- **Expected Result**: User role updated successfully
- **Status Code**: 200 OK

#### 5.5 Delete User (Admin)
- **Endpoint**: `DELETE /api/users/admin/{id}`
- **Path Parameter**: `id` - User ID
- **Authentication Required**: Admin JWT token needed
- **Expected Result**: User and all related data deleted
- **Status Code**: 204 No Content

#### 5.6 Get All User Todos (Admin)
- **Endpoint**: `GET /api/todos/admin/all`
- **Authentication Required**: Admin JWT token needed
- **Optional Parameters**: Pagination parameters (page, size, sort)
- **Expected Result**: Returns all users' Todos
- **Status Code**: 200 OK

### 6. Permission Control Tests

#### 6.1 Test Regular User Permission
- Login with a regular user account
- Try to access another user's Todo: `GET /api/todos/{other-user-todo-id}`
- **Expected Result**: Access denied, returns 403 Forbidden

#### 6.2 Test Admin User Permission
- Register or login with an admin account
- Try to access another user's Todo: `GET /api/todos/{other-user-todo-id}`
- **Expected Result**: Access successful, returns Todo information

## Steps to Test Using Swagger UI

1. **Login to Get JWT Token**
   - Call the `/api/auth/login` endpoint
   - Copy the returned `token` value

2. **Set Authentication**
   - At the top of the Swagger UI page, click the "Authorize" button
   - Enter in the input box: `Bearer <your-jwt-token>`
   - Click "Authorize" to complete authentication setup

3. **Test API Endpoints**
   - Expand the API endpoint you want to test
   - Click "Try it out"
   - Fill in the request parameters
   - Click "Execute"
   - View the response results

## Test Verification Checklist

✅ Users can successfully register and login
✅ Users can create, read, update, and delete their own Todo items
✅ Users can manage tags (create, read, update, delete, batch query)
✅ Todo items can be filtered by status and due date range
✅ Todo items support pagination
✅ System logs user and Todo activity records
✅ Admin can manage users (query, update role, delete)
✅ Admin users can access all users' Todo items
✅ Regular users can only access their own Todo items
✅ API documentation is accessible

## Common Troubleshooting

1. **401 Unauthorized**: Check if the JWT token is valid or expired
2. **403 Forbidden**: Check if the user has sufficient permissions
3. **404 Not Found**: Check if the requested resource ID exists
4. **500 Internal Server Error**: Check the application logs for detailed error information
