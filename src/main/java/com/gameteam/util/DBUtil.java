package com.gameteam.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * JDBC 连接工具。
 * 优先读取环境变量 DB_URL / DB_USER / DB_PWD，其次读取 classpath:db.properties。
 */
public final class DBUtil {

    private static final String URL;
    private static final String USER;
    private static final String PWD;

    static {
        Properties props = new Properties();
        try (InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (Exception ignore) {
            // 读取失败时使用下面的默认值
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("未找到 MySQL 驱动：" + e.getMessage());
        }

        URL = env("DB_URL", props.getProperty("db.url",
                "jdbc:mysql://localhost:3306/game_team?useUnicode=true&characterEncoding=utf8"
                        + "&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true"));
        USER = env("DB_USER", props.getProperty("db.user", "root"));
        PWD = env("DB_PWD", props.getProperty("db.password", ""));
    }

    private DBUtil() {
    }

    private static String env(String key, String def) {
        String v = System.getenv(key);
        return (v == null || v.isEmpty()) ? def : v;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PWD);
    }
}
