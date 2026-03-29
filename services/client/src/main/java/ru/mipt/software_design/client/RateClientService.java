package ru.mipt.software_design.client;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.mipt.software_design.services.CurrencyServiceGrpc;
import ru.mipt.software_design.services.RateRequest;
import ru.mipt.software_design.services.RateResponse;
import java.time.Duration;

@Service
public class RateClientService {
    private static final Logger log = LoggerFactory.getLogger(RateClientService.class);
    private static final String REMOTE_SERVICE = "currency-service";

    @GrpcClient("currency-service")
    private CurrencyServiceGrpc.CurrencyServiceBlockingStub currencyServiceStub;

    private final MeterRegistry meterRegistry;

    public RateClientService(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    public double getRate(String pair) {
        var request = RateRequest.newBuilder().addPair(pair).build();
        Timer.Sample sample = Timer.start(meterRegistry);
        String statusCode = Status.Code.OK.name();
        RateResponse response;

        try {
            log.info("Sending gRPC request: operation=getRate, pair={}, remoteService={}", pair, REMOTE_SERVICE);
            response = currencyServiceStub.getRate(request);
            double rate = extractRate(response);
            log.info(
                    "Received gRPC response: operation=getRate, pair={}, histories={}, rate={}",
                    pair,
                    response.getItemsCount(),
                    rate
            );
            return rate;
        } catch (StatusRuntimeException exception) {
            statusCode = exception.getStatus().getCode().name();
            log.warn(
                    "gRPC request failed: operation=getRate, pair={}, remoteService={}, statusCode={}, description={}",
                    pair,
                    REMOTE_SERVICE,
                    statusCode,
                    exception.getStatus().getDescription()
            );
            throw exception;
        } catch (RuntimeException exception) {
            statusCode = "CLIENT_ERROR";
            log.error(
                    "Unexpected client error during gRPC call: operation=getRate, pair={}, remoteService={}",
                    pair,
                    REMOTE_SERVICE,
                    exception
            );
            throw exception;
        } finally {
            sample.stop(Timer.builder("currency.grpc.client.requests")
                    .description("Outbound gRPC requests from the rate client")
                    .tags(
                            "operation", "getRate",
                            "remote_service", REMOTE_SERVICE,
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

    private double extractRate(RateResponse response) {
        if (response.getItemsCount() == 0) {
            return 0;
        }

        var item = response.getItems(0);
        if (item.getRateCount() == 0) {
            return 0;
        }

        return item.getRate(0).getRate();
    }
}
