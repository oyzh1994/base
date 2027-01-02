package cn.oyzh.common.db;

/**
 * Presto SQL方言
 *
 * @author oyzh
 * @since 2027-01-02
 */
public class PrestoSqlDialect extends AbstractSqlDialect {

    /**
     * 构造Presto SQL方言实例
     */
    public PrestoSqlDialect() {
        super(SqlDatabase.PRESTO, SqlLexicalProfile.PRESTO);
    }
}
