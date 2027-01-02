package cn.oyzh.common.db;

/**
 * 支持的数据库类型
 *
 * @author oyzh
 * @since 2026-10-06
 */
public enum SqlDatabase {

    /** ANSI标准SQL */
    ANSI,
    /** MySQL数据库 */
    MYSQL,
    /** MariaDB数据库 */
    MARIADB,
    /** PolarDB-X 数据库 */
    POLARDBX,
    /** OceanBase数据库（MySQL兼容模式） */
    OCEANBASE,
    /** PostgreSQL数据库 */
    POSTGRESQL,
    /** CockroachDB数据库 */
    COCKROACHDB,
    /** Oracle数据库 */
    ORACLE,
    /** SQL Server数据库 */
    SQL_SERVER,
    /** SQLite数据库 */
    SQLITE,
    /** H2数据库 */
    H2,
    /** Apache Derby数据库 */
    DERBY,
    /** HSQLDB数据库 */
    HSQLDB,
    /** 达梦数据库 */
    DM,
    /** IBM Db2 */
    DB2,
    /** Firebird */
    FIREBIRD,
    /** InterSystems IRIS */
    IRIS,
    /** Microsoft Access */
    ACCESS,
    /** DuckDB */
    DUCKDB,
    /** ClickHouse */
    CLICKHOUSE,
    /** TDengine */
    TDENGINE,
    /** CrateDB */
    CRATEDB,
    /** QuestDB */
    QUESTDB,
    /** Apache Hive */
    HIVE,
    /** Apache Phoenix */
    PHOENIX,
    /** InfluxDB */
    INFLUXDB,
    /** Trino */
    TRINO,
    /** Presto */
    PRESTO
}
