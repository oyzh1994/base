package cn.oyzh.common.db;

/**
 * Firebird SQL方言
 *
 * @author oyzh
 * @since 2026-12-29
 */
public class FirebirdSqlDialect extends AbstractSqlDialect {

    /**
     * 构造Firebird SQL方言实例
     */
    public FirebirdSqlDialect() {
        super(SqlDatabase.FIREBIRD, SqlLexicalProfile.FIREBIRD);
    }
}