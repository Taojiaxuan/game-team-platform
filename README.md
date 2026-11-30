# 游戏战队与赛事报名平台

一个基于 **Java EE 8（`javax.servlet`）+ JSP/JSTL + JDBC** 的游戏战队与赛事报名管理系统，围绕 **战队（Team）/ 队员（Member）/ 赛事（Tournament）/ 报名（Registration）** 四个核心实体，提供完整的增删改查与报名审核流程。

> 本项目使用 Java EE 8（`javax.*`），运行于 **Tomcat 9**，未使用 JakartaEE（`jakarta.*`），未使用 Tomcat 10+。

## 技术栈

| 层 | 技术 |
| --- | --- |
| 容器 | Tomcat 9 · WAR 包部署 |
| Web 层 | Servlet 4.0（`javax.servlet.*`）+ `@WebServlet` |
| 视图层 | JSP + JSTL 1.2 + EL（服务端渲染） |
| 数据访问 | 原生 JDBC + `PreparedStatement`（`try-with-resources` 管理资源） |
| 数据库 | MySQL 8 |
| 其它 | Gson（JSON）· Lombok · JDK 11 · Maven |

## 功能清单

- **战队管理**：战队增删改查，列表附带队员数量，删除时级联清理队员与报名记录。
- **队员管理**：队员增删改查，可按战队筛选，队内角色（队长/副队长/队员）。
- **赛事管理**：赛事增删改查，含开始/结束时间、报名截止、每队人数、战队上限、状态（未开始/报名中/进行中/已结束）。
- **报名管理**：战队报名、审核（通过/拒绝），报名时校验业务规则。

## 目录结构

```
campus_lost_platform
├── pom.xml                              # war 打包，javax.servlet/jsp/jstl + mysql + gson
├── src/main/java/com/gameteam
│   ├── web/                             # Servlet：PageServlet（页面）+ 4 个 /api/* 接口 + BaseServlet
│   ├── service/                         # 业务逻辑（含报名校验规则）
│   ├── dao/                             # JDBC 数据访问（Team/Member/Tournament/Registration）
│   ├── entity/                          # 实体
│   ├── vo/                              # TeamVO / RegistrationVO
│   ├── util/                            # DBUtil（连接）/ JsonUtil（Gson 时间格式）
│   └── common/                          # Result 统一返回 / BusinessException
├── src/main/resources
│   ├── db.properties                    # 数据库连接配置（可用环境变量覆盖）
│   └── sql/init.sql                     # 建库建表 + 种子数据
└── src/main/webapp/WEB-INF
    ├── web.xml
    └── jsp/                             # 服务端渲染页面
        ├── common/                      # header.jsp（样式/导航/公共 JS）/ footer.jsp
        └── index / team / member / tournament / registration .jsp
```

## 快速开始

### 1. 初始化数据库

```bash
mysql -uroot -p < src/main/resources/sql/init.sql
```

脚本会创建 `game_team` 库、四张表并写入演示数据（含战队、队员、赛事与报名记录）。

### 2. 配置数据库连接

编辑 `src/main/resources/db.properties`：

```properties
db.url=jdbc:mysql://localhost:3306/game_team?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
db.user=root
db.password=
```

也可用环境变量覆盖（优先级更高）：`DB_URL` / `DB_USER` / `DB_PWD`。

### 3. 构建 WAR

```bash
mvn clean package
# 产物：target/game-team-platform.war
```

> 使用 JDK 11（`--release 11`）编译；Maven 3.8+。

### 4. 部署到 Tomcat 9

把 `target/game-team-platform.war` 复制到 Tomcat 9 的 `webapps/` 目录，启动 Tomcat：

```bash
copy target\game-team-platform.war %CATALINA_HOME%\webapps\
%CATALINA_HOME%\bin\startup.bat
```

### 5. 访问

浏览器打开 **`http://localhost:8080/game-team-platform/`**

页面路由：`/game-team-platform/team`、`/game-team-platform/member`、`/game-team-platform/tournament`、`/game-team-platform/registration`。
列表/详情由 JSP + JSTL 服务端渲染；新增/编辑/删除/报名/审核通过 fetch 调用 `/api/**` 接口。

## 接口清单

| 模块 | 方法 | 路径 | 说明 |
| --- | --- | --- | --- |
| 战队 | GET | `/api/team/list` | 战队列表（含人数） |
| 战队 | GET | `/api/team/{id}` | 战队详情 |
| 战队 | POST | `/api/team` | 新建战队 |
| 战队 | PUT | `/api/team` | 更新战队 |
| 战队 | DELETE | `/api/team/{id}` | 删除战队（级联） |
| 队员 | GET | `/api/member/list?teamId=` | 队员列表（可按战队筛选） |
| 队员 | GET | `/api/member/{id}` | 队员详情 |
| 队员 | POST | `/api/member` | 新增队员 |
| 队员 | PUT | `/api/member` | 更新队员 |
| 队员 | DELETE | `/api/member/{id}` | 删除队员 |
| 赛事 | GET | `/api/tournament/list?status=` | 赛事列表（可按状态筛选） |
| 赛事 | GET | `/api/tournament/{id}` | 赛事详情 |
| 赛事 | POST | `/api/tournament` | 新建赛事 |
| 赛事 | PUT | `/api/tournament` | 更新赛事 |
| 赛事 | DELETE | `/api/tournament/{id}` | 删除赛事（级联） |
| 报名 | GET | `/api/registration/list` | 报名列表（含赛事/战队信息） |
| 报名 | POST | `/api/registration/register?tournamentId=&teamId=` | 战队报名 |
| 报名 | PUT | `/api/registration/review/{id}?status=` | 审核（1 通过 / 2 拒绝） |
| 报名 | DELETE | `/api/registration/{id}` | 删除报名记录 |

所有接口统一返回 `{ code, message, data }` 结构，`code=200` 表示成功；业务校验失败返回 `code=400` 及中文提示。

## 报名业务规则

战队报名某赛事时，会依次校验：

1. 赛事存在，且状态为「报名中」（`status=1`）；
2. 未过报名截止时间；
3. 战队存在；
4. 战队队员人数满足赛事「每队人数要求」；
5. 已报名（未拒绝）的战队数量未达「报名上限」；
6. 同一战队不能重复报名同一赛事。

任一规则不满足，接口会返回明确的错误提示（如「队员人数不足，该赛事要求每队至少 5 人，当前 3 人」）。
