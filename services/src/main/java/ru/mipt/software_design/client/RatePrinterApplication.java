package ru.mipt.software_design.client;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.context.ConfigurableApplicationContext;
import ru.mipt.software_design.services.CurrencyServiceGrpc;
import ru.mipt.software_design.services.RateRequest;

@SpringBootApplication
public class RatePrinterApplication {

    public static void main(String[] args) throws Exception {
        ConfigurableApplicationContext ctx = SpringApplication.run(RatePrinterApplication.class, args);
        final String SERVICE_NAME = "currency-service";
        LoadBalancerClient lb = ctx.getBean(LoadBalancerClient.class);

        var request = RateRequest.newBuilder()
                .addPair("usd/rub")
                .build();

        while (true) {
            try {
                ServiceInstance instance = lb.choose(SERVICE_NAME);
                if (instance == null) {
                    System.out.println("No servers available");
                    Thread.sleep(5000);
                    continue;
                }

                String host = instance.getHost();
                int port = instance.getPort();
                ManagedChannel channel = ManagedChannelBuilder.forAddress(host, port).usePlaintext().build();
                var stub = CurrencyServiceGrpc.newBlockingStub(channel);
                var response = stub.getRate(request);

                double rate = 0;
                if (response.getItemsCount() > 0) {
                    var item = response.getItems(0);
                    if (item.getRateCount() > 0) {
                        rate = item.getRate(0).getRate();
                    }
                }
                System.out.println("USD/RUB = " + rate);
            } catch (Exception e) {
                System.out.println("Server unavailable: " + e.getMessage());
            }

            Thread.sleep(5000);
        }
    }
}

