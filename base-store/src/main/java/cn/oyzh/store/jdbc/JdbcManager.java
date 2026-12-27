package cn.oyzh.store.jdbc;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.util.CollectionUtil;
import cn.oyzh.common.util.IOUtil;
import cn.oyzh.common.util.StringUtil;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * jdbc管理器
 *
 * @author oyzh
 * @since 2024-10-18
 */
public class JdbcManager {

    /**
     * 方言
     */
    public static JdbcDialect dialect;

    /**
     * 连接列表
     */
    private static final List<JdbcConn> CONNECTIONS = new CopyOnWriteArrayList<>();

    static {
        try {
            String dialect = JdbcConst.dbDialect();
            if (StringUtil.isEmpty(dialect)) {
                JdbcManager.dialect = JdbcDialect.SQLITE;
            } else {
                JdbcManager.dialect = JdbcDialect.valueOf(dialect.trim().toUpperCase(Locale.ROOT));
            }
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
            JdbcManager.dialect = JdbcDialect.SQLITE;
        }
    }

    /**
     * 是否H2方言
     *
     * @return 结果
     */
    public static boolean isH2Dialect() {
        return JdbcDialect.H2 == dialect;
    }

    /**
     * 是否SQLite方言
     *
     * @return 结果
     */
    public static boolean isSqliteDialect() {
        return JdbcDialect.SQLITE == dialect;
    }

    /**
     * 获取连接
     *
     * @return Connection
     * @throws SQLException 异常
     */
    public static JdbcConn takeoff() throws SQLException {
        for (JdbcConn connection : CONNECTIONS) {
            if (connection.isUsable() && connection.takeoff() != null) {
                return connection;
            }
        }
        String dbFile = JdbcConst.dbFile();
        if (StringUtil.isBlank(dbFile)) {
//            dbFile = System.getProperty("user.dir") + File.separator + "temp_db";
            return null;
        }
        Connection connection;
        String url;
        if (dialect == JdbcDialect.H2) {
            url = "jdbc:h2:file:" + dbFile;
            String cacheSize = JdbcConst.dbCacheSize();
            if (cacheSize != null) {
                url += ";CACHE_SIZE=" + cacheSize;
            }
            String cacheType = System.getProperty(JdbcConst.DB_CACHE_TYPE);
            if (cacheType != null) {
                url += ";CACHE_TYPE=" + cacheType;
            }
            String pageSize = JdbcConst.dbPageSize();
            if (pageSize != null) {
                url += ";PAGE_SIZE=" + pageSize;
            }
            // 延迟关闭
            url += ";DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE";
        } else {
            url = "jdbc:sqlite:" + dbFile;
            String cacheSize = JdbcConst.dbCacheSize();
            if (StringUtil.isNotBlank(cacheSize)) {
                url += (dbFile.contains("?") ? "&" : "?") + "cache_size=" + cacheSize;
            }
        }
        //ReflectUtil.setFieldValue("MIN_GROW", (int)32 * 1024, WriteBuffer.class);
        connection = DriverManager.getConnection(url);
        JdbcConn jdbcConn = new JdbcConn(connection);
        CONNECTIONS.add(jdbcConn);
        jdbcConn.takeoff();
        return jdbcConn;
    }

    /**
     * 归还连接
     *
     * @param connection 连接
     */
    public static void giveback(Connection connection) {
        if (connection != null) {
            List<JdbcConn> invalid = null;
            for (JdbcConn sqlConnection : CONNECTIONS) {
                if (sqlConnection.isInvalid()) {
                    if (invalid == null) {
                        invalid = new ArrayList<>();
                    }
                    invalid.add(sqlConnection);
                }
                if (sqlConnection.getConnection() == connection) {
                    sqlConnection.giveback();
                    break;
                }
            }
            if (CollectionUtil.isNotEmpty(invalid)) {
                CONNECTIONS.removeAll(invalid);
            }
        }
    }

    /**
     * 归还连接
     *
     * @param connection 连接
     */
    public static void giveback(JdbcConn connection) {
        if (connection != null) {
            connection.giveback();
            List<JdbcConn> invalid = null;
            for (JdbcConn sqlConnection : CONNECTIONS) {
                if (sqlConnection.isInvalid()) {
                    if (invalid == null) {
                        invalid = new ArrayList<>();
                    }
                    invalid.add(sqlConnection);
                }
            }
            if (CollectionUtil.isNotEmpty(invalid)) {
                CONNECTIONS.removeAll(invalid);
            }
        }
    }

    /**
     * 销毁
     */
    public static void destroy() {
        try {
            if (JdbcManager.dialect == JdbcDialect.H2 && !CONNECTIONS.isEmpty()) {
                JdbcConn connection = CONNECTIONS.getFirst();
                Statement statement = connection.createStatement();
                try (statement) {
                    statement.execute("SHUTDOWN");
                }
            }
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
        } finally {
            for (JdbcConn jdbcConn : CONNECTIONS) {
                IOUtil.close(jdbcConn);
            }
            CONNECTIONS.clear();
        }
    }
}
