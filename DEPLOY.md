# game-team-platform 部署手册

> 项目：游戏战队与赛事报名平台（核心实体：战队 Team、队员 Member、赛事 Tournament、报名 Registration）
> 技术栈：Java EE 8（`javax.servlet.*`）+ JSP/JSTL + JDBC + MySQL 8 + **Tomcat 9**
> 产物：`target/game-team-platform.war`（上下文路径 `/game-team-platform`）
> 纪律：**禁止 Tomcat 10+、禁止引入 jakarta.\* 包**（本项目全部依赖 `javax.*`）

---

## 1. 环境要求

| 项 | 要求 | 说明 |
|---|---|---|
| JDK | **11**（pom 编译目标 11） | JDK 8 亦可运行，但不建议低于 8 |
| 构建 | Maven 3.8+ | IDEA 自带 Maven 可用 |
| 容器 | **Tomcat 9.0.x** | Tomcat 10+ 为 jakarta 命名空间，**无法运行**，见故障排查 |
| 数据库 | **MySQL 8.0.x** | 库名 `game_team`，utf8mb4 |
| 端口 | 默认 8080 | 冲突时改 Tomcat `conf/server.xml` |

## 2. 构建

```bash
mvn clean package -DskipTests
# 产物：target/game-team-platform.war
```

## 3. 数据库初始化

```bash
mysql -uroot -p < sql/init.sql
# 脚本将创建数据库 game_team、四张业务表并写入演示数据（循环幂等：先 DROP 再 CREATE）
```

## 4. 配置：数据库密码/连接外置

配置读取优先级：**环境变量 > classpath:`db.properties` 默认值**（源码 `DBUtil`，源码中不含明文密码）。

Tomcat 下用环境变量注入（推荐，不把密码写进 war）：

```bat
rem 新建 %CATALINA_HOME%\bin\setenv.bat（Linux 为 setenv.sh），内容：
set "DB_URL=jdbc:mysql://localhost:3306/game_team?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true"
set "DB_USER=root"
set "DB_PWD=你的数据库密码"
```

配置模板见 `config/app.properties.example`。

## 5. 部署到 Tomcat 9

```bat
rem 1) 停 Tomcat（若在运行）
%CATALINA_HOME%\bin\shutdown.bat

rem 2) 复制 WAR 并清除旧解压目录（旧目录会导致新 war 不生效）
rmdir /s /q "%CATALINA_HOME%\webapps\game-team-platform"
copy /y target\game-team-platform.war "%CATALINA_HOME%\webapps\"

rem 3) 启动
%CATALINA_HOME%\bin\startup.bat
```

访问：

| 地址 | 说明 |
|---|---|
| http://localhost:8080/game-team-platform/ | 首页（未登录会跳转登录页） |
| http://localhost:8080/game-team-platform/health | **健康检查**（JSON：应用+数据库状态） |
| 演示账号 | `admin` / `123456` |

## 6. 部署后验证

```bat
deploy\check.bat
# [1/2] /health 返回 {"status":"ok","db":"ok",...} → HTTP 200
# [2/2] 首页未登录返回 302（跳转登录页），属正常；登录页 HTTP 200
```

`/health` 返回 `503` 时表示数据库不可用，`dbError` 字段给出原因；返回体中 `configSource`
为 `env` 表示环境变量覆盖生效。

## 7. 故障排查（部署高频分支）

| 现象 | 原因 | 处理 |
|---|---|---|
| 启动报 `ClassNotFoundException: jakarta.servlet.*` 或全部 404 且日志出现「未知版本字符串 [5.0/6.1]」 | **误用 Tomcat 10+ / Tomcat 11**（jakarta），本项目基于 javax | 换 **Tomcat 9.0.x** |
| 8080 端口被占用，启动失败 | 已有进程监听 8080 | `netstat -ano \| findstr :8080` 查 PID 并结束；或改 `conf/server.xml` 端口 |
| 页面 404（URL 少了 `/game-team-platform`） | WAR 未解压或上下文路径写错 | 确认 `webapps\game-team-platform.war` 存在且 Tomcat 日志出现 deployment finished；访问时带上下文路径 |
| 访问报 500 / 登录失败 / `Access denied for user` | 数据库未初始化或密码错误 | 执行 `sql/init.sql`；检查 `DB_PWD` 环境变量与 MySQL 密码一致 |
| `/health` 返回 503 且 `dbError=Could not create connection` | MySQL 未启动 / 时区/SSL 参数缺失 | 启动 MySQL 8；确认 JDBC URL 带 `serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true` |
| 日志/页面中文乱码 | 控制台编码或建库字符集不对 | 用 `chcp 65001`；确认库表为 `utf8mb4`；`init.sql` 已含 `SET NAMES utf8mb4` |
| 替换新 war 后行为没变 | 旧解压目录仍存在 | 删除 `webapps\game-team-platform\` 目录后重启 |
| 修改了 env 但应用仍连旧库 | setenv.bat 未生效或未重启 | 检查 setenv.bat 位于 Tomcat `bin` 下，重启 Tomcat |

## 8. 升级与回滚

1. 停 Tomcat；2. 备份旧 war（`game-team-platform-war-YYYYMMDD.bak`）与数据库（`mysqldump game_team > backup.sql`）；
3. 替换新 war 并启动；4. 按第 6 节验证；5. 回滚 = 换回旧 war（若表结构有变，同时恢复 SQL 备份）。

## 9. Docker 工件（可选，本机未实测）

仓库提供 `Dockerfile` 与 `docker-compose.yml`（MySQL 8 + Tomcat 9 一键编排，含 `mysqladmin ping`
健康检查与应用 `depends_on: service_healthy`）。说明：编写者本机未安装 Docker Desktop，**未做运行时验证**，
仅作为部署工件提供；语法遵循 Compose 规范。

```bash
docker compose up -d     # 需自行验证
docker compose down
```

## 10. 工件清单

| 工件 | 路径 |
|---|---|
| 部署手册 | `/DEPLOY.md` |
| 数据库初始化脚本 | `/sql/init.sql`（war 内同步位于 `src/main/resources/sql/init.sql`） |
| 配置模板 | `/config/app.properties.example` |
| 部署后验证脚本 | `/deploy/check.bat` |
| Dockerfile | `/Dockerfile` |
| Compose 编排 | `/docker-compose.yml` |
| WAR 产物 | `/target/game-team-platform.war` |
| 健康检查端点 | 源码 `/src/main/java/com/gameteam/web/HealthServlet.java`（`@WebServlet("/health")`） |
