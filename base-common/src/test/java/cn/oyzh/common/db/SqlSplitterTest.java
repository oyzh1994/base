package cn.oyzh.common.db;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * SQL拆分测试
 *
 * @author oyzh
 * @since 2026-10-06
 */
public class SqlSplitterTest {

    /**
     * 执行splitsCommonStatementsIgnoresLiteralSemicolons处理
     */
    @Test
    public void splitsCommonStatementsAndIgnoresLiteralSemicolons() {
        String sql = """
                INSERT INTO t(name, note) VALUES ('a;b', 'it''s; ok');
                UPDATE t SET name = 'slash\\;value' WHERE id = 1;
                DELETE FROM t WHERE note = 'last; value';
                """;

        List<String> statements = SqlUtil.split(sql, SqlDatabase.MYSQL);

        assertEquals(3, statements.size());
        assertTrue(statements.get(0).startsWith("INSERT INTO"));
        assertTrue(statements.get(1).startsWith("UPDATE"));
        assertTrue(statements.get(2).startsWith("DELETE FROM"));
    }

    /**
     * 执行splitsNestedSubqueriesWithoutBreakingParentheses处理
     */
    @Test
    public void splitsNestedSubqueriesWithoutBreakingParentheses() {
        String sql = """
                SELECT id
                FROM (
                    SELECT id
                    FROM (
                        SELECT id FROM t WHERE note = 'a;b' AND id IN (SELECT user_id FROM u)
                    ) nested_2
                    WHERE enabled = 1
                ) nested_1;
                UPDATE t SET enabled = 0 WHERE id = 2;
                """;

        List<String> statements = SqlUtil.split(sql, SqlDatabase.POSTGRESQL);

        assertEquals(2, statements.size());
        assertTrue(statements.get(0).contains("SELECT id FROM t"));
        assertTrue(statements.get(0).contains("(SELECT user_id FROM u)"));
        assertTrue(statements.get(1).startsWith("UPDATE"));
    }

    /**
     * 执行ignores行CommentsNestedBlockComments处理
     */
    @Test
    public void ignoresLineCommentsAndNestedBlockComments() {
        String sql = """
                /* outer; /* nested; */ still outer; */ SELECT '(literal; value)';
                -- comment; with semicolon
                UPDATE t SET value = 1;
                """;

        List<String> statements = SqlUtil.split(sql, SqlDatabase.POSTGRESQL);

        assertEquals(2, statements.size());
        assertTrue(statements.get(0).startsWith("/* outer;"));
        assertTrue(statements.get(0).contains("'(literal; value)'"));
        assertTrue(statements.get(1).contains("-- comment; with semicolon"));
    }

    /**
     * 执行supportsMySQL分隔符DirectiveProcedure内容处理
     */
    @Test
    public void supportsMySqlDelimiterDirectiveAndProcedureBody() {
        String sql = """
                DELIMITER $$
                CREATE PROCEDURE test_proc()
                BEGIN
                    SELECT 'value; $$ literal';
                    UPDATE t SET value = 2;
                END$$
                DELIMITER ;
                SELECT 3;
                """;

        List<String> statements = SqlUtil.split(sql, SqlDatabase.MYSQL);

        assertEquals(2, statements.size());
        assertFalse(statements.get(0).contains("DELIMITER"));
        assertFalse(statements.get(0).endsWith("$$"));
        assertTrue(statements.get(0).contains("SELECT 'value; $$ literal'"));
        assertEquals("SELECT 3", statements.get(1));
    }

    /**
     * 执行preserves分隔符文本InsideLiteralsComments处理
     */
    @Test
    public void preservesDelimiterTextInsideLiteralsAndComments() {
        String sql = """
                /*
                DELIMITER $$
                */
                SELECT 'DELIMITER $$; value;' AS value;
                UPDATE t SET value = 2;
                """;

        List<String> statements = SqlUtil.split(sql, SqlDatabase.MYSQL);

        assertEquals(2, statements.size());
        assertTrue(statements.get(0).contains("DELIMITER $$"));
        assertTrue(statements.get(0).contains("'DELIMITER $$; value;'"));
        assertTrue(statements.get(1).startsWith("UPDATE"));
    }

