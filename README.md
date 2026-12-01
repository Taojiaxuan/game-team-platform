# 游戏战队与赛事报名平台

一个基于 **Java EE 8（`javax.servlet`）+ JSP/JSTL + JDBC** 的游戏战队与赛事报名管理系统，围绕 **战队（Team）/ 队员（Member）/ 赛事（Tournament）/ 报名（Registration）** 四个核心实体，提供登录鉴权、完整增删改查与含业务规则的报名审核流程。

> 本项目使用 Java EE 8（`javax.*`），运行于 **Tomcat 9**，**未使用** JakartaEE（`jakarta.*`），**未使用** Tomcat 10+。

![首页](docs/screens/home.png)

## 技术栈

| 层 | 技术 |
| --- | --- |
| 容器 | Tomcat 9 · WAR 包部署 |
| Web 层 | Servlet 4.0（`javax.servlet.*`）+ `@WebServlet` + Filter 登录鉴权 |
| 视图层 | JSP + JSTL 1.2 + EL（服务端渲染） |
| 数据访问 | 原生 JDBC + `PreparedStatement`（`try-with-resources` 管理资源） |
| 数据库 | MySQL 8（utf8mb4） |
| 其它 | Gson（JSON）· Lombok · JDK 11 · Maven |

## 功能清单

- **登录与会话**：Filter 统一拦截（白名单放行登录页/静态资源/健康检查），未登录自动跳转登录页。
- **战队管理**：战队增删改查，列表附带队员数量，删除时级联清理队员与报名记录。
- **队员管理**：队员增删改查，可按战队筛选，队内角色（队长/副队长/队员）。
- **赛事管理**：赛事增删改查，含开始/结束时间、报名截止、每队人数、战队上限、状态（未开始/报名中/进行中/已结束）。
- **报名管理**：战队报名、审核（通过/拒绝），报名时校验完整业务规则（见下）。
- **健康检查**：`GET /health` 返回应用与数据库连通状态（JSON）。

### 报名业务规则（`RegistrationService`，均带中文提示）

1. 赛事必须存在且处于「报名中」状态；
2. 未过报名截止时间；
3. 战队队员人数满足赛事要求（不足时拒绝：`队员人数不足，该赛事要求每队至少 N 人，当前 M 人`）；
4. 已报名（未拒绝）战队数量未达上限（`报名战队数量已达上限`）；
5. 同一战队不能重复报名同一赛事（`该战队已报名此赛事，请勿重复报名`）。

![业务规则生效](docs/screens/business-rule.png)

## 快速开始

```bash
# 1. 环境：JDK 11+ / Tomcat 9.0.x / MySQL 8
# 2. 初始化数据库（建库 + 建表 + 种子数据）
mysql -uroot -p < sql/init.sql

# 3. 构建
mvn clean package -DskipTests        # 产物 target/game-team-platform.war

# 4. 部署到 Tomcat 9
#    复制 war 到 %CATALINA_HOME%\webapps\ 后启动 Tomcat
#    更完整的步骤（含环境变量注入、故障排查）见 DEPLOY.md

# 5. 访问
#    http://localhost:8080/game-team-platform   演示账号：admin / 123456
#    http://localhost:8080/game-team-platform/health   健康检查

# 6. 部署后验证脚本
deploy\check.bat
```

## 截图

| 登录 | 战队管理 |
| --- | --- |
| ![登录](docs/screens/login.png) | ![战队](docs/screens/team.png) |

| 赛事管理 | 报名管理 |
| --- | --- |
| ![赛事](docs/screens/tournament.png) | ![报名](docs/screens/registration.png) |

## 部署

- 完整部署手册（环境要求、构建、数据库初始化、环境变量注入、**8 类故障排查**）：[DEPLOY.md](DEPLOY.md)
- 配置模板：`config/app.properties.example`（环境变量 `DB_URL` / `DB_USER` / `DB_PWD` 优先）
- 可选 Docker 工件：`Dockerfile` + `docker-compose.yml`（编写环境未安装 Docker，**未实测**，仅供可选交付）

## 配对部署验证

> **本项目已由搭档「唐宇」在 Windows 11 + JDK 11 + Tomcat 9 + MySQL 8 环境中独立部署成功。**
> 其按 [DEPLOY.md](DEPLOY.md) 完成数据库初始化、WAR 构建与 Tomcat 部署，并通过浏览器使用 `admin` 账号登录，进入「战队管理」页面完成业务浏览。

搭档部署证据截图（其本机浏览器访问记录）：

![搭档部署验证](docs/screens/partner-deploy.png)

## 目录结构

```
campus_lost_platform
├── DEPLOY.md                            # 部署手册（含故障排查）
├── Dockerfile                           # 可选容器工件（未实测）
├── docker-compose.yml                   # MySQL8 + Tomcat9 一键编排（未实测）
├── config/app.properties.example        # 配置模板（环境变量优先）
├── deploy/check.bat                     # 部署后验证脚本
├── sql/init.sql                         # 数据库初始化脚本
├── docs/screens/                        # README 与报告使用的截图
├── pom.xml                              # war 打包，javax.servlet/jsp/jstl + mysql + gson
└── src/main
    ├── java/com/gameteam
    │   ├── web/                         # Servlet（页面路由 + REST 接口 + 登录/退出/健康检查/鉴权过滤器）
    │   ├── service/                     # 业务逻辑（含报名校验规则）
    │   ├── dao/                         # JDBC 数据访问（Team/Member/Tournament/Registration）
    │   ├── entity/ · vo/ · util/ · common/
    ├── resources
    │   ├── db.properties                # 连接默认值（可被环境变量覆盖）
    │   └── sql/init.sql                 # 建库建表 + 种子数据（war 内同步副本）
    └── webapp
        ├── login.jsp                    # 登录页
        └── WEB-INF/jsp/                 # 首页/战队/队员/赛事/报名页面（JSTL 渲染）
```
