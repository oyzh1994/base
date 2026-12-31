package cn.oyzh.common.db;

/**
 * HSQLDB SQL方言
 *
 * @author oyzh
 * @since 2026-12-31
 */
public class HsqldbSqlDialect extends AbstractSqlDialect {

    /**
     * 构造HSQLDB SQL方言实例
     */
    public HsqldbSqlDialect() {
        super(SqlDatabase.HSQLDB, SqlLexicalProfile.HSQLDB);
    }
}
