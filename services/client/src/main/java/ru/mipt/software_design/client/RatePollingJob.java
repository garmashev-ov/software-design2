package ru.mipt.software_design.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
class RatePollingJob {
    private static final Logger log = LoggerFactory.getLogger(RatePollingJob.class);

    private final RateClientService rateClientService;
    private final String pair;

    RatePollingJob(
            RateClientService rateClientService,
            @Value("${client.polling.pair}") String pair
    ) {
        this.rateClientService = rateClientService;
        this.pair = pair;
    }

    @Scheduled(
            initialDelayString = "${client.polling.initial-delay-ms}",
            fixedDelayString = "${client.polling.interval-ms}"
    )
    void pollRate() {
        try {
            double rate = rateClientService.getRate(pair);
            log.info("Latest rate received: pair={}, rate={}", pair, rate);
        } catch (Exception exception) {
            log.warn("Rate polling failed: pair={}, message={}", pair, exception.getMessage());
        }
    }
}
