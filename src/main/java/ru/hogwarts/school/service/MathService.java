package ru.hogwarts.school.service;

import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.logging.Logger;
import java.util.stream.LongStream;

@Service
public class MathService {
    private final Logger logger = LoggerFactory.getLogger(MathService.class);

    public long calculateSum() {
        logger.info("Calculating sum with parallel stream");
        return LongStream.rangeClosed(1, 1_000_000)
                .parallel()
                .sum();
    }

    public long calculateSumWithFormula() {
        logger.info("Calculating sum with formula");
        long n = 1_000_000;
        return n * (n + 1) / 2;
    }
}
