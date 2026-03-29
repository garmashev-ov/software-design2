package ru.mipt.software_design.server.rateGenerators;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static java.lang.Double.max;

public class RandomCurrencyRateGenerator implements CurrencyRateGenerator {
    public RandomCurrencyRateGenerator(double baseRate, double maxRateChange, long randomSeed) {
        this.baseRate = baseRate;
        this.maxRateChange = maxRateChange;
        this.random = new Random(randomSeed);
    }

    private final double baseRate;
    private final double maxRateChange;
    private final Random random;

    @Override
    public List<Double> getCurrencyRate(String currencyPair, long timestamp_from, long timestamp_to, int interval) {
        if (timestamp_to - timestamp_from <= 0) {
            return new ArrayList<>();
        }
        List<Double> rates = new ArrayList<>((int) (timestamp_to - timestamp_from));
        for (long i = timestamp_from; i < timestamp_to; i += interval) {
            double randomPart = random.nextDouble(-maxRateChange, maxRateChange);
            rates.add(max(baseRate + randomPart, 0));
        }
        return rates;
    }
}
