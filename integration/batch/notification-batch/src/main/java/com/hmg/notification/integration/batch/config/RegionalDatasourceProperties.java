package com.hmg.notification.integration.batch.config;

import com.zaxxer.hikari.HikariConfig;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.LinkedHashMap;
import java.util.Map;

@Setter
@Getter
@ConfigurationProperties("spring.datasource")
public class RegionalDatasourceProperties {

    private Map<String, RegionConfig> regions = new LinkedHashMap<>();

    @Setter
    @Getter
    public static class RegionConfig {
        private RegionDatasourceProperties primary;
        private RegionDatasourceProperties replica;
    }

    public static class RegionDatasourceProperties extends HikariConfig {
    }
}
