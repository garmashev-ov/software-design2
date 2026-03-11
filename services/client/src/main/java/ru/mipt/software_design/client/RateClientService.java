package ru.mipt.software_design.client;

import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;
import ru.mipt.software_design.services.CurrencyServiceGrpc;
import ru.mipt.software_design.services.RateRequest;

import java.util.List;

@Service
public class RateClientService {
    @GrpcClient("currency-service")
    private CurrencyServiceGrpc.CurrencyServiceBlockingStub currencyServiceStub;

    public double getRate(String pair) {

        var request = RateRequest.newBuilder().addPair(pair).build();
        var response = currencyServiceStub.getRate(request);

        double rate = 0;
        if (response.getItemsCount() > 0) {
            var item = response.getItems(0);
            if (item.getRateCount() > 0) {
                rate = item.getRate(0).getRate();
            }
        }

        return rate;
    }
}
