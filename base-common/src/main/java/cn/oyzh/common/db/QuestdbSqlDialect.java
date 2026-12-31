package cn.oyzh.common.db;

/**
 * QuestDB SQL方言
 *
 * @author oyzh
 * @since 2026-12-31
 */
public class QuestdbSqlDialect extends AbstractSqlDialect {

    /**
     * 构造QuestDB SQL方言实例
     */
    public QuestdbSqlDialect() {
        super(SqlDatabase.QUESTDB, SqlLexicalProfile.QUESTDB);
    }
}
