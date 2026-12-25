package cn.oyzh.common.db;

/**
 * PolarDB-X（MySQL 协议兼容）SQL方言
 *
 * @author oyzh
 * @since 2026-12-24
 */
public class PolardbSqlDialect extends AbstractSqlDialect {

    /**
     * 构造PolarDB-X SQL方言实例
     */
    public PolardbSqlDialect() {
        super(SqlDatabase.POLARDB, SqlLexicalProfile.MYSQL);
    }
}