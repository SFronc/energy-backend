package com.sfronc.energybackend.api;


import com.sfronc.energybackend.service.ChargingWindowService;
import com.sfronc.energybackend.service.MixService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;

@WebMvcTest(EnergyController.class)
public class EnergyControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    MixService mixService;

    @MockitoBean
    ChargingWindowService chargingWindowService;

    @Test
    void validatesHoursParam() throws Exception {
        mockMvc.perform(get("/api/charging-window").param("hours", "0"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnsDailyMix() throws Exception {
        when(mixService.getThreeDaysDailyMix()).thenReturn(List.of());

        mockMvc.perform(get("/api/mix/daily"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"));
    }
}
