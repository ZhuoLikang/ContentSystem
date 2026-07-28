# 知识库管理系统

一个功能完整的知识库管理系统，包含 PC 端和移动端。

## 项目结构

```
├── backend/           # Spring Boot 后端
│   ├── src/
│   │   └── main/
│   │       ├── java/com/knowledge/
│   │       │   ├── common/       # 通用类
│   │       │   ├── controller/    # 控制器
│   │       │   ├── entity/        # 实体类
│   │       │   ├── mapper/       # Mapper接口
│   │       │   └── service/      # 服务层
│   │       └── resources/
│   │           └── application.yml
│   ├── sql/
│   │   └── init.sql             # 数据库初始化脚本
│   └── pom.xml
│
├── frontend/         # Vue3 PC 端
│   └── src/
│       ├── api/      # API 接口
│       ├── router/   # 路由配置
│       ├── stores/   # Pinia 状态管理
│       ├── views/    # 页面组件
│       └── ...
│
├── mobile/           # 移动端 (Vue3)
│   └── src/
│       └── ...
│
└── README.md
```

## 快速开始

### 1. 数据库初始化

```bash
# 登录 MySQL
mysql -u root -p

# 执行初始化脚本
source sql/init.sql
```

### 2. 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端地址: `http://localhost:8080`

### 3. 启动 PC 端

```bash
cd frontend
npm install
npm run dev
```

PC 端地址: `http://localhost:5173`

### 4. 启动移动端

```bash
cd mobile
npm install
npm run dev
```

移动端地址: `http://localhost:3000`

## 默认账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin123 |

## 功能模块

### 用户系统
- [x] 注册登录
- [x] JWT 认证
- [x] 个人信息管理
- [x] 密码修改

### 内容管理
- [x] 专栏管理（层次化）
- [x] 创建内容（文章+视频）
- [x] 编辑/删除/移动内容
- [x] 点赞/收藏/浏览历史

### 权限系统
- [x] 权限申请
- [x] 权限审批（管理员）
- [x] 内容审核（管理员）

### 消息中心
- [x] 审核结果通知
- [x] 权限消息
- [x] 标记已读

### 移动端
- [x] 知识库浏览
- [x] 内容展示（文档+视频）
- [x] 搜索功能

## 技术栈

### 后端
- Spring Boot 3.2
- MyBatis Plus 3.5
- JWT
- MySQL
- Redis

### 前端
- Vue 3
- Element Plus
- Pinia
- Vue Router
- Axios

### 移动端
- Vue 3
- Element Plus
- Vite

## API 文档

启动后端后访问: `http://localhost:8080/doc.html`

## License

MIT
