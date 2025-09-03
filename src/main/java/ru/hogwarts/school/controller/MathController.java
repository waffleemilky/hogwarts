package ru.hogwarts.school.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.stream.LongStream;
import ru.hogwarts.school.service.MathService;

@RestController
public class MathController {

    @GetMapping("/sum")
    public long calculateSum() {
        return MathService.calculateSum();
    }

    @GetMapping("/sum-formula")
    public long calculateSumWithFormula() {
        return MathService.calculateSumWithFormula();
    }
}
