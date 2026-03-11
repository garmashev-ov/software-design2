package ru.mipt.software_design.server;

import io.grpc.stub.StreamObserver;
import ru.mipt.software_design.server.rateGenerators.CurrencyRateGenerator;
import ru.mipt.software_design.server.rateGenerators.RandomCurrencyRateGenerator;
import ru.mipt.software_design.services.*;
import net.devh.boot.grpc.server.service.GrpcService;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@GrpcService
class CurrencyServiceImpl extends CurrencyServiceGrpc.CurrencyServiceImplBase {
    private final CurrencyRateGenerator provider =
            new RandomCurrencyRateGenerator(75.0, 10.0, 42L);

    @Override
    public void getRate(RateRequest request, StreamObserver<RateResponse> responseObserver) {

        try {
            long now = Instant.now().getEpochSecond();

            long from = request.hasTimestampFrom()
                    ? request.getTimestampFrom()
                    : now;

            long to = request.hasTimestampTo()
                    ? request.getTimestampTo()
                    : from + 1;

            int interval = request.hasInterval()
                    ? request.getInterval()
                    : 1;

            List<RateHistory> histories = new ArrayList<>();
            for (String pair : request.getPairList()) {
                List<Double> values = provider.getCurrencyRate(pair, from, to, interval);
                RateHistory.Builder historyBuilder = RateHistory.newBuilder().setPair(pair);
                long ts = from;
                for (double value : values) {
                    historyBuilder.addRate(Rate.newBuilder().setTimestamp(ts).setRate(value).build());
                    ts += interval;
                }
                histories.add(historyBuilder.build());
            }

            RateResponse response = RateResponse.newBuilder().addAllItems(histories).build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (Exception e) {
            responseObserver.onError(e);
        }
    }
}
