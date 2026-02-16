package ru.mipt.software_design.server;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class CurrencyRateProviderApplication {

    static void main(String[] args) {
        var context = SpringApplication.run(CurrencyRateProviderApplication.class, args);

        Server server;
        try {
            server = ServerBuilder.forPort(0)
                    .addService(context.getBean(CurrencyServiceImpl.class))
                    .build()
                    .start();
        } catch (Exception e) {
            System.out.println("failed to start server");
            return;
        }
        int grpcPort = server.getPort();
        System.out.println("gRPC server started on port: " + grpcPort);

        GrpcServiceRegistration registration = context.getBean(GrpcServiceRegistration.class);
        try {
            registration.register(grpcPort);
        } catch (Exception e) {
            System.out.println("failed to register service");
            return;
        }

        try {
            server.awaitTermination();
        } catch (InterruptedException e) {
            try {
                registration.unregister();
            } catch (Exception ex) {
                System.out.println("failed to unregister service");
            }
        }
    }

}

