package ru.mipt.software_design.server;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.StreamObserver;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import net.devh.boot.grpc.server.service.GrpcService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.mipt.software_design.server.rateGenerators.CurrencyRateGenerator;
import ru.mipt.software_design.server.rateGenerators.RandomCurrencyRateGenerator;
import ru.mipt.software_design.services.*;
import java.time.Instant;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@GrpcService
class CurrencyServiceImpl extends CurrencyServiceGrpc.CurrencyServiceImplBase {
    private static final Logger log = LoggerFactory.getLogger(CurrencyServiceImpl.class);
    private static final String OPERATION = "CurrencyService/GetRate";

    private final CurrencyRateGenerator provider =
            new RandomCurrencyRateGenerator(75.0, 10.0, 42L);
    private final MeterRegistry meterRegistry;

    CurrencyServiceImpl(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    @Override
    public void getRate(RateRequest request, StreamObserver<RateResponse> responseObserver) {
        Timer.Sample sample = Timer.start(meterRegistry);
        String statusCode = Status.Code.OK.name();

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

            if (interval <= 0) {
                throw Status.INVALID_ARGUMENT
                        .withDescription("interval must be greater than 0")
                        .asRuntimeException();
            }

            if (to < from) {
                throw Status.INVALID_ARGUMENT
                        .withDescription("timestamp_to must be greater than or equal to timestamp_from")
                        .asRuntimeException();
            }

            log.info(
                    "Received gRPC request: operation={}, pairs={}, timestampFrom={}, timestampTo={}, interval={}",
                    OPERATION,
                    request.getPairList(),
                    from,
                    to,
                    interval
            );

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
            log.info(
                    "Sending gRPC response: operation={}, pairsCount={}, histories={}, totalPoints={}",
                    OPERATION,
                    request.getPairCount(),
                    response.getItemsCount(),
                    response.getItemsList().stream().mapToInt(RateHistory::getRateCount).sum()
            );
        } catch (StatusRuntimeException exception) {
            statusCode = exception.getStatus().getCode().name();
            log.warn(
                    "Rejected gRPC request: operation={}, statusCode={}, description={}, pairs={}",
                    OPERATION,
                    statusCode,
                    exception.getStatus().getDescription(),
                    request.getPairList()
            );
            responseObserver.onError(exception);
        } catch (Exception exception) {
            statusCode = Status.Code.INTERNAL.name();
            log.error(
                    "Failed to process gRPC request: operation={}, pairs={}",
                    OPERATION,
                    request.getPairList(),
                    exception
            );
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Unable to process rate request")
                    .withCause(exception)
                    .asRuntimeException());
        } finally {
            sample.stop(Timer.builder("currency.grpc.server.requests")
                    .description("Inbound gRPC requests handled by the currency service")
                    .tags(
                            "operation", OPERATION,
                            "status_code", statusCode
                    )
                    .publishPercentiles(0.5, 0.95, 0.99)
                    .publishPercentileHistogram()
                    .serviceLevelObjectives(
                            Duration.ofMillis(10),
                            Duration.ofMillis(50),
                            Duration.ofMillis(100),
                            Duration.ofMillis(250),
                            Duration.ofMillis(500),
                            Duration.ofSeconds(1),
                            Duration.ofSeconds(2),
                            Duration.ofSeconds(5)
                    )
                    .register(meterRegistry));
        }
    }
}
