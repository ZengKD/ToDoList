
# 待办事项系统 (Todo System)

一个基于 Spring Boot 3.x + Vue 3 的前后端分离待办事项管理系统，支持 AI 智能日报/周报生成功能。

## 🌟 功能特性

### 核心功能
- ✅ **用户管理**：登录、注册、用户信息管理
- ✅ **待办事项管理**：增删改查、分页查询、批量删除
- ✅ **字典管理**：分类、重要程度、状态等字典配置
- ✅ **AI智能报表**：基于豆包大模型自动生成日报、周报、月报
- ✅ **数据统计**：任务完成率、分类分布、重要程度分析

### 技术特性
- 🔒 JWT 基于令牌的身份认证
- 📊 MyBatis-Plus 高效数据访问
- 🎨 Element Plus 现代化UI组件
- 📱 响应式布局设计
- 🐳 Docker 容器化部署支持

## 🛠️ 技术栈

### 后端技术
| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 3.1.10 | 后端框架 |
| MyBatis-Plus | 3.5.7 | ORM框架 |
| MySQL | 8.0+ | 数据库 |
| JWT (JJWT) | 0.11.5 | 身份认证 |
| Fastjson2 | 2.0.43 | JSON处理 |
| Java | 21 | 编程语言 |

### 前端技术
| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 3.4+ | 前端框架 |
| Vite | 5.0+ | 构建工具 |
| Element Plus | 2.5+ | UI组件库 |
| Vue Router | 4.2+ | 路由管理 |
| Pinia | 2.1+ | 状态管理 |
| Axios | 1.6+ | HTTP客户端 |

### AI服务
- 豆包大模型 API（通过环境变量配置）

## 📁 项目结构

```
todo-system/
├── backend/                          # 后端项目
│   ├── src/main/java/com/todo/system/
│   │   ├── controller/               # REST API 控制器
│   │   │   ├── UserController.java   # 用户管理接口
│   │   │   ├── TodoController.java   # 待办事项接口
│   │   │   ├── DictController.java   # 字典管理接口
│   │   │   └── ReportController.java # AI报表接口
│   │   ├── service/                  # 业务逻辑层
│   │   ├── mapper/                   # 数据访问层
│   │   ├── entity/                   # 数据库实体
│   │   ├── dto/                      # 请求数据传输对象
│   │   ├── vo/                       # 响应数据传输对象
│   │   ├── config/                   # 配置类
│   │   │   ├── AiConfig.java         # AI配置
│   │   │   └── RestTemplateConfig.java
│   │   ├── interceptor/              # 拦截器
│   │   └── common/                   # 公共组件
│   ├── src/main/resources/
│   │   └── application.yml           # 应用配置
│   ├── Dockerfile                    # Docker镜像构建文件
│   └── pom.xml                       # Maven依赖管理
├── frontend/                         # 前端项目
│   ├── src/
│   │   ├── views/                    # 页面组件
│   │   │   ├── Login.vue             # 登录页面
│   │   │   ├── Register.vue          # 注册页面
│   │   │   ├── TodoList.vue          # 待办事项列表
│   │   │   ├── DictManage.vue        # 字典管理
│   │   │   ├── ReportView.vue        # AI报表页面
│   │   │   └── Layout.vue            # 布局组件
│   │   ├── api/                      # API接口封装
│   │   ├── router/                   # 路由配置
│   │   ├── stores/                   # Pinia状态管理
│   │   └── utils/                    # 工具函数
│   ├── vite.config.js                # Vite配置
│   └── package.json                  # npm依赖管理
└── 数据库/                           # 数据库脚本
    └── todo_system.sql               # 建表脚本和初始数据
```

## 🚀 快速开始

### 环境要求

- JDK 21+
- Node.js 18+
- MySQL 8.0+
- Maven 3.9+

### 本地开发

#### 1. 数据库配置

创建数据库并执行初始化脚本：

```sql
CREATE DATABASE todo_system CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE todo_system;
SOURCE 数据库/todo_system.sql;
```

#### 2. 后端启动

```bash
# 进入后端目录
cd backend

# 修改数据库配置 (src/main/resources/application.yml)
# 修改数据库用户名和密码

# 编译运行
mvn spring-boot:run
```

后端服务将在 `http://localhost:8081` 启动。

#### 3. 前端启动

```bash
# 进入前端目录
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端页面将在 `http://localhost:5173` 启动。

### AI报表配置

在 `application.yml` 中配置豆包AI服务：

```yaml
ai:
  provider: doubao
  api-key: ${DOUBAO_API_KEY:your-api-key}
  base-url: https://ark.cn-beijing.volces.com/api/v3/chat/completions
  model: your-model-id
```

或通过环境变量设置：

```bash
export DOUBAO_API_KEY=your-api-key
```

### 默认测试账号

| 用户名 | 密码 |
|--------|------|
| zhangsan | 123456 |
| lisi | 123456 |

## 🐳 Docker 部署

### 前置准备

```bash
# 安装 Docker
yum install docker -y
systemctl enable docker
systemctl start docker

# 创建自定义网络
docker network create spring-net

# 创建目录结构
mkdir -p /data/nginx/conf.d
mkdir -p /data/todo-frond
mkdir -p /data/springboot
mkdir -p /data/mysql/data
```

### 步骤一：部署 MySQL

```bash
docker run -d \
--name mysql8 \
--network spring-net \
-p 3306:3306 \
-v /data/mysql/data:/var/lib/mysql \
-e MYSQL_ROOT_PASSWORD=your-password \
-e MYSQL_DATABASE=todo_system \
--restart always \
mysql:8.0
```

