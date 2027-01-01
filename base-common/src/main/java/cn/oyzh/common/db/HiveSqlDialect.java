package cn.oyzh.common.db;

/**
 * Hive SQL方言
 *
 * @author oyzh
 * @since 2027-01-01
 */
public class HiveSqlDialect extends AbstractSqlDialect {

    /**
     * 构造Hive SQL方言实例
     */
    public HiveSqlDialect() {
        super(SqlDatabase.HIVE, SqlLexicalProfile.HIVE);
    }
}
