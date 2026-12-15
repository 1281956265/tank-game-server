# Game1 本地单服

从工作区的 docs 执行 `.\Build.ps1`、`.\Run.ps1 -Background` 和 `.\Test.ps1`。聚合构建会引用同一工作区内的 zfoo 4.1.4 及本地定制提交。

- common 的 com.game1.protocol 是消息来源，game1-protocol.xml 负责注册。
- single-boot 的 com.game1.Game1Application 是 JAR 主类。默认只监听 127.0.0.1 的 16000 端口。
- Game1Controller 处理网络请求，ProfileStore 保存游客资料、文本档案与最高分。默认文件是启动目录下的 .run/players.json。
- `java -Dgame1.port=16001 -Dgame1.data=.run/test.json -jar single-boot/target/single-boot-1.0.jar` 可以隔离测试。两个进程不能共用一份档案。
- 旧 com.zfoo.tank 包保留兼容代码，没有注册进 Game1 上下文。legacy 下的后台、分布式模块、框架快照和旧表只供追溯，原始工程布局见 master。请勿直接对照旧部署文档发布。

当前游客名和测试分数只用于本地开发。无需 MongoDB 或 ZooKeeper。
