package com.game1;

import com.zfoo.net.NetContext;
import com.zfoo.net.config.ConfigManager;
import com.zfoo.net.config.model.NetConfig;
import com.zfoo.net.consumer.Consumer;
import com.zfoo.net.core.HostAndPort;
import com.zfoo.net.core.tcp.TcpServer;
import com.zfoo.net.packet.PacketService;
import com.zfoo.net.router.Router;
import com.zfoo.net.session.SessionManager;
import com.zfoo.protocol.ProtocolManager;
import com.zfoo.protocol.generate.GenerateOperation;
import com.zfoo.protocol.serializer.CodeLanguage;
import com.zfoo.protocol.util.DomUtils;
import com.zfoo.protocol.xml.XmlProtocols;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CountDownLatch;

/** Local-only game framework. Keep the original tank application out of this context. */
public final class Game1Application {
    private static final String PROTOCOLS = "game1-protocol.xml";

    public static void main(String[] args) throws Exception {
        System.setProperty("logback.configurationFile", "game1-logback.xml");
        if (args.length == 1 && "--generate".equals(args[0])) {
            var op = new GenerateOperation();
            op.setProtocolPath("target/game1-generated");
            op.getGenerateLanguages().add(CodeLanguage.CSharp);
            try (var stream = Game1Application.class.getResourceAsStream("/" + PROTOCOLS)) {
                ProtocolManager.initProtocol(DomUtils.inputStream2Object(stream, XmlProtocols.class), op);
            }
            return;
        }

        int port = Integer.getInteger("game1.port", 16000);
        var store = new ProfileStore(Path.of(System.getProperty("game1.data", ".run/players.json")));
        var net = new NetConfig();
        net.setId("game1");
        net.setProtocolLocations(List.of(PROTOCOLS));
        net.setCodeLanguages("0");
        var config = new ConfigManager();
        config.setLocalConfig(net);

        var context = new AnnotationConfigApplicationContext();
        context.registerBean(ConfigManager.class, () -> config);
        context.registerBean(ProfileStore.class, () -> store);
        context.register(Router.class, Consumer.class, NetContext.class, SessionManager.class,
                PacketService.class, Game1Controller.class);
        context.refresh();
        context.registerShutdownHook();
        try {
            new TcpServer(HostAndPort.valueOf("127.0.0.1", port)).start();
            System.out.println("GAME1_READY 127.0.0.1:" + port);
            new CountDownLatch(1).await();
        } finally {
            context.close();
        }
    }
}
