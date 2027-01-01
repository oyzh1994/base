package cn.oyzh.common.db;

/**
 * Apache Phoenix SQL方言
 *
 * @author oyzh
 * @since 2027-01-01
 */
public class PhoenixSqlDialect extends AbstractSqlDialect {

    /**
     * 构造Phoenix SQL方言实例
     */
    public PhoenixSqlDialect() {
        super(SqlDatabase.PHOENIX, SqlLexicalProfile.PHOENIX);
    }
}