    /**
     * 执行supportsEscapedDoubleQuotedLiteral处理
     */
    @Test
    public void supportsEscapedDoubleQuotedLiteral() {
        String sql = "SELECT \"a\\\\\\\"; b\"; SELECT 2;";

        List<String> statements = SqlUtil.split(sql, SqlDatabase.MYSQL);

        assertEquals(2, statements.size());
        assertTrue(statements.get(0).contains("\\\""));
        assertEquals("SELECT 2", statements.get(1));
    }

    /**
     * 执行supportsPostgreSQLDollarQuotedBodies处理
     */
    @Test
    public void supportsPostgreSqlDollarQuotedBodies() {
        String sql = """
                CREATE FUNCTION test_func() RETURNS void AS $outer$
                BEGIN
                    PERFORM nested($inner$ SELECT ';'; $inner$);
                END;
                $outer$;
                SELECT 2;
                """;

        List<String> statements = SqlUtil.split(sql, SqlDatabase.POSTGRESQL);

        assertEquals(2, statements.size());
        assertTrue(statements.get(0).startsWith("CREATE FUNCTION"));
        assertTrue(statements.get(0).contains("$inner$ SELECT ';'"));
        assertEquals("SELECT 2", statements.get(1));
    }

    /**
     * 执行supportsOracleQQuotesSlashTerminator处理
     */
    @Test
    public void supportsOracleQQuotesAndSlashTerminator() {
        String sql = """
                CREATE OR REPLACE PROCEDURE test_proc AS
                    value VARCHAR2(100);
                BEGIN
                    value := q'[a;b]' || q'{c;d}' || q'<e;f>' || q'!g;h!';
                    INSERT INTO t VALUES (value);
                END;
                /
                SELECT 1;
                """;

        List<String> statements = SqlUtil.split(sql, SqlDatabase.ORACLE);

        assertEquals(2, statements.size());
        assertTrue(statements.get(0).contains("q'[a;b]'"));
        assertTrue(statements.get(0).contains("q'!g;h!'"));
        assertTrue(statements.get(0).endsWith("END;"));
        assertEquals("SELECT 1", statements.get(1));
    }

    /**
     * 执行keepsOracle类型SpecSeparateFromFollowingBlock处理
     */
    @Test
    public void keepsOracleTypeSpecSeparateFromFollowingBlock() {
        String sql = """
                CREATE OR REPLACE EDITIONABLE TYPE "T_ADDR" AS OBJECT (
                    STREET VARCHAR2(50),
                    CITY VARCHAR2(30)
                );
                BEGIN
                    EXECUTE IMMEDIATE 'DROP TABLE "T"';
                END;
                /
                CREATE TABLE "T" ("ID" NUMBER);
                """;

        List<String> statements = SqlUtil.split(sql, SqlDatabase.ORACLE);

        assertEquals(3, statements.size());
        assertTrue(statements.get(0).startsWith("CREATE OR REPLACE EDITIONABLE TYPE"));
        assertTrue(statements.get(1).startsWith("BEGIN"));
        assertEquals("CREATE TABLE \"T\" (\"ID\" NUMBER)", statements.get(2));
    }

    /**
     * 执行supportsSQL服务端GoBatches处理
     */
    @Test
    public void supportsSqlServerGoBatches() {
        String sql = """
                CREATE PROCEDURE test_proc AS
                BEGIN
                    SELECT 'a;b';
                    UPDATE t SET value = 1;
                END;
                GO -- next batch
                SELECT 2;
                """;

        List<String> statements = SqlUtil.split(sql, SqlDatabase.SQL_SERVER);

        assertEquals(2, statements.size());
        assertTrue(statements.get(0).contains("SELECT 'a;b'"));
        assertFalse(statements.get(0).contains("GO"));
        assertEquals("SELECT 2", statements.get(1));
    }

    /**
     * 执行supportsDmPlSQLQQuotes处理
     */
    @Test
    public void supportsDmPlSqlAndQQuotes() {
        String sql = """
                CREATE OR REPLACE PROCEDURE test_proc AS
                    value VARCHAR2(100);
                BEGIN
                    SELECT q'{a;b}' INTO value FROM dual;
                    INSERT INTO t VALUES (value);
                END;
                /
                SELECT 1;
                """;

        List<String> statements = SqlUtil.split(sql, SqlDatabase.DM);

        assertEquals(2, statements.size());
        assertTrue(statements.get(0).contains("q'{a;b}'"));
        assertTrue(statements.get(0).endsWith("END;"));
        assertEquals("SELECT 1", statements.get(1));
    }

