package cn.oyzh.common.db;

/**
 * CrateDB SQL方言
 *
 * @author oyzh
 * @since 2026-12-31
 */
public class CrateDbSqlDialect extends AbstractSqlDialect {

    /**
     * 构造CrateDB SQL方言实例
     */
    public CrateDbSqlDialect() {
        super(SqlDatabase.CRATEDB, SqlLexicalProfile.CRATEDB);
    }
}
