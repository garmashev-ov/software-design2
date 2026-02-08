package ru.mipt.software_design.services;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

public class RatePrinterApplication {

    public static void main(String[] args) throws Exception {
        ManagedChannel channel = ManagedChannelBuilder
                .forAddress("localhost", 9090)
                .usePlaintext()
                .build();

        var stub = CurrencyServiceGrpc.newBlockingStub(channel);

        while (true) {
            try {
                var response = stub.getRate(Empty.newBuilder().build());
                System.out.println("USD/RUB = " + response.getRate());
            } catch (Exception e) {
                System.out.println("Server unavailable");
            }

            Thread.sleep(5000);
        }
    }
}