    /**
     * DB2 CLP 脚本可用 TERMINATOR 指令保护复合语句，且不启用 MySQL 反斜杠/反引号规则。
     */
    @Test
    public void supportsDb2ClpTerminatorAndCompositeStatements() {
        String sql = """
                --#SET TERMINATOR @
                CREATE PROCEDURE DEMO.P_TEST(IN P_ID INTEGER)
                LANGUAGE SQL
                BEGIN ATOMIC
                    INSERT INTO DEMO.T("ID", "NOTE") VALUES (P_ID, 'a;b');
                    UPDATE DEMO.T SET "NOTE" = 'it''s; ok' WHERE "ID" = P_ID;
                END@
                --#SET TERMINATOR ;
                SELECT "ID", "NOTE" FROM DEMO.T WHERE "NOTE" = 'done; yes';
                """;

        List<String> statements = SqlUtil.split(sql, SqlDatabase.DB2);

        assertEquals(2, statements.size());
        assertTrue(statements.get(0).startsWith("CREATE PROCEDURE"));
        assertTrue(statements.get(0).contains("BEGIN ATOMIC"));
        assertTrue(statements.get(0).contains("'a;b'"));
        assertTrue(statements.get(0).endsWith("END"));
        assertEquals("SELECT \"ID\", \"NOTE\" FROM DEMO.T WHERE \"NOTE\" = 'done; yes'",
                statements.get(1));
    }

    /**
     * Firebird isql 脚本可用 SET TERM 切换复合语句结束符，且指令本身不会作为 SQL 发送。
     */
    @Test
    public void supportsFirebirdSetTermAndCompositeStatements() {
        String sql = """
                SET TERM ^ ;
                EXECUTE BLOCK AS
                BEGIN
                    IF (EXISTS(SELECT 1 FROM RDB$RELATIONS WHERE RDB$RELATION_NAME = 'T' AND RDB$VIEW_BLR IS NULL)) THEN
                        EXECUTE STATEMENT 'DROP TABLE T';
                END^
                SET TERM ; ^
                CREATE TABLE T (ID INTEGER);
                SET TERM ^ ;
                CREATE OR ALTER TRIGGER TRG_T FOR T ACTIVE AFTER INSERT POSITION 0 AS
                BEGIN
                    INSERT INTO LOG (ID) VALUES (NEW.ID);
                END^
                SET TERM ; ^
                INSERT INTO T (ID) VALUES (1);
                """;

        List<String> statements = SqlUtil.split(sql, SqlDatabase.FIREBIRD);

        assertEquals(4, statements.size());
        assertTrue(statements.get(0).startsWith("EXECUTE BLOCK"));
        assertTrue(statements.get(0).endsWith("END"));
        assertFalse(statements.get(0).contains("SET TERM"));
        assertEquals("CREATE TABLE T (ID INTEGER)", statements.get(1));
        assertTrue(statements.get(2).startsWith("CREATE OR ALTER TRIGGER"));
        assertTrue(statements.get(2).contains("INSERT INTO LOG"));
        assertTrue(statements.get(2).endsWith("END"));
        assertEquals("INSERT INTO T (ID) VALUES (1)", statements.get(3));
    }

    /**
     * DB2 导出脚本用独占一行的 / 结束函数、过程、触发器，拆分器必须识别并重置复合语句状态。
     */
    @Test
    public void supportsDb2SlashTerminatorForRoutines() {
        String sql = """
                DROP FUNCTION "F_EMP_LEVEL";
                CREATE FUNCTION F_EMP_LEVEL (P_SALARY DECIMAL(12,2))
                RETURNS VARCHAR(16)
                LANGUAGE SQL
                DETERMINISTIC
                BEGIN ATOMIC
                    DECLARE V_LEVEL VARCHAR(16);
                    IF P_SALARY >= 30000 THEN
                        SET V_LEVEL = 'SENIOR';
                    ELSE
                        SET V_LEVEL = 'JUNIOR';
                    END IF;
                    RETURN V_LEVEL;
                END
                /
                SELECT 1 FROM SYSIBM.SYSDUMMY1;
                """;

        List<String> statements = SqlUtil.split(sql, SqlDatabase.DB2);

        assertEquals(3, statements.size());
        assertEquals("DROP FUNCTION \"F_EMP_LEVEL\"", statements.get(0));
        assertTrue(statements.get(1).startsWith("CREATE FUNCTION"));
        assertTrue(statements.get(1).contains("BEGIN ATOMIC"));
        assertTrue(statements.get(1).endsWith("END"));
        assertFalse(statements.get(1).contains("/"));
        assertEquals("SELECT 1 FROM SYSIBM.SYSDUMMY1", statements.get(2));
    }

