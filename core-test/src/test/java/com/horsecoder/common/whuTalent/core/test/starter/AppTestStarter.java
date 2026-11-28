package com.horsecoder.common.whuTalent.core.test.starter;

import ch.vorburger.mariadb4j.DB;
import ch.vorburger.mariadb4j.DBConfigurationBuilder;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.jdbc.ScriptRunner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.ServerSocket;
import java.io.Reader;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Arrays;
import java.util.HashSet;
import com.horsecoder.common.whuTalent.core.AppStarter;


public class AppTestStarter {

    private static final Logger logger = LoggerFactory.getLogger(AppTestStarter.class);

    private static final int DB_PORT = 49910;

    private static final String DB_SCHEMA = "flowTesting-coredev-db";

    private static final String ARTIFACT_ID = "core";

    public static void main(String[] args) throws Exception {
        // 启动DB
        String connection = startDatabase();

        // 本地调试环境参数配置
        HashSet<String> argSet = new HashSet<>(Arrays.asList(args));
        argSet.add("--spring.profiles.active=dev");
        argSet.add("--spring.datasource.url=" + connection);

        // 本地联调状态配置
        boolean integrated = Boolean.parseBoolean(System.getProperty("integrated", "false"));
        if (!integrated) argSet.add("--eureka.client.enabled=false");

        // 启动AppStarter
        AppStarter.main(argSet.toArray(new String[0]));
    }

    private static String startDatabase() throws Exception {
        DBConfigurationBuilder configBuilder = DBConfigurationBuilder.newBuilder();
        int port = allocatePort(DB_PORT);
        configBuilder.setPort(port);
        configBuilder.setDataDir(Files.createTempDirectory("rsi-local-db-").toString());
        logger.info("Database will start at port:" + port);
        DB db = DB.newEmbeddedDB(configBuilder.build());
        db.start();
        db.createDB(DB_SCHEMA);
        String connection = "jdbc:mysql://127.0.0.1:" + port + "/" + DB_SCHEMA
                + "?useUnicode=true&characterEncoding=utf-8&serverTimezone=GMT";
        initSql(connection);
        return connection;
    }


    /**
     * 自动初始化数据环境
     * @throws Exception
     */
    private static void initSql(String jdbcUrl) throws Exception {
        try (Connection connection = DriverManager.getConnection(jdbcUrl, "root", "")) {
            ScriptRunner runner = new ScriptRunner(connection);
            runner.setErrorLogWriter(null);
            runner.setLogWriter(null);
            for (String script : Arrays.asList(ARTIFACT_ID + ".sql", ARTIFACT_ID + "_test.sql")) {
                if (AppTestStarter.class.getClassLoader().getResource(script) != null) {
                    try (Reader reader = Resources.getResourceAsReader(script)) {
                        runner.runScript(reader);
                    }
                }
            }
        }
    }


    /**
     * 自动分配可用端口
     *
     * @param port 期望端口
     * @return 实际端口
     */
    private static int allocatePort(int port) {
        try {
            ServerSocket serverSocket = new ServerSocket(port);
            int localPort = serverSocket.getLocalPort();
            serverSocket.close();
            return localPort;
        } catch (Exception e) {
            return allocatePort(port + 1);
        }
    }

}
