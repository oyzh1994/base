package cn.oyzh.common.db;

/**
 * CockroachDB SQL方言
 *
 * @author oyzh
 * @since 2027-01-01
 */
public class CockroachDbSqlDialect extends AbstractSqlDialect {

    /**
     * 构造CockroachDB SQL方言实例
     */
    public CockroachDbSqlDialect() {
        super(SqlDatabase.COCKROACHDB, SqlLexicalProfile.COCKROACHDB);
    }
}