    /**
     * 执行supportsSqliteTransactionTriggerBodies处理
     */
    @Test
    public void supportsSqliteTransactionAndTriggerBodies() {
        String transactionSql = """
                BEGIN;
                INSERT INTO item VALUES('a;b');
                COMMIT;
                """;

        List<String> transactionStatements = SqlUtil.split(transactionSql, SqlDatabase.SQLITE);

        assertEquals(3, transactionStatements.size());
        assertEquals("BEGIN", transactionStatements.get(0));
        assertEquals("COMMIT", transactionStatements.get(2));

        String triggerSql = """
                CREATE TEMP TRIGGER item_insert AFTER INSERT ON item BEGIN
                    SELECT [created;item];
                    UPDATE log SET message = CASE WHEN message IS NULL THEN 'created;item' ELSE message END;
                END;
                SELECT 1;
                """;

        List<String> triggerStatements = SqlUtil.split(triggerSql, SqlDatabase.SQLITE);

        assertEquals(2, triggerStatements.size());
        assertTrue(triggerStatements.get(0).startsWith("CREATE TEMP TRIGGER"));
        assertTrue(triggerStatements.get(0).contains("SELECT [created;item]"));
        assertTrue(triggerStatements.get(0).contains("CASE WHEN"));
        assertEquals("SELECT 1", triggerStatements.get(1));

        String viewRenameSql = """
                BEGIN;
                DROP VIEW IF EXISTS item_view_dependent;
                DROP TRIGGER IF EXISTS item_view_insert;
                DROP VIEW IF EXISTS item_view;
                CREATE VIEW renamed_view AS SELECT id, name FROM item;
                CREATE TRIGGER item_view_insert INSTEAD OF INSERT ON renamed_view BEGIN
                    INSERT INTO item(name) VALUES (NEW.name);
                END;
                COMMIT;
                """;

        List<String> viewRenameStatements = SqlUtil.split(viewRenameSql, SqlDatabase.SQLITE);

        assertEquals(7, viewRenameStatements.size());
        assertEquals("BEGIN", viewRenameStatements.get(0));
        assertTrue(viewRenameStatements.get(1).startsWith("DROP VIEW IF EXISTS"));
        assertTrue(viewRenameStatements.get(4).startsWith("CREATE VIEW renamed_view"));
        assertTrue(viewRenameStatements.get(5).startsWith("CREATE TRIGGER"));
        assertEquals("COMMIT", viewRenameStatements.get(6));
    }

    /**
     * MySQL/MariaDB 单语句例程体（无 BEGIN..END）不应吞掉后续语句。
     * CREATE TRIGGER/PROCEDURE/FUNCTION/EVENT 的体就是紧随的一条语句，
     * 其结束分号必须正常拆分，否则整段脚本会被合并成一条发给服务器。
     */
    @Test
    public void splitsMySqlSingleStatementRoutines() {
        String sql = """
                CREATE TRIGGER trg_insert AFTER INSERT ON t FOR EACH ROW INSERT INTO log VALUES (NEW.id, 'INSERT');
                CREATE TRIGGER trg_update AFTER UPDATE ON t FOR EACH ROW INSERT INTO log VALUES (NEW.id, 'UPDATE');
                CREATE PROCEDURE sp_noop() COMMENT 'noop' SELECT 1;
                CREATE FUNCTION fn_add(a INT, b INT) RETURNS INT DETERMINISTIC RETURN a + b;
                CREATE EVENT ev_ping ON SCHEDULE EVERY 1 DAY DO UPDATE t SET status = status WHERE id = -1;
                SELECT 1;
                """;

        List<String> statements = SqlUtil.split(sql, SqlDatabase.MYSQL);

        assertEquals(6, statements.size());
        assertTrue(statements.get(0).startsWith("CREATE TRIGGER trg_insert"));
        assertTrue(statements.get(1).startsWith("CREATE TRIGGER trg_update"));
        assertTrue(statements.get(2).startsWith("CREATE PROCEDURE sp_noop"));
        assertTrue(statements.get(3).startsWith("CREATE FUNCTION fn_add"));
        assertTrue(statements.get(4).startsWith("CREATE EVENT ev_ping"));
        assertEquals("SELECT 1", statements.get(5));
        assertFalse(statements.get(0).contains("trg_update"));
        assertFalse(statements.get(3).contains("CREATE EVENT"));

        List<String> mariadb = SqlUtil.split(sql, SqlDatabase.MARIADB);
        assertEquals(6, mariadb.size());
    }