### 步骤二：部署后端服务

```bash
# 本地打包
cd backend
mvn clean package -DskipTests

# 上传 jar 包到服务器 /data/springboot

# 构建镜像
cd /data/springboot
docker build --no-cache -t todo-system .

# 启动容器
docker run -d \
--name spring-app \
--network spring-net \
-p 8081:8081 \
-e DOUBAO_API_KEY=your-api-key \
--restart always \
todo-system
```

### 步骤三：部署前端服务

```bash
# 本地打包
cd frontend
npm run build

# 上传 dist 文件夹到服务器 /data/todo-frond

# 配置 Nginx
cat > /data/nginx/conf.d/todo.conf << EOF
server {
    listen 8086;
    server_name _;
    root /data/todo-frond;
    index index.html;

    location / {
        try_files \$uri \$uri/ /index.html;
    }

    location /api/ {
        proxy_pass http://spring-app:8081;
        proxy_set_header Host \$host;
        proxy_set_header X-Real-IP \$remote_addr;
        proxy_set_header X-Forwarded-For \$proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto \$scheme;
    }
}
EOF

# 启动 Nginx
docker run -d \
--name nginx-web \
--network spring-net \
-p 8086:8086 \
-v /data/nginx/conf.d:/etc/nginx/conf.d \
-v /data/todo-frond:/data/todo-frond \
--restart always \
nginx:stable
```

### 访问服务

- 前端页面：`http://服务器IP:8086`
- 后端API：`http://服务器IP:8081/api`

## 📡 API 接口文档

### 基础路径

- 后端服务：`http://localhost:8081/api`

### 接口列表

| 模块 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 用户 | POST | `/user/login` | 用户登录 |
| 用户 | POST | `/user/register` | 用户注册 |
| 用户 | GET | `/user/info` | 获取用户信息 |
| 待办 | GET | `/todo/list` | 待办事项列表 |
| 待办 | POST | `/todo/add` | 添加待办事项 |
| 待办 | PUT | `/todo/update` | 更新待办事项 |
| 待办 | DELETE | `/todo/delete/{id}` | 删除待办事项 |
| 待办 | DELETE | `/todo/batch-delete` | 批量删除 |
| 字典 | GET | `/dict/list` | 字典列表 |
| 字典 | POST | `/dict/add` | 添加字典 |
| 字典 | PUT | `/dict/update` | 更新字典 |
| 字典 | DELETE | `/dict/delete/{id}` | 删除字典 |
| 报表 | POST | `/report/generate` | 生成AI报告 |

### 报表生成接口示例

```bash
# 生成日报
curl -X POST http://localhost:8081/api/report/generate \
  -H "Authorization: Bearer your-token" \
  -H "Content-Type: application/json" \
  -d '{"type":"daily"}'

# 生成周报
curl -X POST http://localhost:8081/api/report/generate \
  -H "Authorization: Bearer your-token" \
  -H "Content-Type: application/json" \
  -d '{"type":"weekly"}'
```

## 🔧 配置说明

### application.yml 关键配置

```yaml
server:
  port: 8081

spring:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/todo_system?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: root
    password: your-password

ai:
  provider: doubao
  api-key: ${DOUBAO_API_KEY:}
  base-url: https://ark.cn-beijing.volces.com/api/v3/chat/completions
  model: your-model-id
```

## 📊 数据库设计

### 用户表 (`用户`)

| 字段 | 类型 | 说明 |
|------|------|------|
| 用户ID | INT | 主键，自增 |
| 用户名称 | VARCHAR(50) | 用户名 |
| 登录名 | VARCHAR(50) | 登录账号 |
| 密码 | VARCHAR(255) | 密码 |
| 创建时间 | DATETIME | 创建时间 |

### 字典表 (`字典`)

| 字段 | 类型 | 说明 |
|------|------|------|
| 字典ID | INT | 主键，自增 |
| 字典类型 | VARCHAR(50) | 类型标识 |
| 字典键 | VARCHAR(50) | 键名 |
| 字典值 | VARCHAR(100) | 显示值 |
| 排序号 | INT | 排序 |

### 待办事项表 (`事项内容`)

| 字段 | 类型 | 说明 |
|------|------|------|
| 事项ID | INT | 主键，自增 |
| 用户ID | INT | 关联用户 |
| 事项内容 | VARCHAR(500) | 待办内容 |
| 分类ID | INT | 关联字典分类 |
| 重要程度ID | INT | 关联字典重要程度 |
| 状态ID | INT | 关联字典状态 |
| 备注 | VARCHAR(500) | 备注 |
| 创建时间 | DATETIME | 创建时间 |

## 🐛 常见问题

### Q1: 后端启动报错 UnsupportedClassVersionError

**原因**：JDK版本不兼容

**解决**：使用 JDK 21 编译和运行

### Q2: 前端访问接口 404

**原因**：后端服务未启动或端口配置错误

**解决**：检查后端是否正常运行，确认端口为 8081

### Q3: AI报表生成失败

**原因**：API Key 未配置或模型ID错误

**解决**：在 `application.yml` 中正确配置 `ai.api-key` 和 `ai.model`

### Q4: 容器间无法通信

**原因**：容器未加入同一自定义网络

**解决**：启动容器时添加 `--network spring-net` 参数

### Q5: Nginx 反向代理 502

**原因**：后端容器未启动或网络不通

**解决**：检查后端容器状态，确保在同一网络下

## 📄 许可证

MIT License

## 🤝 贡献

欢迎提交 Issue 和 Pull Request！
