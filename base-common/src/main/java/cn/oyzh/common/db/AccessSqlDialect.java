package cn.oyzh.common.db;

/**
 * Microsoft Access SQL方言（UCanAccess）
 *
 * @author oyzh
 * @since 2026-12-18
 */
public class AccessSqlDialect extends AbstractSqlDialect {

    /**
     * 构造Access SQL方言实例
     */
    public AccessSqlDialect() {
        super(SqlDatabase.ACCESS, SqlLexicalProfile.ACCESS);
    }
}
