package ru.mipt.software_design.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class CurrencyRateProviderApplication {

    static void main(String[] args) {
        var context = SpringApplication.run(CurrencyRateProviderApplication.class, args);
    }
}

