package com.papertrade.config;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
@Data @Component @ConfigurationProperties(prefix = "paper-trading")
public class FeederProperties {
    private Feeder feeder = new Feeder();
    private Margin margin = new Margin();
    private Account account = new Account();
    public double getVolatilityEquity()  { return feeder.getVolatilityEquity();  }
    public double getVolatilityFutures() { return feeder.getVolatilityFutures(); }
    public double getVolatilityOptions() { return feeder.getVolatilityOptions(); }
    @Data public static class Feeder {
        private boolean enabled = true;
        private long tickIntervalMs = 1500;
        private double volatilityEquity  = 0.002;
        private double volatilityFutures = 0.004;
        private double volatilityOptions = 0.015;
    }
    @Data public static class Margin {
        private BigDecimal misMultiplier        = BigDecimal.valueOf(5.0);
        private BigDecimal nrmlFuturesPct       = BigDecimal.valueOf(0.15);
        private BigDecimal optionsSellMarginPct = BigDecimal.valueOf(0.20);
    }
    @Data public static class Account {
        private BigDecimal defaultBalance = BigDecimal.valueOf(1_000_000);
    }
}
