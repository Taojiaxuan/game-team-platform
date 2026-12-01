package com.gameteam.web;

import com.gameteam.util.DBUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 部署后健康检查端点：GET /health
 * 返回 JSON：应用状态 + 数据库连通性 + 配置来源（环境变量 / db.properties）。
 * 数据库不可用时返回 HTTP 503，便于部署验证脚本与监控接入。
 */
@WebServlet("/health")
public class HealthServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");

        boolean dbOk = false;
        String dbError = "";
        try (Connection conn = DBUtil.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT 1")) {
            dbOk = rs.next();
        } catch (Exception e) {
            dbError = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
        }

        String envUrl = System.getenv("DB_URL");
        String source = (envUrl != null && !envUrl.isEmpty()) ? "env" : "db.properties";

        resp.setStatus(dbOk ? HttpServletResponse.SC_OK : HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        PrintWriter out = resp.getWriter();
        out.print("{\"status\":\"" + (dbOk ? "ok" : "degraded") + "\""
                + ",\"app\":\"game-team-platform\""
                + ",\"db\":\"" + (dbOk ? "ok" : "error") + "\""
                + (dbOk ? "" : ",\"dbError\":" + jsonEscape(dbError))
                + ",\"configSource\":\"" + source + "\""
                + ",\"time\":\"" + OffsetDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME) + "\"}");
    }

    private static String jsonEscape(String s) {
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }
}
