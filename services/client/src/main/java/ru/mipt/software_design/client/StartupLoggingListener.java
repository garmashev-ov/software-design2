package ru.mipt.software_design.client;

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
                "Application started: service={}, version={}, httpPort={}, grpcTarget={}",
                environment.getProperty("observability.service-name", "client"),
                version,
                environment.getProperty("local.server.port", environment.getProperty("server.port", "unknown")),
                environment.getProperty("grpc.client.currency-service.address", "unknown")
        );
    }

    @EventListener(ContextClosedEvent.class)
    void onShutdown() {
        log.info(
                "Application shutdown initiated: service={}, shutdownTimeout={}",
                environment.getProperty("observability.service-name", "client"),
                environment.getProperty("spring.lifecycle.timeout-per-shutdown-phase", "unknown")
        );
    }
}
