package ru.hogwarts.school.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.stream.LongStream;

@RestController
public class MathController {

    @GetMapping("/sum")
    public long calculateSum() {
        return LongStream.rangeClosed(1, 1_000_000)
                .parallel()
                .sum();
    }

    @GetMapping("/sum-formula")
    public long calculateSumWithFormula() {
        long n = 1_000_000;
        return n * (n + 1) / 2;
    }
}
