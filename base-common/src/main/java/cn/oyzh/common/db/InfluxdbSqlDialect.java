package cn.oyzh.common.db;

/**
 * InfluxQL方言
 *
 * @author oyzh
 * @since 2027-01-02
 */
public class InfluxdbSqlDialect extends AbstractSqlDialect {

    /**
     * 构造InfluxQL方言实例
     */
    public InfluxdbSqlDialect() {
        super(SqlDatabase.INFLUXDB, SqlLexicalProfile.INFLUXDB);
    }
}
