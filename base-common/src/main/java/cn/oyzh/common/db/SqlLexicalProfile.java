package cn.oyzh.common.db;

/**
 * SQL词法配置
 *
 * @author oyzh
 * @since 2026-10-06
 */
public enum SqlLexicalProfile {

    /** ANSI标准SQL */
    ANSI,
    /** MySQL */
    MYSQL,
    /** PostgreSQL */
    POSTGRESQL,
    /** CockroachDB（PostgreSQL 风格双引号标识符、单引号字符串、美元符引用与嵌套块注释） */
    COCKROACHDB,
    /** H2 */
    H2,
    /** Apache Derby（标准双引号标识符与单引号字符串，无嵌套块注释） */
    DERBY,
    /** HSQLDB（标准双引号标识符与单引号字符串） */
    HSQLDB,
    /** Oracle */
    ORACLE,
    /** SQL Server */
    SQL_SERVER,
    /** SQLite */
    SQLITE,
    /** 达梦数据库 */
    DM,
    /** IBM Db2 */
    DB2,
    /** Firebird（标准双引号标识符与单引号字符串） */
    FIREBIRD,
    /** InterSystems IRIS（标准双引号标识符与单引号字符串） */
    IRIS,
    /** Microsoft Access（UCanAccess：反引号与方括号标识符） */
    ACCESS,
    /** DuckDB（PostgreSQL 风格双引号标识符，标准块注释） */
    DUCKDB,
    /** ClickHouse（支持反引号/双引号标识符、反斜杠转义、井号行注释） */
    CLICKHOUSE,
    /** TDengine（反引号标识符、单引号字符串、反斜杠转义、不支持井号行注释） */
    TDENGINE,
    /** CrateDB（标准双引号标识符与单引号字符串） */
    CRATEDB,
    /** QuestDB（PostgreSQL 风格双引号标识符与单引号字符串，标准块注释） */
    QUESTDB,
    /** Hive（反引号标识符、单引号字符串、反斜杠转义、不做井号行注释） */
    HIVE,
    /** Apache Phoenix（标准双引号标识符与单引号字符串） */
    PHOENIX,
    /** InfluxQL（标准双引号标识符与单引号字符串，反斜杠转义） */
    INFLUXDB,
    /** Trino（标准双引号标识符、单引号字符串双写转义、标准块注释） */
    TRINO,
    /** Presto（标准双引号标识符、单引号字符串双写转义、标准块注释） */
    PRESTO;

    /**
     * 是否使用反斜杠转义
     *
     * @return 结果
     */
    public boolean isBackslashEscaped() {
        return this == MYSQL || this == DM || this == CLICKHOUSE || this == TDENGINE || this == HIVE || this == INFLUXDB;
    }

    /**
     * 是否支持井号（#）行注释
     *
     * @return 结果
     */
    public boolean isHashComment() {
        return this == MYSQL || this == CLICKHOUSE;
    }

    /**
     * 是否使用反引号作为标识符定界符
     *
     * @return 结果
     */
    public boolean isBacktickIdentifier() {
        return this == MYSQL || this == CLICKHOUSE || this == TDENGINE || this == HIVE;
    }

    /**
     * 是否使用方括号作为标识符定界符
     *
     * @return 结果
     */
    public boolean isBracketIdentifier() {
        return this == SQL_SERVER || this == SQLITE || this == DM || this == ACCESS;
    }

    /**
     * 是否支持美元符（$）引用字符串
     *
     * @return 结果
     */
    public boolean isDollarQuote() {
        // H2 的 CREATE ALIAS/TRIGGER 用 $$...$$ 包裹 Java 源码，需整体保留，
        // 否则 LexicalSqlSplitter 会把源码块内的分号当成语句结束符切断。
        return this == POSTGRESQL || this == COCKROACHDB || this == H2 || this == DM;
    }

    /**
     * 是否支持Oracle的q-quote字符串
     *
     * @return 结果
     */
    public boolean isOracleQuote() {
        return this == ORACLE || this == DM;
    }

    /**
     * 是否使用斜杠（/）作为语句结束符
     *
     * @return 结果
     */
    public boolean isSlashTerminator() {
        // DB2 导出的脚本用独占一行的 / 结束函数、过程、触发器等复合语句；
        // 拆分器据此重置 routineMode，否则后续 DROP/CREATE 会被错误合并为一条语句。
        return this == ORACLE || this == DM || this == DB2;
    }

    /**
     * 是否使用GO作为批处理结束标记
     *
     * @return 结果
     */
    public boolean isGoBatch() {
        return this == SQL_SERVER;
    }

    /**
     * 是否支持DELIMITER指令
     *
     * @return 结果
     */
    public boolean isDelimiterDirective() {
        return this == MYSQL || this == DM;
    }

    /**
     * 是否支持嵌套块注释
     *
     * @return 结果
     */
    public boolean isNestedBlockComment() {
        return this == POSTGRESQL || this == COCKROACHDB || this == ORACLE || this == DM;
    }

    /**
     * 是否支持DB2 CLP的TERMINATOR指令
     *
     * @return 结果
     */
    public boolean isClpTerminatorDirective() {
        return this == DB2;
    }

    /**
     * 是否支持Firebird isql的SET TERM指令
     *
     * @return 结果
     */
    public boolean isSetTermDirective() {
        return this == FIREBIRD;
    }
}
