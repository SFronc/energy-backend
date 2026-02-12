package com.sfronc.energybackend.client;

import com.sfronc.energybackend.client.dto.GenerationInterval;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.hamcrest.Matchers.containsString;

public class CarbonIntensityClientTest {

    private RestTemplate restTemplate;
    private MockRestServiceServer server;
    private CarbonIntensityClient client;

    @BeforeEach
    void setup() {
        restTemplate = new RestTemplate();
        server = MockRestServiceServer.createServer(restTemplate);
        client = new CarbonIntensityClient(restTemplate, "https://api.carbonintensity.org.uk");
    }

    @Test
    void parseGenerationResponse() {
        Instant from = Instant.parse("2026-02-06T00:00:00Z");
        Instant to = Instant.parse("2026-02-06T01:00:00Z");

        String body = """
                {
                    "data":[
                        {
                            "from":"2026-02-06T00:00Z",
                            "to":"2026-02-06T00:30Z",
                            "generationmix":[{"fuel":"gas","perc":50.0},{"fuel":"wind","perc":50.0}]
                        }
                    ]
                }
                """;

        server.expect(requestTo(containsString("/generation/"))).andRespond(withSuccess(body, MediaType.APPLICATION_JSON));

        List<GenerationInterval> out = client.getGenerationMix(from, to);

        assertThat(out).hasSize(1);
        assertThat(out.getFirst().generationmix().get(1).fuel()).isEqualTo("wind");

        server.verify();
    }
}
