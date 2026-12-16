package com.shulv.common;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseBootstrap {

    private DatabaseBootstrap() {
    }

    public static void ensureDatabase() {
        loadDriver();
        String username = envOrDefault("DB_USERNAME", "root");
        String password = envOrEmpty("DB_PASSWORD");
        try (Connection connection = DriverManager.getConnection(serverUrl(), username, password);
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE DATABASE IF NOT EXISTS defecation_management "
                    + "DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
            statement.executeUpdate("ALTER DATABASE defecation_management "
                    + "CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
        } catch (SQLException ex) {
            throw new IllegalStateException("无法连接 MySQL（" + ex.getMessage()
                    + "）。请设置环境变量 DB_USERNAME 和 DB_PASSWORD，默认用户是 root。", ex);
        }
    }

    private static String serverUrl() {
        return "jdbc:mysql://" + envOrDefault("DB_HOST", "127.0.0.1") + ":" + envOrDefault("DB_PORT", "3306")
                + "/mysql?useUnicode=true&characterEncoding=UTF-8&useSSL=false"
                + "&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true";
    }

    private static void loadDriver() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            throw new IllegalStateException("缺少 MySQL 驱动", ex);
        }
    }

    private static String envOrDefault(String key, String fallback) {
        String value = System.getenv(key);
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        return value.trim();
    }

    private static String envOrEmpty(String key) {
        String value = System.getenv(key);
        if (value == null) {
            return "";
        }
        return value;
    }
}
