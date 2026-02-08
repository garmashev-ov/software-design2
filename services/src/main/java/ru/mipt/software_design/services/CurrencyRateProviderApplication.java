package ru.mipt.software_design.services;

import io.grpc.stub.StreamObserver;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.grpc.server.service.GrpcService;

import java.util.concurrent.ThreadLocalRandom;

@SpringBootApplication
public class CurrencyRateProviderApplication {

    public static void main(String[] args) {
        SpringApplication.run(CurrencyRateProviderApplication.class, args);
    }

    @GrpcService
    static class CurrencyServiceImpl extends CurrencyServiceGrpc.CurrencyServiceImplBase {

        @Override
        public void getRate(Empty request, StreamObserver<RateResponse> responseObserver) {

            double base = 75.0;
            double random = ThreadLocalRandom.current().nextDouble(-2, 2);

            double rate = base + random;

            RateResponse response = RateResponse.newBuilder()
                    .setRate(rate)
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        }
    }
}

