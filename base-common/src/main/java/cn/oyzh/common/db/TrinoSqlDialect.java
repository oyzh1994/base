package cn.oyzh.common.db;

/**
 * Trino SQL方言
 *
 * @author oyzh
 * @since 2027-01-02
 */
public class TrinoSqlDialect extends AbstractSqlDialect {

    /**
     * 构造Trino SQL方言实例
     */
    public TrinoSqlDialect() {
        super(SqlDatabase.TRINO, SqlLexicalProfile.TRINO);
    }
}
