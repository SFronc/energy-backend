package com.sfronc.energybackend.service;

import com.sfronc.energybackend.api.dto.ChargingWindowResponse;
import com.sfronc.energybackend.client.CarbonIntensityClient;
import com.sfronc.energybackend.client.dto.FuelMix;
import com.sfronc.energybackend.client.dto.GenerationInterval;
import com.sfronc.energybackend.config.EnergyConfig;
import org.assertj.core.data.Offset;
import org.junit.jupiter.api.Test;

import java.time.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

public class ChargingWindowServiceTest {

    @Test
    void findsBestWindowByAverageCleanPercent() {
        CarbonIntensityClient client = mock(CarbonIntensityClient.class);
        EnergyConfig config = mock(EnergyConfig.class);

        when(config.getCleanFuels()).thenReturn(Set.of("biomass", "nuclear", "hydro", "wind", "solar"));

        Clock clock = Clock.fixed(Instant.parse("2026-02-06T00:00:00Z"), ZoneId.of("Europe/London"));

        ChargingWindowService svc = new ChargingWindowService(config, client, clock);

        OffsetDateTime base = OffsetDateTime.of(2026,2,6,0,0,0,0, ZoneOffset.UTC);

        List<GenerationInterval> list = new ArrayList<>();
        for(int i = 0; i < 8; i++) {
            OffsetDateTime from = base.plusMinutes(30L * i);
            OffsetDateTime to = from.plusMinutes(30);

            double wind = (i >= 2 && i <= 5) ? 80 : 10;
            list.add(new GenerationInterval(from, to, List.of(
                    new FuelMix("gas", 100 - wind),
                    new FuelMix("wind", wind)
            )));
        }

        when(client.getGenerationMix(any(), any())).thenReturn(list);

        ChargingWindowResponse out = svc.bestWindow(2);

        assertThat(out.start()).isEqualTo(list.get(2).from());
        assertThat(out.end()).isEqualTo(list.get(5).to());
        assertThat(out.avgCleanEnergyPercent()).isEqualTo(80.00);
    }
}
