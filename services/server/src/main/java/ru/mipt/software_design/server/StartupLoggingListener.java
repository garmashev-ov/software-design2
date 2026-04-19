package ru.mipt.software_design.server;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.info.BuildProperties;
import org.springframework.context.event.EventListener;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
class StartupLoggingListener {
    private static final Logger log = LoggerFactory.getLogger(StartupLoggingListener.class);

    private final Environment environment;
    private final ObjectProvider<BuildProperties> buildPropertiesProvider;

    StartupLoggingListener(Environment environment, ObjectProvider<BuildProperties> buildPropertiesProvider) {
        this.environment = environment;
        this.buildPropertiesProvider = buildPropertiesProvider;
    }

    @EventListener(ApplicationReadyEvent.class)
    void onReady() {
        BuildProperties buildProperties = buildPropertiesProvider.getIfAvailable();
        String version = buildProperties != null ? buildProperties.getVersion() : "unknown";

        log.info(
                "Application started: service={}, version={}, httpPort={}, grpcPort={}, zookeeper={}, discoveryHost={}",
                environment.getProperty("observability.service-name", environment.getProperty("spring.application.name", "server")),
                version,
                environment.getProperty("local.server.port", environment.getProperty("server.port", "unknown")),
                environment.getProperty("local.grpc.server.port", environment.getProperty("grpc.server.port", "unknown")),
                environment.getProperty("spring.cloud.zookeeper.connect-string", "unknown"),
                environment.getProperty("spring.cloud.zookeeper.discovery.instance-host", "unknown")
        );
    }

    @EventListener(ContextClosedEvent.class)
    void onShutdown() {
        log.info(
                "Application shutdown initiated: service={}, httpTimeout={}, grpcTimeout={}",
                environment.getProperty("observability.service-name", environment.getProperty("spring.application.name", "server")),
                environment.getProperty("spring.lifecycle.timeout-per-shutdown-phase", "unknown"),
                environment.getProperty("grpc.server.shutdown-grace-period", "unknown")
        );
    }
}
