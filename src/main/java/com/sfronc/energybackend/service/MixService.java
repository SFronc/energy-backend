package com.sfronc.energybackend.service;

import com.sfronc.energybackend.api.dto.DailyMixResponse;
import com.sfronc.energybackend.client.CarbonIntensityClient;
import com.sfronc.energybackend.client.dto.FuelMix;
import com.sfronc.energybackend.client.dto.GenerationInterval;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static com.sfronc.energybackend.service.MathUtil.round2;

@Service
public class MixService {
    private static final Set<String> CLEAN_FUELS = Set.of("biomass", "nuclear", "hydro", "wind", "solar");

    private final CarbonIntensityClient client;
    private final Clock clock;

    public MixService(CarbonIntensityClient client, Clock clock) {
        this.client = client;
        this.clock = clock;
    }

    public List<DailyMixResponse> getThreeDaysDailyMix() {
        LocalDate today = LocalDate.now(clock);
        LocalDate day3 = today.plusDays(3);

        var intervals = client.getGenerationMix(
                TimeUtil.startOfGbDay(today),
                TimeUtil.startOfGbDay(day3)
        );

        Set<String> allFuels = intervals.stream()
                .flatMap(i -> i.generationmix().stream())
                .map(FuelMix::fuel)
                .collect(Collectors.toCollection(TreeSet::new));

        Map<LocalDate, List<GenerationInterval>> byDate = intervals.stream()
                .collect(Collectors.groupingBy(i -> i.from().atZoneSameInstant(TimeUtil.getZone()).toLocalDate()));

        List<LocalDate> wanted = List.of(today, today.plusDays(1), today.plusDays(2));

        List<DailyMixResponse> out = new ArrayList<>();

        for(LocalDate date : wanted) {
            List<GenerationInterval> dayIntervals = byDate.getOrDefault(date, List.of());
            if(dayIntervals.isEmpty()) {
                out.add(new DailyMixResponse(date, Map.of(), 0.0));
                continue;
            }

            int n = dayIntervals.size();
            Map<String, Double> avg = new LinkedHashMap<>();

            for(String fuel : allFuels) {
                double sum = 0.0;
                for(var gi : dayIntervals) {
                    sum += percForFuel(gi, fuel);
                }
                avg.put(fuel, round2(sum/n));
            }

            double clean = avg.entrySet().stream()
                    .filter(e -> CLEAN_FUELS.contains(e.getKey()))
                    .mapToDouble(Map.Entry::getValue)
                    .sum();

            out.add(new DailyMixResponse(date, avg, round2(clean)));
        }

        return out;
    }

    private static double percForFuel(GenerationInterval interval, String fuel) {
        for(FuelMix fm : interval.generationmix()) {
            if(fuel.equalsIgnoreCase(fm.fuel())) {
                return fm.perc();
            }
        }
        return 0.0;
    }
}
