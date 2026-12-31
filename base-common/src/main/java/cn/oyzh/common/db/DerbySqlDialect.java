package cn.oyzh.common.db;

/**
 * Apache Derby SQL方言
 *
 * @author oyzh
 * @since 2026-12-31
 */
public class DerbySqlDialect extends AbstractSqlDialect {

    /**
     * 构造Apache Derby SQL方言实例
     */
    public DerbySqlDialect() {
        super(SqlDatabase.DERBY, SqlLexicalProfile.DERBY);
    }
}
