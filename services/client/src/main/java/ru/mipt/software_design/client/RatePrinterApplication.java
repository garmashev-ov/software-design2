package ru.mipt.software_design.client;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;


@SpringBootApplication
public class RatePrinterApplication {

    public static void main(String[] args) throws Exception {
        ConfigurableApplicationContext ctx = SpringApplication.run(RatePrinterApplication.class, args);
        RateClientService clientService = ctx.getBean(RateClientService.class);

        String pair = "USD/RUB";

        while (true) {
            try {
                double rate = clientService.getRate(pair);
                System.out.println(pair + " = " + rate);
            } catch (Exception e) {
                System.out.println("Server unavailable: " + e.getMessage());
            }
            Thread.sleep(5000);
        }
    }
}

