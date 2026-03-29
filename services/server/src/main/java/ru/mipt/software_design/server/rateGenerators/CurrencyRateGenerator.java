package ru.mipt.software_design.server.rateGenerators;

import java.util.List;

public interface CurrencyRateGenerator {
    List<Double> getCurrencyRate(String currencyPair, long timestamp_from, long timestamp_to, int interval);
}