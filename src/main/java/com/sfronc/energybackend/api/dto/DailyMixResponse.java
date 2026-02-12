package com.sfronc.energybackend.api.dto;

import java.time.LocalDate;
import java.util.Map;

public record DailyMixResponse(
        LocalDate date,
        Map<String, Double> avgFuelPerc,
        double cleanEnergyPercent
) {}
