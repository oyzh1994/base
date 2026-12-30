package cn.oyzh.common.db;

/**
 * InterSystems IRIS SQL方言
 *
 * @author oyzh
 * @since 2026-12-30
 */
public class IrisSqlDialect extends AbstractSqlDialect {

    /**
     * 构造InterSystems IRIS SQL方言实例
     */
    public IrisSqlDialect() {
        super(SqlDatabase.IRIS, SqlLexicalProfile.IRIS);
    }
}
