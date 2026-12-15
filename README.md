# Game1 本地单服

在当前 server 目录运行命令。IDEA 可导入 Workspace/pom.xml，同时使用本地定制的 zfoo 和两个服务端模块。Maven 缓存位于 .cache/m2。

| PowerShell 命令 | 作用 |
| --- | --- |
| `.\Build.ps1` | 只构建服务端和依赖 |
| `.\GenerateProtocols.ps1` | 构建、导出 zfoo 协议、同步到客户端 |
| `.\GenerateProtocols.ps1 -SkipBuild` | 使用当前 JAR 导出并同步 |
| `.\Run.ps1` | 前台运行。没有 JAR 时自动构建 |
| `.\Run.ps1 -Background` | 复制 JAR 到 .run 后后台启动 |
| `.\Run.ps1 -Stop` | 核对项目、进程和启动时间后停止后台实例 |

协议脚本首次运行复制 Paths.example.json 到 Paths.local.json。client 字段指定 Unity 根目录，默认 ../client。配置表同步另由相邻 docs 的 SyncTables.ps1 负责。

common 的 com.game1.protocol 是消息来源，game1-protocol.xml 负责注册。single-boot 的 com.game1.Game1Application 只监听 127.0.0.1 的 16000 端口。Game1Controller 处理网络请求，ProfileStore 管理游客资料、文本档案和最高分。日常档案为 .run/players.json，后台日志为 .run/server.out 和 .run/server.err。多个进程不能共用一份档案。

当前游客名和测试分数只用于本地开发。旧 com.zfoo.tank 包没有注册进 Game1 上下文。legacy 下的模块和旧表供追溯，原始布局见 master。
