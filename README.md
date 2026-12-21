# 西南大学校园论坛（Campus Forum）

《综合设计》期末作业 —— 一个前后端分离的校园论坛系统，基于 Spring Boot + Vue3 实现师生/同学之间的发帖、评论、点赞与交流。

## 功能特性

- **用户**：注册、登录（JWT 无状态认证）、个人资料编辑、修改密码。
- **帖子**：按板块浏览、关键词搜索、最新/热门排序、分页、发帖（支持上传最多 9 张配图）、编辑、删除。
- **互动**：帖子点赞（可取消）、评论、删除评论。
- **板块**：系统预设板块，管理员可增删改。
- **管理端**：用户管理（启用/禁用、角色升降、删除）、板块管理。
- **权限**：普通用户 / 管理员 两种角色，接口级与页面级双重鉴权。

## 技术栈

| 端 | 技术 |
| --- | --- |
| 后端 | Java 21、Spring Boot 3.5.4、Spring Security + JWT、Spring Data JPA（Hibernate）、MySQL |
| 前端 | Vue 3.5、Vite 7、Element Plus、Pinia、Vue Router、Axios |

## 目录结构

```
campus-forum/
├── pom.xml                  # 后端 Maven 配置
├── src/main/java/com/campus/forum/
│   ├── controller/          # 控制层
│   ├── service/             # 业务层
│   ├── repository/          # 数据访问层
│   ├── model/               # 实体
│   ├── dto/                 # 数据传输对象
│   ├── security/            # JWT + Spring Security
│   ├── config/              # 配置与初始化
│   └── exception/           # 全局异常处理
├── src/main/resources/application.yml
└── frontend/                # 前端 Vue3 项目
    └── src/{views,components,stores,router,api,utils}
```

## 运行环境

- JDK 21+（建议 Eclipse Temurin 21）
- Maven 3.9+
- MySQL 8.0+（默认本机 `root` 用户，可通过环境变量覆盖连接配置）
- Node.js 20.19+ 与 npm

## 运行步骤

### 1. 启动后端

数据库会在首次启动时自动创建（JDBC 连接串带 `createDatabaseIfNotExist=true`），并自动初始化管理员账号与默认板块。

```bash
# 在 campus-forum 目录下
mvn spring-boot:run
```

后端默认运行于 `http://localhost:8080`。可不改文件，直接用环境变量覆盖配置：

| 环境变量 | 默认值 | 说明 |
| --- | --- | --- |
| `DB_URL` | `jdbc:mysql://localhost:3306/campus_forum?...` | 数据库连接串 |
| `DB_USERNAME` | `root` | 数据库用户名 |
| `DB_PASSWORD` | `root` | 数据库密码 |
| `JWT_SECRET` | 开发用占位值 | JWT 签名密钥，部署时请替换 |
| `ADMIN_USERNAME` | `admin` | 初始化管理员用户名 |
| `ADMIN_PASSWORD` | `admin123` | 初始化管理员密码 |

### 2. 启动前端

```bash
cd frontend
npm install
npm run dev
```

浏览器访问 `http://localhost:5173`，前端开发服务器会把 `/api` 代理到后端 `8080`。

### 3. 默认账号

| 角色 | 用户名 | 密码 |
| --- | --- | --- |
| 管理员 | `admin` | `admin123` |
| 普通用户 | 自行注册 | — |

## 主要接口

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/api/auth/register` | 注册 |
| POST | `/api/auth/login` | 登录，返回 JWT |
| GET | `/api/auth/me` | 当前用户信息 |
| GET | `/api/posts` | 帖子分页列表（`categoryId`/`keyword`/`sort`） |
| GET | `/api/posts/{id}` | 帖子详情 |
| POST | `/api/posts` | 发帖（需登录） |
| POST | `/api/posts/{id}/like` | 点赞/取消（需登录） |
| GET/POST | `/api/posts/{id}/comments` | 评论列表 / 发表评论 |
| GET | `/api/categories` | 板块列表 |
| GET | `/api/admin/users` | 用户管理（管理员） |

> 统一响应结构：`{ "code": 200, "message": "ok", "data": ... }`，错误时返回对应 HTTP 状态码与错误信息。
