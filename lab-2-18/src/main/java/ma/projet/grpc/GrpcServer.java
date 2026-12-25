package ma.projet.grpc;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.protobuf.services.ProtoReflectionService;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;

@Component
public class GrpcServer implements SmartLifecycle {
    private final CompteGrpcController controller;
    private final int port;
    private Server server;

    public GrpcServer(CompteGrpcController controller, @Value("${grpc.port}") int port) {
        this.controller = controller;
        this.port = port;
    }

    @Override
    public void start() {
        try {
            server = ServerBuilder.forPort(port).addService(controller)
                    .addService(ProtoReflectionService.newInstance()).build().start();
        } catch (IOException error) {
            throw new IllegalStateException("Impossible de démarrer gRPC", error);
        }
    }

    @Override
    public void stop() {
        if (server != null) server.shutdown();
    }

    @Override
    public boolean isRunning() {
        return server != null && !server.isShutdown();
    }

    public void awaitTermination() throws InterruptedException {
        server.awaitTermination();
    }
}
