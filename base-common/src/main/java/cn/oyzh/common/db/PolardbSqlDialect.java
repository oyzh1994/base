package cn.oyzh.common.db;

/**
 * PolarDB（MySQL版）SQL方言
 *
 * @author oyzh
 * @since 2026-12-24
 */
public class PolardbSqlDialect extends AbstractSqlDialect {

    /**
     * 构造PolarDB SQL方言实例
     */
    public PolardbSqlDialect() {
        super(SqlDatabase.POLARDB, SqlLexicalProfile.MYSQL);
    }
}