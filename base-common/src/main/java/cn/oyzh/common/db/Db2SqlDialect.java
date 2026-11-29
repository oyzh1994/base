package cn.oyzh.common.db;

/**
 * IBM Db2 SQL方言
 *
 * @author oyzh
 * @since 2026-11-29
 */
public class Db2SqlDialect extends AbstractSqlDialect {

    /**
     * 构造IBM Db2 SQL方言实例
     */
    public Db2SqlDialect() {
        super(SqlDatabase.DB2, SqlLexicalProfile.DB2);
    }
}
