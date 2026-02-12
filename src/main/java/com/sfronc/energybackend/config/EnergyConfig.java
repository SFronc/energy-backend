package com.sfronc.energybackend.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Set;

@Configuration
@ConfigurationProperties(prefix = "app.energy")
@Getter
@Setter
public class EnergyConfig {
    private Set<String> cleanFuels;
}
