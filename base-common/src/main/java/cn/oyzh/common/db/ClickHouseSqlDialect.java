package cn.oyzh.common.db;

/**
 * ClickHouse SQL方言
 *
 * @author oyzh
 * @since 2026-12-28
 */
public class ClickHouseSqlDialect extends AbstractSqlDialect {

    /**
     * 构造ClickHouse SQL方言实例
     */
    public ClickHouseSqlDialect() {
        super(SqlDatabase.CLICKHOUSE, SqlLexicalProfile.CLICKHOUSE);
    }
}