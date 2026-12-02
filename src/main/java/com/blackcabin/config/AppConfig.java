package com.blackcabin.config;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public CabinInfo cabinInfo() {
        return new CabinInfo(
                "The Black Cabin",
                "by Arellanos",
                "Mary Grace",
                "Tanay, Philippines",
                "5.0",
                2,
                "https://www.airbnb.com/rooms/1304925422603900688",
                "1 queen bed \u00b7 1 sofa bed");
    }
}
