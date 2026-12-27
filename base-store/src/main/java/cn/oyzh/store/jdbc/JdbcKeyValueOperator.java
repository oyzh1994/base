package cn.oyzh.store.jdbc;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.util.CostUtil;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * jdbc键值操作器
 *
 * @author oyzh
 * @since 2024-12-21
 */
public abstract class JdbcKeyValueOperator extends JdbcOperator {

    /**
     * 构造jdbc键值操作器
     *
     * @param tableDefinition 表定义
     */
    public JdbcKeyValueOperator(TableDefinition tableDefinition) {
        super(tableDefinition);
    }

    /**
     * 清空并覆盖写入全部键值数据
     *
     * @param record 记录
     * @return 更新结果
     * @throws Exception 异常
     */
    public boolean update(Map<String, Object> record) throws Exception {
        String tableName = this.tableName();
        JdbcConn connection = JdbcManager.takeoff();
        try {
            connection.setAutoCommit(false);
            Statement clearStatement = connection.createStatement();
            clearStatement.executeUpdate("DELETE FROM " + JdbcUtil.wrap(tableName));
            clearStatement.close();
            StringBuilder sql = new StringBuilder("INSERT INTO ");
            sql.append(JdbcUtil.wrap(tableName))
                    .append("(")
                    .append(JdbcUtil.wrap("KEY"))
                    .append(", ")
                    .append(JdbcUtil.wrap("VALUE"))
                    .append(") VALUES(?, ?)");
            PreparedStatement statement = connection.prepareStatement(sql.toString());
            for (Map.Entry<String, Object> entry : record.entrySet()) {
                JulLog.debug("{}={}", entry.getKey(), entry.getValue());
                JdbcHelper.setParams(statement, entry.getKey(), entry.getValue());
                statement.addBatch();
            }
            statement.executeBatch();
            statement.close();
//            for (Map.Entry<String, Object> entry : record.entrySet()) {
//                StringBuilder sql = new StringBuilder("INSERT INTO ");
//                sql.append(JdbcUtil.wrap(tableName)).append("(`KEY`, `VALUE`) VALUES( ?, ?)");
//                PreparedStatement statement = connection.prepareStatement(sql.toString());
//                JulLog.debug("{}={}", entry.getKey(), entry.getValue());
//                JdbcHelper.setParams(statement, entry.getKey(), entry.getValue());
//                statement.executeUpdate();
//                statement.close();
//            }
            connection.commit();
            return true;
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
            connection.rollback();
        } finally {
            connection.setAutoCommit(true);
            JdbcManager.giveback(connection);
        }
        return false;
    }

    /**
     * 查询数据
     *
     * @return 结果
     * @throws SQLException 异常
     */
    public Map<String, Object> select() throws SQLException {
        JdbcConn connection = JdbcManager.takeoff();
        if (connection == null) {
            JulLog.warn("connection is null");
            return Collections.emptyMap();
        }
        String tableName = this.tableName();
        StringBuilder sql = new StringBuilder("SELECT * FROM ");
        sql.append(JdbcUtil.wrap(tableName));
        try {
            JdbcResultSet resultSet = JdbcHelper.executeQuery(connection, sql.toString());
            Map<String, Object> record = new HashMap<>();
            while (resultSet.next()) {
                String key = (String) resultSet.getObject("KEY");
                Object value = resultSet.getObject("VALUE");
                record.put(key, value);
            }
            resultSet.close();
            return record;
        } finally {
            JdbcManager.giveback(connection);
        }
    }

    /**
     * 清除数据
     *
     * @return 结果
     * @throws SQLException 异常
     */
    public boolean clear() throws SQLException {
        String tableName = this.tableName();
        JdbcConn connection = JdbcManager.takeoff();
        try {
            return JdbcHelper.executeUpdate(connection, "DELETE FROM " + JdbcUtil.wrap(tableName)) > 0;
        } finally {
            JdbcManager.giveback(connection);
        }
    }
}
