package cn.oyzh.common.test;

import org.junit.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.Assert.assertEquals;

/**
 * 测试通过 JDBC 连接 H2 与 SQLite 数据库进行建表、写入与查询。
 *
 * @author oyzh
 * @since 2024-10-18
 */
public class H2Test {

    /**
     * 使用临时目录中的 H2 文件验证建表与写入。
     *
     * @throws Exception 异常
     */
    @Test
    public void test1() throws Exception {
        Path dir = Files.createTempDirectory("base-common-h2-");
        Path file = dir.resolve("test_h2");
        try (Connection connection = DriverManager.getConnection("jdbc:h2:" + file);
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE users (id INTEGER PRIMARY KEY, name TEXT, email TEXT)");
            statement.executeUpdate("INSERT INTO users (id, name, email) VALUES (1, 'alice', 'alice@example.com')");
            try (ResultSet rs = statement.executeQuery("SELECT email FROM users WHERE id = 1")) {
                assertEquals(true, rs.next());
                assertEquals("alice@example.com", rs.getString(1));
            }
        }
    }

    /**
     * 使用临时目录中的 SQLite 文件验证建表与查询。
     *
     * @throws Exception 异常
     */
    @Test
    public void test2() throws Exception {
        Path dir = Files.createTempDirectory("base-common-sqlite-");
        Path file = dir.resolve("test.db");
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + file);
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE users (id INTEGER PRIMARY KEY, name TEXT, email TEXT)");
            statement.executeUpdate("INSERT INTO users (id, name, email) VALUES (1, 'alice', 'alice@example.com')");
            try (ResultSet rs = statement.executeQuery("SELECT email FROM users WHERE id = 1")) {
                assertEquals(true, rs.next());
                assertEquals("alice@example.com", rs.getString(1));
            }
        }
    }
}
