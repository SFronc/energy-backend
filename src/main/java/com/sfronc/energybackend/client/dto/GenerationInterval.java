package com.sfronc.energybackend.client.dto;

import java.time.OffsetDateTime;
import java.util.List;

public record GenerationInterval(
    OffsetDateTime from,
    OffsetDateTime to,
    List<FuelMix> generationmix
) {}
