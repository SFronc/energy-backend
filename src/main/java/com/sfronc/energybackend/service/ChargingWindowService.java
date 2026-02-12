package com.sfronc.energybackend.service;

import com.sfronc.energybackend.api.dto.ChargingWindowResponse;
import com.sfronc.energybackend.client.CarbonIntensityClient;
import com.sfronc.energybackend.client.dto.FuelMix;
import com.sfronc.energybackend.client.dto.GenerationInterval;
import com.sfronc.energybackend.config.EnergyConfig;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static com.sfronc.energybackend.service.MathUtil.round2;

@Service
public class ChargingWindowService {
    private final EnergyConfig energyConfig;
    private final CarbonIntensityClient client;
    private Clock clock;

    public ChargingWindowService(EnergyConfig energyConfig, CarbonIntensityClient client, Clock clock) {
        this.energyConfig = energyConfig;
        this.client = client;
        this.clock = clock;
    }

    public ChargingWindowResponse bestWindow(int hours) {
        int windowIntervals = hours * 2;

        Instant now = TimeUtil.truncateToHalfHour(clock.instant());
        Instant to = now.plusSeconds(48L * 3600L);
        List<GenerationInterval> intervals = client.getGenerationMix(now, to);

        if(intervals.size() < windowIntervals) {
            throw new IllegalStateException("Not enough forecast intervals for requested window");
        }

        double[] clean = new double[intervals.size()];
        for(int i=0; i<intervals.size(); i++) {
            clean[i] = cleanPercent(intervals.get(i), energyConfig);
        }

        double[] pref = new double[clean.length + 1];
        for(int i=0; i<clean.length; i++) {
            pref[i + 1] = pref[i] + clean[i];
        }

        double bestAvg = -1.0;
        int bestStart = 0;

        for(int i=0; i + windowIntervals <= clean.length; i++) {
            double sum = pref[i + windowIntervals] - pref[i];
            double avg = sum / windowIntervals;
            if(avg > bestAvg) {
                bestAvg = avg;
                bestStart = i;
            }
        }

        GenerationInterval startI = intervals.get(bestStart);
        GenerationInterval endI = intervals.get(bestStart + windowIntervals - 1);

        OffsetDateTime start = startI.from();
        OffsetDateTime end = endI.to();

        return new ChargingWindowResponse(start, end, round2(bestAvg));
    }


    private static double cleanPercent(GenerationInterval interval, EnergyConfig energyConfig) {
        double sum = 0.0;
        for(FuelMix fm : interval.generationmix()) {
            if(energyConfig.getCleanFuels().contains(fm.fuel().toLowerCase())) {
                sum += fm.perc();
            }
        }

        return sum;
    }
}
