package cn.oyzh.common.db;

/**
 * OceanBase SQL方言
 * <p>
 * OceanBase 的 MySQL 兼容模式在词法层面与 MySQL 一致（反引号标识符、反斜杠转义、
 * {@code #} 单行注释等），因此直接复用 MySQL 的词法配置，仅以独立的数据库类型登记，
 * 便于上层按协议区分。
 *
 * @author oyzh
 * @since 2026-12-24
 */
public class OceanBaseSqlDialect extends AbstractSqlDialect {

    /**
     * 构造OceanBase SQL方言实例
     */
    public OceanBaseSqlDialect() {
        super(SqlDatabase.OCEANBASE, SqlLexicalProfile.MYSQL);
    }
}
