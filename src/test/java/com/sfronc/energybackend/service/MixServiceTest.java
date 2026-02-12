package com.sfronc.energybackend.service;

import com.sfronc.energybackend.api.dto.DailyMixResponse;
import com.sfronc.energybackend.client.CarbonIntensityClient;
import com.sfronc.energybackend.client.dto.FuelMix;
import com.sfronc.energybackend.client.dto.GenerationInterval;
import org.junit.jupiter.api.Test;

import java.time.*;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

public class MixServiceTest {

    @Test
    void aggregatesDailyAveragesAndCleanPercent() {
        CarbonIntensityClient client = mock(CarbonIntensityClient.class);
        Clock clock = Clock.fixed(Instant.parse("2026-02-06T00:00:00Z"), ZoneId.of("Europe/London"));
        MixService svc = new MixService(client, clock);

        ZoneId gb = ZoneId.of("Europe/London");

        LocalDate todayGb = LocalDate.of(2026,2,6);

        OffsetDateTime t1 = todayGb.atStartOfDay(gb).toOffsetDateTime();
        OffsetDateTime t2 = t1.plusMinutes(30);

        var i1 = new GenerationInterval(t1, t2, List.of(
                new FuelMix("gas", 50),
                new FuelMix("wind", 20),
                new FuelMix("solar", 10),
                new FuelMix("nuclear", 20)
        ));
        var i2 = new GenerationInterval(t2, t2.plusMinutes(30), List.of(
                new FuelMix("gas", 40),
                new FuelMix("wind", 30),
                new FuelMix("solar", 10),
                new FuelMix("nuclear", 20)
        ));

        when(client.getGenerationMix(any(), any())).thenReturn(List.of(i1, i2));

        List<DailyMixResponse> out = svc.getThreeDaysDailyMix();

        DailyMixResponse day = out.getFirst();
        assertThat(day.avgFuelPerc().get("gas")).isEqualTo(45.00);
        assertThat(day.avgFuelPerc().get("wind")).isEqualTo(25.00);
        assertThat(day.cleanEnergyPercent()).isEqualTo(55.00);
    }
}
