package cn.oyzh.common.db;

/**
 * DuckDB SQL方言
 *
 * @author oyzh
 * @since 2026-12-24
 */
public class DuckDbSqlDialect extends AbstractSqlDialect {

    /**
     * 构造DuckDB SQL方言实例
     */
    public DuckDbSqlDialect() {
        super(SqlDatabase.DUCKDB, SqlLexicalProfile.DUCKDB);
    }
}