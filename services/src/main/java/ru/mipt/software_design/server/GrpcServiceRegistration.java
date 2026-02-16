package ru.mipt.software_design.server;

import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.CuratorFrameworkFactory;
import org.apache.curator.retry.ExponentialBackoffRetry;
import org.apache.curator.x.discovery.ServiceDiscovery;
import org.apache.curator.x.discovery.ServiceDiscoveryBuilder;
import org.apache.curator.x.discovery.ServiceInstance;
import org.apache.curator.x.discovery.UriSpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


@Component
public class GrpcServiceRegistration {

    @Value("${spring.application.name}")
    private String serviceName;

    @Value("${spring.cloud.zookeeper.connect-string}")
    private String zkConnectString;

    private ServiceDiscovery<Void> serviceDiscovery;

    private CuratorFramework client;

    public void register(int grpcPort) throws Exception {

        client = CuratorFrameworkFactory.newClient(
                zkConnectString,
                new ExponentialBackoffRetry(1000, 3)
        );
        client.start();

        ServiceInstance<Void> instance = ServiceInstance.<Void>builder()
                .name(serviceName)
                .address("localhost")
                .port(grpcPort)
                .uriSpec(new UriSpec("{scheme}://{address}:{port}"))
                .build();

        serviceDiscovery = ServiceDiscoveryBuilder.builder(Void.class)
                .client(client)
                .basePath("/services")
                .thisInstance(instance)
                .build();

        serviceDiscovery.start();
        System.out.println("Service registered in ZooKeeper: " + serviceName + " on port " + grpcPort);
    }

    public void unregister() throws Exception {
        if (serviceDiscovery != null) {
            serviceDiscovery.close();
            client.close();
        }
    }
}
