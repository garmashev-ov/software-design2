package ru.mipt.software_design.server;

import com.google.protobuf.InvalidProtocolBufferException;
import com.google.protobuf.util.JsonFormat;
import io.grpc.StatusRuntimeException;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.mipt.software_design.services.CurrencyServiceGrpc;
import ru.mipt.software_design.services.RateRequest;
import ru.mipt.software_design.services.RateResponse;

import java.util.List;

@RestController
@RequestMapping("/api")
public class RestProxyRateService {
    private static final Logger log = LoggerFactory.getLogger(RestProxyRateService.class);

    private final JsonFormat.Printer jsonPrinter = JsonFormat.printer();

    @GrpcClient("currency-service")
    private CurrencyServiceGrpc.CurrencyServiceBlockingStub currencyServiceStub;

    @GetMapping(value = "/rate", produces = "application/json")
    public ResponseEntity<String> getRate(
            @RequestParam("pair") List<String> pairs,
            @RequestParam(value = "timestamp_from", required = false) Long timestampFrom,
            @RequestParam(value = "timestamp_to", required = false) Long timestampTo,
            @RequestParam(value = "interval", required = false) Integer interval) {

        try {
            log.info(
                    "Received HTTP request: method=GET, path=/api/rate, pairs={}, timestampFrom={}, timestampTo={}, interval={}",
                    pairs,
                    timestampFrom,
                    timestampTo,
                    interval
            );

            RateRequest.Builder builder = RateRequest.newBuilder().addAllPair(pairs);
            if (timestampFrom != null) builder.setTimestampFrom(timestampFrom);
            if (timestampTo != null) builder.setTimestampTo(timestampTo);
            if (interval != null) builder.setInterval(interval);
            RateRequest request = builder.build();

            RateResponse response = currencyServiceStub.getRate(request);
            String jsonResponse = jsonPrinter.print(response);
            log.info(
                    "Sending HTTP response: method=GET, path=/api/rate, status=200, histories={}, bodyLength={}",
                    response.getItemsCount(),
                    jsonResponse.length()
            );
            return ResponseEntity.ok(jsonResponse);

        } catch (InvalidProtocolBufferException e) {
            log.warn("Failed to serialize response for /api/rate: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body("Invalid request format: " + e.getMessage());
        } catch (StatusRuntimeException e) {
            log.warn(
                    "Downstream gRPC failure for /api/rate: statusCode={}, description={}",
                    e.getStatus().getCode().name(),
                    e.getStatus().getDescription()
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("gRPC error: " + e.getStatus().getDescription());
        }
    }
}
