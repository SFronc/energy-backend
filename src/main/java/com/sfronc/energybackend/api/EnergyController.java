package com.sfronc.energybackend.api;

import com.sfronc.energybackend.api.dto.ChargingWindowResponse;
import com.sfronc.energybackend.api.dto.DailyMixResponse;
import com.sfronc.energybackend.service.ChargingWindowService;
import com.sfronc.energybackend.service.MixService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Validated
@CrossOrigin(origins = {"http://localhost:5173"})
public class EnergyController {
    private final MixService mixService;
    private final ChargingWindowService chargingWindowService;

    public EnergyController(MixService mixService, ChargingWindowService chargingWindowService) {
        this.mixService = mixService;
        this.chargingWindowService = chargingWindowService;
    }

    @GetMapping("/mix/daily")
    public List<DailyMixResponse> dailyMix() {
        return mixService.getThreeDaysDailyMix();
    }

    @GetMapping("/charging-window")
    public ChargingWindowResponse chargindWindow(
            @RequestParam @Min(1) @Max(6) int hours
    ) {
        return chargingWindowService.bestWindow(hours);
    }
}
