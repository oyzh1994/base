package cn.oyzh.common.db;

/**
 * TDengine SQL方言
 *
 * @author oyzh
 * @since 2026-12-31
 */
public class TdengineSqlDialect extends AbstractSqlDialect {

    /**
     * 构造TDengine SQL方言实例
     */
    public TdengineSqlDialect() {
        super(SqlDatabase.TDENGINE, SqlLexicalProfile.TDENGINE);
    }
}
