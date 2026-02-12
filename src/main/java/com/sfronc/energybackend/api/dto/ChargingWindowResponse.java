package com.sfronc.energybackend.api.dto;

import java.time.OffsetDateTime;

public record ChargingWindowResponse(
        OffsetDateTime start,
        OffsetDateTime end,
        double avgCleanEnergyPercent
) {}
