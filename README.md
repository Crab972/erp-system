# 箱包制造企业 ERP 管理系统

> 团队/课程项目，前后端分离的全栈 ERP 系统。本仓库用于展示个人负责的后端开发与前后端联调部分；项目源码为小组共同产出，原始团队仓库托管于 Gitee。

面向箱包制造企业的业务流程管理系统，覆盖产品、物料、BOM、订单、客户、仓储库存、报表与系统管理，共 18 张业务表。集成 JWT 认证、Knife4j 在线接口文档与 Excel 报表导出。

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端 | Spring Boot 3.2.5、MyBatis-Plus、Spring Security、JWT、Knife4j、Hutool |
| 前端 | Vue 3、Vue Router、Axios、Element Plus、ECharts、Vite |
| 数据库 | MySQL 8.0+ |
| 构建 | Maven 3.6+、Node.js 18+ |

## 功能模块

- **基础资料**：产品、物料、BOM、客户、订单管理
- **仓储库存**：入库 / 出库单据与库存台账联动，出库校验可用库存（扣减锁定量）防止超卖
- **报表中心**：库存、订单、库存概况的 Excel 导出与 ECharts 可视化看板
- **系统管理**：用户登录认证、角色与菜单权限、统一返回与全局异常处理

## 个人负责部分

- 基于 Spring Boot 3 + MyBatis-Plus 开发产品、物料、BOM、订单、仓储等模块的 RESTful 接口，统一 `Result` / `PageResult` 返回，使用 Knife4j 生成在线接口文档
- 使用 `@Transactional` 实现出入库与库存台账联动，校验可用库存防止超卖；实现 Excel 报表导出（Hutool）
- 使用 Vue 3 + Vue Router 路由守卫 + Axios 拦截器 + Element Plus 开发登录、列表与看板页面，基于 ECharts 做报表可视化，完成前后端联调与缺陷修复

## 目录结构

```
erp-system/
├── erp-backend/          # Spring Boot 后端
│   └── src/main/java/com/erp/
│       ├── controller/   # REST 接口
│       ├── service/      # 业务逻辑与事务
│       ├── mapper/       # MyBatis-Plus 数据访问
│       └── config/       # Security、Knife4j 等配置
├── erp-frontend/         # Vue 3 前端
│   └── src/
│       ├── views/        # 页面与看板
│       ├── router/       # 路由守卫
│       └── utils/        # Axios 拦截器
└── erp_database.sql      # 建表与初始化脚本
```

## 快速启动

### 1. 初始化数据库

```sql
CREATE DATABASE IF NOT EXISTS erp_db
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_general_ci;
```

```bash
mysql -u root -p erp_db < erp_database.sql
```

### 2. 配置敏感项

`erp-backend/src/main/resources/application.yml` 中的敏感项通过环境变量注入，默认值仅用于本地开发：

| 环境变量 | 说明 | 默认值 |
|----------|------|--------|
| `DB_USERNAME` | MySQL 用户名 | `root` |
| `DB_PASSWORD` | MySQL 密码 | `root` |
| `JWT_SECRET` | JWT 签名密钥 | 演示用字符串 |

也可复制该配置为 `application-local.yml`（已被 `.gitignore` 忽略）并以 local profile 启动。

### 3. 启动

```bash
# 后端（http://localhost:8080，Knife4j 文档 /doc.html）
cd erp-backend && mvn spring-boot:run

# 前端（http://localhost:5173）
cd erp-frontend && npm install && npm run dev
```

启动顺序：MySQL → 后端 → 前端。前端开发服务器已配置 `/api` 代理指向后端 8080 端口。

## 说明

- 系统使用 JWT 认证，无预置账号，可通过注册接口创建管理员账号。
- `node_modules`、`target`、日志文件与打包 zip 均已在 `.gitignore` 中排除，克隆后需自行执行 `mvn clean package` 和 `npm install`。
