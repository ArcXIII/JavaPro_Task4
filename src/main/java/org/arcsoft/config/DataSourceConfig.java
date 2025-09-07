package org.arcsoft.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(DataSourceProperties.class)
@RequiredArgsConstructor
public class DataSourceConfig {

    private final DataSourceProperties properties;

    @Bean
    HikariDataSource createDataSource() {
        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl(properties.url());
        cfg.setUsername(properties.username());
        cfg.setPassword(properties.password());
        cfg.setMaximumPoolSize(properties.maxPoolSize());
        cfg.setDriverClassName(properties.driver());

        return new HikariDataSource(cfg);
    }
}
