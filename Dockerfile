# =============================================================
# game-team-platform · Tomcat 9（Java EE 8 / javax）+ JDK 11
# 构建：docker build -t game-team-platform .
# 说明：本机未安装 Docker，未做运行时验证（见 DEPLOY.md 第 9 节）
# =============================================================
FROM tomcat:9-jdk11-temurin

# 移除官方镜像默认应用，避免干扰
RUN rm -rf /usr/local/tomcat/webapps/*

# WAR 以项目名部署，上下文路径 /game-team-platform
COPY target/game-team-platform.war /usr/local/tomcat/webapps/game-team-platform.war

EXPOSE 8080

CMD ["catalina.sh", "run"]
