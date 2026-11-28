# 第四周后端启动

十个逐题执行图位于 [examples/week4](examples/week4/)。它们是已归档的运行器配置，通用 Spring Boot 流程入口为 `RSI_WEEK4_CANVAS`。

用 JDK 8、Maven 3.9 和 IDEA 打开本仓库。通过课程提供的 Maven settings 解析 `cc.eamon.open:mapping:1.0.7`、`com.horsecoder:auth:0.1.15` 和 `cc.eamon.open:flow-spring-boot-starter:0.4.14`，并确保 Maven 可以访问 settings 配置的仓库。

```powershell
mvn -B -s <课程Maven配置文件> -pl core-test -am test-compile
```

在 IDEA 新建 Application 配置，选择 `core-test` 作为 classpath 模块，主类为 `com.horsecoder.common.whuTalent.core.test.starter.AppTestStarter`。设置程序参数 `--server.address=127.0.0.1 --server.port=39912`。嵌入式 MariaDB 自动初始化，日志中的 Tomcat 端口确认启动成功。可在 VM options 使用 `-Djava.io.tmpdir=E:/rsi-temp`，运行前创建该目录。

运行模型前，设置 `RSI_WEEK4_BENCHMARK_HOME` 指向准备好的基准工作区、`RSI_WEEK4_TOKEN` 为至少 32 字符的本地随机令牌、`DASHSCOPE_API_KEY` 为自己的百炼 API Key。令牌和 API Key 走进程环境变量。Spring Boot 接收流程请求，调度 `RSI_WEEK4_CANVAS`，保存画布并启动工作区内的 Python 运行器。

完整安装、前端和逐题结果见[交付入口](https://github.com/cooper-nine/rsi-skilllearnbench-week4)。
