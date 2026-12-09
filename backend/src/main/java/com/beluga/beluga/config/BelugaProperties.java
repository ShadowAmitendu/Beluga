package com.beluga.beluga.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@ConfigurationProperties(prefix = "beluga")
@Getter
@Setter
public class BelugaProperties {

    private Security security = new Security();
    private Cors cors = new Cors();

    @Getter
    @Setter
    public static class Security {
        private String jwtSecret;
        private long accessTokenMinutes = 15;
        private long refreshTokenDays = 7;
        private boolean cookieSecure = false;
    }

    @Getter
    @Setter
    public static class Cors {
        private List<String> allowedOrigins = List.of("http://localhost:5173", "http://localhost:3000");
    }
}
