package com.sfronc.energybackend.client.dto;

import java.util.List;

public record GenerationResponse(List<GenerationInterval> data) {}
