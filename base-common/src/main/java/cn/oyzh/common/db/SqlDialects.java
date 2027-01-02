package cn.oyzh.common.db;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

/**
 * SQL方言工厂
 *
 * @author oyzh
 * @since 2026-10-06
 */
public final class SqlDialects {

    /** 数据库类型与SQL方言的映射 */
    private static final Map<SqlDatabase, SqlDialect> DIALECTS = new EnumMap<>(SqlDatabase.class);

    static {
        DIALECTS.put(SqlDatabase.ANSI, new AnsiSqlDialect());
        DIALECTS.put(SqlDatabase.MYSQL, new MySqlSqlDialect());
        DIALECTS.put(SqlDatabase.MARIADB, new MariaDbSqlDialect());
        DIALECTS.put(SqlDatabase.POLARDBX, new PolardbxSqlDialect());
        DIALECTS.put(SqlDatabase.OCEANBASE, new OceanBaseSqlDialect());
        DIALECTS.put(SqlDatabase.POSTGRESQL, new PostgreSqlSqlDialect());
        DIALECTS.put(SqlDatabase.COCKROACHDB, new CockroachDbSqlDialect());
        DIALECTS.put(SqlDatabase.ORACLE, new OracleSqlDialect());
        DIALECTS.put(SqlDatabase.SQL_SERVER, new SqlServerSqlDialect());
        DIALECTS.put(SqlDatabase.SQLITE, new SqliteSqlDialect());
        DIALECTS.put(SqlDatabase.H2, new H2SqlDialect());
        DIALECTS.put(SqlDatabase.DERBY, new DerbySqlDialect());
        DIALECTS.put(SqlDatabase.HSQLDB, new HsqldbSqlDialect());
        DIALECTS.put(SqlDatabase.DM, new DmSqlDialect());
        DIALECTS.put(SqlDatabase.DB2, new Db2SqlDialect());
        DIALECTS.put(SqlDatabase.FIREBIRD, new FirebirdSqlDialect());
        DIALECTS.put(SqlDatabase.IRIS, new IrisSqlDialect());
        DIALECTS.put(SqlDatabase.ACCESS, new AccessSqlDialect());
        DIALECTS.put(SqlDatabase.DUCKDB, new DuckDbSqlDialect());
        DIALECTS.put(SqlDatabase.CLICKHOUSE, new ClickHouseSqlDialect());
        DIALECTS.put(SqlDatabase.TDENGINE, new TdengineSqlDialect());
        DIALECTS.put(SqlDatabase.CRATEDB, new CrateDbSqlDialect());
        DIALECTS.put(SqlDatabase.QUESTDB, new QuestdbSqlDialect());
        DIALECTS.put(SqlDatabase.HIVE, new HiveSqlDialect());
        DIALECTS.put(SqlDatabase.TRINO, new TrinoSqlDialect());
        DIALECTS.put(SqlDatabase.PRESTO, new PrestoSqlDialect());
        DIALECTS.put(SqlDatabase.PHOENIX, new PhoenixSqlDialect());
        DIALECTS.put(SqlDatabase.INFLUXDB, new InfluxdbSqlDialect());
    }

    /**
     * 私有构造，禁止实例化
     */
    private SqlDialects() {
    }

    /**
     * 获取指定数据库类型的SQL方言
     *
     * @param database 数据库类型
     * @return SQL方言
     */
    public static SqlDialect get(SqlDatabase database) {
        return DIALECTS.get(database == null ? SqlDatabase.ANSI : database);
    }

    /**
     * 获取指定数据库名称的SQL方言
     *
     * @param database 数据库名称
     * @return SQL方言
     */
    public static SqlDialect get(String database) {
        return get(parse(database));
    }

    /**
     * 解析数据库名称，无法识别时返回ANSI
     *
     * @param database 数据库名称
     * @return 数据库类型
     */
    public static SqlDatabase parse(String database) {
        if (database == null || database.isBlank()) {
            return SqlDatabase.ANSI;
        }
        if (database.contains("达梦")) {
            return SqlDatabase.DM;
        }
        String normalized = database.trim()
                .toUpperCase(Locale.ROOT)
                .replaceAll("[\\s_\\-]", "");
        return switch (normalized) {
            case "MYSQL" -> SqlDatabase.MYSQL;
            case "MARIADB" -> SqlDatabase.MARIADB;
            case "POLARDB", "POLARDBX", "POLARDBMYSQL", "ALIYUNPOLARDB" -> SqlDatabase.POLARDBX;
            case "OCEANBASE", "OB" -> SqlDatabase.OCEANBASE;
            case "POSTGRESQL", "POSTGRES", "PG" -> SqlDatabase.POSTGRESQL;
            case "COCKROACHDB", "COCKROACH", "CRDB" -> SqlDatabase.COCKROACHDB;
            case "ORACLE" -> SqlDatabase.ORACLE;
            case "SQLSERVER", "MSSQL" -> SqlDatabase.SQL_SERVER;
            case "SQLITE" -> SqlDatabase.SQLITE;
            case "H2" -> SqlDatabase.H2;
            case "DERBY", "APACHEDERBY", "DERBYDB" -> SqlDatabase.DERBY;
            case "HSQLDB", "HSQL", "HYPERAPIDB" -> SqlDatabase.HSQLDB;
            case "DM", "DAMENG", "DM8" -> SqlDatabase.DM;
            case "DB2", "DB2LUW", "IBMDB2" -> SqlDatabase.DB2;
            case "FIREBIRD", "FB", "FIREBIRDSQL" -> SqlDatabase.FIREBIRD;
            case "IRIS", "INTERSYSTEMS", "INTERSYSTEMSIRIS" -> SqlDatabase.IRIS;
            case "ACCESS", "MSACCESS", "MICROSOFTACCESS", "UCANACCESS" -> SqlDatabase.ACCESS;
            case "DUCKDB", "DUCK" -> SqlDatabase.DUCKDB;
            case "CLICKHOUSE", "CH", "YANDEXCLICKHOUSE" -> SqlDatabase.CLICKHOUSE;
            case "TDENGINE", "TAOS", "TAOSDATA" -> SqlDatabase.TDENGINE;
            case "CRATEDB", "CRATE" -> SqlDatabase.CRATEDB;
            case "QUESTDB", "QDB" -> SqlDatabase.QUESTDB;
            case "HIVE", "HIVESERVER2", "HS2", "HIVEQL" -> SqlDatabase.HIVE;
            case "TRINO" -> SqlDatabase.TRINO;
            case "PRESTO", "PRESTOB", "PRESTODB", "PRESTOSQL" -> SqlDatabase.PRESTO;
            case "PHOENIX", "APACHEPHOENIX", "PHOENIXDB" -> SqlDatabase.PHOENIX;
            case "INFLUXDB", "INFLUX", "INFLUXQL" -> SqlDatabase.INFLUXDB;
            default -> SqlDatabase.ANSI;
        };
    }
}
