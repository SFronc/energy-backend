package com.sfronc.energybackend.client;

import com.sfronc.energybackend.client.dto.GenerationInterval;
import com.sfronc.energybackend.client.dto.GenerationResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

@Component
public class CarbonIntensityClient {
    private final RestTemplate restTemplate;
    private final String baseUrl;

    public CarbonIntensityClient(RestTemplate restTemplate,
                                 @Value("${carbon-intensity.base-url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    public List<GenerationInterval> getGenerationMix(Instant from, Instant to) {
        String fromStr = DateTimeFormatter.ISO_INSTANT.format(from);
        String toStr = DateTimeFormatter.ISO_INSTANT.format(to);

        URI uri = UriComponentsBuilder.fromUriString(baseUrl)
                .pathSegment("generation", fromStr, toStr)
                .build()
                .encode()
                .toUri();

        GenerationResponse resp = restTemplate.getForObject(uri, GenerationResponse.class);

        if (resp == null || resp.data() == null) {
            throw new IllegalStateException("Empty response from Carbon Intensity API");
        }

        return Objects.requireNonNull(resp.data());
    }
}