    /**
     * GRANT 权限列表里出现的 CREATE TRIGGER/PROCEDURE/TYPE 不是创建例程，
     * 不能让 BlockTracker 进入 routineMode 而把后续 GRANT/ALTER 语句合并进来。
     */
    @Test
    public void grantPrivilegeListDoesNotEnterRoutineMode() {
        String sql = """
                GRANT CREATE SESSION, CREATE TABLE, CREATE PROCEDURE, CREATE TRIGGER, CREATE TYPE TO DEMO;
                GRANT EXECUTE ON SYS.DBMS_METADATA TO DEMO;
                ALTER SESSION SET CURRENT_SCHEMA = DEMO;
                BEGIN
                    EXECUTE IMMEDIATE 'DROP VIEW DEMO.V_TEST';
                END;
                /
                SELECT 1 FROM DUAL;
                """;

        List<String> statements = SqlUtil.split(sql, SqlDatabase.ORACLE);

        // 5 条：两条 GRANT、ALTER SESSION、完整 BEGIN..END 块、SELECT；
        // BEGIN..END 块内 EXECUTE IMMEDIATE '...'; 的分号不能被单语句例程逻辑误拆。
        assertEquals(5, statements.size());
        assertTrue(statements.get(0).startsWith("GRANT CREATE SESSION"));
        assertTrue(statements.get(0).endsWith("CREATE TYPE TO DEMO"));
        assertTrue(statements.get(1).startsWith("GRANT EXECUTE"));
        assertTrue(statements.get(2).startsWith("ALTER SESSION"));
        assertTrue(statements.get(3).startsWith("BEGIN"));
        assertTrue(statements.get(3).contains("EXECUTE IMMEDIATE 'DROP VIEW DEMO.V_TEST';"));
        assertTrue(statements.get(3).endsWith("END;"));
        assertEquals("SELECT 1 FROM DUAL", statements.get(4));
    }

    /**
     * H2 的 CREATE TRIGGER / CREATE ALIAS 用 $$...$$ 包裹 Java 源码，
     * 源码块内的分号不能被当成语句结束符，否则执行初始化脚本时报语法错误。
     */
    @Test
    public void supportsH2DollarQuotedJavaBodies() {
        String sql = """
                CREATE TRIGGER DEMO.TRG_TEST_INSERT AFTER INSERT ON DEMO.T FOR EACH ROW AS $$
                    org.h2.api.Trigger create() {
                        return new org.h2.api.Trigger() {
                            public void init(java.sql.Connection conn, String s, String t, String tb, boolean b, int ty) { }
                            public void fire(java.sql.Connection conn, Object[] oldRow, Object[] newRow) throws java.sql.SQLException {
                                try (java.sql.PreparedStatement ps = conn.prepareStatement("INSERT INTO DEMO.A VALUES (?)")) {
                                    ps.setObject(1, newRow[0]);
                                    ps.execute();
                                }
                            }
                            public void close() { }
                            public void remove() { }
                        };
                    }
                $$;
                CREATE ALIAS DEMO.FN_ADD AS $$ int fnAdd(int a, int b) { return a + b; } $$;
                SELECT 1;
                """;

        List<String> statements = SqlUtil.split(sql, SqlDatabase.H2);

        assertEquals(3, statements.size());
        assertTrue(statements.get(0).startsWith("CREATE TRIGGER DEMO.TRG_TEST_INSERT"));
        assertTrue(statements.get(0).contains("ps.setObject(1, newRow[0]);"));
        assertTrue(statements.get(0).contains("ps.execute();"));
        assertTrue(statements.get(0).endsWith("$$"));
        assertTrue(statements.get(1).startsWith("CREATE ALIAS DEMO.FN_ADD"));
        assertTrue(statements.get(1).contains("return a + b;"));
        assertEquals("SELECT 1", statements.get(2));
    }

    /**
     * 执行ignoresEmptyTrailingSegments处理
     */
    @Test
    public void ignoresEmptyAndTrailingSegments() {
        List<String> statements = SqlUtil.split(" ;;\nSELECT 1;;\n ", SqlDatabase.ANSI);

        assertEquals(List.of("SELECT 1"), statements);
    }
}
